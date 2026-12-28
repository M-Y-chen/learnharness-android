package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.vault.CachedVaultKey
import com.mychen.learnharness.vault.SecretCipher
import com.mychen.learnharness.vault.VaultEnvelope
import com.mychen.learnharness.vault.VaultStore
import kotlinx.serialization.json.JsonElement
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * 测试用内存云同步服务（实现 LWW 与「返回本次输入键的当前行」语义），不联网。
 * 用于 SyncEngine / VaultManager 单元测试。
 */
class FakeSyncApi : SyncApi {
    val store = LinkedHashMap<Pair<String, String>, RemoteRecord>()

    var pullFailure: ApiOutcome.Failure? = null
    var pushFailure: ApiOutcome.Failure? = null
    var beforePushHook: (() -> Unit)? = null
    var pullCalls = 0
    var pushCalls = 0
    val pushedBatches = mutableListOf<List<PushRecord>>()

    fun seed(record: RemoteRecord) {
        store[record.collection to record.recordId] = record
    }

    fun remove(collection: String, recordId: String) {
        store.remove(collection to recordId)
    }

    /** 模拟另一台设备写入（服务端 LWW）。 */
    fun remotePut(record: RemoteRecord): RemoteRecord = applyServer(record)

    fun rowsFor(collection: String): List<RemoteRecord> = store.values.filter { it.collection == collection }

    fun row(collection: String, recordId: String): RemoteRecord? = store[collection to recordId]

    private fun applyServer(record: RemoteRecord): RemoteRecord {
        val key = record.collection to record.recordId
        val existing = store[key]
        return if (existing == null || record.clientUpdatedAtMs >= existing.clientUpdatedAtMs) {
            store[key] = record
            record
        } else {
            existing
        }
    }

    override suspend fun pullAll(): ApiOutcome<List<RemoteRecord>> {
        pullCalls++
        pullFailure?.let { return it }
        return ApiOutcome.Success(store.values.toList())
    }

    override suspend fun push(records: List<PushRecord>): ApiOutcome<List<RemoteRecord>> {
        beforePushHook?.invoke()
        pushCalls++
        pushedBatches += records
        pushFailure?.let { return it }
        val out = records.map { r ->
            applyServer(
                RemoteRecord(
                    collection = r.collection,
                    recordId = r.recordId,
                    payload = if (r.deleted) null else r.payload,
                    deleted = r.deleted,
                    clientUpdatedAtMs = r.clientUpdatedAtMs,
                ),
            )
        }
        return ApiOutcome.Success(out)
    }
}

/** 测试用「KeyStore 包装」替身：真实 AES-GCM，但密钥固定在内存中（不触碰 Android Keystore）。 */
class TestSecretCipher : SecretCipher {
    private val key = SecretKeySpec(ByteArray(32) { (it * 7 + 3).toByte() }, "AES")
    private val random = SecureRandom()

    override fun encrypt(plain: ByteArray): ByteArray {
        val iv = ByteArray(12)
        random.nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        return iv + cipher.doFinal(plain)
    }

    override fun decrypt(blob: ByteArray): ByteArray {
        require(blob.size > 12)
        val iv = blob.copyOfRange(0, 12)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return cipher.doFinal(blob.copyOfRange(12, blob.size))
    }
}

/** 内存 VaultStore：缓存字节经过 cipher 包装（验证不会明文保存派生 key）。 */
class InMemoryVaultStore(
    private val cipher: SecretCipher = TestSecretCipher(),
) : VaultStore {
    var envelope: VaultEnvelope? = null
    private var wrappedCache: ByteArray? = null

    override fun loadEnvelope(): VaultEnvelope? = envelope

    override fun saveEnvelope(envelope: VaultEnvelope?) {
        this.envelope = envelope
    }

    override fun loadCachedKey(): CachedVaultKey? {
        val stored = wrappedCache ?: return null
        return runCatching {
            val text = String(cipher.decrypt(stored), Charsets.UTF_8)
            val parts = text.split('\n')
            require(parts.size == 3)
            val key = Base64.getDecoder().decode(parts[1])
            require(key.size == 32)
            CachedVaultKey(key = key, salt = parts[0], iterations = parts[2].toInt())
        }.getOrNull()
    }

    override fun saveCachedKey(key: ByteArray, salt: String, iterations: Int): Boolean = runCatching {
        val text = "$salt\n${Base64.getEncoder().encodeToString(key)}\n$iterations"
        wrappedCache = cipher.encrypt(text.toByteArray(Charsets.UTF_8))
        true
    }.getOrDefault(false)

    override fun clearCachedKey() {
        wrappedCache = null
    }

    override fun clearAll() {
        envelope = null
        wrappedCache = null
    }

    /** 仅供测试断言：缓存不是明文 Key 的 Base64。 */
    fun rawWrappedCache(): ByteArray? = wrappedCache
}

/** 可变的设置持有者（模拟 SettingsStorage + ViewModel 设置流）。 */
class SettingsHolder(initial: ModelSettings = ModelSettings()) {
    var settings: ModelSettings = initial

    fun apply(next: ModelSettings) {
        settings = next
    }
}

/** 轮询等待异步状态（AccountManager 使用真实协程/HTTP，测试用有界等待）。 */
fun awaitUntil(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (System.currentTimeMillis() < deadline) {
        if (condition()) return
        Thread.sleep(10)
    }
    throw AssertionError("等待条件超时（${timeoutMs}ms）")
}

/** 远端 payload 解析辅助。 */
fun JsonElement?.isNullElement(): Boolean = this == null || this.toString() == "null"
