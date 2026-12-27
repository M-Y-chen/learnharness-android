package com.mychen.learnharness.data

import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LearnRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private var now = 1_000L
    private val clock: () -> Long = { now }

    private fun newRepo(dir: File = tempFolder.root): LearnRepository = LearnRepository(dir, clock)

    private fun session(
        id: String = "s1",
        title: String = "会话一",
        updatedAt: Long = 100,
        messages: List<ChatMessage> = emptyList(),
        mode: SessionMode = SessionMode.LEARN,
    ) = Session(
        id = id,
        mode = mode,
        title = title,
        goal = "学习目标",
        createdAt = 50,
        updatedAt = updatedAt,
        messages = messages,
    )

    private val questionContent = """
        ```lh-question
        {"id":"q1","kind":"single","prompt":"1+1=?","options":[{"id":"A","text":"1"},{"id":"B","text":"2"}],"answer":["B"],"explanation":"2"}
        ```
    """.trimIndent()

    // -----------------------------------------------------------------------
    // 基本读写 / 原子写
    // -----------------------------------------------------------------------

    @Test
    fun `empty directory loads as empty without creating files`() {
        val repo = newRepo()
        repo.load()
        assertTrue(repo.sessions.value.isEmpty())
        assertTrue(repo.notes.value.isEmpty())
        assertFalse(File(tempFolder.root, "sessions.json").exists())
        assertFalse(File(tempFolder.root, "notes.json").exists())
    }

    @Test
    fun `session survives save and reload`() {
        val repo = newRepo()
        repo.load()
        assertTrue(repo.addSession(session()))

        val reloaded = newRepo()
        reloaded.load()
        assertEquals(listOf("s1"), reloaded.sessions.value.map { it.id })
        assertEquals("会话一", reloaded.sessions.value.single().title)
        assertEquals(SessionMode.LEARN, reloaded.sessions.value.single().mode)
        assertEquals("学习目标", reloaded.sessions.value.single().goal)
        assertTrue(reloaded.notes.value.isEmpty())
    }

    @Test
    fun `updateSession updates memory and disk and keeps only latest on reload`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session(title = "旧标题"))
        repo.updateSession("s1") { it.copy(title = "新标题", updatedAt = 200) }

        assertEquals("新标题", repo.sessions.value.single().title)
        val reloaded = newRepo()
        reloaded.load()
        assertEquals("新标题", reloaded.sessions.value.single().title)
        assertEquals(200, reloaded.sessions.value.single().updatedAt)
    }

    @Test
    fun `atomic write leaves no temp files and keeps previous version as backup`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session(title = "第一版"))
        repo.updateSession("s1") { it.copy(title = "第二版") }

        val root = tempFolder.root
        val main = File(root, "sessions.json")
        val backup = File(root, "sessions.json.bak")
        assertTrue(main.isFile)
        assertTrue(backup.isFile)
        assertTrue(main.readText().contains("第二版"))
        assertTrue("备份应保留上一版内容", backup.readText().contains("第一版"))
        assertEquals(emptyList<String>(), root.listFiles()!!.map { it.name }.filter { it.endsWith(".tmp") })
    }

    @Test
    fun `corrupt main file is recovered from backup and backup is preserved`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session(title = "第一版"))
        repo.updateSession("s1") { it.copy(title = "第二版") }

        val root = tempFolder.root
        val main = File(root, "sessions.json")
        val backup = File(root, "sessions.json.bak")
        main.writeText("{ this is not valid json")

        val recovered = newRepo()
        recovered.load()

        assertEquals("应从备份恢复上一版", listOf("第一版"), recovered.sessions.value.map { it.title })
        assertTrue("损坏的主文件应被修复", main.readText().contains("第一版"))
        assertTrue("恢复过程不应把损坏内容写入备份", backup.readText().contains("第一版"))
    }

    @Test
    fun `corrupt main without usable backup loads as empty without crashing`() {
        val root = tempFolder.root
        File(root, "sessions.json").writeText("broken")
        File(root, "sessions.json.bak").writeText("also broken")
        File(root, "notes.json").writeText("{{{")

        val repo = newRepo()
        repo.load()

        assertTrue(repo.sessions.value.isEmpty())
        assertTrue(repo.notes.value.isEmpty())
    }

    @Test
    fun `corrupt notes file is recovered from its backup independently`() {
        val repo = newRepo()
        repo.load()
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput("n1", "标题一", "内容一")))
        now = 2_000L
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput("n1", "标题二", "内容二")))

        File(tempFolder.root, "notes.json").writeText("not-json")

        val recovered = newRepo()
        recovered.load()
        assertEquals(listOf("标题一"), recovered.notes.value.map { it.title })
    }

    // -----------------------------------------------------------------------
    // 要点更新与去重
    // -----------------------------------------------------------------------

    @Test
    fun `notes are deduped and updated by session id plus explicit id`() {
        val repo = newRepo()
        repo.load()
        now = 1_000L
        repo.saveNotesForSession(
            "s1", "会话一", 50,
            listOf(NotePointInput("n1", "标题一", "内容一"), NotePointInput("n2", "标题二", "内容二")),
        )
        now = 2_000L
        val saved = repo.saveNotesForSession(
            "s1", "会话一", 50,
            listOf(
                NotePointInput("n1", "标题一（更新）", "内容一（更新）"),
                NotePointInput("n2", "标题二", "内容二"),
                NotePointInput("n3", "标题三", "内容三"),
            ),
        )

        assertEquals(listOf("n1", "n2", "n3"), saved.map { it.id.substringAfter(':') })
        assertEquals(3, repo.notes.value.size)
        val n1 = repo.notes.value.first { it.id == "s1:n1" }
        assertEquals("标题一（更新）", n1.title)
        assertEquals("内容一（更新）", n1.content)
        assertEquals("createdAt 保持不变", 1_000L, n1.createdAt)
        assertEquals("updatedAt 更新", 2_000L, n1.updatedAt)
        assertEquals("s1", n1.sessionId)
        assertEquals("会话一", n1.sessionTitle)
        assertEquals(50L, n1.sessionCreatedAt)

        val reloaded = newRepo()
        reloaded.load()
        assertEquals(3, reloaded.notes.value.size)
        assertEquals("标题一（更新）", reloaded.notes.value.first { it.id == "s1:n1" }.title)
    }

    @Test
    fun `notes without explicit id match existing note by title`() {
        val repo = newRepo()
        repo.load()
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput(null, "贝叶斯公式", "第一版")))
        now = 2_000L
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput(null, "贝叶斯公式", "第二版")))

        assertEquals(1, repo.notes.value.size)
        val note = repo.notes.value.single()
        assertEquals("s1:i0", note.id)
        assertEquals("第二版", note.content)
    }

    @Test
    fun `notes without id and changed titles fall back to index within session`() {
        val repo = newRepo()
        repo.load()
        repo.saveNotesForSession(
            "s1", "会话一", 50,
            listOf(NotePointInput(null, "旧甲", "甲"), NotePointInput(null, "旧乙", "乙")),
        )
        repo.saveNotesForSession(
            "s1", "会话一", 50,
            listOf(NotePointInput(null, "新甲", "甲2"), NotePointInput(null, "新乙", "乙2")),
        )

        assertEquals(2, repo.notes.value.size)
        assertEquals(listOf("新甲", "新乙"), repo.notes.value.sortedBy { it.id }.map { it.title })
        assertTrue(repo.notes.value.all { it.id.startsWith("s1:i") })
    }

    @Test
    fun `explicit ids in different sessions do not collide`() {
        val repo = newRepo()
        repo.load()
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput("n1", "甲", "内容甲")))
        repo.saveNotesForSession("s2", "会话二", 60, listOf(NotePointInput("n1", "乙", "内容乙")))

        assertEquals(setOf("s1:n1", "s2:n1"), repo.notes.value.map { it.id }.toSet())
        assertEquals(2, repo.notes.value.size)
    }

    @Test
    fun `saving empty note inputs is a no-op`() {
        val repo = newRepo()
        repo.load()
        val saved = repo.saveNotesForSession("s1", "会话一", 50, emptyList())
        assertTrue(saved.isEmpty())
        assertTrue(repo.notes.value.isEmpty())
        assertFalse(File(tempFolder.root, "notes.json").exists())
    }

    // -----------------------------------------------------------------------
    // 删除关联
    // -----------------------------------------------------------------------

    @Test
    fun `deleting a session cascades to its notes and leaves other sessions intact`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session(id = "s1", title = "会话一"))
        repo.addSession(session(id = "s2", title = "会话二"))
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput("n1", "要点一", "内容")))
        repo.saveNotesForSession("s2", "会话二", 60, listOf(NotePointInput("n1", "要点二", "内容")))

        assertTrue(repo.deleteSession("s1"))

        assertEquals(listOf("s2"), repo.sessions.value.map { it.id })
        assertEquals(listOf("s2:n1"), repo.notes.value.map { it.id })
        assertNull(repo.session("s1"))
        assertNotNull(repo.session("s2"))

        val reloaded = newRepo()
        reloaded.load()
        assertEquals(listOf("s2"), reloaded.sessions.value.map { it.id })
        assertEquals(listOf("s2:n1"), reloaded.notes.value.map { it.id })
    }

    @Test
    fun `deleting a note keeps the session and other notes`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session())
        repo.saveNotesForSession(
            "s1", "会话一", 50,
            listOf(NotePointInput("n1", "要点一", "内容"), NotePointInput("n2", "要点二", "内容")),
        )

        assertTrue(repo.deleteNote("s1:n1"))

        assertEquals(listOf("s1:n2"), repo.notes.value.map { it.id })
        assertEquals(listOf("s1"), repo.sessions.value.map { it.id })
        val reloaded = newRepo()
        reloaded.load()
        assertEquals(listOf("s1:n2"), reloaded.notes.value.map { it.id })
    }

    @Test
    fun `deleting a missing session is harmless`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session())
        assertTrue(repo.deleteSession("missing"))
        assertEquals(1, repo.sessions.value.size)
    }

    @Test
    fun `clearAll removes sessions and notes from memory and disk`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session())
        repo.saveNotesForSession("s1", "会话一", 50, listOf(NotePointInput("n1", "要点", "内容")))

        assertTrue(repo.clearAll())
        assertTrue(repo.sessions.value.isEmpty())
        assertTrue(repo.notes.value.isEmpty())

        val reloaded = newRepo()
        reloaded.load()
        assertTrue(reloaded.sessions.value.isEmpty())
        assertTrue(reloaded.notes.value.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 恢复 / 题号派生
    // -----------------------------------------------------------------------

    @Test
    fun `load recovers stale streaming messages as retryable errors and derives question ids`() {
        val repo = newRepo()
        repo.load()
        val streaming = ChatMessage(
            id = "a1",
            role = MessageRole.ASSISTANT,
            content = "部分内容\n\n$questionContent",
            reasoning = "思考中",
            status = MessageStatus.STREAMING,
            createdAt = 10,
        )
        repo.addSession(session(messages = listOf(streaming)))

        val recovered = newRepo()
        recovered.load()
        val message = recovered.sessions.value.single().messages.single()
        assertEquals(MessageStatus.ERROR, message.status)
        assertNotNull(message.error)
        assertTrue(message.content.contains("部分内容"))
        assertEquals("思考中", message.reasoning)
        // 题号从完成消息派生：ERROR 消息里的题卡不算
        assertTrue(recovered.sessions.value.single().questionIds.isEmpty())

        // 恢复正常状态后再次加载保持稳定
        val stable = newRepo()
        stable.load()
        assertEquals(MessageStatus.ERROR, stable.sessions.value.single().messages.single().status)
    }

    @Test
    fun `load derives question ids from completed messages`() {
        val repo = newRepo()
        repo.load()
        val complete = ChatMessage(
            id = "a1",
            role = MessageRole.ASSISTANT,
            content = "看题：\n\n$questionContent",
            status = MessageStatus.COMPLETE,
            createdAt = 10,
        )
        repo.addSession(session(messages = listOf(complete)))

        val reloaded = newRepo()
        reloaded.load()
        val restored = reloaded.sessions.value.single()
        assertEquals(listOf("q1"), restored.questionIds)
        assertEquals(1, MessageParser.parse(restored.messages.single().content, ParseMode.COMPLETE).questions.size)
    }

    @Test
    fun `load recovers multiple sessions and preserves order`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session(id = "s1", title = "一"))
        repo.addSession(session(id = "s2", title = "二"))
        repo.addSession(session(id = "s3", title = "三"))

        val reloaded = newRepo()
        reloaded.load()
        assertEquals(listOf("s3", "s2", "s1"), reloaded.sessions.value.map { it.id })
    }

    @Test
    fun `addSession with same id replaces existing session`() {
        val repo = newRepo()
        repo.load()
        repo.addSession(session(title = "旧"))
        repo.addSession(session(title = "新"))

        assertEquals(1, repo.sessions.value.size)
        assertEquals("新", repo.sessions.value.single().title)
    }
}
