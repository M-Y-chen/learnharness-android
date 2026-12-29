package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewPrefs
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.review.ReviewTime
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.Fsrs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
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
 * 同步引擎的复习数据支持（SPEC §2 同步测试要求）：
 * 双端新增/更新/删除、远端较新采用、本地未保存 settings 不覆盖远端、远端 deleted 不复活、
 * settings savedAt 门槛与远端 tombstone 忽略、schemaVersion 过高不应用、账号清理。
 */
class SyncEngineReviewTest {

    private lateinit var root: File
    private lateinit var reviewDir: File
    private lateinit var repo: LearnRepository
    private lateinit var reviewStore: ReviewStore
    private lateinit var settings: SettingsHolder
    private lateinit var meta: InMemorySyncMetaStore
    private lateinit var api: FakeSyncApi
    private var now = 1_800_000_000_000L
    private val json = Json { encodeDefaults = true; explicitNulls = true }
    private val settingsJson = Json { encodeDefaults = true; explicitNulls = false }

    private val today: String get() = Fsrs.studyDay(now)
    private val tomorrow: String get() = Fsrs.addDays(today, 1)

    @Before
    fun setUp() {
        root = Files.createTempDirectory("sync-review-test").toFile()
        reviewDir = File(root, "review")
        repo = LearnRepository(File(root, "data"), clock = { now })
        reviewStore = ReviewStore(reviewDir, clock = { now })
        settings = SettingsHolder()
        meta = InMemorySyncMetaStore(SyncMeta(userId = "u1"))
        api = FakeSyncApi()
    }

    @After
    fun tearDown() {
        root.deleteRecursively()
    }

    private fun engine(): SyncEngine = SyncEngine(
        repository = repo,
        metaStore = meta,
        settingsProvider = { settings.settings },
        applySettings = { settings.apply(it) },
        clock = { now },
        ioDispatcher = Dispatchers.Unconfined,
        reviewStore = reviewStore,
    )

    private fun sync(expectedUserId: String = "u1"): SyncRunResult = runBlocking { engine().sync(api, expectedUserId) }

    private fun note(
        id: String,
        title: String = "要点$id",
        content: String = "内容$id",
        sessionId: String = "s1",
        sessionTitle: String = "会话一",
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 1_000L,
        title = title,
        content = content,
        createdAt = 1_000L,
        updatedAt = 1_000L,
    )

    private fun notes(count: Int): List<NotePoint> = (1..count).map { note("n$it") }

    private fun item(
        id: String,
        origin: String = ReviewLimits.ORIGIN_DESKTOP,
        title: String = "标题",
        content: String = "内容",
        updatedAtMs: Long,
        createdAtMs: Long = updatedAtMs,
        dueDay: String = tomorrow,
        sourceSessionId: String? = null,
        sourceTitle: String? = null,
        suspended: Boolean = false,
        snoozeUntil: String? = null,
        history: List<ReviewHistoryEntry> = emptyList(),
    ): ReviewItem {
        val sourceId = when (origin) {
            ReviewLimits.ORIGIN_ANDROID -> id.removePrefix("android:note:")
            else -> id.removePrefix("desktop:graph:")
        }
        return ReviewItem(
            id = id,
            origin = origin,
            sourceId = sourceId,
            sourceSessionId = sourceSessionId,
            sourceTitle = sourceTitle,
            title = title,
            content = content,
            createdAt = ReviewTime.iso(createdAtMs),
            updatedAt = ReviewTime.iso(updatedAtMs),
            fsrs = Fsrs.createCard(dueDay, updatedAtMs),
            suspended = suspended,
            snoozeUntil = snoozeUntil,
            history = history,
        )
    }

    private fun remoteItem(item: ReviewItem, ts: Long = item.updatedAtMs, deleted: Boolean = false): RemoteRecord =
        RemoteRecord(
            collection = SyncCollections.SHARED_REVIEW_ITEM,
            recordId = item.id,
            payload = if (deleted) null else json.encodeToJsonElement(ReviewItem.serializer(), item),
            deleted = deleted,
            clientUpdatedAtMs = ts,
        )

    private fun settingsPayload(settings: ReviewSettings): kotlinx.serialization.json.JsonElement =
        settingsJson.encodeToJsonElement(ReviewSettings.serializer(), settings.normalized())

    private fun remoteSettings(
        settings: ReviewSettings,
        ts: Long,
        deleted: Boolean = false,
    ): RemoteRecord = RemoteRecord(
        collection = SyncCollections.SHARED_REVIEW_SETTINGS,
        recordId = SyncCollections.SETTINGS_RECORD_ID,
        payload = if (deleted) null else settingsPayload(settings),
        deleted = deleted,
        clientUpdatedAtMs = ts,
    )

