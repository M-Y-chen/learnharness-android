package com.mychen.learnharness.voice

import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineSenseVoiceModelConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 本地离线语音识别引擎抽象（生产 = sherpa-onnx SenseVoiceSmall；测试用假实现）。
 * 录音只在内存中解码，不联网、不需要 Key、不写音频文件。
 */
interface LocalAsrEngine {
    /**
     * 使用本机模型离线识别一段 WAV（16 kHz / 单声道 / PCM16，≤120 秒/8 MiB）。
     * 模型缺失、加载失败、解码失败都以中文 [AsrResult.Failure] 返回，不抛异常。
     */
    suspend fun transcribe(wav: ByteArray): AsrResult

    /** 释放已加载的原生模型（删除模型或退出时调用）；可重复调用、线程安全。 */
    fun release() = Unit
}

/** 未配置/测试替身：始终返回中文错误。 */
class NoOpLocalAsrEngine : LocalAsrEngine {
    override suspend fun transcribe(wav: ByteArray): AsrResult =
        AsrResult.Failure(AsrError(LocalAsrErrors.notInstalled()))
}

/** 本地识别的中文错误文案（不含音频/Key 等敏感信息）。 */
object LocalAsrErrors {
    fun notInstalled(): String =
        "本地语音识别模型未安装或已被删除，请到「设置 → 高级设置」下载本地语音模型，或配置 DeepSeek 语音识别 Key 使用云端识别。"

    fun deviceUnsupported(): String =
        "当前设备无法运行本地语音识别（缺少可用的本地推理库），请改用 DeepSeek 云端识别或系统输入法语音。"

    fun outOfMemory(): String =
        "本地语音识别内存不足，请关闭其他应用后重试，或到设置中删除本地模型、改用云端识别。"

    fun invalidAudio(): String = "录音数据无效，请重新录音。"

    fun failed(detail: String? = null): String = buildString {
        append("本地语音识别失败，请重试")
        detail?.trim()?.takeIf { it.isNotEmpty() }?.let { append("（").append(it.take(100)).append("）") }
        append("；若反复失败，请到「设置 → 高级设置」删除本地模型后重新下载。")
    }
}

/**
 * sherpa-onnx SenseVoiceSmall 本地识别引擎。
 *
 * - 模型文件来自应用私有目录（由 [DefaultLocalAsrModelManager] 下载、校验并安装）；
 * - 第一次识别时在 IO 线程加载原生识别器（约 1–3 秒），之后复用；[release] 释放原生内存；
 * - 不联网、不需要 Key；录音只在内存中，不写音频文件、不记录日志；
 * - 任何原生库/解码错误都转为中文 [AsrResult.Failure]，不允许崩溃。
 */
class SherpaLocalAsrEngine(
    private val modelDir: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val modelFiles: List<LocalModelFile> = LocalAsrModelSpec.files,
    private val numThreads: Int = 2,
) : LocalAsrEngine {

    private val lock = Any()
    private var recognizer: OfflineRecognizer? = null

    override suspend fun transcribe(wav: ByteArray): AsrResult = withContext(ioDispatcher) {
        try {
            WavEncoder.validateForUpload(wav)?.let { message ->
                return@withContext AsrResult.Failure(AsrError(message))
            }
            val samples = WavPcmDecoder.decode(wav)
                ?: return@withContext AsrResult.Failure(AsrError(LocalAsrErrors.invalidAudio()))
            if (!LocalAsrModelFiles.isInstalled(modelDir, modelFiles)) {
                release()
                return@withContext AsrResult.Failure(AsrError(LocalAsrErrors.notInstalled()))
            }
            val rawText = synchronized(lock) {
                val engine = ensureRecognizer()
                val stream = engine.createStream()
                try {
                    stream.acceptWaveform(samples, WavEncoder.SAMPLE_RATE)
                    engine.decode(stream)
                    engine.getResult(stream).text
                } finally {
                    runCatching { stream.release() }
                }
            }
            val text = rawText.trim()
            if (text.isEmpty()) {
                AsrResult.Failure(AsrErrors.emptyText())
            } else {
                AsrResult.Success(text = text)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: LocalModelMissingException) {
            AsrResult.Failure(AsrError(LocalAsrErrors.notInstalled()))
        } catch (e: UnsatisfiedLinkError) {
            releaseQuietly()
            AsrResult.Failure(AsrError(LocalAsrErrors.deviceUnsupported()))
        } catch (e: OutOfMemoryError) {
            releaseQuietly()
            AsrResult.Failure(AsrError(LocalAsrErrors.outOfMemory()))
        } catch (e: Throwable) {
            releaseQuietly()
            AsrResult.Failure(AsrError(LocalAsrErrors.failed(e.message)))
        }
    }

    /** 调用方必须持有 [lock]。 */
    private fun ensureRecognizer(): OfflineRecognizer {
        recognizer?.let { return it }
        val modelFile = File(modelDir, LocalAsrModelSpec.MODEL_FILE)
        val tokensFile = File(modelDir, LocalAsrModelSpec.TOKENS_FILE)
        if (!modelFile.isFile || !tokensFile.isFile) throw LocalModelMissingException()
        val config = OfflineRecognizerConfig(
            featConfig = FeatureConfig(
                sampleRate = WavEncoder.SAMPLE_RATE,
                featureDim = 80,
            ),
            modelConfig = OfflineModelConfig(
                senseVoice = OfflineSenseVoiceModelConfig(
                    model = modelFile.absolutePath,
                    language = "auto",
                    useInverseTextNormalization = true,
                ),
                tokens = tokensFile.absolutePath,
                numThreads = numThreads.coerceIn(1, 4),
                debug = false,
                provider = "cpu",
                modelType = "sense_voice",
            ),
            decodingMethod = "greedy_search",
        )
        // assetManager = null → 从文件路径加载（模型已下载到应用私有目录）。
        val created = OfflineRecognizer(null, config)
        recognizer = created
        return created
    }

    override fun release() {
        synchronized(lock) {
            val current = recognizer
            recognizer = null
            runCatching { current?.release() }
        }
    }

    private fun releaseQuietly() {
        runCatching { release() }
    }

    private class LocalModelMissingException : IllegalStateException("local asr model missing")
}
