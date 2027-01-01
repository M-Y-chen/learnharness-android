package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 发现卡按设计是纯文本（AI 提示词也要求纯文本、不要反斜杠）；若模型仍带出 LaTeX，
 * 卡片摘要与详情正文会做可读化兜底，不把 `$...$` / `\frac` 源码直接展示给用户。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class DiscoverFormulaPreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val formula = "条件概率 \$P(A|B)=\\frac{P(A \\cap B)}{P(B)}\$ 表示……"
    private val readable = "条件概率 P(A|B)=P(A ∩ B)/P(B) 表示……"

    @Test
    fun `ai card summary and detail body show readable formula text instead of raw latex`() {
        val card = DiscoverCard(
            id = "formula-ai",
            title = "条件概率",
            summary = formula,
            body = "$formula\n\n第二段正文。",
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.BASIC,
            tags = listOf("概率", "条件概率"),
            art = DiscoverArt.PROBABILITY,
            readMinutes = 1,
            isAi = true,
        )
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                DiscoverScreen(
                    aiCards = listOf(card),
                    sessions = listOf(
                        Session(
                            id = "seed-record-session",
                            mode = SessionMode.LEARN,
                            title = "占位学习记录",
                            goal = "占位学习记录",
                        ),
                    ),
                    onAutoGenerate = {},
                    onOpenMenu = {},
                )
            }
        }
        composeRule.waitForIdle()

        // 列表摘要已转换，页面不出现原始 LaTeX。
        composeRule.onNodeWithText(readable).assertExists()
        composeRule.onNodeWithText("\\frac", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("\$P(A|B)", substring = true).assertDoesNotExist()

        composeRule.onNodeWithTag("discover_card_formula-ai").performClick()
        composeRule.waitForIdle()

        // 详情弹窗中的导语与正文也不含原始 LaTeX，正文段落仍保留。
        composeRule.onNode(hasTestTag("discover_detail") and hasAnyDescendant(hasText(readable))).assertExists()
        composeRule.onNode(hasTestTag("discover_detail") and hasAnyDescendant(hasText("第二段正文。", substring = true)))
            .assertExists()
        composeRule.onNodeWithText("\\frac", substring = true).assertDoesNotExist()
    }
}
