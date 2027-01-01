package com.mychen.learnharness.voice

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.vault.ApiKeyNames
import java.util.Locale

/**
 * 应用内语音输入状态：录音 → 按来源识别（自备 Key 直连 DeepSeek / 理阶 Pro 代理 / 本地 SenseVoice）。
 * 识别成功只写入当前会话草稿，不自动发送。
 */
sealed interface VoiceState {
    data object Idle : VoiceState

    /**
     * 正在录音；elapsedMs 为已录时长（约每 200ms 更新一次）。最长 120 秒，到限自动停止并进入识别。
     * [source] 为开始录音时确定的识别来源，录音期间不变；界面据此提示是否上传以及 Pro 60 秒上限。
     */
    data class Recording(
        val elapsedMs: Long,
        val source: VoiceInputSource = VoiceInputSource.CLOUD,
    ) : VoiceState

    /** 录音已结束，正在上传 DeepSeek 云端识别（自备 Key 直连；30 秒超时，不重试）。录音会上传。 */
    data object Transcribing : VoiceState

    /** 录音已结束，正在上传理阶 Pro 语音服务转写（发布者代理调用 DeepSeek；最长等待 60 秒，不重试）。录音会上传。 */
    data object ProTranscribing : VoiceState

    /** 录音已结束，正在使用本机 SenseVoiceSmall 模型离线识别；录音不上传、不需要 Key、不联网。 */
    data object LocalTranscribing : VoiceState
}

/** 录音器的返回结果。 */
sealed interface RecordOutcome {
    data class Success(
        val wav: ByteArray,
        val durationMs: Long,
        /** 是否因到达 120 秒 / 8MiB 本地上限而自动停止。 */
        val autoStopped: Boolean = false,
    ) : RecordOutcome

    data class Failure(val message: String) : RecordOutcome

    /** 用户取消（放弃本次录音，不上传）。 */
    data object Cancelled : RecordOutcome
}

/**
 * 语音识别 Key 解析（与端到端保险库的 DEEPSEEK_API_KEY 对齐）：
 *  - 当前模型服务商是 DeepSeek 且已填模型 API Key → 复用该 Key；
 *  - 否则使用独立的「DeepSeek 语音识别 Key」；
 *  - 都没有 → null（UI 明确提示去设置，而不是静默失败）。
 */
object AsrKeys {
    fun resolve(settings: ModelSettings): String? {
        val modelKey = settings.apiKey.trim()
        if (settings.provider == ProviderPreset.DEEPSEEK && modelKey.isNotEmpty()) return modelKey
        return settings.deepseekAsrKey.trim().takeIf { it.isNotEmpty() }
    }

    /** 本机设置对应的 canonical vault 键映射（只含非空 Key；保留 provider 的 Key 名与 DEEPSEEK ASR 别名）。 */
    fun localVaultKeys(settings: ModelSettings): Map<String, String> {
        val keys = LinkedHashMap<String, String>()
        val modelKey = settings.apiKey.trim()
        val asrKey = settings.deepseekAsrKey.trim()
        if (modelKey.isNotEmpty()) {
            keys[ApiKeyNames.forProvider(settings.provider)] = modelKey
        }
        if (settings.provider == ProviderPreset.DEEPSEEK) {
            // DeepSeek 模型 Key 与 ASR Key 共用 DEEPSEEK_API_KEY；模型 Key 优先，模型 Key 为空时才用独立 ASR Key。
            if (modelKey.isEmpty() && asrKey.isNotEmpty()) keys[ApiKeyNames.DEEPSEEK] = asrKey
        } else if (asrKey.isNotEmpty()) {
            keys[ApiKeyNames.DEEPSEEK] = asrKey
        }
        return keys
    }
}

/** 语音转写文本写入草稿的纯函数（不自动发送）。 */
object VoiceText {
    /**
     * 把识别文本追加到现有草稿末尾：
     *  - 草稿为空 → 直接用识别文本；
     *  - 草稿以空白结尾 → 直接拼接；
     *  - 英文/数字单词与中文相邻、或英文单词之间补一个空格；中文与中文、中文标点后直接拼接。
     */
    fun append(draft: String, transcript: String): String {
        val text = transcript.trim()
        if (text.isEmpty()) return draft
        if (draft.isEmpty()) return text
        if (draft.last().isWhitespace()) return draft + text
        val last = draft.last()
        val first = text.first()
        val lastAsciiWord = last.code < 128 && last.isLetterOrDigit()
        val firstAsciiWord = first.code < 128 && first.isLetterOrDigit()
        val lastIsPunctuation = last in "，。！？；：、,.!?;:"
        val needsSpace = (lastAsciiWord && firstAsciiWord) ||
            (!lastAsciiWord && firstAsciiWord && !lastIsPunctuation)
        return if (needsSpace) "$draft $text" else draft + text
    }

    /** mm:ss 计时显示（例如 0:05、1:59、2:00）。 */
    fun formatElapsed(elapsedMs: Long): String {
        val totalSeconds = (elapsedMs.coerceAtLeast(0L) / 1000L)
        return String.format(Locale.ROOT, "%d:%02d", totalSeconds / 60, totalSeconds % 60)
    }
}
