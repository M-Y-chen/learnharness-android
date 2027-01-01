package com.mychen.learnharness.voice

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * WAV（RIFF/WAVE，PCM16，16 kHz，单声道）编码与上传前校验。
 * 纯 JVM 实现，便于单测；不写磁盘。
 */
object WavEncoder {
    const val SAMPLE_RATE = 16_000
    const val CHANNELS = 1
    const val BITS_PER_SAMPLE = 16
    const val BYTES_PER_SECOND = SAMPLE_RATE * CHANNELS * (BITS_PER_SAMPLE / 8) // 32,000
    const val HEADER_SIZE = 44

    /** 录音时长上限：120 秒。 */
    const val MAX_DURATION_MS = 120_000L

    /** 理阶 Pro 语音单次时长上限：60 秒（服务端也会校验）。 */
    const val PRO_MAX_DURATION_MS = 60_000L

    /** 上传/录音字节上限：8 MiB。 */
    const val MAX_BYTES = 8 * 1024 * 1024

    /** 120 秒 PCM 数据的字节数（3,840,000 < 8 MiB，因此时长上限先于大小上限生效）。 */
    const val MAX_PCM_BYTES = BYTES_PER_SECOND * 120

    /** 60 秒 PCM 数据的字节数（Pro 语音上限）。 */
    const val PRO_MAX_PCM_BYTES = BYTES_PER_SECOND * 60

    /** 把 PCM16 little-endian 数据封装为带 44 字节头的 WAV。 */
    fun encode(pcm16: ByteArray, sampleRate: Int = SAMPLE_RATE): ByteArray {
        val dataSize = pcm16.size
        val out = ByteBuffer.allocate(HEADER_SIZE + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        out.put("RIFF".toByteArray(Charsets.US_ASCII))
        out.putInt(36 + dataSize)
        out.put("WAVE".toByteArray(Charsets.US_ASCII))
        out.put("fmt ".toByteArray(Charsets.US_ASCII))
        out.putInt(16) // fmt chunk size
        out.putShort(1) // audio format = PCM
        out.putShort(CHANNELS.toShort())
        out.putInt(sampleRate)
        out.putInt(sampleRate * CHANNELS * (BITS_PER_SAMPLE / 8))
        out.putShort((CHANNELS * (BITS_PER_SAMPLE / 8)).toShort())
        out.putShort(BITS_PER_SAMPLE.toShort())
        out.put("data".toByteArray(Charsets.US_ASCII))
        out.putInt(dataSize)
        out.put(pcm16)
        return out.array()
    }

    fun durationMsForPcm(pcmBytes: Int): Long = pcmBytes.toLong() * 1000L / BYTES_PER_SECOND.toLong()

    /** 指定时长上限对应的 PCM 字节数（上限封顶在 120 秒 / 8 MiB）。 */
    fun maxPcmBytesForDuration(maxDurationMs: Long): Int {
        val cappedMs = maxDurationMs.coerceIn(0L, MAX_DURATION_MS)
        return minOf(cappedMs * BYTES_PER_SECOND / 1000L, MAX_PCM_BYTES.toLong()).toInt()
    }

    /** 录音循环的自动停止条件：到达时长上限（默认 120 秒；Pro 60 秒）或（含头的）WAV 超过 8 MiB。 */
    fun reachedLimit(pcmBytes: Int, maxDurationMs: Long = MAX_DURATION_MS): Boolean =
        pcmBytes >= maxPcmBytesForDuration(maxDurationMs) || HEADER_SIZE.toLong() + pcmBytes > MAX_BYTES

    sealed interface Inspection {
        data class Valid(val durationMs: Long, val pcmBytes: Int) : Inspection
        data class Invalid(val reason: String) : Inspection
    }

    /**
     * 校验一段 WAV 是否可作为 DeepSeek ASR 上传（本地拦截，避免无效上传/扣费）：
     *  - 44 字节头、RIFF/WAVE、PCM、单声道、16 kHz、16 bit；
     *  - data 大小与文件一致；非空；≤120 秒；≤8 MiB。
     */
    fun inspect(wav: ByteArray): Inspection {
        if (wav.size > MAX_BYTES) return Inspection.Invalid("录音文件超过 8MB 上限，请缩短录音后重试。")
        if (wav.size < HEADER_SIZE) return Inspection.Invalid("录音数据无效，请重新录音。")
        val buffer = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        val riff = String(wav, 0, 4, Charsets.US_ASCII)
        val wave = String(wav, 8, 4, Charsets.US_ASCII)
        val fmt = String(wav, 12, 4, Charsets.US_ASCII)
        val dataTag = String(wav, 36, 4, Charsets.US_ASCII)
        if (riff != "RIFF" || wave != "WAVE" || fmt != "fmt " || dataTag != "data") {
            return Inspection.Invalid("录音数据无效，请重新录音。")
        }
        val audioFormat = buffer.getShort(20).toInt() and 0xFFFF
        val channels = buffer.getShort(22).toInt() and 0xFFFF
        val sampleRate = buffer.getInt(24)
        val bits = buffer.getShort(34).toInt() and 0xFFFF
        val dataSize = buffer.getInt(40)
        if (audioFormat != 1 || channels != 1 || sampleRate != SAMPLE_RATE || bits != BITS_PER_SAMPLE) {
            return Inspection.Invalid("录音格式不受支持（需要 16kHz 单声道 PCM16），请重新录音。")
        }
        if (dataSize <= 0 || dataSize > wav.size - HEADER_SIZE) {
            return Inspection.Invalid("录音数据无效，请重新录音。")
        }
        if (dataSize > MAX_PCM_BYTES) {
            return Inspection.Invalid("录音超过 120 秒上限，请缩短录音后重试。")
        }
        if (HEADER_SIZE.toLong() + dataSize > MAX_BYTES) {
            return Inspection.Invalid("录音文件超过 8MB 上限，请缩短录音后重试。")
        }
        val duration = durationMsForPcm(dataSize)
        if (duration > MAX_DURATION_MS) return Inspection.Invalid("录音超过 120 秒上限，请缩短录音后重试。")
        if (duration <= 0L) return Inspection.Invalid("录音时间太短，请重试。")
        return Inspection.Valid(durationMs = duration, pcmBytes = dataSize)
    }

    /** 返回中文错误；合法返回 null。 */
    fun validateForUpload(wav: ByteArray): String? = (inspect(wav) as? Inspection.Invalid)?.reason
}
