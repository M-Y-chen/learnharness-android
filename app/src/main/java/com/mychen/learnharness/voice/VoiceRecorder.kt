package com.mychen.learnharness.voice

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.ByteArrayOutputStream

/**
 * 录音抽象：生产实现使用 Android AudioRecord（16 kHz / 单声道 / PCM16），仅保存在内存中，
 * 停止后封装为 WAV 交给本地 SenseVoice 或云端 ASR（自备 Key / 理阶 Pro）；不写磁盘、不记录日志。
 * 测试与未初始化场景使用假实现 / [NoOpVoiceRecorder]。
 */
interface VoiceRecorder {
    /**
     * 阻塞式录音循环（应在 IO 线程调用）。约每 200ms 回调一次已录时长；[requestStop] 后尽快结束并返回录音；
     * [cancel] 后返回 [RecordOutcome.Cancelled] 且不返回音频。到达 [maxDurationMs]（默认 120 秒；Pro 60 秒）
     * 或 8MiB 上限时自动停止并在结果中标记。录音 PCM 不会超过 [maxDurationMs] 对应字节数。
     */
    suspend fun record(
        onTick: (elapsedMs: Long) -> Unit,
        maxDurationMs: Long = WavEncoder.MAX_DURATION_MS,
    ): RecordOutcome

    /** 请求停止录音（保留已录内容）。 */
    fun requestStop()

    /** 取消录音（丢弃已录内容）。 */
    fun cancel()
}

/** 无可用录音设备/测试替身：点击语音时会收到明确错误，而不是崩溃。 */
class NoOpVoiceRecorder : VoiceRecorder {
    override suspend fun record(onTick: (elapsedMs: Long) -> Unit, maxDurationMs: Long): RecordOutcome =
        RecordOutcome.Failure("当前设备不支持录音，请使用系统输入法的语音输入。")

    override fun requestStop() = Unit
    override fun cancel() = Unit
}

/**
 * Android AudioRecord 实现。
 * - 采集：16 kHz、单声道、PCM16（little-endian），每次读取 3200 字节（100ms）；
 * - 只累积在内存（默认最大 3.84MB PCM ≈ 120 秒；Pro 来源 1.92MB ≈ 60 秒），不落盘；
 * - 到达 [maxDurationMs]（或极端情况下 8MiB）自动停止并返回 [RecordOutcome.Success.autoStopped] = true；
 * - 取消/停止标志为 @Volatile，可从主线程调用；AudioRecord 在 finally 中 stop/release，避免泄漏。
 */
class AndroidVoiceRecorder : VoiceRecorder {

    @Volatile
    private var stopRequested = false

    @Volatile
    private var cancelRequested = false

    private val lock = Any()
    private var activeRecord: AudioRecord? = null

    @SuppressLint("MissingPermission") // 运行时权限由 ChatScreen 在开始录音前请求；SecurityException 也会被捕获并映射为中文提示。
    override suspend fun record(onTick: (elapsedMs: Long) -> Unit, maxDurationMs: Long): RecordOutcome {
        stopRequested = false
        cancelRequested = false
        val limitMs = maxDurationMs.coerceIn(1L, WavEncoder.MAX_DURATION_MS)
        val maxPcmBytes = WavEncoder.maxPcmBytesForDuration(limitMs)

        val minBuffer = try {
            AudioRecord.getMinBufferSize(
                WavEncoder.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
        } catch (e: Exception) {
            return RecordOutcome.Failure("无法初始化麦克风，请检查设备是否支持录音。")
        }
        if (minBuffer <= 0) return RecordOutcome.Failure("无法初始化麦克风，请检查设备是否支持录音。")

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                WavEncoder.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuffer * 2, 6400),
            )
        } catch (e: SecurityException) {
            return RecordOutcome.Failure("未授予麦克风权限，无法录音。")
        } catch (e: Exception) {
            return RecordOutcome.Failure("无法开始录音：麦克风可能被其他应用占用，请重试。")
        }
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            runCatching { recorder.release() }
            return RecordOutcome.Failure("无法开始录音：麦克风不可用，可能被其他应用占用。")
        }
        synchronized(lock) { activeRecord = recorder }

        val pcm = ByteArrayOutputStream()
        val buffer = ByteArray(3200) // 100ms @ 16k mono PCM16
        try {
            recorder.startRecording()
            if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                return RecordOutcome.Failure("无法开始录音：麦克风未就绪，请重试。")
            }
            var lastTick = -1L
            while (true) {
                if (cancelRequested) return RecordOutcome.Cancelled
                val read = recorder.read(buffer, 0, buffer.size)
                if (cancelRequested) return RecordOutcome.Cancelled
                if (read < 0) return RecordOutcome.Failure("录音过程中发生错误，请重试。")
                if (read > 0) {
                    val remaining = maxPcmBytes - pcm.size()
                    if (remaining <= 0) break
                    if (read >= remaining) {
                        if (remaining > 0) pcm.write(buffer, 0, remaining)
                        break
                    }
                    pcm.write(buffer, 0, read)
                }
                val elapsed = WavEncoder.durationMsForPcm(pcm.size())
                if (elapsed - lastTick >= 200L) {
                    lastTick = elapsed
                    onTick(elapsed)
                }
                if (elapsed >= limitMs) break
                if (stopRequested) break
            }
            if (cancelRequested) return RecordOutcome.Cancelled
            val bytes = pcm.toByteArray()
            if (bytes.isEmpty()) return RecordOutcome.Failure("录音时间太短，请重试。")
            val duration = WavEncoder.durationMsForPcm(bytes.size)
            if (duration < MIN_DURATION_MS) return RecordOutcome.Failure("录音时间太短，请重试。")
            val autoStopped = duration >= limitMs
            onTick(duration)
            return RecordOutcome.Success(
                wav = WavEncoder.encode(bytes),
                durationMs = duration,
                autoStopped = autoStopped,
            )
        } catch (e: SecurityException) {
            return RecordOutcome.Failure("未授予麦克风权限，无法录音。")
        } catch (e: Exception) {
            return if (cancelRequested) {
                RecordOutcome.Cancelled
            } else {
                RecordOutcome.Failure("录音失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}，请重试。")
            }
        } finally {
            runCatching {
                if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) recorder.stop()
            }
            runCatching { recorder.release() }
            synchronized(lock) { if (activeRecord === recorder) activeRecord = null }
        }
    }

    override fun requestStop() {
        stopRequested = true
    }

    override fun cancel() {
        cancelRequested = true
        synchronized(lock) {
            runCatching { activeRecord?.stop() }
        }
    }

    companion object {
        /** 低于该时长视为误触/过短，不上传（避免无效请求与扣费）。 */
        const val MIN_DURATION_MS = 200L
    }
}
