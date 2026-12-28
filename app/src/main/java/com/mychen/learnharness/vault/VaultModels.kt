package com.mychen.learnharness.vault

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * 云端 `account.secrets` / `api_keys` 的 payload：加密信封（v1）。
 * 顺序与契约一致：v, alg, kdf, iterations, salt, iv, ciphertext（ciphertext = 密文 || 16-byte tag）。
 */
@Serializable
data class VaultEnvelope(
    val v: Int = 1,
    val alg: String = VaultCrypto.ALG,
    val kdf: String = VaultCrypto.KDF,
    val iterations: Int = VaultCrypto.ITERATIONS,
    val salt: String,
    val iv: String,
    val ciphertext: String,
)

/** 信封解码结果：区分「不支持的版本」与「格式无效」，二者都不得覆盖云端。 */
sealed interface EnvelopeDecode {
    data class Ok(val envelope: VaultEnvelope) : EnvelopeDecode
    data class Unsupported(val reason: String) : EnvelopeDecode
    data class Invalid(val reason: String) : EnvelopeDecode
}

object VaultEnvelopeCodec {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false }
    private val serializer = VaultEnvelope.serializer()

    fun encode(envelope: VaultEnvelope): JsonObject = json.encodeToJsonElement(serializer, envelope).jsonObject

    fun encodeToString(envelope: VaultEnvelope): String = json.encodeToString(serializer, envelope)

    /**
     * 解码信封。未知 v（>1 等）/ alg / kdf / 异常 iterations → [EnvelopeDecode.Unsupported]；
     * 缺字段、Base64/长度无效 → [EnvelopeDecode.Invalid]。未知额外字段忽略（向前兼容）。
     */
    fun decode(element: JsonElement?): EnvelopeDecode {
        val obj = element as? JsonObject ?: return EnvelopeDecode.Invalid("信封不是 JSON 对象")
        val v = (obj["v"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
            ?: return EnvelopeDecode.Invalid("信封缺少版本号")
        if (v != 1) return EnvelopeDecode.Unsupported("未知的信封版本 v=$v")
        val alg = (obj["alg"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: return EnvelopeDecode.Invalid("信封缺少 alg")
        if (alg != VaultCrypto.ALG) return EnvelopeDecode.Unsupported("不支持的加密算法：$alg")
        val kdf = (obj["kdf"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: return EnvelopeDecode.Invalid("信封缺少 kdf")
        if (kdf != VaultCrypto.KDF) return EnvelopeDecode.Unsupported("不支持的密钥派生函数：$kdf")
        val iterations = (obj["iterations"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
            ?: return EnvelopeDecode.Invalid("信封缺少 iterations")
        if (iterations !in MIN_ITERATIONS..MAX_ITERATIONS) {
            return EnvelopeDecode.Unsupported("异常的口令派生次数：$iterations")
        }
        val salt = (obj["salt"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: return EnvelopeDecode.Invalid("信封缺少 salt")
        val iv = (obj["iv"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: return EnvelopeDecode.Invalid("信封缺少 iv")
        val ciphertext = (obj["ciphertext"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: return EnvelopeDecode.Invalid("信封缺少 ciphertext")
        val saltBytes = VaultCrypto.unbase64(salt)
        val ivBytes = VaultCrypto.unbase64(iv)
        val ctBytes = VaultCrypto.unbase64(ciphertext)
        if (saltBytes == null || saltBytes.size != VaultCrypto.SALT_BYTES) {
            return EnvelopeDecode.Invalid("salt 不是 16 字节 Base64")
        }
        if (ivBytes == null || ivBytes.size != VaultCrypto.IV_BYTES) {
            return EnvelopeDecode.Invalid("iv 不是 12 字节 Base64")
        }
        if (ctBytes == null || ctBytes.size < VaultCrypto.TAG_BITS / 8) {
            return EnvelopeDecode.Invalid("ciphertext 无效")
        }
        return EnvelopeDecode.Ok(
            VaultEnvelope(
                v = v,
                alg = alg,
                kdf = kdf,
                iterations = iterations,
                salt = salt,
                iv = iv,
                ciphertext = ciphertext,
            ),
        )
    }

    const val MIN_ITERATIONS = 1_000
    const val MAX_ITERATIONS = 5_000_000
}

/**
 * 信封明文：`{"v":1,"keys":{"DEEPSEEK_API_KEY":"...",...}}`（UTF-8，紧凑 JSON）。
 * keys 仅允许 string → string；未知键在合并写回时原样保留。`encode` 对键排序以保证确定性。
 */
object VaultPlaintext {
    fun encode(keys: Map<String, String>): String = buildJsonObject {
        put("v", 1)
        putJsonObject("keys") {
            keys.toSortedMap().forEach { (name, value) -> put(name, value) }
        }
    }.toString()

    fun decode(text: String): Map<String, String>? {
        val obj = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
        val v = (obj["v"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull ?: return null
        if (v != 1) return null
        val keysObj = obj["keys"] as? JsonObject ?: return null
        val keys = LinkedHashMap<String, String>()
        for ((name, element) in keysObj) {
            val primitive = element as? JsonPrimitive ?: return null
            if (!primitive.isString) return null
            keys[name] = primitive.content
        }
        return keys
    }
}
