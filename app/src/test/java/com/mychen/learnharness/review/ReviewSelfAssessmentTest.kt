package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 自评预选（SPEC §4）：忘记/模糊/记得/轻松 = 1/2/3/4。 */
class ReviewSelfAssessmentTest {

    private fun session(
        answers: List<AnswerRecord> = emptyList(),
        messages: List<ChatMessage> = emptyList(),
    ) = Session(
        id = "s1",
        mode = SessionMode.PRACTICE,
        title = "复习",
        answers = answers.associateBy { it.questionId },
        messages = messages,
    )

    private fun choice(id: String, correct: Boolean?) = AnswerRecord(
        questionId = id,
        kind = QuestionKind.SINGLE,
        selected = listOf("A"),
        submittedAt = 10,
        correct = correct,
    )

    private fun short(id: String, correct: Boolean? = null, at: Long = 10) = AnswerRecord(
        questionId = id,
        kind = QuestionKind.SHORT,
        text = "答案",
        submittedAt = at,
        correct = correct,
        answerMessageId = "ans-$id",
    )

    @Test
    fun `no answers means cannot complete and no suggestion`() {
        val stats = ReviewSelfAssessment.stats(session())
        assertEquals(ReviewAnswerStats(), stats)
        assertEquals(0, stats.answered)
        assertNull(ReviewSelfAssessment.suggestedRating(stats))
        assertNull(stats.suggestedRating)
        assertFalse(ReviewSelfAssessment.canSubmit(stats, 3))
    }

    @Test
    fun `all judgment-correct answers suggest good`() {
        val stats = ReviewSelfAssessment.stats(
            session(listOf(choice("q1", true), choice("q2", true))),
        )
        assertEquals(2, stats.answered)
        assertEquals(2, stats.knownCorrect)
        assertEquals(0, stats.knownIncorrect)
        assertEquals(0, stats.unknown)
        assertEquals(3, stats.suggestedRating)
        assertTrue(ReviewSelfAssessment.canSubmit(stats, 3))
        assertFalse(ReviewSelfAssessment.canSubmit(stats, 0))
        assertFalse(ReviewSelfAssessment.canSubmit(stats, 5))
    }

    @Test
    fun `incorrect answers suggest hard when correct plus unknown outnumber incorrect`() {
        // 1 对 1 错 1 未知：correct+unknown=2 > incorrect=1 → 2（模糊）
        val stats = ReviewSelfAssessment.stats(
            session(listOf(choice("q1", true), choice("q2", false), choice("q3", null))),
        )
        assertEquals(3, stats.answered)
        assertEquals(1, stats.knownCorrect)
        assertEquals(1, stats.knownIncorrect)
        assertEquals(1, stats.unknown)
        assertEquals(2, stats.suggestedRating)

        // 1 对 2 错：1 <= 2 → 1（忘记）
        val worse = ReviewSelfAssessment.stats(
            session(listOf(choice("q1", true), choice("q2", false), choice("q3", false))),
        )
        assertEquals(1, worse.suggestedRating)

        // 2 错 1 未知（无正确）：unknown=1 <= incorrect=2 → 1
        val unknownOnly = ReviewSelfAssessment.stats(
            session(listOf(choice("q1", false), choice("q2", false), choice("q3", null))),
        )
        assertEquals(1, unknownOnly.suggestedRating)
    }

    @Test
    fun `short answers without ai feedback count as unknown and suggest good when no wrong`() {
        val pending = short("q1")
        val stats = ReviewSelfAssessment.stats(
            session(
                answers = listOf(choice("q0", true), pending),
                messages = listOf(
                    ChatMessage("ans-q1", MessageRole.USER, "【作答】", createdAt = 10, status = MessageStatus.COMPLETE),
                ),
            ),
        )
        assertEquals(2, stats.answered)
        assertEquals(1, stats.knownCorrect)
        assertEquals(0, stats.knownIncorrect)
        assertEquals(1, stats.unknown)
        // knownIncorrect == 0 且 unknown > 0 → 3（记得）；一律 3，不自动建议 4。
        assertEquals(3, stats.suggestedRating)
    }

    @Test
    fun `short answer with final ai feedback and explicit correctness signal is judged`() {
        val answerMsg = ChatMessage("ans-q1", MessageRole.USER, "【作答】", createdAt = 10, status = MessageStatus.COMPLETE)
        val feedback = ChatMessage("a1", MessageRole.ASSISTANT, "点评：正确", createdAt = 20, status = MessageStatus.COMPLETE)
        val correctShort = short("q1", correct = true).copy(answerMessageId = "ans-q1")
        val stats = ReviewSelfAssessment.stats(session(listOf(correctShort), listOf(answerMsg, feedback)))
        assertEquals(1, stats.answered)
        assertEquals(1, stats.knownCorrect)
        assertEquals(0, stats.unknown)
        assertEquals(3, stats.suggestedRating)

        // 有明确“错误”信号且无正确/未知 → 1（忘记）
        val wrongShort = short("q2", correct = false).copy(answerMessageId = "ans-q2")
        val wrongStats = ReviewSelfAssessment.stats(
            session(
                listOf(wrongShort),
                listOf(
                    ChatMessage("ans-q2", MessageRole.USER, "【作答】", createdAt = 10, status = MessageStatus.COMPLETE),
                    ChatMessage("a2", MessageRole.ASSISTANT, "点评：不对", createdAt = 20, status = MessageStatus.COMPLETE),
                ),
            ),
        )
        assertEquals(1, wrongStats.knownIncorrect)
        assertEquals(1, wrongStats.suggestedRating)
    }

    @Test
    fun `short answer with feedback but no correctness signal stays unknown`() {
        val answerMsg = ChatMessage("ans-q1", MessageRole.USER, "【作答】", createdAt = 10, status = MessageStatus.COMPLETE)
        val feedback = ChatMessage("a1", MessageRole.ASSISTANT, "点评", createdAt = 20, status = MessageStatus.COMPLETE)
        val pending = short("q1") // correct = null
        val stats = ReviewSelfAssessment.stats(session(listOf(pending), listOf(answerMsg, feedback)))
        assertEquals(1, stats.answered)
        assertEquals(0, stats.knownCorrect)
        assertEquals(0, stats.knownIncorrect)
        assertEquals(1, stats.unknown)
        assertEquals(3, stats.suggestedRating)
    }

    @Test
    fun `two wrong and one correct suggests forgot since correct is not greater than incorrect`() {
        val stats = ReviewSelfAssessment.stats(
            session(listOf(choice("q1", true), choice("q2", false), choice("q3", false))),
        )
        assertEquals(1, stats.suggestedRating)
    }

    @Test
    fun `suggested rating never auto selects easy for all correct`() {
        val stats = ReviewSelfAssessment.stats(
            session(listOf(choice("q1", true), choice("q2", true), choice("q3", true), choice("q4", true))),
        )
        assertEquals(3, stats.suggestedRating)
        assertEquals(ReviewSelfAssessment.RATING_GOOD, stats.suggestedRating)
    }
}
