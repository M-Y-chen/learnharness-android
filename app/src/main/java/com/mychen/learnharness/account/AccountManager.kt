package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.vault.VaultManager
import com.mychen.learnharness.vault.VaultStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient

/**
 * 账号与云同步的总控（状态机 + 编排）：
 *
 *  - 认证：登录/注册 →（拉取 profile）→ 决定直接绑定、首次合并确认或切换账号确认；待确认不持久化 token、不绑定、不同步；
 *  - 换账号硬门槛：metadata.userId 与当前 uid 不一致时，同步引擎拒绝运行；切换账号必须先经用户确认清理本机旧账号数据；
 *  - 退出登录：清 token/Keystore 缓存/vault 派生密钥缓存，保留本机数据与 metadata.userId；
 *  - 清空本地数据（由界面调用 [onLocalDataCleared]）：清账号绑定、token、vault 本地信封与缓存、元数据、云端会话列表；
 *    **不删除云端数据**，重新登录可恢复；
 *  - 401：刷新一次后重试原请求；刷新失败/refresh token 失效 → 标记登录过期，保留本地数据与元数据，要求重新登录；
 *  - 同步：登录后、手动「立即同步」、本地数据变更去抖；同一时刻只跑一个周期（[opsMutex]），失败按可重试类别有限退避；
 *  - 不记录密码、同步口令、派生 key、明文 API Key、token 或完整 payload 到日志。
 */
