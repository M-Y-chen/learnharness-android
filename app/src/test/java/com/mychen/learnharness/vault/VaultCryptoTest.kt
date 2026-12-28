package com.mychen.learnharness.vault

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Vault 密码学互通测试：
 *  - 共享夹具 `tests/fixtures/account-vault-vectors.json`（与桌面端同一份；公开测试口令与假 Key，非真实凭据）；
 *  - 架构文档 §9.4 固定向量（passphrase `qingxue-test-passphrase-2026`）。
 * 用相同参数加密必须得到相同 ciphertext；解密必须得到同一明文。
 */
class VaultCryptoTest {

    private fun fixtureVectors(): List<JsonObject> {
        val text = javaClass.classLoader!!.getResource("account-vault-vectors.json")!!.readText(Charsets.UTF_8)
        return Json.parseToJsonElement(text).jsonObject["vectors"]!!.jsonArray.map { it.jsonObject }
    }

    @Test
    fun `shared desktop fixture vectors decrypt and re-encrypt byte-identically`() {
        val vectors = fixtureVectors()
        assertEquals(3, vectors.size)
        for (vector in vectors) {
            val passphrase = vector["passphrase"]!!.jsonPrimitive.content
            val saltHex = vector["saltHex"]!!.jsonPrimitive.content
            val ivHex = vector["ivHex"]!!.jsonPrimitive.content
            val plaintext = vector["plaintext"]!!.jsonPrimitive.content
            val env = vector["envelope"]!!.jsonObject
            val salt = hexToBytes(saltHex)
            val iv = hexToBytes(ivHex)
            assertEquals(16, salt.size)
            assertEquals(12, iv.size)

            // 信封字段与夹具一致
            val decoded = VaultEnvelopeCodec.decode(env)
            assertTrue("fixture envelope should decode: $decoded", decoded is EnvelopeDecode.Ok)
            val envelope = (decoded as EnvelopeDecode.Ok).envelope
            assertEquals(1, envelope.v)
            assertEquals("AES-256-GCM", envelope.alg)
            assertEquals("PBKDF2-HMAC-SHA256", envelope.kdf)
            assertEquals(600000, envelope.iterations)
            assertEquals(VaultCrypto.base64(salt), envelope.salt)
            assertEquals(VaultCrypto.base64(iv), envelope.iv)
            assertEquals(env["ciphertext"]!!.jsonPrimitive.content, envelope.ciphertext)

            val key = VaultCrypto.deriveKey(passphrase, salt, 600000)
            val ciphertext = VaultCrypto.unbase64(envelope.ciphertext)!!
            val decrypted = VaultCrypto.decrypt(key, iv, ciphertext)
            assertEquals("decrypted plaintext must match fixture", plaintext, String(decrypted, Charsets.UTF_8))

            // 固定 key/iv/AAD/明文 → 相同 ciphertext（与桌面/Node 字节兼容）
            val reEncrypted = VaultCrypto.encrypt(key, iv, plaintext.toByteArray(Charsets.UTF_8))
            assertArrayEquals(ciphertext, reEncrypted)
            assertEquals(envelope.ciphertext, VaultCrypto.base64(reEncrypted))

            // 明文可解析为 keys，并保留全部键
            val keys = VaultPlaintext.decode(plaintext)
            assertNotNull(keys)
            assertEquals(Json.parseToJsonElement(plaintext).jsonObject["keys"]!!.jsonObject.size, keys!!.size)
        }
    }

    @Test
    fun `architecture section 9_4 fixed vector decrypts`() {
        val passphrase = "qingxue-test-passphrase-2026"
        val plaintext = "{\"v\":1,\"keys\":{\"DEEPSEEK_API_KEY\":\"sk-test-deepseek\",\"OPENAI_API_KEY\":\"sk-test-openai\"}}"
        val envelope = VaultEnvelope(
            v = 1,
            alg = "AES-256-GCM",
            kdf = "PBKDF2-HMAC-SHA256",
            iterations = 600000,
            salt = "AAECAwQFBgcICQoLDA0ODw==",
            iv = "EBESExQVFhcYGRob",
            ciphertext = "S8Ez0oLwaxoDpDHQpYzJzjlkDqo1pOq3GpPqHIwSydP+ssqujbzhjRZJp/Hntq+POFGDuOoP8e3iMNeR4Z00NYhVDkY3Q/ofmHepDwodlFbQ4ck7FAJdHhznn5plfCwkQcrAIM9aNUE=",
        )
        val salt = VaultCrypto.unbase64(envelope.salt)!!
        val iv = VaultCrypto.unbase64(envelope.iv)!!
        val key = VaultCrypto.deriveKey(passphrase, salt, envelope.iterations)
        val decrypted = VaultCrypto.decrypt(key, iv, VaultCrypto.unbase64(envelope.ciphertext)!!)
        assertEquals(plaintext, String(decrypted, Charsets.UTF_8))
        val encrypted = VaultCrypto.encrypt(key, iv, plaintext.toByteArray(Charsets.UTF_8))
        assertEquals(envelope.ciphertext, VaultCrypto.base64(encrypted))
    }

