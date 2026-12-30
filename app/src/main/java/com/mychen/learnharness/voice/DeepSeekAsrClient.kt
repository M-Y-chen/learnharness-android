package com.mychen.learnharness.voice

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.network.ApiErrors
import com.mychen.learnharness.network.NetworkJson
import com.mychen.learnharness.network.withCancellableCall
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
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

/** 面向用户的 ASR 错误（中文；保留 HTTP 状态与服务端摘要；绝不包含 Key 或音频）。 */
data class AsrError(
    val message: String,
    val httpStatus: Int? = null,
    val serverMessage: String? = null,
)

sealed interface AsrResult {
    data class Success(val text: String, val durationMs: Long? = null) : AsrResult
    data class Failure(val error: AsrError) : AsrResult
}

/** DeepSeek 云端语音识别抽象（便于 ViewModel 测试替换为假实现）。 */
interface AsrService {
    /**
     * 上传一段 WAV（16k mono PCM16，≤120s/8MiB）到 DeepSeek `/v1/tools/asr`，返回转写文本。
     * 不重试、不流式；输入校验失败时不会发起网络请求。
     */
    suspend fun transcribe(apiKey: String, wav: ByteArray, fileName: String = "voice.wav"): AsrResult
}

/** 测试/不可用场景的替身。 */
class NoOpAsrService : AsrService {
    override suspend fun transcribe(apiKey: String, wav: ByteArray, fileName: String): AsrResult =
        AsrResult.Failure(AsrError("语音识别服务不可用。"))
}

/** DeepSeek ASR 错误映射（中文）。 */
object AsrErrors {
    fun fromHttp(status: Int, body: String?): AsrError {
        val summary = ApiErrors.extractServerMessage(body)
        val prefix = when (status) {
            400 -> "音频无效或格式不受支持（HTTP 400），请重新录音后再试。"
            401, 403 -> "DeepSeek 语音识别 Key 无效或没有权限（HTTP $status），请到「设置 → 高级设置」检查语音识别 Key。"
            402 -> "DeepSeek 账户余额不足（HTTP 402），请充值后重试。"
            404 -> "语音识别接口不存在（HTTP 404），请检查语音服务地址后重试。"
            408 -> "DeepSeek 语音识别处理超时（HTTP 408），请稍后重试。"
            413 -> "录音文件过大或过长（HTTP 413），请缩短录音后重试。"
            429 -> "语音识别请求过于频繁（HTTP 429），请稍后重试。"
            503 -> "DeepSeek 语音服务暂时繁忙（HTTP 503），请稍后重试。"
            in 500..599 -> "DeepSeek 语音服务暂时异常（HTTP $status），请稍后重试。"
            else -> "语音识别失败（HTTP $status），请稍后重试。"
        }
        return AsrError(
            message = if (summary.isEmpty()) prefix else "$prefix 服务端信息：$summary",
            httpStatus = status,
            serverMessage = summary,
        )
    }

    fun fromThrowable(t: Throwable): AsrError = when (t) {
        is SocketTimeoutException, is TimeoutException ->
            AsrError("语音识别超时（30 秒内未完成），请检查网络后重试。")

        is InterruptedIOException ->
            if (t.message?.contains("timeout", ignoreCase = true) == true) {
                AsrError("语音识别超时（30 秒内未完成），请检查网络后重试。")
            } else {
                AsrError("语音识别网络错误：${t.message?.takeIf { it.isNotBlank() } ?: "连接中断"}，请检查网络后重试。")
            }

        is UnknownHostException ->
            AsrError("无法解析语音服务地址，请检查网络后重试。")

        is ConnectException ->
            AsrError("无法连接到语音服务，请检查网络后重试。")

        is SSLException ->
            AsrError("安全连接（TLS）失败，请检查网络后重试。")

        is IOException ->
            AsrError("语音识别网络错误：${t.message?.takeIf { it.isNotBlank() } ?: "连接中断"}，请检查网络后重试。")

        else ->
            AsrError("语音识别失败：${t.message?.takeIf { it.isNotBlank() } ?: "未知错误"}")
    }

