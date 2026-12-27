package com.mychen.learnharness.domain.prompt

import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.SessionAnalysis
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode

/** 发给模型的一条对话消息。 */
data class ChatTurn(
    val role: String,
    val content: String,
)

data class PromptRequest(
    val systemPrompt: String,
    val messages: List<ChatTurn>,
)

/**
 * 组装一次模型请求：
 *  - system prompt = 模式提示词 + 会话上下文（目标/基础/计划快照/参考要点/题目状态）；
 *  - 历史 = 最近的 user/assistant 消息，按字符预算丢弃最旧历史；
 *  - 尚未作答的题卡所在消息、以及最新一条消息始终保留，避免“答非所问”；
 *  - 不调用任何摘要接口，不把 reasoning 回传给模型。
 */
object PromptAssembler {

    const val HISTORY_CHAR_BUDGET = 24_000

    private const val PLAN_SNAPSHOT_LIMIT = 30

    fun build(
        session: Session,
        notesLibrary: List<NotePoint>,
        maxHistoryChars: Int = HISTORY_CHAR_BUDGET,
    ): PromptRequest {
        val system = Prompts.system(session.mode) + "\n\n" + contextSection(session, notesLibrary)
        return PromptRequest(
            systemPrompt = system,
            messages = buildHistory(session, maxHistoryChars),
        )
    }

    /** 会话上下文区：目标、基础、当前计划快照、参考要点（≤30 条 / ≤4000 字）、题目状态。 */
    fun contextSection(session: Session, notesLibrary: List<NotePoint>): String = buildString {
        append("---\n")
        append("## 本次会话上下文（由 App 维护，请以此为准）\n\n")

        if (session.mode == SessionMode.LEARN) {
            append("- 模式：学习模式\n")
            append("- 学习目标：").append(oneLine(session.goal).ifEmpty { "（未填写）" }).append('\n')
            append("- 学习者的基础/补充说明：").append(session.background.trim().ifEmpty { "（未填写）" }).append('\n')
            val plan = session.plan
            if (plan == null) {
                append("- 当前学习计划：暂无。若尚未摸底，请先摸底 1–3 题；摸底结束后用 lh-plan 制定完整计划。\n")
            } else {
                append("- 当前学习计划（App 已保存的快照）：\n")
                plan.steps.take(PLAN_SNAPSHOT_LIMIT).forEach { step ->
                    append("  - [").append(step.status.name.lowercase()).append("] ")
                        .append(step.id).append("：").append(oneLine(step.title)).append('\n')
                }
            }
        } else {
            append("- 模式：练习模式（不使用学习计划，不要输出 lh-plan）\n")
            append("- 练习主题：").append(oneLine(session.goal).ifEmpty { "（未指定，请根据参考知识要点自拟）" }).append('\n')
        }

        val referenceNotes = resolveReferenceNotes(session, notesLibrary)
        val notesText = ReferenceNotesBuilder.build(referenceNotes)
        append("\n### 参考知识要点\n")
        if (notesText.isEmpty()) {
            append("无。\n")
        } else {
            val source = if (session.mode == SessionMode.LEARN) "学习者已学内容" else "学习者选择用于本次练习"
            append("以下为").append(source).append("的知识要点（最多参考，不必全部使用；仅在与当前目标相关时引用）：\n\n")
            append(notesText).append('\n')
        }

        val all = session.questionIds
        val answered = all.filter { it in session.answers }
        val unanswered = all.filter { it !in session.answers }
        append("\n### 题目状态\n")
        if (all.isEmpty()) {
            append("- 尚未出题。\n")
        } else {
            append("- 已出题：").append(all.joinToString("、")).append('\n')
            append("- 已收到作答：").append(answered.joinToString("、").ifEmpty { "无" }).append('\n')
            append("- 等待学习者作答：").append(unanswered.joinToString("、").ifEmpty { "无" }).append('\n')
        }
        if (unanswered.isNotEmpty()) {
            append("- 注意：题号 ").append(unanswered.joinToString("、"))
                .append(" 已发给学习者但尚未收到作答。在收到其【作答】前，不要重复出题，也不要替学习者作答；若学习者发送了其他消息，先回应并继续等待。\n")
        }
        val awaiting = SessionAnalysis.awaitingFeedbackShortAnswers(session)
        if (awaiting.isNotEmpty()) {
            append("- 学习者已提交简答题 ").append(awaiting.joinToString("、"))
                .append("，但尚未收到你的点评。请先针对该题作答给出点评（并结合参考答案），再继续。\n")
        }
        if (session.mode == SessionMode.PRACTICE) {
            append("- 练习进度：已出 ").append(all.size)
                .append(" 题。默认共 5 题（可按学习者要求调整）；达到题量或学习者说结束时，点评并简短总结，不再出题。\n")
        }
    }

