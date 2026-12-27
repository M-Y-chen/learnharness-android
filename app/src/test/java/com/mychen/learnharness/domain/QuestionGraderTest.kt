package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.QuestionOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionGraderTest {

    private fun single() = LearningQuestion(
        id = "q1",
        kind = QuestionKind.SINGLE,
        prompt = "1+1=?",
        options = listOf(QuestionOption("A", "1"), QuestionOption("B", "2"), QuestionOption("C", "3")),
        answer = listOf("B"),
    )

    private fun multi() = LearningQuestion(
        id = "q2",
        kind = QuestionKind.MULTI,
        prompt = "选出偶数",
        options = listOf(QuestionOption("A", "2"), QuestionOption("B", "3"), QuestionOption("C", "4")),
        answer = listOf("A", "C"),
    )

    private fun short() = LearningQuestion(
        id = "q3",
        kind = QuestionKind.SHORT,
        prompt = "解释一下",
        reference = "参考答案",
    )

    @Test
    fun `single choice grading requires exactly the correct option`() {
        assertEquals(true, QuestionGrader.grade(single(), listOf("B"), ""))
        assertEquals(false, QuestionGrader.grade(single(), listOf("A"), ""))
        assertEquals(false, QuestionGrader.grade(single(), listOf("A", "B"), ""))
        assertEquals(false, QuestionGrader.grade(single(), emptyList(), ""))
    }

    @Test
    fun `multi choice grading requires an exact set match`() {
        assertEquals(true, QuestionGrader.grade(multi(), listOf("A", "C"), ""))
        assertEquals(true, QuestionGrader.grade(multi(), listOf("C", "A"), ""))
        assertEquals(false, QuestionGrader.grade(multi(), listOf("A"), ""))
        assertEquals(false, QuestionGrader.grade(multi(), listOf("A", "B", "C"), ""))
        assertEquals(false, QuestionGrader.grade(multi(), listOf("B", "C"), ""))
        assertEquals(false, QuestionGrader.grade(multi(), emptyList(), ""))
    }

    @Test
    fun `short answer is not graded locally`() {
        assertNull(QuestionGrader.grade(short(), emptyList(), "我的回答"))
        assertNull(QuestionGrader.grade(short(), emptyList(), ""))
    }

    @Test
    fun `selection is normalized to option order and invalid ids are dropped`() {
        assertEquals(listOf("A", "C"), QuestionGrader.normalizeSelection(multi(), listOf("C", "X", "A", "A")))
        assertEquals(emptyList<String>(), QuestionGrader.normalizeSelection(multi(), listOf("X")))
        assertEquals(listOf("B"), QuestionGrader.normalizeSelection(single(), listOf("B")))
    }

    @Test
    fun `choice answer is formatted with Chinese enumeration comma`() {
        assertEquals("A、C", QuestionGrader.formatChoiceAnswer(multi(), listOf("C", "A")))
        assertEquals("B", QuestionGrader.formatChoiceAnswer(single(), listOf("B")))
        assertEquals("A、C", QuestionGrader.formatChoiceAnswer(multi(), listOf("A", "C")))
    }

    @Test
    fun `submittable rules`() {
        assertTrue(QuestionGrader.isSubmittable(single(), listOf("A"), ""))
        assertFalse(QuestionGrader.isSubmittable(single(), emptyList(), "文字不算选择"))
        assertFalse(QuestionGrader.isSubmittable(single(), listOf("X"), ""))
        assertTrue(QuestionGrader.isSubmittable(multi(), listOf("A"), ""))
        assertTrue(QuestionGrader.isSubmittable(short(), emptyList(), "有内容"))
        assertFalse(QuestionGrader.isSubmittable(short(), emptyList(), "   "))
        assertFalse(QuestionGrader.isSubmittable(short(), listOf("A"), ""))
    }

    @Test
    fun `correct option ids`() {
        assertEquals(setOf("B"), QuestionGrader.correctOptionIds(single()))
        assertEquals(setOf("A", "C"), QuestionGrader.correctOptionIds(multi()))
        assertEquals(emptySet<String>(), QuestionGrader.correctOptionIds(short()))
    }

    // -----------------------------------------------------------------------
    // 作答消息格式
    // -----------------------------------------------------------------------

    @Test
    fun `answer message format for single choice`() {
        val message = AnswerMessageFormatter.format(single(), listOf("B"), "", "先排除 A")
        assertEquals(
            "【作答】题号 q1\n我的思路：先排除 A\n我的答案：B",
            message,
        )
    }

    @Test
    fun `answer message format for multi choice`() {
        val message = AnswerMessageFormatter.format(multi(), listOf("C", "A"), "", "")
        assertEquals(
            "【作答】题号 q2\n我的思路：（未填写）\n我的答案：A、C",
            message,
        )
    }

    @Test
    fun `answer message format for short answer keeps text and reasoning`() {
        val message = AnswerMessageFormatter.format(short(), emptyList(), " 因为所以\n科学道理 ", "  先定义  ")
        assertEquals(
            "【作答】题号 q3\n我的思路：先定义\n我的答案：因为所以\n科学道理",
            message,
        )
    }
}
