package com.mychen.learnharness.network

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * 宽容解析 GET {base}/models 的响应，尽量拿到模型名称列表：
 *  - OpenAI：{"data":[{"id":"gpt-4o", ...}]}
 *  - 部分网关：{"models":[{"name":"..."}]} / {"data":["model-a", ...]} / 顶层数组。
 */
object ModelsListParser {

    fun parse(body: String): List<String> {
        val root = runCatching { NetworkJson.parseToJsonElement(body.trim()) }.getOrNull() ?: return emptyList()
        val names = LinkedHashSet<String>()
        when (root) {
            is JsonArray -> collect(root, names)
            is JsonObject -> {
                collect(root["data"], names)
                if (names.isEmpty()) collect(root["models"], names)
                if (names.isEmpty()) collect(root["result"], names)
            }

            else -> Unit
        }
        return names.toList()
    }

    private fun collect(element: JsonElement?, target: MutableSet<String>) {
        when (element) {
            is JsonArray -> {
                for (item in element) {
                    when (item) {
                        is JsonPrimitive -> if (item.isString) addIfNotBlank(item.content, target)
                        is JsonObject -> {
                            val id = item.stringField("id")
                            val name = item.stringField("name") ?: item.stringField("model")
                            addIfNotBlank(id ?: name, target)
                        }

                        else -> Unit
                    }
                }
            }

            is JsonObject -> {
                // 兼容 {"data": {"models": [...]}} 这类嵌套。
                collect(element["models"], target)
                collect(element["data"], target)
            }

            else -> Unit
        }
    }

    private fun JsonObject.stringField(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    private fun addIfNotBlank(value: String?, target: MutableSet<String>) {
        val trimmed = value?.trim().orEmpty()
        if (trimmed.isNotEmpty()) target += trimmed
    }
}