    /**
     * 按会话记录的 referenceNoteIds 顺序解析当前仍存在的要点（去重；上限 30 条）。
     * 已从要点库删除的要点自动跳过。
     */
    fun resolveReferenceNotes(session: Session, notesLibrary: List<NotePoint>): List<NotePoint> {
        if (session.referenceNoteIds.isEmpty()) return emptyList()
        val byId = notesLibrary.associateBy { it.id }
        return session.referenceNoteIds
            .mapNotNull { byId[it] }
            .distinctBy { it.id }
            .take(ReferenceNotesBuilder.MAX_NOTES)
    }

    /**
     * 历史裁剪（不调用摘要）：
     *  - 丢弃 ERROR / STREAMING 的 AI 消息；STOPPED 的 AI 消息保留已生成内容并去掉尾部未闭合协议块；
     *  - 从最新消息向前累计字符数，超过预算的旧消息丢弃；
     *  - 最新一条消息无条件保留；包含“尚未作答的题卡”的消息即使超预算也保留；
     *  - 保持原始时间顺序，不修改任何消息内容（除 STOPPED 的半截协议块清理）。
     */
    fun buildHistory(session: Session, maxHistoryChars: Int = HISTORY_CHAR_BUDGET): List<ChatTurn> {
        val pendingQuestionIds = session.questionIds.filter { it !in session.answers }.toSet()
        val protectedMessageIds: Set<String> = if (pendingQuestionIds.isEmpty()) {
            emptySet()
        } else {
            session.messages
                .filter { it.role == MessageRole.ASSISTANT && it.status == MessageStatus.COMPLETE }
                .filter { message ->
                    MessageParser.parse(message.content, ParseMode.COMPLETE)
                        .questions.any { it.id in pendingQuestionIds }
                }
                .map { it.id }
                .toSet()
        }

        data class Candidate(val id: String, val turn: ChatTurn)

        val candidates: List<Candidate> = session.messages.mapNotNull { message ->
            val turn: ChatTurn? = when {
                message.role == MessageRole.USER -> {
                    if (message.content.isBlank()) null else ChatTurn("user", message.content)
                }

                message.role == MessageRole.ASSISTANT -> when (message.status) {
                    MessageStatus.COMPLETE -> {
                        if (message.content.isBlank()) null else ChatTurn("assistant", message.content)
                    }

                    MessageStatus.STOPPED -> {
                        val sanitized = MessageParser.sanitizeForHistory(message.content)
                        if (sanitized.isBlank()) null else ChatTurn("assistant", sanitized)
                    }

                    MessageStatus.ERROR, MessageStatus.STREAMING -> null
                }

                else -> null
            }
            turn?.let { Candidate(message.id, it) }
        }
        if (candidates.isEmpty()) return emptyList()
        if (maxHistoryChars <= 0) return listOf(candidates.last().turn)

        val keptReversed = ArrayList<Candidate>()
        var totalChars = 0
        var newest = true
        for (candidate in candidates.asReversed()) {
            val length = candidate.turn.content.length
            val mustKeep = newest || candidate.id in protectedMessageIds
            if (mustKeep || totalChars + length <= maxHistoryChars) {
                keptReversed += candidate
                totalChars += length
            }
            newest = false
        }
        return keptReversed.asReversed().map { it.turn }
    }

    private fun oneLine(text: String): String = text.trim().replace(Regex("\\s+"), " ")
}
