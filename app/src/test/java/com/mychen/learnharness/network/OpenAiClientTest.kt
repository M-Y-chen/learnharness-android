package com.mychen.learnharness.network

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.prompt.ChatTurn
import com.mychen.learnharness.domain.prompt.PromptRequest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class OpenAiClientTest {

    private lateinit var server: MockWebServer
    private val json = Json { isLenient = true }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun baseUrl(): String = server.url("/v1").toString().trimEnd('/')

    private fun settings(apiKey: String = "sk-test-key", model: String = "test-model") = ModelSettings(
        provider = ProviderPreset.CUSTOM,
        baseUrl = baseUrl(),
        model = model,
        apiKey = apiKey,
    )

    private fun promptRequest() = PromptRequest(
        systemPrompt = "你是学习教练。",
        messages = listOf(
            ChatTurn("user", "你好"),
            ChatTurn("assistant", "你好！"),
            ChatTurn("user", "继续"),
        ),
    )

    private fun client(
        readTimeoutMs: Long = 5_000,
        testTimeoutMs: Long = 2_000,
    ): OpenAiClient {
        val http = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(readTimeoutMs, TimeUnit.MILLISECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
        return OpenAiClient(httpClient = http, ioDispatcher = Dispatchers.IO, testTimeoutMs = testTimeoutMs)
    }

    private fun sseBody(vararg events: String): String = buildString {
        for (event in events) {
            append("data: ").append(event).append("\n\n")
        }
        append("data: [DONE]\n\n")
    }

    private fun enqueueSse(vararg events: String) {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "text/event-stream; charset=utf-8")
                .setBody(sseBody(*events)),
        )
    }

    private fun contentTexts(events: List<StreamEvent>): List<String> =
        events.filterIsInstance<StreamEvent.Content>().map { it.text }

    private fun reasoningTexts(events: List<StreamEvent>): List<String> =
        events.filterIsInstance<StreamEvent.Reasoning>().map { it.text }

    // -----------------------------------------------------------------------
    // 流式成功 & 请求格式
    // -----------------------------------------------------------------------

    @Test
    fun `streams content reasoning and finish and sends openai compatible request`() = runBlocking {
        enqueueSse(
            """{"choices":[{"delta":{"role":"assistant","reasoning_content":"先想一想"}}]}""",
            """{"choices":[{"delta":{"reasoning_content":"再想一想"}}]}""",
            """{"choices":[{"delta":{"content":"1+1"}}]}""",
            """{"choices":[{"delta":{"content":"=2"},"finish_reason":"stop"}]}""",
        )

        val events = client().streamChat(settings(), promptRequest()).toList()

        assertEquals(listOf("先想一想", "再想一想"), reasoningTexts(events))
        assertEquals(listOf("1+1", "=2"), contentTexts(events))
        val finished = events.filterIsInstance<StreamEvent.Finished>().single()
        assertEquals("stop", finished.finishReason)
        assertTrue(events.none { it is StreamEvent.Failed })

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/v1/chat/completions", recorded.path)
        assertEquals("Bearer sk-test-key", recorded.getHeader("Authorization"))
        assertEquals("text/event-stream", recorded.getHeader("Accept"))
        assertTrue(recorded.getHeader("Content-Type")!!.startsWith("application/json"))

        val rawBody = recorded.body.readUtf8()
        val body = json.parseToJsonElement(rawBody).jsonObject
        assertEquals("test-model", body["model"]!!.jsonPrimitive.content)
        assertEquals(true, body["stream"]!!.jsonPrimitive.content.toBoolean())
        val messages = body["messages"]!!.jsonArray
        assertEquals(4, messages.size)
        assertEquals("system", messages[0].jsonObject["role"]!!.jsonPrimitive.content)
        assertEquals("你是学习教练。", messages[0].jsonObject["content"]!!.jsonPrimitive.content)
        assertEquals("user", messages[1].jsonObject["role"]!!.jsonPrimitive.content)
        assertEquals("你好", messages[1].jsonObject["content"]!!.jsonPrimitive.content)
        assertEquals("assistant", messages[2].jsonObject["role"]!!.jsonPrimitive.content)
        assertEquals("继续", messages[3].jsonObject["content"]!!.jsonPrimitive.content)
        assertNull("默认不发送 thinking 参数", body["thinking"])
        // API Key 只应出现在请求头，不能出现在请求体
        assertFalse("API key must not leak into the body", rawBody.contains("sk-test-key"))
    }

    @Test
    fun `disableThinking sends glm thinking disabled without changing other fields`() = runBlocking {
        enqueueSse("""{"choices":[{"delta":{"content":"思维已关"},"finish_reason":"stop"}]}""")

        val request = promptRequest().copy(disableThinking = true)
        val events = client().streamChat(settings(model = "glm-4.5-flash"), request).toList()

        assertEquals(listOf("思维已关"), contentTexts(events))
        val recorded = server.takeRequest()
        val rawBody = recorded.body.readUtf8()
        val body = json.parseToJsonElement(rawBody).jsonObject
        assertEquals("glm-4.5-flash", body["model"]!!.jsonPrimitive.content)
        assertEquals(true, body["stream"]!!.jsonPrimitive.content.toBoolean())
        val thinking = body["thinking"]!!.jsonObject
        assertEquals("disabled", thinking["type"]!!.jsonPrimitive.content)
        val messages = body["messages"]!!.jsonArray
        assertEquals(4, messages.size)
        assertFalse(rawBody.contains("sk-test-key"))
    }

    @Test
    fun `blank api key omits authorization header for keyless local services`() = runBlocking {
        enqueueSse("""{"choices":[{"delta":{"content":"本地模型"},"finish_reason":"stop"}]}""")

        val events = client().streamChat(settings(apiKey = "   "), promptRequest()).toList()

        assertEquals(listOf("本地模型"), contentTexts(events))
        val recorded = server.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
    }

    @Test
    fun `non-streaming json response is accepted as fallback`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"id":"x","choices":[{"message":{"role":"assistant","content":"非流式回答"},"finish_reason":"stop"}],"usage":{"total_tokens":5}}"""),
        )

        val events = client().streamChat(settings(), promptRequest()).toList()

        assertEquals(listOf("非流式回答"), contentTexts(events))
        assertEquals("stop", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
        assertTrue(events.none { it is StreamEvent.Failed })
    }

    @Test
    fun `error payload inside a 200 stream is surfaced as failed`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "text/event-stream")
                .setBody("data: {\"error\":{\"message\":\"quota exhausted\",\"type\":\"insufficient_quota\"}}\n\n"),
        )

        val events = client().streamChat(settings(), promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("quota exhausted"))
        assertTrue(failed.error.message.startsWith("模型服务返回错误："))
        assertTrue(events.none { it is StreamEvent.Finished })
    }

    @Test
    fun `empty 200 response yields empty response error`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(""))

        val events = client().streamChat(settings(), promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("空响应"))
        assertTrue(events.none { it is StreamEvent.Finished })
    }

    // -----------------------------------------------------------------------
    // HTTP 错误
    // -----------------------------------------------------------------------

    @Test
    fun `http 401 maps to chinese invalid key error and keeps server summary`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"error":{"message":"Authentication Fails, Your api key is invalid","type":"authentication_error"}}"""),
        )

        val events = client().streamChat(settings(), promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("API Key 无效或未授权（HTTP 401）"))
        assertTrue(failed.error.message.contains("Authentication Fails"))
        assertEquals(401, failed.error.httpStatus)
        assertFalse(failed.error.message.contains("sk-test-key", ignoreCase = true))
        assertTrue(events.none { it is StreamEvent.Finished })
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `http 429 maps to rate limit quota error`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(429)
                .setBody("""{"error":{"message":"Rate limit reached for model","code":"rate_limit_exceeded"}}"""),
        )

        val events = client().streamChat(settings(), promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("请求过于频繁或额度不足（HTTP 429）"))
        assertTrue(failed.error.message.contains("Rate limit reached for model"))
        assertEquals(429, failed.error.httpStatus)
    }

    @Test
    fun `http 401 from a preset provider also maps correctly`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":{"message":"invalid key"}}"""))
        val presetSettings = ModelSettings(
            provider = ProviderPreset.DEEPSEEK,
            baseUrl = baseUrl(),
            model = "deepseek-chat",
            apiKey = "sk-test-key",
        )

        val events = client().streamChat(presetSettings, promptRequest()).toList()

        assertTrue(events.filterIsInstance<StreamEvent.Failed>().single().error.message.contains("HTTP 401"))
    }

    @Test
    fun `http 500 502 503 map to service error`() = runBlocking {
        for (status in listOf(500, 502, 503)) {
            server.enqueue(MockResponse().setResponseCode(status).setBody("upstream unavailable"))
            val events = client().streamChat(settings(), promptRequest()).toList()
            val failed = events.filterIsInstance<StreamEvent.Failed>().single()
            assertTrue("status=$status", failed.error.message.contains("模型服务暂时异常（HTTP $status）"))
            assertTrue(failed.error.message.contains("upstream unavailable"))
            assertEquals(status, failed.error.httpStatus)
        }
    }

    @Test
    fun `http 404 maps to endpoint or model error`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(404).setBody("""{"error":{"message":"Model not found"}}"""))

        val events = client().streamChat(settings(), promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("接口地址或模型不存在（HTTP 404）"))
        assertTrue(failed.error.message.contains("Model not found"))
    }

    // -----------------------------------------------------------------------
    // 超时 / 取消
    // -----------------------------------------------------------------------

    @Test
    fun `read timeout during streaming yields chinese timeout error`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "text/event-stream")
                .setBody("data: {\"choices\":[{\"delta\":{\"content\":\"慢\"}}]}\n\n")
                .setBodyDelay(2, TimeUnit.SECONDS),
        )

        val events = client(readTimeoutMs = 250).streamChat(settings(), promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue("message=${failed.error.message}", failed.error.message.contains("请求超时"))
        assertTrue(events.none { it is StreamEvent.Finished })
    }

    @Test
    fun `cancelling collection cancels the http call promptly`() = runBlocking {
        val chunk = "data: {\"choices\":[{\"delta\":{\"content\":\"x\"}}]}\n\n"
        val body = buildString { repeat(200) { append(chunk) } }
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "text/event-stream")
                .setBody(body)
                .throttleBody(24, 40, TimeUnit.MILLISECONDS),
        )

        val firstContent = CompletableDeferred<Unit>()
        val job = launch(Dispatchers.Default) {
            client(readTimeoutMs = 10_000).streamChat(settings(), promptRequest()).collect { event ->
                if (event is StreamEvent.Content && !firstContent.isCompleted) {
                    firstContent.complete(Unit)
                }
            }
        }

        withTimeout(5_000) { firstContent.await() }
        assertNotNull(server.takeRequest(3, TimeUnit.SECONDS))

        val startedAt = System.nanoTime()
        withTimeout(4_000) { job.cancelAndJoin() }
        val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000

        assertTrue(job.isCancelled)
        assertTrue("取消应在较短时间内结束（实际 ${elapsedMs}ms）", elapsedMs < 2_000)
    }

    @Test
    fun `connection refused yields chinese network error`() = runBlocking {
        val deadServer = MockWebServer()
        deadServer.start()
        val deadUrl = deadServer.url("/v1").toString().trimEnd('/')
        deadServer.shutdown()
        val deadSettings = ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = deadUrl,
            model = "test-model",
            apiKey = "",
        )

        val events = client().streamChat(deadSettings, promptRequest()).toList()

        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(
            "message=${failed.error.message}",
            failed.error.message.contains("无法连接到模型服务") || failed.error.message.contains("网络错误") || failed.error.message.contains("无法解析"),
        )
    }

    @Test
    fun `invalid base url fails without throwing`() = runBlocking {
        val bad = ModelSettings(provider = ProviderPreset.CUSTOM, baseUrl = "://bad", model = "m", apiKey = "")
        val events = client().streamChat(bad, promptRequest()).toList()
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("Base URL 格式不正确"))
        assertEquals(0, server.requestCount)
    }

    // -----------------------------------------------------------------------
    // 测试连接 GET {base}/models
    // -----------------------------------------------------------------------

    @Test
    fun `test connection success returns model count and names`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"object":"list","data":[{"id":"deepseek-chat"},{"id":"deepseek-reasoner"},{"id":"deepseek-coder"}]}"""),
        )

        val result = client().testConnection(baseUrl(), "sk-test-key")

        assertTrue(result.success)
        assertEquals(200, result.httpStatus)
        assertEquals(3, result.modelCount)
        assertEquals(listOf("deepseek-chat", "deepseek-reasoner", "deepseek-coder"), result.modelNames)
        assertEquals("连接成功", result.message)

        val recorded = server.takeRequest()
        assertEquals("GET", recorded.method)
        assertEquals("/v1/models", recorded.path)
        assertEquals("Bearer sk-test-key", recorded.getHeader("Authorization"))
        assertEquals("application/json", recorded.getHeader("Accept"))
    }

    @Test
    fun `test connection without api key does not send authorization header`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"data":[{"id":"local-model"}]}"""))

        val result = client().testConnection(baseUrl(), "   ")

        assertTrue(result.success)
        assertEquals(1, result.modelCount)
        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `test connection failure returns http status and chinese message without key`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"error":{"message":"Invalid API key provided","code":"invalid_api_key"}}"""),
        )

        val result = client().testConnection(baseUrl(), "sk-secret-key")

        assertFalse(result.success)
        assertEquals(401, result.httpStatus)
        assertTrue(result.message.contains("API Key 无效或未授权（HTTP 401）"))
        assertTrue(result.message.contains("Invalid API key provided"))
        assertFalse(result.message.contains("sk-secret-key"))
    }

    @Test
    fun `test connection invalid base url short-circuits without network`() = runBlocking {
        val result = client().testConnection("ftp://example.com/v1", "sk")
        assertFalse(result.success)
        assertNull(result.httpStatus)
        assertTrue(result.message.contains("Base URL"))
        assertEquals(0, server.requestCount)

        val blank = client().testConnection("   ", "sk")
        assertFalse(blank.success)
        assertTrue(blank.message.contains("请输入 Base URL"))
    }

    @Test
    fun `test connection with non-standard body reports success without models`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"ok":true}"""))

        val result = client().testConnection(baseUrl(), "sk")

        assertTrue(result.success)
        assertEquals(0, result.modelCount)
        assertTrue(result.modelNames.isEmpty())
        assertTrue(result.message.contains("未返回可识别的模型列表"))
    }

    @Test
    fun `test connection timeout returns chinese timeout message`() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))

        val result = client(testTimeoutMs = 300).testConnection(baseUrl(), "sk")

        assertFalse(result.success)
        assertNull(result.httpStatus)
        assertTrue("message=${result.message}", result.message.contains("请求超时"))
    }

    @Test
    fun `base url with trailing slash or endpoint suffix still hits models endpoint`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"data":[{"id":"m"}]}"""))

        val result = client().testConnection("${baseUrl()}/", "sk")

        assertTrue(result.success)
        assertEquals("/v1/models", server.takeRequest().path)
    }

    @Test
    fun `stream request accepts base url with pasted chat completions suffix`() = runBlocking {
        enqueueSse("""{"choices":[{"delta":{"content":"ok"},"finish_reason":"stop"}]}""")
        val withSuffix = settings().copy(baseUrl = "${baseUrl()}/chat/completions")

        val events = client().streamChat(withSuffix, promptRequest()).toList()

        assertEquals(listOf("ok"), contentTexts(events))
        assertEquals("/v1/chat/completions", server.takeRequest().path)
    }

    // -----------------------------------------------------------------------
    // 理阶 Pro：独立 Pro 凭证注入（不读取/不修改 ModelSettings.apiKey）
    // -----------------------------------------------------------------------

    @Test
    fun `pro managed base url uses injected pro token for chat and models`() = runBlocking {
        val proBase = server.url("/functions/v1/pro-llm/v1").toString().trimEnd('/')
        val http = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
        val proClient = OpenAiClient(
            httpClient = http,
            ioDispatcher = Dispatchers.IO,
            testTimeoutMs = 2_000,
            proTokenProvider = { baseUrl -> if (baseUrl == proBase) "ljpro_injected_token" else null },
        )
        val proSettings = ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = proBase,
            model = "deepseek-v4-pro",
            apiKey = "",
        )
        enqueueSse("""{"choices":[{"delta":{"content":"Pro 回复"},"finish_reason":"stop"}]}""")
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"data":[{"id":"deepseek-v4-pro"}]}"""))

        val events = proClient.streamChat(proSettings, promptRequest()).toList()
        assertEquals(listOf("Pro 回复"), contentTexts(events))
        val chatRequest = server.takeRequest()
        assertEquals("POST", chatRequest.method)
        assertEquals("/functions/v1/pro-llm/v1/chat/completions", chatRequest.path)
        assertEquals("Bearer ljpro_injected_token", chatRequest.getHeader("Authorization"))
        val rawBody = chatRequest.body.readUtf8()
        assertEquals("deepseek-v4-pro", json.parseToJsonElement(rawBody).jsonObject["model"]!!.jsonPrimitive.content)
        assertFalse("Pro token must not leak into the request body", rawBody.contains("ljpro_injected_token"))

        val testResult = proClient.testConnection(proBase, "")
        assertTrue(testResult.success)
        val modelsRequest = server.takeRequest()
        assertEquals("/functions/v1/pro-llm/v1/models", modelsRequest.path)
        assertEquals("Bearer ljpro_injected_token", modelsRequest.getHeader("Authorization"))
    }

    @Test
    fun `pro token provider is never consulted for non-managed base urls`() = runBlocking {
        enqueueSse("""{"choices":[{"delta":{"content":"普通"},"finish_reason":"stop"}]}""")
        val http = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
        var providerCalls = 0
        val byokClient = OpenAiClient(
            httpClient = http,
            ioDispatcher = Dispatchers.IO,
            testTimeoutMs = 2_000,
            proTokenProvider = {
                providerCalls++
                "ljpro_should_not_be_used"
            },
        )

        val events = byokClient.streamChat(settings(apiKey = "sk-byok"), promptRequest()).toList()
        assertEquals(listOf("普通"), contentTexts(events))
        assertEquals("Bearer sk-byok", server.takeRequest().getHeader("Authorization"))
        assertEquals(0, providerCalls)
    }
}
