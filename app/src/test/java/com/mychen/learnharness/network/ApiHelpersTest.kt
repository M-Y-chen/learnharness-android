package com.mychen.learnharness.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class ApiHelpersTest {

    // -----------------------------------------------------------------------
    // HTTP 错误 → 中文错误
    // -----------------------------------------------------------------------

    @Test
    fun `http errors map to friendly Chinese messages with status and server summary`() {
        val body = """{"error":{"message":"Incorrect API key provided","type":"invalid_request_error","code":"invalid_api_key"}}"""

        val cases = mapOf(
            400 to "请求参数有误",
            401 to "API Key 无效或未授权",
            403 to "没有权限",
            404 to "接口地址或模型不存在",
            429 to "请求过于频繁或额度不足",
            500 to "模型服务暂时异常",
            502 to "模型服务暂时异常",
            503 to "模型服务暂时异常",
        )
        for ((status, expected) in cases) {
            val error = ApiErrors.fromHttp(status, body)
            assertEquals(status, error.httpStatus)
            assertTrue("status=$status message=${error.message}", error.message.contains(expected))
            assertTrue("status=$status should contain HTTP status", error.message.contains("HTTP $status"))
            assertTrue(error.message.contains("Incorrect API key provided"))
            assertTrue(error.message.contains("invalid_api_key"))
            assertEquals("Incorrect API key provided（invalid_api_key）", error.serverMessage)
        }
    }

    @Test
    fun `free tier quota 429 points users to their own API key`() {
        val body = """{"error":{"message":"今日免费体验额度已用完（本设备每日限额），请在设置中配置自己的 API Key 继续使用。 Free usage limit reached; add your own API key in Settings to continue.","type":"learnharness_free_llm","code":"free_quota_exhausted"}}"""
        val error = ApiErrors.fromHttp(429, body)
        assertTrue(error.message.contains("今日免费体验额度已用完"))
        assertTrue(error.message.contains("配置自己的 API Key"))
        assertFalse(error.message.contains("检查账户余额"))
    }

    @Test
    fun `pro errors use pro specific guidance`() {
        val cases = listOf(
            Triple(
                401,
                """{"error":{"message":"Pro 凭证无效或已失效，请在「设置 → 理阶 Pro」重新获取。","code":"pro_token_invalid"}}""",
                "高级教师凭证无效或已失效",
            ),
            Triple(
                403,
                """{"error":{"message":"理阶 Pro 尚未开通或已到期，请在「设置 → 理阶 Pro」续费或切回免费体验/自带 Key。","code":"pro_not_active"}}""",
                "高级教师尚未开通或已到期",
            ),
            Triple(
                429,
                """{"error":{"message":"本月 Pro 额度已用完（输入/输出/请求达到上限），下个周期重置；可切回免费体验或自带 Key。","code":"pro_quota_exhausted"}}""",
                "本月 Pro 额度已用完",
            ),
            Triple(
                429,
                """{"error":{"message":"本月 Pro 服务总额度已用完，请下月再试或切回免费体验/自带 Key。","code":"pro_global_quota_exhausted"}}""",
                "本月 Pro 服务总额度已用完",
            ),
            Triple(
                503,
                """{"error":{"message":"Pro 服务尚未配置，请稍后重试或使用免费体验/自带 Key。","code":"pro_service_not_configured"}}""",
                "高级教师服务暂时不可用",
            ),
            Triple(
                429,
                """{"error":{"message":"Pro 上游模型当前繁忙，请稍后重试。","code":"pro_upstream_busy"}}""",
                "Pro 上游模型当前繁忙",
            ),
        )
        for ((status, body, expected) in cases) {
            val error = ApiErrors.fromHttp(status, body)
            assertTrue("status=$status message=${error.message}", error.message.contains(expected))
            assertTrue("status=$status should mention Pro guidance", error.message.contains("Pro") || error.message.contains("理阶 Pro"))
        }
        // 免费体验 429 仍保持原有引导，不被 Pro 文案覆盖
        val free = ApiErrors.fromHttp(
            429,
            """{"error":{"message":"今日免费体验额度已用完（本设备每日限额），请在设置中配置自己的 API Key 继续使用。","code":"free_quota_exhausted"}}""",
        )
        assertTrue(free.message.contains("今日免费体验额度已用完"))
    }

    @Test
    fun `server summary extraction handles multiple error shapes`() {
        assertEquals("bad key", ApiErrors.extractServerMessage("""{"error":{"message":"bad key"}}"""))
        assertEquals("rate limited", ApiErrors.extractServerMessage("""{"error":"rate limited"}"""))
        assertEquals("quota exceeded", ApiErrors.extractServerMessage("""{"message":"quota exceeded"}"""))
        assertEquals("not found", ApiErrors.extractServerMessage("""{"detail":"not found"}"""))
        assertEquals("model missing", ApiErrors.extractServerMessage("""{"msg":"model missing"}"""))
        assertEquals("model x does not exist", ApiErrors.extractServerMessage("model x does not exist"))
        assertEquals("plain text error", ApiErrors.extractServerMessage("  plain text error  "))
        assertEquals("", ApiErrors.extractServerMessage(null))
        assertEquals("", ApiErrors.extractServerMessage("   "))
        assertEquals("{\"unexpected\":true}", ApiErrors.extractServerMessage("""{"unexpected":true}"""))
        assertEquals("no message key", ApiErrors.extractServerMessage("""{"error":{"msg":"no message key"}}"""))
    }

    @Test
    fun `long server summaries are collapsed and truncated`() {
        val long = "x".repeat(1000)
        val error = ApiErrors.fromHttp(500, long)
        assertTrue(error.serverMessage!!.length <= 300)
        assertTrue(error.serverMessage!!.endsWith("…"))
        assertTrue(error.message.contains("HTTP 500"))
        assertTrue(error.message.length < 600)
    }

    @Test
    fun `empty body still yields a friendly message`() {
        val error = ApiErrors.fromHttp(401, null)
        assertTrue(error.message.contains("API Key 无效"))
        assertFalse(error.message.contains("服务端信息"))
        assertEquals("", error.serverMessage)
    }

    @Test
    fun `unknown http status falls back to generic message`() {
        val error = ApiErrors.fromHttp(418, """{"error":{"message":"teapot"}}""")
        assertTrue(error.message.startsWith("请求失败（HTTP 418）"))
        assertTrue(error.message.contains("teapot"))
    }

    @Test
    fun `stream error includes server message`() {
        val error = ApiErrors.fromStreamError("  context length exceeded  ")
        assertEquals("模型服务返回错误：context length exceeded", error.message)
        assertNull(error.httpStatus)
        val empty = ApiErrors.fromStreamError("   ")
        assertEquals("模型服务返回错误：未知错误", empty.message)
    }

    // -----------------------------------------------------------------------
    // 网络异常 → 中文错误
    // -----------------------------------------------------------------------

    @Test
    fun `throwables map to Chinese network errors`() {
        assertTrue(ApiErrors.fromThrowable(SocketTimeoutException("timeout")).message.contains("请求超时"))
        assertTrue(ApiErrors.fromThrowable(UnknownHostException("api.example.com")).message.contains("无法解析服务器地址"))
        assertTrue(ApiErrors.fromThrowable(ConnectException("refused")).message.contains("无法连接到模型服务"))
        assertTrue(ApiErrors.fromThrowable(SSLHandshakeException("cert")).message.contains("安全连接（TLS）失败"))
        assertTrue(ApiErrors.fromThrowable(IOException("connection reset")).message.contains("网络错误"))
        assertTrue(ApiErrors.fromThrowable(IOException("connection reset")).message.contains("connection reset"))
        assertTrue(ApiErrors.fromThrowable(IOException()).message.contains("连接中断"))
        assertTrue(ApiErrors.fromThrowable(IllegalStateException("oops")).message.contains("发生未知错误"))
        assertTrue(ApiErrors.fromThrowable(IllegalStateException("oops")).message.contains("oops"))
    }

    @Test
    fun `static error helpers are Chinese and non-empty`() {
        assertEquals("Base URL 格式不正确，请到「设置 → 高级设置」检查后重试。", ApiErrors.invalidBaseUrl().message)
        assertTrue(ApiErrors.emptyResponse().message.contains("空响应"))
        assertTrue(ApiErrors.emptyContent().message.contains("没有返回可显示的内容"))
        assertTrue(ApiErrors.unparseableStream().message.contains("无法识别"))
    }

    // -----------------------------------------------------------------------
    // /models 解析
    // -----------------------------------------------------------------------

    @Test
    fun `openai style model list is parsed`() {
        val body = """{"object":"list","data":[{"id":"gpt-4o","object":"model"},{"id":"gpt-4o-mini","object":"model"},{"id":"o3-mini","object":"model"}]}"""
        assertEquals(listOf("gpt-4o", "gpt-4o-mini", "o3-mini"), ModelsListParser.parse(body))
    }

    @Test
    fun `alternative model list shapes are parsed`() {
        assertEquals(
            listOf("model-a", "model-b"),
            ModelsListParser.parse("""{"models":[{"name":"model-a"},{"id":"model-b"}]}"""),
        )
        assertEquals(
            listOf("m1", "m2"),
            ModelsListParser.parse("""{"data":["m1","m2"]}"""),
        )
        assertEquals(
            listOf("top-1", "top-2"),
            ModelsListParser.parse("""[{"id":"top-1"},{"id":"top-2"}]"""),
        )
        assertEquals(
            listOf("nested-model"),
            ModelsListParser.parse("""{"data":{"models":[{"id":"nested-model"}]}}"""),
        )
        assertEquals(
            listOf("chat-model"),
            ModelsListParser.parse("""{"data":[{"id":"chat-model","name":"Chat Model"}]}"""),
        )
        assertEquals(
            listOf("fallback-name"),
            ModelsListParser.parse("""{"models":[{"model":"fallback-name"}]}"""),
        )
    }

    @Test
    fun `model list dedupes and tolerates malformed entries`() {
        val body = """{"data":[{"id":"a"},{"id":"a"},{"id":""},{"name":"b"},"c",{"nothing":true},null]}"""
        assertEquals(listOf("a", "b", "c"), ModelsListParser.parse(body))
    }

    @Test
    fun `invalid model list bodies return empty`() {
        assertTrue(ModelsListParser.parse("").isEmpty())
        assertTrue(ModelsListParser.parse("not json").isEmpty())
        assertTrue(ModelsListParser.parse("{}").isEmpty())
        assertTrue(ModelsListParser.parse("""{"data":[]}""").isEmpty())
        assertTrue(ModelsListParser.parse("42").isEmpty())
    }
}
