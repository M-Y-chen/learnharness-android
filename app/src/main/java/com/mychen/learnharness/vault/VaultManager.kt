package com.mychen.learnharness.vault

import com.mychen.learnharness.account.ApiOutcome
import com.mychen.learnharness.account.PushRecord
import com.mychen.learnharness.account.RemoteRecord
import com.mychen.learnharness.account.SyncApi
import com.mychen.learnharness.account.SyncCollections
import com.mychen.learnharness.account.SyncHashing
import com.mychen.learnharness.account.SyncMeta
import com.mychen.learnharness.account.SyncMetaStore
import com.mychen.learnharness.account.VaultSnapshot
import com.mychen.learnharness.account.VaultStatus
import com.mychen.learnharness.account.VaultUiState
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.voice.AsrKeys
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.JsonElement

/**
 * 端到端加密 API Key 保险库（vault）管理器。
 *
 * 语义（与 docs/account-sync-architecture.md §9 对齐）：
 *  - 云端只保存信封 7 字段（v/alg/kdf/iterations/salt/iv/ciphertext）；口令、派生 key、明文绝不上传/写日志/写磁盘；
 *  - 同一口令生命周期：写回**保留 salt/iterations**，只换新随机 12B IV；改/重设口令才生成新 salt；
 *  - 写入前先拉取最新远端、用当前 key 解密并合并未知键，再整包写回；LWW 被拒且 salt 相同 → 合并后换 IV 有限次重试；
 *  - 远端 salt/iterations 与缓存不一致 → 清缓存、锁定、提示输入新口令，**不覆盖远端**；
 *  - 未知 v/alg/kdf/异常 iterations → 不覆盖，状态 UNSUPPORTED，提示升级；
 *  - 错误口令明确报错，不破坏本地数据/其他集合/远端 vault；
 *  - 未解锁/未设置时不写 account.secrets；其他集合照常同步；
 *  - 解锁时恢复本机缺失的 Key（当前 provider 模型 Key、非 DeepSeek 的独立语音 Key），本机非空 Key 优先并合并进 vault。
 *
 * 并发：所有公开操作预期由 AccountManager 的互斥锁串行调用（同一时刻只跑一个同步周期/vault 写入）。
 */
