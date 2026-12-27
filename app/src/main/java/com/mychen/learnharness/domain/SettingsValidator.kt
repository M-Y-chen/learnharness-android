package com.mychen.learnharness.domain

/** 设置表单校验结果；字段为 null 表示通过。 */
data class SettingsValidation(
    val baseUrlError: String? = null,
    val modelError: String? = null,
    val apiKeyError: String? = null,
) {
    val isValid: Boolean
        get() = baseUrlError == null && modelError == null && apiKeyError == null
}

object SettingsValidator {

    fun validate(
        provider: ProviderPreset,
        baseUrl: String,
        model: String,
        apiKey: String,
    ): SettingsValidation {
        val baseUrlError = BaseUrl.validate(baseUrl)
        val modelError = if (model.trim().isEmpty()) "请输入模型名称" else null
        val key = apiKey.trim()
        val apiKeyError = if (key.isEmpty() && provider != ProviderPreset.CUSTOM) {
            "请输入 API Key（本地免鉴权服务请选择「自定义」）"
        } else {
            null
        }
        return SettingsValidation(
            baseUrlError = baseUrlError,
            modelError = modelError,
            apiKeyError = apiKeyError,
        )
    }
}
