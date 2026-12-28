package com.mychen.learnharness.account

import android.content.Context
import com.mychen.learnharness.vault.AndroidKeystoreSecretCipher
import com.mychen.learnharness.vault.SecretCipher
import kotlinx.serialization.json.Json
import java.util.Base64

/**
 * 登录会话（access/refresh token + 用户信息）的安全持久化。
 * 密码、同步口令、派生密钥从不保存；退出登录/过期/切换账号时清除。
 */
interface TokenStore {
    fun load(): AuthSession?
    fun save(session: AuthSession): Boolean
    fun clear()
}

/** 单元测试用内存实现。 */
class InMemoryTokenStore(
    var session: AuthSession? = null,
) : TokenStore {
    override fun load(): AuthSession? = session

    override fun save(session: AuthSession): Boolean {
        this.session = session
        return true
    }

    override fun clear() {
        session = null
    }
}

/**
 * 生产实现：会话 JSON 用 Android Keystore AES-GCM 包装后存 SharedPreferences（`qingxue_account`，MODE_PRIVATE）；
 * 磁盘上只有密文。Keystore 不可用/解密失败时视为未登录（并清除损坏条目），不把 token 明文落盘。
 */
class KeystoreTokenStore(
    context: Context,
    private val cipher: SecretCipher = AndroidKeystoreSecretCipher("qingxue_token_wrap_v1"),
) : TokenStore {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override fun load(): AuthSession? {
        val stored = prefs.getString(KEY_SESSION, null) ?: return null
        val decoded = runCatching {
            val blob = Base64.getDecoder().decode(stored)
            val plain = cipher.decrypt(blob)
            json.decodeFromString(AuthSession.serializer(), String(plain, Charsets.UTF_8))
        }.getOrNull()
        if (decoded == null || decoded.accessToken.isBlank() || decoded.refreshToken.isBlank() || decoded.user.id.isBlank()) {
            runCatching { prefs.edit().remove(KEY_SESSION).apply() }
            return null
        }
        return decoded
    }

    override fun save(session: AuthSession): Boolean = runCatching {
        val plain = json.encodeToString(AuthSession.serializer(), session).toByteArray(Charsets.UTF_8)
        val wrapped = cipher.encrypt(plain)
        prefs.edit().putString(KEY_SESSION, Base64.getEncoder().encodeToString(wrapped)).commit()
    }.getOrDefault(false)

    override fun clear() {
        runCatching { prefs.edit().remove(KEY_SESSION).apply() }
    }

    companion object {
        const val PREFS_NAME = "qingxue_account"
        const val KEY_SESSION = "session_wrapped"
    }
}
