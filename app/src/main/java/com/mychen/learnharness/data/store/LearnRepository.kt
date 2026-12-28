package com.mychen.learnharness.data.store

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.domain.SessionRecovery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * 会话与知识要点的本地仓库（磁盘 JSON，无数据库）。
 *
 * - 单一内存副本通过 StateFlow 暴露，UI 只读；所有写操作在锁内完成并同步原子落盘（调用方负责在 IO 线程调用）。
 * - 会话与要点分别存于 sessions.json / notes.json；写入为临时文件 + fsync + 原子 rename，旧版保留为 .bak。
 * - 删除会话会级联删除该会话生成的知识要点；删除单条要点不影响会话。
 * - 要点按 sessionId + 协议 id / 标题 / 序号 去重更新。
 */
class LearnRepository(
    directory: File,
    private val clock: () -> Long = System::currentTimeMillis,
    private val files: JsonFileStore = JsonFileStore(),
) {
    private val sessionsFile = File(directory, "sessions.json")
    private val notesFile = File(directory, "notes.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _sessions = MutableStateFlow<List<Session>>(emptyList())
    val sessions: StateFlow<List<Session>> = _sessions.asStateFlow()

    private val _notes = MutableStateFlow<List<NotePoint>>(emptyList())
    val notes: StateFlow<List<NotePoint>> = _notes.asStateFlow()

    // -----------------------------------------------------------------------
    // 加载
    // -----------------------------------------------------------------------

    /** 从磁盘加载；主文件损坏时尝试 .bak 恢复；把上次中断的 STREAMING 消息恢复为 ERROR。可重复调用。 */
    @Synchronized
    fun load() {
        val storedSessions = readList(sessionsFile, ListSerializer(Session.serializer()))
        val recovered = SessionRecovery.normalize(storedSessions)
        _sessions.value = recovered
        if (recovered != storedSessions) {
            writeSessions(recovered)
        }
        _notes.value = readList(notesFile, ListSerializer(NotePoint.serializer()))
    }

    @Synchronized
    fun session(id: String): Session? = _sessions.value.firstOrNull { it.id == id }

    // -----------------------------------------------------------------------
    // 会话写入
    // -----------------------------------------------------------------------

    /**
     * 新增会话（同 id 覆盖）。persist=false 时只更新内存，调用方随后用 persistSessions() 落盘，
     * 便于把磁盘 I/O 放到 IO 线程。
     */
    @Synchronized
    fun addSession(session: Session, persist: Boolean = true): Boolean {
        _sessions.value = listOf(session) + _sessions.value.filterNot { it.id == session.id }
        return if (persist) writeSessions(_sessions.value) else true
    }

    /** 只更新内存副本（流式增量用），不落盘；随后由 persistSessions() 统一落盘。 */
    @Synchronized
    fun updateSessionInMemory(id: String, transform: (Session) -> Session): Session? {
        val index = _sessions.value.indexOfFirst { it.id == id }
        if (index < 0) return null
        val current = _sessions.value[index]
        val updated = transform(current)
        if (updated == current) return updated
        _sessions.value = _sessions.value.toMutableList().also { it[index] = updated }
        return updated
    }

    /** 更新内存并立即落盘；返回更新后的会话（不存在时返回 null）。 */
    @Synchronized
    fun updateSession(id: String, transform: (Session) -> Session): Session? {
        val updated = updateSessionInMemory(id, transform) ?: return null
        writeSessions(_sessions.value)
        return updated
    }

    @Synchronized
    fun persistSessions(): Boolean = writeSessions(_sessions.value)

    /** 删除会话并级联删除其知识要点。 */
    @Synchronized
    fun deleteSession(id: String): Boolean {
        _sessions.value = _sessions.value.filterNot { it.id == id }
        _notes.value = _notes.value.filterNot { it.sessionId == id }
        val sessionsWritten = writeSessions(_sessions.value)
        val notesWritten = writeNotes(_notes.value)
        return sessionsWritten && notesWritten
    }

    // -----------------------------------------------------------------------
    // 知识要点写入
    // -----------------------------------------------------------------------

    /**
     * 保存/更新一个 lh-notes 块中的要点。
     * 身份规则：显式 id → `sessionId:id`；无 id 时优先匹配同会话中标题相同的已有要点；否则 `sessionId:i{index}`。
     * 已存在的要点保留 createdAt，只更新内容与 updatedAt。返回本次保存的要点列表。
     */
    @Synchronized
    fun saveNotesForSession(
        sessionId: String,
        sessionTitle: String,
        sessionCreatedAt: Long,
        inputs: List<NotePointInput>,
    ): List<NotePoint> {
        if (inputs.isEmpty()) return emptyList()
        val now = clock()
        val existingForSession = _notes.value.filter { it.sessionId == sessionId }
        val claimedIds = mutableSetOf<String>()
        val working = _notes.value.toMutableList()
        val saved = mutableListOf<NotePoint>()
        for ((index, input) in inputs.withIndex()) {
            val id = resolveNoteId(sessionId, input, index, existingForSession, claimedIds)
            claimedIds += id
            val existingIndex = working.indexOfFirst { it.id == id }
            val old = if (existingIndex >= 0) working[existingIndex] else null
            val note = NotePoint(
                id = id,
                sessionId = sessionId,
                sessionTitle = sessionTitle.trim().ifEmpty { old?.sessionTitle ?: "学习会话" },
                sessionCreatedAt = sessionCreatedAt,
                title = input.title.trim(),
                content = input.content.trim(),
                createdAt = old?.createdAt ?: now,
                updatedAt = now,
            )
            if (existingIndex >= 0) working[existingIndex] = note else working += note
            saved += note
        }
        _notes.value = working
        writeNotes(working)
        return saved
    }

    @Synchronized
    fun deleteNote(id: String): Boolean {
        _notes.value = _notes.value.filterNot { it.id == id }
        return writeNotes(_notes.value)
    }

    /** 云端同步应用远端要点：按 id 覆盖或追加（保留原顺序；不存在则追加）。 */
    @Synchronized
    fun upsertNote(note: NotePoint): Boolean {
        val index = _notes.value.indexOfFirst { it.id == note.id }
        _notes.value = if (index >= 0) {
            _notes.value.toMutableList().also { it[index] = note }
        } else {
            _notes.value + note
        }
        return writeNotes(_notes.value)
    }

    @Synchronized
    fun persistNotes(): Boolean = writeNotes(_notes.value)

    // -----------------------------------------------------------------------
    // 清空
    // -----------------------------------------------------------------------

    @Synchronized
    fun clearAll(): Boolean {
        _sessions.value = emptyList()
        _notes.value = emptyList()
        val sessionsWritten = writeSessions(emptyList())
        val notesWritten = writeNotes(emptyList())
        return sessionsWritten && notesWritten
    }

    // -----------------------------------------------------------------------
    // 内部实现
    // -----------------------------------------------------------------------

    private fun resolveNoteId(
        sessionId: String,
        input: NotePointInput,
        index: Int,
        existingForSession: List<NotePoint>,
        claimedIds: Set<String>,
    ): String {
        val explicit = input.id?.trim()?.takeIf { it.isNotEmpty() }
        if (explicit != null) return "$sessionId:$explicit"
        val title = normalizeTitle(input.title)
        val byTitle = existingForSession.firstOrNull {
            normalizeTitle(it.title) == title && it.id !in claimedIds
        }
        if (byTitle != null) return byTitle.id
        val base = "$sessionId:i$index"
        if (base !in claimedIds) return base
        var suffix = 2
        while ("$base-$suffix" in claimedIds) suffix++
        return "$base-$suffix"
    }

    private fun normalizeTitle(title: String): String = title.trim().replace(Regex("\\s+"), " ")

    private fun <T> readList(file: File, serializer: KSerializer<List<T>>): List<T> {
        val mainText = files.readText(file)
        if (mainText != null) {
            val decoded = runCatching { json.decodeFromString(serializer, mainText) }.getOrNull()
            if (decoded != null) return decoded
        }
        val backup = files.backupFile(file)
        val backupText = files.readText(backup)
        if (backupText != null) {
            val decoded = runCatching { json.decodeFromString(serializer, backupText) }.getOrNull()
            if (decoded != null) {
                // 用备份恢复主文件；不能再把损坏的主文件写入备份。
                runCatching { files.writeAtomically(file, backupText, backupCurrent = false) }
                return decoded
            }
        }
        return emptyList()
    }

    private fun writeSessions(list: List<Session>): Boolean = runCatching {
        files.writeAtomically(sessionsFile, json.encodeToString(ListSerializer(Session.serializer()), list))
    }.isSuccess

    private fun writeNotes(list: List<NotePoint>): Boolean = runCatching {
        files.writeAtomically(notesFile, json.encodeToString(ListSerializer(NotePoint.serializer()), list))
    }.isSuccess
}
