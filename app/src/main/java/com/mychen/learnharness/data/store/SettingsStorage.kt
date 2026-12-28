package com.mychen.learnharness.data.store

import android.content.Context
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset

/** 设置的持久化抽象（生产实现为 SharedPreferences；单元测试使用内存实现）。 */
interface SettingsStorage {
    fun load(): ModelSettings
    fun save(settings: ModelSettings)
    fun clear()
}

/**
 * 模型设置存储于应用私有 SharedPreferences（MODE_PRIVATE），不参与系统备份（allowBackup=false）。
 * 说明：API Key 以明文保存在应用沙箱内，未额外加密；应用不会记录或上传它。
 */
class SharedPreferencesSettingsStorage(context: Context) : SettingsStorage {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): ModelSettings {
        val provider = ProviderPreset.fromName(prefs.getString(KEY_PROVIDER, null))
        val baseUrl = prefs.getString(KEY_BASE_URL, null)
            ?.takeIf { it.isNotBlank() }
            ?: provider.defaultBaseUrl
        val model = prefs.getString(KEY_MODEL, null)
            ?.takeIf { it.isNotBlank() }
            ?: provider.defaultModel
        val apiKey = prefs.getString(KEY_API_KEY, null).orEmpty()
        val deepseekAsrKey = prefs.getString(KEY_ASR_API_KEY, null).orEmpty()
        val savedAt = prefs.getLong(KEY_SAVED_AT, 0L)
        return ModelSettings(
            provider = provider,
            baseUrl = baseUrl,
            model = model,
            apiKey = apiKey,
            deepseekAsrKey = deepseekAsrKey,
            savedAt = savedAt,
        )
    }

    override fun save(settings: ModelSettings) {
        prefs.edit()
            .putString(KEY_PROVIDER, settings.provider.name)
            .putString(KEY_BASE_URL, settings.baseUrl)
            .putString(KEY_MODEL, settings.model)
            .putString(KEY_API_KEY, settings.apiKey)
            .putString(KEY_ASR_API_KEY, settings.deepseekAsrKey)
            .putLong(KEY_SAVED_AT, settings.savedAt)
            .apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        // applicationId 为 com.mychen.qingxue，数据目录独立；内部 prefs 名保留 qingxue_settings。
        const val PREFS_NAME = "qingxue_settings"
        const val KEY_PROVIDER = "provider"
        const val KEY_BASE_URL = "base_url"
        const val KEY_MODEL = "model"
        const val KEY_API_KEY = "api_key"
        const val KEY_ASR_API_KEY = "deepseek_asr_key"
        const val KEY_SAVED_AT = "saved_at"
    }
}
