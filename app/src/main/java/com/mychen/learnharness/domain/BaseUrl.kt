package com.mychen.learnharness.domain

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * 用户填写的 Base URL 规范化与校验。
 *
 * 约定：用户只需填写到版本前缀（如 https://api.deepseek.com 或 https://api.openai.com/v1），
 * App 自动拼接 /chat/completions 与 /models。为方便使用，也接受误填的完整端点、
 * 末尾斜杠、未写协议的地址；本地/内网地址未写协议时默认使用 http，其余默认 https。
 */
object BaseUrl {

    /** 规范化成功返回不带末尾斜杠的 Base URL；无法识别时返回 null。 */
    fun normalize(raw: String): String? {
        var value = raw.trim()
        if (value.isEmpty()) return null
        if (value.any { it.isWhitespace() }) return null

        if (!value.contains("://")) {
            value = (if (looksLocal(value)) "http://" else "https://") + value
        }
        val scheme = value.substringBefore("://", "").lowercase()
        if (scheme != "http" && scheme != "https") return null

        val parsed = value.toHttpUrlOrNull() ?: return null
        if (parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) return null
        if (parsed.query != null || parsed.fragment != null) return null

        var base = parsed.toString().trimEnd('/')
        base = stripEndpointSuffix(base, "/chat/completions")
        base = stripEndpointSuffix(base, "/models")
        base = base.trimEnd('/')
        return base.ifEmpty { null }
    }

    /** 返回中文校验错误；合法返回 null。 */
    fun validate(raw: String): String? {
        val value = raw.trim()
        if (value.isEmpty()) return "请输入 Base URL"
        if (value.any { it.isWhitespace() }) return "Base URL 不能包含空格"
        if (normalize(value) == null) {
            return "Base URL 格式不正确，请填写如 https://api.example.com/v1 的地址"
        }
        return null
    }

    fun chatEndpoint(baseUrl: String): String {
        val base = normalize(baseUrl) ?: baseUrl.trim().trimEnd('/')
        return "$base/chat/completions"
    }

    fun modelsEndpoint(baseUrl: String): String {
        val base = normalize(baseUrl) ?: baseUrl.trim().trimEnd('/')
        return "$base/models"
    }

    /** 未写协议的 localhost / 内网 IP / 模拟器宿主地址，默认 http。 */
    private fun looksLocal(raw: String): Boolean {
        val authority = raw.substringBefore('/').substringBefore('?').substringBefore('#')
        val host = if (authority.startsWith("[")) {
            authority.substringAfter('[').substringBefore(']')
        } else {
            authority.substringBefore(':')
        }.lowercase()
        if (host == "localhost" || host == "::1" || host == "0.0.0.0") return true
        if (host.startsWith("127.") || host.startsWith("10.") || host.startsWith("192.168.")) return true
        return Regex("^172\\.(1[6-9]|2[0-9]|3[01])\\.").containsMatchIn(host)
    }

    private fun stripEndpointSuffix(base: String, suffix: String): String {
        val index = base.length - suffix.length
        if (index > 0 && base.regionMatches(index, suffix, 0, suffix.length, ignoreCase = true)) {
            return base.substring(0, index)
        }
        return base
    }
}
