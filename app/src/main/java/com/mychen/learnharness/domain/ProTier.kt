package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.ModelSettings

/**
 * 理阶 Pro（发布者托管的 DeepSeek `deepseek-v4-pro`）。
 *
 * 与免费体验一样，客户端不持有上游 Key；Pro 凭证由账号兑换/开通后签发，保存在独立的
 * ProStore 中（不进入 ModelSettings.apiKey、设置云同步或 API Key 保险库）。
 * 仅当 Base URL 精确指向发布者托管的 Pro 代理时，OpenAiClient 才注入 Pro 凭证。
 */
object ProTier {
    const val MODEL = "deepseek-v4-pro"
    const val LABEL = "理阶 Pro"

    /** 模型接口 Base URL 后缀（OpenAiClient 再拼接 /chat/completions 与 /models）。 */
    const val PATH = "/functions/v1/pro-llm/v1"

    /** Pro 语音识别路径（在 Pro 模型 Base URL 后拼接 /tools/asr）。 */
    const val ASR_PATH = "/tools/asr"

    /** Pro 语音单次时长上限（秒）；服务端也会校验。 */
    const val ASR_MAX_SECONDS = 60

    /** 账号状态/兑换接口路径。 */
    const val ACCOUNT_PATH = "/functions/v1/pro-account"

    fun baseUrl(supabaseUrl: String): String =
        supabaseUrl.trim().trimEnd('/') + PATH

    /** Pro 语音 ASR 接口地址：`{SUPABASE_URL}/functions/v1/pro-llm/v1/tools/asr`。 */
    fun asrUrl(supabaseUrl: String): String =
        baseUrl(supabaseUrl).trimEnd('/') + ASR_PATH

    fun accountUrl(supabaseUrl: String): String =
        supabaseUrl.trim().trimEnd('/') + ACCOUNT_PATH

    /** 当前构建配置对应的 Pro 模型 Base URL；未配置 Supabase 时为 null。 */
    fun expectedBaseUrl(supabaseUrl: String): String? =
        supabaseUrl.trim().takeIf { it.isNotBlank() }?.trimEnd('/')?.let { "$it$PATH" }

    fun isProBaseUrl(baseUrl: String): Boolean =
        baseUrl.trim().trimEnd('/').endsWith(PATH, ignoreCase = true)

    fun isPro(settings: ModelSettings): Boolean =
        settings.provider == ProviderPreset.CUSTOM && isProBaseUrl(settings.baseUrl)

    fun settings(
        supabaseUrl: String,
        nowMs: Long,
        /** 携带用户已填的独立 DeepSeek 语音识别 Key，避免启用 Pro 时丢失自备 Key。 */
        deepseekAsrKey: String = "",
    ): ModelSettings = ModelSettings(
        provider = ProviderPreset.CUSTOM,
        baseUrl = baseUrl(supabaseUrl),
        model = MODEL,
        apiKey = "",
        deepseekAsrKey = deepseekAsrKey,
        savedAt = nowMs,
    )
}
