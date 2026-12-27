package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode

/** 从会话消息/作答记录中派生出的状态（不修改数据）。 */
object SessionAnalysis {

    /** 从已完成 AI 消息中的有效题卡派生题号（按出现顺序去重）。 */
    fun deriveQuestionIds(messages: List<ChatMessage>): List<String> {
        val ids = LinkedHashSet<String>()
        for (message in messages) {
            if (message.role != MessageRole.ASSISTANT || message.status != MessageStatus.COMPLETE) continue
            MessageParser.parse(message.content, ParseMode.COMPLETE).questions.forEach { ids += it.id }
        }
        return ids.toList()
    }

    /** 已出题但尚未作答的题号。 */
    fun unansweredQuestionIds(session: Session): List<String> =
        session.questionIds.filter { it !in session.answers }

    /**
     * 简答题是否已收到 AI 点评：提交后出现了任何一条已完成的 AI 回复即视为已反馈。
     * 失败/停止/仍在生成的回复不算；这样重试或重启后状态可自愈。
     */
    fun isShortFeedbackReceived(session: Session, answer: AnswerRecord): Boolean {
        if (answer.kind != QuestionKind.SHORT) return true
        val anchor = answer.answerMessageId
            ?.let { id -> session.messages.indexOfFirst { it.id == id } }
            ?: -1
        if (anchor >= 0) {
            return session.messages.drop(anchor + 1).any { it.isCompletedAssistantReply() }
        }
        return session.messages.any {
            it.isCompletedAssistantReply() && it.createdAt > answer.submittedAt
        }
    }

    /** 已提交但尚未收到 AI 点评的简答题号。 */
    fun awaitingFeedbackShortAnswers(session: Session): List<String> =
        session.answers.values
            .filter { it.kind == QuestionKind.SHORT && !isShortFeedbackReceived(session, it) }
            .sortedBy { it.submittedAt }
            .map { it.questionId }

    private fun ChatMessage.isCompletedAssistantReply(): Boolean =
        role == MessageRole.ASSISTANT &&
            status == MessageStatus.COMPLETE &&
            (content.isNotBlank() || reasoning.isNotBlank())
}
