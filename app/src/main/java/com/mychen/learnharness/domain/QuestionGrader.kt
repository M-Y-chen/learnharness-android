package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.QuestionKind

/** 单选题/多选题本地即时判分；简答题返回 null（由 AI 点评）。 */
object QuestionGrader {

    fun grade(question: LearningQuestion, selected: Collection<String>, text: String): Boolean? =
        when (question.kind) {
            QuestionKind.SHORT -> null
            QuestionKind.SINGLE, QuestionKind.MULTI -> {
                val chosen = selected.toSet()
                chosen.isNotEmpty() && chosen == question.answer.toSet()
            }
        }

    /** 按选项原始顺序规范化所选 id，并丢弃不属于该题的 id。 */
    fun normalizeSelection(question: LearningQuestion, selected: Collection<String>): List<String> {
        val chosen = selected.toSet()
        return question.options.map { it.id }.filter { it in chosen }
    }

    /** "A、C" 形式的选择题答案文本。 */
    fun formatChoiceAnswer(question: LearningQuestion, selected: Collection<String>): String =
        normalizeSelection(question, selected).joinToString("、")

    /** 是否满足提交条件：选择题至少选一项；简答题答案非空。 */
    fun isSubmittable(question: LearningQuestion, selected: Collection<String>, text: String): Boolean =
        when (question.kind) {
            QuestionKind.SHORT -> text.isNotBlank()
            QuestionKind.SINGLE, QuestionKind.MULTI ->
                selected.any { id -> question.options.any { it.id == id } }
        }

    fun correctOptionIds(question: LearningQuestion): Set<String> = question.answer.toSet()
}