    private fun pushedFor(collection: String, id: String? = null): List<PushRecord> =
        api.pushedBatches.flatten().filter { it.collection == collection && (id == null || it.recordId == id) }

    private fun rowPayload(collection: String, id: String): JsonObject =
        api.row(collection, id)!!.payload!!.jsonObject

    // -----------------------------------------------------------------------
    // 推送
    // -----------------------------------------------------------------------

    @Test
    fun `local review items and saved settings are pushed with full payload and snapshots recorded`() {
        reviewStore.reconcileWithSources(listOf(note("n1", sessionTitle = ""), note("n2")), now)
        val settingsToSave = ReviewSettings(
            quiz = QuizPrefs(difficulty = Difficulty.CHALLENGE, probeCount = 5, checkCount = 2, perPointCount = 4, practiceCount = 7),
            review = ReviewPrefs(autoEnroll = true, reminderEnabled = true, reminderTime = "07:30", dailyNewLimit = 15),
            overrides = mapOf(
                "android:note:n1" to Override(questionCount = 6, difficulty = null),
                "desktop:graph:g1" to Override(questionCount = 3, difficulty = Difficulty.BASIC),
            ),
        )
        assertNotNull(reviewStore.saveSettings(settingsToSave, now))

        val result = sync()

        assertTrue(result.success)
        assertTrue(result.reviewChanged.not())
        val itemId = ReviewSources.itemIdFor("n1")
        val row = api.row(SyncCollections.SHARED_REVIEW_ITEM, itemId)!!
        assertFalse(row.deleted)
        assertEquals(now, row.clientUpdatedAtMs)
        val payload = row.payload!!.jsonObject
        // 完整字段集（显式 null，即使值为空）
        val expectedKeys = setOf(
            "schemaVersion", "id", "origin", "sourceId", "sourceSessionId", "sourceTitle", "title", "content",
            "createdAt", "updatedAt", "fsrs", "suspended", "snoozeUntil", "history",
        )
        assertEquals(expectedKeys, payload.keys)
        assertEquals("android:note:n1", payload["id"]!!.jsonPrimitive.content)
        assertEquals("android", payload["origin"]!!.jsonPrimitive.content)
        assertEquals("n1", payload["sourceId"]!!.jsonPrimitive.content)
        // 空 sessionTitle → sourceTitle 显式 null（不是省略）
        assertTrue(payload.containsKey("sourceTitle"))
        assertEquals(JsonNull, payload["sourceTitle"])
        assertTrue(payload.containsKey("snoozeUntil"))
        assertEquals(JsonNull, payload["snoozeUntil"])
        val secondPayload = rowPayload(SyncCollections.SHARED_REVIEW_ITEM, ReviewSources.itemIdFor("n2"))
        assertEquals("会话一", secondPayload["sourceTitle"]!!.jsonPrimitive.content)
        // updatedAt 与 client_updated_at 一致（同一 ms）
        assertEquals(ReviewTime.iso(now), payload["updatedAt"]!!.jsonPrimitive.content)
        val fsrs = payload["fsrs"]!!.jsonObject
        assertEquals(
            setOf(
                "due", "stability", "difficulty", "elapsed_days", "scheduled_days", "reps", "lapses",
                "learning_steps", "state", "last_review", "dueDay",
            ),
            fsrs.keys,
        )
        assertTrue(fsrs.containsKey("last_review"))
        assertEquals(JsonNull, fsrs["last_review"])
        assertEquals(tomorrow, fsrs["dueDay"]!!.jsonPrimitive.content)

        // 设置 payload：完整字段、无 savedAt、override 未设置字段省略
        val settingsRow = api.row(SyncCollections.SHARED_REVIEW_SETTINGS, SyncCollections.SETTINGS_RECORD_ID)!!
        assertFalse(settingsRow.deleted)
        assertEquals(now, settingsRow.clientUpdatedAtMs)
        val sp = settingsRow.payload!!.jsonObject
        assertEquals(setOf("schemaVersion", "quiz", "review", "overrides"), sp.keys)
        assertFalse("savedAt 不进云端 payload", sp.toString().contains("savedAt"))
        assertEquals("07:30", sp["review"]!!.jsonObject["reminderTime"]!!.jsonPrimitive.content)
        val overrides = sp["overrides"]!!.jsonObject
        val n1Override = overrides["android:note:n1"]!!.jsonObject
        assertEquals(setOf("questionCount"), n1Override.keys)
        val g1Override = overrides["desktop:graph:g1"]!!.jsonObject
        assertEquals(setOf("questionCount", "difficulty"), g1Override.keys)

        // 快照记录
        val loadedMeta = meta.load()!!
        val itemSnapshot = loadedMeta.records[SyncCollections.SHARED_REVIEW_ITEM]!![itemId]!!
        assertFalse(itemSnapshot.deleted)
        assertEquals(now, itemSnapshot.clientUpdatedAt)
        assertEquals(SyncHashing.hashElement(payload), itemSnapshot.hash)
        assertFalse(loadedMeta.records[SyncCollections.SHARED_REVIEW_SETTINGS]!!["settings"]!!.deleted)

        // 再同步：无变化 → 不重复推送
        val pushCallsBefore = api.pushCalls
        val secondRun = sync()
        assertTrue(secondRun.success)
        assertEquals(pushCallsBefore, api.pushCalls)
    }

