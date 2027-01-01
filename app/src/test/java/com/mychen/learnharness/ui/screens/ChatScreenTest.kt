package com.mychen.learnharness.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.PlanStep
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ChatScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var backCalls = 0
    private var stopCalls = 0
    private var retryCalls = 0
    private var deleteCalls = 0
    private var submitCalls = 0
    private val sent = mutableListOf<String>()
    private val snackbarHostState = SnackbarHostState()

    private val plan = LearningPlan(
        listOf(
            PlanStep("s1", "摸底", PlanStatus.DONE),
            PlanStep("s2", "概念讲解", PlanStatus.ACTIVE),
        ),
    )

    private val assistantContent = buildString {
        append("## 概念讲解\n\n")
        append("这是 **重点内容**，行内公式为 \$P(A \\mid B)\$。\n\n")
        append("- 先理解条件概率\n- 再看贝叶斯公式\n\n")
        append("```lh-plan\n{\"steps\":[{\"id\":\"s1\",\"title\":\"摸底\",\"status\":\"done\"},{\"id\":\"s2\",\"title\":\"概念讲解\",\"status\":\"active\"}]}\n```\n\n")
        append("```lh-question\n{\"id\":\"q1\",\"kind\":\"single\",\"prompt\":\"条件概率 P(A|B) 的分母是？\",\"options\":[{\"id\":\"A\",\"text\":\"P(A)\"},{\"id\":\"B\",\"text\":\"P(B)\"}],\"answer\":[\"B\"],\"explanation\":\"条件概率以 P(B) 为分母\"}\n```\n\n")
        append("```lh-notes\n{\"points\":[{\"id\":\"n1\",\"title\":\"贝叶斯公式\",\"content\":\"后验 ∝ 似然 × 先验\"}]}\n```")
    }

    private val notes = listOf(
        NotePoint(
            id = "s1:n1",
            sessionId = "s1",
            sessionTitle = "贝叶斯定理",
            sessionCreatedAt = 0,
            title = "贝叶斯公式",
            content = "后验 ∝ 似然 × 先验",
            createdAt = 1,
            updatedAt = 2,
        ),
    )

    private fun user(id: String, content: String, createdAt: Long = 10) =
        ChatMessage(id, MessageRole.USER, content, createdAt = createdAt, status = MessageStatus.COMPLETE)

    private fun assistant(
        id: String,
        content: String,
        reasoning: String = "",
        status: MessageStatus = MessageStatus.COMPLETE,
        error: String? = null,
        createdAt: Long = 20,
    ) = ChatMessage(id, MessageRole.ASSISTANT, content, reasoning, createdAt, status, error)

    private fun completeSession(): Session = Session(
        id = "s1",
        mode = SessionMode.LEARN,
        title = "贝叶斯定理",
        goal = "理解贝叶斯定理",
        createdAt = 1,
        updatedAt = 2,
        messages = listOf(
            user("u1", "【学习目标】理解贝叶斯定理\n【我的基础/补充说明】学过概率论"),
            assistant("a1", assistantContent, reasoning = "先分析学习者的基础，再决定讲解顺序。"),
        ),
        plan = plan,
        questionIds = listOf("q1"),
    )

    private fun setChat(
        initialSession: Session,
        notes: List<NotePoint> = emptyList(),
        isGenerating: Boolean = false,
        isThisSessionGenerating: Boolean = false,
    ) {
        backCalls = 0
        stopCalls = 0
        retryCalls = 0
        deleteCalls = 0
        submitCalls = 0
        sent.clear()
        val sessionState = mutableStateOf(initialSession)
        val anyGenerating = mutableStateOf(isGenerating)
        val thisGenerating = mutableStateOf(isThisSessionGenerating)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ChatScreen(
                    session = sessionState.value,
                    notes = notes,
                    isGenerating = anyGenerating.value,
                    isThisSessionGenerating = thisGenerating.value,
                    snackbarHostState = snackbarHostState,
                    onBack = { backCalls++ },
                    onSend = { text ->
                        sent += text
                        sessionState.value = sessionState.value.copy(draft = "")
                    },
                    onStop = { stopCalls++ },
                    onRetry = { retryCalls++ },
                    onSubmitAnswer = { _, _, _, _ -> submitCalls++ },
                    onDraftChange = { draft -> sessionState.value = sessionState.value.copy(draft = draft) },
                    onDelete = { deleteCalls++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `renders learn session with progress plan notes notices and question card`() {
        setChat(completeSession(), notes = notes)

        // 顶部：标题、模式进度、计划进度条
        composeRule.onNodeWithText("贝叶斯定理").assertExists()
        composeRule.onNodeWithText("学习 · 进度 2/2").assertExists()
        composeRule.onNodeWithText("第 2/2 步 · 当前：概念讲解").assertExists()
        composeRule.onNodeWithText("100%").assertExists()

        // 思考过程（已完成消息默认折叠）、计划/要点提示、题卡
        composeRule.onNodeWithText("思考过程").assertExists()
        composeRule.onNodeWithContentDescription("展开思考过程").assertExists()
        composeRule.onNodeWithText("学习计划已更新").assertExists()
        composeRule.onNodeWithText("共 2 步 · 点击查看完整计划").assertExists()
        composeRule.onNodeWithText("知识要点已保存").assertExists()
        composeRule.onNodeWithText("共 1 条 · 点击查看本课要点").assertExists()
        composeRule.onNodeWithText("单选题").assertExists()
        composeRule.onNodeWithText("题号 q1").assertExists()
        composeRule.onNodeWithText("提交答案").assertExists()

        // 没有错误 / 停止标记
        composeRule.onNodeWithText("生成失败").assertDoesNotExist()
        composeRule.onNodeWithText("已停止生成").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_stop").assertDoesNotExist()

        // 返回按钮
        composeRule.onNodeWithTag("chat_back").performClick()
        composeRule.runOnIdle { assertEquals(1, backCalls) }
    }

    @Test
    fun `shows learner message bubble`() {
        val shortSession = Session(
            id = "s2",
            mode = SessionMode.LEARN,
            title = "简短会话",
            goal = "目标",
            createdAt = 1,
            updatedAt = 2,
            messages = listOf(
                user("u1", "【学习目标】理解贝叶斯定理\n【我的基础/补充说明】学过概率论"),
                assistant("a1", "好的，我们开始。"),
            ),
        )
        setChat(shortSession)

        composeRule.onNodeWithText("【学习目标】理解贝叶斯定理", substring = true).assertExists()
        composeRule.onNodeWithText("【我的基础/补充说明】学过概率论", substring = true).assertExists()
        composeRule.onNodeWithText("学习 · 准备中").assertExists()
        composeRule.onNodeWithTag("user_message").assertExists()
    }

    @Test
    fun `more menu opens plan notes dialogs and delete confirmation`() {
        setChat(completeSession(), notes = notes)

        composeRule.onNodeWithTag("chat_menu").performClick()
        composeRule.onNodeWithText("查看学习计划").assertExists()
        composeRule.onNodeWithText("查看本课要点").assertExists()
        composeRule.onNodeWithText("删除会话").assertExists()

        // 查看学习计划
        composeRule.onNodeWithTag("chat_menu_plan").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("学习计划").assertExists()
        composeRule.onNodeWithText("1. 摸底").assertExists()
        composeRule.onNodeWithText("2. 概念讲解").assertExists()
        composeRule.onNodeWithText("已完成").assertExists()
        composeRule.onNodeWithText("进行中").assertExists()
        composeRule.onNodeWithText("关闭").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1. 摸底").assertDoesNotExist()

        // 查看本课要点
        composeRule.onNodeWithTag("chat_menu").performClick()
        composeRule.onNodeWithTag("chat_menu_notes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("本课知识要点").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()
        composeRule.onNodeWithText("关闭").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("本课知识要点").assertDoesNotExist()

        // 删除会话需二次确认
        composeRule.onNodeWithTag("chat_menu").performClick()
        composeRule.onNodeWithTag("chat_menu_delete").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("删除会话？").assertExists()
        composeRule.runOnIdle { assertEquals(0, deleteCalls) }
        composeRule.onNodeWithText("取消").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("删除会话？").assertDoesNotExist()

        composeRule.onNodeWithTag("chat_menu").performClick()
        composeRule.onNodeWithTag("chat_menu_delete").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.runOnIdle { assertEquals(1, deleteCalls) }
    }

    @Test
    fun `reasoning block can be expanded and collapsed`() {
        setChat(completeSession(), notes = notes)

        composeRule.onNodeWithContentDescription("展开思考过程").assertExists()
        composeRule.onNodeWithTag("reasoning_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("收起思考过程").assertExists()
        composeRule.onNodeWithContentDescription("展开思考过程").assertDoesNotExist()

        // 展开后内容变长，重新滚动到开关再点，模拟用户可见时的点击
        composeRule.onNodeWithTag("reasoning_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("展开思考过程").assertExists()
    }

    @Test
    fun `streaming reasoning is collapsed by default and can be expanded manually`() {
        val streamingSession = completeSession().copy(
            messages = listOf(
                user("u1", "请开始学习"),
                assistant(
                    "a1",
                    "",
                    reasoning = "先分析学习者的基础，再决定讲解顺序。",
                    status = MessageStatus.STREAMING,
                ),
            ),
            plan = null,
            questionIds = emptyList(),
            answers = emptyMap(),
        )
        setChat(streamingSession, isGenerating = true, isThisSessionGenerating = true)

        // 流式思考过程默认收起：保留「思考过程 · 思考中…」标题与手动展开入口，不自动展开。
        composeRule.onNodeWithText("思考过程").assertExists()
        composeRule.onNodeWithText(" · 思考中…").assertExists()
        composeRule.onNodeWithContentDescription("展开思考过程").assertExists()
        composeRule.onNodeWithContentDescription("收起思考过程").assertDoesNotExist()

        // 手动展开入口仍可用。
        composeRule.onNodeWithTag("reasoning_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("收起思考过程").assertExists()
        composeRule.onNodeWithContentDescription("展开思考过程").assertDoesNotExist()
    }

    @Test
    fun `typing in input sends message and clears the draft`() {
        setChat(completeSession(), notes = notes)

        composeRule.onNodeWithTag("chat_send").assertIsNotEnabled()
        composeRule.onNodeWithTag("chat_input").performTextInput("追问：为什么分母是 P(B)？")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_send").assertIsEnabled().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(listOf("追问：为什么分母是 P(B)？"), sent)
        }
        // 草稿清空后发送按钮再次禁用
        composeRule.onNodeWithTag("chat_send").assertIsNotEnabled()
    }

    @Test
    fun `streaming message hides protocol json shows pending placeholder and stop button`() {
        val streamingSession = completeSession().copy(
            messages = listOf(
                user("u1", "请开始学习"),
                assistant(
                    "a1",
                    "先看一道题：\n\n```lh-question\n{\"id\":\"q9\",\"kind\":\"single\"",
                    status = MessageStatus.STREAMING,
                ),
            ),
            plan = null,
            questionIds = emptyList(),
            answers = emptyMap(),
        )
        setChat(streamingSession, isGenerating = true, isThisSessionGenerating = true)

        composeRule.onNodeWithText("正在整理…").assertExists()
        composeRule.onNodeWithTag("chat_stop").assertExists()
        composeRule.onNodeWithContentDescription("停止生成").assertExists()
        composeRule.onNodeWithTag("chat_send").assertDoesNotExist()
        composeRule.onNodeWithText("生成中…可先输入下一句").assertExists()
        composeRule.onNodeWithText("生成失败").assertDoesNotExist()
        // 流式期间不渲染题卡
        composeRule.onNodeWithText("题号 q9").assertDoesNotExist()

        composeRule.onNodeWithTag("chat_stop").performClick()
        composeRule.runOnIdle { assertEquals(1, stopCalls) }
    }

    @Test
    fun `empty streaming message shows thinking indicator`() {
        val streamingSession = completeSession().copy(
            messages = listOf(
                user("u1", "请开始学习"),
                assistant("a1", "", status = MessageStatus.STREAMING),
            ),
            plan = null,
            questionIds = emptyList(),
            answers = emptyMap(),
        )
        setChat(streamingSession, isGenerating = true, isThisSessionGenerating = true)

        composeRule.onNodeWithText("正在思考…").assertExists()
        composeRule.onNodeWithTag("chat_stop").assertExists()
    }

    @Test
    fun `error message shows retry and stop marker appears for stopped messages`() {
        val errorSession = completeSession().copy(
            messages = listOf(
                user("u1", "请开始学习"),
                assistant("a1", "已经写了一半", status = MessageStatus.ERROR, error = "网络错误：连接中断。请检查网络后重试。"),
            ),
            plan = null,
            questionIds = emptyList(),
            answers = emptyMap(),
        )
        setChat(errorSession)

        composeRule.onNodeWithText("生成失败").assertExists()
        composeRule.onNodeWithText("网络错误：连接中断", substring = true).assertExists()
        composeRule.onNodeWithTag("chat_retry").assertExists()
        composeRule.onNodeWithText("重试").performClick()
        composeRule.runOnIdle { assertEquals(1, retryCalls) }
        // 错误消息不是“已停止”，不显示停止标记
        composeRule.onNodeWithText("已停止生成").assertDoesNotExist()
    }

    @Test
    fun `stopped message shows stop marker without retry button`() {
        val stoppedSession = completeSession().copy(
            messages = listOf(
                user("u1", "请开始学习"),
                assistant("a1", "讲解到一半", status = MessageStatus.STOPPED),
            ),
            plan = null,
            questionIds = emptyList(),
            answers = emptyMap(),
        )
        setChat(stoppedSession)

        composeRule.onNodeWithText("已停止生成").assertExists()
        composeRule.onNodeWithTag("chat_retry").assertDoesNotExist()
        composeRule.onNodeWithText("生成失败").assertDoesNotExist()
    }

    @Test
    fun `practice session hides plan progress and plan menu entry`() {
        val practiceSession = Session(
            id = "p1",
            mode = SessionMode.PRACTICE,
            title = "概率专项练习",
            goal = "概率专项",
            createdAt = 1,
            updatedAt = 2,
            messages = listOf(
                user("u1", "【练习主题】概率专项\n请开始练习。"),
                assistant("a1", "第一题来啦。"),
            ),
            questionIds = emptyList(),
        )
        setChat(practiceSession)

        composeRule.onNodeWithText("概率专项练习").assertExists()
        composeRule.onNodeWithText("练习 · 已出 0 题").assertExists()
        composeRule.onNodeWithTag("chat_progress").assertDoesNotExist()

        composeRule.onNodeWithTag("chat_menu").performClick()
        composeRule.onNodeWithText("查看学习计划").assertDoesNotExist()
        composeRule.onNodeWithText("查看本课要点").assertExists()
        composeRule.onNodeWithText("删除会话").assertExists()
    }

    @Test
    fun `another session generating disables sending and shows hint`() {
        setChat(completeSession(), notes = notes, isGenerating = true, isThisSessionGenerating = false)

        composeRule.onNodeWithText("另一个会话正在生成回复；可返回该会话查看或停止。").assertExists()
        composeRule.onNodeWithTag("chat_send").assertIsNotEnabled()
        composeRule.onNodeWithTag("chat_stop").assertDoesNotExist()
        // 非生成中的会话仍展示题卡，但处于等待状态
        composeRule.onNodeWithText("老师正在回复中，请稍候再作答。").assertExists()
        assertTrue(deleteCalls == 0 && submitCalls == 0)
    }

    @Test
    fun `answered question locks card and shows graded result`() {
        val answered = completeSession().copy(
            answers = mapOf(
                "q1" to AnswerRecord(
                    questionId = "q1",
                    kind = com.mychen.learnharness.data.model.QuestionKind.SINGLE,
                    selected = listOf("B"),
                    reasoning = "条件概率的分母是 P(B)",
                    submittedAt = 30,
                    correct = true,
                    answerMessageId = "ans",
                ),
            ),
        )
        setChat(answered, notes = notes)

        composeRule.onNodeWithText("回答正确").assertExists()
        composeRule.onNodeWithText("你的答案：B").assertExists()
        composeRule.onNodeWithText("正确答案：B").assertExists()
        composeRule.onNodeWithText("解答").assertDoesNotExist()
        composeRule.onNodeWithText("解析").assertExists()
        composeRule.onNodeWithContentDescription("选项 B：P(B)，正确答案").assertExists()
        composeRule.onNodeWithTag("question_submit").assertDoesNotExist()
    }
}
