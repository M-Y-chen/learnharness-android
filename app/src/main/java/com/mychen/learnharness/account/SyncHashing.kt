package com.mychen.learnharness.account

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.security.MessageDigest

/**
 * 本地变更检测用的哈希（不上云、不作安全用途）：
 *  - 对 payload 的**规范化 JSON** 做 SHA-256：对象键递归排序、无多余空白；
 *  - Postgres jsonb 会重排对象键，因此不能直接对序列化字符串做哈希，否则服务端返回的同一 payload 会被误判为「内容变了」。
 *  - tombstone 使用常量 [DELETED_HASH]。
 */
object SyncHashing {
    const val DELETED_HASH = "deleted"

    fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /** 规范化 JSON 文本（对象键按 Unicode 码点排序；字符串使用 JSON 转义）。 */
    fun canonicalJson(element: JsonElement): String = when (element) {
        is JsonObject -> element.keys.sorted().joinToString(prefix = "{", postfix = "}", separator = ",") { key ->
            "${JsonPrimitive(key)}:${canonicalJson(element.getValue(key))}"
        }

        is JsonArray -> element.joinToString(prefix = "[", postfix = "]", separator = ",") { canonicalJson(it) }

        is JsonPrimitive -> element.toString()
    }

    /** payload 的规范化 SHA-256（hex）。 */
    fun hashElement(element: JsonElement): String = sha256Hex(canonicalJson(element))
}
