package com.mychen.learnharness.voice

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** WAV data 块 → FloatArray（sherpa-onnx 输入）纯 JVM 测试。 */
class WavPcmDecoderTest {

    private fun pcm(vararg samples: Short): ByteArray {
        val buffer = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        samples.forEach { buffer.putShort(it) }
        return buffer.array()
    }

    private fun wavOf(vararg samples: Short): ByteArray = WavEncoder.encode(pcm(*samples))

    private fun assertFloatArrayEquals(expected: FloatArray, actual: FloatArray?) {
        assertNotNull("解码结果不应为 null", actual)
        assertEquals(expected.size, actual!!.size)
        for (i in expected.indices) {
            assertEquals("样本 $i 不一致", expected[i], actual[i], 0.00001f)
        }
    }

    @Test
    fun `pcm16 samples are normalized to minus one to one floats`() {
        val wav = wavOf(0, 16384, -16384, 32767, -32768, 1)
        assertFloatArrayEquals(
            floatArrayOf(0f, 0.5f, -0.5f, 32767f / 32768f, -1f, 1f / 32768f),
            WavPcmDecoder.decode(wav),
        )
    }

    @Test
    fun `recorded wav decodes to expected sample count`() {
        val wav = WavEncoder.encode(ByteArray(6400)) // 200ms @16k mono PCM16 = 3200 samples
        val samples = WavPcmDecoder.decode(wav)
        assertNotNull(samples)
        assertEquals(3200, samples!!.size)
        assertTrue("全零 PCM 应解码为全零浮点", samples.all { it == 0f })
    }

    @Test
    fun `max length 120s wav decodes to 1_920_000 samples`() {
        val wav = WavEncoder.encode(ByteArray(WavEncoder.MAX_PCM_BYTES))
        val samples = WavPcmDecoder.decode(wav)
        assertNotNull(samples)
        assertEquals(1_920_000, samples!!.size)
    }

    @Test
    fun `extra chunks before data are skipped`() {
        val fmt = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(1) // PCM
            putShort(1) // mono
            putInt(WavEncoder.SAMPLE_RATE)
            putInt(WavEncoder.BYTES_PER_SECOND)
            putShort(2)
            putShort(16)
        }.array()
        val pcmBytes = pcm(16384, -32768)
        val listPayload = byteArrayOf(1, 2, 3, 4)
        val chunks = ByteBuffer.allocate(8 + fmt.size + 8 + listPayload.size + 8 + pcmBytes.size)
            .order(ByteOrder.LITTLE_ENDIAN)
            .apply {
                put("fmt ".toByteArray(Charsets.US_ASCII)); putInt(fmt.size); put(fmt)
                put("LIST".toByteArray(Charsets.US_ASCII)); putInt(listPayload.size); put(listPayload)
                put("data".toByteArray(Charsets.US_ASCII)); putInt(pcmBytes.size); put(pcmBytes)
            }.array()
        val wav = ByteBuffer.allocate(12 + chunks.size).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII)); putInt(4 + chunks.size)
            put("WAVE".toByteArray(Charsets.US_ASCII)); put(chunks)
        }.array()

        assertFloatArrayEquals(floatArrayOf(0.5f, -1f), WavPcmDecoder.decode(wav))
    }

    @Test
    fun `odd sized chunk padding is respected`() {
        val fmt = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(1); putShort(1); putInt(WavEncoder.SAMPLE_RATE); putInt(WavEncoder.BYTES_PER_SECOND); putShort(2); putShort(16)
        }.array()
        val pcmBytes = pcm(-16384)
        val oddPayload = byteArrayOf(9, 8, 7)
        val chunks = ByteBuffer.allocate(8 + fmt.size + 8 + oddPayload.size + 1 + 8 + pcmBytes.size)
            .order(ByteOrder.LITTLE_ENDIAN)
            .apply {
                put("fmt ".toByteArray(Charsets.US_ASCII)); putInt(fmt.size); put(fmt)
                put("JUNK".toByteArray(Charsets.US_ASCII)); putInt(oddPayload.size); put(oddPayload); put(0)
                put("data".toByteArray(Charsets.US_ASCII)); putInt(pcmBytes.size); put(pcmBytes)
            }.array()
        val wav = ByteBuffer.allocate(12 + chunks.size).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII)); putInt(4 + chunks.size)
            put("WAVE".toByteArray(Charsets.US_ASCII)); put(chunks)
        }.array()

        assertFloatArrayEquals(floatArrayOf(-0.5f), WavPcmDecoder.decode(wav))
    }

    @Test
    fun `invalid or unsupported wav returns null`() {
        assertNull("过短", WavPcmDecoder.decode(ByteArray(8)))
        assertNull("不是 RIFF", WavPcmDecoder.decode("NOPE0000WAVE".toByteArray()))
        assertNull("空 PCM data", WavPcmDecoder.decode(wavOf()))

        val valid = wavOf(16384)
        // 采样率改成 8k
        val wrongRate = valid.copyOf().also { it[24] = 0x40; it[25] = 0x1F } // 8000 LE
        assertNull("非 16k", WavPcmDecoder.decode(wrongRate))

        // 声道数改成 2
        val stereo = valid.copyOf().also { it[22] = 2 }
        assertNull("非单声道", WavPcmDecoder.decode(stereo))

        // 位深改成 8bit
        val eightBit = valid.copyOf().also { it[34] = 8 }
        assertNull("非 PCM16", WavPcmDecoder.decode(eightBit))

        // data 长度超过实际文件
        val truncated = valid.copyOf(valid.size - 2).also {
            // 文件截断后 data 长度字段（offset 40）仍为原始大小，导致越界
            assertTrue(it.size < valid.size)
        }
        assertNull("data 越界", WavPcmDecoder.decode(truncated))

        // data 长度为奇数（PCM16 不合法）
        val oddData = WavEncoder.encode(ByteArray(2)).copyOf()
        ByteBuffer.wrap(oddData).order(ByteOrder.LITTLE_ENDIAN).putInt(40, 1)
        assertNull("奇数 data 长度", WavPcmDecoder.decode(oddData))
    }

    @Test
    fun `wav is not modified by decoding`() {
        val wav = wavOf(123, -456, 789)
        val before = wav.copyOf()
        assertFloatArrayEquals(floatArrayOf(123f / 32768f, -456f / 32768f, 789f / 32768f), WavPcmDecoder.decode(wav))
        assertArrayEquals(before, wav)
    }
}
