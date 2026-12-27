package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.Session

/**
 * 加载本地数据时的恢复规则：
 *  - 任何残留的 STREAMING 消息（上次进程被杀/崩溃时正在生成）→ ERROR，保留已收到的部分内容，可点击重试；
 *  - 题号列表按已完成消息中的有效题卡重新派生，自愈遗留的不一致。
 */
object SessionRecovery {
    const val INTERRUPTED_MESSAGE = "上次生成意外中断，可能只保留了部分内容。可点击重试。"

    fun normalize(sessions: List<Session>): List<Session> = sessions.map { session ->
        val recoveredMessages = session.messages.map { message ->
            if (message.role == MessageRole.ASSISTANT && message.status == MessageStatus.STREAMING) {
                message.copy(status = MessageStatus.ERROR, error = INTERRUPTED_MESSAGE)
            } else {
                message
            }
        }
        val derivedQuestionIds = SessionAnalysis.deriveQuestionIds(recoveredMessages)
        session.copy(
            messages = recoveredMessages,
            questionIds = derivedQuestionIds,
        )
    }
}
