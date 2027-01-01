package com.mychen.learnharness.domain.prompt

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.PlanStep
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.ConversationStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptAssemblerTest {

    private fun note(
        id: String,
        title: String = "要点$id",
        content: String = "内容$id",
        sessionId: String = "src",
        sessionTitle: String = "来源会话",
        updatedAt: Long = 100,
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 50,
        title = title,
        content = content,
        createdAt = 50,
        updatedAt = updatedAt,
    )

    private fun user(id: String, content: String, createdAt: Long = 10) =
        ChatMessage(id, MessageRole.USER, content, createdAt = createdAt, status = MessageStatus.COMPLETE)

    private fun assistant(
        id: String,
        content: String,
        status: MessageStatus = MessageStatus.COMPLETE,
        reasoning: String = "",
        createdAt: Long = 20,
        error: String? = null,
    ) = ChatMessage(id, MessageRole.ASSISTANT, content, reasoning, createdAt, status, error)

    private fun session(
        mode: SessionMode = SessionMode.LEARN,
        goal: String = "理解贝叶斯定理",
        background: String = "学过概率论基础",
        referenceNoteIds: List<String> = emptyList(),
        messages: List<ChatMessage> = emptyList(),
        plan: LearningPlan? = null,
        answers: Map<String, AnswerRecord> = emptyMap(),
        questionIds: List<String> = emptyList(),
    ) = Session(
        id = "s1",
        mode = mode,
        title = "测试会话",
        goal = goal,
        background = background,
        referenceNoteIds = referenceNoteIds,
        createdAt = 1,
        updatedAt = 2,
        messages = messages,
        plan = plan,
        answers = answers,
        questionIds = questionIds,
    )

    private val questionContent = """
        来看这道题：

        ```lh-question
        {"id":"q1","kind":"single","prompt":"1+1=?","options":[{"id":"A","text":"1"},{"id":"B","text":"2"}],"answer":["B"],"explanation":"因为 1+1=2"}
        ```
    """.trimIndent()

    // -----------------------------------------------------------------------
    // System prompt / 上下文
    // -----------------------------------------------------------------------

    @Test
    fun `learning system prompt contains teaching flow protocol goal plan notes and question state`() {
        val notes = listOf(note("n1", "要点一", "内容一"), note("n2", "要点二", "内容二"), note("n3", "要点三", "内容三"))
        val plan = LearningPlan(
            listOf(
                PlanStep("s1", "摸底", PlanStatus.DONE),
                PlanStep("s2", "核心概念", PlanStatus.ACTIVE),
                PlanStep("s3", "应用", PlanStatus.PENDING),
            ),
        )
        val s = session(
            referenceNoteIds = listOf("n1", "n2"),
            plan = plan,
            messages = listOf(user("u1", "开始学习")),
            questionIds = listOf("q1", "q2"),
            answers = mapOf("q1" to AnswerRecord("q1", QuestionKind.SINGLE, listOf("B"), correct = true, submittedAt = 5)),
        )

        val request = PromptAssembler.build(s, notes)
        val system = request.systemPrompt

        assertTrue(system.contains("学习教练"))
        assertTrue(system.contains("理阶"))
        assertFalse(system.contains("LearnHarness 非官方二创版"))
        assertFalse(system.contains("轻学"))
        assertTrue(system.contains("摸底"))
        assertTrue(system.contains("lh-plan"))
        assertTrue(system.contains("lh-question"))
        assertTrue(system.contains("lh-notes"))
        // LaTeX 公式说明中的 $ 已正确还原
        assertTrue(system.contains("行内公式写成 \$...\$"))
        assertTrue(system.contains("独立公式写成 \$\$...\$\$"))
        // 1.9.5：出题前先在内部求解/自检，只把核对后的最终题卡呈现给学习者。
        assertTrue(system.contains("出题前必须先在内部完成自检"))
        assertTrue(system.contains("先独立求解题目，确认答案唯一且正确"))
        assertTrue(system.contains("只有自检全部通过后，才输出一张最终 lh-question"))
        assertTrue(system.contains("不要把草稿、试错、自我更正"))

        assertTrue(system.contains("学习目标：理解贝叶斯定理"))
        assertTrue(system.contains("学习者的基础/补充说明：学过概率论基础"))
        assertTrue(system.contains("[done] s1：摸底"))
        assertTrue(system.contains("[active] s2：核心概念"))
        assertTrue(system.contains("[pending] s3：应用"))
        assertTrue(system.contains("《要点一》"))
        assertTrue(system.contains("内容一"))
        assertTrue(system.contains("《要点二》"))
        assertFalse("不在 referenceNoteIds 中的要点不应注入", system.contains("《要点三》"))
        assertTrue(system.contains("已出题：q1、q2"))
        assertTrue(system.contains("已收到作答：q1"))
        assertTrue(system.contains("等待学习者作答：q2"))
        assertTrue(system.contains("不要重复出题"))

        // 系统提示独立于历史消息
        assertEquals(listOf("user"), request.messages.map { it.role })
        assertEquals("开始学习", request.messages.single().content)
    }

    @Test
    fun `practice system prompt is practice specific and includes topic selected notes`() {
        val notes = listOf(note("n1", "要点一", "内容一"), note("n2", "要点二", "内容二"))
        val s = session(
            mode = SessionMode.PRACTICE,
            goal = "概率专项练习",
            background = "",
            referenceNoteIds = listOf("n2"),
            messages = listOf(user("u1", "开始练习")),
            questionIds = listOf("q1"),
        )

        val system = PromptAssembler.build(s, notes).systemPrompt

        assertTrue(system.contains("练习教练"))
        assertTrue(system.contains("理阶"))
        assertFalse(system.contains("LearnHarness 非官方二创版"))
        assertFalse(system.contains("轻学"))
        assertTrue(system.contains("练习模式"))
        assertTrue(system.contains("默认共 5 题"))
        assertTrue(system.contains("不要输出 lh-plan"))
        assertTrue(system.contains("练习主题：概率专项练习"))
        assertTrue(system.contains("《要点二》"))
        assertFalse(system.contains("《要点一》"))
        assertTrue(system.contains("已出 1 题"))
        assertFalse(system.contains("当前学习计划（App 已保存的快照）"))
        // 练习模式不包含教学节奏
        assertFalse(system.contains("先摸底"))
    }

    @Test
    fun `practice without topic tells model to derive from notes`() {
        val notes = listOf(note("n1"))
        val s = session(
            mode = SessionMode.PRACTICE,
            goal = "",
            referenceNoteIds = listOf("n1"),
            messages = listOf(user("u1", "开始")),
        )
        val system = PromptAssembler.build(s, notes).systemPrompt
        assertTrue(system.contains("未指定，请根据参考知识要点自拟"))
        assertTrue(system.contains("《要点n1》"))
    }

    @Test
    fun `plan snapshot absent shows guidance to make a plan`() {
        val system = PromptAssembler.build(
            session(background = "", messages = listOf(user("u1", "开始"))),
            emptyList(),
        ).systemPrompt
        assertTrue(system.contains("当前学习计划：暂无"))
        assertTrue(system.contains("参考知识要点\n无。"))
        assertTrue(system.contains("尚未出题"))
        assertTrue(system.contains("（未填写）"))
    }

    @Test
    fun `reference notes follow session order skip deleted and dedupe`() {
        val notes = listOf(note("n1", "要点一"), note("n2", "要点二"), note("n3", "要点三"))
        val s = session(
            referenceNoteIds = listOf("n2", "missing", "n1", "n2"),
            messages = listOf(user("u1", "开始")),
        )

        val resolved = PromptAssembler.resolveReferenceNotes(s, notes)
        assertEquals(listOf("n2", "n1"), resolved.map { it.id })

        val system = PromptAssembler.build(s, notes).systemPrompt
        val indexN2 = system.indexOf("《要点二》")
        val indexN1 = system.indexOf("《要点一》")
        assertTrue(indexN2 in 0 until indexN1)
        assertEquals("重复的要点只注入一次", system.indexOf("《要点二》"), system.lastIndexOf("《要点二》"))
        assertFalse(system.contains("《要点三》"))
    }

    @Test
    fun `reference notes section respects count and char budget in system prompt`() {
        val notes = (1..40).map { i ->
            note("n$i", "要点标题$i", "内容".repeat(150), updatedAt = i.toLong())
        }
        val s = session(
            referenceNoteIds = notes.map { it.id },
            messages = listOf(user("u1", "开始")),
        )
        val system = PromptAssembler.build(s, notes).systemPrompt

        val header = "以下为学习者已学内容的知识要点"
        val start = system.indexOf(header)
        assertTrue(start >= 0)
        val contentStart = system.indexOf("\n\n", start) + 1
        val end = system.indexOf("### 题目状态", contentStart)
        val notesText = system.substring(contentStart, end).trim()

        val entryCount = Regex("\\[\\d+\\] 《").findAll(notesText).count()
        assertTrue("条目数应 ≤ 30，实际 $entryCount", entryCount in 1..30)
        assertTrue("要点正文应 ≤ 4000 字符，实际 ${notesText.length}", notesText.length <= 4000)
        assertTrue(notesText.contains("《要点标题1》"))
        assertTrue("应截断而非拼接超长内容", notesText.endsWith("…"))
    }

    @Test
    fun `short answer awaiting feedback is called out in system prompt`() {
        val answerMsg = user("ans", "【作答】题号 q2\n我的思路：…\n我的答案：我的回答", createdAt = 30)
        val shortQuestion = """
            ```lh-question
            {"id":"q2","kind":"short","prompt":"解释","options":[],"answer":[],"reference":"参考"}
            ```
        """.trimIndent()
        val s = session(
            messages = listOf(assistant("a-question", shortQuestion, createdAt = 20), answerMsg),
            questionIds = listOf("q2"),
            answers = mapOf(
                "q2" to AnswerRecord("q2", QuestionKind.SHORT, text = "我的回答", submittedAt = 30, answerMessageId = "ans"),
            ),
        )

        val system = PromptAssembler.build(s, emptyList()).systemPrompt
        assertTrue(system.contains("学习者已提交简答题 q2"))
        assertTrue(system.contains("请先针对该题作答给出点评"))
        assertTrue(system.contains("等待学习者作答：无"))
    }

    // -----------------------------------------------------------------------
    // 历史裁剪
    // -----------------------------------------------------------------------

    @Test
    fun `history trimming drops oldest messages beyond budget but keeps newest`() {
        val messages = listOf(
            user("m1", "u1".repeat(5), 1),
            assistant("m2", "a1".repeat(5), createdAt = 2),
            user("m3", "u2".repeat(5), 3),
            assistant("m4", "a2".repeat(5), createdAt = 4),
            user("m5", "u3".repeat(5), 5),
        )
        val history = PromptAssembler.buildHistory(session(messages = messages), maxHistoryChars = 35)

        assertEquals(listOf("u2".repeat(5), "a2".repeat(5), "u3".repeat(5)), history.map { it.content })
        assertEquals(listOf("user", "assistant", "user"), history.map { it.role })
    }

    @Test
    fun `newest message is always kept even if it alone exceeds budget`() {
        val messages = listOf(
            user("m1", "旧消息", 1),
            assistant("m2", "旧回复", createdAt = 2),
            user("m3", "新".repeat(200), 3),
        )
        val history = PromptAssembler.buildHistory(session(messages = messages), maxHistoryChars = 10)
        assertEquals(listOf("新".repeat(200)), history.map { it.content })
        assertEquals("user", history.single().role)
    }

    @Test
    fun `unanswered question message is protected even if older than budget`() {
        val messages = listOf(
            user("m0", "开始学习", 1),
            assistant("m1", questionContent, createdAt = 2),
            user("m2", "老师，这里的选项不太明白", 3),
            assistant("m3", "这里的选项分别是 1 和 2。", createdAt = 4),
            user("m4", "继续", 5),
        )
        val s = session(messages = messages, questionIds = listOf("q1"))

        val history = PromptAssembler.buildHistory(s, maxHistoryChars = 20)

        assertTrue("未作答的题卡消息必须保留", history.any { it.content == questionContent })
        assertEquals("继续", history.last().content)
        assertFalse("最旧的普通消息应被裁剪", history.any { it.content == "开始学习" })
        // 保持原始时间顺序
        assertTrue(history.indexOfFirst { it.content == questionContent } < history.indexOfLast { it.content == "继续" })
    }

    @Test
    fun `answered question message is no longer protected`() {
        val messages = listOf(
            user("m0", "开始学习", 1),
            assistant("m1", questionContent, createdAt = 2),
            user("m2", "【作答】题号 q1\n我的思路：（未填写）\n我的答案：B", 3),
            assistant("m3", "回答正确！", createdAt = 4),
            user("m4", "下一题", 5),
        )
        val s = session(
            messages = messages,
            questionIds = listOf("q1"),
            answers = mapOf("q1" to AnswerRecord("q1", QuestionKind.SINGLE, listOf("B"), correct = true, submittedAt = 3)),
        )

        val history = PromptAssembler.buildHistory(s, maxHistoryChars = 20)

        assertFalse(history.any { it.content == questionContent })
        assertEquals("下一题", history.last().content)
    }

    @Test
    fun `error and streaming assistant messages are excluded while stopped partial content is sanitized and kept`() {
        val messages = listOf(
            user("m1", "问题一", 1),
            assistant("m2", "错误前的内容", status = MessageStatus.ERROR, createdAt = 2, error = "网络错误"),
            assistant("m3", "流式中的内容", status = MessageStatus.STREAMING, createdAt = 3),
            user("m4", "问题二", 4),
            assistant(
                "m5",
                "这是保留的讲解。\n\n```lh-question\n{\"id\":\"q9\",\"kind\":\"single\"",
                status = MessageStatus.STOPPED,
                createdAt = 5,
            ),
            user("m6", "继续", 6),
        )
        val history = PromptAssembler.buildHistory(session(messages = messages), maxHistoryChars = 10_000)

        assertEquals(listOf("问题一", "问题二", "这是保留的讲解。", "继续"), history.map { it.content })
        assertFalse(history.any { it.content.contains("lh-question") })
        assertFalse(history.any { it.content.contains("错误前的内容") })
        assertFalse(history.any { it.content.contains("流式中的内容") })
    }

    @Test
    fun `reasoning content is never sent back to the model`() {
        val messages = listOf(
            user("m1", "问题", 1),
            assistant("m2", "最终回答", reasoning = "这是模型的内部思考，不应回传", createdAt = 2),
            user("m3", "追问", 3),
        )
        val history = PromptAssembler.buildHistory(session(messages = messages), maxHistoryChars = 10_000)
        assertEquals(listOf("问题", "最终回答", "追问"), history.map { it.content })
        assertTrue(history.none { it.content.contains("内部思考") })
    }

    @Test
    fun `zero budget still returns the newest message`() {
        val messages = listOf(user("m1", "旧", 1), user("m2", "新", 2))
        val history = PromptAssembler.buildHistory(session(messages = messages), maxHistoryChars = 0)
        assertEquals(listOf("新"), history.map { it.content })
    }

    @Test
    fun `empty or blank messages are ignored`() {
        val messages = listOf(
            user("m1", "   "),
            assistant("m2", "   "),
            user("m3", "真正的问题"),
        )
        val history = PromptAssembler.buildHistory(session(messages = messages), maxHistoryChars = 100)
        assertEquals(listOf("真正的问题"), history.map { it.content })
    }

    // -----------------------------------------------------------------------
    // ReferenceNotesBuilder
    // -----------------------------------------------------------------------

    @Test
    fun `reference notes builder enforces count and char budgets`() {
        val forty = (1..40).map { note("n$it", "标题$it", "内容".repeat(300)) }
        val built = ReferenceNotesBuilder.build(forty)
        assertTrue(built.isNotEmpty())
        assertTrue(built.length <= ReferenceNotesBuilder.MAX_CHARS)
        val count = Regex("\\[\\d+\\] 《").findAll(built).count()
        assertTrue(count in 1..ReferenceNotesBuilder.MAX_NOTES)
        assertTrue(Regex("\\[31\\]").containsMatchIn(built).not())
    }

    @Test
    fun `reference notes builder keeps thirty short notes`() {
        val thirty = (1..30).map { note("n$it", "标题", "短内容") }
        val built = ReferenceNotesBuilder.build(thirty)
        assertEquals(30, Regex("\\[\\d+\\] 《").findAll(built).count())
        assertTrue(built.length <= ReferenceNotesBuilder.MAX_CHARS)
    }

    @Test
    fun `reference notes builder truncates a single long note`() {
        val long = listOf(note("n1", "长要点", "字".repeat(5000)))
        val built = ReferenceNotesBuilder.build(long)
        assertEquals(ReferenceNotesBuilder.MAX_CHARS, built.length)
        assertTrue(built.endsWith("…"))
        assertTrue(built.contains("《长要点》"))
    }

    @Test
    fun `reference notes builder returns empty for no notes`() {
        assertEquals("", ReferenceNotesBuilder.build(emptyList()))
        assertEquals("", ReferenceNotesBuilder.build(listOf(note("n1")), maxCount = 0))
        assertEquals("", ReferenceNotesBuilder.build(listOf(note("n1")), maxChars = 0))
    }

    @Test
    fun `reference notes builder joins entries with source and index`() {
        val built = ReferenceNotesBuilder.build(
            listOf(note("n1", "甲", "内容甲", sessionTitle = "第一课"), note("n2", "乙", "内容乙", sessionTitle = "第二课")),
        )
        assertTrue(built.startsWith("[1] 《甲》（来源：第一课）\n内容甲"))
        assertTrue(built.contains("\n\n[2] 《乙》（来源：第二课）\n内容乙"))
    }

    // -----------------------------------------------------------------------
    // 新会话首条用户消息
    // -----------------------------------------------------------------------

    @Test
    fun `conversation start messages`() {
        val learning = ConversationStart.learningMessage("理解贝叶斯", "学过概率论")
        assertTrue(learning.contains("【学习目标】理解贝叶斯"))
        assertTrue(learning.contains("【我的基础/补充说明】学过概率论"))
        assertTrue(learning.contains("1–3 道题"))

        val learningNoBackground = ConversationStart.learningMessage(" 理解贝叶斯 ", "  ")
        assertTrue(learningNoBackground.contains("（未填写）"))

        val practiceWithNotes = ConversationStart.practiceMessage("", 3)
        assertTrue(practiceWithNotes.contains("参考知识要点"))
        assertTrue(practiceWithNotes.contains("一次只出一道题"))

        val practiceWithTopic = ConversationStart.practiceMessage("概率专项", 0)
        assertTrue(practiceWithTopic.startsWith("【练习主题】概率专项"))
        assertTrue(practiceWithTopic.contains("一次只出一道题"))
        assertFalse(practiceWithTopic.contains("参考知识要点"))

        val combined = ConversationStart.practiceMessage("概率专项", 2)
        assertTrue(combined.contains("【练习主题】概率专项"))
        assertTrue(combined.contains("参考知识要点"))
    }

    @Test
    fun `build does not mutate session or notes`() {
        val notes = listOf(note("n1"))
        val s = session(referenceNoteIds = listOf("n1"), messages = listOf(user("u1", "hi")))
        val before = s.copy()
        PromptAssembler.build(s, notes)
        assertEquals(before, s)
        assertNotNull(notes.single().id)
    }
}
