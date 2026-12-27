package com.mychen.learnharness.domain.protocol

import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.NotePointInput

/** App 与模型之间的结构化协议标签（围栏代码块 info string）。 */
enum class ProtocolTag(val wire: String) {
    PLAN("lh-plan"),
    QUESTION("lh-question"),
    NOTES("lh-notes"),
    ;

    companion object {
        val wireNames: List<String> = entries.map { it.wire }

        /**
         * 从围栏 info string 识别协议标签：取第一个词精确匹配，忽略大小写。
         * 例如 "lh-question"、"lh-question json" 都可识别；"lh-questions" 不算。
         */
        fun fromInfo(info: String): ProtocolTag? {
            val token = info.trim().split(Regex("\\s+")).firstOrNull()?.lowercase() ?: return null
            return entries.firstOrNull { it.wire == token }
        }

        /** token 是否是某个协议标签的前缀（含空前缀），用于隐藏流式中尚未写完的围栏行。 */
        fun isPrefixOfAny(token: String): Boolean {
            if (token.isEmpty()) return true
            val lower = token.lowercase()
            return wireNames.any { it.startsWith(lower) }
        }
    }
}

enum class ParseMode {
    /** 消息已完成：校验并渲染原生卡片；无效/未闭合块降级为可读代码块。 */
    COMPLETE,

    /** 正在流式生成：隐藏所有 lh-* 块（含未闭合），以占位提示代替。 */
    STREAMING,

    /** 生成被停止或失败：隐藏未完成的协议块，不渲染卡片，避免裸露 JSON。 */
    INTERRUPTED,
}

/** AI 消息解析后的展示片段。一个 lh-question 块对应一张题卡。 */
sealed interface MessageSegment {
    data class Markdown(val markdown: String) : MessageSegment
    data class QuestionCard(val question: LearningQuestion) : MessageSegment
    data class PlanNotice(val plan: LearningPlan) : MessageSegment
    data class NotesNotice(val points: List<NotePointInput>) : MessageSegment

    /** 结构无效的 lh-* 块：作为可读代码块展示原文（降级，不崩溃）。 */
    data class InvalidBlock(val tag: String, val rawBlock: String) : MessageSegment

    /** 流式/中断期间对协议块的占位提示。 */
    data class PendingBlock(val label: String) : MessageSegment
}

data class ParsedMessage(
    val segments: List<MessageSegment> = emptyList(),
    /** COMPLETE 模式下最后一个有效的 lh-plan。 */
    val plan: LearningPlan? = null,
    /** COMPLETE 模式下全部有效题卡，按出现顺序。 */
    val questions: List<LearningQuestion> = emptyList(),
    /** COMPLETE 模式下最后一个有效的 lh-notes。 */
    val notePoints: List<NotePointInput>? = null,
    /** 是否存在未闭合的协议围栏（流式截断）。 */
    val hasUnclosedProtocolBlock: Boolean = false,
)
