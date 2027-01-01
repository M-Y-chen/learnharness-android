package com.mychen.learnharness.voice

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.vault.ApiKeyNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavEncoderTest {

    private fun littleEndianInt(bytes: ByteArray, offset: Int): Int =
        ByteBuffer.wrap(bytes, offset, 4).order(ByteOrder.LITTLE_ENDIAN).int

    private fun littleEndianShort(bytes: ByteArray, offset: Int): Int =
        ByteBuffer.wrap(bytes, offset, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt() and 0xFFFF

    @Test
    fun `encode writes valid 16k mono pcm16 wav header`() {
        val pcm = ByteArray(3200) { (it % 251).toByte() }
        val wav = WavEncoder.encode(pcm)

        assertEquals(WavEncoder.HEADER_SIZE + pcm.size, wav.size)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        assertEquals("fmt ", String(wav, 12, 4, Charsets.US_ASCII))
        assertEquals("data", String(wav, 36, 4, Charsets.US_ASCII))
        assertEquals(36 + pcm.size, littleEndianInt(wav, 4))
        assertEquals(16, littleEndianInt(wav, 16))
        assertEquals(1, littleEndianShort(wav, 20)) // PCM
        assertEquals(1, littleEndianShort(wav, 22)) // mono
        assertEquals(16000, littleEndianInt(wav, 24))
        assertEquals(32000, littleEndianInt(wav, 28)) // byte rate
        assertEquals(2, littleEndianShort(wav, 32)) // block align
        assertEquals(16, littleEndianShort(wav, 34)) // bits
        assertEquals(pcm.size, littleEndianInt(wav, 40))
        assertTrue(pcm.contentEquals(wav.copyOfRange(44, wav.size)))
    }

    @Test
    fun `inspect accepts valid wav and computes duration`() {
        val wav = WavEncoder.encode(ByteArray(3200))
        val result = WavEncoder.inspect(wav)
        assertTrue(result is WavEncoder.Inspection.Valid)
        val valid = result as WavEncoder.Inspection.Valid
        assertEquals(100L, valid.durationMs)
        assertEquals(3200, valid.pcmBytes)
        assertNull(WavEncoder.validateForUpload(wav))
        assertEquals(200L, WavEncoder.durationMsForPcm(6400))
        assertEquals(120_000L, WavEncoder.durationMsForPcm(WavEncoder.MAX_PCM_BYTES))
    }

    @Test
    fun `inspect rejects audio over 120 seconds locally`() {
        // 120 秒 + 2 字节：不超过 8MiB，但超过时长上限（本地拦截，不上传）。
        val tooLong = WavEncoder.encode(ByteArray(WavEncoder.MAX_PCM_BYTES + 2))
        val result = WavEncoder.inspect(tooLong)
        assertTrue(result is WavEncoder.Inspection.Invalid)
        val reason = (result as WavEncoder.Inspection.Invalid).reason
        assertTrue(reason.contains("120 秒"))
        assertTrue(WavEncoder.validateForUpload(tooLong)!!.contains("120 秒"))
    }

    @Test
    fun `inspect accepts exactly 120 seconds`() {
        val wav = WavEncoder.encode(ByteArray(WavEncoder.MAX_PCM_BYTES))
        val result = WavEncoder.inspect(wav)
        assertTrue(result is WavEncoder.Inspection.Valid)
        assertEquals(120_000L, (result as WavEncoder.Inspection.Valid).durationMs)
    }

    @Test
    fun `inspect rejects audio over 8 MiB`() {
        val huge = ByteArray(WavEncoder.MAX_BYTES + 1)
        val result = WavEncoder.inspect(huge)
        assertTrue(result is WavEncoder.Inspection.Invalid)
        val reason = (result as WavEncoder.Inspection.Invalid).reason
        assertTrue(reason.contains("8MB"))
        assertEquals(WavEncoder.MAX_BYTES + 1, huge.size)
    }

    @Test
    fun `inspect rejects invalid headers and unsupported formats`() {
        assertTrue((WavEncoder.inspect(ByteArray(10)) as WavEncoder.Inspection.Invalid).reason.contains("无效"))
        assertTrue((WavEncoder.inspect(ByteArray(100)) as WavEncoder.Inspection.Invalid).reason.contains("无效"))

        val wrongRate = WavEncoder.encode(ByteArray(3200), sampleRate = 8000)
        assertTrue((WavEncoder.inspect(wrongRate) as WavEncoder.Inspection.Invalid).reason.contains("格式不受支持"))

        // 数据为空 / 过短
        assertTrue((WavEncoder.inspect(WavEncoder.encode(ByteArray(0))) as WavEncoder.Inspection.Invalid).reason.contains("无效"))
        assertTrue((WavEncoder.inspect(WavEncoder.encode(ByteArray(2))) as WavEncoder.Inspection.Invalid).reason.contains("太短"))

        // 头部被篡改
        val tampered = WavEncoder.encode(ByteArray(3200))
        tampered[0] = 'X'.code.toByte()
        assertTrue((WavEncoder.inspect(tampered) as WavEncoder.Inspection.Invalid).reason.contains("无效"))
    }

    @Test
    fun `reachedLimit triggers at duration and byte limits`() {
        assertFalse(WavEncoder.reachedLimit(0))
        assertFalse(WavEncoder.reachedLimit(WavEncoder.MAX_PCM_BYTES - 1))
        assertTrue(WavEncoder.reachedLimit(WavEncoder.MAX_PCM_BYTES))
        assertTrue(WavEncoder.reachedLimit(WavEncoder.MAX_PCM_BYTES + 100))
        assertTrue(WavEncoder.MAX_PCM_BYTES < WavEncoder.MAX_BYTES)
    }

    @Test
    fun `pro duration limit maps to 60 seconds of pcm while default stays 120`() {
        assertEquals(60_000L, WavEncoder.PRO_MAX_DURATION_MS)
        assertEquals(1_920_000, WavEncoder.PRO_MAX_PCM_BYTES)
        assertEquals(WavEncoder.PRO_MAX_PCM_BYTES, WavEncoder.maxPcmBytesForDuration(60_000L))
        assertEquals(60_000L, WavEncoder.durationMsForPcm(WavEncoder.PRO_MAX_PCM_BYTES))
        assertEquals(WavEncoder.MAX_PCM_BYTES, WavEncoder.maxPcmBytesForDuration(120_000L))
        assertEquals("超过 120 秒的上限应封顶", WavEncoder.MAX_PCM_BYTES, WavEncoder.maxPcmBytesForDuration(999_999L))
        assertEquals(0, WavEncoder.maxPcmBytesForDuration(0L))
        assertEquals(0, WavEncoder.maxPcmBytesForDuration(-5L))

        assertFalse(WavEncoder.reachedLimit(WavEncoder.PRO_MAX_PCM_BYTES - 1, 60_000L))
        assertTrue(WavEncoder.reachedLimit(WavEncoder.PRO_MAX_PCM_BYTES, 60_000L))
        assertTrue(WavEncoder.reachedLimit(WavEncoder.PRO_MAX_PCM_BYTES + 2, 60_000L))
        // 默认（自备 Key / 本地）仍为 120 秒：60 秒 PCM 不应触发。
        assertFalse(WavEncoder.reachedLimit(WavEncoder.PRO_MAX_PCM_BYTES))
    }

    // -----------------------------------------------------------------------
    // 语音文本与计时
    // -----------------------------------------------------------------------

    @Test
    fun `voice text appends without auto sending and handles spacing`() {
        assertEquals("你好", VoiceText.append("", "  你好  "))
        assertEquals("", VoiceText.append("", "   "))
        assertEquals("请解释贝叶斯定理", VoiceText.append("请解释", "贝叶斯定理"))
        assertEquals("explain bayes", VoiceText.append("explain", "bayes"))
        assertEquals("请解释 Bayes", VoiceText.append("请解释", "Bayes"))
        assertEquals("已有空格 你好", VoiceText.append("已有空格 ", "你好"))
        assertEquals("第一行\n第二行", VoiceText.append("第一行\n", "第二行"))
        assertEquals("保持原样", VoiceText.append("保持原样", ""))
    }

    @Test
    fun `elapsed format is mm ss`() {
        assertEquals("0:00", VoiceText.formatElapsed(0))
        assertEquals("0:05", VoiceText.formatElapsed(5_000))
        assertEquals("0:09", VoiceText.formatElapsed(9_999))
        assertEquals("1:01", VoiceText.formatElapsed(61_000))
        assertEquals("1:59", VoiceText.formatElapsed(119_999))
        assertEquals("2:00", VoiceText.formatElapsed(120_000))
    }

    // -----------------------------------------------------------------------
    // ASR Key 解析与 vault 键映射
    // -----------------------------------------------------------------------

    private fun settings(
        provider: ProviderPreset = ProviderPreset.DEEPSEEK,
        apiKey: String = "",
        asrKey: String = "",
    ) = ModelSettings(provider = provider, apiKey = apiKey, deepseekAsrKey = asrKey)

    @Test
    fun `deepseek provider reuses model key and falls back to asr key`() {
        assertEquals("sk-deepseek", AsrKeys.resolve(settings(apiKey = "sk-deepseek")))
        // DeepSeek 模型 Key 优先；独立 ASR Key 只在其为空时使用
        assertEquals("sk-deepseek", AsrKeys.resolve(settings(apiKey = "sk-deepseek", asrKey = "sk-asr")))
        assertEquals("sk-asr", AsrKeys.resolve(settings(apiKey = "", asrKey = "sk-asr")))
        assertNull(AsrKeys.resolve(settings(apiKey = "", asrKey = "")))
    }

    @Test
    fun `other providers require separate asr key`() {
        assertNull(AsrKeys.resolve(settings(provider = ProviderPreset.OPENAI, apiKey = "sk-openai")))
        assertEquals("sk-asr", AsrKeys.resolve(settings(provider = ProviderPreset.OPENAI, apiKey = "sk-openai", asrKey = "sk-asr")))
        assertEquals("sk-asr", AsrKeys.resolve(settings(provider = ProviderPreset.CUSTOM, apiKey = "", asrKey = "sk-asr")))
        assertEquals("  sk-asr  ".trim(), AsrKeys.resolve(settings(provider = ProviderPreset.QWEN, asrKey = "  sk-asr  ")))
    }

    @Test
    fun `local vault keys map provider key names and deepseek asr alias`() {
        assertEquals(
            mapOf("DEEPSEEK_API_KEY" to "sk-ds"),
            AsrKeys.localVaultKeys(settings(provider = ProviderPreset.DEEPSEEK, apiKey = "sk-ds")),
        )
        // DeepSeek 模型 Key 存在时忽略独立 ASR Key（DEEPSEEK_API_KEY 只保留模型 Key）
        assertEquals(
            mapOf("DEEPSEEK_API_KEY" to "sk-ds"),
            AsrKeys.localVaultKeys(settings(provider = ProviderPreset.DEEPSEEK, apiKey = "sk-ds", asrKey = "sk-asr")),
        )
        // DeepSeek 模型 Key 为空时，独立 ASR Key 映射到 DEEPSEEK_API_KEY
        assertEquals(
            mapOf("DEEPSEEK_API_KEY" to "sk-asr"),
            AsrKeys.localVaultKeys(settings(provider = ProviderPreset.DEEPSEEK, apiKey = "", asrKey = "sk-asr")),
        )
        assertEquals(
            mapOf("OPENAI_API_KEY" to "sk-openai", "DEEPSEEK_API_KEY" to "sk-asr"),
            AsrKeys.localVaultKeys(settings(provider = ProviderPreset.OPENAI, apiKey = "sk-openai", asrKey = "sk-asr")),
        )
        assertEquals(
            mapOf("CUSTOM_OPENAI_API_KEY" to "sk-local"),
            AsrKeys.localVaultKeys(settings(provider = ProviderPreset.CUSTOM, apiKey = "sk-local")),
        )
        assertEquals(
            mapOf("MOONSHOT_API_KEY" to "sk-kimi"),
            AsrKeys.localVaultKeys(settings(provider = ProviderPreset.KIMI, apiKey = "sk-kimi")),
        )
        assertEquals(emptyMap<String, String>(), AsrKeys.localVaultKeys(settings(provider = ProviderPreset.OPENAI, apiKey = "")))
    }

    @Test
    fun `api key names cover all providers`() {
        assertEquals("DEEPSEEK_API_KEY", ApiKeyNames.forProvider(ProviderPreset.DEEPSEEK))
        assertEquals("OPENAI_API_KEY", ApiKeyNames.forProvider(ProviderPreset.OPENAI))
        assertEquals("MOONSHOT_API_KEY", ApiKeyNames.forProvider(ProviderPreset.KIMI))
        assertEquals("DASHSCOPE_API_KEY", ApiKeyNames.forProvider(ProviderPreset.QWEN))
        assertEquals("ZHIPU_API_KEY", ApiKeyNames.forProvider(ProviderPreset.ZHIPU))
        assertEquals("SILICONFLOW_API_KEY", ApiKeyNames.forProvider(ProviderPreset.SILICONFLOW))
        assertEquals("CUSTOM_OPENAI_API_KEY", ApiKeyNames.forProvider(ProviderPreset.CUSTOM))
        assertEquals(ProviderPreset.KIMI, ApiKeyNames.providerForKey("MOONSHOT_API_KEY"))
        assertNull(ApiKeyNames.providerForKey("UNKNOWN_KEY"))
        assertNotNull(ApiKeyNames.forProvider(ProviderPreset.OPENAI))
    }
}
