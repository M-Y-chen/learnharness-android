package com.mychen.learnharness.voice

import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.network.NetworkJson
import com.mychen.learnharness.network.withCancellableCall
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import javax.net.ssl.SSLException

/** 理阶 Pro 语音识别抽象（发布者代理；测试可注入假实现）。 */
interface ProAsrService {
    /**
     * 以 Pro 凭证调用发布者代理 ASR：`POST {SUPABASE_URL}/functions/v1/pro-llm/v1/tools/asr`。
     * multipart 字段 `file`（16k 单声道 PCM16 WAV，单次 ≤60 秒）；不重试、不流式；不接触发布者上游 Key。
     */
    suspend fun transcribe(proToken: String, wav: ByteArray, fileName: String = "voice.wav"): AsrResult
}

/** 未配置/测试替身：明确中文错误，不发起网络请求。 */
class NoOpProAsrService : ProAsrService {
    override suspend fun transcribe(proToken: String, wav: ByteArray, fileName: String): AsrResult =
        AsrResult.Failure(AsrError(ProAsrErrors.unavailable()))
}

/** 理阶 Pro 语音专属错误映射（中文；不沿用 DeepSeek 直连的 Key/余额文案；优先展示服务端中文 message）。 */
object ProAsrErrors {
    fun fromHttp(status: Int, body: String?): AsrError {
        val serverMessage = extractServerMessage(body)
        val fallback = when (status) {
            400 -> "Pro 语音请求无效，请重新录音后再试。"
            401 -> "理阶 Pro 语音凭证无效或已过期（HTTP 401），请重新登录并重新启用高级教师后重试。"
            403 -> "理阶 Pro 尚未开通或已到期（HTTP 403），请到「设置 → 高级教师」检查。"
            404 -> "理阶 Pro 语音服务不存在（HTTP 404），请稍后再试。"
            408 -> "理阶 Pro 语音服务处理超时（HTTP 408），请稍后重试。"
            413 -> "录音过长或文件过大（HTTP 413）；Pro 语音单次最长 60 秒，请缩短录音后重试。"
            429 -> "理阶 Pro 语音额度已用完或请求过于频繁（HTTP 429），请稍后重试或到「设置 → 高级教师」查看额度。"
            503 -> "理阶 Pro 语音服务暂时繁忙（HTTP 503），请稍后重试。"
            in 500..599 -> "理阶 Pro 语音服务暂时异常（HTTP $status），请稍后重试。"
            else -> "理阶 Pro 语音识别失败（HTTP $status），请稍后重试。"
        }
        return AsrError(
            message = serverMessage.ifBlank { fallback },
            httpStatus = status,
            serverMessage = serverMessage.ifBlank { null },
        )
    }

    fun fromThrowable(t: Throwable): AsrError = when (t) {
        is SocketTimeoutException, is TimeoutException ->
            AsrError("理阶 Pro 语音识别等待超时（60 秒内未完成），请检查网络后重试。")

        is InterruptedIOException ->
            if (t.message?.contains("timeout", ignoreCase = true) == true) {
                AsrError("理阶 Pro 语音识别等待超时（60 秒内未完成），请检查网络后重试。")
            } else {
                AsrError("理阶 Pro 语音识别网络错误：${t.message?.takeIf { it.isNotBlank() } ?: "连接中断"}，请检查网络后重试。")
            }

        is UnknownHostException -> AsrError("无法解析理阶 Pro 语音服务地址，请检查网络后重试。")
        is ConnectException -> AsrError("无法连接到理阶 Pro 语音服务，请检查网络后重试。")
        is SSLException -> AsrError("安全连接（TLS）失败，请检查网络后重试。")
        is IOException -> AsrError("理阶 Pro 语音识别网络错误：${t.message?.takeIf { it.isNotBlank() } ?: "连接中断"}，请检查网络后重试。")
        else -> AsrError("理阶 Pro 语音识别失败：${t.message?.takeIf { it.isNotBlank() } ?: "未知错误"}")
    }

    fun missingToken(): String = "未找到理阶 Pro 语音凭证，请到「设置 → 高级教师」重新启用高级教师后重试。"
    fun invalidEndpoint(): String = "理阶 Pro 语音服务未配置，请稍后重试或联系发布者。"
    fun tooLong(): String = "理阶 Pro 语音单次最长 60 秒，请缩短录音后重试。"
    fun unparseable(): String = "理阶 Pro 语音服务返回了无法解析的数据，请稍后重试。"
    fun emptyText(): String = "没有识别到语音内容，请靠近麦克风再试一次。"
    fun unavailable(): String = "理阶 Pro 语音服务不可用，请稍后重试。"
    fun unexpectedType(): String = "理阶 Pro 语音服务返回错误：未知错误"

