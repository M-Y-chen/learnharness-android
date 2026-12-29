package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.domain.SessionAnalysis

/** 一次复习会话的答题统计（用于自评建议与历史 questionCount/correctCount）。 */
data class ReviewAnswerStats(
    /** 已作答题数（session.answers 中已提交记录）。 */
    val answered: Int = 0,
    /** 可判定为正确的题数（选择题本地判分；简答已点评且明确判对）。 */
    val knownCorrect: Int = 0,
    /** 可判定为错误的题数。 */
    val knownIncorrect: Int = 0,
    /** 无法判定的题数（简答未点评或无法判定）。 */
    val unknown: Int = 0,
) {
    val suggestedRating: Int? get() = ReviewSelfAssessment.suggestedRating(this)
}

/**
 * 自评预选（SPEC §4，两端一致，纯逻辑；UI 与 ViewModel 共用）：
 *  - answered == 0 → 不允许完成，无预选；
 *  - knownIncorrect > 0 → knownCorrect + unknown > knownIncorrect ? 2（模糊） : 1（忘记）；
 *  - knownIncorrect == 0 → 3（记得）。
 * 用户最终选择为准。
 */
object ReviewSelfAssessment {

    const val RATING_FORGOT = 1
    const val RATING_HARD = 2
    const val RATING_GOOD = 3
    const val RATING_EASY = 4

    val RATING_RANGE = 1..4

    /** Android 以 `session.answers` 中已提交记录为准；简答未收到 AI 点评或无法判定时计入 unknown。 */
    fun stats(session: Session): ReviewAnswerStats {
        var correct = 0
        var incorrect = 0
        var unknown = 0
        for (answer in session.answers.values) {
            val graded: Boolean? = if (answer.kind == QuestionKind.SHORT) {
                // 简答本地不判分（correct 恒为 null）；只有已收到 AI 最终点评且记录带明确信号时才判定。
                if (answer.correct != null && SessionAnalysis.isShortFeedbackReceived(session, answer)) {
                    answer.correct
                } else {
                    null
                }
            } else {
                answer.correct
            }
            when (graded) {
                true -> correct++
                false -> incorrect++
                null -> unknown++
            }
        }
        return ReviewAnswerStats(
            answered = session.answers.size,
            knownCorrect = correct,
            knownIncorrect = incorrect,
            unknown = unknown,
        )
    }

    fun suggestedRating(stats: ReviewAnswerStats): Int? {
        if (stats.answered <= 0) return null
        if (stats.knownIncorrect > 0) {
            return if (stats.knownCorrect + stats.unknown > stats.knownIncorrect) {
                RATING_HARD
            } else {
                RATING_FORGOT
            }
        }
        return if (stats.knownCorrect > 0 || stats.unknown > 0) RATING_GOOD else null
    }

    /** 自评提交前校验：至少答一题且 rating 1..4。 */
    fun canSubmit(stats: ReviewAnswerStats, rating: Int): Boolean =
        stats.answered > 0 && rating in RATING_RANGE
}
