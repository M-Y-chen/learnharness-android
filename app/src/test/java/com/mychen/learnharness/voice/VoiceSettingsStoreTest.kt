package com.mychen.learnharness.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** 本机「语音输入」开关偏好持久化（默认 userSet=false；重启后恢复手动选择）。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VoiceSettingsStoreTest {

    @Test
    fun `fresh install has no manual preference so default follows pro tier`() {
        val store = SharedPreferencesVoiceSettingsStore(RuntimeEnvironment.getApplication())
        store.clear()
        val loaded = store.load()
        assertFalse(loaded.userSet)
        assertFalse(loaded.enabled)
    }

    @Test
    fun `manual preference survives new store instance and can be cleared`() {
        val app = RuntimeEnvironment.getApplication()
        val store = SharedPreferencesVoiceSettingsStore(app)
        store.clear()

        store.save(VoiceInputPreference(userSet = true, enabled = true))
        val reopened = SharedPreferencesVoiceSettingsStore(app).load()
        assertEquals(VoiceInputPreference(userSet = true, enabled = true), reopened)

        store.save(VoiceInputPreference(userSet = true, enabled = false))
        assertEquals(
            VoiceInputPreference(userSet = true, enabled = false),
            SharedPreferencesVoiceSettingsStore(app).load(),
        )

        store.clear()
        assertEquals(VoiceInputPreference(), SharedPreferencesVoiceSettingsStore(app).load())
    }

    @Test
    fun `in memory store mirrors shared preferences semantics`() {
        val store = InMemoryVoiceSettingsStore()
        assertEquals(VoiceInputPreference(), store.load())
        store.save(VoiceInputPreference(userSet = true, enabled = true))
        assertEquals(VoiceInputPreference(true, true), store.load())
        assertEquals(VoiceInputPreference(true, true), store.preference)
        store.clear()
        assertEquals(VoiceInputPreference(), store.load())
    }
}
