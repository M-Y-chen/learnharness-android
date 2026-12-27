package com.mychen.learnharness.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.QuestionOption
import com.mychen.learnharness.domain.QuestionGrader
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class QuestionCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private data class Submission(
        val questionId: String,
        val selected: List<String>,
        val text: String,
        val reasoning: String,
    )

    private val singleQuestion = LearningQuestion(
        id = "q1",
        kind = QuestionKind.SINGLE,
        prompt = "**1+1=?**",
        options = listOf(QuestionOption("A", "1"), QuestionOption("B", "2"), QuestionOption("C", "3")),
        answer = listOf("B"),
        explanation = "因为 1+1=2",
        topic = "算术",
    )

    private val multiQuestion = LearningQuestion(
        id = "q2",
        kind = QuestionKind.MULTI,
        prompt = "选出所有偶数",
        options = listOf(QuestionOption("A", "2"), QuestionOption("B", "3"), QuestionOption("C", "4")),
        answer = listOf("A", "C"),
        explanation = "2 和 4 是偶数",
    )

    private val shortQuestion = LearningQuestion(
        id = "q3",
        kind = QuestionKind.SHORT,
        prompt = "解释一下贝叶斯公式",
        reference = "参考答案：后验 ∝ 似然 × 先验",
        explanation = "补充说明",
    )

    /**
     * 用本地状态模拟“提交后卡片锁定”；short 题的反馈状态由测试手动切换。
     */
    private fun setCard(
        question: LearningQuestion,
        enabled: Boolean = true,
        isGenerating: Boolean = false,
    ): Pair<MutableList<Submission>, () -> Unit> {
        val submissions = mutableListOf<Submission>()
        val answerState = mutableStateOf<AnswerRecord?>(null)
        val feedbackState = mutableStateOf(false)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    QuestionCard(
                        question = question,
                        answer = answerState.value,
                        shortFeedbackReceived = feedbackState.value,
                        enabled = enabled,
                        isGenerating = isGenerating,
                        onSubmit = { q, selected, text, reasoning ->
                            submissions += Submission(
                                questionId = q.id,
                                selected = selected.toList(),
                                text = text,
                                reasoning = reasoning,
                            )
                            answerState.value = AnswerRecord(
                                questionId = q.id,
                                kind = q.kind,
                                selected = QuestionGrader.normalizeSelection(q, selected),
                                text = if (q.kind == QuestionKind.SHORT) text.trim() else "",
                                reasoning = reasoning.trim(),
                                submittedAt = 1L,
                                correct = QuestionGrader.grade(q, selected, text),
                                answerMessageId = "test-msg",
                            )
                        },
                    )
                }
            }
        }
        return submissions to { feedbackState.value = true }
    }

    // -----------------------------------------------------------------------
    // 单选
    // -----------------------------------------------------------------------

    @Test
    fun `single choice hides result until submit then grades locks and shows explanation`() {
        val (submissions, _) = setCard(singleQuestion)

        // 提交前：答案、解析、结果均不展示；未选择时不能提交
        composeRule.onNodeWithText("回答正确").assertDoesNotExist()
        composeRule.onNodeWithText("回答错误").assertDoesNotExist()
        composeRule.onNodeWithText("解析").assertDoesNotExist()
        composeRule.onNodeWithText("正确答案：B").assertDoesNotExist()
        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsNotEnabled()

        // 可填写“我的思路”（多行、可选），然后选择 B
        composeRule.onNodeWithTag("question_reasoning").performScrollTo().performTextInput("先排除 A 和 C")
        composeRule.onNodeWithContentDescription("选项 B：2").performScrollTo().performClick()
        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        // 提交内容已回调
        assertEquals(1, submissions.size)
        assertEquals("q1", submissions.single().questionId)
        assertEquals(listOf("B"), submissions.single().selected)
        assertEquals("先排除 A 和 C", submissions.single().reasoning)

        // 本地即时判分结果与解析
        composeRule.onNodeWithText("回答正确").assertExists()
        composeRule.onNodeWithText("你的答案：B").assertExists()
        composeRule.onNodeWithText("正确答案：B").assertExists()
        composeRule.onNodeWithText("解析").assertExists()
        composeRule.onNodeWithText("先排除 A 和 C").assertExists()

        // 锁定：输入与提交按钮消失，选项不可再点，正确答案有可访问性标注
        composeRule.onNodeWithTag("question_submit").assertDoesNotExist()
        composeRule.onNodeWithTag("question_reasoning").assertDoesNotExist()
        composeRule.onNodeWithTag("question_answer").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("选项 B：2，正确答案").assertExists()
        composeRule.onNodeWithContentDescription("选项 C：3").assertHasNoClickAction()
        composeRule.onNodeWithText("已作答").assertExists()
    }

    @Test
    fun `single choice wrong answer shows wrong result and correct answer`() {
        val (submissions, _) = setCard(singleQuestion)

        composeRule.onNodeWithContentDescription("选项 A：1").performScrollTo().performClick()
        composeRule.onNodeWithTag("question_submit").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(listOf("A"), submissions.single().selected)
        composeRule.onNodeWithText("回答错误").assertExists()
        composeRule.onNodeWithText("你的答案：A").assertExists()
        composeRule.onNodeWithText("正确答案：B").assertExists()
        composeRule.onNodeWithText("解析").assertExists()
        composeRule.onNodeWithText("回答正确").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("选项 A：1，你的选择，错误").assertExists()
        composeRule.onNodeWithContentDescription("选项 B：2，正确答案").assertExists()
    }

    // -----------------------------------------------------------------------
    // 多选
    // -----------------------------------------------------------------------

    @Test
    fun `multi choice submits all selected options and grades exact set`() {
        val (submissions, _) = setCard(multiQuestion)

        composeRule.onNodeWithContentDescription("选项 A：2").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("选项 C：4").performScrollTo().performClick()
        // 再点一次可取消多选
        composeRule.onNodeWithContentDescription("选项 C：4，已选择").performClick()
        composeRule.onNodeWithContentDescription("选项 C：4").performClick()
        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        assertEquals(listOf("A", "C"), submissions.single().selected)
        composeRule.onNodeWithText("回答正确").assertExists()
        composeRule.onNodeWithText("正确答案：A、C").assertExists()
        composeRule.onNodeWithText("你的答案：A、C").assertExists()
        composeRule.onNodeWithContentDescription("选项 A：2，正确答案").assertExists()
        composeRule.onNodeWithContentDescription("选项 C：4，正确答案").assertExists()
        composeRule.onNodeWithContentDescription("选项 B：3").assertHasNoClickAction()
    }

    @Test
    fun `multi choice partial selection is wrong`() {
        val (submissions, _) = setCard(multiQuestion)

        composeRule.onNodeWithContentDescription("选项 A：2").performScrollTo().performClick()
        composeRule.onNodeWithTag("question_submit").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(listOf("A"), submissions.single().selected)
        composeRule.onNodeWithText("回答错误").assertExists()
        composeRule.onNodeWithText("你的答案：A").assertExists()
        composeRule.onNodeWithText("正确答案：A、C").assertExists()
        composeRule.onNodeWithContentDescription("选项 A：2，正确答案").assertExists()
        composeRule.onNodeWithContentDescription("选项 C：4，正确答案").assertExists()
    }

    // -----------------------------------------------------------------------
    // 简答
    // -----------------------------------------------------------------------

    @Test
    fun `short answer waits for ai feedback then shows reference and marks reviewed`() {
        val (submissions, markFeedbackReceived) = setCard(shortQuestion)

        // 提交前不展示参考答案 / 点评状态；空答案不能提交
        composeRule.onNodeWithText("参考答案").assertDoesNotExist()
        composeRule.onNodeWithText("AI 已点评").assertDoesNotExist()
        composeRule.onNodeWithText("已提交，等待 AI 点评…").assertDoesNotExist()
        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("question_answer").performScrollTo().performTextInput("我的回答内容")
        composeRule.onNodeWithTag("question_reasoning").performTextInput("先写思路")
        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        assertEquals(1, submissions.size)
        assertEquals("我的回答内容", submissions.single().text)
        assertEquals("先写思路", submissions.single().reasoning)
        assertEquals(emptyList<String>(), submissions.single().selected)

        // 已提交但 AI 还没回复：显示等待点评，不展示参考答案
        composeRule.onNodeWithText("已提交，等待 AI 点评…").assertExists()
        composeRule.onNodeWithText("AI 已点评").assertDoesNotExist()
        composeRule.onNodeWithText("参考答案").assertDoesNotExist()
        composeRule.onNodeWithTag("question_answer").assertDoesNotExist()
        composeRule.onNodeWithTag("question_submit").assertDoesNotExist()
        composeRule.onNodeWithText("我的回答内容").assertExists()
        composeRule.onNodeWithText("已提交").assertExists()

        // AI 回复到达：标记已反馈并展示参考答案
        composeRule.runOnIdle { markFeedbackReceived() }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("AI 已点评").assertExists()
        composeRule.onNodeWithText("参考答案").assertExists()
        composeRule.onNodeWithText("补充解析").assertExists()
        composeRule.onNodeWithText("已提交，等待 AI 点评…").assertDoesNotExist()
        composeRule.onNodeWithText("已反馈").assertExists()
    }

    @Test
    fun `short answer with only whitespace cannot be submitted`() {
        val (submissions, _) = setCard(shortQuestion)
        composeRule.onNodeWithTag("question_answer").performScrollTo().performTextInput("   ")
        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsNotEnabled()
        assertTrue(submissions.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 生成中禁用
    // -----------------------------------------------------------------------

    @Test
    fun `card is locked while another reply is generating`() {
        val (submissions, _) = setCard(singleQuestion, enabled = false, isGenerating = true)

        composeRule.onNodeWithTag("question_submit").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("question_reasoning").assertIsNotEnabled()
        composeRule.onNodeWithText("AI 正在回复中，请稍候再作答。").assertExists()
        // 仍可选择，但不能提交
        composeRule.onNodeWithContentDescription("选项 B：2").performScrollTo().performClick()
        composeRule.onNodeWithTag("question_submit").assertIsNotEnabled()
        assertFalse(submissions.isNotEmpty())
    }

    @Test
    fun `question card renders markdown prompt and options without crashing`() {
        setCard(singleQuestion)
        composeRule.onNodeWithTag("question_card_q1").assertExists()
        composeRule.onNodeWithText("单选题").assertExists()
        composeRule.onNodeWithText("题号 q1").assertExists()
        composeRule.onNodeWithText("知识点：算术").assertExists()
        // 选项的可访问性描述包含选项内容
        composeRule.onNodeWithContentDescription("选项 A：1").assertExists()
        composeRule.onNodeWithContentDescription("选项 B：2").assertExists()
        composeRule.onNodeWithContentDescription("选项 C：3").assertExists()
    }

}
