package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.PlanStep
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class SessionLogicTest {

    private fun session(
        messages: List<ChatMessage> = emptyList(),
        plan: LearningPlan? = null,
        answers: Map<String, AnswerRecord> = emptyMap(),
        questionIds: List<String> = emptyList(),
        mode: SessionMode = SessionMode.LEARN,
    ) = Session(
        id = "s1",
        mode = mode,
        title = "测试会话",
        goal = "目标",
        messages = messages,
        plan = plan,
        answers = answers,
        questionIds = questionIds,
    )

    private fun q1Message(content: String = "题目一", id: String = "m-q1") = ChatMessage(
        id = id,
        role = MessageRole.ASSISTANT,
        content = content,
        status = MessageStatus.COMPLETE,
        createdAt = 10,
    )

    private val q1Content = """
        来看这道题：

        ```lh-question
        {"id":"q1","kind":"single","prompt":"1+1=?","options":[{"id":"A","text":"1"},{"id":"B","text":"2"}],"answer":["B"],"explanation":"因为 1+1=2"}
        ```
    """.trimIndent()

    private val q2Content = """
        ```lh-question
        {"id":"q2","kind":"short","prompt":"解释","options":[],"answer":[],"reference":"参考"}
        ```
    """.trimIndent()

    // -----------------------------------------------------------------------
    // 计划进度
    // -----------------------------------------------------------------------

    @Test
    fun `plan progress is null without plan`() {
        assertNull(SessionProgress.planProgress(null))
        assertNull(SessionProgress.planProgress(LearningPlan(emptyList())))
    }

    @Test
    fun `plan progress reports current step and fraction`() {
        val plan = LearningPlan(
            listOf(
                PlanStep("s1", "摸底", PlanStatus.DONE),
                PlanStep("s2", "讲解", PlanStatus.ACTIVE),
                PlanStep("s3", "练习", PlanStatus.PENDING),
            ),
        )
        val progress = SessionProgress.planProgress(plan)
        assertNotNull(progress)
        assertEquals(2, progress!!.currentStep)
        assertEquals(3, progress.totalSteps)
        assertEquals(2f / 3f, progress.progress, 0.0001f)
        assertTrue(progress.started)
        assertFalse(progress.allDone)
        assertEquals("讲解", progress.activeTitle)
    }

    @Test
    fun `plan progress before start shows zero progress`() {
        val plan = LearningPlan(
            listOf(
                PlanStep("s1", "一", PlanStatus.PENDING),
                PlanStep("s2", "二", PlanStatus.PENDING),
            ),
        )
        val progress = SessionProgress.planProgress(plan)!!
        assertEquals(1, progress.currentStep)
        assertEquals(2, progress.totalSteps)
        assertEquals(0f, progress.progress, 0.0001f)
        assertFalse(progress.started)
    }

    @Test
    fun `plan progress with all done is one`() {
        val plan = LearningPlan(
            listOf(
                PlanStep("s1", "一", PlanStatus.DONE),
                PlanStep("s2", "二", PlanStatus.DONE),
            ),
        )
        val progress = SessionProgress.planProgress(plan)!!
        assertEquals(2, progress.currentStep)
        assertEquals(1f, progress.progress, 0.0001f)
        assertTrue(progress.allDone)
        assertTrue(progress.started)
    }

    @Test
    fun `plan progress without active but with done steps picks next step`() {
        val plan = LearningPlan(
            listOf(
                PlanStep("s1", "一", PlanStatus.DONE),
                PlanStep("s2", "二", PlanStatus.PENDING),
                PlanStep("s3", "三", PlanStatus.PENDING),
            ),
        )
        val progress = SessionProgress.planProgress(plan)!!
        assertEquals(2, progress.currentStep)
        assertTrue(progress.started)
        assertEquals(2f / 3f, progress.progress, 0.0001f)
    }

    @Test
    fun `session subtitles for learn and practice`() {
        assertEquals("准备中", SessionProgress.subtitle(session()))
        val withPlan = session(
            plan = LearningPlan(
                listOf(PlanStep("s1", "一", PlanStatus.DONE), PlanStep("s2", "二", PlanStatus.ACTIVE)),
            ),
        )
        assertEquals("进度 2/2", SessionProgress.subtitle(withPlan))
        val practice = session(mode = SessionMode.PRACTICE, questionIds = listOf("q1", "q2", "q3"))
        assertEquals("已出 3 题", SessionProgress.subtitle(practice))
        assertEquals("学习", SessionProgress.modeLabel(SessionMode.LEARN))
        assertEquals("练习", SessionProgress.modeLabel(SessionMode.PRACTICE))
    }

    // -----------------------------------------------------------------------
    // 题号派生 / 简答反馈
    // -----------------------------------------------------------------------

    @Test
    fun `derive question ids only from completed assistant messages and dedupe`() {
        val messages = listOf(
            ChatMessage("u1", MessageRole.USER, "开始", status = MessageStatus.COMPLETE),
            q1Message(q1Content, "m1"),
            ChatMessage("m2", MessageRole.ASSISTANT, q2Content, status = MessageStatus.STREAMING),
            ChatMessage("m3", MessageRole.ASSISTANT, q1Content, status = MessageStatus.COMPLETE),
            ChatMessage("m4", MessageRole.ASSISTANT, q2Content, status = MessageStatus.ERROR),
            ChatMessage("m5", MessageRole.ASSISTANT, q2Content, status = MessageStatus.STOPPED),
            ChatMessage("m6", MessageRole.ASSISTANT, q2Content, status = MessageStatus.COMPLETE),
        )
        assertEquals(listOf("q1", "q2"), SessionAnalysis.deriveQuestionIds(messages))
    }

    @Test
    fun `unanswered question ids exclude answered ones`() {
        val answers = mapOf("q1" to AnswerRecord("q1", QuestionKind.SINGLE, listOf("B"), submittedAt = 1))
        val s = session(questionIds = listOf("q1", "q2"), answers = answers)
        assertEquals(listOf("q2"), SessionAnalysis.unansweredQuestionIds(s))
    }

    @Test
    fun `short answer feedback is received only after a completed assistant reply`() {
        val answerMsg = ChatMessage("ans", MessageRole.USER, "【作答】题号 q2...", createdAt = 20, status = MessageStatus.COMPLETE)
        val answer = AnswerRecord(
            questionId = "q2",
            kind = QuestionKind.SHORT,
            text = "我的回答",
            submittedAt = 20,
            answerMessageId = "ans",
        )
        val base = session(
            messages = listOf(q1Message(q1Content, "m-q"), q1Message(q2Content, "m-q2"), answerMsg),
            answers = mapOf("q2" to answer),
            questionIds = listOf("q1", "q2"),
        )
        assertFalse(SessionAnalysis.isShortFeedbackReceived(base, answer))
        assertEquals(listOf("q2"), SessionAnalysis.awaitingFeedbackShortAnswers(base))

        val streaming = base.copy(
            messages = base.messages + ChatMessage("r1", MessageRole.ASSISTANT, "点评中", status = MessageStatus.STREAMING, createdAt = 30),
        )
        assertFalse(SessionAnalysis.isShortFeedbackReceived(streaming, answer))

        val failed = base.copy(
            messages = base.messages + ChatMessage("r2", MessageRole.ASSISTANT, "点评", status = MessageStatus.ERROR, createdAt = 30),
        )
        assertFalse(SessionAnalysis.isShortFeedbackReceived(failed, answer))

        val stopped = base.copy(
            messages = base.messages + ChatMessage("r3", MessageRole.ASSISTANT, "半截点评", status = MessageStatus.STOPPED, createdAt = 30),
        )
        assertFalse(SessionAnalysis.isShortFeedbackReceived(stopped, answer))

        val complete = base.copy(
            messages = base.messages + ChatMessage("r4", MessageRole.ASSISTANT, "你答得很好，补充如下…", status = MessageStatus.COMPLETE, createdAt = 30),
        )
        assertTrue(SessionAnalysis.isShortFeedbackReceived(complete, answer))
        assertTrue(SessionAnalysis.awaitingFeedbackShortAnswers(complete).isEmpty())
    }

    @Test
    fun `short answer feedback is false when the completed reply came before the answer`() {
        val oldReply = ChatMessage("r0", MessageRole.ASSISTANT, "旧回复", status = MessageStatus.COMPLETE, createdAt = 5)
        val answerMsg = ChatMessage("ans", MessageRole.USER, "作答", createdAt = 20, status = MessageStatus.COMPLETE)
        val answer = AnswerRecord("q2", QuestionKind.SHORT, text = "x", submittedAt = 20, answerMessageId = "ans")
        val s = session(
            messages = listOf(oldReply, q1Message(q2Content, "m-q2"), answerMsg),
            answers = mapOf("q2" to answer),
            questionIds = listOf("q2"),
        )
        assertFalse(SessionAnalysis.isShortFeedbackReceived(s, answer))
    }

    @Test
    fun `choice answers are always treated as feedback-received locally`() {
        val answer = AnswerRecord("q1", QuestionKind.SINGLE, selected = listOf("B"), correct = true, submittedAt = 1)
        assertTrue(SessionAnalysis.isShortFeedbackReceived(session(), answer))
    }

    // -----------------------------------------------------------------------
    // 加载恢复
    // -----------------------------------------------------------------------

    @Test
    fun `recovery turns stale streaming messages into retryable errors keeping partial content`() {
        val streaming = ChatMessage("m1", MessageRole.ASSISTANT, "已经生成的部分", "思考内容", status = MessageStatus.STREAMING, createdAt = 2)
        val done = ChatMessage("m2", MessageRole.ASSISTANT, "完整", status = MessageStatus.COMPLETE, createdAt = 3)
        val s = session(messages = listOf(streaming, done))

        val recovered = SessionRecovery.normalize(listOf(s)).single()

        val first = recovered.messages[0]
        assertEquals(MessageStatus.ERROR, first.status)
        assertEquals(SessionRecovery.INTERRUPTED_MESSAGE, first.error)
        assertEquals("已经生成的部分", first.content)
        assertEquals("思考内容", first.reasoning)
        assertEquals(MessageStatus.COMPLETE, recovered.messages[1].status)
        assertNull(recovered.messages[1].error)
    }

    @Test
    fun `recovery recomputes question ids and is idempotent`() {
        val s = session(
            messages = listOf(q1Message(q1Content, "m-q1"), q1Message(q2Content, "m-q2")),
            questionIds = listOf("stale"),
        )
        val once = SessionRecovery.normalize(listOf(s)).single()
        assertEquals(listOf("q1", "q2"), once.questionIds)
        val twice = SessionRecovery.normalize(listOf(once)).single()
        assertEquals(once, twice)
    }

    // -----------------------------------------------------------------------
    // 标题 / 时间
    // -----------------------------------------------------------------------

    @Test
    fun `titles collapse whitespace and truncate`() {
        assertEquals("理解 贝叶斯 定理", Titles.forLearning("  理解\n贝叶斯   定理 "))
        assertEquals("学习会话", Titles.forLearning("   "))
        val long = Titles.forLearning("一".repeat(60))
        assertEquals(Titles.MAX_TITLE_LENGTH, long.length)
        assertTrue(long.endsWith("…"))
        assertEquals("练习：概率", Titles.forPractice("  练习：概率 ", emptyList()))
    }

    @Test
    fun `practice title falls back to note title`() {
        val note = com.mychen.learnharness.data.model.NotePoint(
            id = "n1",
            sessionId = "s1",
            sessionTitle = "来源",
            title = "贝叶斯公式",
            content = "内容",
        )
        assertEquals("要点练习：贝叶斯公式", Titles.forPractice("", listOf(note)))
        val longTitle = Titles.forPractice("", listOf(note.copy(title = "很长的标题".repeat(10))))
        assertEquals(Titles.MAX_TITLE_LENGTH, longTitle.length)
        assertTrue(longTitle.startsWith("要点练习："))
    }

    @Test
    fun `time formatting in Chinese`() {
        val zone = ZoneId.of("Asia/Shanghai")
        // 2025-12-27 21:00:00 +08:00
        val now = 1766840400000L
        val todayTs = now - 3 * 60 * 60 * 1000L // 18:00
        val yesterdayTs = now - 24 * 60 * 60 * 1000L
        val earlierThisYear = 1761480000000L // 2025-10-26 20:00 +08:00
        val lastYear = 1735218000000L // 2024-12-26 21:00 +08:00

        assertEquals("今天 18:00", TimeFormat.formatUpdatedAt(todayTs, now, zone))
        assertEquals("昨天 21:00", TimeFormat.formatUpdatedAt(yesterdayTs, now, zone))
        assertEquals("10月26日 20:00", TimeFormat.formatUpdatedAt(earlierThisYear, now, zone))
        assertEquals("2024年12月26日", TimeFormat.formatUpdatedAt(lastYear, now, zone))
        assertEquals("", TimeFormat.formatUpdatedAt(0L, now, zone))
        assertEquals("2025年10月26日", TimeFormat.formatDate(earlierThisYear, zone))
        assertEquals("", TimeFormat.formatDate(0L, zone))
    }

    @Test
    fun `time formatting pads minutes and handles new year boundary`() {
        val zone = ZoneId.of("Asia/Shanghai")
        // 2026-01-01 00:05 +08:00
        val now = 1767197100000L
        // 2025-12-31 23:59 +08:00 -> 昨天
        val yesterday = now - 6 * 60 * 1000L
        assertEquals("昨天 23:59", TimeFormat.formatUpdatedAt(yesterday, now, zone))
        assertEquals("今天 00:05", TimeFormat.formatUpdatedAt(now, now, zone))
    }
}