    @Test
    fun `scoring and snooze updates are pushed with matching updatedAt timestamp`() {
        reviewStore.reconcileWithSources(listOf(note("n1")), now)
        sync()
        val id = ReviewSources.itemIdFor("n1")
        now += 60_000
        // 评分（新卡第一次评分，当前 dueDay=明天 → 用 rate 后 updatedAt=now）
        val result = reviewStore.rate(id, 3, 2, 1, "session-1", nowMs = now)
        assertNotNull(result)
        assertEquals(ReviewTime.iso(now), result!!.item.updatedAt)

        val push = sync()
        assertTrue(push.success)
        val row = api.row(SyncCollections.SHARED_REVIEW_ITEM, id)!!
        assertEquals(now, row.clientUpdatedAtMs)
        val payload = row.payload!!.jsonObject
        assertEquals(ReviewTime.iso(now), payload["updatedAt"]!!.jsonPrimitive.content)
        val history = payload["history"] as kotlinx.serialization.json.JsonArray
        assertEquals(1, history.size)
        val entry = history[0].jsonObject
        assertEquals("session-1", entry["sessionId"]!!.jsonPrimitive.content)
        assertEquals("3", entry["rating"]!!.jsonPrimitive.content)
        assertEquals("2", entry["questionCount"]!!.jsonPrimitive.content)
        assertEquals("1", entry["correctCount"]!!.jsonPrimitive.content)
        assertEquals(tomorrow, entry["dueBefore"]!!.jsonPrimitive.content)
        assertEquals(result.nextDueDay, entry["dueAfter"]!!.jsonPrimitive.content)
        assertEquals(result.nextDueDay, payload["fsrs"]!!.jsonObject["dueDay"]!!.jsonPrimitive.content)
    }

    // -----------------------------------------------------------------------
    // 拉取 / LWW / tombstone
    // -----------------------------------------------------------------------

