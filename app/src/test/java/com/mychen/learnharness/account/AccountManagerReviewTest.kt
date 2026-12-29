package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewPrefs
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.review.ReviewTime
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.Fsrs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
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
import java.util.concurrent.TimeUnit

/**
 * 账号/同步与复习数据整合（真实 OkHttp + 内存 Supabase）：
 * 首次登录合并摘要包含 review 条目/设置 → 推送；换号清空 review 且不串号、拉取新账号 review；
 * 清空本地数据不删云端、重新登录可恢复 review；远端采用后回调 onReviewApplied。
 */
class AccountManagerReviewTest {

    private lateinit var server: FakeSupabaseServer
    private lateinit var scope: CoroutineScope
    private lateinit var device: Device
    private var now = 1_800_000_000_000L

    private class Device(val clock: () -> Long) {
        val dir: File = Files.createTempDirectory("account-review-device").toFile()
        val repo: LearnRepository = LearnRepository(File(dir, "data"), clock = clock)
        val reviewStore: ReviewStore = ReviewStore(File(dir, "review"), clock = clock)
        var settings: ModelSettings = ModelSettings()
        val meta = InMemorySyncMetaStore()
        val tokens = InMemoryTokenStore()
        val vaultStore = InMemoryVaultStore()
        var reviewApplied = 0

        fun clearLocal() {
            repo.clearAll()
            settings = ModelSettings()
            reviewStore.clearAll()
        }

        fun delete() {
            dir.deleteRecursively()
        }
    }

    private val createdDevices = ArrayList<Device>()

    @Before
    fun setUp() {
        server = FakeSupabaseServer()
        server.start()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        device = newDevice()
    }

    @After
    fun tearDown() {
        scope.cancel()
        server.shutdown()
        createdDevices.forEach { it.delete() }
    }

    private fun newDevice(): Device = Device { now }.also { createdDevices += it }

    private fun testClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private fun manager(dev: Device = device): AccountManager = AccountManager(
        config = SupabaseConfig(server.baseUrl(), "anon-test-key"),
        repository = dev.repo,
        settingsProvider = { dev.settings },
        applySettings = { dev.settings = it },
        clearLocalState = { dev.clearLocal() },
        metaStore = dev.meta,
        tokenStore = dev.tokens,
        vaultStore = dev.vaultStore,
        scope = scope,
        ioDispatcher = Dispatchers.IO,
        clock = { now },
        reviewStore = dev.reviewStore,
        onReviewApplied = { dev.reviewApplied++ },
        httpClient = testClient(),
    )

