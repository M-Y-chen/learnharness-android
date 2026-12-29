package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.NotePoint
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var startedLearning: Triple<String, String, Boolean>? = null
    private var startedPractice: Pair<String, List<String>>? = null
    private var openedSession: String? = null
    private var deletedSession: String? = null
    private var settingsOpened = 0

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
        sessions: List<Session> = emptyList(),
        notes: List<NotePoint> = emptyList(),
        configured: Boolean = true,
        generatingSessionId: String? = null,
        learningResult: Boolean = true,
        practiceResult: Boolean = true,
        usingFreeTier: Boolean = false,
        usingProTier: Boolean = false,
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                HomeScreen(
                    sessions = sessions,
                    notes = notes,
                    configured = configured,
                    generatingSessionId = generatingSessionId,
                    onStartLearning = { goal, background, useNotes ->
                        startedLearning = Triple(goal, background, useNotes)
                        learningResult
                    },
                    onStartPractice = { topic, ids ->
                        startedPractice = topic to ids
                        practiceResult
                    },
                    onOpenSession = { openedSession = it },
                    onDeleteSession = { deletedSession = it },
                    onOpenSettings = { settingsOpened++ },
                    usingFreeTier = usingFreeTier,
                    usingProTier = usingProTier,
                )
            }
        }
    }

    @Test
    fun `shows simplified brand and hides empty states when unconfigured`() {
        setHome(configured = false)

        composeRule.onNodeWithText("理阶").assertExists()
        composeRule.onNodeWithContentDescription("理阶").assertExists()
        composeRule.onNodeWithText("你想学什么？").assertExists()
        composeRule.onNodeWithText("LearnHarness").assertDoesNotExist()
        composeRule.onNodeWithText("非官方二创版").assertDoesNotExist()
        composeRule.onNodeWithText("Qingxue").assertDoesNotExist()
        composeRule.onNodeWithText("轻学").assertDoesNotExist()
        composeRule.onNodeWithText("账号").assertDoesNotExist()
        // 没有知识要点时不显示参考要点开关；没有会话时不显示「最近会话」与空状态。
        composeRule.onNodeWithTag("home_use_notes").assertDoesNotExist()
        composeRule.onNodeWithText("参考已学知识要点").assertDoesNotExist()
        composeRule.onNodeWithText("最近会话").assertDoesNotExist()
        composeRule.onNodeWithText("还没有学习记录").assertDoesNotExist()
        composeRule.onNodeWithText("共 0 个").assertDoesNotExist()
        // 首次使用的配置引导仍然保留。
        composeRule.onNodeWithText("尚未配置模型服务").assertExists()
        composeRule.onNodeWithText("开始学习").assertExists()

        composeRule.onNodeWithTag("home_open_settings").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, settingsOpened) }

        // 空目标不能开始学习
        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.onNodeWithText("请输入学习目标").assertExists()
        composeRule.runOnIdle { assertNull(startedLearning) }
    }

    @Test
    fun `compact free tier notice is shown only when free tier is active`() {
        setHome(configured = true, usingFreeTier = true)

        composeRule.onNodeWithTag("home_free_tier_notice").performScrollTo().assertExists()
        composeRule.onNodeWithText("经发布者代理，每日限额", substring = true).assertExists()
        composeRule.onNodeWithText("你想学什么？").assertExists()
    }

    @Test
    fun `pro notice replaces free notice when using pro model`() {
        setHome(configured = true, usingFreeTier = true, usingProTier = true)

        composeRule.onNodeWithTag("home_pro_notice").performScrollTo().assertExists()
        composeRule.onNodeWithTag("home_free_tier_notice").assertDoesNotExist()
        composeRule.onNodeWithText("deepseek-v4-pro", substring = true).assertExists()
        composeRule.onNodeWithText("你想学什么？").assertExists()
    }

    @Test
    fun `learning form validates and passes goal background and note toggle`() {
        setHome(notes = listOf(note("n1", "旧要点")), configured = true)

        // 有要点时“参考已学知识要点”默认开启
        composeRule.onNodeWithTag("home_use_notes").performScrollTo().assertIsOn()

        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.onNodeWithText("请输入学习目标").assertExists()
        composeRule.runOnIdle { assertNull(startedLearning) }

        composeRule.onNodeWithTag("home_goal_input").performScrollTo().performTextInput("理解贝叶斯定理")
        composeRule.onNodeWithTag("home_background_input").performScrollTo().performTextInput("学过概率论")
        // 输入后错误提示消失
        composeRule.onNodeWithText("请输入学习目标").assertDoesNotExist()

        // 关闭参考要点开关
        composeRule.onNodeWithTag("home_use_notes").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_use_notes").assertIsOff()

        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(Triple("理解贝叶斯定理", "学过概率论", false), startedLearning)
        }
    }

    @Test
    fun `learning with notes keeps reference switch on by default`() {
        setHome(notes = listOf(note("n1", "旧要点")), configured = true)

        composeRule.onNodeWithTag("home_goal_input").performScrollTo().performTextInput("新的目标")
        composeRule.onNodeWithTag("home_start_learning").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(Triple("新的目标", "", true), startedLearning)
        }
    }

    @Test
    fun `practice form validates and passes topic and selected notes`() {
        setHome(
            notes = listOf(note("n1", "要点甲"), note("n2", "要点乙")),
            configured = true,
        )

        composeRule.onNodeWithTag("home_mode_practice").performScrollTo().performClick()
        composeRule.onNodeWithText("你想练什么？").assertExists()
        composeRule.onNodeWithText("练习主题（可选）").assertExists()
        composeRule.onNodeWithText("选择知识要点").assertExists()

        // 既没有主题也没有勾选要点 → 提示错误
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.onNodeWithText("请输入练习主题，或至少选择一条知识要点").assertExists()
        composeRule.runOnIdle { assertNull(startedPractice) }

        // 勾选一条要点后即可开始
        composeRule.onNodeWithText("要点甲").performScrollTo().performClick()
        composeRule.onNodeWithText("已选 1 条").assertExists()
        composeRule.onNodeWithText("请输入练习主题，或至少选择一条知识要点").assertDoesNotExist()
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals("" to listOf("n1"), startedPractice)
        }

        // 成功后表单清空；只填主题也可以开始
        composeRule.onNodeWithText("已选 1 条").assertDoesNotExist()
        composeRule.onNodeWithTag("home_topic_input").performScrollTo().performTextInput("概率专项")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals("概率专项" to emptyList<String>(), startedPractice)
        }
    }

    @Test
    fun `recent sessions show mode time progress and generation state`() {
        // 固定为「今天中午」而不是当前时刻，避免测试恰好在午夜后运行（now-60s 变成「昨天」）导致“今天”计数断言不稳定。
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
        setHome(
            sessions = listOf(learn, practice),
            configured = true,
            generatingSessionId = "learn",
        )

        composeRule.onNodeWithText("最近会话").performScrollTo().assertExists()
        composeRule.onNodeWithText("共 2 个").assertExists()
        composeRule.onNodeWithText("贝叶斯定理").performScrollTo().assertExists()
        composeRule.onNodeWithText("概率练习").assertExists()
        composeRule.onNodeWithText("进度 2/2").performScrollTo().assertExists()
        composeRule.onNodeWithText("已出 2 题").assertExists()
        composeRule.onNodeWithText("生成中").assertExists()
        composeRule.onAllNodesWithText("今天", substring = true).assertCountEquals(2)

        // 点击继续会话
        composeRule.onNodeWithTag("session_card_learn").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals("learn", openedSession) }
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
        setHome(
            sessions = listOf(session("learn", "贝叶斯定理"), session("other", "线性代数")),
            configured = true,
        )

        // 菜单 → 删除 → 二次确认
        composeRule.onNodeWithContentDescription("会话更多操作：贝叶斯定理").performScrollTo().performClick()
        composeRule.onNodeWithText("删除会话").performClick()
        composeRule.onNodeWithText("删除会话？").assertExists()
        composeRule.runOnIdle { assertNull(deletedSession) }
        composeRule.onNodeWithText("取消").performClick()
        composeRule.onNodeWithText("删除会话？").assertDoesNotExist()
        composeRule.runOnIdle { assertNull(deletedSession) }

        composeRule.onNodeWithContentDescription("会话更多操作：贝叶斯定理").performScrollTo().performClick()
        composeRule.onNodeWithText("删除会话").performClick()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.runOnIdle { assertEquals("learn", deletedSession) }
        composeRule.onNodeWithText("删除会话？").assertDoesNotExist()

        // 长按 → 同样弹出确认
        composeRule.onNodeWithTag("session_card_other").performScrollTo().performTouchInput { longClick() }
        composeRule.onNodeWithText("删除会话？").assertExists()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.runOnIdle { assertEquals("other", deletedSession) }
    }
}
