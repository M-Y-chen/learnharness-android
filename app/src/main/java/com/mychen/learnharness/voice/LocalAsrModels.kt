package com.mychen.learnharness.voice

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 本地语音识别（SenseVoiceSmall + sherpa-onnx）模型状态。
 *
 * 使用顺序：本地模型已就绪 → 本机离线识别；否则有 DeepSeek 语音 Key → 云端识别；
 * 两者都不可用 → 输入栏不显示麦克风（系统输入法语音仍可用）。
 */
sealed interface LocalAsrState {
    /** 未安装（或安装文件不完整）。 */
    data object NotInstalled : LocalAsrState

    /** 正在下载模型文件；totalBytes 为各文件预期大小之和（约 229 MB）。 */
    data class Downloading(val downloadedBytes: Long, val totalBytes: Long) : LocalAsrState {
        val progress: Float
            get() = if (totalBytes > 0L) {
                (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }

        val percent: Int get() = (progress * 100f).roundToInt().coerceIn(0, 100)
    }

    /** 下载完成，正在校验 SHA-256 并安装到应用私有目录。 */
    data object Verifying : LocalAsrState

    /** 模型已安装，可用于离线识别。 */
    data object Ready : LocalAsrState

    /** 正在删除本地模型文件。 */
    data object Deleting : LocalAsrState

    /** 下载/校验/安装失败；message 为中文错误，可重试。 */
    data class Failed(val message: String) : LocalAsrState
}

/** 单个模型文件：相对文件名、预期字节数、SHA-256 与按顺序尝试的下载地址。 */
data class LocalModelFile(
    val name: String,
    val expectedBytes: Long,
    val sha256: String,
    val urls: List<String>,
)

/**
 * SenseVoiceSmall（sherpa-onnx int8，2024-07-17）本地模型清单。
 * 主下载地址为 hf-mirror，失败时按顺序回退 huggingface 官方地址；仅下载模型与词表两个文件，不下载归档/额外解压库。
 */
object LocalAsrModelSpec {
    const val MODEL_FILE = "model.int8.onnx"
    const val TOKENS_FILE = "tokens.txt"
    const val MODEL_BYTES = 239_233_841L
    const val TOKENS_BYTES = 315_894L
    const val TOTAL_BYTES = MODEL_BYTES + TOKENS_BYTES
    const val MODEL_SHA256 = "c71f0ce00bec95b07744e116345e33d8cbbe08cef896382cf907bf4b51a2cd51"
    const val TOKENS_SHA256 = "f449eb28dc567533d7fa59be34e2abca8784f771850c78a47fb731a31429a1dc"
    const val MODEL_NAME = "SenseVoiceSmall"
    /** 展示大小（模型 + 词表约 228.45 MiB，界面统一写“约 229 MB”）。 */
    const val SIZE_LABEL = "约 229 MB"
    const val MODEL_DIR = "asr/sensevoice"
    const val DOWNLOAD_DIR = ".download"

    private const val HF_MIRROR_BASE =
        "https://hf-mirror.com/csukuangfj/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-2024-07-17/resolve/main"
    private const val HF_OFFICIAL_BASE =
        "https://huggingface.co/csukuangfj/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-2024-07-17/resolve/main"

    val files: List<LocalModelFile> = listOf(
        LocalModelFile(
            name = MODEL_FILE,
            expectedBytes = MODEL_BYTES,
            sha256 = MODEL_SHA256,
            urls = listOf("$HF_MIRROR_BASE/$MODEL_FILE", "$HF_OFFICIAL_BASE/$MODEL_FILE"),
        ),
        LocalModelFile(
            name = TOKENS_FILE,
            expectedBytes = TOKENS_BYTES,
            sha256 = TOKENS_SHA256,
            urls = listOf("$HF_MIRROR_BASE/$TOKENS_FILE", "$HF_OFFICIAL_BASE/$TOKENS_FILE"),
        ),
    )

    val totalBytes: Long = TOTAL_BYTES
}

/** 模型目录与安装判定（纯 JVM，便于单测）：`filesDir/asr/sensevoice/{model.int8.onnx,tokens.txt}`。 */
object LocalAsrModelFiles {
    fun rootDir(filesDir: File): File = File(filesDir, LocalAsrModelSpec.MODEL_DIR)

