package com.mychen.learnharness.account

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.vault.PrefsVaultStore
import com.mychen.learnharness.vault.VaultCrypto
import com.mychen.learnharness.vault.VaultEnvelope
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Base64

/**
 * Android 私有存储层测试（Robolectric；cipher 用测试替身，不触碰真实 Keystore）：
 *  - 同步元数据 JSON 往返与损坏时保守返回 null；
 *  - token 以包装密文保存（磁盘无明文 token/邮箱/昵称），篡改即失效并清除；
 *  - vault：信封往返、派生密钥缓存经包装（磁盘无明文 key/salt）、锁定/清空。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AndroidStoresTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `prefs sync meta store roundtrips and treats corrupt metadata as missing`() {
        val store = PrefsSyncMetaStore(context)
        assertNull(store.load())
        val meta = SyncMeta(
            userId = "u1",
            email = "a@example.com",
            boundAt = 1_000L,
            lastSyncedAt = 2_000L,
            records = mapOf(
                SyncCollections.ANDROID_NOTE to mapOf("n1" to RecordSnapshot(1_500L, "hash-1", false)),
                SyncCollections.ANDROID_SESSION to mapOf("s1" to RecordSnapshot(1_600L, SyncHashing.DELETED_HASH, true)),
            ),
            vault = VaultSnapshot(clientUpdatedAt = 1_700L, hash = "vhash", configured = true),
        )
        assertTrue(store.save(meta))
        assertEquals(meta, PrefsSyncMetaStore(context).load())

        // 损坏：load 返回 null（由账号层按首次登录保守处理），不崩溃
        context.getSharedPreferences(PrefsSyncMetaStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(PrefsSyncMetaStore.KEY_META, "{broken-json").commit()
        assertNull(PrefsSyncMetaStore(context).load())

        store.clear()
        assertNull(PrefsSyncMetaStore(context).load())
    }

    @Test
    fun `token store wraps session and clears tampered entries`() {
        val store = KeystoreTokenStore(context, TestSecretCipher())
        assertNull(store.load())
        val session = AuthSession(
            accessToken = "access-secret-1",
            refreshToken = "refresh-secret-1",
            expiresAtMs = 1_800_000_000_000L,
            user = AuthUser("u1", "a@example.com", "小明"),
        )
        assertTrue(store.save(session))
        assertEquals(session, KeystoreTokenStore(context, TestSecretCipher()).load())

        // 磁盘上只有密文：无明文 token/邮箱/昵称
        val raw = context.getSharedPreferences(KeystoreTokenStore.PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KeystoreTokenStore.KEY_SESSION, null)
        assertNotNull(raw)
        assertFalse(raw!!.contains("access-secret-1"))
        assertFalse(raw.contains("refresh-secret-1"))
        assertFalse(raw.contains("a@example.com"))
        assertFalse(raw.contains("小明"))

        // 篡改/损坏 → 视为未登录并清除
        context.getSharedPreferences(KeystoreTokenStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KeystoreTokenStore.KEY_SESSION, "AAAA").commit()
        assertNull(KeystoreTokenStore(context, TestSecretCipher()).load())
        assertNull(
            context.getSharedPreferences(KeystoreTokenStore.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KeystoreTokenStore.KEY_SESSION, null),
        )

        // 再次保存后 clear
        store.save(session)
        store.clear()
        assertNull(KeystoreTokenStore(context, TestSecretCipher()).load())
    }

    @Test
    fun `prefs vault store wraps derived key cache and roundtrips envelope`() {
        val cipher = TestSecretCipher()
        val store = PrefsVaultStore(context, cipher)
        assertNull(store.loadEnvelope())
        assertNull(store.loadCachedKey())

        val env = VaultEnvelope(
            salt = VaultCrypto.base64(ByteArray(16) { it.toByte() }),
            iv = VaultCrypto.base64(ByteArray(12) { (it + 16).toByte() }),
            ciphertext = VaultCrypto.base64(ByteArray(48) { it.toByte() }),
        )
        store.saveEnvelope(env)
        assertEquals(env, PrefsVaultStore(context, cipher).loadEnvelope())

        val key = ByteArray(32) { (it * 3 + 1).toByte() }
        val salt = env.salt
        assertTrue(store.saveCachedKey(key, salt, 600_000))
        val cached = PrefsVaultStore(context, cipher).loadCachedKey()
        assertNotNull(cached)
        assertArrayEquals(key, cached!!.key)
        assertEquals(salt, cached.salt)
        assertEquals(600_000, cached.iterations)

        // 磁盘只有包装后的密文：无明文派生 key（Base64）与 salt
        val rawCache = context.getSharedPreferences(PrefsVaultStore.PREFS_NAME, Context.MODE_PRIVATE)
            .getString(PrefsVaultStore.KEY_CACHE, null)
        assertNotNull(rawCache)
        assertFalse(rawCache!!.contains(Base64.getEncoder().encodeToString(key)))
        assertFalse(rawCache.contains(salt))
        assertFalse(rawCache.contains("600000"))
        // 信封里只有密文字段，没有明文 Key
        val rawEnvelope = context.getSharedPreferences(PrefsVaultStore.PREFS_NAME, Context.MODE_PRIVATE)
            .getString(PrefsVaultStore.KEY_ENVELOPE, null)
        assertNotNull(rawEnvelope)

        store.clearCachedKey()
        assertNull(store.loadCachedKey())
        assertNotNull(store.loadEnvelope()) // 锁定时保留信封
        store.clearAll()
        assertNull(store.loadEnvelope())
        assertTrue(context.getSharedPreferences(PrefsVaultStore.PREFS_NAME, Context.MODE_PRIVATE).all.isEmpty())
    }

    @Test
    fun `prefs vault store ignores corrupted envelope and corrupted cache`() {
        val cipher = TestSecretCipher()
        context.getSharedPreferences(PrefsVaultStore.PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(PrefsVaultStore.KEY_ENVELOPE, "not-json")
            .putString(PrefsVaultStore.KEY_CACHE, "AAAA")
            .commit()
        val store = PrefsVaultStore(context, cipher)
        assertNull(store.loadEnvelope())
        assertNull(store.loadCachedKey())
        // 损坏缓存被清除
        assertNull(
            context.getSharedPreferences(PrefsVaultStore.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(PrefsVaultStore.KEY_CACHE, null),
        )
    }
}
