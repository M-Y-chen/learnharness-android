package com.mychen.learnharness.ui.screens

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Home「出题设置（本次）」折叠区：默认跟随、输入校验、重置、学习/练习覆盖参数。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class HomeReviewOverridesTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var learning: Pair<Triple<String, String, Boolean>, StudyOverrides?>? = null
    private var practice: Pair<Pair<String, List<String>>, StudyOverrides?>? = null
    private var legacyCalls = 0

    private fun note(id: String, title: String, content: String = "内容") = NotePoint(
        id = id,
        sessionId = "s0",
        sessionTitle = "旧课程",
        title = title,
        content = content,
        createdAt = 10,
        updatedAt = 10,
    )

    private fun setHome(
        notes: List<NotePoint> = emptyList(),
        quiz: QuizPrefs = QuizPrefs(),
        overrides: Map<String, Override> = emptyMap(),
    ) {
        learning = null
        practice = null
        legacyCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                HomeScreen(
                    sessions = emptyList(),
                    notes = notes,
                    configured = true,
                    generatingSessionId = null,
                    onStartLearning = { _, _, _ -> legacyCalls++; true },
                    onStartPractice = { _, _ -> legacyCalls++; true },
                    onOpenSession = {},
                    onDeleteSession = {},
                    onOpenSettings = {},
                    quizDefaults = quiz,
                    overrides = overrides,
                    onStartLearningWithOverrides = { goal, background, useNotes, overrides ->
                        learning = Triple(goal, background, useNotes) to overrides
                        true
                    },
                    onStartPracticeWithOverrides = { topic, noteIds, overrides ->
                        practice = (topic to noteIds) to overrides
                        true
                    },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun fieldText(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    @Test
    fun `collapsed by default follows global defaults without overrides`() {
        setHome()

        composeRule.onNodeWithText("出题设置（本次）").performScrollTo().assertExists()
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 摸底 3 题 · 每步检查 1 题 · 难度 自适应")
        // 折叠时不显示字段
        composeRule.onNodeWithTag("home_quiz_probe").assertDoesNotExist()
        composeRule.onNodeWithTag("home_quiz_section").assertDoesNotExist()

        composeRule.onNodeWithTag("home_goal_input").performScrollTo().performTextInput("理解贝叶斯定理")
        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(Triple("理解贝叶斯定理", "", false), learning?.first)
            assertNull("未调整时应传 null（跟随全局）", learning?.second)
            assertEquals(0, legacyCalls)
        }
        // 开始成功后表单清空
        assertEquals("", fieldText("home_goal_input"))
    }

    @Test
    fun `expanded learn overrides pass probe check and difficulty then reset after start`() {
        setHome()

        composeRule.onNodeWithTag("home_goal_input").performScrollTo().performTextInput("目标A")
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_section").assertExists()
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("5")
        composeRule.onNodeWithTag("home_quiz_check").performScrollTo().performTextInput("2")
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_difficulty_challenge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("已自定义 · 摸底 5 题 · 每步检查 2 题 · 难度 挑战")

        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            val overrides = learning?.second
            assertEquals(5, overrides?.probeCount)
            assertEquals(2, overrides?.checkCount)
            assertEquals(Difficulty.CHALLENGE, overrides?.difficulty)
            // 学习不使用练习/复习题量字段
            assertNull(overrides?.practiceCount)
            assertNull(overrides?.perPointCount)
        }
        // 成功开始后本次覆盖重置
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 摸底 3 题 · 每步检查 1 题 · 难度 自适应")
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo()
        assertEquals("", fieldText("home_quiz_probe"))
        composeRule.onNodeWithTag("home_quiz_reset").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun `invalid override input blocks start with inline errors`() {
        setHome()

        composeRule.onNodeWithTag("home_goal_input").performScrollTo().performTextInput("目标")
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("9")
        composeRule.onNodeWithTag("home_quiz_check").performScrollTo().performTextInput("6")
        composeRule.waitForIdle()

        composeRule.onNodeWithText("请输入 1–8 的整数").assertExists()
        composeRule.onNodeWithText("请输入 1–5 的整数").assertExists()

        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertNull("非法输入不应开始会话", learning)
            assertEquals(0, legacyCalls)
        }
        composeRule.onNodeWithTag("home_quiz_error").performScrollTo()
            .assertTextContains("请先修正出题设置中的输入", substring = true)
        // 未再次点击开始时不会显示提交错误

        // 修正后可以开始并传入覆盖
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextReplacement("4")
        composeRule.onNodeWithTag("home_quiz_check").performScrollTo().performTextReplacement("3")
        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(4, learning?.second?.probeCount)
            assertEquals(3, learning?.second?.checkCount)
        }
        composeRule.onNodeWithTag("home_quiz_error").assertDoesNotExist()
    }

    @Test
    fun `reset clears overrides and re-disables reset button`() {
        setHome()
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_reset").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("5")
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_difficulty_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("已自定义 · 摸底 5 题 · 每步检查 1 题 · 难度 基础", substring = true)
        composeRule.onNodeWithTag("home_quiz_reset").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 摸底 3 题 · 每步检查 1 题 · 难度 自适应")
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo()
        assertEquals("", fieldText("home_quiz_probe"))
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo()
        composeRule.onNodeWithText("跟随默认（自适应）").assertExists()
        composeRule.onNodeWithTag("home_quiz_reset").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun `practice without selected notes passes total count and difficulty`() {
        setHome()
        composeRule.onNodeWithTag("home_mode_practice").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_quiz_practice").assertExists()
        composeRule.onNodeWithTag("home_quiz_per_point").assertDoesNotExist()
        composeRule.onNodeWithTag("home_quiz_practice").performScrollTo().performTextInput("9")
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_difficulty_basic").performClick()
        composeRule.onNodeWithTag("home_topic_input").performScrollTo().performTextInput("概率专项")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals("概率专项" to emptyList<String>(), practice?.first)
            val overrides = practice?.second
            assertEquals(9, overrides?.practiceCount)
            assertEquals(Difficulty.BASIC, overrides?.difficulty)
            assertNull(overrides?.perPointCount)
            assertNull(overrides?.probeCount)
        }
        // 成功后表单与本次覆盖清空
        assertEquals("", fieldText("home_topic_input"))
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 自由练习 5 题", substring = true)
    }

    @Test
    fun `practice with selected notes defaults to per item overrides and passes unified count`() {
        setHome(
            notes = listOf(note("n1", "要点甲"), note("n2", "要点乙")),
            quiz = QuizPrefs(difficulty = Difficulty.STANDARD, perPointCount = 2, practiceCount = 7),
            overrides = mapOf(
                "android:note:n1" to Override(questionCount = 4, difficulty = Difficulty.CHALLENGE),
            ),
        )
        composeRule.onNodeWithTag("home_mode_practice").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 未选要点：显示总题量
        composeRule.onNodeWithTag("home_quiz_practice").assertExists()
        composeRule.onNodeWithTag("home_quiz_per_point").assertDoesNotExist()

        // 选中 n1（单点 4 题/挑战）→ 显示每知识点题量，默认跟随单点
        composeRule.onNodeWithText("要点甲").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_per_point").performScrollTo().assertExists()
        composeRule.onNodeWithTag("home_quiz_practice").assertDoesNotExist()
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 每知识点 4 题 · 难度 挑战")
        composeRule.onNodeWithTag("home_quiz_practice_hint")
            .assertTextContains("已选要点的默认题量：4 题；默认难度：挑战", substring = true)

        // 统一每知识点 3 题 + 标准难度
        composeRule.onNodeWithTag("home_quiz_per_point").performScrollTo().performTextInput("3")
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_difficulty_standard").performClick()
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("" to listOf("n1"), practice?.first)
            val overrides = practice?.second
            assertEquals(3, overrides?.perPointCount)
            assertEquals(Difficulty.STANDARD, overrides?.difficulty)
            // 选了知识点时不传总题量
            assertNull(overrides?.practiceCount)
        }

        // 选两个要点（默认值不同）→ 摘要提示按各要点设置；未覆盖时传 null
        composeRule.onNodeWithText("要点甲").performScrollTo().performClick()
        composeRule.onNodeWithText("要点乙").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 每知识点 按各要点设置（2 题） · 难度 按各要点设置")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("" to listOf("n1", "n2"), practice?.first)
            assertNull("未调整时跟随各要点单点/全局 → 传 null", practice?.second)
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `narrow 360dp home shows collapsible quiz section and starts with overrides`() {
        setHome()
        composeRule.onNodeWithTag("home_goal_input").performScrollTo().performTextInput("窄屏目标")
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_probe").performScrollTo().performTextInput("4")
        composeRule.onNodeWithTag("home_quiz_check").performScrollTo().performTextInput("2")
        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("窄屏目标", learning?.first?.first)
            assertEquals(4, learning?.second?.probeCount)
            assertEquals(2, learning?.second?.checkCount)
        }
    }
}