    fun tempRoot(root: File): File = File(root, LocalAsrModelSpec.DOWNLOAD_DIR)

    /** 只有两个预期文件都存在且大小精确匹配时才视为已安装（SHA-256 在下载/安装阶段校验）。 */
    fun isInstalled(root: File, files: List<LocalModelFile> = LocalAsrModelSpec.files): Boolean =
        files.isNotEmpty() && files.all { spec ->
            val file = File(root, spec.name)
            file.isFile && file.length() == spec.expectedBytes
        }

    /** 删除整个模型目录（含未完成的下载临时文件）。目录不存在时视为成功。 */
    fun deleteAll(root: File): Boolean {
        if (!root.exists()) return true
        return root.deleteRecursively()
    }

    /** 字节数 → MiB 文本（保留 1 位小数，如 `12.3 MB`）。 */
    fun formatMb(bytes: Long): String =
        String.format(Locale.ROOT, "%.1f MB", bytes.coerceAtLeast(0L).toDouble() / (1024.0 * 1024.0))
}

/** 本地模型管理抽象（生产 = [DefaultLocalAsrModelManager]；测试用假实现）。 */
interface LocalAsrModelManager {
    val state: StateFlow<LocalAsrState>

    /** 用户主动触发下载；正在下载/校验/删除/已就绪时忽略。 */
    fun download()

    /** 取消下载/校验并丢弃已下载部分；无进行中任务时忽略。 */
    fun cancelDownload()

    /** 删除本地模型（含未完成的下载）；删除后本地不可用。 */
    fun delete()
}

/** 默认（未注入真实管理器）实现：本地模型始终未安装，所有操作无副作用。 */
object NoOpLocalAsrModelManager : LocalAsrModelManager {
    private val _state = MutableStateFlow<LocalAsrState>(LocalAsrState.NotInstalled)
    override val state: StateFlow<LocalAsrState> = _state.asStateFlow()
    override fun download() = Unit
    override fun cancelDownload() = Unit
    override fun delete() = Unit
}

/** 本次语音输入使用的识别来源。 */
enum class VoiceInputSource {
    NONE,
    /** 自备 DeepSeek 语音识别 Key（模型 Key 复用或独立 ASR Key），直连 DeepSeek 云端。 */
    CLOUD,
    /** 理阶 Pro 语音：经发布者代理调用 DeepSeek 识别（客户端只带 Pro 凭证，不接触发布者 Key）。 */
    PRO,
    /** 本地 SenseVoiceSmall 离线识别。 */
    LOCAL,
}

/**
 * 语音输入路由（纯函数）：
 *  - 总开关关闭 → NONE（输入栏隐藏麦克风）；
 *  - 开关开启时优先级：自备 Key → Pro 代理 → 本地模型 → NONE；
 *  - 开关开但无可用来源同样 NONE（设置页说明如何配置）。
 * 不提供“云端/本地”偏好开关；来源由上述优先级自动决定。
 */
object VoiceRouting {
    fun source(
        enabled: Boolean,
        ownKeyAvailable: Boolean,
        proAvailable: Boolean,
        localReady: Boolean,
    ): VoiceInputSource = when {
        !enabled -> VoiceInputSource.NONE
        ownKeyAvailable -> VoiceInputSource.CLOUD
        proAvailable -> VoiceInputSource.PRO
        localReady -> VoiceInputSource.LOCAL
        else -> VoiceInputSource.NONE
    }

    fun micVisible(
        enabled: Boolean,
        ownKeyAvailable: Boolean,
        proAvailable: Boolean,
        localReady: Boolean,
    ): Boolean = source(enabled, ownKeyAvailable, proAvailable, localReady) != VoiceInputSource.NONE

    /** Pro 语音单次上限 60 秒；自备 Key 云端与本地模型仍为 120 秒。 */
    fun recordingLimitMs(source: VoiceInputSource): Long =
        if (source == VoiceInputSource.PRO) WavEncoder.PRO_MAX_DURATION_MS else WavEncoder.MAX_DURATION_MS

    fun isLocalReady(state: LocalAsrState): Boolean = state is LocalAsrState.Ready
}
