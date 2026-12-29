package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.ModelSettings
import java.security.SecureRandom

/**
 * 发布者提供的免费体验模型（2026-12-29）。
 *
 * 客户端不持有上游 Key：首次启动且用户尚未配置任何服务商时，自动把「自定义」
 * 服务指向发布者 Supabase Edge Function 的 free-llm 代理（URL 含随机安装 ID）。
 * 上游 Key 只在 Supabase Secrets；代理按安装 ID + IP + 全局限额。
 * 用户之后仍可在设置中改成自己的服务商/Key。
 */
object FreeTier {
    const val MODEL = "glm-4.5-flash"
    const val LABEL = "免费体验"

    private const val PATH = "/functions/v1/free-llm/v1/dev/"
    private val INSTALL_ID = Regex("^[A-Za-z0-9_-]{16,64}$")

    /** 代理 Base URL；安装 ID 是随机标识，不是密钥。 */
    fun baseUrl(supabaseUrl: String, installId: String): String =
        supabaseUrl.trim().trimEnd('/') + PATH + installId

    fun installIdFrom(baseUrl: String): String? {
        val idx = baseUrl.indexOf(PATH)
        if (idx < 0) return null
        val rest = baseUrl.substring(idx + PATH.length)
        if (rest.any { it == '/' || it == '?' || it == '#' }) return null
        return rest.takeIf { INSTALL_ID.matches(it) }
    }

    fun isFreeBaseUrl(baseUrl: String): Boolean = installIdFrom(baseUrl) != null

    fun isFree(settings: ModelSettings): Boolean =
        settings.provider == ProviderPreset.CUSTOM && isFreeBaseUrl(settings.baseUrl)

    fun newInstallId(random: SecureRandom = SecureRandom()): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * 新安装默认免费体验：仅当设置从未保存过（savedAt == 0）且 Supabase 项目地址有效时
     * 返回种子设置；已有设置（哪怕没有 Key）不覆盖，用户可在设置里自行选择。
     */
    fun provision(
        loaded: ModelSettings,
        supabaseUrl: String,
        nowMs: Long,
        random: SecureRandom = SecureRandom(),
    ): ModelSettings? {
        val url = supabaseUrl.trim()
        if (loaded.savedAt > 0L) return null
        if (!(url.startsWith("https://") || url.startsWith("http://localhost") || url.startsWith("http://127.0.0.1"))) return null
        val installId = newInstallId(random)
        return ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = baseUrl(url, installId),
            model = MODEL,
            apiKey = "",
            deepseekAsrKey = "",
            savedAt = nowMs,
        )
    }
}
