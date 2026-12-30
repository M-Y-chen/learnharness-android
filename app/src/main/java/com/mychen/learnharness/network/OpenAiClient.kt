package com.mychen.learnharness.network

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.BaseUrl
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.prompt.PromptRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * OpenAI 兼容的模型客户端：
 *  - POST {base}/chat/completions，stream=true，逐行解析 SSE（含 reasoning_content、[DONE]、流内错误、非流式回退）；
 *  - 错误统一映射为中文 [ApiError]（保留 HTTP 状态与服务端摘要）；
 *  - 取消时立即 call.cancel()，阻塞读不会泄漏；
 *  - 不打印日志，不记录 API Key；请求头只在 key 非空时携带 Authorization: Bearer。
 *  - 理阶 Pro 的 Base URL 使用独立 Pro 凭证（由 [proTokenProvider] 提供，仅对匹配的托管地址返回）；
 *    凭证不进入 ModelSettings.apiKey，也不会发送到其他 Base URL。
 */
class OpenAiClient(
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val testTimeoutMs: Long = DEFAULT_TEST_TIMEOUT_MS,
    private val proTokenProvider: (baseUrl: String) -> String? = { null },
) : ChatService {

    override fun streamChat(settings: ModelSettings, request: PromptRequest): Flow<StreamEvent> = flow {
        val normalized = settings.normalized()
        val call: Call = try {
            val builder = Request.Builder()
                .url(BaseUrl.chatEndpoint(normalized.baseUrl))
                .post(buildChatBody(normalized.model, request).toRequestBody(JSON_MEDIA_TYPE))
                .header("Accept", "text/event-stream")
            val authToken = authTokenFor(normalized.baseUrl, normalized.apiKey)
            if (authToken.isNotBlank()) {
                builder.header("Authorization", "Bearer $authToken")
            }
            httpClient.newCall(builder.build())
        } catch (_: IllegalArgumentException) {
            emit(StreamEvent.Failed(ApiErrors.invalidBaseUrl()))
            return@flow
        }

        try {
            withCancellableCall(call) {
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        val bodyText = runCatching { response.body?.string() }.getOrNull()
                        emit(StreamEvent.Failed(ApiErrors.fromHttp(response.code, bodyText)))
                    } else {
                        val source = response.body?.source()
                        if (source == null) {
                            emit(StreamEvent.Failed(ApiErrors.emptyResponse()))
                        } else {
                            val decoder = StreamChunkDecoder()
                            var terminal = false
                            while (!terminal) {
                                val line = source.readUtf8Line() ?: break
                                for (event in decoder.feed(line)) {
                                    emit(event)
                                    if (event is StreamEvent.Finished || event is StreamEvent.Failed) {
                                        terminal = true
                                        break
                                    }
                                }
                            }
                            if (!terminal) {
                                for (event in decoder.finish()) emit(event)
                            }
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            call.cancel()
            throw e
        } catch (e: IOException) {
            // 被取消导致的 IOException 按取消处理；否则映射为中文网络错误。
            currentCoroutineContext().ensureActive()
            emit(StreamEvent.Failed(ApiErrors.fromThrowable(e)))
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            emit(StreamEvent.Failed(ApiErrors.fromThrowable(e)))
        }
    }.flowOn(ioDispatcher)

    override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
        withContext(ioDispatcher) {
            val normalized = BaseUrl.normalize(baseUrl)
            if (normalized == null) {
                return@withContext ConnectionTestResult(
                    success = false,
                    message = BaseUrl.validate(baseUrl) ?: "Base URL 格式不正确",
                )
            }
            val key = authTokenFor(normalized, apiKey)
            val requestBuilder = Request.Builder()
                .url(BaseUrl.modelsEndpoint(normalized))
                .get()
                .header("Accept", "application/json")
            if (key.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer $key")
            }

            val client = httpClient.newBuilder()
                .connectTimeout(minOf(testTimeoutMs, 10_000L), TimeUnit.MILLISECONDS)
                .readTimeout(testTimeoutMs, TimeUnit.MILLISECONDS)
                .writeTimeout(minOf(testTimeoutMs, 10_000L), TimeUnit.MILLISECONDS)
                .callTimeout(testTimeoutMs, TimeUnit.MILLISECONDS)
                .build()
            val call = client.newCall(requestBuilder.build())
            try {
                withCancellableCall(call) {
                    call.execute().use { response ->
                        val body = runCatching { response.body?.string() }.getOrNull()
                        if (!response.isSuccessful) {
                            val error = ApiErrors.fromHttp(response.code, body)
                            ConnectionTestResult(
                                success = false,
                                httpStatus = response.code,
                                message = error.message,
                            )
                        } else {
                            val names = ModelsListParser.parse(body.orEmpty())
                            if (names.isEmpty()) {
                                ConnectionTestResult(
                                    success = true,
                                    httpStatus = response.code,
                                    modelCount = 0,
                                    modelNames = emptyList(),
                                    message = "连接成功，但服务未返回可识别的模型列表（请确认 /models 接口兼容 OpenAI）。",
                                )
                            } else {
                                ConnectionTestResult(
                                    success = true,
                                    httpStatus = response.code,
                                    modelCount = names.size,
                                    modelNames = names,
                                    message = "连接成功",
                                )
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                call.cancel()
                throw e
            } catch (e: IOException) {
                currentCoroutineContext().ensureActive()
                val error = ApiErrors.fromThrowable(e)
                ConnectionTestResult(success = false, httpStatus = null, message = error.message)
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                ConnectionTestResult(success = false, message = ApiErrors.fromThrowable(e).message)
            }
        }

    private fun buildChatBody(model: String, request: PromptRequest): String {
        val messages = buildJsonArray {
            add(
                buildJsonObject {
                    put("role", "system")
                    put("content", request.systemPrompt)
                },
            )
            for (turn in request.messages) {
                add(
                    buildJsonObject {
                        put("role", turn.role)
                        put("content", turn.content)
                    },
                )
            }
        }
        return buildJsonObject {
            put("model", model)
            put("stream", true)
            if (request.disableThinking) {
                // 智谱 GLM-4.5-Flash 默认开启思考模式；发现卡生成显式关闭，避免长时间无正文。
                put("thinking", buildJsonObject { put("type", "disabled") })
            }
            put("messages", messages)
        }.toString()
    }

    /**
     * 理阶 Pro 托管地址：使用独立 Pro 凭证；其他地址只使用用户配置的 apiKey。
     * proTokenProvider 由 AppContainer 注入，并在内部校验 Base URL 与构建配置中的发布者地址一致。
     */
    private fun authTokenFor(baseUrl: String, apiKey: String): String {
        if (ProTier.isProBaseUrl(baseUrl)) {
            val proToken = runCatching { proTokenProvider(baseUrl) }.getOrNull()?.trim()
            if (!proToken.isNullOrBlank()) return proToken
        }
        return ModelSettings.normalizeApiKey(apiKey)
    }

    companion object {
        const val DEFAULT_TEST_TIMEOUT_MS = 15_000L
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}
