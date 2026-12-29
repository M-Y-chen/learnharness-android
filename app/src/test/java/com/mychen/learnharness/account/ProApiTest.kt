package com.mychen.learnharness.account

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

/** Pro 账号接口：请求形状、响应解析、401 可刷新标记与错误映射。 */
class ProApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: ProApi
    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val client = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build()
        api = ProApi(
            config = SupabaseConfig(url = server.url("/").toString().trimEnd('/'), anonKey = "anon-key"),
            httpClient = client,
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private val statusJson = """
        {
          "active": true,
          "plan": "pro_monthly",
          "planName": "理阶 Pro（月）",
          "priceCny": 29,
          "activeUntil": "2027-01-28T15:30:00+00:00",
          "activeUntilMs": 1800000000000,
          "periodStart": "2026-12-29T15:30:00+00:00",
          "periodStartMs": 1790000000000,
          "periodEnd": "2027-01-28T15:30:00+00:00",
          "periodEndMs": 1800000000000,
          "limits": {"inputTokens": 2000000, "outputTokens": 300000, "requests": 1500},
          "usage": {"inputTokens": 12345, "outputTokens": 678, "cachedTokens": 300, "requests": 7},
          "remaining": {"inputTokens": 1987655, "outputTokens": 299322, "requests": 1493},
          "hasToken": true
        }
    """.trimIndent()

    @Test
    fun `status sends jwt and anon key and parses pro usage`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(statusJson))
        val outcome = api.status("jwt-token")
        val status = (outcome as ApiOutcome.Success).value
        assertEquals(true, status.active)
        assertEquals("理阶 Pro（月）", status.planName)
        assertEquals(29.0, status.priceCny)
        assertEquals(2000000L, status.limits.inputTokens)
        assertEquals(12345L, status.usage.inputTokens)
        assertEquals(300L, status.usage.cachedTokens)
        assertEquals(7, status.usage.requests)
        assertEquals(1800000000000L, status.activeUntilMs)
        assertTrue(status.hasToken)

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/functions/v1/pro-account", request.path)
        assertEquals("anon-key", request.getHeader("apikey"))
        assertEquals("Bearer jwt-token", request.getHeader("Authorization"))
    }

    @Test
    fun `redeem posts action and code and returns issued token`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                statusJson.dropLast(1) + """, "issuedToken": "ljpro_issued", "message": "已开通理阶 Pro。" }""",
            ),
        )
        val outcome = api.redeem("jwt-token", "  ljpro-abcd  ")
        val status = (outcome as ApiOutcome.Success).value
        assertEquals("ljpro_issued", status.issuedToken)
        assertEquals("已开通理阶 Pro。", status.message)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/functions/v1/pro-account", request.path)
        val body = json.parseToJsonElement(request.body.readUtf8()) as kotlinx.serialization.json.JsonObject
        assertEquals("redeem", body["action"]!!.let { (it as kotlinx.serialization.json.JsonPrimitive).content })
        assertEquals("ljpro-abcd", body["code"]!!.let { (it as kotlinx.serialization.json.JsonPrimitive).content })
    }

    @Test
    fun `401 marks auth expired and preserves server message`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(401)
                .setBody("""{"error":{"message":"Pro 功能需要先登录账号。","type":"lijie_pro","code":"pro_login_required"}}"""),
        )
        val outcome = api.status("old-jwt")
        val failure = outcome as ApiOutcome.Failure
        assertTrue(failure.authExpired)
        assertEquals(401, failure.httpStatus)
        assertEquals("pro_login_required", failure.code)
        assertEquals("Pro 功能需要先登录账号。", failure.message)
    }

    @Test
    fun `403 and 429 are not auth expired and 429 is retryable`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(403)
                .setBody("""{"error":{"message":"理阶 Pro 尚未开通或已到期。","code":"pro_not_active"}}"""),
        )
        val forbidden = api.issueToken("jwt") as ApiOutcome.Failure
        assertFalse(forbidden.authExpired)
        assertEquals(403, forbidden.httpStatus)
        assertEquals("理阶 Pro 尚未开通或已到期。", forbidden.message)
        server.takeRequest()

        server.enqueue(
            MockResponse().setResponseCode(429)
                .setBody("""{"error":{"message":"Pro 请求过于频繁或额度不足，请稍后重试。","code":"pro_quota_exhausted"}}"""),
        )
        val limited = api.status("jwt") as ApiOutcome.Failure
        assertFalse(limited.authExpired)
        assertTrue(limited.retryable)
        assertEquals(429, limited.httpStatus)
        assertEquals("Pro 请求过于频繁或额度不足，请稍后重试。", limited.message)
    }

    @Test
    fun `unconfigured supabase fails without network call`() = runBlocking {
        val unconfigured = ProApi(SupabaseConfig(), ioDispatcher = Dispatchers.Unconfined)
        val outcome = unconfigured.status("jwt")
        assertTrue(outcome is ApiOutcome.Failure)
        assertTrue((outcome as ApiOutcome.Failure).message.contains("账号服务未配置"))
    }
}
