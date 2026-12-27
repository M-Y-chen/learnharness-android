package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.ModelSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsAndUrlTest {

    // -----------------------------------------------------------------------
    // BaseUrl 规范化
    // -----------------------------------------------------------------------

    @Test
    fun `normalizes trailing slashes and whitespace`() {
        assertEquals("https://api.deepseek.com", BaseUrl.normalize("  https://api.deepseek.com/  "))
        assertEquals("https://api.openai.com/v1", BaseUrl.normalize("https://api.openai.com/v1/"))
        assertEquals("https://dashscope.aliyuncs.com/compatible-mode/v1", BaseUrl.normalize("https://dashscope.aliyuncs.com/compatible-mode/v1///"))
    }

    @Test
    fun `strips accidentally pasted endpoint suffixes`() {
        assertEquals("https://api.openai.com/v1", BaseUrl.normalize("https://api.openai.com/v1/chat/completions"))
        assertEquals("https://api.openai.com/v1", BaseUrl.normalize("https://api.openai.com/v1/chat/completions/"))
        assertEquals("https://api.openai.com/v1", BaseUrl.normalize("https://api.openai.com/v1/models"))
        assertEquals("https://api.deepseek.com", BaseUrl.normalize("https://api.deepseek.com/chat/completions"))
    }

    @Test
    fun `adds default scheme`() {
        assertEquals("https://api.deepseek.com", BaseUrl.normalize("api.deepseek.com"))
        assertEquals("https://api.deepseek.com/v1", BaseUrl.normalize("api.deepseek.com/v1"))
        assertEquals("http://localhost:11434/v1", BaseUrl.normalize("localhost:11434/v1"))
        assertEquals("http://127.0.0.1:8080/v1", BaseUrl.normalize("127.0.0.1:8080/v1"))
        assertEquals("http://10.0.2.2:11434/v1", BaseUrl.normalize("10.0.2.2:11434/v1"))
        assertEquals("http://192.168.1.20:8000/v1", BaseUrl.normalize("192.168.1.20:8000/v1"))
        assertEquals("http://172.20.0.5:8000/v1", BaseUrl.normalize("172.20.0.5:8000/v1"))
        assertEquals("https://172.32.0.5/v1", BaseUrl.normalize("172.32.0.5/v1"))
    }

    @Test
    fun `rejects invalid values`() {
        assertNull(BaseUrl.normalize(""))
        assertNull(BaseUrl.normalize("   "))
        assertNull(BaseUrl.normalize("ftp://example.com/v1"))
        assertNull(BaseUrl.normalize("not a url"))
        assertNull(BaseUrl.normalize("https://"))
        assertNull(BaseUrl.normalize("https://user:pass@example.com/v1"))
        assertNull(BaseUrl.normalize("https://example.com/v1?x=1"))
        assertNull(BaseUrl.normalize("https://example.com/v1#frag"))
        assertNull(BaseUrl.normalize("http://exa mple.com"))
    }

    @Test
    fun `builds endpoints`() {
        assertEquals("https://api.openai.com/v1/chat/completions", BaseUrl.chatEndpoint("https://api.openai.com/v1/"))
        assertEquals("https://api.openai.com/v1/models", BaseUrl.modelsEndpoint("https://api.openai.com/v1"))
        assertEquals("http://localhost:11434/v1/chat/completions", BaseUrl.chatEndpoint("localhost:11434/v1"))
    }

    @Test
    fun `validate returns Chinese messages or null`() {
        assertNull(BaseUrl.validate("https://api.deepseek.com"))
        assertEquals("请输入 Base URL", BaseUrl.validate("   "))
        assertTrue(BaseUrl.validate("https://")!!.contains("格式不正确"))
        assertTrue(BaseUrl.validate("not a url")!!.contains("空格"))
        assertTrue(BaseUrl.validate("https://exa mple.com")!!.contains("空格"))
    }

    // -----------------------------------------------------------------------
    // 预设
    // -----------------------------------------------------------------------

    @Test
    fun `all presets are valid https base urls with suggested models`() {
        for (preset in ProviderPreset.entries) {
            if (preset.isCustom) {
                assertTrue(preset.defaultBaseUrl.isEmpty())
                assertTrue(preset.suggestedModels.isEmpty())
            } else {
                assertNotNull("preset ${preset.name} base url", BaseUrl.normalize(preset.defaultBaseUrl))
                assertEquals(
                    "preset ${preset.name} should be stored normalized",
                    preset.defaultBaseUrl,
                    BaseUrl.normalize(preset.defaultBaseUrl),
                )
                assertTrue("preset ${preset.name} should use https", preset.defaultBaseUrl.startsWith("https://"))
                assertTrue("preset ${preset.name} needs suggested models", preset.suggestedModels.isNotEmpty())
                assertEquals(preset.suggestedModels.first(), preset.defaultModel)
                assertTrue(preset.label.isNotBlank())
            }
        }
    }

    @Test
    fun `all expected providers are present`() {
        val labels = ProviderPreset.entries.map { it.label }
        assertTrue(labels.any { it.contains("DeepSeek") })
        assertTrue(labels.any { it.contains("通义千问") })
        assertTrue(labels.any { it.contains("Kimi") })
        assertTrue(labels.any { it.contains("智谱") })
        assertTrue(labels.any { it.contains("硅基流动") })
        assertTrue(labels.any { it.contains("OpenAI") })
        assertTrue(labels.any { it == "自定义" })
        assertEquals(ProviderPreset.DEEPSEEK, ProviderPreset.fromName("DEEPSEEK"))
        assertEquals(ProviderPreset.DEEPSEEK, ProviderPreset.fromName("UNKNOWN"))
        assertEquals(ProviderPreset.DEEPSEEK, ProviderPreset.fromName(null))
    }

    // -----------------------------------------------------------------------
    // 设置校验与规范化
    // -----------------------------------------------------------------------

    @Test
    fun `configured requires key for presets but not for custom`() {
        assertFalse(ModelSettings().isConfigured)
        assertTrue(ModelSettings(apiKey = "sk-test").isConfigured)
        assertFalse(ModelSettings(apiKey = "  ").isConfigured)
        assertFalse(ModelSettings(baseUrl = "", apiKey = "sk").isConfigured)
        assertFalse(ModelSettings(model = " ", apiKey = "sk").isConfigured)

        val custom = ModelSettings(provider = ProviderPreset.CUSTOM, baseUrl = "http://localhost:11434/v1", model = "qwen2.5", apiKey = "")
        assertTrue(custom.isConfigured)
        val customNoBase = ModelSettings(provider = ProviderPreset.CUSTOM, baseUrl = "", model = "qwen2.5")
        assertFalse(customNoBase.isConfigured)
    }

    @Test
    fun `normalized trims values strips bearer prefix and normalizes url`() {
        val settings = ModelSettings(
            provider = ProviderPreset.OPENAI,
            baseUrl = " https://api.openai.com/v1/chat/completions/ ",
            model = " gpt-4o-mini ",
            apiKey = "  Bearer sk-abc123  ",
        ).normalized()
        assertEquals("https://api.openai.com/v1", settings.baseUrl)
        assertEquals("gpt-4o-mini", settings.model)
        assertEquals("sk-abc123", settings.apiKey)
        assertEquals("sk-plain", ModelSettings.normalizeApiKey("  sk-plain "))
        assertEquals("sk-abc", ModelSettings.normalizeApiKey("Bearer sk-abc"))
        assertEquals("", ModelSettings.normalizeApiKey("   "))
    }

    @Test
    fun `validator reports field errors`() {
        val blankAll = SettingsValidator.validate(ProviderPreset.DEEPSEEK, "", "", "")
        assertFalse(blankAll.isValid)
        assertNotNull(blankAll.baseUrlError)
        assertNotNull(blankAll.modelError)
        assertNotNull(blankAll.apiKeyError)

        val badUrl = SettingsValidator.validate(ProviderPreset.DEEPSEEK, "ftp://x", "deepseek-chat", "sk")
        assertNotNull(badUrl.baseUrlError)
        assertNull(badUrl.modelError)
        assertNull(badUrl.apiKeyError)

        val ok = SettingsValidator.validate(ProviderPreset.DEEPSEEK, "https://api.deepseek.com", "deepseek-chat", "sk")
        assertTrue(ok.isValid)

        val customOk = SettingsValidator.validate(ProviderPreset.CUSTOM, "http://localhost:11434/v1", "llama3", "")
        assertTrue(customOk.isValid)
        val customBad = SettingsValidator.validate(ProviderPreset.CUSTOM, "localhost:11434/v1", "llama3", "")
        assertTrue(customBad.isValid)
        assertTrue(BaseUrl.validate("localhost:11434/v1") == null)

        val presetNoKey = SettingsValidator.validate(ProviderPreset.OPENAI, "https://api.openai.com/v1", "gpt-4o-mini", "  ")
        assertNotNull(presetNoKey.apiKeyError)
        assertTrue(presetNoKey.apiKeyError!!.contains("自定义"))

        val blankModel = SettingsValidator.validate(ProviderPreset.OPENAI, "https://api.openai.com/v1", " ", "sk")
        assertNotNull(blankModel.modelError)
    }
}
