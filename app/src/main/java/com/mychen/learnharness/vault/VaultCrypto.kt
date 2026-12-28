package com.mychen.learnharness.vault

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * API Key 端到端加密信封（v1）的纯 JVM 密码学实现，与桌面端 WebCrypto/Node crypto 字节兼容：
 *  - KDF：PBKDF2-HMAC-SHA256，600000 次，输出 256-bit key；
 *  - 加密：AES-256-GCM，128-bit tag，12-byte IV（随机、每次写回都换新），AAD 固定为 [AAD]；
 *  - Base64：标准字母表、带 `=` padding；
 *  - 信封 7 字段见 [VaultEnvelope]。口令/派生 key/明文绝不上传、不写日志、不写明文磁盘。
 */
object VaultCrypto {
    const val AAD = "learnharness-api-keys-v1"
    const val ALG = "AES-256-GCM"
    const val KDF = "PBKDF2-HMAC-SHA256"
    const val ITERATIONS = 600_000
    const val SALT_BYTES = 16
    const val IV_BYTES = 12
    const val TAG_BITS = 128
    const val KEY_BYTES = 32
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"

    private val secureRandom = SecureRandom()

    fun randomBytes(size: Int): ByteArray {
        val bytes = ByteArray(size)
        secureRandom.nextBytes(bytes)
        return bytes
    }

    fun randomSalt(): ByteArray = randomBytes(SALT_BYTES)

    /** 生成随机 12 字节 IV；[excludeBase64] 用于避免与上一次 IV 重复（概率极低，仍防御性检查）。 */
    fun randomIv(excludeBase64: String? = null): ByteArray {
        repeat(8) {
            val iv = randomBytes(IV_BYTES)
            if (excludeBase64 == null || base64(iv) != excludeBase64) return iv
        }
        return randomBytes(IV_BYTES)
    }

    fun deriveKey(passphrase: String, salt: ByteArray, iterations: Int = ITERATIONS): ByteArray {
        require(passphrase.isNotEmpty()) { "passphrase must not be empty" }
        require(salt.isNotEmpty()) { "salt must not be empty" }
        require(iterations > 0) { "iterations must be positive" }
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, iterations, KEY_BYTES * 8)
        try {
            return SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    /** AES-256-GCM 加密；返回 ciphertext || tag（128-bit）。 */
    fun encrypt(key: ByteArray, iv: ByteArray, plaintext: ByteArray): ByteArray {
        require(key.size == KEY_BYTES) { "key must be 32 bytes" }
        require(iv.size == IV_BYTES) { "iv must be 12 bytes" }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(AAD.toByteArray(Charsets.UTF_8))
        return cipher.doFinal(plaintext)
    }

    /** AES-256-GCM 解密并校验 tag；口令错误/数据损坏时抛出（调用方映射为中文错误）。 */
    fun decrypt(key: ByteArray, iv: ByteArray, ciphertext: ByteArray): ByteArray {
        require(key.size == KEY_BYTES) { "key must be 32 bytes" }
        require(iv.size == IV_BYTES) { "iv must be 12 bytes" }
        require(ciphertext.size >= TAG_BITS / 8) { "ciphertext too short" }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(AAD.toByteArray(Charsets.UTF_8))
        return cipher.doFinal(ciphertext)
    }

    fun base64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    fun unbase64(text: String): ByteArray? = runCatching { Base64.getDecoder().decode(text) }.getOrNull()
}