    private fun sampleNote(id: String = "s1:n1", sessionId: String = "s1") = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = "旧课",
        sessionCreatedAt = 1_000L,
        title = "贝叶斯要点",
        content = "先验与后验",
        createdAt = 1_000L,
        updatedAt = 1_000L,
    )

    private fun reviewSettings(reminderTime: String = "07:45") = ReviewSettings(
        quiz = QuizPrefs(probeCount = 4, checkCount = 2, practiceCount = 7),
        review = ReviewPrefs(reminderEnabled = true, reminderTime = reminderTime, dailyNewLimit = 12),
        overrides = mapOf(ReviewSources.itemIdFor("s1:n1") to com.mychen.learnharness.review.Override(questionCount = 5)),
    )

    private fun seedLocalReview(dev: Device = device, reminderTime: String = "07:45") {
        dev.reviewStore.reconcileWithSources(listOf(sampleNote()), now)
        dev.reviewStore.saveSettings(reviewSettings(reminderTime), now)
    }

    private fun remoteReviewItem(id: String, title: String, updatedAtMs: Long): ReviewItem = ReviewItem(
        id = id,
        origin = if (id.startsWith("desktop:")) "desktop" else "android",
        sourceId = id.substringAfterLast(':'),
        title = title,
        content = "远端内容",
        createdAt = ReviewTime.iso(updatedAtMs),
        updatedAt = ReviewTime.iso(updatedAtMs),
        fsrs = Fsrs.createCard(Fsrs.addDays(Fsrs.studyDay(updatedAtMs), 1), updatedAtMs),
    )

    private fun signInExpectPending(m: AccountManager, email: String, password: String): PendingConfirmation {
        m.signIn(email, password)
        awaitUntil { m.account.value.pending != null || m.account.value.signedIn || m.account.value.error != null }
        return m.account.value.pending ?: throw AssertionError("expected pending, state=${m.account.value}")
    }

    /** 已登录状态下切到另一个账号：只等 pending（signedIn 仍为 true 不能作为完成条件）。 */
    private fun signInForSwitch(m: AccountManager, email: String, password: String): PendingConfirmation {
        m.signIn(email, password)
        awaitUntil { m.account.value.pending != null || m.account.value.error != null }
        return m.account.value.pending ?: throw AssertionError("expected switch pending, state=${m.account.value}")
    }

    private fun awaitSignedInAndSynced(m: AccountManager) {
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS }
    }

    // -----------------------------------------------------------------------

    @Test
    fun `first login merge summary includes review items and saved settings then pushes them`() {
        val user = server.addUser("a@example.com", "secret1", "Alice")
        seedLocalReview()
        val m = manager()

        val pending = signInExpectPending(m, "a@example.com", "secret1")
        assertEquals(PendingKind.MERGE_LOCAL, pending.kind)
        assertEquals(1, pending.summary.reviewItems)
        assertTrue(pending.summary.reviewSettingsSaved)
        assertTrue(pending.summary.hasLocalData)
        assertTrue(pending.summary.description.contains("1 个复习知识点"))
        assertTrue(pending.summary.description.contains("已保存的复习设置"))

        m.confirmPending()
        awaitSignedInAndSynced(m)
        val itemId = ReviewSources.itemIdFor("s1:n1")
        awaitUntil {
            server.row(user.id, SyncCollections.SHARED_REVIEW_ITEM, itemId) != null &&
                server.row(user.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings") != null
        }
        val itemRow = server.row(user.id, SyncCollections.SHARED_REVIEW_ITEM, itemId)!!
        assertFalse(itemRow.deleted)
        assertEquals(now, itemRow.clientUpdatedAtMs)
        val payload = itemRow.payload!!.jsonObject
        assertEquals("贝叶斯要点", payload["title"]!!.jsonPrimitive.content)
        assertEquals("android", payload["origin"]!!.jsonPrimitive.content)
        assertTrue(payload.containsKey("sourceTitle"))
        val settingsRow = server.row(user.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!
        assertFalse(settingsRow.deleted)
        assertEquals(now, settingsRow.clientUpdatedAtMs)
        val sp = settingsRow.payload!!.jsonObject
        assertEquals("07:45", sp["review"]!!.jsonObject["reminderTime"]!!.jsonPrimitive.content)
        assertEquals("5", sp["overrides"]!!.jsonObject[itemId]!!.jsonObject["questionCount"]!!.jsonPrimitive.content)
        assertFalse(sp.toString().contains("savedAt"))
        // 首次推送没有远端 review 被采用 → 不触发 reviewApplied 回调（避免无意义重排）
        assertEquals(0, device.reviewApplied)
    }

    @Test
    fun `switching account clears local review data pulls new account review and keeps old account cloud data`() {
        val userA = server.addUser("a@example.com", "secret1", "Alice")
        seedLocalReview()
        val m = manager()
        val pendingA = signInExpectPending(m, "a@example.com", "secret1")
        assertEquals(PendingKind.MERGE_LOCAL, pendingA.kind)
        m.confirmPending()
        awaitSignedInAndSynced(m)
        val oldItemId = ReviewSources.itemIdFor("s1:n1")
        awaitUntil {
            server.row(userA.id, SyncCollections.SHARED_REVIEW_ITEM, oldItemId) != null &&
                server.row(userA.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings") != null
        }
        awaitUntil { m.cloudConversations.value.isEmpty() && m.sync.value.phase == SyncPhase.SUCCESS }

        // 新账号 B：云端已有自己的复习条目（桌面端创建）
        val userB = server.addUser("b@example.com", "secret2", "Bob")
        val bItem = remoteReviewItem("desktop:graph:n_b", "B 的桌面知识点", now + 5_000)
        server.seedRow(
            userB.id,
            SyncCollections.SHARED_REVIEW_ITEM,
            bItem.id,
            Json.encodeToJsonElement(ReviewItem.serializer(), bItem),
            deleted = false,
            ts = now + 5_000,
        )

        val pendingB = signInForSwitch(m, "b@example.com", "secret2")
        assertEquals(PendingKind.SWITCH_ACCOUNT, pendingB.kind)
        // 切换确认前摘要显示本机旧账号的复习数据（用户知情）
        assertTrue(pendingB.summary.reviewItems >= 1)
        assertTrue(pendingB.summary.description.contains("复习知识点"))

        m.confirmPending()
        awaitSignedInAndSynced(m)
        // 换号：本地旧 review 已清空、新账号的 review 已拉取
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS && device.reviewStore.currentState().items.containsKey(bItem.id) }
        val state = device.reviewStore.currentState()
        assertNull("旧账号条目不应残留/串号", state.items[oldItemId])
        assertNotNull(state.items[bItem.id])
        assertEquals("B 的桌面知识点", state.items[bItem.id]!!.title)
        assertEquals(0L, state.settingsSavedAt) // 新账号未保存设置（B 未设置）→ 不推
        assertTrue("远端 review 采用后应回调刷新/重排", device.reviewApplied >= 1)
        // 旧账号云端数据仍在；新账号没有被上传旧账号的 review
        assertNotNull(server.row(userA.id, SyncCollections.SHARED_REVIEW_ITEM, oldItemId))
        assertNotNull(server.row(userA.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings"))
        assertNull(server.row(userB.id, SyncCollections.SHARED_REVIEW_ITEM, oldItemId))
        assertNull(server.row(userB.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings"))
        assertEquals(bItem.id, server.row(userB.id, SyncCollections.SHARED_REVIEW_ITEM, bItem.id)?.recordId)
    }

    @Test
    fun `clearing local data keeps cloud review and re-login restores it`() {
        val user = server.addUser("a@example.com", "secret1", "Alice")
        seedLocalReview()
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitSignedInAndSynced(m)
        val itemId = ReviewSources.itemIdFor("s1:n1")
        awaitUntil {
            server.row(user.id, SyncCollections.SHARED_REVIEW_ITEM, itemId) != null &&
                server.row(user.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings") != null
        }

        // 清空本地数据（ViewModel 先清 repo/settings/review，再调 onLocalDataCleared 解除绑定与 metadata）
        device.clearLocal()
        m.onLocalDataCleared()
        awaitUntil { !m.account.value.signedIn && m.account.value.pending == null }
        assertTrue(device.reviewStore.currentState().items.isEmpty())
        assertEquals(0L, device.reviewStore.currentState().settingsSavedAt)
        // 云端数据不受影响
        assertFalse(server.row(user.id, SyncCollections.SHARED_REVIEW_ITEM, itemId)!!.deleted)
        assertFalse(server.row(user.id, SyncCollections.SHARED_REVIEW_SETTINGS, "settings")!!.deleted)

        // 重新登录：本机无数据 → 直接绑定（无需合并确认），同步恢复 review
        val appliedBefore = device.reviewApplied
        m.signIn("a@example.com", "secret1")
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS && device.reviewStore.currentState().items.containsKey(itemId) }
        assertTrue("重新登录后应恢复复习条目", device.reviewStore.currentState().items.containsKey(itemId))
        assertEquals("贝叶斯要点", device.reviewStore.currentState().items[itemId]!!.title)
        val restoredSettings = device.reviewStore.currentState().settings
        assertEquals("07:45", restoredSettings.review.reminderTime)
        assertEquals(now, device.reviewStore.currentState().settingsSavedAt)
        assertTrue("恢复远端 review 后应回调", device.reviewApplied > appliedBefore)
        assertNull(m.account.value.pending)
    }
}