class AccountManager(
    private val config: SupabaseConfig,
    private val repository: LearnRepository,
    private val settingsProvider: () -> ModelSettings,
    private val applySettings: (ModelSettings) -> Unit,
    private val clearLocalState: () -> Unit,
    private val metaStore: SyncMetaStore,
    private val tokenStore: TokenStore,
    private val vaultStore: VaultStore,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = System::currentTimeMillis,
    /** 返回 false 时本轮同步跳过（例如本机正在流式生成，避免远端会话覆盖进行中的内容）；生成结束后会再次触发。 */
    private val syncAllowed: () -> Boolean = { true },
    /** 复习数据存储（可选；为 null 时同步忽略 shared.review_*，旧测试不受影响）。 */
    private val reviewStore: ReviewStore? = null,
    /** 同步采用/删除远端 review 数据（或采用推送返回行）后回调：调用方刷新 Review UI 并重排提醒。 */
    private val onReviewApplied: () -> Unit = {},
    httpClient: OkHttpClient = SupabaseHttp.defaultHttpClient(),
) : ProAuth {
    private val http = SupabaseHttp(config, httpClient, clock, ioDispatcher)

    private val _account = MutableStateFlow(AccountUiState(configured = config.isConfigured))
    override val account: StateFlow<AccountUiState> = _account.asStateFlow()

    private val _sync = MutableStateFlow(SyncUiState())
    val sync: StateFlow<SyncUiState> = _sync.asStateFlow()

    private val _cloudConversations = MutableStateFlow<List<CloudConversation>>(emptyList())
    val cloudConversations: StateFlow<List<CloudConversation>> = _cloudConversations.asStateFlow()

    private val syncEngine = SyncEngine(
        repository = repository,
        metaStore = metaStore,
        settingsProvider = settingsProvider,
        applySettings = applySettings,
        clock = clock,
        ioDispatcher = ioDispatcher,
        reviewStore = reviewStore,
    )

    private val syncApi: SyncApi = object : SyncApi {
        override suspend fun pullAll(): ApiOutcome<List<RemoteRecord>> =
            authed { token -> http.pullRecords(token) }

        override suspend fun push(records: List<PushRecord>): ApiOutcome<List<RemoteRecord>> =
            authed { token -> http.pushRecords(token, records) }
    }

    private val vaultManager = VaultManager(
        api = syncApi,
        metaStore = metaStore,
        store = vaultStore,
        currentSettings = settingsProvider,
        applySettings = applySettings,
        clock = clock,
    )

    val vaultState: StateFlow<VaultUiState> get() = vaultManager.state

    private val opsMutex = Mutex()
    private var currentSession: AuthSession? = null

    /** 只有真正绑定/登录成功或恢复已有持久化会话后才允许把刷新后的 token 写入安全存储。 */
    private var allowTokenPersist = false
    private var debounceJob: Job? = null
    private var autoRetryJob: Job? = null
    private var retryAttempt = 0

    private sealed interface RefreshResult {
        data class Refreshed(val session: AuthSession) : RefreshResult
        data class Expired(val message: String) : RefreshResult
        data class Failed(val message: String) : RefreshResult
    }

    init {
        _account.value = AccountUiState(configured = config.isConfigured)
        if (config.isConfigured) {
            scope.launch(ioDispatcher) {
                opsMutex.withLock { restoreLocked() }
            }
        }
    }

    // -----------------------------------------------------------------------
    // 对外操作（异步；状态通过 StateFlow 呈现）
    // -----------------------------------------------------------------------

    fun signIn(email: String, password: String) {
        scope.launch(ioDispatcher) { opsMutex.withLock { signInLocked(email, password) } }
    }

    fun signUp(email: String, password: String, displayName: String) {
        scope.launch(ioDispatcher) { opsMutex.withLock { signUpLocked(email, password, displayName) } }
    }

    fun confirmPending() {
        scope.launch(ioDispatcher) { opsMutex.withLock { confirmPendingLocked() } }
    }

    fun cancelPending() {
        scope.launch(ioDispatcher) { opsMutex.withLock { cancelPendingLocked() } }
    }

    fun logout() {
        scope.launch(ioDispatcher) { opsMutex.withLock { logoutLocked() } }
    }

    /** 手动「立即同步」。 */
    fun syncNow() {
        if (!config.isConfigured) return
        debounceJob?.cancel()
        autoRetryJob?.cancel()
        retryAttempt = 0
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                if (_account.value.signedIn && currentSession != null) runSyncLocked()
            }
        }
    }

    /** 本地数据变更后去抖同步（1.5 秒）。未登录/未配置时不做事。 */
    fun scheduleSync() {
        if (!config.isConfigured || !_account.value.signedIn) return
        debounceJob?.cancel()
        debounceJob = scope.launch(ioDispatcher) {
            delay(DEBOUNCE_MS)
            opsMutex.withLock {
                if (_account.value.signedIn && currentSession != null) runSyncLocked()
            }
        }
    }

    /** 设置保存后调用：若保险库已解锁，先把本机非空 Key 合并进云端 vault（新 IV），再触发设置同步。 */
    fun onLocalSettingsSaved() {
        if (!config.isConfigured) return
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                if (_account.value.signedIn && vaultManager.state.value.status == VaultStatus.UNLOCKED) {
                    vaultManager.mergeLocalKeys()
                }
            }
            scheduleSync()
        }
    }

    /** `clearAllData`（清空本机数据）后调用：清账号绑定/token/vault/元数据/云列表；不删除云端数据。 */
    fun onLocalDataCleared() {
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                val session = currentSession ?: _account.value.pending?.session
                resetSessionMemoryLocked()
                metaStore.clear()
                vaultManager.resetForAccount()
                _cloudConversations.value = emptyList()
                _sync.value = SyncUiState()
                _account.value = AccountUiState(configured = config.isConfigured)
                retryAttempt = 0
                if (session != null) bestEffortLogout(session)
            }
        }
    }

    fun updateDisplayName(displayName: String) {
        scope.launch(ioDispatcher) { opsMutex.withLock { updateDisplayNameLocked(displayName) } }
    }

    fun dismissMessages() {
        _account.update { it.copy(error = null, notice = null) }
        vaultManager.dismissMessages()
    }

    /**
     * 在登录态下执行账号级扩展请求（如理阶 Pro 状态/兑换）；自动处理 token 刷新与 401 重试一次。
     * 未登录返回 401 失败；不打印 token/请求体。
     */
    override suspend fun <T> withAccessToken(call: suspend (String) -> ApiOutcome<T>): ApiOutcome<T> = authed(call)

    // ---- Vault 操作（登录后可用；由 opsMutex 与同步串行） ----

    fun setVaultPassphrase(passphrase: String) {
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                if (_account.value.signedIn) vaultManager.setPassphrase(passphrase)
            }
        }
    }

    fun unlockVault(passphrase: String) {
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                if (_account.value.signedIn) vaultManager.unlock(passphrase)
            }
        }
    }

    fun lockVault() {
        scope.launch(ioDispatcher) { opsMutex.withLock { vaultManager.lock() } }
    }

    fun resetVaultPassphrase(newPassphrase: String) {
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                if (_account.value.signedIn) vaultManager.resetPassphrase(newPassphrase)
            }
        }
    }

    // -----------------------------------------------------------------------
    // 认证流程（均在 opsMutex 内）
    // -----------------------------------------------------------------------

    private suspend fun signInLocked(email: String, password: String) {
        if (!requireConfiguredLocked()) return
        if (_account.value.busy || _account.value.pending != null) return
        val trimmedEmail = email.trim()
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            setAuthError("请输入正确的邮箱地址")
            return
        }
        if (password.isEmpty()) {
            setAuthError("请输入密码")
            return
        }
        _account.update { it.copy(busy = true, error = null, notice = null) }
        val outcome = runCatching { http.signIn(trimmedEmail, password) }
            .getOrElse { AuthOutcome.Failure("网络不可用，请检查网络后重试", retryable = true) }
        when (outcome) {
            is AuthOutcome.Success -> completeAfterAuthResponseLocked(outcome.session)
            is AuthOutcome.EmailConfirmationRequired -> setAuthError("请查收验证邮件；本应用建议管理员在 Supabase 关闭 Confirm email 后重试。")
            is AuthOutcome.Failure -> setAuthError(outcome.message)
        }
    }

    private suspend fun signUpLocked(email: String, password: String, displayName: String) {
        if (!requireConfiguredLocked()) return
        if (_account.value.busy || _account.value.pending != null) return
        val trimmedEmail = email.trim()
        val trimmedName = displayName.trim()
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            setAuthError("请输入正确的邮箱地址")
            return
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            setAuthError("密码至少 $MIN_PASSWORD_LENGTH 位")
            return
        }
        if (trimmedName.isEmpty() || trimmedName.length > MAX_DISPLAY_NAME_LENGTH) {
            setAuthError("昵称需为 1–$MAX_DISPLAY_NAME_LENGTH 个字符")
            return
        }
        _account.update { it.copy(busy = true, error = null, notice = null) }
        val outcome = runCatching { http.signUp(trimmedEmail, password, trimmedName) }
            .getOrElse { AuthOutcome.Failure("网络不可用，请检查网络后重试", retryable = true) }
        when (outcome) {
            is AuthOutcome.Success -> completeAfterAuthResponseLocked(outcome.session)
            is AuthOutcome.EmailConfirmationRequired -> setAuthError(
                "注册成功，但项目仍开启邮箱验证：请管理员在 Supabase 关闭 Confirm email 后重试，或查收验证邮件后登录。",
            )

            is AuthOutcome.Failure -> setAuthError(outcome.message)
        }
    }

    /** 收到有效会话后：拉取 profile，再决定直接登录/首次合并确认/切换账号确认。 */
    private suspend fun completeAfterAuthResponseLocked(session: AuthSession) {
        // 待确认期间不持久化 token。
        currentSession = session
        allowTokenPersist = false
        val profile = fetchProfileBestEffortLocked(session.user)
        val active = currentSession ?: return // 刷新失败已被标记为登录过期
        completeAuthDecisionLocked(active, profile)
    }

    private fun completeAuthDecisionLocked(session: AuthSession, profile: UserProfile?) {
        val meta = runCatching { metaStore.load() }.getOrNull()
        val summary = localDataSummary()
        when {
            meta?.userId == session.user.id -> enterSignedInLocked(session, profile, persistToken = true)
            !meta?.userId.isNullOrEmpty() -> enterPendingLocked(
                PendingKind.SWITCH_ACCOUNT, session, profile, summary,
            )

            summary.hasLocalData -> enterPendingLocked(
                PendingKind.MERGE_LOCAL, session, profile, summary,
            )

            else -> {
                val fresh = SyncMeta(
                    userId = session.user.id,
                    email = session.user.email,
                    boundAt = clock(),
                )
                metaStore.save(fresh)
                enterSignedInLocked(session, profile, persistToken = true)
            }
        }
    }

    private fun enterPendingLocked(
        kind: PendingKind,
        session: AuthSession,
        profile: UserProfile?,
        summary: LocalDataSummary,
    ) {
        // 待确认：不持久化 token、不绑定、不同步；取消则丢弃 pending。
        tokenStore.clear()
        currentSession = null
        allowTokenPersist = false
        _account.value = AccountUiState(
            configured = true,
            pending = PendingConfirmation(kind, session, profile, summary),
            busy = false,
        )
    }

    private fun enterSignedInLocked(session: AuthSession, profile: UserProfile?, persistToken: Boolean) {
        currentSession = session
        allowTokenPersist = true
        if (persistToken) tokenStore.save(session)
        vaultManager.prepareForAccount()
        val meta = runCatching { metaStore.load() }.getOrNull()
        _account.value = AccountUiState(
            configured = true,
            signedIn = true,
            user = session.user,
            profile = profile,
        )
        _sync.value = SyncUiState(lastSyncedAt = meta?.lastSyncedAt)
        _cloudConversations.value = emptyList()
        retryAttempt = 0
        // 登录后立即同步（当前协程仍持有 opsMutex；新协程会在锁释放后运行）。
        scope.launch(ioDispatcher) {
            opsMutex.withLock {
                if (_account.value.signedIn && currentSession != null) runSyncLocked()
            }
        }
    }

    private suspend fun confirmPendingLocked() {
        val pending = _account.value.pending ?: return
        if (_account.value.busy) return
        _account.update { it.copy(busy = true, error = null, notice = null) }
        val session = pending.session
        when (pending.kind) {
            PendingKind.MERGE_LOCAL -> {
                // 用户明确确认合并本机数据：清掉可能残留的旧保险库/元数据后重新绑定（不把旧 vault 传到新账号）。
                vaultManager.resetForAccount()
                val fresh = SyncMeta(
                    userId = session.user.id,
                    email = session.user.email,
                    boundAt = clock(),
                )
                metaStore.save(fresh)
                enterSignedInLocked(session, pending.profile, persistToken = true)
            }

            PendingKind.SWITCH_ACCOUNT -> {
                // 切换账号必须先清理本机旧账号的学习数据、设置/Key 与旧保险库缓存（云端旧账号数据不受影响）。
                clearLocalState()
                vaultManager.resetForAccount()
                metaStore.clear()
                _cloudConversations.value = emptyList()
                _sync.value = SyncUiState()
                val fresh = SyncMeta(
                    userId = session.user.id,
                    email = session.user.email,
                    boundAt = clock(),
                )
                metaStore.save(fresh)
                enterSignedInLocked(session, pending.profile, persistToken = true)
            }
        }
    }

    private suspend fun cancelPendingLocked() {
        val pending = _account.value.pending ?: return
        currentSession = null
        allowTokenPersist = false
        tokenStore.clear()
        _account.value = AccountUiState(configured = true, notice = "已取消登录，本机数据保持不变。")
        bestEffortLogout(pending.session)
    }

    private fun logoutLocked() {
        if (_account.value.pending != null) {
            // 待确认时退出 = 取消 pending；由调用方在协程中执行，这里直接同步处理并尽力登出。
            val pending = _account.value.pending ?: return
            currentSession = null
            allowTokenPersist = false
            tokenStore.clear()
            _account.value = AccountUiState(configured = true, notice = "已取消登录，本机数据保持不变。")
            bestEffortLogout(pending.session)
            return
        }
        val session = currentSession
        resetSessionMemoryLocked()
        vaultManager.onSignOut()
        _cloudConversations.value = emptyList()
        _sync.value = SyncUiState()
        _account.value = AccountUiState(configured = true, notice = "已退出登录；本机数据与账号绑定保留。")
        retryAttempt = 0
        if (session != null) bestEffortLogout(session)
    }

    /** 清除内存会话与待确认状态、token、缓存任务（保留 meta 与本机数据）。 */
    private fun resetSessionMemoryLocked() {
        debounceJob?.cancel()
        debounceJob = null
        autoRetryJob?.cancel()
        autoRetryJob = null
        currentSession = null
        allowTokenPersist = false
        tokenStore.clear()
    }

    /** 尽力通知服务端登出（失败忽略；本地已清除 token）。 */
    private fun bestEffortLogout(session: AuthSession) {
        scope.launch(ioDispatcher) {
            runCatching { http.signOut(session.accessToken) }
        }
    }

    private suspend fun updateDisplayNameLocked(displayName: String) {
        val session = currentSession ?: return
        val trimmed = displayName.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_DISPLAY_NAME_LENGTH) {
            _account.update { it.copy(error = "昵称需为 1–$MAX_DISPLAY_NAME_LENGTH 个字符") }
            return
        }
        _account.update { it.copy(busy = true, error = null, notice = null) }
        val outcome = authed { token ->
            http.updateDisplayName(token, session.user.id, session.user.email, trimmed)
        }
        if (currentSession == null) return
        when (outcome) {
            is ApiOutcome.Success -> _account.update {
                it.copy(busy = false, profile = outcome.value, notice = "昵称已更新")
            }

            is ApiOutcome.Failure -> _account.update { it.copy(busy = false, error = outcome.message) }
        }
    }

    // -----------------------------------------------------------------------
    // 会话恢复与刷新
    // -----------------------------------------------------------------------

    private suspend fun restoreLocked() {
        val stored = runCatching { tokenStore.load() }.getOrNull() ?: return
        currentSession = stored
        allowTokenPersist = true
        if (clock() >= stored.expiresAtMs - REFRESH_MARGIN_MS) {
            when (val refreshed = refreshSessionLocked()) {
                is RefreshResult.Refreshed -> Unit
                is RefreshResult.Expired -> {
                    expireSessionLocked(refreshed.message)
                    return
                }

                is RefreshResult.Failed -> {
                    // 网络问题：不销毁持久化 token；本次不登录，提示用户稍后重试/重新登录。
                    currentSession = null
                    allowTokenPersist = false
                    _account.value = AccountUiState(
                        configured = true,
                        error = "无法刷新登录状态：${refreshed.message}",
                    )
                    return
                }
            }
        }
        val session = currentSession ?: return
        val profile = fetchProfileBestEffortLocked(session.user)
        if (currentSession == null) return
        val active = currentSession ?: return
        val meta = runCatching { metaStore.load() }.getOrNull()
        when {
            meta?.userId == active.user.id -> enterSignedInLocked(active, profile, persistToken = true)
            !meta?.userId.isNullOrEmpty() -> {
                // 本机绑定的是另一个账号，却存在该账号 token：保守处理，不自动绑定/上传。
                resetSessionMemoryLocked()
                vaultManager.onSignOut()
                _account.value = AccountUiState(
                    configured = true,
                    error = "检测到本机账号绑定与登录状态不一致，请重新登录。",
                )
            }

            else -> completeAuthDecisionLocked(active, profile)
        }
    }

    private suspend fun fetchProfileBestEffortLocked(user: AuthUser): UserProfile? {
        val outcome = authed { token -> http.fetchProfile(token, user.id) }
        if (currentSession == null) return null
        return when (outcome) {
            is ApiOutcome.Success -> outcome.value ?: fallbackProfile(user)
            is ApiOutcome.Failure -> fallbackProfile(currentSession?.user ?: user)
        }
    }

    private fun fallbackProfile(user: AuthUser): UserProfile = UserProfile(
        id = user.id,
        email = user.email,
        displayName = user.displayName?.trim().orEmpty(),
    )

    /** 刷新一次 access token；成功时轮换保存 refresh token（仅当允许持久化时）。 */
    private suspend fun refreshSessionLocked(): RefreshResult {
        val session = currentSession ?: return RefreshResult.Expired("登录已过期，请重新登录（本地数据保留）。")
        val outcome = runCatching { http.refresh(session.refreshToken) }
            .getOrElse { AuthOutcome.Failure("网络不可用，请检查网络后重试", retryable = true) }
        return when (outcome) {
            is AuthOutcome.Success -> {
                val newSession = outcome.session.let {
                    if (it.user.id.isBlank()) it.copy(user = session.user) else it
                }
                currentSession = newSession
                if (allowTokenPersist) tokenStore.save(newSession)
                RefreshResult.Refreshed(newSession)
            }

            is AuthOutcome.EmailConfirmationRequired -> RefreshResult.Failed("刷新登录状态失败，请重新登录。")
            is AuthOutcome.Failure -> when {
                outcome.authExpired || outcome.httpStatus == 401 || outcome.httpStatus == 403 ->
                    RefreshResult.Expired(outcome.message.ifBlank { "登录已过期，请重新登录（本地数据保留）。" })

                else -> RefreshResult.Failed(outcome.message.ifBlank { "网络不可用，请检查网络后重试。" })
            }
        }
    }

    /**
     * 带登录态的请求：过期前主动刷新；收到 401 刷新一次后重试原请求；刷新失败标记登录过期并保留本地数据。
     */
    private suspend fun <T> authed(call: suspend (String) -> ApiOutcome<T>): ApiOutcome<T> {
        var session = currentSession
            ?: return ApiOutcome.Failure("请先登录。", httpStatus = 401, authExpired = true)
        if (clock() >= session.expiresAtMs - REFRESH_MARGIN_MS) {
            when (val refreshed = refreshSessionLocked()) {
                is RefreshResult.Refreshed -> session = refreshed.session
                is RefreshResult.Expired -> {
                    expireSessionLocked(refreshed.message)
                    return ApiOutcome.Failure(refreshed.message, httpStatus = 401, authExpired = true)
                }

                is RefreshResult.Failed -> return ApiOutcome.Failure(refreshed.message, retryable = true)
            }
        }
        val first = call(session.accessToken)
        if (first is ApiOutcome.Failure && first.authExpired) {
            when (val refreshed = refreshSessionLocked()) {
                is RefreshResult.Refreshed -> {
                    val second = call(refreshed.session.accessToken)
                    if (second is ApiOutcome.Failure && second.authExpired) {
                        val message = "登录已过期，请重新登录（本地数据保留）。"
                        expireSessionLocked(message)
                        return ApiOutcome.Failure(message, httpStatus = 401, authExpired = true)
                    }
                    return second
                }

                is RefreshResult.Expired -> {
                    expireSessionLocked(refreshed.message)
                    return ApiOutcome.Failure(refreshed.message, httpStatus = 401, authExpired = true)
                }

                is RefreshResult.Failed -> return ApiOutcome.Failure(refreshed.message, retryable = true)
            }
        }
        return first
    }

    /** 刷新失败/会话失效：保留本机数据、metadata 与绑定；清除 token 与 vault 缓存；要求重新登录。 */
    private fun expireSessionLocked(message: String) {
        resetSessionMemoryLocked()
        vaultManager.onSignOut()
        _cloudConversations.value = emptyList()
        _account.value = AccountUiState(
            configured = config.isConfigured,
            sessionExpired = true,
            error = message.ifBlank { "登录已过期，请重新登录（本地数据保留）。" },
        )
        val currentSync = _sync.value
        _sync.value = currentSync.copy(phase = SyncPhase.FAILED, error = message.ifBlank { "登录已过期，请重新登录（本地数据保留）。" })
        retryAttempt = 0
    }

    // -----------------------------------------------------------------------
    // 同步周期
    // -----------------------------------------------------------------------

    private suspend fun runSyncLocked() {
        val session = currentSession ?: return
        if (!_account.value.signedIn) return
        // 生成期间不推送/合入会话，避免未完成的 STREAMING 内容被上传或被远端覆盖；生成结束/停止/失败后会再次触发同步。
        if (!syncAllowed()) return
        _sync.update { it.copy(phase = SyncPhase.SYNCING, error = null) }
        val result = try {
            syncEngine.sync(syncApi, session.user.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SyncRunResult(
                success = false,
                error = "同步失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}",
                retryable = true,
            )
        }
        if (result.vaultSeen) {
            vaultManager.applyRemote(
                payload = result.remoteVaultPayload,
                present = result.remoteVaultPresent,
                clientUpdatedAtMs = result.remoteVaultClientUpdatedAtMs,
            )
        }
        // 远端 review 数据被采用/删除（即使随后推送失败）：先刷新 UI 并重排提醒，再返回失败状态。
        if (result.reviewChanged) {
            runCatching { onReviewApplied() }
        }
        if (!result.success) {
            _sync.update {
                it.copy(phase = SyncPhase.FAILED, error = result.error ?: "同步失败，请稍后重试。")
            }
            if (result.retryable) scheduleAutoRetryLocked()
            return
        }
        _cloudConversations.value = result.cloudConversations
        val lastSynced = runCatching { metaStore.load()?.lastSyncedAt }.getOrNull() ?: clock()
        _sync.value = SyncUiState(
            phase = SyncPhase.SUCCESS,
            lastSyncedAt = lastSynced,
            error = null,
            summary = result.summary,
        )
        retryAttempt = 0
    }

    /** 可重试失败（网络/429/5xx）有限退避：3s → 6s → 12s，最多 3 次；手动立即同步会重置。 */
    private fun scheduleAutoRetryLocked() {
        if (currentSession == null || !_account.value.signedIn) return
        if (retryAttempt >= MAX_AUTO_RETRIES) return
        val delayMs = AUTO_RETRY_BASE_MS shl retryAttempt
        retryAttempt++
        autoRetryJob?.cancel()
        autoRetryJob = scope.launch(ioDispatcher) {
            delay(delayMs)
            opsMutex.withLock {
                if (_account.value.signedIn && currentSession != null) runSyncLocked()
            }
        }
    }

    // -----------------------------------------------------------------------
    // 小工具
    // -----------------------------------------------------------------------

    private fun localDataSummary(): LocalDataSummary {
        val reviewState = runCatching { reviewStore?.currentState() }.getOrNull()
        return LocalDataSummary(
            sessions = repository.sessions.value.size,
            notes = repository.notes.value.size,
            settingsSaved = settingsProvider().savedAt > 0L,
            reviewItems = reviewState?.items?.size ?: 0,
            reviewSettingsSaved = (reviewState?.settingsSavedAt ?: 0L) > 0L,
        )
    }

    private fun requireConfiguredLocked(): Boolean {
        if (config.isConfigured) return true
        setAuthError("账号服务未配置（构建时未提供 SUPABASE_URL / SUPABASE_ANON_KEY），本地学习功能不受影响。")
        return false
    }

    private fun setAuthError(message: String) {
        _account.update { it.copy(busy = false, error = message) }
    }

    companion object {
        const val DEBOUNCE_MS = 1_500L
        const val REFRESH_MARGIN_MS = 60_000L
        const val MIN_PASSWORD_LENGTH = 6
        const val MAX_DISPLAY_NAME_LENGTH = 30
        const val AUTO_RETRY_BASE_MS = 3_000L
        const val MAX_AUTO_RETRIES = 3
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    }
}
