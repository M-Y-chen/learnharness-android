package com.mychen.learnharness.vault

import com.mychen.learnharness.domain.ProviderPreset

/**
 * API Key 在端到端加密保险库（account.secrets）里的 canonical 键名，与桌面端 `auth.json` 环境变量名一致。
 * 该命名是跨端契约，不随应用品牌改名（信封 AAD 同样保留 learnharness-api-keys-v1）。
 */
object ApiKeyNames {
    const val DEEPSEEK = "DEEPSEEK_API_KEY"
    const val OPENAI = "OPENAI_API_KEY"
    const val MOONSHOT = "MOONSHOT_API_KEY"
    const val DASHSCOPE = "DASHSCOPE_API_KEY"
    const val ZHIPU = "ZHIPU_API_KEY"
    const val SILICONFLOW = "SILICONFLOW_API_KEY"
    const val CUSTOM_OPENAI = "CUSTOM_OPENAI_API_KEY"

    fun forProvider(provider: ProviderPreset): String = when (provider) {
        ProviderPreset.DEEPSEEK -> DEEPSEEK
        ProviderPreset.OPENAI -> OPENAI
        ProviderPreset.KIMI -> MOONSHOT
        ProviderPreset.QWEN -> DASHSCOPE
        ProviderPreset.ZHIPU -> ZHIPU
        ProviderPreset.SILICONFLOW -> SILICONFLOW
        ProviderPreset.CUSTOM -> CUSTOM_OPENAI
    }

    /** 反向映射：vault 里某个 canonical key 对应哪个安卓模型服务商（用于恢复当前服务商 Key）。 */
    fun providerForKey(keyName: String): ProviderPreset? =
        ProviderPreset.entries.firstOrNull { forProvider(it) == keyName }
}
