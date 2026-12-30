package com.mychen.learnharness.network

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException
import javax.net.ssl.SSLException

/** 面向用户的中文错误信息（保留 HTTP 状态与截断后的服务端原始摘要）。绝不包含 API Key。 */
data class ApiError(
    val message: String,
    val httpStatus: Int? = null,
    val serverMessage: String? = null,
)

object ApiErrors {

    private const val MAX_SERVER_SUMMARY = 300

    fun fromHttp(status: Int, body: String?): ApiError {
        val summary = extractServerMessage(body)
        val isPro = summary.contains("Pro") || summary.contains("理阶 Pro")
        val prefix = when (status) {
            400 -> "请求参数有误（HTTP 400），请检查模型名称、上下文长度或接口兼容性。"
           401 -> if (isPro) {
                "高级教师凭证无效或已失效（HTTP 401），请在「设置 → 高级设置」重新获取。"
            } else {
                "API Key 无效或未授权（HTTP 401），请到「设置 → 高级设置」检查 API Key。"
            }
            403 -> if (isPro) {
                "高级教师尚未开通或已到期（HTTP 403），请在「设置 → 高级设置」续费或切回原设置。"
            } else {
                "没有权限访问该模型或接口（HTTP 403），请检查账号权限与模型名称。"
            }
            404 -> "接口地址或模型不存在（HTTP 404），请检查 Base URL 与模型名。"
            408 -> "模型服务处理超时（HTTP 408），请稍后重试。"
            413 -> "请求内容过长（HTTP 413），请尝试缩短提问或新建会话。"
            429 -> when {
                summary.contains("免费体验") || summary.contains("Free usage limit", ignoreCase = true) ->
                    "今日免费体验额度已用完（HTTP 429），请在「设置 → 高级设置」改用自定义老师（配置自己的 API Key）继续使用。"
                summary.contains("Pro 服务总额度") ->
                    "本月高级教师服务总额度已用完（HTTP 429），请稍后重试或切回初级教师/自定义老师。"
                summary.contains("Pro 上游模型当前繁忙") ->
                    "高级教师上游模型当前繁忙（HTTP 429），请稍后重试或切回初级教师/自定义老师。"
                isPro ->
                    "本月高级教师额度已用完或请求过于频繁（HTTP 429），可在「设置 → 高级设置」查看用量，或切回初级教师/自定义老师。"
                else -> "请求过于频繁或额度不足（HTTP 429），请稍后重试或检查账户余额。"
            }
            503 -> if (isPro) {
                "高级教师服务暂时不可用（HTTP 503），请稍后重试或切回初级教师/自定义老师。"
            } else {
                "模型服务暂时异常（HTTP $status），请稍后重试。"
            }
            in 500..599 -> "模型服务暂时异常（HTTP $status），请稍后重试。"
            else -> "请求失败（HTTP $status）。"
        }
        return ApiError(
            message = if (summary.isEmpty()) prefix else "$prefix 服务端信息：$summary",
            httpStatus = status,
            serverMessage = summary,
        )
    }

    /** HTTP 200 但响应体/流事件里带有 error 字段。 */
    fun fromStreamError(serverMessage: String): ApiError {
        val summary = sanitize(serverMessage)
        return ApiError(
            message = "模型服务返回错误：${summary.ifEmpty { "未知错误" }}",
            serverMessage = summary,
        )
    }

    fun invalidBaseUrl(): ApiError =
        ApiError("Base URL 格式不正确，请到「设置 → 高级设置」检查后重试。")

    fun unparseableStream(): ApiError =
        ApiError("模型返回的数据无法识别，请确认 Base URL 兼容 OpenAI 的 /chat/completions 流式接口。")

    fun emptyResponse(): ApiError =
        ApiError("模型返回了空响应，请检查 Base URL 与模型名，或稍后重试。")

    fun emptyContent(): ApiError =
        ApiError("模型没有返回可显示的内容，请重试或换一个模型。")

    fun fromThrowable(t: Throwable): ApiError = when (t) {
        is SocketTimeoutException ->
            ApiError("请求超时：模型服务在限定时间内没有响应，请检查网络或稍后重试。")

        is InterruptedIOException ->
            if (t.message?.contains("timeout", ignoreCase = true) == true) {
                ApiError("请求超时：模型服务在限定时间内没有响应，请检查网络或稍后重试。")
            } else {
                ApiError("网络错误：${t.message?.takeIf { it.isNotBlank() } ?: "连接中断"}。请检查网络后重试。")
            }

        is TimeoutException ->
            ApiError("请求超时：模型服务在限定时间内没有响应，请检查网络或稍后重试。")

        is UnknownHostException ->
            ApiError("无法解析服务器地址，请检查网络与 Base URL 是否正确。")

        is ConnectException ->
            ApiError("无法连接到模型服务，请检查网络、Base URL 与端口。")

        is SSLException ->
            ApiError("安全连接（TLS）失败，请检查证书或改用正确的 https 地址。")

        is IOException ->
            ApiError("网络错误：${t.message?.takeIf { it.isNotBlank() } ?: "连接中断"}。请检查网络后重试。")

        else ->
            ApiError("发生未知错误：${t.message ?: t.javaClass.simpleName}")
    }

    /**
     * 从错误响应体中提取服务端摘要：
     * 支持 {"error":{"message":"...","code":"..."}}、{"error":"..."}、{"message":"..."}、{"detail":"..."} 与纯文本。
     * 结果会压缩空白并截断到 300 字符。
     */
    fun extractServerMessage(body: String?): String {
        val raw = body?.trim().orEmpty()
        if (raw.isEmpty()) return ""
        val parsed = runCatching { NetworkJson.parseToJsonElement(raw) }.getOrNull()
        val extracted: String? = when (parsed) {
            is JsonObject -> extractFromObject(parsed)
            is JsonPrimitive -> if (parsed.isString) parsed.content else null
            else -> null
        }
        return sanitize(extracted ?: raw)
    }

    private fun extractFromObject(obj: JsonObject): String? {
        val nested = obj["error"]
        if (nested != null && nested !is kotlinx.serialization.json.JsonNull) {
            when (nested) {
                is JsonObject -> {
                    val message = nested.stringValue("message") ?: nested.stringValue("msg") ?: nested.stringValue("detail")
                    val code = nested.stringValue("code") ?: nested.stringValue("type")
                    return when {
                        message != null && code != null -> "$message（$code）"
                        message != null -> message
                        code != null -> code
                        else -> nested.toString()
                    }
                }

                is JsonPrimitive -> if (nested.isString) return nested.content

                else -> Unit
            }
        }
        val message = obj.stringValue("message") ?: obj.stringValue("msg") ?: obj.stringValue("detail")
        val code = obj.stringValue("code") ?: obj.stringValue("type")
        if (message != null) {
            return if (code != null && code != message) "$message（$code）" else message
        }
        return obj.stringValue("error") ?: code
    }

    private fun JsonObject.stringValue(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }

    private fun sanitize(text: String): String {
        val singleLine = text.replace(Regex("\\s+"), " ").trim()
        return if (singleLine.length <= MAX_SERVER_SUMMARY) {
            singleLine
        } else {
            singleLine.take(MAX_SERVER_SUMMARY - 1) + "…"
        }
    }

    @Suppress("unused")
    private fun JsonArray.isEmptyArray(): Boolean = isEmpty()
}
