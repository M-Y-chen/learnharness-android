package com.mychen.learnharness.voice

import android.content.Context

/**
 * 本机「语音输入」总开关偏好（仅保存在本机，不进入 ModelSettings / 云同步 / API Key 保险库）。
 *
 * - [userSet] = false（从未手动切换）：开关默认跟随当前是否高级教师（`ProTier.isPro(settings)`）；
 * - [userSet] = true：以用户手动选择 [enabled] 为准，之后切换老师/Pro 不再自动改变。
 */
data class VoiceInputPreference(
    val userSet: Boolean = false,
    val enabled: Boolean = false,
)

interface VoiceSettingsStore {
    fun load(): VoiceInputPreference
    fun save(preference: VoiceInputPreference)
    fun clear()
}

/** SharedPreferences 实现（MODE_PRIVATE；不参与系统备份与账号同步）。 */
class SharedPreferencesVoiceSettingsStore(context: Context) : VoiceSettingsStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): VoiceInputPreference = VoiceInputPreference(
        userSet = prefs.getBoolean(KEY_USER_SET, false),
        enabled = prefs.getBoolean(KEY_ENABLED, false),
    )

    override fun save(preference: VoiceInputPreference) {
        prefs.edit()
            .putBoolean(KEY_USER_SET, preference.userSet)
            .putBoolean(KEY_ENABLED, preference.enabled)
            .apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "qingxue_voice"
        private const val KEY_USER_SET = "user_set"
        private const val KEY_ENABLED = "enabled"
    }
}

/** 测试/纯 JVM 场景的内存实现。 */
class InMemoryVoiceSettingsStore(
    initial: VoiceInputPreference = VoiceInputPreference(),
) : VoiceSettingsStore {
    var preference: VoiceInputPreference = initial
        private set

    override fun load(): VoiceInputPreference = preference

    override fun save(preference: VoiceInputPreference) {
        this.preference = preference
    }

    override fun clear() {
        preference = VoiceInputPreference()
    }
}
