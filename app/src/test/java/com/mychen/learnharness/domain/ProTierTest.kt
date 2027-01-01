package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.ModelSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProTierTest {

    private val supabase = "https://proj.supabase.co"

    @Test
    fun `base urls point at the publisher pro endpoints`() {
        assertEquals(
            "https://proj.supabase.co/functions/v1/pro-llm/v1",
            ProTier.baseUrl(" https://proj.supabase.co/ "),
        )
        assertEquals(
            "https://proj.supabase.co/functions/v1/pro-account",
            ProTier.accountUrl(supabase),
        )
        assertEquals(ProTier.baseUrl(supabase), ProTier.expectedBaseUrl(supabase))
        assertEquals(
            "https://proj.supabase.co/functions/v1/pro-llm/v1/tools/asr",
            ProTier.asrUrl(" https://proj.supabase.co/ "),
        )
        assertNull(ProTier.expectedBaseUrl("   "))
    }

    @Test
    fun `pro detection requires custom provider and managed pro base url`() {
        val pro = ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = ProTier.baseUrl(supabase),
            model = ProTier.MODEL,
            apiKey = "",
        )
        assertTrue(ProTier.isProBaseUrl("${pro.baseUrl}/"))
        assertTrue(ProTier.isPro(pro))

        assertFalse(ProTier.isPro(pro.copy(provider = ProviderPreset.DEEPSEEK)))
        assertFalse(ProTier.isPro(pro.copy(baseUrl = "https://api.deepseek.com")))
        assertFalse(ProTier.isProBaseUrl("https://example.com/functions/v1/pro-llm/v1x"))
        // free tier base url must not be mistaken for Pro
        assertFalse(ProTier.isPro(pro.copy(baseUrl = FreeTier.baseUrl(supabase, "0123456789abcdef0123456789abcdef"))))
    }

    @Test
    fun `managed pro settings leave api key empty and keep model`() {
        val settings = ProTier.settings(supabase, 1234L)
        assertEquals(ProviderPreset.CUSTOM, settings.provider)
        assertEquals(ProTier.baseUrl(supabase), settings.baseUrl)
        assertEquals("deepseek-v4-pro", settings.model)
        assertEquals("", settings.apiKey)
        assertEquals("", settings.deepseekAsrKey)
        assertEquals(1234L, settings.savedAt)
        assertTrue(ProTier.isPro(settings))
    }

    @Test
    fun `managed pro settings can carry user own deepseek asr key`() {
        val settings = ProTier.settings(supabase, 1234L, deepseekAsrKey = "sk-asr-mine")
        assertEquals("sk-asr-mine", settings.deepseekAsrKey)
        assertEquals("", settings.apiKey)
        assertTrue(ProTier.isPro(settings))
    }
}
