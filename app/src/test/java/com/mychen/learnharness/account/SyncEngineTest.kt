package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.domain.ProviderPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * 同步引擎测试（FakeSyncApi 模拟服务端 LWW / 返回输入键当前行）：
 * 首次合并、空设备拉取、LWW 冲突、相等时间戳 dirty、tombstone 与重启、被拒采用返回行、
 * canonical 生命周期、settings 门槛与 tombstone 忽略、未知集合/坏 payload、账号隔离、批量上限。
 */
class SyncEngineTest {

    private lateinit var dir: File
    private lateinit var repo: LearnRepository
    private lateinit var settings: SettingsHolder
    private lateinit var meta: InMemorySyncMetaStore
    private lateinit var api: FakeSyncApi
    private var now = 10_000L
    private var repoNow = 1_000L
    private val json = Json { encodeDefaults = true; explicitNulls = true }

    @Before
    fun setUp() {
        dir = Files.createTempDirectory("sync-engine-test").toFile()
        repo = LearnRepository(dir, clock = { repoNow })
        settings = SettingsHolder()
        meta = InMemorySyncMetaStore(SyncMeta(userId = "u1"))
        api = FakeSyncApi()
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    private fun engine(): SyncEngine = SyncEngine(
        repository = repo,
        metaStore = meta,
        settingsProvider = { settings.settings },
        applySettings = { settings.apply(it) },
        clock = { now },
        ioDispatcher = Dispatchers.Unconfined,
    )

    private fun sync(expectedUserId: String = "u1"): SyncRunResult = runBlocking { engine().sync(api, expectedUserId) }

    private fun sampleSession(
        id: String = "s1",
        title: String = "会话一",
        updatedAt: Long = 2_000L,
        createdAt: Long = 1_000L,
        mode: SessionMode = SessionMode.LEARN,
    ): Session = Session(
        id = id,
        mode = mode,
        title = title,
        goal = "学习目标",
        createdAt = createdAt,
        updatedAt = updatedAt,
        messages = listOf(
            ChatMessage(id = "$id-m1", role = MessageRole.USER, content = "请解释 $title", createdAt = createdAt, status = MessageStatus.COMPLETE),
            ChatMessage(id = "$id-m2", role = MessageRole.ASSISTANT, content = "这是回答 $title", createdAt = updatedAt, status = MessageStatus.COMPLETE),
        ),
    )

    private fun sampleNote(
        id: String = "s1:n1",
        sessionId: String = "s1",
        title: String = "要点标题",
        content: String = "要点内容",
        updatedAt: Long = 2_000L,
        createdAt: Long = 1_000L,
    ): NotePoint = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = "会话一",
        sessionCreatedAt = 1_000L,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun sessionPayload(session: Session): JsonObject =
        json.encodeToJsonElement(Session.serializer(), session).jsonObject

    private fun notePayload(note: NotePoint): JsonObject =
        json.encodeToJsonElement(NotePoint.serializer(), note).jsonObject

    private fun remoteSession(session: Session, ts: Long = session.updatedAt): RemoteRecord =
        RemoteRecord(SyncCollections.ANDROID_SESSION, session.id, sessionPayload(session), false, ts)

    private fun remoteNote(note: NotePoint, ts: Long = note.updatedAt): RemoteRecord =
        RemoteRecord(SyncCollections.ANDROID_NOTE, note.id, notePayload(note), false, ts)

    private fun remoteSettings(provider: String = "OPENAI", baseUrl: String = "https://api.openai.com/v1", model: String = "gpt-4o-mini", ts: Long = 8_000L): RemoteRecord =
        RemoteRecord(
            SyncCollections.ANDROID_SETTINGS,
            SyncCollections.SETTINGS_RECORD_ID,
            Json.parseToJsonElement(
                "{\"provider\":\"$provider\",\"base_url\":\"$baseUrl\",\"model\":\"$model\",\"asr\":{\"engine\":\"deepseek_cloud\"}}",
            ),
            false,
            ts,
        )

    private fun remoteCanonical(session: Session, notes: List<NotePoint> = emptyList(), ts: Long = session.updatedAt): RemoteRecord {
        val payload = CanonicalConversation.build(session, notes)
        return RemoteRecord(SyncCollections.SHARED_CONVERSATION, CanonicalConversation.canonicalId(session.id), payload, false, ts)
    }

    /** 桌面端 canonical（`desktop:<chatId>`；与桌面端 `shared.conversation` 形状一致，公开测试数据）。 */
    private fun remoteDesktopCanonical(
        id: String = "desktop:chat_desktop_1",
        title: String = "桌面会话",
        updatedAtMs: Long = 1_000L,
        ts: Long = updatedAtMs,
    ): RemoteRecord {
        val sessionId = id.removePrefix("desktop:")
        val payload = buildJsonObject {
            put("schemaVersion", 1)
            put("id", id)
            put("sourcePlatform", "desktop")
            put("sourceSessionId", sessionId)
            put("title", title)
            put("mode", "learn")
            put("createdAt", SyncTime.iso(1_000L))
            put("updatedAt", SyncTime.iso(updatedAtMs))
            put(
                "messages",
                buildJsonArray {
                    addJsonObject {
                        put("id", "dm1")
                        put("role", "user")
                        put("createdAt", SyncTime.iso(1_000L))
                        put("markdown", "桌面问题")
                    }
                    addJsonObject {
                        put("id", "dm2")
                        put("role", "assistant")
                        put("createdAt", SyncTime.iso(updatedAtMs))
                        put("markdown", "桌面回答")
                    }
                },
            )
        }
        return RemoteRecord(SyncCollections.SHARED_CONVERSATION, id, payload, false, ts)
    }

    private fun seedLocalBaseline(): SyncRunResult {
        repo.addSession(sampleSession())
        repo.upsertNote(sampleNote())
        val result = sync()
        assertTrue(result.success)
        return result
    }

    // -----------------------------------------------------------------------

    @Test
    fun `first sync uploads local sessions notes saved settings and canonical`() {
        repo.addSession(sampleSession())
        repo.upsertNote(sampleNote())
        settings.settings = ModelSettings(
            provider = ProviderPreset.DEEPSEEK,
            baseUrl = "https://api.deepseek.com",
            model = "deepseek-chat",
            apiKey = "sk-secret",
            deepseekAsrKey = "sk-asr-secret",
            savedAt = 3_000L,
        )
        val result = sync()

        assertTrue(result.success)
        assertEquals(4, result.summary.pushed)
        assertEquals(1, result.summary.cloudConversations)
        assertEquals(1, result.cloudConversations.size)

        val sessionRow = api.row(SyncCollections.ANDROID_SESSION, "s1")
        assertNotNull(sessionRow)
        assertEquals(2_000L, sessionRow!!.clientUpdatedAtMs)
        assertEquals("s1", sessionRow.payload!!.jsonObject["id"]!!.jsonPrimitive.content)
        assertEquals("会话一", sessionRow.payload!!.jsonObject["title"]!!.jsonPrimitive.content)

        val noteRow = api.row(SyncCollections.ANDROID_NOTE, "s1:n1")
        assertNotNull(noteRow)
        assertEquals("要点标题", noteRow!!.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        assertEquals(2_000L, noteRow.clientUpdatedAtMs)

        // android.settings 固定形状；绝不含密钥
        val settingsRow = api.row(SyncCollections.ANDROID_SETTINGS, "settings")!!
        assertEquals(3_000L, settingsRow.clientUpdatedAtMs)
        val settingsText = settingsRow.payload.toString()
        assertEquals("DEEPSEEK", settingsRow.payload!!.jsonObject["provider"]!!.jsonPrimitive.content)
        assertEquals("https://api.deepseek.com", settingsRow.payload!!.jsonObject["base_url"]!!.jsonPrimitive.content)
        assertEquals("deepseek-chat", settingsRow.payload!!.jsonObject["model"]!!.jsonPrimitive.content)
        assertEquals("deepseek_cloud", settingsRow.payload!!.jsonObject["asr"]!!.jsonObject["engine"]!!.jsonPrimitive.content)
        assertFalse(settingsText.contains("sk-secret"))
        assertFalse(settingsText.contains("sk-asr-secret"))
        assertFalse(settingsText.contains("api_key"))
        assertFalse(settingsText.contains("deepseek_asr_key"))
        assertFalse(settingsText.contains("token"))

        // shared.conversation
        val convRow = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertEquals(2_000L, convRow.clientUpdatedAtMs)
        val conv = convRow.payload!!.jsonObject
        assertEquals(1, conv["schemaVersion"]!!.jsonPrimitive.content.toInt())
        assertEquals("android:s1", conv["id"]!!.jsonPrimitive.content)
        assertEquals("android", conv["sourcePlatform"]!!.jsonPrimitive.content)
        assertEquals("s1", conv["sourceSessionId"]!!.jsonPrimitive.content)
        assertEquals("learn", conv["mode"]!!.jsonPrimitive.content)

        // 元数据：上次已同步快照 + lastSyncedAt
        val loadedMeta = meta.load()!!
        assertEquals(now, loadedMeta.lastSyncedAt)
        assertEquals(1, loadedMeta.records[SyncCollections.ANDROID_SESSION]!!.size)
        assertEquals(SyncHashing.hashElement(sessionPayload(sampleSession())), loadedMeta.records[SyncCollections.ANDROID_SESSION]!!["s1"]!!.hash)
        assertFalse(loadedMeta.records[SyncCollections.ANDROID_SESSION]!!["s1"]!!.deleted)
        assertFalse(loadedMeta.records[SyncCollections.ANDROID_SETTINGS]!!["settings"]!!.deleted)
        assertTrue(loadedMeta.vault.configured.not())

        // 第二次同步：无脏记录 → 不推送（远端 clean 合并不产生推送）
        val pushCalls = api.pushCalls
        val totalPushed = api.pushedBatches.flatten().size
        val second = sync()
        assertTrue(second.success)
        assertEquals(pushCalls, api.pushCalls)
        assertEquals(totalPushed, api.pushedBatches.flatten().size)
        assertEquals(0, second.summary.pushed)
        assertEquals(1, second.summary.cloudConversations)
    }

    @Test
    fun `new empty device pulls remote session note settings and canonical`() {
        val session = sampleSession()
        val note = sampleNote()
        api.seed(remoteSession(session))
        api.seed(remoteNote(note))
        api.seed(remoteSettings())
        api.seed(remoteCanonical(session, listOf(note)))
        settings.settings = ModelSettings(apiKey = "sk-local-keep", deepseekAsrKey = "sk-asr-keep") // savedAt = 0
        val result = sync()

        assertTrue(result.success)
        assertEquals(0, result.summary.pushed)
        assertTrue(api.pushedBatches.isEmpty())
        val applied = repo.session("s1")
        assertNotNull(applied)
        assertEquals("会话一", applied!!.title)
        assertEquals("要点标题", repo.notes.value.first { it.id == "s1:n1" }.title)
        // 设置：应用非敏感字段，保留本机 Key；savedAt = 远端保存时间
        assertEquals(ProviderPreset.OPENAI, settings.settings.provider)
        assertEquals("https://api.openai.com/v1", settings.settings.baseUrl)
        assertEquals("gpt-4o-mini", settings.settings.model)
        assertEquals("sk-local-keep", settings.settings.apiKey)
        assertEquals("sk-asr-keep", settings.settings.deepseekAsrKey)
        assertEquals(8_000L, settings.settings.savedAt)
        // 只读云端会话列表来自远端 canonical
        assertEquals(1, result.cloudConversations.size)
        assertEquals("android:s1", result.cloudConversations.single().id)
        assertEquals("learn", result.cloudConversations.single().mode)
        // 再同步：不推送（新设备空数据只拉取，不用默认设置覆盖云端）
        val pushCalls = api.pushCalls
        val second = sync()
        assertTrue(second.success)
        assertEquals(pushCalls, api.pushCalls)
        assertEquals(0, second.summary.pushed)
        assertEquals(1, second.cloudConversations.size)
    }

    @Test
    fun `remote newer session wins while local newer note is pushed`() {
        seedLocalBaseline()
        api.remotePut(remoteSession(sampleSession(title = "远端标题", updatedAt = 3_000L, createdAt = 1_000L)))
        repo.upsertNote(sampleNote(title = "新本机要点", updatedAt = 4_000L))
        val result = sync()

        assertTrue(result.success)
        // LWW：远端会话更新 → 采用远端
        assertEquals("远端标题", repo.session("s1")!!.title)
        assertEquals(3_000L, repo.session("s1")!!.updatedAt)
        assertEquals("远端标题", api.row(SyncCollections.ANDROID_SESSION, "s1")!!.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        // 本机要点更新 → 推送本机
        val noteRow = api.row(SyncCollections.ANDROID_NOTE, "s1:n1")!!
        assertEquals("新本机要点", noteRow.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        assertEquals(4_000L, noteRow.clientUpdatedAtMs)
        assertEquals("新本机要点", repo.notes.value.first { it.id == "s1:n1" }.title)
        // 会话更新后 canonical 跟随远端标题
        val convRow = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertEquals(3_000L, convRow.clientUpdatedAtMs)
        assertTrue(convRow.payload.toString().contains("远端标题"))
    }

    @Test
    fun `equal timestamp dirty local record wins with push`() {
        seedLocalBaseline()
        // 修改内容但保持 updatedAt 不变（异常但必须不丢本地修改）
        repo.updateSession("s1") { it.copy(title = "改标题") }
        val result = sync()
        assertTrue(result.success)
        val sessionRow = api.row(SyncCollections.ANDROID_SESSION, "s1")!!
        assertEquals("改标题", sessionRow.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        assertEquals(2_000L, sessionRow.clientUpdatedAtMs) // 相等时间戳来者覆盖（>=）
        val convRow = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertTrue(convRow.payload.toString().contains("改标题"))
        assertEquals(2_000L, convRow.clientUpdatedAtMs)
        assertEquals("改标题", repo.session("s1")!!.title)
    }

    @Test
    fun `local deletion pushes tombstones even after restart and tombstone snapshots are retained`() {
        seedLocalBaseline()
        repo.deleteSession("s1") // 级联删除要点
        // 模拟删除后尚未同步就重启：新引擎实例、同一元数据/仓库
        val result = sync()

        assertTrue(result.success)
        assertEquals(0, result.summary.pushed)
        for ((collection, id) in listOf(
            SyncCollections.ANDROID_SESSION to "s1",
            SyncCollections.ANDROID_NOTE to "s1:n1",
            SyncCollections.SHARED_CONVERSATION to "android:s1",
        )) {
            val row = api.row(collection, id)!!
            assertTrue("$collection/$id should be tombstone", row.deleted)
            assertNull("tombstone payload must be null", row.payload)
            val snapshot = meta.load()!!.records[collection]!![id]!!
            assertTrue(snapshot.deleted)
            assertEquals(SyncHashing.DELETED_HASH, snapshot.hash)
            assertEquals(now, snapshot.clientUpdatedAt)
        }
        assertTrue(result.cloudConversations.isEmpty())
        // 已同步 tombstone 后保留快照：再次同步不会重复推送、也不会复活
        val pushCalls = api.pushCalls
        val second = sync()
        assertTrue(second.success)
        assertEquals(pushCalls, api.pushCalls)
        assertTrue(second.cloudConversations.isEmpty())
        assertTrue(api.row(SyncCollections.ANDROID_SESSION, "s1")!!.deleted)
        assertTrue(api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!.deleted)

        // 新设备空数据只拉取：不推送 tombstone、不复活
        repo.clearAll()
        val freshMeta = InMemorySyncMetaStore(SyncMeta(userId = "u1"))
        val freshEngine = SyncEngine(repo, freshMeta, { settings.settings }, { settings.apply(it) }, { now }, Dispatchers.Unconfined)
        val freshResult = runBlocking { freshEngine.sync(api, "u1") }
        assertTrue(freshResult.success)
        assertEquals(pushCalls, api.pushCalls)
        assertTrue(freshResult.cloudConversations.isEmpty())
        assertTrue(repo.sessions.value.isEmpty())
        assertTrue(repo.notes.value.isEmpty())
        assertTrue(freshMeta.load()!!.records[SyncCollections.ANDROID_SESSION]!!["s1"]!!.deleted)
        assertTrue(freshMeta.load()!!.records[SyncCollections.SHARED_CONVERSATION]!!["android:s1"]!!.deleted)
    }

    @Test
    fun `push rejected by concurrent remote update adopts returned row`() {
        seedLocalBaseline()
        repo.updateSession("s1") { it.copy(title = "本地新标题", updatedAt = 3_000L) }
        var injected = false
        api.beforePushHook = {
            if (!injected) {
                injected = true
                api.remotePut(remoteSession(sampleSession(title = "并发远端标题", updatedAt = 5_000L)))
            }
        }
        val result = sync()

        assertTrue(result.success)
        // 推送被拒后采用返回行（远端较新）
        val local = repo.session("s1")!!
        assertEquals("并发远端标题", local.title)
        assertEquals(5_000L, local.updatedAt)
        val snapshot = meta.load()!!.records[SyncCollections.ANDROID_SESSION]!!["s1"]!!
        assertEquals(5_000L, snapshot.clientUpdatedAt)
        assertFalse(snapshot.deleted)
        assertEquals(SyncHashing.hashElement(sessionPayload(local)), snapshot.hash)
        // 下一轮 canonical 跟随采用后的会话
        val second = sync()
        assertTrue(second.success)
        val convRow = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertEquals(5_000L, convRow.clientUpdatedAtMs)
        assertTrue(convRow.payload.toString().contains("并发远端标题"))
    }

    @Test
    fun `remote session tombstone deletes local session cascades notes and tombstones canonical`() {
        seedLocalBaseline()
        api.remotePut(RemoteRecord(SyncCollections.ANDROID_SESSION, "s1", null, true, 5_000L))
        val result = sync()

        assertTrue(result.success)
        assertNull(repo.session("s1"))
        assertTrue(repo.notes.value.none { it.id == "s1:n1" })
        assertTrue(api.row(SyncCollections.ANDROID_SESSION, "s1")!!.deleted)
        // 级联删除的本机要点 → 推 tombstone
        assertTrue(api.row(SyncCollections.ANDROID_NOTE, "s1:n1")!!.deleted)
        // canonical → 本机会话缺失 + 旧快照非删除 → tombstone
        assertTrue(api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!.deleted)
        assertTrue(result.cloudConversations.isEmpty())
    }

    @Test
    fun `remote note tombstone deletes only that note and keeps session and cloud conversation`() {
        seedLocalBaseline()
        api.remotePut(RemoteRecord(SyncCollections.ANDROID_NOTE, "s1:n1", null, true, 5_000L))
        val result = sync()

        assertTrue(result.success)
        assertTrue(repo.notes.value.none { it.id == "s1:n1" })
        assertNotNull(repo.session("s1"))
        assertFalse(api.row(SyncCollections.ANDROID_SESSION, "s1")!!.deleted)
        assertEquals(1, result.cloudConversations.size)
    }

    @Test
    fun `remote canonical tombstone does not delete local session and suppresses regeneration until session updated`() {
        seedLocalBaseline()
        api.remotePut(RemoteRecord(SyncCollections.SHARED_CONVERSATION, "android:s1", null, true, 5_000L))
        val result = sync()

        assertTrue(result.success)
        // 只读云列表移除；本机原生会话保留
        assertTrue(result.cloudConversations.isEmpty())
        assertNotNull(repo.session("s1"))
        val snapshot = meta.load()!!.records[SyncCollections.SHARED_CONVERSATION]!!["android:s1"]!!
        assertTrue(snapshot.deleted)
        assertEquals(5_000L, snapshot.clientUpdatedAt)
        val pushCalls = api.pushCalls
        val second = sync()
        assertTrue(second.success)
        assertEquals("must not regenerate/resurrect while session unchanged", pushCalls, api.pushCalls)
        assertTrue(second.cloudConversations.isEmpty())
        assertTrue(api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!.deleted)

        // 本机会话后续更新（updatedAt > tombstone 时间）→ 重新生成并复活 canonical
        repo.updateSession("s1") { it.copy(title = "会话重新活跃", updatedAt = 6_000L) }
        val third = sync()
        assertTrue(third.success)
        val convRow = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertFalse(convRow.deleted)
        assertEquals(6_000L, convRow.clientUpdatedAtMs)
        assertTrue(convRow.payload.toString().contains("会话重新活跃"))
        assertEquals(1, third.cloudConversations.size)
    }

    @Test
    fun `first sync with local data preserves remote desktop and other-device canonical without tombstones`() {
        // 真实 E2E 回归：云端已有桌面 canonical，安卓新设备本地 seed 数据并选择「合并并同步」。
        repo.addSession(sampleSession())
        repo.upsertNote(sampleNote())
        repo.upsertNote(sampleNote(id = "s1:n2", title = "要点二", updatedAt = 2_000L))
        settings.settings = ModelSettings(apiKey = "sk-secret", savedAt = 3_000L)
        val desktopId = "desktop:chat_desktop_1"
        api.seed(remoteDesktopCanonical(desktopId, title = "桌面会话", ts = 1_000L))
        // 仅从云端只读拉取到的「他机 android canonical」（本机没有对应 android.session 记录）同样不得被 tombstone。
        val otherId = CanonicalConversation.canonicalId("other-device-session")
        api.seed(remoteCanonical(sampleSession(id = "other-device-session", title = "他机会话", updatedAt = 1_500L)))

        val result = sync()

        assertTrue(result.success)
        // 只上传本机拥有的 5 条 alive 记录：session + 2 要点 + settings + 本机 canonical；不含任何 tombstone
        assertEquals(5, result.summary.pushed)
        assertEquals(0, result.summary.deleted)
        val pushed = api.pushedBatches.flatten()
        assertEquals(5, pushed.size)
        assertTrue("first merge must not push any tombstone", pushed.none { it.deleted })
        assertTrue(pushed.none { it.collection == SyncCollections.SHARED_CONVERSATION && it.recordId == desktopId })
        assertTrue(pushed.none { it.collection == SyncCollections.SHARED_CONVERSATION && it.recordId == otherId })

        // 云端桌面 canonical 原样保留（未 tombstone、未改时间、内容仍在）
        val desktopRow = api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!
        assertFalse("desktop canonical must stay alive", desktopRow.deleted)
        assertNotNull(desktopRow.payload)
        assertEquals(1_000L, desktopRow.clientUpdatedAtMs)
        assertEquals("桌面会话", desktopRow.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        // 他机 android canonical 也保留
        val otherRow = api.row(SyncCollections.SHARED_CONVERSATION, otherId)!!
        assertFalse("other-device android canonical must stay alive", otherRow.deleted)
        assertEquals(1_500L, otherRow.clientUpdatedAtMs)
        // 本机 canonical 正常上传
        val ownRow = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertFalse(ownRow.deleted)
        assertEquals(2_000L, ownRow.clientUpdatedAtMs)

        // 云端只读会话列表：本机 + 桌面 + 他机 canonical 都在（按 updatedAt 倒序）
        assertEquals(
            listOf("android:s1", otherId, desktopId),
            result.cloudConversations.map { it.id },
        )
        // 元数据快照：三者均为非删除；桌面/他机为只读采用
        val snapshots = meta.load()!!.records[SyncCollections.SHARED_CONVERSATION]!!
        assertFalse(snapshots[desktopId]!!.deleted)
        assertFalse(snapshots[otherId]!!.deleted)
        assertFalse(snapshots["android:s1"]!!.deleted)

        // 再次同步：无脏、不回推 tombstone，桌面 canonical 仍在
        val pushCallsBefore = api.pushCalls
        val second = sync()
        assertTrue(second.success)
        assertEquals(pushCallsBefore, api.pushCalls)
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, otherId)!!.deleted)
        assertEquals(
            listOf("android:s1", otherId, desktopId),
            second.cloudConversations.map { it.id },
        )
    }

    @Test
    fun `new empty device pulls remote desktop and other-device canonical without tombstones`() {
        val desktopId = "desktop:chat_desktop_1"
        api.seed(remoteDesktopCanonical(desktopId, title = "桌面会话", ts = 1_000L))
        val otherId = CanonicalConversation.canonicalId("other-device-session")
        api.seed(remoteCanonical(sampleSession(id = "other-device-session", title = "他机会话", updatedAt = 1_500L)))

        val result = sync()

        assertTrue(result.success)
        assertEquals(0, result.summary.pushed)
        assertTrue("empty device must not push anything on pull", api.pushedBatches.isEmpty())
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, otherId)!!.deleted)
        assertEquals(setOf(desktopId, otherId), result.cloudConversations.map { it.id }.toSet())
        val snapshots = meta.load()!!.records[SyncCollections.SHARED_CONVERSATION]!!
        assertFalse(snapshots[desktopId]!!.deleted)
        assertFalse(snapshots[otherId]!!.deleted)

        // 再同步仍不推送、不 tombstone
        val second = sync()
        assertTrue(second.success)
        assertTrue(api.pushedBatches.isEmpty())
        assertEquals(setOf(desktopId, otherId), second.cloudConversations.map { it.id }.toSet())
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!.deleted)
    }

    @Test
    fun `deleting local session tombstones its android canonical but never remote desktop canonical`() {
        repo.addSession(sampleSession())
        val desktopId = "desktop:chat_desktop_1"
        api.seed(remoteDesktopCanonical(desktopId, title = "桌面会话", ts = 1_000L))
        val baseline = sync()
        assertTrue(baseline.success)
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!.deleted)
        assertEquals(2, baseline.cloudConversations.size)

        // 只有安卓自己删除本机会话 → 仅 android:s1 canonical + android.session 发 tombstone
        repo.deleteSession("s1")
        val result = sync()

        assertTrue(result.success)
        assertTrue(api.row(SyncCollections.ANDROID_SESSION, "s1")!!.deleted)
        assertNull(api.row(SyncCollections.ANDROID_SESSION, "s1")!!.payload)
        val ownCanonical = api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!
        assertTrue(ownCanonical.deleted)
        assertNull(ownCanonical.payload)
        // 桌面 canonical 不受影响
        val desktopRow = api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!
        assertFalse("desktop canonical must never be tombstoned by Android", desktopRow.deleted)
        assertNotNull(desktopRow.payload)
        assertEquals(1_000L, desktopRow.clientUpdatedAtMs)
        assertEquals("桌面会话", desktopRow.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        // 推送批次里 conversation tombstone 仅 android:s1，绝无 desktop:*
        val pushed = api.pushedBatches.flatten()
        val conversationTombstones = pushed.filter {
            it.collection == SyncCollections.SHARED_CONVERSATION && it.deleted
        }
        assertEquals(listOf("android:s1"), conversationTombstones.map { it.recordId })
        assertTrue(pushed.none { it.recordId == desktopId })
        // 云端只读列表只剩桌面会话
        assertEquals(listOf(desktopId), result.cloudConversations.map { it.id })

        // 再次同步：android:s1 不复活、桌面仍保留
        val again = sync()
        assertTrue(again.success)
        assertTrue(api.row(SyncCollections.SHARED_CONVERSATION, "android:s1")!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!.deleted)
        assertEquals(listOf(desktopId), again.cloudConversations.map { it.id })
    }

    @Test
    fun `remote desktop canonical updates are adopted on later syncs and still never tombstoned`() {
        repo.addSession(sampleSession())
        val desktopId = "desktop:chat_desktop_1"
        api.seed(remoteDesktopCanonical(desktopId, title = "桌面会话 v1", ts = 1_000L))
        assertTrue(sync().success)
        assertTrue(meta.load()!!.records[SyncCollections.SHARED_CONVERSATION]!![desktopId]!!.deleted.not())

        // 桌面端更新自己的 canonical（时间戳更新、标题变化）
        api.remotePut(
            remoteDesktopCanonical(desktopId, title = "桌面会话 v2", updatedAtMs = 9_000L, ts = 9_000L),
        )
        val result = sync()

        assertTrue(result.success)
        val row = api.row(SyncCollections.SHARED_CONVERSATION, desktopId)!!
        assertFalse(row.deleted)
        assertEquals(9_000L, row.clientUpdatedAtMs)
        assertTrue(row.payload.toString().contains("桌面会话 v2"))
        // 采用远端更新后的云端会话列表反映新标题；本机 canonical 仍存在
        val desktop = result.cloudConversations.firstOrNull { it.id == desktopId }
        assertNotNull(desktop)
        assertEquals("桌面会话 v2", desktop!!.title)
        assertNotNull(result.cloudConversations.firstOrNull { it.id == "android:s1" })
        val snapshot = meta.load()!!.records[SyncCollections.SHARED_CONVERSATION]!![desktopId]!!
        assertFalse(snapshot.deleted)
        assertEquals(9_000L, snapshot.clientUpdatedAt)
    }

    @Test
    fun `settings are not uploaded before first save remote settings apply preserves keys and remote tombstone is ignored`() {
        api.seed(remoteSettings())
        settings.settings = ModelSettings(apiKey = "sk-local", deepseekAsrKey = "sk-asr") // savedAt = 0
        val first = sync()
        assertTrue(first.success)
        assertEquals(0, first.summary.pushed)
        assertEquals(0, api.pushCalls)
        assertEquals(ProviderPreset.OPENAI, settings.settings.provider)
        assertEquals("gpt-4o-mini", settings.settings.model)
        assertEquals("sk-local", settings.settings.apiKey)
        assertEquals("sk-asr", settings.settings.deepseekAsrKey)
        assertEquals(8_000L, settings.settings.savedAt)

        // 远端 settings tombstone：记录元数据、忽略、不删除本机、不自动回推
        api.remotePut(RemoteRecord(SyncCollections.ANDROID_SETTINGS, "settings", null, true, 9_000L))
        val second = sync()
        assertTrue(second.success)
        assertEquals(0, api.pushCalls)
        assertEquals(ProviderPreset.OPENAI, settings.settings.provider)
        assertEquals(8_000L, settings.settings.savedAt)
        assertTrue(meta.load()!!.records[SyncCollections.ANDROID_SETTINGS]!!["settings"]!!.deleted)
        val third = sync()
        assertTrue(third.success)
        assertEquals(0, api.pushCalls)
        assertTrue(api.row(SyncCollections.ANDROID_SETTINGS, "settings")!!.deleted)

        // 用户显式保存（晚于 tombstone）→ 推送存活设置
        settings.settings = settings.settings.copy(model = "gpt-4.1", savedAt = 10_000L)
        val fourth = sync()
        assertTrue(fourth.success)
        val row = api.row(SyncCollections.ANDROID_SETTINGS, "settings")!!
        assertFalse(row.deleted)
        assertEquals("gpt-4.1", row.payload!!.jsonObject["model"]!!.jsonPrimitive.content)
        assertEquals(10_000L, row.clientUpdatedAtMs)
        assertEquals(1, fourth.summary.pushed)
    }

    @Test
    fun `unknown collections are ignored and invalid payloads are skipped without overwriting local`() {
        repo.addSession(sampleSession(title = "本机会话"))
        api.seed(RemoteRecord("desktop.chat", "c1", Json.parseToJsonElement("{\"id\":\"c1\"}"), false, 1_000L))
        api.seed(RemoteRecord("desktop.settings", "settings", Json.parseToJsonElement("{}"), false, 1_000L))
        api.seed(RemoteRecord(SyncCollections.ANDROID_SESSION, "bad", Json.parseToJsonElement("{\"id\":\"bad\",\"mode\":\"learn\"}"), false, 3_000L))
        api.seed(remoteSession(sampleSession(id = "s1", title = "远端会话", updatedAt = 3_000L)))

        val result = sync()
        assertTrue(result.success)
        // 未知集合保留、不报错
        assertNotNull(api.row("desktop.chat", "c1"))
        assertNotNull(api.row("desktop.settings", "settings"))
        // 坏 payload：不覆盖本地、不标记已同步、记录错误下轮重试
        assertNull(repo.session("bad"))
        assertNull(meta.load()!!.records[SyncCollections.ANDROID_SESSION]!!["bad"])
        assertTrue(result.summary.recordErrors.isNotEmpty())
        assertTrue(result.summary.recordErrors.any { it.contains("会话") })
        // 合法远端会话正常采用
        assertEquals("远端会话", repo.session("s1")!!.title)
        // 坏记录仍留在服务端（不删除）
        assertEquals(3_000L, api.row(SyncCollections.ANDROID_SESSION, "bad")!!.clientUpdatedAtMs)

        // 下一轮仍尝试该记录并再次报告（不误标已同步）
        val second = sync()
        assertTrue(second.success)
        assertTrue(second.summary.recordErrors.any { it.contains("会话") })
        assertNull(meta.load()!!.records[SyncCollections.ANDROID_SESSION]!!["bad"])
    }

    @Test
    fun `sync refuses when metadata userId differs and makes no network request`() {
        meta.meta = SyncMeta(userId = "other-user")
        val result = sync(expectedUserId = "u1")
        assertFalse(result.success)
        assertTrue(result.error!!.contains("账号绑定不一致"))
        assertEquals(0, api.pullCalls)
        assertEquals(0, api.pushCalls)
    }

    @Test
    fun `push batches contain at most 200 records`() {
        val total = 201
        for (index in 0 until total) {
            repo.upsertNote(sampleNote(id = "n$index", sessionId = "sess", title = "要点 $index", updatedAt = 2_000L))
        }
        val result = sync()
        assertTrue(result.success)
        assertEquals(total, result.summary.pushed)
        assertEquals(2, api.pushCalls)
        assertEquals(listOf(200, 1), api.pushedBatches.map { it.size })
        assertEquals(total, api.rowsFor(SyncCollections.ANDROID_NOTE).size)
        assertEquals(total, meta.load()!!.records[SyncCollections.ANDROID_NOTE]!!.size)
        assertTrue(api.pushedBatches.flatten().all { it.collection == SyncCollections.ANDROID_NOTE && !it.deleted })
    }

    @Test
    fun `pull failure and push failure keep local data and metadata without marking success`() {
        seedLocalBaseline()
        val lastSyncedBefore = meta.load()!!.lastSyncedAt

        // 拉取失败（网络）：不修改任何本地/元数据
        api.pullFailure = ApiOutcome.Failure("网络不可用，请检查网络后重试", retryable = true)
        repo.updateSession("s1") { it.copy(title = "本地修改", updatedAt = 4_000L) }
        now = 50_000L
        val pullFailed = sync()
        assertFalse(pullFailed.success)
        assertTrue(pullFailed.retryable)
        assertEquals("本地修改", repo.session("s1")!!.title)
        assertEquals(lastSyncedBefore, meta.load()!!.lastSyncedAt)
        api.pullFailure = null

        // 推送失败：本机修改保持 dirty（未写快照），下一轮重试成功
        api.pushFailure = ApiOutcome.Failure("账号服务暂时不可用，请稍后重试", retryable = true)
        val pushFailed = sync()
        assertFalse(pushFailed.success)
        assertTrue(pushFailed.retryable)
        assertEquals(lastSyncedBefore, meta.load()!!.lastSyncedAt)
        assertEquals("本地修改", repo.session("s1")!!.title)
        // 会话的新快照未写入（仍为旧的 2000/hash）
        val snapshotAfterFailure = meta.load()!!.records[SyncCollections.ANDROID_SESSION]!!["s1"]!!
        assertEquals(2_000L, snapshotAfterFailure.clientUpdatedAt)

        api.pushFailure = null
        val recovered = sync()
        assertTrue(recovered.success)
        assertEquals("本地修改", api.row(SyncCollections.ANDROID_SESSION, "s1")!!.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
        assertEquals(4_000L, api.row(SyncCollections.ANDROID_SESSION, "s1")!!.clientUpdatedAtMs)
        assertEquals(now, meta.load()!!.lastSyncedAt)
    }
}
