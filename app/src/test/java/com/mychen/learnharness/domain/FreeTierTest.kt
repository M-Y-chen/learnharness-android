package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.ModelSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeTierTest {
    private val supabase = "https://example.supabase.co"
    private val id = "0123456789abcdef0123456789abcdef"

    @Test
    fun `base url carries random install id and is recognized as free tier`() {
        val url = FreeTier.baseUrl("$supabase/", id)
        assertEquals("$supabase/functions/v1/free-llm/v1/dev/$id", url)
        assertEquals(id, FreeTier.installIdFrom(url))
        assertTrue(FreeTier.isFreeBaseUrl(url))
        assertFalse(FreeTier.isFreeBaseUrl("https://api.deepseek.com"))
        assertNull(FreeTier.installIdFrom("$supabase/functions/v1/free-llm/v1/dev/short"))
        assertNull(FreeTier.installIdFrom("$supabase/functions/v1/free-llm/v1/dev/$id/extra"))
    }

    @Test
    fun `fresh install is provisioned as keyless custom free provider`() {
        val seeded = FreeTier.provision(ModelSettings(), supabase, 123L)
        assertNotNull(seeded)
        val s = seeded!!
        assertEquals(ProviderPreset.CUSTOM, s.provider)
        assertEquals(FreeTier.MODEL, s.model)
        assertEquals("", s.apiKey)
        assertEquals(123L, s.savedAt)
        assertTrue(s.isConfigured)
        assertTrue(FreeTier.isFree(s))
        assertTrue(s.baseUrl.startsWith("$supabase/functions/v1/free-llm/v1/dev/"))
    }

    @Test
    fun `existing settings and missing supabase url are never overwritten`() {
        assertNull(FreeTier.provision(ModelSettings(savedAt = 5L), supabase, 123L))
        assertNull(FreeTier.provision(ModelSettings(apiKey = "sk-user", savedAt = 9L), supabase, 123L))
        assertNull(FreeTier.provision(ModelSettings(), "", 123L))
        assertNull(FreeTier.provision(ModelSettings(), "ftp://example.com", 123L))
    }

    @Test
    fun `install ids are 32 lowercase hex characters`() {
        val generated = FreeTier.newInstallId()
        assertTrue(Regex("^[a-f0-9]{32}$").matches(generated))
        assertEquals(32, generated.length)
    }
}
