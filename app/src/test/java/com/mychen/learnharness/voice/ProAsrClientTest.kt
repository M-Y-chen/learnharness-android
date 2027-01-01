package com.mychen.learnharness.voice

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

/**
 * 理阶 Pro 语音代理客户端：只访问本构建 Supabase 配置的 Pro 地址、只带 Pro 凭证、
 * 本地执行 60 秒上限、服务端中文错误映射，绝不把用户自备 Key 发到代理或把 Pro 凭证发到 DeepSeek。
 */
class ProAsrClientTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        runCatching { server.shutdown() }
    }

    private fun baseUrl(): String = server.url("/").toString().trimEnd('/')

    private fun client(
        supabaseUrl: String = baseUrl(),
        timeoutMs: Long = 5_000L,
    ): ProAsrClient = ProAsrClient(
        supabaseUrl = supabaseUrl,
        httpClient = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build(),
        timeoutMs = timeoutMs,
    )

    private fun wav(pcmBytes: Int = 6400): ByteArray = WavEncoder.encode(ByteArray(pcmBytes))

    private fun enqueueJson(code: Int, body: String) {
        server.enqueue(
            MockResponse()
                .setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body),
        )
    }

    // -----------------------------------------------------------------------
    // 请求契约
    // -----------------------------------------------------------------------

    @Test
    fun `success posts multipart to pro asr endpoint with pro token and no user key`() = runBlocking {
        enqueueJson(200, """{"text":"你好，世界","duration_ms":1234}""")

        val result = client().transcribe("ljpro_test_token", wav(), "voice.wav")

        assertTrue(result is AsrResult.Success)
        val success = result as AsrResult.Success
        assertEquals("你好，世界", success.text)
        assertEquals(1234L, success.durationMs)
        assertEquals(1, server.requestCount)

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/functions/v1/pro-llm/v1/tools/asr", recorded.path)
        assertEquals("Bearer ljpro_test_token", recorded.getHeader("Authorization"))
        assertEquals("application/json", recorded.getHeader("Accept"))
        assertNull("不应附带 Supabase anon apikey 头", recorded.getHeader("apikey"))
        assertNull(recorded.getHeader("X-Api-Key"))
        val contentType = recorded.getHeader("Content-Type")!!
        assertTrue(contentType.startsWith("multipart/form-data; boundary="))
        val boundary = contentType.substringAfter("boundary=").trim('"')

        val raw = String(recorded.body.readByteArray(), Charsets.ISO_8859_1)
        assertEquals(1, Regex("name=\"file\"").findAll(raw).count())
        assertTrue(raw.contains("name=\"file\"; filename=\"voice.wav\""))
        assertTrue(raw.contains("Content-Type: audio/wav"))
        assertTrue(raw.contains("--$boundary"))
        assertTrue(raw.contains("RIFF"))
        assertTrue(raw.contains("WAVE"))
        // 代理只收 Pro 凭证；用户自备 Key / 发布者上游 Key 均不出现在请求中。
        val headersAndParts = raw.substringBefore("RIFF")
        assertFalse(headersAndParts.contains("sk-user-key"))
        assertFalse(headersAndParts.contains("DEEPSEEK_API_KEY"))
        assertFalse(raw.contains("Authorization"))
    }

    @Test
    fun `multipart filename is sanitized`() = runBlocking {
        enqueueJson(200, """{"text":"ok"}""")
        client().transcribe("ljpro_test_token", wav(), fileName = "../../evil/../voice-custom.wav")
        val raw = String(server.takeRequest().body.readByteArray(), Charsets.ISO_8859_1)
        assertTrue(raw.contains("filename=\"voice-custom.wav\""))
        assertFalse(raw.contains("../"))
    }

    @Test
    fun `unconfigured supabase url fails locally without request`() = runBlocking {
        val result = client(supabaseUrl = "   ").transcribe("ljpro_test_token", wav())
        assertTrue(result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue(message.contains("Pro 语音服务未配置"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `blank pro token fails locally without request and without leaking token`() = runBlocking {
        val result = client().transcribe("   ", wav())
        assertTrue(result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue(message.contains("Pro 语音凭证"))
        assertFalse(message.contains("Bearer"))
        assertEquals(0, server.requestCount)
    }

    // -----------------------------------------------------------------------
    // 本地 60 秒上限 / 输入校验
    // -----------------------------------------------------------------------

    @Test
    fun `wav over 60 seconds is rejected locally without upload`() = runBlocking {
        val tooLong = WavEncoder.encode(ByteArray(61 * WavEncoder.BYTES_PER_SECOND))
        val result = client().transcribe("ljpro_test_token", tooLong)
        assertTrue(result is AsrResult.Failure)
        val error = (result as AsrResult.Failure).error
        assertTrue("应明确提示 Pro 60 秒上限：${error.message}", error.message.contains("60 秒"))
        assertEquals("超限录音不应上传（服务端也会校验）", 0, server.requestCount)
    }

    @Test
    fun `wav exactly 60 seconds is accepted`() = runBlocking {
        enqueueJson(200, """{"text":"刚好六十秒"}""")
        val boundaryWav = WavEncoder.encode(ByteArray(60 * WavEncoder.BYTES_PER_SECOND))
        val result = client().transcribe("ljpro_test_token", boundaryWav)
        assertTrue(result is AsrResult.Success)
        assertEquals("刚好六十秒", (result as AsrResult.Success).text)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `invalid wav is rejected locally`() = runBlocking {
        val result = client().transcribe("ljpro_test_token", ByteArray(10))
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("录音数据无效"))
        assertEquals(0, server.requestCount)
    }

    // -----------------------------------------------------------------------
    // 响应解析 / 错误映射
    // -----------------------------------------------------------------------

    @Test
    fun `empty text response is a chinese failure without retry`() = runBlocking {
        enqueueJson(200, """{"text":"   "}""")
        val result = client().transcribe("ljpro_test_token", wav())
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("没有识别到语音内容"))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `unparseable response is a chinese failure`() = runBlocking {
        enqueueJson(200, "not-json")
        val result = client().transcribe("ljpro_test_token", wav())
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("无法解析"))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `error object in 200 response shows server message`() = runBlocking {
        enqueueJson(200, """{"error":{"message":"Pro 语音次数已用完，请稍后重试。","type":"lijie_pro","code":"pro_quota"}}""")
        val result = client().transcribe("ljpro_test_token", wav())
        assertTrue(result is AsrResult.Failure)
        val error = (result as AsrResult.Failure).error
        assertEquals("Pro 语音次数已用完，请稍后重试。", error.message)
        assertEquals("Pro 语音次数已用完，请稍后重试。", error.serverMessage)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `http 401 and 403 use pro specific messages not deepseek key or balance wording`() = runBlocking {
        enqueueJson(401, """{"error":{"message":"Pro 凭证无效或已失效，请在「设置 → 理阶 Pro」重新获取。","type":"lijie_pro","code":"pro_token_invalid"}}""")
        enqueueJson(403, """{"error":{"message":"理阶 Pro 尚未开通或已到期。","type":"lijie_pro","code":"pro_inactive"}}""")
        enqueueJson(401, "")

        val unauthorized = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertEquals("Pro 凭证无效或已失效，请在「设置 → 理阶 Pro」重新获取。", unauthorized.error.message)
        assertFalse(unauthorized.error.message.contains("DeepSeek 语音识别 Key"))
        assertFalse(unauthorized.error.message.contains("余额不足"))

        val forbidden = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertEquals("理阶 Pro 尚未开通或已到期。", forbidden.error.message)
        assertFalse(forbidden.error.message.contains("余额不足"))

        // 无服务端消息时使用 Pro 专属 fallback（不是 DeepSeek 直连文案）。
        val fallback = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertTrue(fallback.error.message.contains("理阶 Pro 语音凭证无效或已过期"))
        assertFalse(fallback.error.message.contains("DeepSeek 账户"))
        assertFalse(fallback.error.message.contains("余额不足"))
        assertEquals(3, server.requestCount)
    }

    @Test
    fun `http 413 429 and 5xx show server message or pro fallback without retry`() = runBlocking {
        enqueueJson(413, """{"error":{"message":"Pro 语音单次最长 60 秒，请缩短录音。","type":"lijie_pro","code":"pro_audio_too_long"}}""")
        enqueueJson(429, """{"error":{"message":"本期 Pro 语音次数已用完。","type":"lijie_pro","code":"pro_quota"}}""")
        enqueueJson(429, "")
        enqueueJson(503, "")
        enqueueJson(500, "")
        enqueueJson(402, "")

        val tooLong = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertEquals("Pro 语音单次最长 60 秒，请缩短录音。", tooLong.error.message)

        val quota = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertEquals("本期 Pro 语音次数已用完。", quota.error.message)

        val quotaFallback = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertTrue(quotaFallback.error.message.contains("理阶 Pro 语音额度已用完"))
        assertFalse(quotaFallback.error.message.contains("余额不足"))

        val busy = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertTrue(busy.error.message.contains("理阶 Pro 语音服务暂时繁忙"))

        val serverError = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertTrue(serverError.error.message.contains("理阶 Pro 语音服务暂时异常"))

        val other = client().transcribe("ljpro_test_token", wav()) as AsrResult.Failure
        assertTrue(other.error.message.contains("理阶 Pro 语音识别失败（HTTP 402）"))
        assertFalse(other.error.message.contains("DeepSeek"))

        // 不重试：每个调用只对应一个请求。
        assertEquals(6, server.requestCount)
        assertEquals(413, tooLong.error.httpStatus)
    }

    @Test
    fun `timeout maps to pro timeout message without retry`() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        val result = client(timeoutMs = 300L).transcribe("ljpro_test_token", wav())
        assertTrue(result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue("应映射为 Pro 60 秒等待超时：$message", message.contains("理阶 Pro 语音识别等待超时（60 秒内未完成）"))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `default timeout constant is 60 seconds while deepseek stays 30`() {
        assertEquals(60_000L, ProAsrClient.DEFAULT_TIMEOUT_MS)
        // 自备 Key 直连 DeepSeek 客户端仍为 30 秒（不随之调整）。
        assertEquals(30_000L, DeepSeekAsrClient.DEFAULT_TIMEOUT_MS)
    }
}