class VaultManager(
    private val api: SyncApi,
    private val metaStore: SyncMetaStore,
    private val store: VaultStore,
    private val currentSettings: () -> ModelSettings,
    private val applySettings: (ModelSettings) -> Unit,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val _state = MutableStateFlow(VaultUiState())
    val state: StateFlow<VaultUiState> = _state.asStateFlow()

    fun dismissMessages() {
        _state.update { it.copy(error = null, notice = null) }
    }

    // -----------------------------------------------------------------------
    // 账号生命周期
    // -----------------------------------------------------------------------

    /** 登录后、首次同步前：按本机 envelope + 有效缓存恢复状态（远端状态由 [applyRemote] 在拉取后更新）。 */
    fun prepareForAccount() {
        val env = store.loadEnvelope()
        if (env == null) {
            _state.value = VaultUiState()
            return
        }
        val cached = store.loadCachedKey()
        if (cached != null && cached.salt == env.salt && cached.iterations == env.iterations) {
            val keys = decryptEnvelope(env, cached.key)
            if (keys != null) {
                _state.value = VaultUiState(status = VaultStatus.UNLOCKED, keyCount = keys.size)
                return
            }
            store.clearCachedKey()
        }
        _state.value = VaultUiState(status = VaultStatus.LOCKED)
    }

    /** 退出登录：清除派生密钥缓存（保留本机 envelope 与元数据供下次登录；不泄露给其他账号）。 */
    fun onSignOut() {
        store.clearCachedKey()
        _state.value = VaultUiState()
    }

    /** 切换账号/清空本地数据：清除缓存与本机 envelope。 */
    fun resetForAccount() {
        store.clearAll()
        _state.value = VaultUiState()
    }

    // -----------------------------------------------------------------------
    // 同步周期中的远端信封处理（拉取后调用）
    // -----------------------------------------------------------------------

    /**
     * 处理拉取到的 account.secrets。只更新本机信封/缓存/状态，不写云端。
     * @param present 是否存在未删除的 account.secrets/api_keys 行
     */
    fun applyRemote(payload: JsonElement?, present: Boolean, clientUpdatedAtMs: Long?) {
        if (!present || payload == null) {
            // 远端没有可用的 vault：若当前已是解锁/锁定状态（本机已有 envelope），保持不变；否则为 NONE。
            val current = _state.value
            if (current.status == VaultStatus.NONE && store.loadEnvelope() == null) {
                updateMetaVaultCleared()
            }
            return
        }
        when (val decoded = VaultEnvelopeCodec.decode(payload)) {
            is EnvelopeDecode.Unsupported -> {
                _state.update {
                    it.copy(
                        status = VaultStatus.UNSUPPORTED,
                        keyCount = 0,
                        busy = false,
                        error = "云端同步口令版本不受支持，请升级应用后再试（不会覆盖云端保险库）。本机其他数据照常同步。",
                    )
                }
            }

            is EnvelopeDecode.Invalid -> {
                _state.update {
                    it.copy(error = "云端保险库数据无法解析，已跳过且不会覆盖云端。")
                }
            }

            is EnvelopeDecode.Ok -> {
                val env = decoded.envelope
                val ts = clientUpdatedAtMs ?: clock()
                val cached = store.loadCachedKey()
                if (cached != null) {
                    if (cached.salt != env.salt || cached.iterations != env.iterations) {
                        store.clearCachedKey()
                        store.saveEnvelope(env)
                        updateMetaVault(env, ts)
                        _state.value = VaultUiState(
                            status = VaultStatus.LOCKED,
                            remotePassphraseChanged = true,
                            error = "云端同步口令已更改，请输入新口令解锁。",
                        )
                        return
                    }
                    val keys = decryptEnvelope(env, cached.key)
                    if (keys == null) {
                        store.clearCachedKey()
                        store.saveEnvelope(env)
                        updateMetaVault(env, ts)
                        _state.value = VaultUiState(
                            status = VaultStatus.LOCKED,
                            error = "无法用本机缓存的同步口令解密云端保险库，请重新输入口令。",
                        )
                        return
                    }
                    store.saveEnvelope(env)
                    updateMetaVault(env, ts)
                    _state.value = VaultUiState(status = VaultStatus.UNLOCKED, keyCount = keys.size)
                    return
                }
                // 本机没有可用缓存：记录远端信封并保持锁定（新设备/退出登录后需输入同步口令）。
                store.saveEnvelope(env)
                updateMetaVault(env, ts)
                val passphraseChanged = _state.value.remotePassphraseChanged && _state.value.status == VaultStatus.LOCKED
                _state.value = VaultUiState(
                    status = VaultStatus.LOCKED,
                    remotePassphraseChanged = passphraseChanged,
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // 用户操作
    // -----------------------------------------------------------------------

    /** 首次设置同步口令：云端已有 vault 时不覆盖，提示先解锁；云端无 vault 时新 salt 加密本机当前 Key 并推送。 */
    suspend fun setPassphrase(passphrase: String): Boolean {
        if (passphrase.length < MIN_PASSPHRASE_LENGTH) {
            return failMessage("同步口令至少 8 位，请重新输入。")
        }
        _state.update { it.copy(busy = true, error = null, notice = null) }
        val pulled = pullSecret()
        if (pulled is SecretPull.Failed) return failMessage(pulled.message)
        val record = (pulled as SecretPull.Ok).record
        if (record?.payload != null) {
            when (val decoded = VaultEnvelopeCodec.decode(record.payload)) {
                is EnvelopeDecode.Ok -> {
                    val env = decoded.envelope
                    store.saveEnvelope(env)
                    updateMetaVault(env, record.clientUpdatedAtMs)
                    _state.value = VaultUiState(
                        status = VaultStatus.LOCKED,
                        error = "云端已存在同步口令保护的 API Key，请输入口令解锁；如忘记口令，可使用「重设口令」。",
                    )
                    return false
                }

                is EnvelopeDecode.Unsupported -> return applyWriteFailure(
                    WriteOutcome.Failure(
                        "云端保险库版本不受支持，请升级应用后再试（不会覆盖云端保险库）。",
                        unsupported = true,
                    ),
                )

                is EnvelopeDecode.Invalid -> return failMessage("云端保险库数据格式无效，已停止操作以免覆盖。")
            }
        }
        val salt = VaultCrypto.randomSalt()
        val saltB64 = VaultCrypto.base64(salt)
        val key = runCatching { VaultCrypto.deriveKey(passphrase, salt, VaultCrypto.ITERATIONS) }.getOrNull()
            ?: return failMessage("无法派生同步密钥，请重试。")
        val localKeys = AsrKeys.localVaultKeys(currentSettings())
        return when (
            val outcome = writeKeys(
                baseSalt = salt,
                baseSaltB64 = saltB64,
                iterations = VaultCrypto.ITERATIONS,
                key = key,
                remoteKeys = emptyMap(),
                remoteTs = null,
                desiredLocal = localKeys,
                excludeIv = null,
            )
        ) {
            is WriteOutcome.Success -> {
                store.saveCachedKey(key, saltB64, VaultCrypto.ITERATIONS)
                store.saveEnvelope(outcome.envelope)
                updateMetaVault(outcome.envelope, outcome.ts)
                _state.value = VaultUiState(
                    status = VaultStatus.UNLOCKED,
                    keyCount = outcome.keys.size,
                    notice = "同步口令已设置，本机 API Key 已加密同步。",
                )
                true
            }

            is WriteOutcome.Failure -> applyWriteFailure(outcome)
        }
    }

    /** 解锁：拉取最新云端信封 → 用口令派生并解密 → 恢复本机缺失 Key → 本机非空 Key 优先合并写回（同 salt、新 IV）。 */
    suspend fun unlock(passphrase: String): Boolean {
        if (passphrase.isEmpty()) return failMessage("请输入同步口令。")
        _state.update { it.copy(busy = true, error = null, notice = null) }
        val pulled = pullSecret()
        if (pulled is SecretPull.Failed) return failMessage(pulled.message)
        val record = (pulled as SecretPull.Ok).record
        if (record == null) {
            store.saveEnvelope(null)
            _state.value = VaultUiState(status = VaultStatus.NONE, error = "云端尚未设置同步口令，请先设置同步口令。")
            return false
        }
        val payload = record.payload ?: return failMessage("云端保险库数据无效，已停止操作以免覆盖。")
        when (val decoded = VaultEnvelopeCodec.decode(payload)) {
            is EnvelopeDecode.Unsupported -> return applyWriteFailure(
                WriteOutcome.Failure(
                    "云端保险库版本不受支持，请升级应用后再试（不会覆盖云端保险库）。",
                    unsupported = true,
                ),
            )

            is EnvelopeDecode.Invalid -> return failMessage("云端保险库数据格式无效，已停止操作以免覆盖。")

            is EnvelopeDecode.Ok -> {
                val env = decoded.envelope
                val salt = VaultCrypto.unbase64(env.salt)
                    ?: return failMessage("云端保险库数据格式无效，已停止操作以免覆盖。")
                val key = runCatching { VaultCrypto.deriveKey(passphrase, salt, env.iterations) }.getOrNull()
                    ?: return failMessage("无法派生同步密钥，请重试。")
                val remoteKeys = decryptEnvelope(env, key)
                if (remoteKeys == null) {
                    _state.update {
                        it.copy(
                            status = VaultStatus.LOCKED,
                            keyCount = 0,
                            busy = false,
                            error = "同步口令不正确，请重试。",
                        )
                    }
                    return false
                }

                // 恢复本机缺失的 Key（不改变 savedAt；本机非空 Key 优先）。
                val before = currentSettings()
                var restored = before
                if (before.apiKey.isBlank()) {
                    remoteKeys[ApiKeyNames.forProvider(before.provider)]?.takeIf { it.isNotBlank() }?.let {
                        restored = restored.copy(apiKey = it)
                    }
                }
                if (before.provider != ProviderPreset.DEEPSEEK && before.deepseekAsrKey.isBlank()) {
                    remoteKeys[ApiKeyNames.DEEPSEEK]?.takeIf { it.isNotBlank() }?.let {
                        restored = restored.copy(deepseekAsrKey = it)
                    }
                }
                if (restored != before) {
                    runCatching { applySettings(restored) }
                }
                val localKeys = AsrKeys.localVaultKeys(restored)
                val merged = remoteKeys + localKeys
                if (merged == remoteKeys) {
                    store.saveCachedKey(key, env.salt, env.iterations)
                    store.saveEnvelope(env)
                    updateMetaVault(env, record.clientUpdatedAtMs)
                    _state.value = VaultUiState(status = VaultStatus.UNLOCKED, keyCount = merged.size)
                    return true
                }
                return when (
                    val outcome = writeKeys(
                        baseSalt = salt,
                        baseSaltB64 = env.salt,
                        iterations = env.iterations,
                        key = key,
                        remoteKeys = remoteKeys,
                        remoteTs = record.clientUpdatedAtMs,
                        desiredLocal = localKeys,
                        excludeIv = env.iv,
                    )
                ) {
                    is WriteOutcome.Success -> {
                        store.saveCachedKey(key, env.salt, env.iterations)
                        store.saveEnvelope(outcome.envelope)
                        updateMetaVault(outcome.envelope, outcome.ts)
                        _state.value = VaultUiState(
                            status = VaultStatus.UNLOCKED,
                            keyCount = outcome.keys.size,
                            notice = "已解锁，并已合并本机 API Key。",
                        )
                        true
                    }

                    is WriteOutcome.Failure -> {
                        if (outcome.locked || outcome.unsupported) {
                            applyWriteFailure(outcome)
                        } else {
                            // 口令正确、本机已可解锁；只是合并写回失败：保留解锁状态并提示稍后重试。
                            store.saveCachedKey(key, env.salt, env.iterations)
                            store.saveEnvelope(env)
                            updateMetaVault(env, record.clientUpdatedAtMs)
                            _state.value = VaultUiState(
                                status = VaultStatus.UNLOCKED,
                                keyCount = merged.size,
                                error = "已解锁，但本机 API Key 合并到云端失败：${outcome.message}",
                            )
                        }
                        false
                    }
                }
            }
        }
    }

    /** 锁定：清除派生密钥缓存（远端/本机密文保留）；再次写需重新输入同步口令。 */
    fun lock() {
        store.clearCachedKey()
        val status = when {
            _state.value.status == VaultStatus.UNSUPPORTED -> VaultStatus.UNSUPPORTED
            store.loadEnvelope() != null -> VaultStatus.LOCKED
            else -> VaultStatus.NONE
        }
        _state.value = VaultUiState(status = status)
    }

    /**
     * 修改/重设同步口令：生成新 salt、重新派生、新 IV、重新加密并替换云端 vault。
     * 若当前本机缓存可解密旧信封（即已解锁）则先合并旧键；否则按「忘记口令」仅用本机当前 Key。
     * 旧密文不可恢复（仅影响 API Key，不影响其他数据）。
     */
    suspend fun resetPassphrase(newPassphrase: String): Boolean {
        if (newPassphrase.length < MIN_PASSPHRASE_LENGTH) {
            return failMessage("新同步口令至少 8 位，请重新输入。")
        }
        _state.update { it.copy(busy = true, error = null, notice = null) }
        val pulled = pullSecret()
        if (pulled is SecretPull.Failed) return failMessage(pulled.message)
        val record = (pulled as SecretPull.Ok).record
        var remoteEnv: VaultEnvelope? = null
        if (record?.payload != null) {
            when (val decoded = VaultEnvelopeCodec.decode(record.payload)) {
                is EnvelopeDecode.Ok -> remoteEnv = decoded.envelope
                is EnvelopeDecode.Unsupported -> return applyWriteFailure(
                    WriteOutcome.Failure(
                        "云端保险库版本不受支持，请升级应用后再试（不会覆盖云端保险库）。",
                        unsupported = true,
                    ),
                )

                is EnvelopeDecode.Invalid -> return failMessage("云端保险库数据格式无效，已停止操作以免覆盖。")
            }
        }
        // 已解锁（缓存与远端 salt 一致且可解密）时恢复旧键；否则只能使用本机 Key。
        var recovered: Map<String, String> = emptyMap()
        if (remoteEnv != null) {
            val cached = store.loadCachedKey()
            if (cached != null && cached.salt == remoteEnv.salt && cached.iterations == remoteEnv.iterations) {
                recovered = decryptEnvelope(remoteEnv, cached.key) ?: emptyMap()
            }
        }
        val desired = recovered + AsrKeys.localVaultKeys(currentSettings())
        val newSalt = VaultCrypto.randomSalt()
        val newSaltB64 = VaultCrypto.base64(newSalt)
        val newKey = runCatching { VaultCrypto.deriveKey(newPassphrase, newSalt, VaultCrypto.ITERATIONS) }.getOrNull()
            ?: return failMessage("无法派生同步密钥，请重试。")
        return when (
            val outcome = writeKeys(
                baseSalt = newSalt,
                baseSaltB64 = newSaltB64,
                iterations = VaultCrypto.ITERATIONS,
                key = newKey,
                remoteKeys = emptyMap(),
                remoteTs = null,
                desiredLocal = desired,
                excludeIv = null,
            )
        ) {
            is WriteOutcome.Success -> {
                store.saveCachedKey(newKey, newSaltB64, VaultCrypto.ITERATIONS)
                store.saveEnvelope(outcome.envelope)
                updateMetaVault(outcome.envelope, outcome.ts)
                _state.value = VaultUiState(
                    status = VaultStatus.UNLOCKED,
                    keyCount = outcome.keys.size,
                    notice = "同步口令已更新；其他设备需输入新口令解锁，旧密文不可恢复。",
                )
                true
            }

            is WriteOutcome.Failure -> applyWriteFailure(outcome)
        }
    }

    /**
     * 本地设置保存了新的 API Key 时（仅解锁状态下）：拉取最新云端信封 → 解密 → 本机非空 Key 覆盖合并 → 同 salt 新 IV 写回。
     * 未解锁/未设置时不做任何事（其他集合照常同步）。
     */
    suspend fun mergeLocalKeys(): Boolean {
        if (_state.value.status != VaultStatus.UNLOCKED) return false
        val cached = store.loadCachedKey()
        if (cached == null) {
            // 缓存丢失：视为锁定，需要重新输入口令。
            val hasEnvelope = store.loadEnvelope() != null
            _state.value = VaultUiState(
                status = if (hasEnvelope) VaultStatus.LOCKED else VaultStatus.NONE,
                error = "同步口令已锁定，请重新输入口令解锁后再保存。",
            )
            return false
        }
        _state.update { it.copy(busy = true, error = null, notice = null) }
        val pulled = pullSecret()
        if (pulled is SecretPull.Failed) return failMessage(pulled.message)
        val record = (pulled as SecretPull.Ok).record
        val localKeys = AsrKeys.localVaultKeys(currentSettings())

        if (record == null || record.payload == null) {
            // 云端 vault 不存在（异常）：用本机缓存的 (salt, iterations) 重新推送（新 IV）。
            val localEnvelope = store.loadEnvelope()
            if (localEnvelope == null || localEnvelope.salt != cached.salt || localEnvelope.iterations != cached.iterations) {
                store.clearCachedKey()
                _state.value = VaultUiState(
                    status = if (localEnvelope != null) VaultStatus.LOCKED else VaultStatus.NONE,
                    error = "云端保险库已不存在，请重新设置同步口令。",
                )
                return false
            }
            val salt = VaultCrypto.unbase64(localEnvelope.salt)
                ?: return failMessage("本机保险库数据无效，请重新设置同步口令。")
            return handleMergeOutcome(
                cached,
                localEnvelope.salt,
                localEnvelope.iterations,
                localEnvelope,
                localKeys,
                writeKeys(
                    baseSalt = salt,
                    baseSaltB64 = localEnvelope.salt,
                    iterations = localEnvelope.iterations,
                    key = cached.key,
                    remoteKeys = emptyMap(),
                    remoteTs = null,
                    desiredLocal = localKeys,
                    excludeIv = localEnvelope.iv,
                ),
            )
        }
        when (val decoded = VaultEnvelopeCodec.decode(record.payload)) {
            is EnvelopeDecode.Unsupported -> return applyWriteFailure(
                WriteOutcome.Failure(
                    "云端保险库版本不受支持，请升级应用后再试（不会覆盖云端保险库）。",
                    unsupported = true,
                ),
            )

            is EnvelopeDecode.Invalid -> return failMessage("云端保险库数据格式无效，已停止操作以免覆盖。")

            is EnvelopeDecode.Ok -> {
                val env = decoded.envelope
                if (cached.salt != env.salt || cached.iterations != env.iterations) {
                    store.clearCachedKey()
                    store.saveEnvelope(env)
                    updateMetaVault(env, record.clientUpdatedAtMs)
                    _state.value = VaultUiState(
                        status = VaultStatus.LOCKED,
                        remotePassphraseChanged = true,
                        error = "云端同步口令已更改，请输入新口令解锁。",
                    )
                    return false
                }
                val remoteKeys = decryptEnvelope(env, cached.key)
                if (remoteKeys == null) {
                    store.clearCachedKey()
                    store.saveEnvelope(env)
                    updateMetaVault(env, record.clientUpdatedAtMs)
                    _state.value = VaultUiState(
                        status = VaultStatus.LOCKED,
                        error = "无法用本机缓存的同步口令解密云端保险库，请重新输入口令。",
                    )
                    return false
                }
                val merged = remoteKeys + localKeys
                if (merged == remoteKeys) {
                    store.saveEnvelope(env)
                    updateMetaVault(env, record.clientUpdatedAtMs)
                    _state.value = VaultUiState(status = VaultStatus.UNLOCKED, keyCount = merged.size)
                    return true
                }
                val salt = VaultCrypto.unbase64(env.salt)
                    ?: return failMessage("云端保险库数据格式无效，已停止操作以免覆盖。")
                return handleMergeOutcome(
                    cached,
                    env.salt,
                    env.iterations,
                    env,
                    localKeys,
                    writeKeys(
                        baseSalt = salt,
                        baseSaltB64 = env.salt,
                        iterations = env.iterations,
                        key = cached.key,
                        remoteKeys = remoteKeys,
                        remoteTs = record.clientUpdatedAtMs,
                        desiredLocal = localKeys,
                        excludeIv = env.iv,
                    ),
                )
            }
        }
    }

    private fun handleMergeOutcome(
        cached: CachedVaultKey,
        saltB64: String,
        iterations: Int,
        baseEnvelope: VaultEnvelope,
        localKeys: Map<String, String>,
        outcome: WriteOutcome,
    ): Boolean = when (outcome) {
        is WriteOutcome.Success -> {
            store.saveCachedKey(cached.key, saltB64, iterations)
            store.saveEnvelope(outcome.envelope)
            updateMetaVault(outcome.envelope, outcome.ts)
            _state.value = VaultUiState(
                status = VaultStatus.UNLOCKED,
                keyCount = outcome.keys.size,
                notice = "本机 API Key 已合并到云端保险库。",
            )
            true
        }

        is WriteOutcome.Failure -> {
            if (!outcome.locked && !outcome.unsupported) {
                // 合并写回失败（网络等）：保持解锁，等待下次保存/重试。
                store.saveCachedKey(cached.key, saltB64, iterations)
                store.saveEnvelope(baseEnvelope)
                _state.value = VaultUiState(
                    status = VaultStatus.UNLOCKED,
                    keyCount = maxOf(localKeys.size, _state.value.keyCount),
                    error = outcome.message,
                )
                false
            } else {
                applyWriteFailure(outcome)
            }
        }
    }

    // -----------------------------------------------------------------------
    // 写入实现
    // -----------------------------------------------------------------------

    private sealed interface WriteOutcome {
        data class Success(val envelope: VaultEnvelope, val keys: Map<String, String>, val ts: Long) : WriteOutcome
        data class Failure(
            val message: String,
            val locked: Boolean = false,
            val unsupported: Boolean = false,
        ) : WriteOutcome
    }

    private sealed interface SecretPull {
        data class Ok(val record: RemoteRecord?) : SecretPull
        data class Failed(val message: String) : SecretPull
    }

    private suspend fun pullSecret(): SecretPull = when (val outcome = api.pullAll()) {
        is ApiOutcome.Failure -> SecretPull.Failed(outcome.message.ifBlank { "网络不可用，请检查网络后重试。" })
        is ApiOutcome.Success -> {
            val row = outcome.value.lastOrNull {
                it.collection == SyncCollections.ACCOUNT_SECRETS &&
                    it.recordId == SyncCollections.SECRETS_RECORD_ID &&
                    !it.deleted &&
                    it.payload != null
            }
            SecretPull.Ok(row)
        }
    }

    /**
     * 加密并推送（LWW）：每次生成新随机 IV；被拒且返回行同 salt/iterations → 解密返回行、合并本机期望键、换新 IV 有限次重试；
     * 返回行 salt 不同 → 停止写入并提示新口令（不覆盖）；未知版本 → 停止并提示升级。
     */
    private suspend fun writeKeys(
        baseSalt: ByteArray,
        baseSaltB64: String,
        iterations: Int,
        key: ByteArray,
        remoteKeys: Map<String, String>,
        remoteTs: Long?,
        desiredLocal: Map<String, String>,
        excludeIv: String?,
    ): WriteOutcome {
        var keys = remoteKeys + desiredLocal
        var floor = remoteTs ?: 0L
        var exclude = excludeIv
        repeat(MAX_WRITE_ATTEMPTS) {
            val iv = VaultCrypto.randomIv(exclude)
            val ciphertext = VaultCrypto.encrypt(
                key,
                iv,
                VaultPlaintext.encode(keys).toByteArray(Charsets.UTF_8),
            )
            val env = VaultEnvelope(
                v = 1,
                alg = VaultCrypto.ALG,
                kdf = VaultCrypto.KDF,
                iterations = iterations,
                salt = baseSaltB64,
                iv = VaultCrypto.base64(iv),
                ciphertext = VaultCrypto.base64(ciphertext),
            )
            val envJson = VaultEnvelopeCodec.encode(env)
            val ts = maxOf(clock(), floor)
            // baseSalt 仅用于确认调用方传入的 salt 与 baseSaltB64 一致（防御性检查）。
            check(VaultCrypto.base64(baseSalt) == baseSaltB64)
            when (val outcome = api.push(listOf(PushRecord(
                collection = SyncCollections.ACCOUNT_SECRETS,
                recordId = SyncCollections.SECRETS_RECORD_ID,
                payload = envJson,
                deleted = false,
                clientUpdatedAtMs = ts,
            )))) {
                is ApiOutcome.Failure -> return WriteOutcome.Failure(
                    outcome.message.ifBlank { "无法连接账号服务，请稍后重试。" },
                )

                is ApiOutcome.Success -> {
                    val row = outcome.value.firstOrNull {
                        it.collection == SyncCollections.ACCOUNT_SECRETS &&
                            it.recordId == SyncCollections.SECRETS_RECORD_ID
                    } ?: return WriteOutcome.Failure("同步结果未确认，请稍后重试。")
                    if (row.deleted || row.payload == null) {
                        return WriteOutcome.Failure("云端保险库返回了意外状态，已停止写入。")
                    }
                    if (row.clientUpdatedAtMs == ts &&
                        SyncHashing.hashElement(row.payload) == SyncHashing.hashElement(envJson)
                    ) {
                        return WriteOutcome.Success(env, keys, row.clientUpdatedAtMs)
                    }
                    when (val decoded = VaultEnvelopeCodec.decode(row.payload)) {
                        is EnvelopeDecode.Unsupported -> return WriteOutcome.Failure(
                            "云端保险库版本不受支持，请升级应用后再试（不会覆盖云端保险库）。",
                            unsupported = true,
                        )

                        is EnvelopeDecode.Invalid -> return WriteOutcome.Failure(
                            "云端返回了无效的保险库数据，已停止写入以免覆盖。",
                        )

                        is EnvelopeDecode.Ok -> {
                            val remoteEnv = decoded.envelope
                            if (remoteEnv.salt != baseSaltB64 || remoteEnv.iterations != iterations) {
                                return WriteOutcome.Failure(
                                    "云端同步口令已被更改，请输入新口令后重试。",
                                    locked = true,
                                )
                            }
                            val remoteIv = VaultCrypto.unbase64(remoteEnv.iv)
                            val remoteCt = VaultCrypto.unbase64(remoteEnv.ciphertext)
                            val plain = if (remoteIv != null && remoteCt != null) {
                                runCatching { VaultCrypto.decrypt(key, remoteIv, remoteCt) }.getOrNull()
                            } else {
                                null
                            }
                            val returnedKeys = plain?.let { VaultPlaintext.decode(String(it, Charsets.UTF_8)) }
                                ?: return WriteOutcome.Failure(
                                    "无法解密云端返回的保险库数据，请重新输入同步口令后重试。",
                                    locked = true,
                                )
                            keys = returnedKeys + desiredLocal
                            floor = maxOf(floor, row.clientUpdatedAtMs)
                            exclude = remoteEnv.iv
                        }
                    }
                }
            }
        }
        return WriteOutcome.Failure("云端数据持续更新，本次未能写入保险库；本机 Key 已保留，请稍后重试。")
    }

    private fun applyWriteFailure(outcome: WriteOutcome.Failure): Boolean {
        if (outcome.locked) store.clearCachedKey()
        _state.update {
            it.copy(
                busy = false,
                status = when {
                    outcome.unsupported -> VaultStatus.UNSUPPORTED
                    outcome.locked -> VaultStatus.LOCKED
                    else -> it.status
                },
                keyCount = if (outcome.locked || outcome.unsupported) 0 else it.keyCount,
                error = outcome.message,
                remotePassphraseChanged = if (outcome.locked) true else it.remotePassphraseChanged,
            )
        }
        return false
    }

    private fun failMessage(message: String): Boolean {
        _state.update { it.copy(busy = false, error = message) }
        return false
    }

    private fun decryptEnvelope(env: VaultEnvelope, key: ByteArray): Map<String, String>? {
        val iv = VaultCrypto.unbase64(env.iv) ?: return null
        val ciphertext = VaultCrypto.unbase64(env.ciphertext) ?: return null
        val plain = runCatching { VaultCrypto.decrypt(key, iv, ciphertext) }.getOrNull() ?: return null
        return VaultPlaintext.decode(String(plain, Charsets.UTF_8))
    }

    private fun updateMetaVault(env: VaultEnvelope, clientUpdatedAtMs: Long) {
        val meta = metaStore.load() ?: SyncMeta()
        metaStore.save(
            meta.copy(
                vault = VaultSnapshot(
                    clientUpdatedAt = clientUpdatedAtMs,
                    hash = SyncHashing.hashElement(VaultEnvelopeCodec.encode(env)),
                    configured = true,
                ),
            ),
        )
    }

    private fun updateMetaVaultCleared() {
        val meta = metaStore.load() ?: SyncMeta()
        if (meta.vault.configured || meta.vault.clientUpdatedAt != null || meta.vault.hash != null) {
            metaStore.save(meta.copy(vault = VaultSnapshot()))
        }
    }

    companion object {
        const val MIN_PASSPHRASE_LENGTH = 8
        /** 同 salt 冲突重试次数（含首次）。 */
        const val MAX_WRITE_ATTEMPTS = 3
    }
}
