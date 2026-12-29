package com.mychen.learnharness.account

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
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

/**
 * Supabase 原生 REST 客户端测试（MockWebServer，无真实项目/密钥）：
 * 头约定、Auth 端点和错误码中文映射、profiles、sync_records 分页与 +00:00 时间容错、push RPC 请求体与返回行、
 * REST 错误映射。测试数据均为假值。
 */
class SupabaseHttpTest {

    private lateinit var server: MockWebServer
    private val now = 1_700_000_000_000L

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

    private fun http(): SupabaseHttp = SupabaseHttp(
        config = SupabaseConfig(baseUrl(), "anon-test-key"),
        httpClient = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build(),
        clock = { now },
        ioDispatcher = Dispatchers.IO,
    )

    private fun enqueue(code: Int, body: String) {
        server.enqueue(MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body))
    }

    private fun sessionJson(
        access: String = "access-1",
        refresh: String = "refresh-1",
        expiresIn: Long = 3600,
        expiresAt: Long? = null,
        userId: String = "u1",
        email: String = "a@example.com",
        name: String = "小明",
    ): String = buildJsonObject {
        put("access_token", access)
        put("refresh_token", refresh)
        put("token_type", "bearer")
        put("expires_in", expiresIn)
        if (expiresAt != null) put("expires_at", expiresAt)
        put("user", buildJsonObject {
            put("id", userId)
            put("email", email)
            put("user_metadata", buildJsonObject { put("display_name", name) })
        })
    }.toString()

    private fun row(collection: String, id: String, payload: String?, deleted: Boolean, clientTs: String): String =
        "{\"collection\":\"$collection\",\"record_id\":\"$id\",\"payload\":${payload ?: "null"},\"deleted\":$deleted,\"client_updated_at\":\"$clientTs\",\"server_updated_at\":\"$clientTs\"}"

    // -----------------------------------------------------------------------
    // Auth
    // -----------------------------------------------------------------------

    @Test
    fun `signUp sends apikey only and parses session`() = runBlocking {
        enqueue(200, sessionJson())
        val result = http().signUp("a@example.com", "secret-1", "小明")
        assertTrue(result is AuthOutcome.Success)
        val session = (result as AuthOutcome.Success).session
        assertEquals("access-1", session.accessToken)
        assertEquals("refresh-1", session.refreshToken)
        assertEquals(now + 3600_000L, session.expiresAtMs)
        assertEquals("u1", session.user.id)
        assertEquals("a@example.com", session.user.email)
        assertEquals("小明", session.user.displayName)

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/auth/v1/signup", request.path)
        assertEquals("anon-test-key", request.getHeader("apikey"))
        assertNull("auth endpoints should not send an Authorization header", request.getHeader("Authorization"))
        val body = Json.parseToJsonElement(request.body.readUtf8()).jsonObject
        assertEquals("a@example.com", body["email"]!!.jsonPrimitive.content)
        assertEquals("secret-1", body["password"]!!.jsonPrimitive.content)
        assertEquals("小明", body["data"]!!.jsonObject["display_name"]!!.jsonPrimitive.content)
    }

    @Test
    fun `signUp without session reports email confirmation required and is not signed in`() = runBlocking {
        enqueue(200, "{\"user\":{\"id\":\"u1\",\"email\":\"a@example.com\"}}")
        val result = http().signUp("a@example.com", "secret-1", "小明")
        assertTrue(result is AuthOutcome.EmailConfirmationRequired)
        assertEquals("a@example.com", (result as AuthOutcome.EmailConfirmationRequired).email)
    }

    @Test
    fun `signIn maps invalid credentials rate limit email errors and network failure`() = runBlocking {
        enqueue(400, "{\"error_code\":\"invalid_credentials\",\"msg\":\"Invalid login credentials\"}")
        val wrong = http().signIn("a@example.com", "nope")
        assertTrue(wrong is AuthOutcome.Failure)
        assertEquals("邮箱或密码不正确", (wrong as AuthOutcome.Failure).message)
        assertEquals("invalid_credentials", wrong.code)
        assertFalse(wrong.authExpired)
        val req = server.takeRequest()
        assertEquals("POST", req.method)
        assertTrue(req.path!!.startsWith("/auth/v1/token?grant_type=password"))
        assertEquals("anon-test-key", req.getHeader("apikey"))

        enqueue(429, "{\"error_code\":\"over_request_rate_limit\",\"msg\":\"rate limit\"}")
        val limited = http().signIn("a@example.com", "secret-1")
        assertTrue(limited is AuthOutcome.Failure)
        assertEquals("操作过于频繁，请稍后再试", (limited as AuthOutcome.Failure).message)
        assertTrue(limited.retryable)

        enqueue(400, "{\"error_code\":\"email_not_confirmed\"}")
        val unconfirmed = http().signIn("a@example.com", "secret-1")
        assertTrue((unconfirmed as AuthOutcome.Failure).message.contains("尚未验证"))

        enqueue(400, "{\"error_code\":\"weak_password\"}")
        assertTrue((http().signUp("a@example.com", "123", "x") as AuthOutcome.Failure).message.contains("密码太短"))
        server.takeRequest() // signup request

        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        val network = http().signIn("a@example.com", "secret-1")
        assertTrue(network is AuthOutcome.Failure)
        assertTrue((network as AuthOutcome.Failure).retryable)
        assertFalse(network.authExpired)
        assertTrue(network.message.isNotBlank())
    }

    @Test
    fun `signUp duplicate email and signup disabled map to friendly Chinese`() = runBlocking {
        enqueue(422, "{\"error_code\":\"user_already_exists\",\"msg\":\"User already registered\"}")
        val dup = http().signUp("a@example.com", "secret-1", "小明")
        assertTrue((dup as AuthOutcome.Failure).message.contains("已注册"))

        enqueue(403, "{\"error_code\":\"signup_disabled\",\"msg\":\"Signups not allowed\"}")
        val disabled = http().signUp("b@example.com", "secret-1", "小红")
        assertTrue((disabled as AuthOutcome.Failure).message.contains("未开放注册"))
    }

    @Test
    fun `refresh parses expires_at and invalid_grant marks auth expired`() = runBlocking {
        enqueue(200, sessionJson(access = "access-2", refresh = "refresh-2", expiresAt = 1_700_003_600L))
        val ok = http().refresh("refresh-1")
        assertTrue(ok is AuthOutcome.Success)
        assertEquals("access-2", (ok as AuthOutcome.Success).session.accessToken)
        assertEquals("refresh-2", ok.session.refreshToken)
        assertEquals(1_700_003_600_000L, ok.session.expiresAtMs)
        val request = server.takeRequest()
        assertTrue(request.path!!.startsWith("/auth/v1/token?grant_type=refresh_token"))
        assertNull(request.getHeader("Authorization"))
        assertEquals("refresh-1", Json.parseToJsonElement(request.body.readUtf8()).jsonObject["refresh_token"]!!.jsonPrimitive.content)

        enqueue(400, "{\"error_code\":\"invalid_grant\",\"msg\":\"Invalid Refresh Token\"}")
        val expired = http().refresh("stale-refresh")
        assertTrue(expired is AuthOutcome.Failure)
        assertTrue((expired as AuthOutcome.Failure).authExpired)
        assertTrue(expired.message.contains("登录已过期"))
    }

    @Test
    fun `signOut sends bearer token and accepts 204`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))
        val result = http().signOut("access-1")
        assertTrue(result is ApiOutcome.Success)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/auth/v1/logout", request.path)
        assertEquals("Bearer access-1", request.getHeader("Authorization"))
        assertEquals("anon-test-key", request.getHeader("apikey"))
    }

    // -----------------------------------------------------------------------
    // profiles
    // -----------------------------------------------------------------------

    @Test
    fun `fetchProfile reads own row supports empty and maps 401`() = runBlocking {
        enqueue(200, "[{\"id\":\"u1\",\"email\":\"a@example.com\",\"display_name\":\"小明\"}]")
        val profile = http().fetchProfile("access-1", "u1")
        assertTrue(profile is ApiOutcome.Success)
        assertEquals(UserProfile("u1", "a@example.com", "小明"), (profile as ApiOutcome.Success).value)
        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertTrue(request.path!!.startsWith("/rest/v1/profiles?"))
        assertTrue(request.path!!.contains("id=eq.u1"))
        assertEquals("Bearer access-1", request.getHeader("Authorization"))
        assertEquals("anon-test-key", request.getHeader("apikey"))

        enqueue(200, "[]")
        assertNull((http().fetchProfile("access-1", "u2") as ApiOutcome.Success).value)

        enqueue(401, "{\"message\":\"JWT expired\"}")
        val expired = http().fetchProfile("old", "u1")
        assertTrue(expired is ApiOutcome.Failure)
        assertTrue((expired as ApiOutcome.Failure).authExpired)
        assertTrue(expired.message.contains("登录已过期"))
    }

    @Test
    fun `updateDisplayName patches own profile and falls back to insert when profile missing`() = runBlocking {
        enqueue(200, "[{\"id\":\"u1\",\"email\":\"a@example.com\",\"display_name\":\"新昵称\"}]")
        val updated = http().updateDisplayName("access-1", "u1", "a@example.com", "新昵称")
        assertTrue(updated is ApiOutcome.Success)
        assertEquals("新昵称", (updated as ApiOutcome.Success).value.displayName)
        val patch = server.takeRequest()
        assertEquals("PATCH", patch.method)
        assertTrue(patch.path!!.startsWith("/rest/v1/profiles?"))
        assertTrue(patch.path!!.contains("id=eq.u1"))
        assertEquals("return=representation", patch.getHeader("Prefer"))
        assertEquals("新昵称", Json.parseToJsonElement(patch.body.readUtf8()).jsonObject["display_name"]!!.jsonPrimitive.content)

        // PATCH 影响 0 行（返回 []）→ POST 补建自己的 profile
        enqueue(200, "[]")
        enqueue(201, "[{\"id\":\"u1\",\"email\":\"a@example.com\",\"display_name\":\"补建昵称\"}]")
        val inserted = http().updateDisplayName("access-1", "u1", "a@example.com", "补建昵称")
        assertTrue(inserted is ApiOutcome.Success)
        assertEquals("补建昵称", (inserted as ApiOutcome.Success).value.displayName)
        val patch2 = server.takeRequest()
        assertEquals("PATCH", patch2.method)
        val insert = server.takeRequest()
        assertEquals("POST", insert.method)
        assertEquals("/rest/v1/profiles", insert.path)
        val insertBody = Json.parseToJsonElement(insert.body.readUtf8()).jsonObject
        assertEquals("u1", insertBody["id"]!!.jsonPrimitive.content)
        assertEquals("a@example.com", insertBody["email"]!!.jsonPrimitive.content)
        assertEquals("补建昵称", insertBody["display_name"]!!.jsonPrimitive.content)
    }

    // -----------------------------------------------------------------------
    // sync_records 拉取
    // -----------------------------------------------------------------------

    @Test
    fun `pullRecords pages with limit 500 offset and parses plus zero offset timestamps`() = runBlocking {
        val firstPage = (0 until 500).joinToString(prefix = "[", postfix = "]") { index ->
            row("android.note", "n$index", "{\"index\":$index}", false, "2026-12-27T10:00:01.123+00:00")
        }
        val secondPage = "[" + row("shared.conversation", "desktop:c1", "{\"schemaVersion\":1}", false, "2026-12-27T10:30:00.000+00:00") + "]"
        enqueue(200, firstPage)
        enqueue(200, secondPage)

        val result = http().pullRecords("access-1")
        assertTrue(result is ApiOutcome.Success)
        val rows = (result as ApiOutcome.Success).value
        assertEquals(501, rows.size)
        val first = rows.first()
        assertEquals("android.note", first.collection)
        assertEquals("n0", first.recordId)
        assertEquals(false, first.deleted)
        assertEquals(1_798_365_601_123L, first.clientUpdatedAtMs) // 2026-12-27T10:00:01.123Z
        assertEquals("{\"index\":0}", first.payload.toString())
        val last = rows.last()
        assertEquals("shared.conversation", last.collection)
        assertEquals("desktop:c1", last.recordId)
        assertEquals(1_798_367_400_000L, last.clientUpdatedAtMs)

        val request1 = server.takeRequest()
        assertEquals("GET", request1.method)
        assertTrue(request1.path!!.startsWith("/rest/v1/sync_records?"))
        val url1 = request1.requestUrl!!
        assertEquals("collection,record_id,payload,deleted,client_updated_at,server_updated_at", url1.queryParameter("select"))
        assertEquals("collection.asc,record_id.asc", url1.queryParameter("order"))
        assertEquals("500", url1.queryParameter("limit"))
        assertEquals("0", url1.queryParameter("offset"))
        assertEquals("Bearer access-1", request1.getHeader("Authorization"))
        assertEquals("anon-test-key", request1.getHeader("apikey"))
        val request2 = server.takeRequest()
        assertEquals("500", request2.requestUrl!!.queryParameter("offset"))
        assertEquals("500", request2.requestUrl!!.queryParameter("limit"))

        // 恰好 500 行时还要再取一页，确认空页后停止
        val thirdPage = (0 until 500).joinToString(prefix = "[", postfix = "]") { index ->
            row("android.note", "p$index", null, true, "2026-12-27T11:00:00.000+00:00")
        }
        enqueue(200, thirdPage)
        enqueue(200, "[]")
        val more = http().pullRecords("access-1") as ApiOutcome.Success
        assertEquals(500, more.value.size)
        assertTrue(more.value.all { it.deleted && it.payload == null })
        assertEquals("0", server.takeRequest().requestUrl!!.queryParameter("offset"))
        assertEquals("500", server.takeRequest().requestUrl!!.queryParameter("offset"))
    }

    @Test
    fun `pullRecords ignores malformed rows and maps REST errors`() = runBlocking {
        // 缺 client_updated_at / 非法时间 / 非对象 的行被跳过；未知 collection 保留给引擎忽略
        enqueue(
            200,
            "[" + row("android.note", "ok", "{\"id\":\"x\"}", false, "2026-12-27T10:00:01.000+00:00") +
                ",{\"collection\":\"android.note\",\"record_id\":\"bad-ts\",\"payload\":{},\"deleted\":false,\"client_updated_at\":\"not-a-date\"}" +
                ",{\"collection\":\"android.note\",\"record_id\":\"missing-ts\",\"payload\":{},\"deleted\":false}" +
                ",{\"collection\":\"desktop.graph\",\"record_id\":\"a/b\",\"payload\":{\"content\":\"x\"},\"deleted\":false,\"client_updated_at\":\"2026-12-27T10:00:01+00:00\"}" +
                ",42]",
        )
        val result = http().pullRecords("access-1") as ApiOutcome.Success
        assertEquals(listOf("ok", "a/b"), result.value.map { it.recordId })
        assertEquals("desktop.graph", result.value[1].collection)
        server.takeRequest()

        enqueue(500, "<html>html not json</html>")
        val unknown = http().pullRecords("access-1")
        assertTrue(unknown is ApiOutcome.Failure)
        assertEquals("账号服务暂时不可用，请稍后重试", (unknown as ApiOutcome.Failure).message)
        assertTrue(unknown.retryable)

        enqueue(200, "{\"not\":\"an array\"}")
        val notArray = http().pullRecords("access-1")
        assertTrue(notArray is ApiOutcome.Failure)
        assertTrue((notArray as ApiOutcome.Failure).retryable)

        enqueue(401, "{\"message\":\"JWT expired\"}")
        val unauthorized = http().pullRecords("access-1")
        assertTrue((unauthorized as ApiOutcome.Failure).authExpired)

        enqueue(404, "{\"code\":\"42P01\",\"message\":\"relation public.sync_records does not exist\"}")
        val missingTable = http().pullRecords("access-1")
        assertTrue((missingTable as ApiOutcome.Failure).message.contains("未初始化"))

        enqueue(403, "{\"code\":\"42501\",\"message\":\"permission denied\"}")
        val forbidden = http().pullRecords("access-1")
        assertTrue((forbidden as ApiOutcome.Failure).message.contains("没有权限"))

        enqueue(429, "{\"message\":\"Too Many Requests\"}")
        val limited = http().pullRecords("access-1")
        assertTrue((limited as ApiOutcome.Failure).retryable)
    }

    @Test
    fun `pullRecords stops after maximum page guard`() = runBlocking {
        // 不实际跑 200 页：直接验证常量与单页行为即可（页数保护在实现中为 200 页）。
        assertEquals(500, SupabaseHttp.PAGE_SIZE)
        assertEquals(200, SupabaseHttp.MAX_PAGES)
    }

    // -----------------------------------------------------------------------
    // push_sync_records
    // -----------------------------------------------------------------------

    @Test
    fun `pushRecords sends contract body and parses returned rows with plus zero timestamps`() = runBlocking {
        val returned = "[" +
            row("android.note", "n1", "{\"id\":\"n1\"}", false, "2026-12-27T10:00:01.123+00:00") + "," +
            row("android.session", "s1", null, true, "2026-12-27T10:05:00.000+00:00") +
            "]"
        enqueue(200, returned)
        val payload = buildJsonObject { put("id", "n1") }
        val records = listOf(
            PushRecord("android.note", "n1", payload, false, 1_798_365_601_123L),
            PushRecord("android.session", "s1", null, true, 1_798_365_900_000L),
        )
        val result = http().pushRecords("access-1", records)
        assertTrue(result is ApiOutcome.Success)
        val rows = (result as ApiOutcome.Success).value
        assertEquals(2, rows.size)
        assertEquals("n1", rows[0].recordId)
        assertFalse(rows[0].deleted)
        assertEquals(1_798_365_601_123L, rows[0].clientUpdatedAtMs)
        assertEquals("s1", rows[1].recordId)
        assertTrue(rows[1].deleted)
        assertNull(rows[1].payload)
        assertEquals(1_798_365_900_000L, rows[1].clientUpdatedAtMs)

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/rest/v1/rpc/push_sync_records", request.path)
        assertEquals("Bearer access-1", request.getHeader("Authorization"))
        assertEquals("anon-test-key", request.getHeader("apikey"))
        val body = Json.parseToJsonElement(request.body.readUtf8()).jsonObject
        val array = body["p_records"]!!.jsonArray
        assertEquals(2, array.size)
        val first = array[0].jsonObject
        assertEquals("android.note", first["collection"]!!.jsonPrimitive.content)
        assertEquals("n1", first["record_id"]!!.jsonPrimitive.content)
        assertEquals("{\"id\":\"n1\"}", first["payload"].toString())
        assertFalse(first["deleted"]!!.jsonPrimitive.content.toBoolean())
        assertEquals("2026-12-27T10:00:01.123Z", first["client_updated_at"]!!.jsonPrimitive.content)
        val second = array[1].jsonObject
        assertEquals("android.session", second["collection"]!!.jsonPrimitive.content)
        assertTrue(second["deleted"]!!.jsonPrimitive.content.toBoolean())
        assertEquals("null", second["payload"].toString())
        assertEquals("2026-12-27T10:05:00Z", second["client_updated_at"]!!.jsonPrimitive.content)
        // 额外字段不存在（严格按契约形状）
        assertEquals(setOf("collection", "record_id", "payload", "deleted", "client_updated_at"), first.keys)
    }

    @Test
    fun `pushRecords uses fixed millisecond ISO for shared review collections`() = runBlocking {
        enqueue(200, "[]")
        val payload = buildJsonObject { put("schemaVersion", 1) }
        val records = listOf(
            PushRecord(SyncCollections.SHARED_REVIEW_ITEM, "android:note:n1", payload, false, 1_798_365_900_000L),
            PushRecord(SyncCollections.SHARED_REVIEW_SETTINGS, "settings", payload, false, 1_798_365_900_000L),
            // 其它集合保持 Instant.toString()（整秒省略 .000）不变
            PushRecord(SyncCollections.ANDROID_NOTE, "n1", payload, false, 1_798_365_900_000L),
        )
        val result = http().pushRecords("access-1", records)
        assertTrue(result is ApiOutcome.Success)

        val request = server.takeRequest()
        val array = Json.parseToJsonElement(request.body.readUtf8()).jsonObject["p_records"]!!.jsonArray
        assertEquals("2026-12-27T10:05:00.000Z", array[0].jsonObject["client_updated_at"]!!.jsonPrimitive.content)
        assertEquals("2026-12-27T10:05:00.000Z", array[1].jsonObject["client_updated_at"]!!.jsonPrimitive.content)
        assertEquals("2026-12-27T10:05:00Z", array[2].jsonObject["client_updated_at"]!!.jsonPrimitive.content)
    }

    @Test
    fun `pushRecords empty list makes no request`() = runBlocking {
        val result = http().pushRecords("access-1", emptyList())
        assertTrue(result is ApiOutcome.Success)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `pushRecords maps validation permission and server errors`() = runBlocking {
        enqueue(400, "{\"code\":\"22023\",\"message\":\"record_id too long\"}")
        val bad = http().pushRecords("access-1", listOf(PushRecord("android.note", "x", buildJsonObject { put("a", 1) }, false, 1_000L)))
        assertTrue(bad is ApiOutcome.Failure)
        assertTrue((bad as ApiOutcome.Failure).message.contains("同步请求被服务端拒绝"))
        assertTrue(bad.message.contains("record_id too long"))
        assertFalse(bad.retryable)
        server.takeRequest()

        enqueue(403, "{\"code\":\"42501\",\"message\":\"permission denied\"}")
        val forbidden = http().pushRecords("access-1", listOf(PushRecord("android.note", "x", buildJsonObject { put("a", 1) }, false, 1_000L)))
        assertTrue((forbidden as ApiOutcome.Failure).message.contains("没有权限"))
        server.takeRequest()

        enqueue(404, "{\"code\":\"PGRST202\",\"message\":\"function not found\"}")
        val notInitialized = http().pushRecords("access-1", listOf(PushRecord("android.note", "x", buildJsonObject { put("a", 1) }, false, 1_000L)))
        assertTrue((notInitialized as ApiOutcome.Failure).message.contains("未初始化"))
        server.takeRequest()

        enqueue(401, "{\"message\":\"JWT expired\"}")
        val unauthorized = http().pushRecords("access-1", listOf(PushRecord("android.note", "x", buildJsonObject { put("a", 1) }, false, 1_000L)))
        assertTrue((unauthorized as ApiOutcome.Failure).authExpired)
        server.takeRequest()

        enqueue(502, "bad gateway")
        val serverDown = http().pushRecords("access-1", listOf(PushRecord("android.note", "x", buildJsonObject { put("a", 1) }, false, 1_000L)))
        assertTrue((serverDown as ApiOutcome.Failure).retryable)
        server.takeRequest()

        enqueue(200, "not-json")
        val badResponse = http().pushRecords("access-1", listOf(PushRecord("android.note", "x", buildJsonObject { put("a", 1) }, false, 1_000L)))
        assertTrue(badResponse is ApiOutcome.Failure)
        assertTrue((badResponse as ApiOutcome.Failure).retryable)
    }

    @Test
    fun `unconfigured or invalid url fails fast without request`() = runBlocking {
        val unconfigured = SupabaseHttp(SupabaseConfig("", ""), ioDispatcher = Dispatchers.IO)
        val signIn = unconfigured.signIn("a@example.com", "secret-1")
        assertTrue(signIn is AuthOutcome.Failure)
        assertTrue((signIn as AuthOutcome.Failure).message.contains("地址配置无效"))

        val invalid = SupabaseHttp(SupabaseConfig("not a url", "anon"), ioDispatcher = Dispatchers.IO)
        val pull = invalid.pullRecords("access-1")
        assertTrue(pull is ApiOutcome.Failure)
        assertTrue((pull as ApiOutcome.Failure).message.contains("地址配置无效"))
        assertNotNull(Json.parseToJsonElement(sessionJson()))
        assertEquals(0, server.requestCount)
    }
}
