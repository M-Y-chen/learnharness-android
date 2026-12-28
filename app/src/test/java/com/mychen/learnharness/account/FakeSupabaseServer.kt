package com.mychen.learnharness.account

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicInteger

/**
 * 内存版 Supabase（MockWebServer Dispatcher）：实现 Auth（signup/password/refresh/logout）、profiles（GET/PATCH/POST + 基本 RLS）
 * 与 sync_records（分页拉取、push RPC 的 LWW 与「返回输入键当前行」）。时间一律以 PostgREST 风格的 `+00:00` 输出，
 * 用于验证安卓客户端的容错解析。仅测试使用，不联网、不含真实凭据。
 */
class FakeSupabaseServer {
    data class User(
        val id: String,
        val email: String,
        val password: String,
        var displayName: String,
    )

    data class RemoteRow(
        val collection: String,
        val recordId: String,
        val payload: JsonElement?,
        val deleted: Boolean,
        val clientUpdatedAtMs: Long,
        val serverUpdatedAtMs: Long,
    )

    private val lock = Any()
    val users = LinkedHashMap<String, User>() // email -> user
    val usersById = LinkedHashMap<String, User>()
    val profiles = LinkedHashMap<String, String>() // uid -> display_name
    val rows = LinkedHashMap<String, LinkedHashMap<Pair<String, String>, RemoteRow>>()
    val accessTokens = LinkedHashMap<String, String>() // token -> uid
    val refreshTokens = LinkedHashMap<String, String>() // token -> uid
    private val counter = AtomicInteger(0)

    @Volatile
    var emailConfirmRequired: Boolean = false

    @Volatile
    var refreshDisabled: Boolean = false

    @Volatile
    var refreshCalls: Int = 0

    private lateinit var server: MockWebServer

