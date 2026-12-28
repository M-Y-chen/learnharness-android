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
import com.mychen.learnharness.vault.EnvelopeDecode
import com.mychen.learnharness.vault.VaultEnvelopeCodec
import kotlinx.serialization.json.Json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit

/**
 * AccountManager 端到端（真实 OkHttp + MockWebServer 上的内存 Supabase）：
 * 注册自动绑定、首次合并确认、切换账号确认与隔离、退出/恢复、401 刷新一次、刷新失败保留数据、
 * 清空本地数据不删云端并可恢复、昵称、未配置/错误、以及 Vault 与登录/同步/设置 Key 的整合。
 */
class AccountManagerTest {

    private lateinit var server: FakeSupabaseServer
    private lateinit var scope: CoroutineScope
    private lateinit var device: Device
    private val now = 1_700_000_000_000L

    private class Device {
        val dir: File = Files.createTempDirectory("account-manager-device").toFile()
        val repo: LearnRepository = LearnRepository(dir)
        var settings: ModelSettings = ModelSettings()
        val meta = InMemorySyncMetaStore()
        val tokens = InMemoryTokenStore()
        val vaultStore = InMemoryVaultStore()

        fun clearLocal() {
            repo.clearAll()
            settings = ModelSettings()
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

    private fun newDevice(): Device = Device().also { createdDevices += it }

    private fun testClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private fun manager(
        dev: Device = device,
        config: SupabaseConfig = SupabaseConfig(server.baseUrl(), "anon-test-key"),
        syncAllowed: () -> Boolean = { true },
    ): AccountManager = AccountManager(
        config = config,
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
        syncAllowed = syncAllowed,
        httpClient = testClient(),
    )

    private fun sampleSession(id: String = "s1", title: String = "旧账号会话", updatedAt: Long = 2_000L): Session = Session(
        id = id,
        mode = SessionMode.LEARN,
        title = title,
        goal = "目标",
        createdAt = 1_000L,
        updatedAt = updatedAt,
        messages = listOf(
            ChatMessage("$id-u1", MessageRole.USER, "你好", createdAt = 1_000L, status = MessageStatus.COMPLETE),
            ChatMessage("$id-a1", MessageRole.ASSISTANT, "回答", createdAt = updatedAt, status = MessageStatus.COMPLETE),
        ),
    )

    private fun sampleNote(id: String = "s1:n1", sessionId: String = "s1", updatedAt: Long = 2_000L): NotePoint = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = "旧账号会话",
        sessionCreatedAt = 1_000L,
        title = "要点",
        content = "内容",
        createdAt = 1_000L,
        updatedAt = updatedAt,
    )

    private fun signInExpectPending(m: AccountManager, email: String, password: String): PendingConfirmation {
        m.signIn(email, password)
        awaitUntil { m.account.value.pending != null || m.account.value.signedIn || m.account.value.error != null }
        return m.account.value.pending ?: throw AssertionError("expected pending, state=${m.account.value}")
    }

    // -----------------------------------------------------------------------

    @Test
    fun `signUp on empty device auto-binds syncs and later local changes upload`() {
        val m = manager()
        m.signUp("new@example.com", "secret1", "小明")
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS }
        val uid = m.account.value.user!!.id
        assertTrue(m.account.value.configured)
        assertEquals("小明", m.account.value.profile?.displayName)
        assertEquals("小明", m.account.value.displayName)
        assertEquals(uid, device.meta.load()?.userId)
        assertNotNull(device.tokens.load())
        assertEquals("new@example.com", device.tokens.load()?.user?.email)
        assertTrue("empty device should not push default settings", server.rowsFor(uid).isEmpty())