    fun invalidEndpoint(): AsrError = AsrError("语音识别服务地址配置无效，请检查后重试。")
    fun missingKey(): AsrError = AsrError("未配置 DeepSeek 语音识别 Key，请到「设置」填写后重试。")
    fun unparseable(): AsrError = AsrError("语音识别返回了无法解析的数据，请稍后重试。")
    fun emptyText(): AsrError = AsrError("没有识别到语音内容，请靠近麦克风再试一次。")
}

/**
 * DeepSeek 云端 ASR 客户端：
 * `POST {base}/v1/tools/asr`，multipart 表单字段 `file`（WAV），`Authorization: Bearer <DEEPSEEK_API_KEY>`；
 * 语言自动；不重试、不流式；总超时 30 秒（可注入缩短用于测试）；不打印/不记录音频与 Key。
 */
class DeepSeekAsrClient(
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : AsrService {

    override suspend fun transcribe(apiKey: String, wav: ByteArray, fileName: String): AsrResult =
        withContext(ioDispatcher) {
            val key = ModelSettings.normalizeApiKey(apiKey)
            if (key.isEmpty()) return@withContext AsrResult.Failure(AsrErrors.missingKey())
            // 本地拦截：格式/时长/大小不合法时不上传，避免无效请求与扣费。
            WavEncoder.validateForUpload(wav)?.let { message ->
                return@withContext AsrResult.Failure(AsrError(message))
            }
            val endpoint: HttpUrl = endpointUrl() ?: return@withContext AsrResult.Failure(AsrErrors.invalidEndpoint())
            val safeFileName = fileName.substringAfterLast('/').substringAfterLast('\\')
                .ifBlank { "voice.wav" }.take(64)

            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", safeFileName, wav.toRequestBody(WAV_MEDIA_TYPE))
                .build()
            val request = Request.Builder()
                .url(endpoint)
                .post(multipart)
                .header("Authorization", "Bearer $key")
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
                            AsrResult.Failure(AsrErrors.fromHttp(response.code, body))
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
                AsrResult.Failure(AsrErrors.fromThrowable(e))
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                AsrResult.Failure(AsrErrors.fromThrowable(e))
            }
        }

    private fun endpointUrl(): HttpUrl? {
        val base = baseUrl.trim().trimEnd('/')
        if (base.isEmpty()) return null
        val candidate = if (base.endsWith("/v1")) "$base/tools/asr" else "$base/v1/tools/asr"
        return candidate.toHttpUrlOrNull()
    }

    private fun parseSuccess(body: String?): AsrResult {
        val raw = body?.trim().orEmpty()
        val root: JsonObject = runCatching { NetworkJson.parseToJsonElement(raw).jsonObject }.getOrNull()
            ?: return AsrResult.Failure(AsrErrors.unparseable())
        val errorElement = root["error"]
        if (errorElement != null && errorElement !is kotlinx.serialization.json.JsonNull) {
            val message = ApiErrors.extractServerMessage(errorElement.toString())
            return AsrResult.Failure(
                AsrError("DeepSeek 语音识别返回错误：${message.ifBlank { "未知错误" }}", serverMessage = message.ifBlank { null }),
            )
        }
        val text = (root["text"] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim().orEmpty()
        if (text.isEmpty()) return AsrResult.Failure(AsrErrors.emptyText())
        val duration = (root["duration_ms"] as? JsonPrimitive)?.let { primitive ->
            if (primitive.isString) primitive.content.toLongOrNull() else primitive.content.toDoubleOrNull()?.toLong()
        }
        return AsrResult.Success(text = text, durationMs = duration)
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.deepseek.com"
        const val DEFAULT_TIMEOUT_MS = 30_000L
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
