package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.ui.components.QuizOverrideDraft
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 隐藏菜单的「本次学习选项」：参考要点开关 + 出题设置，保存/取消/校验。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class LearningOptionsDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var appliedUseNotes: Boolean? = null
    private var appliedDraft: QuizOverrideDraft? = null
    private var dismissed = 0

    private fun setDialog(
        noteCount: Int = 1,
        useNotes: Boolean = true,
        quiz: QuizPrefs = QuizPrefs(),
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                LearningOptionsDialog(
                    noteCount = noteCount,
                    useNotes = useNotes,
                    quizDefaults = quiz,
                    overrides = emptyMap(),
                    initialDraft = QuizOverrideDraft.EMPTY,
                    onApply = { use, draft ->
                        appliedUseNotes = use
                        appliedDraft = draft
                    },
                    onDismiss = { dismissed++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `shows notes switch and quiz section and saves both`() {
        setDialog(noteCount = 3, useNotes = true)

        composeRule.onNodeWithText("本次学习选项").assertExists()
        composeRule.onNodeWithText("共 3 条要点会带入本次学习，AI 会按需参考").assertExists()
        composeRule.onNodeWithTag("learning_options_use_notes").assertIsOn()
        composeRule.onNodeWithTag("learning_options_use_notes").performClick()
        composeRule.onNodeWithTag("learning_options_use_notes").assertIsOff()

        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("5")
        composeRule.onNodeWithTag("home_quiz_check").performScrollTo().performTextInput("2")
        composeRule.onNodeWithTag("learning_options_apply").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(false, appliedUseNotes)
            assertEquals("5", appliedDraft?.probeText)
            assertEquals("2", appliedDraft?.checkText)
            assertEquals(0, dismissed)
        }
    }

    @Test
    fun `cancel does not apply changes`() {
        setDialog()
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("4")
        composeRule.onNodeWithTag("learning_options_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertNull(appliedDraft)
            assertNull(appliedUseNotes)
            assertEquals(1, dismissed)
        }
    }

    @Test
    fun `invalid override shows inline error and blocks save`() {
        setDialog()
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("9")
        composeRule.onNodeWithTag("learning_options_apply").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertNull("非法输入不应保存", appliedDraft) }
        composeRule.onNodeWithTag("home_quiz_error").performScrollTo()
            .assertTextContains("请先修正出题设置中的输入", substring = true)
        composeRule.onNodeWithText("请输入 1–8 的整数").assertExists()
    }

    @Test
    fun `without notes the reference switch is disabled and off`() {
        setDialog(noteCount = 0, useNotes = true)
        composeRule.onNodeWithTag("learning_options_use_notes").assertIsNotEnabled()
        composeRule.onNodeWithTag("learning_options_use_notes").assertIsOff()
        composeRule.onNodeWithText("暂无已学要点；完成学习后会自动出现在这里").assertExists()

        composeRule.onNodeWithTag("learning_options_apply").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(false, appliedUseNotes) }
    }

    @Test
    fun `difficulty is carried into the applied draft`() {
        setDialog()
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_difficulty_challenge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_options_apply").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(Difficulty.CHALLENGE, appliedDraft?.difficulty) }
    }
}
