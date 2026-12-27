package com.mychen.learnharness.network

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** 从单个 SSE data 负载（或非流式完整响应）中提取的增量。 */
internal data class ParsedChunk(
    val content: String? = null,
    val reasoning: String? = null,
    val finishReason: String? = null,
    val errorMessage: String? = null,
)

/**
 * 同时兼容：
 *  - 流式 chunk：choices[0].delta.{content, reasoning_content}；
 *  - 非流式完整响应：choices[0].message.{content, reasoning_content}；
 *  - usage 帧（choices 为空）与缺失 usage；
 *  - 流内错误：error.message / error（字符串）；
 *  - content 为字符串或内容分片数组（[{"type":"text","text":"..."}]）。
 */
internal object CompletionChunkParser {

    fun parse(payload: String): ParsedChunk? {
        val text = payload.trim()
        if (text.isEmpty()) return null
        val root = runCatching { NetworkJson.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null

        val errorElement = root["error"]
        if (errorElement != null && errorElement !is JsonNull) {
            val message = when (errorElement) {
                is JsonPrimitive -> errorElement.content
                is JsonObject -> ApiErrors.extractServerMessage(errorElement.toString())
                else -> errorElement.toString()
            }.ifBlank { "未知错误" }
            return ParsedChunk(errorMessage = message)
        }

        val choices = root["choices"] as? JsonArray
        if (choices == null) {
            // 有些网关在 HTTP 200 里返回 {"message": "..."} 之类的错误体。
            val message = root.stringField("message")
                ?: root.stringField("msg")
                ?: root.stringField("detail")
            return if (message != null) ParsedChunk(errorMessage = message) else null
        }
        val choice = choices.firstOrNull() as? JsonObject ?: return ParsedChunk()
        val delta = (choice["delta"] as? JsonObject) ?: (choice["message"] as? JsonObject)
        val content = extractText(delta?.get("content"))
        val reasoning = extractText(delta?.get("reasoning_content"))
            ?: extractText(delta?.get("reasoning"))
        val finishReason = (choice["finish_reason"] as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.content
            ?.takeIf { it.isNotBlank() }
        return ParsedChunk(
            content = content?.takeIf { it.isNotEmpty() },
            reasoning = reasoning?.takeIf { it.isNotEmpty() },
            finishReason = finishReason,
        )
    }

    private fun JsonObject.stringField(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }

    private fun extractText(element: JsonElement?): String? {
        if (element == null || element is JsonNull) return null
        if (element is JsonPrimitive) return if (element.isString) element.content else null
        if (element is JsonArray) {
            val builder = StringBuilder()
            for (part in element) {
                val obj = part as? JsonObject ?: continue
                val type = (obj["type"] as? JsonPrimitive)?.takeIf { it.isString }?.content
                if (type == null || type == "text" || type == "output_text") {
                    val value = (obj["text"] as? JsonPrimitive)?.takeIf { it.isString }?.content
                    if (value != null) builder.append(value)
                }
            }
            return builder.toString().takeIf { it.isNotEmpty() }
        }
        return null
    }
}
