package com.mychen.learnharness.account

import com.mychen.learnharness.network.ApiErrors
import com.mychen.learnharness.network.NetworkJson
import com.mychen.learnharness.network.withCancellableCall
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/** Auth 操作结果（注册/登录/刷新）。 */
sealed interface AuthOutcome {
    data class Success(val session: AuthSession) : AuthOutcome

    /** 注册成功但项目仍开启 Confirm email（无 session）：不视为已登录。 */
    data class EmailConfirmationRequired(val email: String) : AuthOutcome

    data class Failure(
        val message: String,
        val code: String? = null,
        val authExpired: Boolean = false,
        val retryable: Boolean = false,
        val httpStatus: Int? = null,
    ) : AuthOutcome
}

/**
 * Supabase Auth + PostgREST 的原生 REST 客户端（不引入 Supabase SDK）。
 *
 * - 只用 Project URL + anon/publishable key；不接触 service_role/数据库密码；
 * - 认证请求带 `apikey`；已登录请求同时带 `apikey` 与 `Authorization: Bearer <access_token>`；
 * - 不打印请求/响应体、token、密码或 payload；错误信息不含密钥；
 * - 时间解析容错 `+00:00`（见 [SyncTime]）；Postgres jsonb 可能重排键（哈希用规范化 JSON）。
 */
