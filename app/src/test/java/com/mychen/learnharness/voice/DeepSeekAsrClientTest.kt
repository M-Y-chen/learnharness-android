package com.mychen.learnharness.voice

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class DeepSeekAsrClientTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun baseUrl(): String = server.url("/").toString().trimEnd('/')

    private fun client(timeoutMs: Long = 5_000L): DeepSeekAsrClient {
        val http = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build()
        return DeepSeekAsrClient(
            baseUrl = baseUrl(),
            httpClient = http,
            ioDispatcher = Dispatchers.IO,
            timeoutMs = timeoutMs,
        )
    }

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
    // 请求格式（multipart file / Bearer / 路径）
    // -----------------------------------------------------------------------

    @Test
    fun `success posts multipart file to deepseek asr endpoint with bearer key`() = runBlocking {
        enqueueJson(200, """{"text":"你好世界","duration_ms":1234}""")

        val result = client().transcribe("sk-test-deepseek-key", wav())

        assertTrue(result is AsrResult.Success)
        val success = result as AsrResult.Success
        assertEquals("你好世界", success.text)
        assertEquals(1234L, success.durationMs)
        assertEquals(1, server.requestCount) // 不重试

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/v1/tools/asr", recorded.path)
        assertEquals("Bearer sk-test-deepseek-key", recorded.getHeader("Authorization"))
        assertEquals("application/json", recorded.getHeader("Accept"))
        val contentType = recorded.getHeader("Content-Type")!!
        assertTrue(contentType.startsWith("multipart/form-data; boundary="))
        val boundary = contentType.substringAfter("boundary=").trim('"')

        val raw = String(recorded.body.readByteArray(), Charsets.ISO_8859_1)
        // multipart 只有一个 file 字段，filename=voice.wav，audio/wav；没有额外表单字段
        assertEquals(1, Regex("name=\"file\"").findAll(raw).count())
        assertTrue(raw.contains("name=\"file\"; filename=\"voice.wav\""))
        assertTrue(raw.contains("Content-Type: audio/wav"))
        assertTrue(raw.contains("--$boundary"))
        assertTrue(raw.contains("RIFF"))
        assertTrue(raw.contains("WAVE"))
        assertFalse(raw.contains("model"))
        assertFalse(raw.contains("language"))
        // 不泄露 Key/音频到日志（客户端不打印日志；这里确认 multipart 文本部分不含 Key）
        val textHeaderPart = raw.substringBefore("RIFF")
        assertFalse(textHeaderPart.contains("sk-test-deepseek-key"))
    }

    @Test
    fun `multipart filename is sanitized`() = runBlocking {
        enqueueJson(200, """{"text":"ok"}""")
        client().transcribe("sk", wav(), fileName = "../../evil/../voice-custom.wav")
        val raw = String(server.takeRequest().body.readByteArray(), Charsets.ISO_8859_1)
        assertTrue(raw.contains("filename=\"voice-custom.wav\""))
        assertFalse(raw.contains("../"))
    }

    @Test
    fun `base url ending with v1 does not duplicate version segment`() = runBlocking {
        enqueueJson(200, """{"text":"ok"}""")
        val baseWithV1 = server.url("/v1").toString().trimEnd('/')
        val custom = DeepSeekAsrClient(
            baseUrl = baseWithV1,
            httpClient = OkHttpClient.Builder().build(),
            ioDispatcher = Dispatchers.IO,
            timeoutMs = 5_000L,
        )
        val result = custom.transcribe("sk", wav())
        assertTrue(result is AsrResult.Success)
        assertEquals("/v1/tools/asr", server.takeRequest().path)
    }

    @Test
    fun `exactly 120 seconds of audio is accepted and uploaded`() = runBlocking {
        enqueueJson(200, """{"text":"长录音"}""")
        val maxWav = wav(WavEncoder.MAX_PCM_BYTES)
        assertEquals(120_000L, WavEncoder.durationMsForPcm(WavEncoder.MAX_PCM_BYTES))

        val result = client().transcribe("sk", maxWav)

        assertTrue(result is AsrResult.Success)
        assertEquals("长录音", (result as AsrResult.Success).text)
        assertEquals(1, server.requestCount)
        assertTrue(server.takeRequest().body.size > 3_800_000)
    }

    // -----------------------------------------------------------------------
    // 本地拦截（不发请求，不产生费用）
    // -----------------------------------------------------------------------

    @Test
    fun `blank key fails locally without request`() = runBlocking {
        val result = client().transcribe("   ", wav())
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("未配置 DeepSeek 语音识别 Key"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `invalid audio fails locally without request`() = runBlocking {
        val invalid = client().transcribe("sk", ByteArray(100))
        assertTrue(invalid is AsrResult.Failure)
        assertTrue((invalid as AsrResult.Failure).error.message.contains("录音数据无效"))
        assertEquals(0, server.requestCount)

        val zeroKey = client().transcribe("sk", ByteArray(0))
        assertTrue(zeroKey is AsrResult.Failure)
    }

    @Test
    fun `audio over 120 seconds is rejected locally without request`() = runBlocking {
        val over = wav(WavEncoder.MAX_PCM_BYTES + 2)
        val result = client().transcribe("sk", over)
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("120 秒"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `audio over 8 MiB is rejected locally without request`() = runBlocking {
        val huge = ByteArray(WavEncoder.MAX_BYTES + 1)
        val result = client().transcribe("sk", huge)
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("8MB"))
        assertEquals(0, server.requestCount)
    }

    // -----------------------------------------------------------------------
    // HTTP 错误映射
    // -----------------------------------------------------------------------

    @Test
    fun `http errors map to chinese messages with status and server summary`() = runBlocking {
        val cases: List<Pair<Int, String>> = listOf(
            400 to "音频无效或格式不受支持",
            401 to "DeepSeek 语音识别 Key 无效或没有权限",
            403 to "DeepSeek 语音识别 Key 无效或没有权限",
            402 to "余额不足",
            404 to "语音识别接口不存在",
            408 to "处理超时",
            413 to "过大或过长",
            429 to "请求过于频繁",
            503 to "暂时繁忙",
            500 to "暂时异常",
        )
        for ((status, expected) in cases) {
            enqueueJson(status, """{"error":{"message":"server-says-$status","code":"code_$status"}}""")
            val result = client().transcribe("sk-super-secret", wav())
            assertTrue("status=$status should fail", result is AsrResult.Failure)
            val error = (result as AsrResult.Failure).error
            assertEquals(status, error.httpStatus)
            assertTrue("status=$status message=${error.message}", error.message.contains(expected))
            assertTrue("status=$status should include HTTP status", error.message.contains("HTTP $status"))
            assertTrue(error.message.contains("server-says-$status"))
            assertFalse(error.message.contains("sk-super-secret"))
        }
        assertEquals(cases.size, server.requestCount) // 每个错误只请求一次，不重试
    }

    @Test
    fun `error body plain text is kept as summary`() = runBlocking {
        enqueueJson(402, "Insufficient Balance")
        val result = client().transcribe("sk", wav())
        val error = (result as AsrResult.Failure).error
        assertTrue(error.message.contains("余额不足"))
        assertTrue(error.message.contains("Insufficient Balance"))
        assertEquals(402, error.httpStatus)
    }

    @Test
    fun `http 200 error object is reported as failure`() = runBlocking {
        enqueueJson(200, """{"error":{"message":"quota exceeded"}}""")
        val result = client().transcribe("sk", wav())
        assertTrue(result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue(message.contains("quota exceeded"))
        assertTrue(message.contains("DeepSeek 语音识别返回错误"))
    }

    @Test
    fun `empty text and unparseable body are failures`() = runBlocking {
        enqueueJson(200, """{"text":"   "}""")
        val empty = client().transcribe("sk", wav())
        assertTrue(empty is AsrResult.Failure)
        assertTrue((empty as AsrResult.Failure).error.message.contains("没有识别到语音内容"))

        enqueueJson(200, "not-json")
        val broken = client().transcribe("sk", wav())
        assertTrue(broken is AsrResult.Failure)
        assertTrue((broken as AsrResult.Failure).error.message.contains("无法解析"))

        enqueueJson(200, """{"text":"  ok  "}""")
        val ok = client().transcribe("sk", wav())
        assertTrue(ok is AsrResult.Success)
        assertEquals("ok", (ok as AsrResult.Success).text)
        assertEquals(null, ok.durationMs)
        assertEquals(3, server.requestCount)
    }

    // -----------------------------------------------------------------------
    // 超时 / 网络 / 取消
    // -----------------------------------------------------------------------

    @Test
    fun `timeout maps to chinese timeout and is not retried`() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))

        val result = client(timeoutMs = 250).transcribe("sk", wav())

        assertTrue(result is AsrResult.Failure)
        val error = (result as AsrResult.Failure).error
        assertTrue("message=${error.message}", error.message.contains("超时"))
        assertEquals(null, error.httpStatus)
        assertEquals(1, server.requestCount) // 不重试
    }

    @Test
    fun `connection refused maps to chinese network error`() = runBlocking {
        val dead = MockWebServer()
        dead.start()
        val deadUrl = dead.url("/").toString().trimEnd('/')
        dead.shutdown()
        val custom = DeepSeekAsrClient(
            baseUrl = deadUrl,
            httpClient = OkHttpClient.Builder().connectTimeout(2, TimeUnit.SECONDS).build(),
            ioDispatcher = Dispatchers.IO,
            timeoutMs = 2_000L,
        )
        val result = custom.transcribe("sk", wav())
        assertTrue(result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue("message=$message", message.contains("无法连接到语音服务") || message.contains("语音识别网络错误"))
    }

    @Test
    fun `cancelling collection cancels the request promptly`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"text":"慢"}""")
                .setBodyDelay(5, TimeUnit.SECONDS),
        )
        val job = launch(Dispatchers.Default) {
            client(timeoutMs = 10_000L).transcribe("sk", wav())
        }
        delay(150)
        val startedAt = System.nanoTime()
        withTimeout(4_000) { job.cancelAndJoin() }
        val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
        assertTrue(job.isCancelled)
        assertTrue("取消应在较短时间内结束（实际 ${elapsedMs}ms）", elapsedMs < 2_000)
    }

    @Test
    fun `error mapping helpers cover network exceptions`() {
        assertTrue(AsrErrors.fromThrowable(java.net.SocketTimeoutException("t")).message.contains("超时"))
        assertTrue(AsrErrors.fromThrowable(java.io.InterruptedIOException("timeout")).message.contains("超时"))
        assertTrue(AsrErrors.fromThrowable(java.net.UnknownHostException("x")).message.contains("无法解析"))
        assertTrue(AsrErrors.fromThrowable(java.net.ConnectException("x")).message.contains("无法连接"))
        assertTrue(AsrErrors.fromThrowable(javax.net.ssl.SSLHandshakeException("x")).message.contains("TLS"))
        assertTrue(AsrErrors.fromThrowable(java.io.IOException("reset")).message.contains("网络错误"))
        assertTrue(AsrErrors.fromThrowable(IllegalStateException("boom")).message.contains("boom"))
        assertEquals(30_000L, DeepSeekAsrClient.DEFAULT_TIMEOUT_MS)
        assertEquals("https://api.deepseek.com", DeepSeekAsrClient.DEFAULT_BASE_URL)
        assertTrue(AsrErrors.missingKey().message.contains("未配置"))
        assertTrue(AsrErrors.invalidEndpoint().message.contains("地址配置无效"))
    }
}