    @Test
    fun `remote review items are adopted on first pull and then a remote tombstone removes and suppresses them`() {
        val remoteDesktop = item(
            id = "desktop:graph:n_x",
            title = "桌面知识点",
            content = "桌面内容",
            updatedAtMs = now + 5_000,
            dueDay = "2027-01-03",
            sourceTitle = "桌面会话",
        )
        val remoteAndroid = item(
            id = "android:note:n9",
            origin = ReviewLimits.ORIGIN_ANDROID,
            title = "手机知识点",
            updatedAtMs = now + 6_000,
            sourceSessionId = "s9",
            sourceTitle = "手机会话",
        )
        api.seed(remoteItem(remoteDesktop))
        api.seed(remoteItem(remoteAndroid))

        val first = sync()
        assertTrue(first.success)
        assertTrue(first.reviewChanged)
        // 原样保存（不改写字段/updatedAt）
        assertEquals(remoteDesktop, reviewStore.currentState().items["desktop:graph:n_x"])
        assertEquals(remoteAndroid, reviewStore.currentState().items["android:note:n9"])
        assertEquals(now + 5_000, reviewStore.currentState().items["desktop:graph:n_x"]!!.updatedAtMs)
        // 不应把远端刚拉到的条目回推（hash 稳定）或发 tombstone
        assertTrue(pushedFor(SyncCollections.SHARED_REVIEW_ITEM).isEmpty())
        val snapshots = meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!!
        assertEquals(2, snapshots.size)
        assertFalse(snapshots["desktop:graph:n_x"]!!.deleted)

        // 远端删除桌面条目（较新 tombstone）→ 采用：移除 + suppressed
        api.remotePut(RemoteRecord(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:n_x", null, true, now + 10_000))
        val second = sync()
        assertTrue(second.success)
        assertTrue(second.reviewChanged)
        assertNull(reviewStore.currentState().items["desktop:graph:n_x"])
        assertTrue("desktop:graph:n_x" in reviewStore.currentState().suppressedIds)
        assertTrue(meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!!["desktop:graph:n_x"]!!.deleted)
        assertEquals(1, reviewStore.currentState().items.size)
        // 已删除的条目不会被本机再次推送 tombstone；也未复活
        val pushedDeleted = pushedFor(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:n_x")
        assertTrue(pushedDeleted.isEmpty())
        assertTrue(api.row(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:n_x")!!.deleted)

        // 再次同步：tombstone 不复活；不推送
        val pushCallsBefore = api.pushCalls
        val third = sync()
        assertTrue(third.success)
        assertNull(reviewStore.currentState().items["desktop:graph:n_x"])
        assertEquals(pushCallsBefore, api.pushCalls)
    }

    @Test
    fun `first pull of a tombstone with no local snapshot only records meta and suppresses without pushing`() {
        api.seed(RemoteRecord(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:gone", null, true, now + 1_000))
        val result = sync()
        assertTrue(result.success)
        assertTrue(result.reviewChanged)
        assertTrue("desktop:graph:gone" in reviewStore.currentState().suppressedIds)
        assertNull(reviewStore.currentState().items["desktop:graph:gone"])
        val snapshot = meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!!["desktop:graph:gone"]!!
        assertTrue(snapshot.deleted)
        assertEquals(now + 1_000, snapshot.clientUpdatedAt)
        assertTrue("首次拉取到 tombstone 不推任何 review 行", pushedFor(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:gone").isEmpty())

        // 再次同步：仍不推
        val pushCallsBefore = api.pushCalls
        sync()
        assertEquals(pushCallsBefore, api.pushCalls)
        assertTrue(api.row(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:gone")!!.deleted)
    }

    @Test
    fun `remote newer item wins by LWW and locally newer item is pushed`() {
        // 本地条目 A（旧）：ts = now
        val localA = item("desktop:graph:a", title = "本地旧", updatedAtMs = now)
        reviewStore.applyRemoteItem(localA)
        // 本地条目 B（新）：ts = now + 8_000
        val localB = item("desktop:graph:b", title = "本地新", updatedAtMs = now + 8_000)
        reviewStore.applyRemoteItem(localB)
        // 远端 A 较新（+5_000）；远端 B 较旧（+1_000 但真实 ts 小于本地）
        api.seed(remoteItem(item("desktop:graph:a", title = "远端新", updatedAtMs = now + 5_000)))
        api.seed(remoteItem(item("desktop:graph:b", title = "远端旧", updatedAtMs = now + 1_000), ts = now + 1_000))

        val result = sync()
        assertTrue(result.success)
        assertTrue(result.reviewChanged)
        val state = reviewStore.currentState()
        assertEquals("远端新", state.items["desktop:graph:a"]!!.title)
        assertEquals(now + 5_000, state.items["desktop:graph:a"]!!.updatedAtMs)
        assertEquals("本地新", state.items["desktop:graph:b"]!!.title)
        assertEquals(now + 8_000, state.items["desktop:graph:b"]!!.updatedAtMs)
        assertTrue("A 采用远端后无需回推", pushedFor(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:a").isEmpty())
        val pushedB = pushedFor(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:b").single()
        assertEquals(now + 8_000, pushedB.clientUpdatedAtMs)
        assertEquals("本地新", pushedB.payload!!.jsonObject["title"]!!.jsonPrimitive.content)
    }

    @Test
    fun `local removal pushes tombstone and is not re-pushed or resurrected on later syncs`() {
        reviewStore.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        sync()
        val id = ReviewSources.itemIdFor("n1")
        assertNotNull(api.row(SyncCollections.SHARED_REVIEW_ITEM, id))

        now += 30_000
        assertTrue(reviewStore.removeItem(id))
        assertTrue(id in reviewStore.currentState().suppressedIds)
        val result = sync()
        assertTrue(result.success)
        val row = api.row(SyncCollections.SHARED_REVIEW_ITEM, id)!!
        assertTrue(row.deleted)
        assertNull(row.payload)
        assertEquals(now, row.clientUpdatedAtMs)
        assertTrue(meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!![id]!!.deleted)
        // n2 未受影响
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, ReviewSources.itemIdFor("n2"))!!.deleted)

        val pushCallsBefore = api.pushCalls
        sync()
        assertEquals(pushCallsBefore, api.pushCalls)
        assertNull(reviewStore.currentState().items[id])
        assertTrue(id in reviewStore.currentState().suppressedIds)
    }

    @Test
    fun `remote high schema version item is not applied and reported`() {
        val v2 = item("desktop:graph:future", title = "未来版本", updatedAtMs = now + 5_000).copy(schemaVersion = 2)
        api.seed(remoteItem(v2))
        val result = sync()
        assertTrue(result.success)
        assertFalse(result.reviewChanged)
        assertNull(reviewStore.currentState().items["desktop:graph:future"])
        assertNull(meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]?.get("desktop:graph:future"))
        assertTrue(result.summary.recordErrors.any { it.contains("版本过高") })
        // 不覆盖本地、不推 tombstone
        assertTrue(pushedFor(SyncCollections.SHARED_REVIEW_ITEM).isEmpty())
        assertNotNull(api.row(SyncCollections.SHARED_REVIEW_ITEM, "desktop:graph:future"))
    }

    @Test
    fun `remote item whose id mismatches record id is skipped`() {
        val mismatched = item("desktop:graph:other", updatedAtMs = now + 5_000)
        api.seed(
            RemoteRecord(
                SyncCollections.SHARED_REVIEW_ITEM,
                "desktop:graph:expected",
                json.encodeToJsonElement(ReviewItem.serializer(), mismatched),
                false,
                now + 5_000,
            ),
        )
        val result = sync()
        assertTrue(result.success)
        assertTrue(reviewStore.currentState().items.isEmpty())
        assertTrue(result.summary.recordErrors.any { it.contains("id 与记录不一致") })
    }

    // -----------------------------------------------------------------------
    // settings
    // -----------------------------------------------------------------------

    @Test
    fun `unsaved local review settings adopt remote without overwriting the cloud`() {
        val remote = ReviewSettings(
            quiz = QuizPrefs(difficulty = Difficulty.STANDARD, probeCount = 6, checkCount = 3, perPointCount = 4, practiceCount = 8),
            review = ReviewPrefs(autoEnroll = false, reminderEnabled = true, reminderTime = "06:45", dailyNewLimit = 12),
        )
        api.seed(remoteSettings(remote, ts = now + 2_000))

        val result = sync()
        assertTrue(result.success)
        assertTrue(result.reviewChanged)
        val state = reviewStore.currentState()
        assertEquals(remote.normalized(), state.settings)
        assertEquals(now + 2_000, state.settingsSavedAt)
        // 无本地保存：不推送
        assertTrue(pushedFor(SyncCollections.SHARED_REVIEW_SETTINGS).isEmpty())
        assertEquals(now + 2_000, api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!.clientUpdatedAtMs)
    }

    @Test
    fun `local saved settings are pushed and newer remote settings win by LWW`() {
        val local = ReviewSettings(
            quiz = QuizPrefs(difficulty = Difficulty.BASIC, probeCount = 2),
            review = ReviewPrefs(reminderTime = "21:15"),
        )
        reviewStore.saveSettings(local, now)
        sync()
        val pushed = pushedFor(SyncCollections.SHARED_REVIEW_SETTINGS).single()
        api.pushedBatches.clear()
        assertEquals(now, pushed.clientUpdatedAtMs)
        assertEquals("21:15", pushed.payload!!.jsonObject["review"]!!.jsonObject["reminderTime"]!!.jsonPrimitive.content)
        val sp = rowPayload(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")
        assertEquals("basic", sp["quiz"]!!.jsonObject["difficulty"]!!.jsonPrimitive.content)

        // 远端较新 → 采用，settingsSavedAt = 远端时间
        now += 100_000
        val remote = ReviewSettings(
            quiz = QuizPrefs(difficulty = Difficulty.CHALLENGE, probeCount = 7),
            review = ReviewPrefs(reminderTime = "05:30", dailyNewLimit = 33),
        )
        val remoteTs = now + 5_000
        api.remotePut(remoteSettings(remote, ts = remoteTs))
        val adopted = sync()
        assertTrue(adopted.reviewChanged)
        val state = reviewStore.currentState()
        assertEquals(Difficulty.CHALLENGE, state.settings.quiz.difficulty)
        assertEquals(7, state.settings.quiz.probeCount)
        assertEquals("05:30", state.settings.review.reminderTime)
        assertEquals(33, state.settings.review.dailyNewLimit)
        assertEquals(remoteTs, state.settingsSavedAt)
        assertTrue("采用远端后不回推", pushedFor(SyncCollections.SHARED_REVIEW_SETTINGS).isEmpty())

        // 本地更新（savedAt 更晚）→ 推送本地，远端较旧设置被覆盖
        now = remoteTs + 10_000
        val localNewer = state.settings.copy(review = state.settings.review.copy(reminderTime = "22:00"))
        reviewStore.saveSettings(localNewer, now)
        val pushed2 = sync()
        assertTrue(pushed2.success)
        assertEquals(now, api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!.clientUpdatedAtMs)
        assertEquals("22:00", rowPayload(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")["review"]!!.jsonObject["reminderTime"]!!.jsonPrimitive.content)
        assertEquals(now, reviewStore.currentState().settingsSavedAt)
    }

    @Test
    fun `after adopting a future-dated remote settings row a local save still wins and is pushed`() {
        // 本机首次保存并推送
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "08:00")), now)
        sync()
        assertEquals(now, api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!.clientUpdatedAtMs)

        // 远端（另一台设备）写入更新的设置（远端时钟比本机快）
        val remoteTs = now + 500_000
        val remote = ReviewSettings(review = ReviewPrefs(reminderTime = "09:00", dailyNewLimit = 30))
        api.remotePut(remoteSettings(remote, ts = remoteTs))
        val adopted = sync()
        assertTrue(adopted.success)
        assertTrue(adopted.reviewChanged)
        assertEquals("09:00", reviewStore.currentState().settings.review.reminderTime)
        assertEquals(remoteTs, reviewStore.currentState().settingsSavedAt)

        // 本机时钟仍停在 now（落后远端时间），用户改设置 → settingsSavedAt = remoteTs+1（不是 now）→ 必赢
        val local = ReviewSettings(review = ReviewPrefs(reminderTime = "09:30", dailyNewLimit = 25))
        reviewStore.saveSettings(local, now)
        assertEquals(remoteTs + 1, reviewStore.currentState().settingsSavedAt)

        val pushed = sync()
        assertTrue(pushed.success)
        val row = api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!
        assertFalse(row.deleted)
        assertEquals(remoteTs + 1, row.clientUpdatedAtMs)
        val sp = row.payload!!.jsonObject
        assertEquals("09:30", sp["review"]!!.jsonObject["reminderTime"]!!.jsonPrimitive.content)
        assertEquals("25", sp["review"]!!.jsonObject["dailyNewLimit"]!!.jsonPrimitive.content)
        // 再同步：本地设置不被旧远端覆盖
        val again = sync()
        assertTrue(again.success)
        assertEquals("09:30", reviewStore.currentState().settings.review.reminderTime)
        assertEquals(remoteTs + 1, reviewStore.currentState().settingsSavedAt)
        assertTrue("本地已与云端一致，无需再推", pushedFor(SyncCollections.SHARED_REVIEW_SETTINGS).none { it.clientUpdatedAtMs > remoteTs + 1 })
    }

    @Test
    fun `remote review settings tombstone is ignored locally and not re-pushed automatically`() {
        val local = ReviewSettings(review = ReviewPrefs(reminderTime = "09:20"))
        reviewStore.saveSettings(local, now)
        sync()
        api.pushedBatches.clear()
        now += 50_000
        api.remotePut(RemoteRecord(SyncCollections.SHARED_REVIEW_SETTINGS, "settings", null, true, now + 1_000))

        val result = sync()
        assertTrue(result.success)
        // 本地设置保留、未被 tombstone 覆盖；settingsSavedAt 不变
        assertEquals("09:20", reviewStore.currentState().settings.review.reminderTime)
        assertEquals(now - 50_000, reviewStore.currentState().settingsSavedAt)
        assertTrue(meta.load()!!.records[SyncCollections.SHARED_REVIEW_SETTINGS]!!["settings"]!!.deleted)
        // 不自动回推
        assertTrue(pushedFor(SyncCollections.SHARED_REVIEW_SETTINGS).isEmpty())
        assertTrue(api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!.deleted)
        // 之后用户显式保存（savedAt > tombstone 时间）→ 可重新推送复活
        now += 10_000
        reviewStore.saveSettings(local.copy(review = local.review.copy(reminderTime = "09:30")), now)
        val revived = sync()
        assertTrue(revived.success)
        val row = api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!
        assertFalse(row.deleted)
        assertEquals(now, row.clientUpdatedAtMs)
    }

    @Test
    fun `remote review settings with high schema version are not applied`() {
        val payload = kotlinx.serialization.json.buildJsonObject {
            put("schemaVersion", kotlinx.serialization.json.JsonPrimitive(2))
            put("quiz", kotlinx.serialization.json.buildJsonObject { put("difficulty", kotlinx.serialization.json.JsonPrimitive("challenge")) })
            put("review", kotlinx.serialization.json.buildJsonObject { put("reminderTime", kotlinx.serialization.json.JsonPrimitive("04:00")) })
            put("overrides", kotlinx.serialization.json.JsonObject(emptyMap()))
        }
        api.seed(RemoteRecord(SyncCollections.SHARED_REVIEW_SETTINGS, "settings", payload, false, now + 3_000))
        val result = sync()
        assertTrue(result.success)
        assertEquals(ReviewSettings(), reviewStore.currentState().settings)
        assertEquals(0L, reviewStore.currentState().settingsSavedAt)
        assertTrue(result.summary.recordErrors.any { it.contains("版本过高") })
        assertNull(meta.load()!!.records[SyncCollections.SHARED_REVIEW_SETTINGS]?.get("settings"))
    }

    // -----------------------------------------------------------------------
    // 损坏恢复（F6 数据保护：绝不把不可读 state 当成“全部删除”推 tombstone）
    // -----------------------------------------------------------------------

    @Test
    fun `corrupt main with valid backup recovers previous version and does not tombstone cloud`() {
        reviewStore.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:15")), now + 1_000)
        val firstSync = sync()
        assertTrue(firstSync.success)
        val id1 = ReviewSources.itemIdFor("n1")
        val id2 = ReviewSources.itemIdFor("n2")
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id1)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id2)!!.deleted)
        // 第二次写盘后 .bak = reconcile 之后、保存设置之前的版本（含 2 个条目）
        assertTrue(File(reviewDir, "state.json.bak").isFile)
        File(reviewDir, "state.json").writeText("{not-json")

        // 新实例模拟重启：主损坏 → 回退 .bak，不算损坏恢复（不设标记）
        reviewStore = ReviewStore(reviewDir, clock = { now })
        val recovered = reviewStore.load()
        assertEquals(2, recovered.items.size)
        assertFalse("有可用备份时不算损坏恢复", reviewStore.hasRecoveryPending())

        val result = sync()
        assertTrue(result.success)
        // 远端条目保持 live；没有 review tombstone
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id1)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id2)!!.deleted)
        assertTrue(pushedFor(SyncCollections.SHARED_REVIEW_ITEM).none { it.deleted })
        // 设置也仍为云端版本（回退版本 savedAt=0 → 采用远端）
        assertEquals("09:15", reviewStore.currentState().settings.review.reminderTime)
        // 本地条目完整
        assertTrue(reviewStore.currentState().items.containsKey(id1))
        assertTrue(reviewStore.currentState().items.containsKey(id2))
        // 备份可继续正常同步（快照仍对齐）
        assertFalse(meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!![id1]!!.deleted)
    }

    @Test
    fun `corrupt main and backup forgets snapshots and repulls cloud instead of pushing tombstones`() {
        reviewStore.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:15")), now + 1_000)
        sync()
        val id1 = ReviewSources.itemIdFor("n1")
        val id2 = ReviewSources.itemIdFor("n2")
        assertNotNull(meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!![id1])
        // 让 .bak 存在（第二次设置写入）
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:20")), now + 2_000)
        sync()
        assertTrue(File(reviewDir, "state.json").isFile)
        assertTrue(File(reviewDir, "state.json.bak").isFile)
        // 主 + 备同时损坏
        File(reviewDir, "state.json").writeText("{broken")
        File(reviewDir, "state.json.bak").writeText("{also-broken")

        // 新实例模拟重启：加载即检测到损坏 → 空状态 + 恢复标记（不是“全部删除”）
        reviewStore = ReviewStore(reviewDir, clock = { now })
        assertTrue(reviewStore.hasRecoveryPending())
        assertTrue(File(reviewDir, "state.recovery").isFile)
        // 恢复期间 reconcile 不自动新建条目（避免覆盖远端 FSRS）；手动加入仍可用
        reviewStore.reconcileWithSources(listOf(note("n1"), note("n2"), note("n3")), now + 3_000)
        assertTrue("恢复待处理期间不应自动入队", reviewStore.currentState().items.isEmpty())

        val pushBatchesBefore = api.pushedBatches.size
        val result = sync()
        assertTrue(result.success)
        assertTrue("恢复轮应触发调用方刷新", result.reviewChanged)

        // 云端 review 条目/设置保持 live，未被 tombstone
        assertFalse("不可读 state 不得导致云端 review 条目被删除", api.row(SyncCollections.SHARED_REVIEW_ITEM, id1)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id2)!!.deleted)
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!.deleted)
        // 没有推送任何 review tombstone
        val newPushes = api.pushedBatches.drop(pushBatchesBefore).flatten()
        assertTrue(
            "恢复轮不应发 review tombstone：${newPushes.filter { it.collection.startsWith("shared.review_") }}",
            newPushes.none { it.collection == SyncCollections.SHARED_REVIEW_ITEM && it.deleted },
        )
        // 本地从云端回填（条目 + 设置）
        assertTrue(reviewStore.currentState().items.containsKey(id1))
        assertTrue(reviewStore.currentState().items.containsKey(id2))
        assertEquals("09:20", reviewStore.currentState().settings.review.reminderTime)
        assertEquals(now + 2_000, reviewStore.currentState().settingsSavedAt)
        // 快照已按远端重建、恢复标记已消费；后续同步正常
        assertFalse(reviewStore.hasRecoveryPending())
        assertFalse(File(reviewDir, "state.recovery").isFile)
        assertFalse(meta.load()!!.records[SyncCollections.SHARED_REVIEW_ITEM]!![id1]!!.deleted)
        val pushCallsBefore = api.pushCalls
        val next = sync()
        assertTrue(next.success)
        assertEquals("回填后与云端一致，无需再推", pushCallsBefore, api.pushCalls)
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id1)!!.deleted)

        // 恢复完成后，ViewModel 会 reconcile：未在云端的本地新来源 n3 按 new（次日）补建，不影响已回填条目
        reviewStore.reconcileWithSources(listOf(note("n1"), note("n2"), note("n3")), now + 10_000)
        val n3 = reviewStore.currentState().items[ReviewSources.itemIdFor("n3")]!!
        assertEquals(tomorrow, n3.dueDay)
        assertEquals("已回填条目的 FSRS 不被重建覆盖", "09:20", reviewStore.currentState().settings.review.reminderTime)
    }

    @Test
    fun `failed pull keeps recovery marker so next sync still protects cloud`() {
        reviewStore.reconcileWithSources(listOf(note("n1")), now)
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:15")), now + 1_000)
        sync()
        val id1 = ReviewSources.itemIdFor("n1")
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:20")), now + 2_000)
        sync()
        File(reviewDir, "state.json").writeText("{broken")
        File(reviewDir, "state.json.bak").writeText("{also-broken")
        reviewStore = ReviewStore(reviewDir, clock = { now })
        assertTrue(reviewStore.hasRecoveryPending())

        api.pullFailure = ApiOutcome.Failure("网络不可用", retryable = true)
        val failed = sync()
        assertFalse(failed.success)
        assertTrue("pull 失败时必须保留恢复标记", reviewStore.hasRecoveryPending())
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id1)!!.deleted)
        assertTrue(api.pushedBatches.flatten().none { it.collection == SyncCollections.SHARED_REVIEW_ITEM && it.deleted })

