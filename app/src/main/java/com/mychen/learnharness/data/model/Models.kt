package com.mychen.learnharness.data.model

import com.mychen.learnharness.domain.BaseUrl
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.review.StudyConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------------------------------------------------------------------------
// 会话与消息
// ---------------------------------------------------------------------------

@Serializable
enum class SessionMode {
    @SerialName("learn")
    LEARN,

    @SerialName("practice")
    PRACTICE,
}

@Serializable
enum class MessageRole {
    @SerialName("user")
    USER,

    @SerialName("assistant")
    ASSISTANT,
}

@Serializable
enum class MessageStatus {
    /** 已完成。 */
    @SerialName("complete")
    COMPLETE,

    /** 正在流式生成（仅存在于运行期；异常退出后加载时会被恢复为 ERROR）。 */
    @SerialName("streaming")
    STREAMING,

    /** 用户主动停止，保留已生成内容。 */
    @SerialName("stopped")
    STOPPED,

    /** 请求失败/中断，可重试。 */
    @SerialName("error")
    ERROR,
}

@Serializable
data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val content: String = "",
    val reasoning: String = "",
    val createdAt: Long = 0L,
    val status: MessageStatus = MessageStatus.COMPLETE,
    val error: String? = null,
)

/** 一条题目的作答记录。同一题（按题号 id）只保存一次。 */
@Serializable
data class AnswerRecord(
    val questionId: String,
    val kind: QuestionKind,
    /** 单选题：一个选项 id；多选题：多个选项 id（按选项顺序）；简答题为空。 */
    val selected: List<String> = emptyList(),
    /** 简答题的作答文本；选择题为空。 */
    val text: String = "",
    /** 可选的“我的思路”。 */
    val reasoning: String = "",
    val submittedAt: Long = 0L,
    /** 选择题本地判分结果；简答题为 null（等待 AI 点评）。 */
    val correct: Boolean? = null,
    /** 提交时生成的用户消息 id，用于判断 AI 是否已回复点评。 */
    val answerMessageId: String? = null,
)

@Serializable
data class Session(
    val id: String,
    val mode: SessionMode,
    val title: String,
    /** 学习目标（学习模式）或练习主题（练习模式，可为空）。 */
    val goal: String = "",
    /** 学习者的基础/补充说明（仅学习模式）。 */
    val background: String = "",
    /**
     * 本会话注入 system prompt 的参考要点 id（按顺序）。
     * 学习模式：创建时“参考已学知识要点”开关打开则记录最近要点；练习模式：用户勾选的要点。
     */
    val referenceNoteIds: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val messages: List<ChatMessage> = emptyList(),
    val plan: LearningPlan? = null,
    /** 已作答记录，key = 题号（question.id）。 */
    val answers: Map<String, AnswerRecord> = emptyMap(),
    /** 输入框草稿（自动保存，重新打开会话时恢复）。 */
    val draft: String = "",
    /** 本会话已出过的题号（按出现顺序去重）；用于练习题目数与状态注入。 */
    val questionIds: List<String> = emptyList(),
    /** 会话创建时解析并冻结的出题配置（SPEC §5.1）；旧会话为 null → 保持旧行为。 */
    val study: StudyConfig? = null,
    /** 复习会话对应的复习条目 id（`android:note:*` / `desktop:graph:*`）；非复习会话为 null。 */
    val reviewItemId: String? = null,
    /**
     * 新学习入口的“首轮目标确认”标记：首条用户消息是用户原话，AI 先确认目标与基础，
     * 待学习者回复后再开始摸底。旧会话/旧入口为 false，保持原教学流程。
     */
    val goalSetup: Boolean = false,
)

// ---------------------------------------------------------------------------
// 题卡 / 计划
// ---------------------------------------------------------------------------

@Serializable
enum class QuestionKind {
    @SerialName("single")
    SINGLE,

    @SerialName("multi")
    MULTI,

