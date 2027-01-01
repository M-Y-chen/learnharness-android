package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.mychen.learnharness.review.ReviewSource
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 复习页只能展示单行摘要的位置：正文含 LaTeX 公式时经轻量可读化后展示，
 * 不能把 `$...$` / `\frac` 原始源码直接露在任务卡片或未入队来源行里。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ReviewScreenFormulaPreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val formula = "条件概率 \$P(A|B)=\\frac{P(A \\cap B)}{P(B)}\$ 表示……"
    private val readable = "条件概率 P(A|B)=P(A ∩ B)/P(B) 表示……"

    private fun setReview() {
        val itemId = "android:note:f1"
        val sourceId = "f2"
        val state = testReviewState(
            items = listOf(
                testItem(
                    id = itemId,
                    title = "条件概率",
                    dueDay = TEST_TODAY,
                    sourceTitle = "概率课",
                    content = formula,
                ),
            ),
        ).copy(
            sources = listOf(
                ReviewSource(
                    id = sourceId,
                    title = "条件概率来源",
                    content = formula,
                    sessionTitle = "概率课",
                    enrolled = false,
                ),
            ),
        )
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ReviewScreen(
                    review = state,
                    now = { testNowMs() },
                    clockTickMillis = 0L,
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun scrollListTo(tag: String) {
        composeRule.onNodeWithTag("review_list").performScrollToNode(hasTestTag(tag))
        composeRule.waitForIdle()
    }

    @Test
    fun `review task summary and unenrolled source preview hide raw latex`() {
        setReview()

        // 今日复习任务卡片的一行摘要：来自信息保留，公式变成可读符号。
        val itemSummaryTag = "review_task_summary_android:note:f1"
        scrollListTo(itemSummaryTag)
        composeRule.onNodeWithTag(itemSummaryTag)
            .assertTextEquals("来自：概率课 · $readable")

        // 未入队来源行：来自 + 标题来源 + 可读正文摘要，不显示原始 LaTeX。
        val sourceSummaryTag = "review_source_summary_f2"
        scrollListTo(sourceSummaryTag)
        composeRule.onNodeWithTag(sourceSummaryTag)
            .assertTextEquals("来自：概率课 · $readable")

        composeRule.onNodeWithText("\\frac", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("\$P(A|B)", substring = true).assertDoesNotExist()
    }
}
