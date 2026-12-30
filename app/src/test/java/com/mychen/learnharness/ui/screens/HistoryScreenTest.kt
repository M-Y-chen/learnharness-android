package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.PlanStep
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 历史对话（隐藏菜单）：以往会话的时间/进度/生成状态、继续、删除与空状态。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class HistoryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var opened: String? = null
    private var deleted: String? = null
    private var menuClicks = 0
    private var newLearning = 0

    private fun setHistory(
        sessions: List<Session> = emptyList(),
        generatingSessionId: String? = null,
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                HistoryScreen(
                    sessions = sessions,
                    generatingSessionId = generatingSessionId,
                    onOpenSession = { opened = it },
                    onDeleteSession = { deleted = it },
                    onOpenMenu = { menuClicks++ },
                    onNewLearning = { newLearning++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `empty history explains the new entry and offers it`() {
        setHistory()

        composeRule.onNodeWithText("历史对话").assertExists()
        composeRule.onNodeWithText("还没有学习对话").assertExists()
        composeRule.onNodeWithTag("history_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }

        composeRule.onNodeWithTag("history_new_learning").performClick()
        composeRule.runOnIdle { assertEquals(1, newLearning) }
    }

    @Test
    fun `sessions show mode time progress and generation state and can be reopened`() {
        val now = java.time.LocalDate.now().atTime(12, 0)
            .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val learn = Session(
            id = "learn",
            mode = SessionMode.LEARN,
            title = "贝叶斯定理",
            goal = "目标",
            createdAt = now,
            updatedAt = now,
            plan = LearningPlan(
                listOf(
                    PlanStep("s1", "摸底", PlanStatus.DONE),
                    PlanStep("s2", "讲解", PlanStatus.ACTIVE),
                ),
            ),
            questionIds = listOf("q1"),
        )
        val practice = Session(
            id = "practice",
            mode = SessionMode.PRACTICE,
            title = "概率练习",
            goal = "概率",
            createdAt = now - 60_000,
            updatedAt = now - 60_000,
            questionIds = listOf("q1", "q2"),
        )
        setHistory(sessions = listOf(learn, practice), generatingSessionId = "learn")

        composeRule.onNodeWithText("共 2 个", substring = true).assertExists()
        composeRule.onNodeWithText("贝叶斯定理").assertExists()
        composeRule.onNodeWithText("概率练习").assertExists()
        composeRule.onNodeWithText("进度 2/2").assertExists()
        composeRule.onNodeWithText("已出 2 题").assertExists()
        composeRule.onNodeWithText("生成中").assertExists()
        composeRule.onAllNodesWithText("今天", substring = true).assertCountEquals(2)

        composeRule.onNodeWithTag("session_card_learn").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals("learn", opened) }
    }

    @Test
    fun `session menu and long press both ask for delete confirmation`() {
        val now = System.currentTimeMillis()
        fun session(id: String, title: String) = Session(
            id = id,
            mode = SessionMode.LEARN,
            title = title,
            createdAt = now,
            updatedAt = now,
        )
        setHistory(sessions = listOf(session("learn", "贝叶斯定理"), session("other", "线性代数")))

        // 菜单 → 删除 → 二次确认
        composeRule.onNodeWithContentDescription("会话更多操作：贝叶斯定理").performScrollTo().performClick()
        composeRule.onNodeWithText("删除会话").performClick()
        composeRule.onNodeWithText("删除会话？").assertExists()
        composeRule.runOnIdle { assertNull(deleted) }
        composeRule.onNodeWithText("取消").performClick()
        composeRule.onNodeWithText("删除会话？").assertDoesNotExist()
        composeRule.runOnIdle { assertNull(deleted) }

        composeRule.onNodeWithContentDescription("会话更多操作：贝叶斯定理").performScrollTo().performClick()
        composeRule.onNodeWithText("删除会话").performClick()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.runOnIdle { assertEquals("learn", deleted) }
        composeRule.onNodeWithText("删除会话？").assertDoesNotExist()

        // 长按 → 同样弹出确认
        composeRule.onNodeWithTag("session_card_other").performScrollTo().performTouchInput { longClick() }
        composeRule.onNodeWithText("删除会话？").assertExists()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.runOnIdle { assertEquals("other", deleted) }
    }
}
