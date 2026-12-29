package com.mychen.learnharness.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewSessionInfo
import com.mychen.learnharness.review.StudyConfig
import com.mychen.learnharness.review.StudyPoint
import com.mychen.learnharness.review.StudyReviewRef
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ChatScreen 复习会话条 + 自评对话框（4 档 + 预览 + 建议预选 + 至少答一题 + 防重复 + 完成态）。
 * 条数据由 LearnHarnessApp 从 ViewModel.reviewSessionInfo / reviewPreview 传入（此处用可变状态模拟）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ChatReviewBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val preview = mapOf(
        1 to "2026-12-30",
        2 to "2027-01-02",
        3 to "2027-01-04",
        4 to "2027-01-16",
    )
    private var rateResult = true
    private val rateCalls = mutableListOf<Int>()
    private lateinit var sessionState: MutableState<Session>
    private lateinit var infoState: MutableState<ReviewSessionInfo?>

    private fun reviewSession() = Session(
        id = "rev1",
        mode = SessionMode.PRACTICE,
        title = "复习：贝叶斯公式",
        goal = "贝叶斯公式",
        createdAt = 1,
        updatedAt = 2,
        messages = listOf(
            ChatMessage("u1", MessageRole.USER, "请开始复习", createdAt = 10),
            ChatMessage("a1", MessageRole.ASSISTANT, "我们先看第一题。", createdAt = 20),
        ),
        study = StudyConfig(
            kind = "review",
            difficulty = Difficulty.STANDARD,
            points = listOf(StudyPoint("android:note:nA", "贝叶斯公式", 2, Difficulty.STANDARD)),
            review = StudyReviewRef("android:note:nA", targetCount = 2),
        ),
        reviewItemId = "android:note:nA",
    )

    private fun plainPracticeSession() = Session(
        id = "p1",
        mode = SessionMode.PRACTICE,
        title = "普通练习",
        goal = "概率",
        createdAt = 1,
        updatedAt = 2,
        messages = listOf(
            ChatMessage("u1", MessageRole.USER, "请开始练习", createdAt = 10),
            ChatMessage("a1", MessageRole.ASSISTANT, "第一题来啦。", createdAt = 20),
        ),
    )

    private fun info(
        answered: Int,
        correct: Int = 0,
        unknown: Int = 0,
        suggested: Int? = null,
        completed: Boolean = false,
        nextDueDay: String? = null,
    ) = ReviewSessionInfo(
        sessionId = "rev1",
        itemId = "android:note:nA",
        itemTitle = "贝叶斯公式",
        targetCount = 2,
        difficulty = Difficulty.STANDARD,
        answeredCount = answered,
        correctCount = correct,
        unknownCount = unknown,
        suggestedRating = suggested,
        completed = completed,
        nextDueDay = nextDueDay,
    )

    private fun setChat(
        session: Session,
        info: ReviewSessionInfo?,
        previewMap: Map<Int, String> = preview,
    ) {
        rateResult = true
        rateCalls.clear()
        sessionState = mutableStateOf(session)
        infoState = mutableStateOf(info)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ChatScreen(
                    session = sessionState.value,
                    notes = emptyList(),
                    isGenerating = false,
                    isThisSessionGenerating = false,
                    snackbarHostState = SnackbarHostState(),
                    onBack = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onSubmitAnswer = { _, _, _, _ -> },
                    onDraftChange = {},
                    onDelete = {},
                    reviewInfo = infoState.value,
                    reviewPreview = previewMap,
                    onRateReview = { rating ->
                        rateCalls += rating
                        if (rateResult) {
                            infoState.value = infoState.value?.copy(
                                completed = true,
                                nextDueDay = previewMap[rating],
                            )
                        }
                        rateResult
                    },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `non review session shows no review bar or rating entry`() {
        setChat(plainPracticeSession(), info = null)

        composeRule.onNodeWithTag("review_bar").assertDoesNotExist()
        composeRule.onNodeWithText("完成并自评").assertDoesNotExist()
        composeRule.onNodeWithTag("review_bar_rate").assertDoesNotExist()
        // 普通练习仍正常显示输入栏
        composeRule.onNodeWithTag("chat_input").assertExists()
    }

    @Test
    fun `review bar shows title target answered difficulty and hint before answering`() {
        setChat(reviewSession(), info(answered = 0, suggested = null))

        composeRule.onNodeWithTag("review_bar").assertExists()
        composeRule.onNodeWithTag("review_bar_title").assertTextEquals("贝叶斯公式")
        composeRule.onNodeWithTag("review_bar_meta").assertTextEquals("目标 2 题 · 已答 0 题 · 难度 标准")
        composeRule.onNodeWithTag("review_bar_hint").assertTextEquals("先作答至少一题，再完成并自评")
        composeRule.onNodeWithTag("review_bar_rate").assertExists().assertIsEnabled()
        // 普通会话标题仍是会话标题
        composeRule.onNodeWithText("复习：贝叶斯公式").assertExists()
    }

    @Test
    fun `cannot submit with zero answers then preselects previews allows change and completes`() {
        setChat(reviewSession(), info(answered = 0, suggested = null))

        // 未作答：打开自评框，提示先答一题；选项/确认禁用
        composeRule.onNodeWithTag("review_bar_rate").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_dialog").assertExists()
        composeRule.onNodeWithTag("review_rating_need_answer").assertExists()
        composeRule.onNodeWithText("至少作答一题后才能完成自评", substring = true).assertExists()
        composeRule.onNodeWithTag("review_rating_confirm").assertIsNotEnabled()
        composeRule.onNodeWithTag("review_rating_1").assertIsNotEnabled()
        composeRule.onNodeWithTag("review_rating_next_1", useUnmergedTree = true).assertTextEquals("下次：2026-12-30")
        composeRule.onNodeWithTag("review_rating_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_dialog").assertDoesNotExist()
        composeRule.runOnIdle { assertTrue(rateCalls.isEmpty()) }

        // 作答 1 题且判定正确 → 建议“记得”(3) 预选；四档预览可见
        composeRule.runOnIdle {
            infoState.value = info(answered = 1, correct = 1, unknown = 0, suggested = 3)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_bar_meta").assertTextEquals("目标 2 题 · 已答 1 题 · 难度 标准")
        composeRule.onNodeWithTag("review_bar_hint").assertDoesNotExist()
        composeRule.onNodeWithTag("review_bar_rate").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_progress").assertTextEquals("已作答 1 / 目标 2 题")
        composeRule.onNodeWithTag("review_rating_suggestion").assertTextContains("预选「记得」", substring = true)
        composeRule.onNodeWithTag("review_rating_3").assertIsSelected()
        composeRule.onNodeWithTag("review_rating_next_1", useUnmergedTree = true).assertTextEquals("下次：2026-12-30")
        composeRule.onNodeWithTag("review_rating_next_2", useUnmergedTree = true).assertTextEquals("下次：2027-01-02")
        composeRule.onNodeWithTag("review_rating_next_3", useUnmergedTree = true).assertTextEquals("下次：2027-01-04")
        composeRule.onNodeWithTag("review_rating_next_4", useUnmergedTree = true).assertTextEquals("下次：2027-01-16")
        composeRule.onNodeWithTag("review_rating_confirm").assertIsEnabled()

        // 改选“模糊”(2) → 确认发送 2；完成后显示“已完成 · 下次 2027-01-02”且不再能评分
        composeRule.onNodeWithTag("review_rating_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_2").assertIsSelected()
        composeRule.onNodeWithTag("review_rating_3").assertIsNotSelected()
        composeRule.onNodeWithTag("review_rating_confirm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_dialog").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(listOf(2), rateCalls) }

        composeRule.onNodeWithTag("review_bar_completed").assertTextEquals("已完成 · 下次 2027-01-02")
        composeRule.onNodeWithTag("review_bar_rate").assertDoesNotExist()
        composeRule.onNodeWithTag("review_bar_hint").assertDoesNotExist()
        composeRule.onNodeWithText("完成并自评").assertDoesNotExist()
    }

    @Test
    fun `suggested rating follows answers and failure keeps dialog with error and no double submit`() {
        // 3 题：1 对、1 错、1 未判定 → 多数正确/混合 → 建议“模糊”(2)
        setChat(reviewSession(), info(answered = 3, correct = 1, unknown = 1, suggested = 2))
        rateResult = false

        composeRule.onNodeWithTag("review_bar_rate").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_2").assertIsSelected()
        composeRule.onNodeWithTag("review_rating_suggestion").assertTextContains("预选「模糊」", substring = true)

        composeRule.onNodeWithTag("review_rating_confirm").performClick()
        composeRule.waitForIdle()
        // 保存失败：对话框保留并显示错误，未显示完成态，可重试
        composeRule.onNodeWithTag("review_rating_dialog").assertExists()
        composeRule.onNodeWithTag("review_rating_error").assertTextContains("自评保存失败，请重试", substring = true)
        composeRule.onNodeWithTag("review_bar_completed").assertDoesNotExist()
        composeRule.runOnIdle {
            assertEquals(listOf(2), rateCalls)
            assertTrue(infoState.value?.completed == false)
        }

        // 重试成功 → 关闭并显示完成；下一次点不到评分按钮
        composeRule.runOnIdle { rateResult = true }
        composeRule.onNodeWithTag("review_rating_confirm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_dialog").assertDoesNotExist()
        composeRule.onNodeWithTag("review_bar_completed").assertTextEquals("已完成 · 下次 2027-01-02")
        composeRule.onNodeWithTag("review_bar_rate").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(listOf(2, 2), rateCalls) }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `narrow 360dp review bar and rating dialog stay usable`() {
        setChat(reviewSession(), info(answered = 1, correct = 1, unknown = 0, suggested = 3))

        composeRule.onNodeWithTag("review_bar_title").assertExists()
        composeRule.onNodeWithTag("review_bar_rate").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_rating_dialog").assertExists()
        composeRule.onNodeWithTag("review_rating_3").assertIsSelected()
        composeRule.onNodeWithTag("review_rating_next_3", useUnmergedTree = true).assertTextEquals("下次：2027-01-04")
        composeRule.onNodeWithTag("review_rating_confirm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_bar_completed").assertTextEquals("已完成 · 下次 2027-01-04")
        composeRule.runOnIdle { assertEquals(listOf(3), rateCalls) }
    }
}