    fun start(): MockWebServer {
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = synchronized(lock) { handle(request) }
        }
        server.start()
        return server
    }

    fun shutdown() {
        server.shutdown()
    }

    fun baseUrl(): String = server.url("/").toString().trimEnd('/')

    fun server(): MockWebServer = server

    // ---- 测试辅助 ----

    fun addUser(email: String, password: String, displayName: String): User = synchronized(lock) {
        require(!users.containsKey(email))
        val user = User("uid-${counter.incrementAndGet()}", email, password, displayName)
        users[email] = user
        usersById[user.id] = user
        profiles[user.id] = displayName
        rows[user.id] = LinkedHashMap()
        user
    }

    fun userById(uid: String): User? = synchronized(lock) { usersById[uid] }

    fun rowsFor(uid: String): Map<Pair<String, String>, RemoteRow> = synchronized(lock) { rows[uid].orEmpty().toMap() }

    fun row(uid: String, collection: String, recordId: String): RemoteRow? =
        synchronized(lock) { rows[uid]?.get(collection to recordId) }

    /** 模拟 access token 过期/失效（refresh token 仍有效）。 */
    fun invalidateAccessTokens(uid: String) = synchronized(lock) {
        accessTokens.entries.removeAll { it.value == uid }
    }

    /** 模拟 refresh token 失效（需要重新登录）。 */
    fun revokeRefreshTokens(uid: String) = synchronized(lock) {
        refreshTokens.entries.removeAll { it.value == uid }
        refreshDisabled = true
    }

    fun enableRefresh() = synchronized(lock) { refreshDisabled = false }

    /** 直接写入服务端行（模拟其他设备/服务端数据），按 LWW 覆盖。 */
    fun seedRow(uid: String, collection: String, recordId: String, payload: JsonElement?, deleted: Boolean, ts: Long) = synchronized(lock) {
        val map = rows.getOrPut(uid) { LinkedHashMap() }
        map[collection to recordId] = RemoteRow(collection, recordId, if (deleted) null else payload, deleted, ts, ts)
    }

    fun column(uid: String, collection: String, recordId: String): JsonElement? = row(uid, collection, recordId)?.payload

    // ---- HTTP 处理 ----

    private fun handle(request: RecordedRequest): MockResponse {
        val url = request.requestUrl ?: return error(400, "bad request")
        val path = url.encodedPath
        val method = request.method.orEmpty()
        val body = runCatching { request.body.readUtf8() }.getOrDefault("")
        return when {
            path == "/auth/v1/signup" && method == "POST" -> handleSignup(body)
            path == "/auth/v1/token" && method == "POST" -> handleToken(request, url.queryParameter("grant_type"), body)
            path == "/auth/v1/logout" && method == "POST" -> handleLogout(request)
            path.startsWith("/rest/v1/profiles") -> handleProfiles(request, method, url.queryParameter("id"), body)
            path == "/rest/v1/sync_records" && method == "GET" -> handlePull(request, url.queryParameter("offset"), url.queryParameter("limit"))
            path == "/rest/v1/rpc/push_sync_records" && method == "POST" -> handlePush(request, body)
            else -> error(404, "not found: $method $path")
        }
    }

    private fun handleSignup(body: String): MockResponse {
        val obj = parseObject(body) ?: return error(400, "invalid body")
        val email = obj.str("email") ?: return error(400, "missing email")
        val password = obj.str("password") ?: return error(400, "missing password")
        val name = (obj["data"] as? JsonObject)?.str("display_name")?.trim().orEmpty()
        if (users.containsKey(email)) {
            return authError(422, "user_already_exists", "User already registered")
        }
        val user = addUser(email, password, name.ifEmpty { email.substringBefore('@') })
        if (emailConfirmRequired) {
            return json(200, buildJsonObject {
                put("user", buildJsonObject {
                    put("id", user.id)
                    put("email", user.email)
                })
            }.toString())
        }
        return sessionResponse(user)
    }

    private fun handleToken(request: RecordedRequest, grantType: String?, body: String): MockResponse {
        val obj = parseObject(body) ?: return error(400, "invalid body")
        return when (grantType) {
            "password" -> {
                val email = obj.str("email").orEmpty()
                val password = obj.str("password").orEmpty()
                val user = users[email]
                if (user == null || user.password != password) {
                    authError(400, "invalid_credentials", "Invalid login credentials")
                } else {
                    sessionResponse(user)
                }
            }

            "refresh_token" -> {
                refreshCalls++
                val token = obj.str("refresh_token").orEmpty()
                val uid = refreshTokens[token]
                if (refreshDisabled || uid == null) {
                    authError(400, "invalid_grant", "Invalid Refresh Token")
                } else {
                    val user = usersById[uid] ?: return authError(400, "invalid_grant", "User not found")
                    refreshTokens.remove(token)
                    sessionResponse(user)
                }
            }

            else -> authError(400, "unsupported_grant_type", "Unsupported grant type")
        }
    }

    private fun handleLogout(request: RecordedRequest): MockResponse {
        val token = bearer(request) ?: return authError(401, "bad_jwt", "Invalid token")
        accessTokens.remove(token)
        return MockResponse().setResponseCode(204)
    }

    private fun handleProfiles(request: RecordedRequest, method: String, idQuery: String?, body: String): MockResponse {
        val uid = authenticatedUid(request) ?: return restError(401, "JWT expired")
        val targetId = idQuery?.removePrefix("eq.")
        return when (method) {
            "GET" -> {
                if (targetId == null || targetId != uid) return json(200, "[]")
                val user = usersById[uid]
                val name = profiles[uid].orEmpty()
                json(200, buildJsonArray {
                    add(buildJsonObject {
                        put("id", uid)
                        put("email", user?.email.orEmpty())
                        put("display_name", name)
                        put("created_at", formatTs(1_700_000_000_000L))
                        put("updated_at", formatTs(1_700_000_000_000L))
                    })
                }.toString())
            }

            "PATCH" -> {
                val obj = parseObject(body) ?: return error(400, "invalid body")
                if (targetId != uid) return json(200, "[]") // RLS: 0 rows
                val name = obj.str("display_name")
                if (name != null) {
                    profiles[uid] = name
                    usersById[uid]?.displayName = name
                }
                val user = usersById[uid]
                json(200, buildJsonArray {
                    add(buildJsonObject {
                        put("id", uid)
                        put("email", user?.email.orEmpty())
                        put("display_name", profiles[uid].orEmpty())
                    })
                }.toString())
            }

            "POST" -> {
                val obj = parseObject(body) ?: return error(400, "invalid body")
                val id = obj.str("id")
                if (id != uid) return restError(403, "new row violates row-level security policy")
                if (profiles.containsKey(uid) && profiles[uid] != null) {
                    // 允许覆盖补建（真实环境可能 409；两种都算补建失败/并发）
                }
                profiles[uid] = obj.str("display_name") ?: profiles[uid].orEmpty()
                val user = usersById[uid]
                json(201, buildJsonArray {
                    add(buildJsonObject {
                        put("id", uid)
                        put("email", user?.email.orEmpty())
                        put("display_name", profiles[uid].orEmpty())
                    })
                }.toString())
            }

            else -> error(405, "method not allowed")
        }
    }

    private fun handlePull(request: RecordedRequest, offsetText: String?, limitText: String?): MockResponse {
        val uid = authenticatedUid(request) ?: return restError(401, "JWT expired")
        val offset = offsetText?.toIntOrNull() ?: 0
        val limit = limitText?.toIntOrNull() ?: 500
        val all = rows[uid].orEmpty().values.sortedWith(compareBy({ it.collection }, { it.recordId }))
        val page = all.drop(offset).take(limit)
        return json(200, buildJsonArray { page.forEach { add(rowJson(it)) } }.toString())
    }

    private fun handlePush(request: RecordedRequest, body: String): MockResponse {
        val uid = authenticatedUid(request) ?: return restError(401, "JWT expired")
        val obj = parseObject(body) ?: return restError(400, "invalid body")
        val array = obj["p_records"] as? JsonArray ?: return restError(400, "p_records must be an array")
        if (array.size > 500) return restError(400, "too many records")
        val map = rows.getOrPut(uid) { LinkedHashMap() }
        val returned = ArrayList<RemoteRow>()
        for (element in array) {
            val item = element as? JsonObject ?: return restError(400, "invalid record")
            val collection = item.str("collection")?.trim().orEmpty()
            val recordId = item.str("record_id").orEmpty()
            if (collection.isEmpty() || recordId.trim().isEmpty()) return restError(400, "collection/record_id invalid")
            val deleted = (item["deleted"] as? JsonPrimitive)?.content?.toBooleanStrictOrNull() ?: false
            val tsText = item.str("client_updated_at") ?: return restError(400, "missing client_updated_at")
            val ts = SyncTime.parseMillis(tsText) ?: return restError(400, "invalid client_updated_at")
            val payloadElement = item["payload"]
            val payload = if (payloadElement == null || payloadElement is JsonNull) null else payloadElement
            if (!deleted && payload == null) return restError(400, "payload required")
            val key = collection to recordId
            val existing = map[key]
            val accepted = existing == null || ts >= existing.clientUpdatedAtMs
            if (accepted) {
                map[key] = RemoteRow(
                    collection = collection,
                    recordId = recordId,
                    payload = if (deleted) null else payload,
                    deleted = deleted,
                    clientUpdatedAtMs = ts,
                    serverUpdatedAtMs = ts,
                )
            }
            returned += map[key]!!
        }
        return json(200, buildJsonArray { returned.forEach { add(rowJson(it)) } }.toString())
    }

    private fun rowJson(row: RemoteRow): JsonObject = buildJsonObject {
        put("collection", row.collection)
        put("record_id", row.recordId)
        if (row.deleted || row.payload == null) put("payload", JsonNull) else put("payload", row.payload)
        put("deleted", row.deleted)
        put("client_updated_at", formatTs(row.clientUpdatedAtMs))
        put("server_updated_at", formatTs(row.serverUpdatedAtMs))
    }

    private fun sessionResponse(user: User): MockResponse {
        val access = "access-${counter.incrementAndGet()}"
        val refresh = "refresh-${counter.incrementAndGet()}"
        accessTokens[access] = user.id
        refreshTokens[refresh] = user.id
        return json(200, buildJsonObject {
            put("access_token", access)
            put("refresh_token", refresh)
            put("token_type", "bearer")
            put("expires_in", 3600)
            put("user", buildJsonObject {
                put("id", user.id)
                put("email", user.email)
                putJsonObject("user_metadata") { put("display_name", user.displayName) }
            })
        }.toString())
    }

    private fun authenticatedUid(request: RecordedRequest): String? {
        val token = bearer(request) ?: return null
        return accessTokens[token]
    }

    private fun bearer(request: RecordedRequest): String? {
        val header = request.getHeader("Authorization") ?: return null
        if (!header.startsWith("Bearer ")) return null
        return header.removePrefix("Bearer ").trim().takeIf { it.isNotEmpty() }
    }

    private fun parseObject(text: String): JsonObject? =
        runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()

    private fun JsonObject.str(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    private fun json(code: Int, body: String): MockResponse =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    private fun error(code: Int, message: String): MockResponse =
        json(code, buildJsonObject { put("message", message) }.toString())

    private fun restError(code: Int, message: String): MockResponse =
        json(code, buildJsonObject { put("code", "42000"); put("message", message) }.toString())

    private fun authError(code: Int, errorCode: String, message: String): MockResponse =
        json(code, buildJsonObject { put("error_code", errorCode); put("msg", message) }.toString())

    private fun formatTs(ms: Long): String = TS_FORMAT.format(Instant.ofEpochMilli(ms))

    companion object {
        private val TS_FORMAT: DateTimeFormatter = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx")
            .withZone(ZoneOffset.UTC)
    }
}
