package com.mychen.learnharness.domain

/**
 * 模型服务预设：选中后自动填充 Base URL 与常用模型建议（模型名仍可手动修改）。
 * 预设只是便利，不包含任何密钥。
 */
enum class ProviderPreset(
    val label: String,
    val defaultBaseUrl: String,
    val suggestedModels: List<String>,
) {
    DEEPSEEK("DeepSeek", "https://api.deepseek.com", listOf("deepseek-chat", "deepseek-reasoner")),
    QWEN(
        "通义千问",
        "https://dashscope.aliyuncs.com/compatible-mode/v1",
        listOf("qwen-plus", "qwen-turbo", "qwen-max", "qwen-long"),
    ),
    KIMI(
        "Kimi / 月之暗面",
        "https://api.moonshot.cn/v1",
        listOf("kimi-k2-0905-preview", "moonshot-v1-8k", "moonshot-v1-32k", "moonshot-v1-128k"),
    ),
    ZHIPU(
        "智谱 GLM",
        "https://open.bigmodel.cn/api/paas/v4",
        listOf("glm-4.5", "glm-4.5-air", "glm-4.5-flash"),
    ),
    SILICONFLOW(
        "硅基流动",
        "https://api.siliconflow.cn/v1",
        listOf(
            "deepseek-ai/DeepSeek-V3",
            "deepseek-ai/DeepSeek-R1",
            "Qwen/Qwen3-8B",
            "Qwen/Qwen2.5-72B-Instruct",
        ),
    ),
    OPENAI(
        "OpenAI",
        "https://api.openai.com/v1",
        listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini", "gpt-4.1"),
    ),
    CUSTOM("自定义", "", emptyList()),
    ;

    val isCustom: Boolean get() = this == CUSTOM

    /** 该预设的默认模型建议（第一个），没有建议时为空字符串。 */
    val defaultModel: String get() = suggestedModels.firstOrNull().orEmpty()

    companion object {
        fun fromName(name: String?): ProviderPreset =
            entries.firstOrNull { it.name == name } ?: DEEPSEEK
    }
}