    @Test
    fun `wrong passphrase fails authentication without producing plaintext`() {
        val salt = VaultCrypto.randomSalt()
        val iv = VaultCrypto.randomIv()
        val key = VaultCrypto.deriveKey("correct-passphrase", salt)
        val wrongKey = VaultCrypto.deriveKey("wrong-passphrase", salt)
        val ciphertext = VaultCrypto.encrypt(key, iv, "{\"v\":1,\"keys\":{\"DEEPSEEK_API_KEY\":\"sk-a\"}}".toByteArray())
        val failure = runCatching { VaultCrypto.decrypt(wrongKey, iv, ciphertext) }
        assertTrue(failure.isFailure)
        // 篡改 tag 也必须失败
        val tampered = ciphertext.copyOf().also { it[it.size - 1] = (it[it.size - 1].toInt() xor 0x01).toByte() }
        assertTrue(runCatching { VaultCrypto.decrypt(key, iv, tampered) }.isFailure)
    }

    @Test
    fun `random salt and iv have expected sizes and new iv differs from excluded`() {
        val salt = VaultCrypto.randomSalt()
        assertEquals(16, salt.size)
        val iv = VaultCrypto.randomIv()
        assertEquals(12, iv.size)
        val base64 = VaultCrypto.base64(iv)
        val next = VaultCrypto.randomIv(excludeBase64 = base64)
        assertNotEquals(base64, VaultCrypto.base64(next))
        assertNotEquals(VaultCrypto.base64(VaultCrypto.randomSalt()), VaultCrypto.base64(VaultCrypto.randomSalt()))
    }

    @Test
    fun `plaintext encoding sorts keys compactly and roundtrips unknown keys`() {
        val keys = linkedMapOf(
            "ZHIPU_API_KEY" to "sk-z",
            "DEEPSEEK_API_KEY" to "sk-d",
            "UNKNOWN_CUSTOM_KEY" to "sk-unknown",
        )
        val encoded = VaultPlaintext.encode(keys)
        assertEquals(
            "{\"v\":1,\"keys\":{\"DEEPSEEK_API_KEY\":\"sk-d\",\"UNKNOWN_CUSTOM_KEY\":\"sk-unknown\",\"ZHIPU_API_KEY\":\"sk-z\"}}",
            encoded,
        )
        assertFalse(encoded.contains(" "))
        assertEquals(keys, VaultPlaintext.decode(encoded))
        assertEquals("{\"v\":1,\"keys\":{}}", VaultPlaintext.encode(emptyMap()))
        assertEquals(emptyMap<String, String>(), VaultPlaintext.decode("{\"v\":1,\"keys\":{}}"))
    }

    @Test
    fun `plaintext rejects invalid versions and non-string values`() {
        assertNull(VaultPlaintext.decode("{\"v\":2,\"keys\":{}}"))
        assertNull(VaultPlaintext.decode("{\"v\":1,\"keys\":{\"A\":1}}"))
        assertNull(VaultPlaintext.decode("{\"v\":1,\"keys\":{\"A\":null}}"))
        assertNull(VaultPlaintext.decode("{\"v\":1,\"keys\":[]}"))
        assertNull(VaultPlaintext.decode("not json"))
        assertNull(VaultPlaintext.decode("{\"v\":1}"))
    }

    @Test
    fun `envelope codec detects unknown version algorithms and kdf without overwriting`() {
        val base = VaultEnvelope(
            salt = VaultCrypto.base64(ByteArray(16) { it.toByte() }),
            iv = VaultCrypto.base64(ByteArray(12) { (it + 16).toByte() }),
            ciphertext = VaultCrypto.base64(ByteArray(48) { it.toByte() }),
        )
        val ok = VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base))
        assertTrue(ok is EnvelopeDecode.Ok)
        assertEquals(base, (ok as EnvelopeDecode.Ok).envelope)

        // 未知 v / alg / kdf / 异常 iterations → Unsupported（不覆盖、提示升级）
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(v = 2))) is EnvelopeDecode.Unsupported)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(alg = "AES-128-GCM"))) is EnvelopeDecode.Unsupported)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(kdf = "scrypt"))) is EnvelopeDecode.Unsupported)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(iterations = 10))) is EnvelopeDecode.Unsupported)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(iterations = 6000000))) is EnvelopeDecode.Unsupported)

        // 格式无效 → Invalid
        assertTrue(VaultEnvelopeCodec.decode(null) is EnvelopeDecode.Invalid)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(salt = "AAAA"))) is EnvelopeDecode.Invalid)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(iv = "AAAA"))) is EnvelopeDecode.Invalid)
        assertTrue(VaultEnvelopeCodec.decode(VaultEnvelopeCodec.encode(base.copy(ciphertext = "AAAA"))) is EnvelopeDecode.Invalid)
        val missingVersion = Json.parseToJsonElement(
            "{\"alg\":\"AES-256-GCM\",\"kdf\":\"PBKDF2-HMAC-SHA256\",\"iterations\":600000,\"salt\":\"${base.salt}\",\"iv\":\"${base.iv}\",\"ciphertext\":\"${base.ciphertext}\"}",
        )
        assertTrue(VaultEnvelopeCodec.decode(missingVersion) is EnvelopeDecode.Invalid)

        // 未知额外字段忽略；字段顺序与契约一致（v, alg, kdf, iterations, salt, iv, ciphertext）
        val withExtra = VaultEnvelopeCodec.encode(base).toString()
        val extra = Json.parseToJsonElement(withExtra.dropLast(1) + ",\"futureField\":42}")
        val decoded = VaultEnvelopeCodec.decode(extra)
        assertTrue(decoded is EnvelopeDecode.Ok)
        val keys = VaultEnvelopeCodec.encode(base).keys.toList()
        assertEquals(listOf("v", "alg", "kdf", "iterations", "salt", "iv", "ciphertext"), keys)
    }

    private fun hexToBytes(hex: String): ByteArray {
        require(hex.length % 2 == 0)
        return ByteArray(hex.length / 2) { index ->
            hex.substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
    }
}