class SupabaseHttp(
    private val config: SupabaseConfig,
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val clock: () -> Long = System::currentTimeMillis,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = true
    }
    private val jsonMedia = "application/json".toMediaType()

    private data class HttpResult(val code: Int, val body: String?, val error: String? = null)

    // -----------------------------------------------------------------------
    // Auth
    // -----------------------------------------------------------------------

    suspend fun signUp(email: String, password: String, displayName: String): AuthOutcome {
        val url = baseUrl()?.newBuilder()?.addPathSegments("auth/v1/signup")?.build()
            ?: return AuthOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val body = buildJsonObject {
            put("email", email)
            put("password", password)
            putJsonObject("data") { put("display_name", displayName) }
        }
        return authRequest(url, body.toString(), allowEmailConfirmation = true, email = email, fallbackUser = null)
    }

    suspend fun signIn(email: String, password: String): AuthOutcome {
        val url = baseUrl()?.newBuilder()?.addPathSegments("auth/v1/token")
            ?.addQueryParameter("grant_type", "password")?.build()
            ?: return AuthOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val body = buildJsonObject {
            put("email", email)
            put("password", password)
        }
        return authRequest(url, body.toString(), allowEmailConfirmation = false, email = email, fallbackUser = null)
    }

    suspend fun refresh(refreshToken: String): AuthOutcome {
        val url = baseUrl()?.newBuilder()?.addPathSegments("auth/v1/token")
            ?.addQueryParameter("grant_type", "refresh_token")?.build()
            ?: return AuthOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val body = buildJsonObject { put("refresh_token", refreshToken) }
        return authRequest(url, body.toString(), allowEmailConfirmation = false, email = null, fallbackUser = null)
    }

    private suspend fun authRequest(
        url: HttpUrl,
        body: String,
        allowEmailConfirmation: Boolean,
        email: String?,
        fallbackUser: AuthUser?,
    ): AuthOutcome {
        val request = Request.Builder()
            .url(url)
            .header("apikey", config.anonKey)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .post(body.toRequestBody(jsonMedia))
            .build()
        val result = execute(request)
        if (result.code in 200..299) {
            val root = parseObject(result.body)
            val access = root?.string("access_token")
            val refresh = root?.string("refresh_token")
            if (!access.isNullOrEmpty() && !refresh.isNullOrEmpty()) {
                val user = parseAuthUser(root["user"]) ?: fallbackUser
                    ?: return AuthOutcome.Failure("登录响应缺少用户信息，请稍后重试", retryable = true)
                return AuthOutcome.Success(
                    AuthSession(
                        accessToken = access,
                        refreshToken = refresh,
                        expiresAtMs = computeExpiryMs(root),
                        user = user,
                    ),
                )
            }
            val userElement = root?.get("user")
            if (allowEmailConfirmation && userElement != null && userElement !is JsonNull) {
                val parsedEmail = parseAuthUser(userElement)?.email?.takeIf { it.isNotBlank() } ?: email.orEmpty()
                return AuthOutcome.EmailConfirmationRequired(parsedEmail)
            }
            return authFailure(result.code, result.body, result.error)
        }
        return authFailure(result.code, result.body, result.error)
    }

    /** 退出登录：Bearer access token；204 视为成功。 */
    suspend fun signOut(accessToken: String): ApiOutcome<Unit> {
        val url = baseUrl()?.newBuilder()?.addPathSegments("auth/v1/logout")?.build()
            ?: return ApiOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val request = Request.Builder()
            .url(url)
            .header("apikey", config.anonKey)
            .header("Authorization", "Bearer $accessToken")
            .header("Content-Type", "application/json")
            .post("{}".toRequestBody(jsonMedia))
            .build()
        val result = execute(request)
        return if (result.code in 200..299) {
            ApiOutcome.Success(Unit)
        } else {
            restFailure(result.code, result.body, result.error)
        }
    }

    private fun computeExpiryMs(root: JsonObject): Long {
        val expiresAt = (root["expires_at"] as? JsonPrimitive)?.longOrNull
        if (expiresAt != null && expiresAt > 0L) return expiresAt * 1000L
        val expiresIn = (root["expires_in"] as? JsonPrimitive)?.longOrNull ?: 3600L
        return clock() + expiresIn.coerceAtLeast(60L) * 1000L
    }

    private fun authFailure(status: Int, body: String?, networkError: String?): AuthOutcome.Failure {
        if (status < 0) {
            return AuthOutcome.Failure(
                message = networkError ?: "网络不可用，请检查网络后重试",
                retryable = true,
            )
        }
        val root = parseObject(body)
        val code = root?.string("error_code") ?: root?.string("code") ?: root?.string("error")
        val serverMessage = root?.string("msg")
            ?: root?.string("message")
            ?: root?.string("error_description")
            ?: root?.string("error")
        val message = when (code) {
            "invalid_credentials" -> "邮箱或密码不正确"
            "user_already_exists", "email_exists" -> "该邮箱已注册，请直接登录或换一个邮箱"
            "email_not_confirmed" -> "账号尚未验证；请管理员在 Supabase 关闭 Confirm email 后重试，或查收验证邮件"
            "weak_password" -> "密码太短或太简单：至少 6 位（建议更长的字母+数字组合）；具体以项目密码策略为准"
            "email_address_invalid" -> "邮箱格式不正确"
            "signup_disabled" -> "当前项目未开放注册，请联系管理员"
            "over_request_rate_limit", "over_email_send_rate_limit" -> "操作过于频繁，请稍后再试"
            "invalid_grant", "refresh_token_not_found", "refresh_token_already_used" ->
                "登录已过期，请重新登录（本地数据保留）"
            "user_not_found" -> "账号不存在或已被删除"
            "validation_failed" -> "输入格式不正确：${serverMessage ?: "请检查邮箱与密码"}"
            else -> when {
                status == 429 -> "操作过于频繁，请稍后再试"
                status >= 500 -> "账号服务暂时不可用，请稍后重试"
                status == 400 || status == 422 -> "账号操作失败${serverMessage?.takeIf { it.isNotBlank() }?.let { "：$it" } ?: ""}"
                else -> "账号操作失败（HTTP $status）${serverMessage?.takeIf { it.isNotBlank() }?.let { "：$it" } ?: ""}"
            }
        }
        return AuthOutcome.Failure(
            message = message,
            code = code,
            authExpired = code in AUTH_EXPIRED_CODES,
            retryable = status == 429 || status >= 500,
            httpStatus = status,
        )
    }

    // -----------------------------------------------------------------------
    // profiles
    // -----------------------------------------------------------------------

    suspend fun fetchProfile(accessToken: String, uid: String): ApiOutcome<UserProfile?> {
        val url = baseUrl()?.newBuilder()
            ?.addPathSegments("rest/v1/profiles")
            ?.addQueryParameter("id", "eq.$uid")
            ?.addQueryParameter("select", "id,email,display_name,created_at,updated_at")
            ?.build()
            ?: return ApiOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val request = authedRequest(url, accessToken).get().build()
        val result = execute(request)
        if (result.code !in 200..299) return restFailure(result.code, result.body, result.error)
        val array = parseArray(result.body)
            ?: return ApiOutcome.Failure("账号服务返回了无法解析的数据，请稍后重试", retryable = true)
        val first = array.firstOrNull { it is JsonObject } as? JsonObject
        return ApiOutcome.Success(first?.let { parseProfile(it, uid) })
    }

    /**
     * 修改昵称：PATCH profiles（RLS 仅本人）；若 profile 缺失（历史数据），用 POST 补建（仅本人 id）。
     * 空数组/空响应时回退到本地已知值，不视为失败。
     */
    suspend fun updateDisplayName(
        accessToken: String,
        uid: String,
        email: String,
        displayName: String,
    ): ApiOutcome<UserProfile> {
        val url = baseUrl()?.newBuilder()
            ?.addPathSegments("rest/v1/profiles")
            ?.addQueryParameter("id", "eq.$uid")
            ?.build()
            ?: return ApiOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val patchBody = buildJsonObject { put("display_name", displayName) }.toString()
        val patch = authedRequest(url, accessToken)
            .header("Prefer", "return=representation")
            .patch(patchBody.toRequestBody(jsonMedia))
            .build()
        val patchResult = execute(patch)
        if (patchResult.code !in 200..299) return restFailure(patchResult.code, patchResult.body, patchResult.error)
        val patched = (parseArray(patchResult.body)?.firstOrNull { it is JsonObject } as? JsonObject)
        if (patched != null) return ApiOutcome.Success(parseProfile(patched, uid, email, displayName))

        // profile 缺失：POST 补建（RLS insert 仅允许 id = auth.uid()）。
        val insertUrl = baseUrl()?.newBuilder()?.addPathSegments("rest/v1/profiles")?.build()
            ?: return ApiOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val insertBody = buildJsonObject {
            put("id", uid)
            put("email", email)
            put("display_name", displayName)
        }.toString()
        val insert = authedRequest(insertUrl, accessToken)
            .header("Prefer", "return=representation")
            .post(insertBody.toRequestBody(jsonMedia))
            .build()
        val insertResult = execute(insert)
        if (insertResult.code !in 200..299) {
            // 若唯一约束冲突（已被并发创建），再尝试读取。
            if (insertResult.code == 409) {
                val refetched = fetchProfile(accessToken, uid)
                if (refetched is ApiOutcome.Success && refetched.value != null) {
                    return ApiOutcome.Success(refetched.value)
                }
            }
            return restFailure(insertResult.code, insertResult.body, insertResult.error)
        }
        val inserted = (parseArray(insertResult.body)?.firstOrNull { it is JsonObject } as? JsonObject)
        return ApiOutcome.Success(inserted?.let { parseProfile(it, uid, email, displayName) } ?: UserProfile(uid, email, displayName))
    }

    private fun parseProfile(obj: JsonObject, uid: String, email: String = "", displayName: String = ""): UserProfile {
        val id = obj.string("id")?.takeIf { it.isNotBlank() } ?: uid
        return UserProfile(
            id = id,
            email = obj.string("email")?.takeIf { it.isNotBlank() } ?: email,
            displayName = obj.string("display_name")?.trim()?.takeIf { it.isNotEmpty() } ?: displayName,
        )
    }

    // -----------------------------------------------------------------------
    // sync_records：拉取 / 推送 RPC
    // -----------------------------------------------------------------------

    /** 分页拉取全量 sync_records（limit=500，offset 递增直到某页 < 500 行）。 */
    suspend fun pullRecords(accessToken: String): ApiOutcome<List<RemoteRecord>> {
        val base = baseUrl() ?: return ApiOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val all = ArrayList<RemoteRecord>()
        var offset = 0
        var page = 0
        while (true) {
            if (page >= MAX_PAGES) {
                return ApiOutcome.Failure("云端数据较多，本次未能全部读取，请稍后重试", retryable = true)
            }
            val url = base.newBuilder()
                .addPathSegments("rest/v1/sync_records")
                .addQueryParameter("select", "collection,record_id,payload,deleted,client_updated_at,server_updated_at")
                .addQueryParameter("order", "collection.asc,record_id.asc")
                .addQueryParameter("limit", PAGE_SIZE.toString())
                .addQueryParameter("offset", offset.toString())
                .build()
            val request = authedRequest(url, accessToken).get().build()
            val result = execute(request)
            if (result.code !in 200..299) return restFailure(result.code, result.body, result.error)
            val array = parseArray(result.body)
                ?: return ApiOutcome.Failure("账号服务返回了无法解析的数据，请稍后重试", retryable = true)
            for (element in array) {
                parseRemoteRecord(element)?.let { all += it }
            }
            if (array.size < PAGE_SIZE) break
            offset += PAGE_SIZE
            page++
        }
        return ApiOutcome.Success(all)
    }

    /** 推送一批记录（调用方保证 ≤200 条；服务端硬上限 500）。返回本次输入键的当前行。 */
    suspend fun pushRecords(accessToken: String, records: List<PushRecord>): ApiOutcome<List<RemoteRecord>> {
        if (records.isEmpty()) return ApiOutcome.Success(emptyList())
        val url = baseUrl()?.newBuilder()?.addPathSegments("rest/v1/rpc/push_sync_records")?.build()
            ?: return ApiOutcome.Failure("账号服务地址配置无效，请检查 SUPABASE_URL 构建配置")
        val body = buildJsonObject {
            put("p_records", buildJsonArray {
                records.forEach { record ->
                    addJsonObject {
                        put("collection", record.collection)
                        put("record_id", record.recordId)
                        if (record.deleted) {
                            put("payload", JsonNull)
                        } else {
                            put("payload", record.payload ?: JsonNull)
                        }
                        put("deleted", record.deleted)
                        put("client_updated_at", clientUpdatedAt(record))
                    }
                }
            })
        }.toString()
        val request = authedRequest(url, accessToken)
            .post(body.toRequestBody(jsonMedia))
            .build()
        val result = execute(request)
        if (result.code !in 200..299) return restFailure(result.code, result.body, result.error)
        val array = parseArray(result.body)
            ?: return ApiOutcome.Failure("账号服务返回了无法解析的数据，请稍后重试", retryable = true)
        return ApiOutcome.Success(array.mapNotNull { parseRemoteRecord(it) })
    }

    /**
     * 推送时的 `client_updated_at`：`shared.review_*` 使用固定 3 位毫秒格式，
     * 与 payload.updatedAt（`ReviewTime.iso` / 桌面 `toISOString()`）字符串完全相等；
     * 其它集合保持既有 `Instant.toString()` 行为不变。
     */
    private fun clientUpdatedAt(record: PushRecord): String =
        when (record.collection) {
            SyncCollections.SHARED_REVIEW_ITEM, SyncCollections.SHARED_REVIEW_SETTINGS ->
                SyncTime.isoMillis(record.clientUpdatedAtMs)

            else -> SyncTime.iso(record.clientUpdatedAtMs)
        }

    private fun parseRemoteRecord(element: JsonElement): RemoteRecord? {
        val obj = element as? JsonObject ?: return null
        val collection = obj.string("collection")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val recordId = obj.string("record_id")?.takeIf { it.isNotEmpty() } ?: return null
        val deleted = (obj["deleted"] as? JsonPrimitive)?.let { primitive ->
            when {
                primitive.isString -> primitive.content.toBooleanStrictOrNull()
                else -> primitive.content.toBooleanStrictOrNull()
            }
        } ?: false
        val clientUpdatedAt = SyncTime.parseMillis(obj.string("client_updated_at")) ?: return null
        val payloadElement = obj["payload"]
        val payload = if (payloadElement == null || payloadElement is JsonNull) null else payloadElement
        return RemoteRecord(
            collection = collection,
            recordId = recordId,
            payload = payload,
            deleted = deleted,
            clientUpdatedAtMs = clientUpdatedAt,
        )
    }

    // -----------------------------------------------------------------------
    // 内部工具
    // -----------------------------------------------------------------------

    private fun baseUrl(): HttpUrl? = config.normalizedUrl.toHttpUrlOrNull()

    private fun authedRequest(url: HttpUrl, accessToken: String): Request.Builder = Request.Builder()
        .url(url)
        .header("apikey", config.anonKey)
        .header("Authorization", "Bearer $accessToken")
        .header("Accept", "application/json")

    private suspend fun execute(request: Request): HttpResult = withContext(ioDispatcher) {
        val call = httpClient.newCall(request)
        try {
            withCancellableCall(call) {
                call.execute().use { response ->
                    HttpResult(response.code, runCatching { response.body?.string() }.getOrNull())
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            HttpResult(-1, null, ApiErrors.fromThrowable(e).message)
        }
    }

    private fun restFailure(status: Int, body: String?, networkError: String?): ApiOutcome.Failure {
        if (status < 0) {
            return ApiOutcome.Failure(
                message = networkError ?: "网络不可用，请检查网络后重试",
                retryable = true,
            )
        }
        val serverMessage = ApiErrors.extractServerMessage(body).takeIf { it.isNotBlank() }
        val failure = when {
            status == 401 -> ApiOutcome.Failure("登录已过期，请重新登录（本地数据保留）", 401, authExpired = true)
            status == 403 -> ApiOutcome.Failure(
                "没有权限，或账号项目未正确初始化（是否已在 Supabase 执行 supabase/schema.sql？）",
                403,
                code = "forbidden",
            )
            status == 404 || status == 405 -> ApiOutcome.Failure(
                "账号服务未初始化：请在 Supabase 项目执行 supabase/schema.sql",
                status,
                code = "not_initialized",
            )
            status == 429 -> ApiOutcome.Failure("操作过于频繁，请稍后再试", 429, retryable = true)
            status in 500..599 -> ApiOutcome.Failure("账号服务暂时不可用，请稍后重试", status, retryable = true)
            status == 400 || status == 422 -> ApiOutcome.Failure(
                "同步请求被服务端拒绝${serverMessage?.let { "：$it" } ?: ""}",
                status,
                code = "bad_request",
            )
            else -> ApiOutcome.Failure(
                "账号服务请求失败（HTTP $status）${serverMessage?.let { "：$it" } ?: ""}",
                status,
            )
        }
        return failure
    }

    private fun parseObject(body: String?): JsonObject? =
        body?.let { runCatching { NetworkJson.parseToJsonElement(it) as? JsonObject }.getOrNull() }

    private fun parseArray(body: String?): JsonArray? =
        body?.let { runCatching { NetworkJson.parseToJsonElement(it) as? JsonArray }.getOrNull() }

    private fun parseAuthUser(element: JsonElement?): AuthUser? {
        val obj = element as? JsonObject ?: return null
        val id = obj.string("id")?.takeIf { it.isNotBlank() } ?: return null
        val metadata = obj["user_metadata"] as? JsonObject
        val displayName = metadata?.string("display_name")?.trim()?.takeIf { it.isNotEmpty() }
        return AuthUser(id = id, email = obj.string("email").orEmpty(), displayName = displayName)
    }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    companion object {
        const val PAGE_SIZE = 500
        const val MAX_PAGES = 200
        private val AUTH_EXPIRED_CODES = setOf(
            "invalid_grant",
            "refresh_token_not_found",
            "refresh_token_already_used",
        )

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()
    }
}
