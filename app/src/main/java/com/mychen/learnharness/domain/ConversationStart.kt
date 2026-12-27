package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.SessionMode

/** 新会话的第一条用户消息。 */
object ConversationStart {

    fun learningMessage(goal: String, background: String): String {
        val backgroundText = background.trim().ifEmpty { "（未填写）" }
        return buildString {
            append("【学习目标】").append(goal.trim()).append('\n')
            append("【我的基础/补充说明】").append(backgroundText).append('\n')
            append("请开始：先用 1–3 道题了解我的基础，再制定学习计划并带我逐步学习。")
        }
    }

    fun practiceMessage(topic: String, noteCount: Int): String {
        val topicText = topic.trim()
        return buildString {
            if (topicText.isNotEmpty()) {
                append("【练习主题】").append(topicText).append('\n')
            }
            if (noteCount > 0) {
                append("请根据我选择的参考知识要点开始练习。")
            } else {
                append("请开始练习。")
            }
            append("一次只出一道题，等我作答后再继续。")
        }
    }

    fun messageFor(
        mode: SessionMode,
        goal: String,
        background: String,
        noteCount: Int,
    ): String = when (mode) {
        SessionMode.LEARN -> learningMessage(goal, background)
        SessionMode.PRACTICE -> practiceMessage(goal, noteCount)
    }
}