    /** 解析 `{"error":{"message":"..."}}`（兼容 error 为字符串、顶层 message）。 */
    internal fun extractServerMessage(body: String?): String {
        val raw = body?.trim().orEmpty()
        if (raw.isEmpty()) return ""
        val root = runCatching { NetworkJson.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return ""
        val error = root["error"]
        val message = when (error) {
            is JsonObject -> (error["message"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            is JsonPrimitive -> if (error.isString) error.content else null
            else -> null
        } ?: (root["message"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        return message?.trim().orEmpty()
    }
}

/**
 * 理阶 Pro 语音客户端（发布者代理）：
 * - 只使用本构建 Supabase 配置的 Pro 地址（[ProTier.asrUrl]）；不发送到 DeepSeek 直连地址；
 * - 只携带 Pro 凭证 `Authorization: Bearer <ljpro token>`，不携带用户自备 Key，不接触发布者上游 Key；
 * - 不打印/不记录 token 或音频；取消时立即 call.cancel()；不自动重试。
 */
class ProAsrClient(
    private val supabaseUrl: String = "",
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : ProAsrService {

    override suspend fun transcribe(proToken: String, wav: ByteArray, fileName: String): AsrResult =
        withContext(ioDispatcher) {
            val token = proToken.trim()
            if (token.isEmpty()) return@withContext AsrResult.Failure(AsrError(ProAsrErrors.missingToken()))
            when (val inspection = WavEncoder.inspect(wav)) {
                is WavEncoder.Inspection.Invalid ->
                    return@withContext AsrResult.Failure(AsrError(inspection.reason))

                is WavEncoder.Inspection.Valid ->
                    if (inspection.durationMs > WavEncoder.PRO_MAX_DURATION_MS) {
                        return@withContext AsrResult.Failure(AsrError(ProAsrErrors.tooLong()))
                    }
            }
            val endpoint: HttpUrl = endpointUrl()
                ?: return@withContext AsrResult.Failure(AsrError(ProAsrErrors.invalidEndpoint()))
            val safeFileName = fileName.substringAfterLast('/').substringAfterLast('\\')
                .ifBlank { "voice.wav" }.take(64)

            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", safeFileName, wav.toRequestBody(WAV_MEDIA_TYPE))
                .build()
            val request = Request.Builder()
                .url(endpoint)
                .post(multipart)
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()

            val client = httpClient.newBuilder()
                .connectTimeout(minOf(timeoutMs, 10_000L), TimeUnit.MILLISECONDS)
                .writeTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .callTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .retryOnConnectionFailure(false)
                .build()
            val call = client.newCall(request)
            try {
                withCancellableCall(call) {
                    call.execute().use { response ->
                        val body = runCatching { response.body?.string() }.getOrNull()
                        if (!response.isSuccessful) {
                            AsrResult.Failure(ProAsrErrors.fromHttp(response.code, body))
                        } else {
                            parseSuccess(body)
                        }
                    }
                }
            } catch (e: CancellationException) {
                call.cancel()
                throw e
            } catch (e: IOException) {
                currentCoroutineContext().ensureActive()
                AsrResult.Failure(ProAsrErrors.fromThrowable(e))
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                AsrResult.Failure(ProAsrErrors.fromThrowable(e))
            }
        }

    private fun endpointUrl(): HttpUrl? {
        val base = supabaseUrl.trim().trimEnd('/')
        if (base.isEmpty()) return null
        return ProTier.asrUrl(base).toHttpUrlOrNull()
    }

    private fun parseSuccess(body: String?): AsrResult {
        val raw = body?.trim().orEmpty()
        val root: JsonObject = runCatching { NetworkJson.parseToJsonElement(raw).jsonObject }.getOrNull()
            ?: return AsrResult.Failure(AsrError(ProAsrErrors.unparseable()))
        val errorElement = root["error"]
        if (errorElement != null && errorElement !is JsonNull) {
            val message = ProAsrErrors.extractServerMessage(raw)
            return AsrResult.Failure(
                AsrError(
                    message = if (message.isBlank()) ProAsrErrors.unexpectedType() else message,
                    serverMessage = message.ifBlank { null },
                ),
            )
        }
        val text = (root["text"] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim().orEmpty()
        if (text.isEmpty()) return AsrResult.Failure(AsrError(ProAsrErrors.emptyText()))
        val duration = (root["duration_ms"] as? JsonPrimitive)?.let { primitive ->
            if (primitive.isString) primitive.content.toLongOrNull() else primitive.content.toDoubleOrNull()?.toLong()
        }
        return AsrResult.Success(text = text, durationMs = duration)
    }

    companion object {
        /** 后端真实上游超时 45 秒，客户端总超时留余量（连接/写入/读取/callTimeout 均为该值，连接上限 10 秒）。 */
        const val DEFAULT_TIMEOUT_MS = 60_000L
        private val WAV_MEDIA_TYPE = "audio/wav".toMediaType()

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()
    }
}
