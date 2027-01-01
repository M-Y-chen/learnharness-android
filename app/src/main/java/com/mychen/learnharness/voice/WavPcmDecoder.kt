package com.mychen.learnharness.voice

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 解析 WAV（RIFF/WAVE）的 `data` 块为 [-1, 1) 的 FloatArray，供 sherpa-onnx `acceptWaveform` 使用。
 * 仅支持 16 kHz / 单声道 / PCM16（与 [WavEncoder] 录制格式一致）；纯 JVM 实现，便于单测。
 * 不合法或不受支持的 WAV 返回 null（调用方映射为中文提示）。
 */
object WavPcmDecoder {

    /**
     * 通用 RIFF 分块解析（允许 `fmt ` 与 `data` 之间/之后带其它块），并校验：
     * PCM=1、单声道、16 kHz、16 bit、data 长度为偶数且非空、块长度不越界。
     */
    fun decode(wav: ByteArray): FloatArray? {
        if (wav.size < 12) return null
        if (String(wav, 0, 4, Charsets.US_ASCII) != "RIFF" || String(wav, 8, 4, Charsets.US_ASCII) != "WAVE") {
            return null
        }
        val buffer = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        var formatOk = false
        var dataOffset = -1
        var dataSize = -1
        var offset = 12
        while (offset + 8 <= wav.size) {
            val id = String(wav, offset, 4, Charsets.US_ASCII)
            val size = buffer.getInt(offset + 4)
            if (size < 0) return null
            val payload = offset + 8
            val end = payload.toLong() + size.toLong()
            if (end > wav.size.toLong()) return null
            when (id) {
                "fmt " -> {
                    if (size < 16) return null
                    val audioFormat = buffer.getShort(payload).toInt() and 0xFFFF
                    val channels = buffer.getShort(payload + 2).toInt() and 0xFFFF
                    val sampleRate = buffer.getInt(payload + 4)
                    val bitsPerSample = buffer.getShort(payload + 14).toInt() and 0xFFFF
                    if (audioFormat != 1 ||
                        channels != WavEncoder.CHANNELS ||
                        sampleRate != WavEncoder.SAMPLE_RATE ||
                        bitsPerSample != WavEncoder.BITS_PER_SAMPLE
                    ) {
                        return null
                    }
                    formatOk = true
                }

                "data" -> {
                    dataOffset = payload
                    dataSize = size
                }
            }
            if (formatOk && dataOffset >= 0) break
            // RIFF 块按 2 字节对齐；data 可能是最后一个块且没有补齐字节。
            var next = end + (size and 1).toLong()
            if (next > wav.size.toLong()) next = wav.size.toLong()
            if (next <= offset.toLong()) return null
            offset = next.toInt()
        }
        if (!formatOk || dataOffset < 0 || dataSize <= 0 || dataSize % 2 != 0) return null
        val sampleCount = dataSize / 2
        if (sampleCount <= 0) return null
        val samples = ByteBuffer.wrap(wav, dataOffset, dataSize)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()
        val out = FloatArray(sampleCount)
        for (i in 0 until sampleCount) {
            if (!samples.hasRemaining()) return null
            out[i] = samples.get().toFloat() / 32768f
        }
        return out
    }
}
