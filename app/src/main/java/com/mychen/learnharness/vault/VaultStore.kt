package com.mychen.learnharness.vault

import android.content.Context
import kotlinx.serialization.json.Json
import java.util.Base64

data class CachedVaultKey(
    val key: ByteArray,
    val salt: String,
    val iterations: Int,
)

/**
 * 本机 Vault 状态：
 *  - [loadEnvelope]/[saveEnvelope]：最近一次成功同步/采用的云端信封（仅 7 个密文字段，无明文 key）；
 *  - 派生密钥缓存：用 Android Keystore 包装后保存，关联 (salt, iterations)；
 *    同一口令生命周期内 salt/iterations 不变，重写只换 IV，因此缓存可继续使用；
 *    改/重设口令（新 salt）或退出登录/切换账号时清除。
 *  - 口令本身、明文 API Key 绝不写入磁盘；明文只在本机设置（原有机制）与进程内使用。
 */
interface VaultStore {
    fun loadEnvelope(): VaultEnvelope?
    fun saveEnvelope(envelope: VaultEnvelope?)
    fun loadCachedKey(): CachedVaultKey?
    fun saveCachedKey(key: ByteArray, salt: String, iterations: Int): Boolean
    fun clearCachedKey()
    fun clearAll()
}

/**
 * 生产实现：SharedPreferences `qingxue_vault`（MODE_PRIVATE），不参与系统备份。
 * envelope 以 JSON 保存；派生密钥缓存 = Base64( Keystore 包装( 版本/salt/iterations/Base64(key) ) )。
 * Keystore 包装失败/解密失败时不缓存（绝不退回明文），加载失败时清除损坏缓存。
 */
class PrefsVaultStore(
    context: Context,
    private val cipher: SecretCipher,
) : VaultStore {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false }

    override fun loadEnvelope(): VaultEnvelope? {
        val raw = prefs.getString(KEY_ENVELOPE, null) ?: return null
        val element = runCatching { Json.parseToJsonElement(raw) }.getOrNull() ?: return null
        return (VaultEnvelopeCodec.decode(element) as? EnvelopeDecode.Ok)?.envelope
    }

    override fun saveEnvelope(envelope: VaultEnvelope?) {
        runCatching {
            if (envelope == null) {
                prefs.edit().remove(KEY_ENVELOPE).apply()
            } else {
                prefs.edit().putString(KEY_ENVELOPE, VaultEnvelopeCodec.encodeToString(envelope)).apply()
            }
        }
    }

    override fun loadCachedKey(): CachedVaultKey? {
        val stored = prefs.getString(KEY_CACHE, null) ?: return null
        val parsed = runCatching {
            val blob = Base64.getDecoder().decode(stored)
            val plain = cipher.decrypt(blob)
            val text = String(plain, Charsets.UTF_8)
            val parts = text.split('\n')
            require(parts.size == 4 && parts[0] == CACHE_VERSION)
            val salt = parts[1]
            val iterations = parts[2].toInt()
            val key = Base64.getDecoder().decode(parts[3])
            require(key.size == VaultCrypto.KEY_BYTES)
            CachedVaultKey(key = key, salt = salt, iterations = iterations)
        }.getOrNull()
        if (parsed == null) {
            runCatching { prefs.edit().remove(KEY_CACHE).apply() }
        }
        return parsed
    }

    override fun saveCachedKey(key: ByteArray, salt: String, iterations: Int): Boolean = runCatching {
        val text = listOf(CACHE_VERSION, salt, iterations.toString(), Base64.getEncoder().encodeToString(key))
            .joinToString("\n")
        val wrapped = cipher.encrypt(text.toByteArray(Charsets.UTF_8))
        prefs.edit().putString(KEY_CACHE, Base64.getEncoder().encodeToString(wrapped)).commit()
    }.getOrDefault(false)

    override fun clearCachedKey() {
        runCatching { prefs.edit().remove(KEY_CACHE).apply() }
    }

    override fun clearAll() {
        runCatching { prefs.edit().clear().apply() }
    }

    companion object {
        const val PREFS_NAME = "qingxue_vault"
        const val KEY_ENVELOPE = "envelope"
        const val KEY_CACHE = "derived_key_cache"
        private const val CACHE_VERSION = "v1"
    }
}
