package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.QuestionKind

/**
 * 把题卡作答格式化成发给 AI 的用户消息：
 *
 * ```
 * 【作答】题号 q1
 * 我的思路：…
 * 我的答案：A
 * ```
 */
object AnswerMessageFormatter {

    fun format(
        question: LearningQuestion,
        selected: List<String>,
        text: String,
        reasoning: String,
    ): String {
        val answerText = when (question.kind) {
            QuestionKind.SINGLE, QuestionKind.MULTI -> QuestionGrader.formatChoiceAnswer(question, selected)
            QuestionKind.SHORT -> text.trim()
        }
        val thinking = reasoning.trim().ifEmpty { "（未填写）" }
        return buildString {
            append("【作答】题号 ").append(question.id).append('\n')
            append("我的思路：").append(thinking).append('\n')
            append("我的答案：").append(answerText)
        }
    }
}
