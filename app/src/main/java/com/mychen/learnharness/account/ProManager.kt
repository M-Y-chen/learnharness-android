package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.store.ProStore
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.ProTier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 理阶 Pro 状态机：登录后读取状态、兑换码开通、启用/停用 Pro 模型。
 *
 * - 凭证写入 [ProStore]（不进入 ModelSettings/云同步/保险库）；
 * - 启用 Pro 前保存当前模型设置作为回退快照，切回原设置时恢复；
 * - 账号切换/清空本地数据时由 ViewModel 调用 [reset] 清除凭证与回退。
 */
class ProManager(
    private val auth: ProAuth,
    private val config: SupabaseConfig,
    private val service: ProService,
    private val store: ProStore,
    private val settingsProvider: () -> ModelSettings,
    private val applySettings: (ModelSettings) -> Unit,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val _state = MutableStateFlow(
        ProUiState(available = config.isConfigured, hasLocalToken = store.token() != null),
    )
    val state: StateFlow<ProUiState> = _state.asStateFlow()

    private var lastUserId: String? = null

    init {
        scope.launch {
            auth.account.collect { accountState -> onAccountState(accountState) }
        }
    }

    private fun onAccountState(accountState: AccountUiState) {
        if (!config.isConfigured) {
            lastUserId = null
            _state.value = ProUiState(available = false)
            return
        }
        val userId = if (accountState.signedIn) accountState.user?.id else null
        if (userId == null) {
            val wasSignedIn = lastUserId != null
            lastUserId = null
            if (wasSignedIn) {
                // 退出登录/会话失效：Pro 权益按账号绑定；清除本机凭证，若当前仍指向 Pro 则恢复原设置。
                if (ProTier.isPro(settingsProvider())) stopPro()
                runCatching { store.clearAll() }
                _state.value = ProUiState(available = true, signedIn = false)
            } else {
                _state.update { it.copy(available = true, signedIn = false) }
            }
            return
        }
        _state.update { it.copy(available = true, signedIn = true) }
        if (lastUserId != userId) {
            lastUserId = userId
            refresh()
        }
    }

    /** 账号切换或清空本地数据时清除 Pro 凭证、回退快照与状态。 */
    fun reset() {
        runCatching { store.clearAll() }
        lastUserId = null
        _state.value = ProUiState(
            available = config.isConfigured,
            signedIn = auth.account.value.signedIn,
            hasLocalToken = store.token() != null,
        )
    }

    fun refresh() {
        if (!config.isConfigured) {
            _state.value = ProUiState(available = false)
            return
        }
        if (!auth.account.value.signedIn) {
            _state.update { it.copy(signedIn = false, error = "请先登录账号，再查看或开通高级教师。") }
            return
        }
        if (_state.value.busy) return
        scope.launch(ioDispatcher) {
            _state.update { it.copy(busy = true, error = null, notice = null) }
            val outcome = auth.withAccessToken { token -> service.status(token) }
            applyOutcome(outcome, successNotice = null)
        }
    }

    fun redeem(code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) {
            _state.update { it.copy(error = "请输入兑换码。") }
            return
        }
        startAction { token -> service.redeem(token, trimmed) }
    }

    fun usePro() {
        startAction { token -> service.issueToken(token) }
    }

    private fun startAction(call: suspend (String) -> ApiOutcome<ProStatus>) {
        if (!config.isConfigured) {
            _state.value = ProUiState(available = false)
            return
        }
        if (!auth.account.value.signedIn) {
            _state.update { it.copy(error = "请先登录账号，再开通或使用高级教师。") }
            return
        }
        if (_state.value.busy) return
        scope.launch(ioDispatcher) {
            _state.update { it.copy(busy = true, error = null, notice = null) }
            when (val outcome = auth.withAccessToken { token -> call(token) }) {
                is ApiOutcome.Success -> {
                    val status = outcome.value
                    val issued = status.issuedToken?.trim().orEmpty()
                    if (issued.isEmpty()) {
                        _state.update { it.copy(busy = false, error = "Pro 服务未返回凭证，请刷新后重试。") }
                    } else {
                        val current = settingsProvider()
                        if (!ProTier.isPro(current)) {
                            runCatching { store.saveFallbackSettings(current) }
                        }
                        store.saveToken(issued)
                        // 保留用户已填的独立 DeepSeek 语音识别 Key：Pro 语音可用，但自备 Key 仍优先且不应丢失。
                        val next = ProTier.settings(
                            supabaseUrl = config.normalizedUrl,
                            nowMs = clock(),
                            deepseekAsrKey = current.deepseekAsrKey,
                        )
                        val applied = runCatching { applySettings(next) }
                        if (applied.isFailure) {
                            _state.update { it.copy(busy = false, error = "高级教师凭证已保存，但切换模型设置失败，请重试。") }
                        } else {
                            applyOutcome(ApiOutcome.Success(status), successNotice = status.message ?: "已切换到高级教师模型。")
                        }
                    }
                }

                is ApiOutcome.Failure -> _state.update { it.copy(busy = false, error = outcome.message) }
            }
        }
    }

    /** 切回启用 Pro 前的模型设置（无快照时回退到免费体验；不做网络请求，保留 Pro 权益与凭证）。 */
    fun stopPro() {
        if (!ProTier.isPro(settingsProvider())) return
        val current = settingsProvider()
        val fallback = runCatching { store.fallbackSettings() }.getOrNull()
        // 恢复的旧设置必须带新的 savedAt：否则账号同步会把云端较新的 Pro 设置按 LWW 再应用回来。
        // 同时保留当前（Pro 期间可能新填/修改的）独立语音 Key，避免切回后丢失。
        // 兼容旧版本：Pro 设置曾清空 Key，此时回退到启用 Pro 前快照里保存的 Key。
        val preservedAsrKey = current.deepseekAsrKey.ifBlank { fallback?.deepseekAsrKey.orEmpty() }
        val next = (fallback ?: freeFallback()).copy(
            savedAt = clock(),
            deepseekAsrKey = preservedAsrKey,
        )
        runCatching { applySettings(next) }
        // 保留回退快照直到下次启用 Pro：若同步/网络异常导致设置被远端覆盖，用户可再次切回。
        _state.update { it.copy(notice = "已切回原设置；高级教师权益仍保留，可随时再次启用。", error = null) }
    }

    /**
     * 切换到初级教师（免费体验）：保留高级教师权益、凭证与回退快照；不做网络请求。
     * 与 [stopPro] 不同，这里明确使用免费体验，而不是恢复启用 Pro 前的自定义设置。
     */
    fun useFree() {
        if (FreeTier.isFree(settingsProvider())) return
        if (!config.isConfigured) {
            _state.update { it.copy(error = "当前构建未配置初级教师（免费体验）服务。", busy = false) }
            return
        }
        // 保留独立的 DeepSeek 语音识别 Key：切到初级教师不应丢掉用户已保存的语音配置。
        // 当前值为空时（旧版本 Pro 设置曾清空 Key）回退到启用 Pro 前的快照。
        val currentAsrKey = settingsProvider().deepseekAsrKey
        val preservedAsrKey = currentAsrKey.ifBlank {
            runCatching { store.fallbackSettings()?.deepseekAsrKey }.getOrNull().orEmpty()
        }
        val next = freeFallback().copy(savedAt = clock(), deepseekAsrKey = preservedAsrKey)
        val applied = runCatching { applySettings(next) }
        if (applied.isFailure) {
            _state.update { it.copy(error = "切换到初级教师失败，请重试。", busy = false) }
        } else {
            _state.update { it.copy(notice = "已切换到初级教师（免费体验）；高级教师权益仍保留。", error = null, busy = false) }
        }
    }

    private fun freeFallback(): ModelSettings {
        val url = config.normalizedUrl
        return if (url.isNotBlank()) {
            ModelSettings(
                provider = ProviderPreset.CUSTOM,
                baseUrl = FreeTier.baseUrl(url, FreeTier.newInstallId()),
                model = FreeTier.MODEL,
                apiKey = "",
                deepseekAsrKey = "",
                savedAt = clock(),
            )
        } else {
            ModelSettings()
        }
    }

    private fun applyOutcome(outcome: ApiOutcome<ProStatus>, successNotice: String?) {
        when (outcome) {
            is ApiOutcome.Success -> {
                val status = outcome.value
                _state.update {
                    it.copy(
                        available = true,
                        signedIn = true,
                        busy = false,
                        loaded = true,
                        active = status.active,
                        plan = status.plan,
                        planName = status.planName?.takeIf { name -> name.isNotBlank() } ?: ProTier.LABEL,
                        priceCny = status.priceCny,
                        activeUntilMs = status.activeUntilMs,
                        limits = status.limits,
                        usage = status.usage,
                        remaining = status.remaining,
                        hasToken = status.hasToken || !status.issuedToken.isNullOrBlank(),
                        hasLocalToken = store.token() != null,
                        error = null,
                        notice = successNotice,
                    )
                }
            }

            is ApiOutcome.Failure -> _state.update { it.copy(busy = false, error = outcome.message) }
        }
    }
}
