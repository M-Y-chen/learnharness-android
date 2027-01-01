package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.store.InMemoryProStore
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.ProviderPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** ProManager 状态机：登录后读取、兑换开通、启用 Pro（保留回退快照）、切回原设置、失败处理。 */
class ProManagerTest {

    private val config = SupabaseConfig(url = "https://proj.supabase.co", anonKey = "anon")
    private lateinit var scope: CoroutineScope

    @Before
    fun setUp() {
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    private class FakeAuth(signedIn: Boolean) : ProAuth {
        override val account = MutableStateFlow(
            AccountUiState(
                configured = true,
                signedIn = signedIn,
                user = if (signedIn) AuthUser(id = "user-1", email = "pro@example.com") else null,
            ),
        )
        var calls = 0

        override suspend fun <T> withAccessToken(call: suspend (String) -> ApiOutcome<T>): ApiOutcome<T> {
            calls++
            return call("jwt-token")
        }
    }

    private class FakeService : ProService {
        var statusOutcome: ApiOutcome<ProStatus> = ApiOutcome.Success(ProStatus())
        var redeemOutcome: ApiOutcome<ProStatus> = ApiOutcome.Failure("未设置", httpStatus = 500)
        var issueOutcome: ApiOutcome<ProStatus> = ApiOutcome.Failure("未设置", httpStatus = 500)
        var statusCalls = 0
        var redeemCalls = 0
        var issueCalls = 0

        override suspend fun status(accessToken: String): ApiOutcome<ProStatus> {
            statusCalls++
            return statusOutcome
        }

        override suspend fun redeem(accessToken: String, code: String): ApiOutcome<ProStatus> {
            redeemCalls++
            return redeemOutcome
        }

        override suspend fun issueToken(accessToken: String): ApiOutcome<ProStatus> {
            issueCalls++
            return issueOutcome
        }
    }

    private fun activeStatus(issuedToken: String? = null, message: String? = null) = ProStatus(
        active = true,
        plan = "pro_monthly",
        planName = "理阶 Pro（月）",
        priceCny = 29.0,
        activeUntilMs = 2_000_000_000_000L,
        limits = ProLimits(inputTokens = 2_000_000, outputTokens = 300_000, requests = 1500),
        usage = ProUsage(inputTokens = 123, outputTokens = 45, cachedTokens = 20, requests = 1),
        remaining = ProLimits(inputTokens = 1_999_877, outputTokens = 299_955, requests = 1499),
        hasToken = true,
        issuedToken = issuedToken,
        message = message,
    )

    private val byok = ModelSettings(
        provider = ProviderPreset.DEEPSEEK,
        baseUrl = "https://api.deepseek.com",
        model = "deepseek-chat",
        apiKey = "sk-byok",
        savedAt = 111L,
    )

    private fun manager(
        service: FakeService,
        store: InMemoryProStore,
        auth: FakeAuth,
        settings: () -> ModelSettings,
        applied: MutableList<ModelSettings>,
    ): ProManager = ProManager(
        auth = auth,
        config = config,
        service = service,
        store = store,
        settingsProvider = settings,
        applySettings = { applied += it },
        scope = scope,
        ioDispatcher = Dispatchers.Unconfined,
        clock = { 999L },
    )

    @Test
    fun `signed in user gets status loaded on start`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService().apply { statusOutcome = ApiOutcome.Success(activeStatus()) }
        val store = InMemoryProStore()
        val manager = manager(service, store, auth, { byok }, mutableListOf())

        val state = manager.state.value
        assertTrue(state.available)
        assertTrue(state.signedIn)
        assertTrue(state.active)
        assertEquals(2_000_000L, state.limits.inputTokens)
        assertEquals(123L, state.usage.inputTokens)
        assertTrue(service.statusCalls >= 1)
        assertTrue(auth.calls >= 1)
    }

    @Test
    fun `redeem saves token and fallback then switches settings to pro`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService().apply {
            redeemOutcome = ApiOutcome.Success(activeStatus("ljpro_abc", "已开通理阶 Pro。"))
        }
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val manager = manager(service, store, auth, { byok }, applied)

        manager.redeem("  LJPRO-CODE  ")