        // 之后本地变化 → 去抖/手动同步上传
        device.repo.addSession(sampleSession())
        device.repo.upsertNote(sampleNote())
        device.settings = ModelSettings(apiKey = "sk-secret", savedAt = 3_000L)
        m.syncNow()
        awaitUntil {
            server.row(uid, SyncCollections.ANDROID_SESSION, "s1") != null &&
                server.row(uid, SyncCollections.ANDROID_NOTE, "s1:n1") != null &&
                server.row(uid, SyncCollections.ANDROID_SETTINGS, "settings") != null &&
                server.row(uid, SyncCollections.SHARED_CONVERSATION, "android:s1") != null
        }
        awaitUntil { m.sync.value.phase == SyncPhase.SUCCESS }
        assertFalse(server.column(uid, SyncCollections.ANDROID_SETTINGS, "settings").toString().contains("sk-secret"))
        assertTrue(server.row(uid, SyncCollections.SHARED_CONVERSATION, "android:s1")!!.payload.toString().contains("android:s1"))
        assertNotNull(m.cloudConversations.value.firstOrNull { it.id == "android:s1" })
    }

    @Test
    fun `first login with local data requires merge confirmation and cancel uploads nothing`() {
        val user = server.addUser("a@example.com", "secret1", "Alice")
        device.repo.addSession(sampleSession())
        device.repo.upsertNote(sampleNote())
        device.settings = ModelSettings(apiKey = "sk-local", savedAt = 3_000L)
        val m = manager()

        val pending = signInExpectPending(m, "a@example.com", "secret1")
        assertEquals(PendingKind.MERGE_LOCAL, pending.kind)
        assertEquals("a@example.com", pending.session.user.email)
        assertEquals(1, pending.summary.sessions)
        assertEquals(1, pending.summary.notes)
        assertTrue(pending.summary.settingsSaved)
        assertTrue(pending.summary.description.contains("1 个会话"))
        assertTrue(pending.summary.description.contains("1 条知识要点"))
        assertFalse(m.account.value.signedIn)
        assertNull("pending must not persist token", device.tokens.load())
        assertNull("pending must not bind account", device.meta.load()?.userId)
        assertEquals("pending must not upload", 0, server.rowsFor(user.id).size)

        // 取消：丢弃 pending、尽力登出、保持未登录与本机数据/旧绑定不变
        m.cancelPending()
        awaitUntil { m.account.value.pending == null }
        assertFalse(m.account.value.signedIn)
        assertNull(device.tokens.load())
        assertNull(device.meta.load()?.userId)
        assertEquals(0, server.rowsFor(user.id).size)
        assertNotNull(device.repo.session("s1"))
        assertEquals("sk-local", device.settings.apiKey)

        // 再次登录并确认合并
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS && server.row(user.id, SyncCollections.ANDROID_SESSION, "s1") != null }
        assertEquals(user.id, device.meta.load()?.userId)
        assertEquals(user.id, device.tokens.load()?.user?.id)
        assertNotNull(server.row(user.id, SyncCollections.ANDROID_NOTE, "s1:n1"))
        assertNotNull(server.row(user.id, SyncCollections.SHARED_CONVERSATION, "android:s1"))
        val settingsText = server.column(user.id, SyncCollections.ANDROID_SETTINGS, "settings").toString()
        assertTrue(settingsText.contains("deepseek-chat"))
        assertFalse(settingsText.contains("sk-local"))
        assertTrue(device.repo.sessions.value.any { it.id == "s1" })
        assertEquals(3_000L, device.settings.savedAt)
    }

    @Test
    fun `switch account requires confirmation clears old local data and never uploads it to new account`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        val b = server.addUser("b@example.com", "secret2", "Bob")
        device.repo.addSession(sampleSession(title = "A 的会话"))
        device.settings = ModelSettings(apiKey = "sk-a", savedAt = 3_000L)
        val m = manager()

        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && server.row(a.id, SyncCollections.ANDROID_SESSION, "s1") != null }
        m.logout()
        awaitUntil { !m.account.value.signedIn }
        assertEquals(a.id, device.meta.load()?.userId)
        assertNotNull(device.repo.session("s1"))
        assertNull(device.tokens.load())

        // 登录 B：metadata 绑定 A → 必须确认切换；确认前不上传、不清理
        val switchPending = signInExpectPending(m, "b@example.com", "secret2")
        assertEquals(PendingKind.SWITCH_ACCOUNT, switchPending.kind)
        assertNull(device.tokens.load())
        assertNotNull(device.repo.session("s1"))
        assertTrue(server.rowsFor(b.id).isEmpty())

        // 取消：保持旧账号绑定与本机数据
        m.cancelPending()
        awaitUntil { m.account.value.pending == null }
        assertEquals(a.id, device.meta.load()?.userId)
        assertNotNull(device.repo.session("s1"))
        assertTrue(server.rowsFor(b.id).isEmpty())

        // 再次登录 B 并确认：清理本机旧账号数据 → 绑定 B → 拉取（B 云端为空）
        signInExpectPending(m, "b@example.com", "secret2")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && m.account.value.user?.id == b.id && m.sync.value.phase == SyncPhase.SUCCESS }
        assertNull(device.repo.session("s1"))
        assertEquals("", device.settings.apiKey)
        assertTrue(device.repo.notes.value.isEmpty())
        assertEquals(b.id, device.meta.load()?.userId)
        assertEquals(b.id, device.tokens.load()?.user?.id)
        assertEquals("B 的云端不得出现 A 的任何数据", 0, server.rowsFor(b.id).size)
        // A 的云端数据不受影响
        assertNotNull(server.row(a.id, SyncCollections.ANDROID_SESSION, "s1"))
        assertNotNull(server.row(a.id, SyncCollections.ANDROID_SETTINGS, "settings"))
    }

    @Test
    fun `logout keeps local data and binding and same account login resumes without confirmation`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        device.repo.addSession(sampleSession())
        device.settings = ModelSettings(apiKey = "sk-a", savedAt = 3_000L)
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && server.row(a.id, SyncCollections.ANDROID_SESSION, "s1") != null }

        m.logout()
        awaitUntil { !m.account.value.signedIn }
        assertNull(device.tokens.load())
        assertEquals(a.id, device.meta.load()?.userId)
        assertNotNull(device.repo.session("s1"))
        assertEquals("sk-a", device.settings.apiKey)
        assertTrue(m.cloudConversations.value.isEmpty())
        assertNull(device.vaultStore.loadCachedKey())

        // 本机新增要点后重新登录同一账号：无需确认，自动登录并继续同步
        device.repo.upsertNote(sampleNote(id = "s1:n2", updatedAt = 4_000L))
        m.signIn("a@example.com", "secret1")
        awaitUntil { m.account.value.signedIn }
        assertNull(m.account.value.pending)
        awaitUntil { server.row(a.id, SyncCollections.ANDROID_NOTE, "s1:n2") != null }
        assertEquals(a.id, device.meta.load()?.userId)
        assertEquals(a.id, device.tokens.load()?.user?.id)
    }

    @Test
    fun `401 refreshes once and retries the request`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        device.settings = ModelSettings(apiKey = "sk-a", savedAt = 3_000L)
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS }
        val oldAccess = device.tokens.load()!!.accessToken
        val refreshesBefore = server.refreshCalls

        server.invalidateAccessTokens(a.id) // access token 失效，refresh token 仍有效
        device.repo.addSession(sampleSession(id = "s2", title = "刷新后上传", updatedAt = 5_000L))
        m.syncNow()
        awaitUntil { server.row(a.id, SyncCollections.ANDROID_SESSION, "s2") != null }
        awaitUntil { m.sync.value.phase == SyncPhase.SUCCESS }
        assertTrue(server.refreshCalls > refreshesBefore)
        assertNotEquals(oldAccess, device.tokens.load()!!.accessToken)
        assertTrue(m.account.value.signedIn)
        assertFalse(m.account.value.sessionExpired)
    }

    @Test
    fun `refresh failure marks session expired keeps local data and re-login uploads pending changes`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        device.repo.addSession(sampleSession())
        device.settings = ModelSettings(apiKey = "sk-a", savedAt = 3_000L)
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && server.row(a.id, SyncCollections.ANDROID_SESSION, "s1") != null }

        // 本地修改但尚未同步；此后 access 与 refresh 都失效
        device.repo.updateSession("s1") { it.copy(title = "待上传修改", updatedAt = 5_000L) }
        server.invalidateAccessTokens(a.id)
        server.revokeRefreshTokens(a.id)
        m.syncNow()
        awaitUntil { m.account.value.sessionExpired }

        assertFalse(m.account.value.signedIn)
        assertTrue(m.account.value.error!!.contains("登录已过期"))
        assertNull(device.tokens.load())
        assertEquals("metadata/binding must be kept", a.id, device.meta.load()?.userId)
        assertNotNull("local data must be kept", device.repo.session("s1"))
        assertEquals("待上传修改", device.repo.session("s1")!!.title)
        assertEquals(SyncPhase.FAILED, m.sync.value.phase)
        assertTrue(m.sync.value.error!!.contains("登录已过期"))

        // 重新登录（密码登录可恢复）：同一 uid → 直接绑定，同步待上传修改
        server.enableRefresh()
        m.signIn("a@example.com", "secret1")
        awaitUntil { m.account.value.signedIn }
        assertNull(m.account.value.pending)
        awaitUntil { server.row(a.id, SyncCollections.ANDROID_SESSION, "s1")!!.payload.toString().contains("待上传修改") }
        assertFalse(m.account.value.sessionExpired)
        assertEquals(a.id, device.tokens.load()?.user?.id)
    }

    @Test
    fun `clear local data clears binding token vault and cloud cache but not cloud data and re-login restores`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        device.repo.addSession(sampleSession())
        device.settings = ModelSettings(apiKey = "sk-a", savedAt = 3_000L)
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && server.row(a.id, SyncCollections.ANDROID_SESSION, "s1") != null }
        m.setVaultPassphrase("passphrase-1")
        awaitUntil { m.vaultState.value.status == VaultStatus.UNLOCKED }
        assertNotNull(server.row(a.id, SyncCollections.ACCOUNT_SECRETS, "api_keys"))

        val cloudRowCount = server.rowsFor(a.id).size
        // 模拟设置页「清空本地数据」：先清本机会话/要点/设置，再通知账号层
        device.clearLocal()
        m.onLocalDataCleared()
        awaitUntil { !m.account.value.signedIn && device.meta.load() == null }
        assertNull(device.tokens.load())
        assertNull(device.meta.load())
        assertNull(device.vaultStore.loadEnvelope())
        assertNull(device.vaultStore.loadCachedKey())
        assertTrue(m.cloudConversations.value.isEmpty())
        assertEquals("cloud data must not be deleted", cloudRowCount, server.rowsFor(a.id).size)
        assertTrue(device.repo.sessions.value.isEmpty())

        // 重新登录：本机空数据 + 无绑定 → 自动绑定并拉取恢复
        m.signIn("a@example.com", "secret1")
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS }
        assertNotNull(device.repo.session("s1"))
        awaitUntil { m.vaultState.value.status == VaultStatus.LOCKED }
        assertEquals(a.id, device.meta.load()?.userId)
        assertEquals(a.id, device.tokens.load()?.user?.id)
        // API Key 只存在于加密保险库中：清空本地数据后重新拉取不会恢复明文 Key，需解锁保险库
        assertEquals("", device.settings.apiKey)
    }

    @Test
    fun `stored session is restored on startup and syncs`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        device.repo.addSession(sampleSession())
        device.settings = ModelSettings(apiKey = "sk-a", savedAt = 3_000L)
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && server.row(a.id, SyncCollections.ANDROID_SESSION, "s1") != null }
        assertEquals(a.id, device.meta.load()?.userId)
        assertNotNull(device.tokens.load())

        // 新进程：同一安全存储 + 元数据 + 本机数据；不调用登录，直接恢复并同步
        device.repo.updateSession("s1") { it.copy(title = "重启后新增", updatedAt = 7_000L) }
        val restored = manager()
        awaitUntil { restored.account.value.signedIn }
        assertEquals(a.id, restored.account.value.user?.id)
        assertEquals("Alice", restored.account.value.profile?.displayName)
        assertNull(restored.account.value.pending)
        awaitUntil { restored.sync.value.phase == SyncPhase.SUCCESS }
        awaitUntil { server.row(a.id, SyncCollections.ANDROID_SESSION, "s1")!!.payload.toString().contains("重启后新增") }
    }

    @Test
    fun `update nickname updates profile and validates length`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        val m = manager()
        m.signIn("a@example.com", "secret1")
        awaitUntil { m.account.value.signedIn && m.sync.value.phase == SyncPhase.SUCCESS }

        m.updateDisplayName("新昵称")
        awaitUntil { m.account.value.profile?.displayName == "新昵称" }
        assertEquals("新昵称", server.profiles[a.id])
        assertTrue(m.account.value.notice!!.contains("昵称"))

        m.updateDisplayName("   ")
        awaitUntil { m.account.value.error?.contains("昵称") == true }
        assertEquals("新昵称", server.profiles[a.id])

        m.updateDisplayName("x".repeat(31))
        awaitUntil { m.account.value.error?.contains("昵称") == true }
        assertEquals("新昵称", server.profiles[a.id])
    }

    @Test
    fun `unconfigured config shows not configured and makes no request`() {
        val m = manager(config = SupabaseConfig("", ""))
        assertFalse(m.account.value.configured)
        m.signIn("a@example.com", "secret1")
        awaitUntil { m.account.value.error != null }
        assertTrue(m.account.value.error!!.contains("未配置"))
        m.signUp("a@example.com", "secret1", "小明")
        Thread.sleep(100)
        assertFalse(m.account.value.signedIn)
        assertEquals(0, server.server().requestCount)
    }

    @Test
    fun `auth errors and local validation are shown in Chinese`() {
        server.addUser("a@example.com", "secret1", "Alice")
        val m = manager()
        m.signIn("a@example.com", "wrong-password")
        awaitUntil { m.account.value.error != null }
        assertEquals("邮箱或密码不正确", m.account.value.error)
        assertFalse(m.account.value.signedIn)

        val before = server.server().requestCount
        m.accountDismissForTest()
        m.signIn("not-an-email", "x")
        awaitUntil { m.account.value.error != null }
        assertTrue(m.account.value.error!!.contains("邮箱"))
        assertEquals(before, server.server().requestCount)

        m.accountDismissForTest()
        m.signUp("short@example.com", "123", "小明")
        awaitUntil { m.account.value.error != null }
        assertTrue(m.account.value.error!!.contains("密码至少"))
        assertEquals(before, server.server().requestCount)

        m.accountDismissForTest()
        m.signUp("a@example.com", "secret1", "重复")
        awaitUntil { m.account.value.error?.contains("已注册") == true }
        assertFalse(m.account.value.signedIn)
        assertNull(device.tokens.load())
    }

    @Test
    fun `signUp with confirm email enabled is not treated as signed in`() {
        server.emailConfirmRequired = true
        val m = manager()
        m.signUp("verify@example.com", "secret1", "待验证")
        awaitUntil { m.account.value.error?.contains("邮箱验证") == true }
        assertFalse(m.account.value.signedIn)
        assertNull(m.account.value.pending)
        assertNull(device.tokens.load())
        assertNull(device.meta.load()?.userId)
    }

    @Test
    fun `sync is skipped while local generation is active and resumes when allowed`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        var allowSync = false
        device.repo.addSession(sampleSession())
        val m = manager(syncAllowed = { allowSync })
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn }
        // 生成进行中：登录触发的同步被跳过，不上传进行中的本机数据
        Thread.sleep(250)
        assertTrue(server.rowsFor(a.id).isEmpty())
        assertEquals(SyncPhase.IDLE, m.sync.value.phase)
        assertNotNull(device.repo.session("s1"))

        // 生成结束后允许同步 → 立即补同步
        allowSync = true
        m.syncNow()
        awaitUntil { server.row(a.id, SyncCollections.ANDROID_SESSION, "s1") != null }
        awaitUntil { m.sync.value.phase == SyncPhase.SUCCESS }
        assertEquals(a.id, device.meta.load()?.userId)
    }

    @Test
    fun `vault passphrase set from settings keys and unlock on a new device restores them`() {
        val a = server.addUser("a@example.com", "secret1", "Alice")
        device.settings = ModelSettings(
            provider = ProviderPreset.DEEPSEEK,
            baseUrl = "https://api.deepseek.com",
            model = "deepseek-chat",
            apiKey = "sk-deepseek-local",
            savedAt = 3_000L,
        )
        val m = manager()
        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil { m.account.value.signedIn && server.row(a.id, SyncCollections.ANDROID_SETTINGS, "settings") != null }
        assertNotNull(device.settings.apiKey)

        m.setVaultPassphrase("passphrase-1")
        awaitUntil { m.vaultState.value.status == VaultStatus.UNLOCKED }
        val secretRow = server.row(a.id, SyncCollections.ACCOUNT_SECRETS, "api_keys")
        assertNotNull(secretRow)
        assertFalse(secretRow!!.deleted)
        assertFalse(secretRow.payload.toString().contains("sk-deepseek-local"))
        assertFalse(secretRow.payload.toString().contains("passphrase-1"))
        assertEquals(VaultStatus.UNLOCKED, m.vaultState.value.status)
        assertNull(m.sync.value.error)

        // 新设备：空数据登录 → 自动绑定拉取 → 保险库需口令解锁 → 解锁恢复 Key
        val dev2 = newDevice()
        val m2 = manager(dev2)
        m2.signIn("a@example.com", "secret1")
        awaitUntil { m2.account.value.signedIn && m2.sync.value.phase == SyncPhase.SUCCESS }
        assertEquals(a.id, dev2.meta.load()?.userId)
        assertEquals("", dev2.settings.apiKey)
        awaitUntil { m2.vaultState.value.status == VaultStatus.LOCKED }
        assertNull(dev2.vaultStore.loadCachedKey())

        m2.unlockVault("wrong-passphrase")
        awaitUntil { m2.vaultState.value.error?.contains("不正确") == true }
        assertEquals(VaultStatus.LOCKED, m2.vaultState.value.status)
        assertEquals("", dev2.settings.apiKey)

        m2.unlockVault("passphrase-1")
        awaitUntil { m2.vaultState.value.status == VaultStatus.UNLOCKED }
        awaitUntil { dev2.settings.apiKey == "sk-deepseek-local" }
        assertEquals("sk-deepseek-local", dev2.settings.apiKey)
        assertTrue(dev2.settings.savedAt > 0L)

        // 新设备修改设置里的 Key 并保存 → 解锁状态下自动合并进云端 vault（同 salt 新 IV）
        val envBefore = server.column(a.id, SyncCollections.ACCOUNT_SECRETS, "api_keys")!!
        dev2.settings = dev2.settings.copy(apiKey = "sk-deepseek-new")
        m2.onLocalSettingsSaved()
        awaitUntil { server.column(a.id, SyncCollections.ACCOUNT_SECRETS, "api_keys").toString() != envBefore.toString() }
        val envAfter = server.column(a.id, SyncCollections.ACCOUNT_SECRETS, "api_keys")!!
        val beforeEnv = VaultEnvelopeCodec.decode(envBefore) as EnvelopeDecode.Ok
        val afterEnv = VaultEnvelopeCodec.decode(envAfter) as EnvelopeDecode.Ok
        assertEquals(beforeEnv.envelope.salt, afterEnv.envelope.salt)
        assertNotEquals(beforeEnv.envelope.iv, afterEnv.envelope.iv)
    }

    /**
     * 真实双端 E2E 回归（阻塞 bug）：账号 A 云端已有桌面 canonical；安卓新装/合并同步时
     * 不得把 desktop:* 当成「本地已删除」而推送 tombstone；只有安卓自己删除本机会话才 tombstone android:*。
     */
    @Test
    fun `first merge keeps cloud desktop canonical and deleting local session only tombstones android canonical`() {
        val user = server.addUser("a@example.com", "secret1", "Alice")
        val sessionId = "session-and-e2e-1"
        val desktopId = "desktop:chat_my5whz5i_613548f6"
        val desktopCanonical = Json.parseToJsonElement(
            """
            {
              "schemaVersion": 1,
              "id": "desktop:chat_my5whz5i_613548f6",
              "sourcePlatform": "desktop",
              "sourceSessionId": "chat_my5whz5i_613548f6",
              "title": "桌面端会话",
              "mode": "learn",
              "createdAt": "2026-12-27T10:00:00.000Z",
              "updatedAt": "2026-12-27T10:30:00.000Z",
              "messages": [
                {"id":"dm1","role":"user","createdAt":"2026-12-27T10:00:01.000Z","markdown":"桌面提问"},
                {"id":"dm2","role":"assistant","createdAt":"2026-12-27T10:00:05.000Z","markdown":"桌面回答"}
              ]
            }
            """.trimIndent(),
        )
        server.seedRow(user.id, SyncCollections.SHARED_CONVERSATION, desktopId, desktopCanonical, deleted = false, ts = 1_000L)
        // 其它桌面集合（安卓忽略、绝不改动）
        server.seedRow(user.id, "desktop.chat", "chat_my5whz5i_613548f6", Json.parseToJsonElement("{\"id\":\"chat_my5whz5i_613548f6\"}"), false, 1_000L)

        device.repo.addSession(sampleSession(id = sessionId, title = "安卓 seed 会话"))
        device.repo.upsertNote(sampleNote(id = "$sessionId:n1", sessionId = sessionId))
        device.settings = ModelSettings(apiKey = "sk-seed", savedAt = 3_000L)
        val m = manager()

        signInExpectPending(m, "a@example.com", "secret1")
        m.confirmPending()
        awaitUntil {
            m.account.value.signedIn &&
                server.row(user.id, SyncCollections.ANDROID_SESSION, sessionId) != null &&
                server.row(user.id, SyncCollections.SHARED_CONVERSATION, "android:$sessionId") != null
        }
        awaitUntil { m.sync.value.phase == SyncPhase.SUCCESS }

        // 桌面 canonical 仍在、未被 tombstone、未被改时间戳/覆盖；桌面其它集合保持不变
        val desktopAfterMerge = server.row(user.id, SyncCollections.SHARED_CONVERSATION, desktopId)!!
        assertFalse("desktop canonical must stay alive after Android first merge", desktopAfterMerge.deleted)
        assertNotNull(desktopAfterMerge.payload)
        assertEquals(1_000L, desktopAfterMerge.clientUpdatedAtMs)
        assertTrue(desktopAfterMerge.payload.toString().contains("桌面端会话"))
        assertNotNull(server.row(user.id, "desktop.chat", "chat_my5whz5i_613548f6"))
        assertEquals(SyncPhase.SUCCESS, m.sync.value.phase)
        assertTrue(m.sync.value.summary!!.recordErrors.isEmpty())
        assertEquals(
            setOf(desktopId, "android:$sessionId"),
            m.cloudConversations.value.map { it.id }.toSet(),
        )

        // 安卓自己删除本机会话 → 仅 android 的 session/note/canonical 发 tombstone；desktop canonical 保留
        device.repo.deleteSession(sessionId)
        m.syncNow()
        awaitUntil {
            server.row(user.id, SyncCollections.ANDROID_SESSION, sessionId)?.deleted == true &&
                server.row(user.id, SyncCollections.SHARED_CONVERSATION, "android:$sessionId")?.deleted == true &&
                server.row(user.id, SyncCollections.ANDROID_NOTE, "$sessionId:n1")?.deleted == true
        }
        awaitUntil { m.sync.value.phase == SyncPhase.SUCCESS && m.cloudConversations.value.map { it.id } == listOf(desktopId) }
        val desktopAfterDelete = server.row(user.id, SyncCollections.SHARED_CONVERSATION, desktopId)!!
        assertFalse("desktop canonical must never be tombstoned by Android", desktopAfterDelete.deleted)
        assertNotNull(desktopAfterDelete.payload)
        assertEquals(1_000L, desktopAfterDelete.clientUpdatedAtMs)
        assertEquals(listOf(desktopId), m.cloudConversations.value.map { it.id })

        // 再次同步：android tombstone 不复活、desktop 仍保留
        m.syncNow()
        awaitUntil { m.sync.value.phase == SyncPhase.SUCCESS }
        waitForServerRowStable()
        assertTrue(server.row(user.id, SyncCollections.SHARED_CONVERSATION, "android:$sessionId")!!.deleted)
        assertFalse(server.row(user.id, SyncCollections.SHARED_CONVERSATION, desktopId)!!.deleted)
    }

    private fun waitForServerRowStable() {
        Thread.sleep(200)
    }

    // 测试便捷：清除账号错误/通知
    private fun AccountManager.accountDismissForTest() {
        dismissMessages()
    }
}