    @SerialName("short")
    SHORT,
}

@Serializable
data class QuestionOption(
    val id: String,
    val text: String,
)

@Serializable
data class LearningQuestion(
    val id: String,
    val kind: QuestionKind,
    val prompt: String,
    val options: List<QuestionOption> = emptyList(),
    /** 选择题的正确选项 id；简答题为空。 */
    val answer: List<String> = emptyList(),
    /** 简答题参考答案；选择题可选。作答/点评前不展示。 */
    val reference: String = "",
    /** 解析；作答/点评前不展示。 */
    val explanation: String = "",
    val topic: String = "",
)

@Serializable
enum class PlanStatus {
    @SerialName("pending")
    PENDING,

    @SerialName("active")
    ACTIVE,

    @SerialName("done")
    DONE,
}

@Serializable
data class PlanStep(
    val id: String,
    val title: String,
    val status: PlanStatus = PlanStatus.PENDING,
)

@Serializable
data class LearningPlan(
    val steps: List<PlanStep>,
) {
    val total: Int get() = steps.size
    val activeStep: PlanStep? get() = steps.firstOrNull { it.status == PlanStatus.ACTIVE }
}

// ---------------------------------------------------------------------------
// 知识要点
// ---------------------------------------------------------------------------

@Serializable
data class NotePoint(
    /** 稳定 id：sessionId + ":" + (协议中的 id / 标题回退 / 序号)。 */
    val id: String,
    val sessionId: String,
    val sessionTitle: String,
    val sessionCreatedAt: Long = 0L,
    val title: String,
    val content: String,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

/** lh-notes 协议中的一条要点输入（尚未分配身份）。 */
data class NotePointInput(
    val id: String? = null,
    val title: String,
    val content: String,
)

// ---------------------------------------------------------------------------
// 设置
// ---------------------------------------------------------------------------

/** 模型服务设置。保存时使用 normalized() 规范化；使用 SharedPreferences 存储。 */
data class ModelSettings(
    val provider: ProviderPreset = ProviderPreset.DEEPSEEK,
    val baseUrl: String = ProviderPreset.DEEPSEEK.defaultBaseUrl,
    val model: String = ProviderPreset.DEEPSEEK.defaultModel,
    val apiKey: String = "",
    /**
     * 可选的独立 DeepSeek 云端语音识别 Key（自备 Key，优先级最高）。当前模型服务为 DeepSeek 时优先复用 [apiKey]；
     * 其他服务商/Pro 设置下也可填写，用于自备 Key 直连云端识别（同步时映射到端到端加密 vault 的 DEEPSEEK_API_KEY）。
     */
    val deepseekAsrKey: String = "",
    /** 用户最后一次显式保存设置的时间（epoch ms）；0 表示从未保存过。云端同步据此决定是否上传 android.settings。 */
    val savedAt: Long = 0L,
) {
    /**
     * 是否已具备发起对话的条件：Base URL 与模型名非空，并且填写了 API Key。
     * 「自定义」服务允许不填 API Key（用于本地免鉴权的 OpenAI 兼容服务）。
     */
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && model.isNotBlank() &&
            (apiKey.isNotBlank() || provider == ProviderPreset.CUSTOM)

    fun normalized(): ModelSettings = copy(
        baseUrl = BaseUrl.normalize(baseUrl) ?: baseUrl.trim(),
        model = model.trim(),
        apiKey = normalizeApiKey(apiKey),
        deepseekAsrKey = normalizeApiKey(deepseekAsrKey),
    )

    companion object {
        /** 去掉首尾空白与误粘贴的 "Bearer " 前缀。 */
        fun normalizeApiKey(raw: String): String {
            val trimmed = raw.trim()
            return if (trimmed.startsWith("Bearer ", ignoreCase = true)) {
                trimmed.substring("Bearer ".length).trim()
            } else {
                trimmed
            }
        }
    }
}