        assertEquals(1, service.redeemCalls)
        assertEquals("ljpro_abc", store.token())
        assertEquals(byok, store.fallbackSettings())
        val switched = applied.last()
        assertEquals(ProviderPreset.CUSTOM, switched.provider)
        assertEquals(ProTier.baseUrl(config.normalizedUrl), switched.baseUrl)
        assertEquals("deepseek-v4-pro", switched.model)
        assertEquals("", switched.apiKey)
        assertEquals(999L, switched.savedAt)
        assertTrue(manager.state.value.active)
        assertTrue(manager.state.value.hasLocalToken)
        assertEquals("已开通理阶 Pro。", manager.state.value.notice)
        assertNull(manager.state.value.error)
    }

    @Test
    fun `redeem failure surfaces server message and keeps current settings`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService().apply {
            redeemOutcome = ApiOutcome.Failure("兑换码无效或已被使用。", httpStatus = 400, code = "pro_invalid_code")
        }
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val manager = manager(service, store, auth, { byok }, applied)

        manager.redeem("BAD-CODE")

        assertTrue(applied.isEmpty())
        assertNull(store.token())
        assertEquals("兑换码无效或已被使用。", manager.state.value.error)
        assertFalse(manager.state.value.busy)
        assertFalse(manager.state.value.active)
    }

    @Test
    fun `use pro issues a token and switches settings`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService().apply {
            issueOutcome = ApiOutcome.Success(activeStatus("ljpro_use", "已获取 Pro 凭证。"))
        }
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val manager = manager(service, store, auth, { byok }, applied)

        manager.usePro()

        assertEquals(1, service.issueCalls)
        assertEquals("ljpro_use", store.token())
        assertEquals(byok, store.fallbackSettings())
        assertEquals(ProTier.baseUrl(config.normalizedUrl), applied.last().baseUrl)
        assertTrue(manager.state.value.active)
        assertEquals("已获取 Pro 凭证。", manager.state.value.notice)
    }

    @Test
    fun `stop pro restores fallback settings and keeps credentials`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = byok)
        val applied = mutableListOf<ModelSettings>()
        val proSettings = ProTier.settings(config.normalizedUrl, 500L)
        val manager = manager(service, store, auth, { proSettings }, applied)

        manager.stopPro()

        // savedAt 更新为本次恢复时间，避免云端较新的 Pro 设置按 LWW 覆盖回来
        assertEquals(byok.copy(savedAt = 999L), applied.last())
        assertEquals("ljpro_keep", store.token())
        // 回退快照保留到下次启用 Pro，便于同步异常时再次切回
        assertEquals(byok, store.fallbackSettings())
        assertNotNull(manager.state.value.notice)
        assertTrue(manager.state.value.notice!!.contains("已切回原设置"))
    }

    @Test
    fun `use pro carries separate deepseek asr key into pro settings`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService().apply {
            issueOutcome = ApiOutcome.Success(activeStatus("ljpro_key"))
        }
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val withKey = byok.copy(deepseekAsrKey = "sk-asr-keep")
        val manager = manager(service, store, auth, { withKey }, applied)

        manager.usePro()

        // 启用 Pro 不能丢掉用户已填的独立 DeepSeek 语音识别 Key（Pro 语音可用，但自备 Key 仍优先）。
        assertEquals("sk-asr-keep", applied.last().deepseekAsrKey)
        assertEquals(withKey, store.fallbackSettings())
    }

    @Test
    fun `redeem carries separate deepseek asr key into pro settings`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService().apply {
            redeemOutcome = ApiOutcome.Success(activeStatus("ljpro_key"))
        }
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val withKey = byok.copy(deepseekAsrKey = "sk-asr-keep")
        val manager = manager(service, store, auth, { withKey }, applied)

        manager.redeem("LJPRO-CODE")

        assertEquals("sk-asr-keep", applied.last().deepseekAsrKey)
        assertEquals(withKey, store.fallbackSettings())
    }

    @Test
    fun `stop pro preserves asr key filled or changed while pro was active`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val fallback = byok.copy(deepseekAsrKey = "sk-asr-old")
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = fallback)
        val applied = mutableListOf<ModelSettings>()
        val proWithKey = ProTier.settings(config.normalizedUrl, 500L, deepseekAsrKey = "sk-asr-new")
        val manager = manager(service, store, auth, { proWithKey }, applied)

        manager.stopPro()

        assertEquals("sk-asr-new", applied.last().deepseekAsrKey)
        assertEquals(999L, applied.last().savedAt)
    }

    @Test
    fun `use free preserves asr key filled while pro was active`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = byok)
        val applied = mutableListOf<ModelSettings>()
        val proWithKey = ProTier.settings(config.normalizedUrl, 500L, deepseekAsrKey = "sk-asr-new")
        val manager = manager(service, store, auth, { proWithKey }, applied)

        manager.useFree()

        assertTrue("应切换为免费体验", FreeTier.isFree(applied.last()))
        assertEquals("sk-asr-new", applied.last().deepseekAsrKey)
        assertEquals("ljpro_keep", store.token())
    }

    @Test
    fun `stop pro restores fallback asr key when legacy pro settings has none`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val fallback = byok.copy(deepseekAsrKey = "sk-asr-legacy")
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = fallback)
        val applied = mutableListOf<ModelSettings>()
        // 旧版本启用 Pro 时清空了 deepseekAsrKey；切回原设置时不能丢掉回退快照里的 Key。
        val legacyPro = ProTier.settings(config.normalizedUrl, 500L)
        val manager = manager(service, store, auth, { legacyPro }, applied)

        manager.stopPro()

        assertEquals("sk-asr-legacy", applied.last().deepseekAsrKey)
        assertEquals(fallback.baseUrl, applied.last().baseUrl)
        assertEquals(999L, applied.last().savedAt)
    }

    @Test
    fun `use free restores fallback asr key when legacy pro settings has none`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val fallback = byok.copy(deepseekAsrKey = "sk-asr-legacy")
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = fallback)
        val applied = mutableListOf<ModelSettings>()
        val legacyPro = ProTier.settings(config.normalizedUrl, 500L)
        val manager = manager(service, store, auth, { legacyPro }, applied)

        manager.useFree()

        assertTrue("应切换为免费体验", FreeTier.isFree(applied.last()))
        assertEquals("sk-asr-legacy", applied.last().deepseekAsrKey)
    }

    @Test
    fun `use free switches to basic teacher and keeps pro entitlement credentials and fallback`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = byok)
        val applied = mutableListOf<ModelSettings>()
        val proSettings = ProTier.settings(config.normalizedUrl, 500L)
        val manager = manager(service, store, auth, { proSettings }, applied)

        manager.useFree()

        val next = applied.last()
        assertTrue("应切换为免费体验", FreeTier.isFree(next))
        assertEquals(FreeTier.MODEL, next.model)
        assertEquals(ProviderPreset.CUSTOM, next.provider)
        assertEquals("", next.apiKey)
        // 更新时间戳，避免云同步用旧时间覆盖
        assertEquals(999L, next.savedAt)
        // 高级教师权益/凭证/回退快照保留
        assertEquals("ljpro_keep", store.token())
        assertEquals(byok, store.fallbackSettings())
        assertTrue(manager.state.value.notice!!.contains("已切换到初级教师"))
        assertNull(manager.state.value.error)
        // useFree 不做网络请求
        assertEquals(0, service.redeemCalls + service.issueCalls)
    }

    @Test
    fun `use free is no-op when already using free tier`() {
        val auth = FakeAuth(signedIn = false)
        val service = FakeService()
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val free = ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = FreeTier.baseUrl(config.normalizedUrl, "1234567890abcdef"),
            model = FreeTier.MODEL,
            apiKey = "",
            savedAt = 1L,
        )
        val manager = manager(service, store, auth, { free }, applied)

        manager.useFree()

        assertTrue("已是初级教师时不重复写入", applied.isEmpty())
    }

    @Test
    fun `signed out user cannot redeem or use pro`() {
        val auth = FakeAuth(signedIn = false)
        val service = FakeService()
        val store = InMemoryProStore()
        val applied = mutableListOf<ModelSettings>()
        val manager = manager(service, store, auth, { byok }, applied)

        manager.redeem("LJPRO-CODE")
        assertEquals(0, service.redeemCalls)
        assertTrue(manager.state.value.error!!.contains("请先登录"))
        manager.usePro()
        assertEquals(0, service.issueCalls)
        assertTrue(applied.isEmpty())
    }

    @Test
    fun `reset clears stored credentials and fallback`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val store = InMemoryProStore(initialToken = "ljpro_old", initialFallback = byok)
        val manager = manager(service, store, auth, { byok }, mutableListOf())

        manager.reset()

        assertNull(store.token())
        assertNull(store.fallbackSettings())
        assertFalse(manager.state.value.active)
    }

    @Test
    fun `signing out clears local token and restores fallback when model still points at pro`() {
        val auth = FakeAuth(signedIn = true)
        val service = FakeService()
        val store = InMemoryProStore(initialToken = "ljpro_keep", initialFallback = byok)
        val applied = mutableListOf<ModelSettings>()
        val proSettings = ProTier.settings(config.normalizedUrl, 500L)
        val manager = manager(service, store, auth, { proSettings }, applied)

        auth.account.value = AccountUiState(configured = true, signedIn = false)

        assertEquals(byok.copy(savedAt = 999L), applied.last())
        assertNull(store.token())
        assertFalse(manager.state.value.signedIn)
        assertFalse(manager.state.value.active)
    }
}
