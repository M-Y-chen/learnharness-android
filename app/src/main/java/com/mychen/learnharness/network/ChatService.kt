package com.mychen.learnharness.network

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.prompt.PromptRequest
import kotlinx.coroutines.flow.Flow

/** 一次流式请求产生的事件。 */
sealed interface StreamEvent {
    data class Content(val text: String) : StreamEvent
    data class Reasoning(val text: String) : StreamEvent
    data class Finished(val finishReason: String?) : StreamEvent
    data class Failed(val error: ApiError) : StreamEvent
}

/** “测试连接”的结果（成功时带模型数量与名称；失败时带中文错误与 HTTP 状态）。 */
data class ConnectionTestResult(
    val success: Boolean,
    val httpStatus: Int? = null,
    val modelCount: Int = 0,
    val modelNames: List<String> = emptyList(),
    val message: String = "",
)

/** 模型服务的抽象，便于 ViewModel 单元测试替换为假实现。 */
interface ChatService {
    fun streamChat(settings: ModelSettings, request: PromptRequest): Flow<StreamEvent>

    /** GET {base}/models；不保存、不记录 key。 */
    suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult
}
