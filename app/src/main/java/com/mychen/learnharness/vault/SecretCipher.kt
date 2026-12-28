package com.mychen.learnharness.vault

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * 用于「包装」本机缓存的小型对称加密抽象（不用于云端信封）：
 *  - 生产实现 [AndroidKeystoreSecretCipher]：密钥由 Android Keystore 生成并持有（不可导出），
 *    用来加密 token 与 Vault 的派生密钥缓存；磁盘/SharedPreferences 里只出现密文；
 *  - 测试使用内存假实现（见测试源码），不触碰真实 Keystore。
 */
interface SecretCipher {
    fun encrypt(plain: ByteArray): ByteArray
    fun decrypt(blob: ByteArray): ByteArray
}

/**
 * Android Keystore AES-256-GCM 包装器：alias 由调用方按用途区分（token 缓存 / vault 派生密钥缓存）。
 * 输出格式：`[ivLen(1 byte)][iv][ciphertext||tag]`。
 * Keystore 不可用（极少数设备/测试环境）时由调用方退化：不缓存，而不是明文落盘。
 */
class AndroidKeystoreSecretCipher(
    private val alias: String = "qingxue_secret_wrap_v1",
) : SecretCipher {

    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun getOrCreateKey(): SecretKey = synchronized(LOCK) {
        val store = keyStore()
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        generator.generateKey()
    }

    override fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plain)
        return byteArrayOf(iv.size.toByte()) + iv + ciphertext
    }

    override fun decrypt(blob: ByteArray): ByteArray {
        require(blob.isNotEmpty()) { "empty wrapped secret" }
        val ivLen = blob[0].toInt() and 0xFF
        require(ivLen in 1..32 && blob.size > 1 + ivLen) { "bad wrapped secret" }
        val iv = blob.copyOfRange(1, 1 + ivLen)
        val ciphertext = blob.copyOfRange(1 + ivLen, blob.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return cipher.doFinal(ciphertext)
    }

    private companion object {
        val LOCK = Any()
    }
}
