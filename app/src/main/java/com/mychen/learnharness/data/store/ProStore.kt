package com.mychen.learnharness.data.store

import android.content.Context
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset

/**
 * 理阶 Pro 的本机凭证与「启用 Pro 前的模型设置」回退快照。
 *
 * - Pro 凭证（`ljpro_...`）只保存在本机私有存储，不进入 qingxue_settings、android.settings 同步或 API Key 保险库；
 * - 回退快照用于「切回原设置」，保留原服务商/Base URL/模型/API Key（用户启用 Pro 前的配置）。
 */
interface ProStore {
    fun token(): String?
    fun saveToken(token: String)
    fun fallbackSettings(): ModelSettings?
    fun saveFallbackSettings(settings: ModelSettings)
    fun clearFallbackSettings()
    fun clearAll()
}

/** SharedPreferences 实现（MODE_PRIVATE；不参与系统备份）。 */
class SharedPreferencesProStore(context: Context) : ProStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun token(): String? =
        prefs.getString(KEY_TOKEN, null)?.trim()?.takeIf { it.isNotBlank() }

    override fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token.trim()).apply()
    }

    override fun fallbackSettings(): ModelSettings? {
        if (!prefs.getBoolean(KEY_FALLBACK_PRESENT, false)) return null
        val baseUrl = prefs.getString(KEY_FB_BASE_URL, null)?.takeIf { it.isNotBlank() } ?: return null
        val model = prefs.getString(KEY_FB_MODEL, null)?.takeIf { it.isNotBlank() } ?: return null
        return ModelSettings(
            provider = ProviderPreset.fromName(prefs.getString(KEY_FB_PROVIDER, null)),
            baseUrl = baseUrl,
            model = model,
            apiKey = prefs.getString(KEY_FB_API_KEY, "").orEmpty(),
            deepseekAsrKey = prefs.getString(KEY_FB_ASR_KEY, "").orEmpty(),
            savedAt = prefs.getLong(KEY_FB_SAVED_AT, 0L),
        )
    }

    override fun saveFallbackSettings(settings: ModelSettings) {
        prefs.edit()
            .putBoolean(KEY_FALLBACK_PRESENT, true)
            .putString(KEY_FB_PROVIDER, settings.provider.name)
            .putString(KEY_FB_BASE_URL, settings.baseUrl)
            .putString(KEY_FB_MODEL, settings.model)
            .putString(KEY_FB_API_KEY, settings.apiKey)
            .putString(KEY_FB_ASR_KEY, settings.deepseekAsrKey)
            .putLong(KEY_FB_SAVED_AT, settings.savedAt)
            .apply()
    }

    override fun clearFallbackSettings() {
        prefs.edit()
            .remove(KEY_FALLBACK_PRESENT)
            .remove(KEY_FB_PROVIDER)
            .remove(KEY_FB_BASE_URL)
            .remove(KEY_FB_MODEL)
            .remove(KEY_FB_API_KEY)
            .remove(KEY_FB_ASR_KEY)
            .remove(KEY_FB_SAVED_AT)
            .apply()
    }

    override fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        // 内部 prefs 名沿用 qingxue_ 技术标识；不参与账号云同步。
        const val PREFS_NAME = "qingxue_pro"
        private const val KEY_TOKEN = "pro_token"
        private const val KEY_FALLBACK_PRESENT = "fallback_present"
        private const val KEY_FB_PROVIDER = "fallback_provider"
        private const val KEY_FB_BASE_URL = "fallback_base_url"
        private const val KEY_FB_MODEL = "fallback_model"
        private const val KEY_FB_API_KEY = "fallback_api_key"
        private const val KEY_FB_ASR_KEY = "fallback_asr_key"
        private const val KEY_FB_SAVED_AT = "fallback_saved_at"
    }
}

/** 测试/无 Android 依赖场景使用的内存实现。 */
class InMemoryProStore(
    initialToken: String? = null,
    initialFallback: ModelSettings? = null,
) : ProStore {
    private var savedToken: String? = initialToken
    private var fallback: ModelSettings? = initialFallback

    override fun token(): String? = savedToken
    override fun saveToken(token: String) { savedToken = token.trim() }
    override fun fallbackSettings(): ModelSettings? = fallback
    override fun saveFallbackSettings(settings: ModelSettings) { fallback = settings }
    override fun clearFallbackSettings() { fallback = null }
    override fun clearAll() { savedToken = null; fallback = null }
}