        api.pullFailure = null
        val recovered = sync()
        assertTrue(recovered.success)
        assertTrue(recovered.reviewChanged)
        assertFalse(reviewStore.hasRecoveryPending())
        assertTrue(reviewStore.currentState().items.containsKey(id1))
        assertFalse(api.row(SyncCollections.SHARED_REVIEW_ITEM, id1)!!.deleted)
    }

    // -----------------------------------------------------------------------
    // 账号清理
    // -----------------------------------------------------------------------

    @Test
    fun `cleared review data on a fresh account binding pushes nothing old`() {
        reviewStore.reconcileWithSources(notes(2), now)
        reviewStore.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "10:10")), now)
        sync()
        assertNotNull(api.row(SyncCollections.SHARED_REVIEW_ITEM, ReviewSources.itemIdFor("n1")))

        // 换号：清空本地 review/repo/settings/meta（与 AppContainer/AccountManager 的清理一致）
        reviewStore.clearAll()
        repo.clearAll()
        settings.settings = ModelSettings()
        meta.meta = SyncMeta(userId = "u2")
        api = FakeSyncApi()
        val result = sync("u2")
        assertTrue(result.success)
        assertTrue(reviewStore.currentState().items.isEmpty())
        assertEquals(0L, reviewStore.currentState().settingsSavedAt)
        assertTrue(api.pushedBatches.flatten().filter { it.collection.startsWith("shared.review_") }.isEmpty())
        assertTrue(api.rowsFor(SyncCollections.SHARED_REVIEW_ITEM).isEmpty())
    }
}
