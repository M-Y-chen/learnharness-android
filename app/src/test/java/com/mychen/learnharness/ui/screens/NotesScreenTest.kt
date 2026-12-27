package com.mychen.learnharness.ui.screens

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class NotesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var practiceCalls = 0

    private fun note(
        id: String,
        sessionId: String,
        sessionTitle: String,
        title: String,
        content: String,
        updatedAt: Long = 100,
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 1_700_000_000_000L,
        title = title,
        content = content,
        createdAt = updatedAt,
        updatedAt = updatedAt,
    )

    private val sampleNotes = listOf(
        note("n1", "s1", "贝叶斯定理", "贝叶斯公式", "后验 ∝ 似然 × 先验", updatedAt = 300),
        note("n2", "s1", "贝叶斯定理", "先验与后验", "先验是更新前的信念", updatedAt = 200),
        note("n3", "s2", "线性代数", "矩阵乘法", "行乘列，再求和", updatedAt = 100),
    )

    private fun setNotes(initial: List<NotePoint> = sampleNotes, initialSelected: List<String> = emptyList()) {
        practiceCalls = 0
        val working = mutableStateListOf<NotePoint>().apply { addAll(initial) }
        val selected = mutableStateListOf<String>().apply { addAll(initialSelected) }
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                NotesScreen(
                    notes = working.toList(),
                    selectedIds = selected.toList(),
                    onToggleSelect = { id ->
                        if (id in selected) selected.remove(id) else selected.add(id)
                    },
                    onDeleteNote = { id -> working.removeAll { it.id == id } },
                    onStartPractice = { practiceCalls++ },
                    onClearSelection = { selected.clear() },
                )
            }
        }
    }

    @Test
    fun `groups notes by source session and shows titles`() {
        setNotes()

        composeRule.onNodeWithText("知识要点").assertExists()
        composeRule.onNodeWithText("按来源会话整理 · 共 3 条").assertExists()
        composeRule.onNodeWithText("贝叶斯定理").assertExists()
        composeRule.onNodeWithText("线性代数").assertExists()
        composeRule.onAllNodesWithText("来源会话 · ", substring = true).assertCountEquals(2)
        composeRule.onNodeWithText("2 条要点", substring = true).assertExists()
        composeRule.onNodeWithText("1 条要点", substring = true).assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()
        composeRule.onNodeWithText("先验与后验").assertExists()
        composeRule.onNodeWithText("矩阵乘法").assertExists()
        composeRule.onNodeWithTag("note_card_n1").assertExists()
    }

    @Test
    fun `search filters by title and content and can be cleared`() {
        setNotes()

        composeRule.onNodeWithTag("notes_search").performTextInput("矩阵")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("矩阵乘法").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertDoesNotExist()
        composeRule.onNodeWithText("搜索到 1 条 · 共 3 条").assertExists()

        // 按内容搜索
        composeRule.onNodeWithContentDescription("清空搜索").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notes_search").performTextInput("先验是更新前")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("先验与后验").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertDoesNotExist()
        composeRule.onNodeWithText("矩阵乘法").assertDoesNotExist()

        // 无结果
        composeRule.onNodeWithContentDescription("清空搜索").performClick()
        composeRule.onNodeWithTag("notes_search").performTextInput("不存在的关键词")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("没有找到匹配的要点").assertExists()

        // 清空恢复全部
        composeRule.onNodeWithContentDescription("清空搜索").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()
        composeRule.onNodeWithText("矩阵乘法").assertExists()
    }

    @Test
    fun `empty library shows guidance and disables practice`() {
        setNotes(initial = emptyList())

        composeRule.onNodeWithText("还没有知识要点").assertExists()
        composeRule.onNodeWithText("勾选要点后开始练习").assertExists()
        composeRule.onNodeWithTag("notes_start_practice").assertIsNotEnabled()
        composeRule.onNodeWithText("按来源会话整理 · 共 0 条").assertExists()
    }

    @Test
    fun `selecting notes enables practice and clear selection resets it`() {
        setNotes()

        composeRule.onNodeWithTag("notes_start_practice").assertIsNotEnabled()

        composeRule.onNodeWithText("贝叶斯公式").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("已选 1 条要点").assertCountEquals(2)
        composeRule.onNodeWithTag("notes_start_practice").assertIsEnabled()

        composeRule.onNodeWithText("矩阵乘法").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("已选 2 条要点").assertCountEquals(2)

        // 直接开始练习（由上层决定已配置/跳转设置）
        composeRule.onNodeWithTag("notes_start_practice").performClick()
        composeRule.runOnIdle { assertEquals(1, practiceCalls) }

        // 清空选择
        composeRule.onNodeWithTag("notes_clear_selection").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("勾选要点后开始练习").assertExists()
        composeRule.onNodeWithTag("notes_start_practice").assertIsNotEnabled()
    }

    @Test
    fun `deleting a note asks for confirmation and removes only that note`() {
        setNotes()

        composeRule.onNodeWithContentDescription("删除要点：贝叶斯公式").performClick()
        composeRule.onNodeWithText("删除这条要点？").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertExists() // 确认前仍存在

        composeRule.onNodeWithText("取消").performClick()
        composeRule.onNodeWithText("删除这条要点？").assertDoesNotExist()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()

        composeRule.onNodeWithContentDescription("删除要点：贝叶斯公式").performClick()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("删除这条要点？").assertDoesNotExist()
        composeRule.onNodeWithText("贝叶斯公式").assertDoesNotExist()
        composeRule.onNodeWithText("先验与后验").assertExists()
        composeRule.onNodeWithText("矩阵乘法").assertExists()
        composeRule.onNodeWithText("按来源会话整理 · 共 2 条").assertExists()
    }
}
