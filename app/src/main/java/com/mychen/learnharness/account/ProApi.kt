package com.mychen.learnharness.account

import com.mychen.learnharness.domain.ProTier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Pro 账号接口抽象（测试可注入假实现）。 */
interface ProService {
    suspend fun status(accessToken: String): ApiOutcome<ProStatus>
    suspend fun redeem(accessToken: String, code: String): ApiOutcome<ProStatus>
    suspend fun issueToken(accessToken: String): ApiOutcome<ProStatus>
}

/**
 * 理阶 Pro 账号接口客户端（`pro-account` Edge Function）。
 * 只使用 Supabase anon key + 用户 access token；不携带 service_role/上游 Key；不打印请求/响应体。
 * 401 标记 authExpired，由 [ProAuth.withAccessToken]（AccountManager.authed）自动刷新并重试一次。
 */
class ProApi(
    private val config: SupabaseConfig,
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ProService {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
        isLenient = true
    }

    override suspend fun status(accessToken: String): ApiOutcome<ProStatus> =
        request(method = "GET", accessToken = accessToken, body = null)

    override suspend fun redeem(accessToken: String, code: String): ApiOutcome<ProStatus> =
        request(
            method = "POST",
            accessToken = accessToken,
            body = buildJsonObject {
                put("action", "redeem")
                put("code", code.trim())
            },
        )

    override suspend fun issueToken(accessToken: String): ApiOutcome<ProStatus> =
        request(
            method = "POST",
            accessToken = accessToken,
            body = buildJsonObject { put("action", "issue_token") },
        )

    private suspend fun request(method: String, accessToken: String, body: JsonObject?): ApiOutcome<ProStatus> =
        withContext(ioDispatcher) {
            if (!config.isConfigured) {
                return@withContext ApiOutcome.Failure("账号服务未配置，无法使用理阶 Pro。")
            }
            val builder = Request.Builder()
                .url(ProTier.accountUrl(config.normalizedUrl))
                .header("apikey", config.anonKey)
                .header("Authorization", "Bearer $accessToken")
                .header("Accept", "application/json")
            if (body != null) {
                builder.header("Content-Type", "application/json; charset=utf-8")
                    .post(body.toString().toRequestBody(JSON_MEDIA))
            } else {
                builder.get()
            }
            try {
                httpClient.newCall(builder.build()).execute().use { response ->
                    val text = runCatching { response.body?.string() }.getOrNull()
                    if (response.isSuccessful) {
                        val parsed = runCatching { json.decodeFromString(ProStatus.serializer(), text.orEmpty()) }.getOrNull()
                        if (parsed == null) {
                            ApiOutcome.Failure(
                                message = "Pro 服务返回了无法解析的数据，请稍后重试。",
                                httpStatus = response.code,
                                retryable = true,
                            )
                        } else {
                            ApiOutcome.Success(parsed)
                        }
                    } else {
                        failureFrom(response.code, text)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                ApiOutcome.Failure(
                    message = "无法连接 Pro 服务，请检查网络后重试。" + (e.message?.takeIf { it.isNotBlank() }?.let { "（$it）" } ?: ""),
                    retryable = true,
                )
            } catch (e: Exception) {
                ApiOutcome.Failure(message = "Pro 请求失败：${e.message ?: "未知错误"}", retryable = true)
            }
        }

    private fun failureFrom(status: Int, body: String?): ApiOutcome.Failure {
        val obj = runCatching { json.parseToJsonElement(body.orEmpty()) as? JsonObject }.getOrNull()
        val error = obj?.get("error") as? JsonObject
        val message = (error?.get("message") as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim().orEmpty()
        val code = (error?.get("code") as? JsonPrimitive)?.takeIf { it.isString }?.content
        val fallback = when (status) {
            400 -> "Pro 请求参数有误，请检查兑换码后重试。"
            401 -> "Pro 功能需要先登录账号。"
            403 -> "理阶 Pro 尚未开通或已到期。"
            404 -> "Pro 服务接口不存在，请稍后重试。"
            429 -> "Pro 请求过于频繁或额度不足，请稍后重试。"
            in 500..599 -> "Pro 服务暂时不可用，请稍后重试。"
            else -> "Pro 请求失败（HTTP $status）。"
        }
        return ApiOutcome.Failure(
            message = message.ifBlank { fallback },
            httpStatus = status,
            authExpired = status == 401,
            retryable = status == 429 || status >= 500,
            code = code,
        )
    }

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}
