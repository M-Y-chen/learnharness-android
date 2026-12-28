package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * shared.conversation canonical v1：
 *  - 安卓 → canonical：未作答题绝不泄露 answer/reference/explanation；不输出 reasoning/原始 JSON/错误内容；
 *    STOPPED 用 INTERRUPTED 解析部分内容；计划/题卡/要点转成可读 Markdown；
 *  - 读取桌面 canonical：只读 messages[].markdown；未知字段忽略；schemaVersion>1 不崩、不覆盖。
 */
class CanonicalConversationTest {

    private val createdAt = 1_700_000_000_000L // 2023-11-14T22:13:20Z
    private val updatedAt = 1_700_000_600_000L // 2023-11-14T22:23:20Z

    private val singleQuestion = """
        ```lh-question
        {"id":"q1","kind":"single","prompt":"1+1 等于多少？","options":[{"id":"A","text":"选项甲"},{"id":"B","text":"正确选项乙"}],"answer":["B"],"explanation":"这是秘密解析内容","reference":"参考答案秘密","topic":"算术"}
        ```
    """.trimIndent()

    private val multiQuestion = """
        ```lh-question
        {"id":"q3","kind":"multi","prompt":"哪些是偶数？","options":[{"id":"A","text":"2"},{"id":"B","text":"4"},{"id":"C","text":"5"}],"answer":["A","B"],"explanation":"2 和 4 是偶数"}
        ```
    """.trimIndent()

    private val shortQuestion = """
        ```lh-question
        {"id":"q2","kind":"short","prompt":"请解释你的思路","reference":"简答参考答案秘密","explanation":"简答解析秘密","topic":"表达"}
        ```
    """.trimIndent()

    private val planBlock = """
        ```lh-plan
        {"steps":[{"id":"s1","title":"第一步","status":"done"},{"id":"s2","title":"第二步","status":"active"},{"id":"s3","title":"第三步","status":"pending"}]}
        ```
    """.trimIndent()

    private val notesBlock = """
        ```lh-notes
        {"points":[{"id":"p1","title":"要点一","content":"要点内容一"}]}
        ```
    """.trimIndent()

    private fun session(
        messages: List<ChatMessage>,
        answers: Map<String, AnswerRecord> = emptyMap(),
        title: String = "数学复习",
        mode: SessionMode = SessionMode.LEARN,
        updated: Long = updatedAt,
    ): Session = Session(
        id = "s1",
        mode = mode,
        title = title,
        goal = "目标",
        createdAt = createdAt,
        updatedAt = updated,
        messages = messages,
        answers = answers,
        draft = "草稿不应进入只读云端会话",
        questionIds = listOf("q1", "q2", "q3"),
    )

    private fun user(id: String, content: String, at: Long = createdAt) =
        ChatMessage(id = id, role = MessageRole.USER, content = content, createdAt = at, status = MessageStatus.COMPLETE)

    private fun assistant(id: String, content: String, status: MessageStatus = MessageStatus.COMPLETE, reasoning: String = "", at: Long = updatedAt) =
        ChatMessage(id = id, role = MessageRole.ASSISTANT, content = content, reasoning = reasoning, createdAt = at, status = status)

    private fun canonical(session: Session, notes: List<NotePoint> = emptyList()): JsonObject =
        CanonicalConversation.build(session, notes)

    private fun assistantMarkdown(canonical: JsonObject): String =
        canonical["messages"]!!.jsonArray.filter { it.jsonObject["role"]!!.jsonPrimitive.content == "assistant" }
            .joinToString("\n") { it.jsonObject["markdown"]!!.jsonPrimitive.content }

    private fun assistantMarkdownFor(canonical: JsonObject, messageId: String): String =
        canonical["messages"]!!.jsonArray.map { it.jsonObject }.first { it["id"]!!.jsonPrimitive.content == messageId }["markdown"]!!.jsonPrimitive.content

    // -----------------------------------------------------------------------
    // 安卓 → canonical
    // -----------------------------------------------------------------------

    @Test
    fun `unanswered question never leaks answer reference or explanation`() {
        val s = session(
            messages = listOf(
                user("u1", "给我出一道题"),
                assistant("a1", "先看题目：\n\n$singleQuestion\n\n$multiQuestion\n\n$shortQuestion\n\n请作答。", reasoning = "秘密思考过程"),
            ),
        )
        val c = canonical(s)
        val md = assistantMarkdown(c)
        assertTrue(md.contains("1+1 等于多少？"))
        assertTrue(md.contains("A. 选项甲"))
        assertTrue(md.contains("B. 正确选项乙"))
        assertTrue(md.contains("哪些是偶数？"))
        assertTrue(md.contains("请解释你的思路"))
        assertFalse(md.contains("正确答案"))
        assertFalse(md.contains("这是秘密解析内容"))
        assertFalse(md.contains("参考答案秘密"))
        assertFalse(md.contains("简答参考答案秘密"))
        assertFalse(md.contains("简答解析秘密"))
        assertFalse(md.contains("你的答案"))
        assertFalse(md.contains("解析："))
        assertFalse(md.contains("2 和 4 是偶数"))
        val raw = c.toString()
        assertFalse(raw.contains("秘密思考过程"))
        assertFalse(raw.contains("这是秘密解析内容"))
        assertFalse(raw.contains("lh-question"))
        assertFalse(raw.contains("\"answer\""))
        assertFalse(raw.contains("\"reasoning\""))
        // 草稿（未发送内容）不进入只读云端会话
        assertFalse(raw.contains("草稿不应进入只读云端会话"))
    }

    @Test
    fun `answered single and multi choice show user answer correctness correct answer and explanation`() {
        val singleAnswer = AnswerRecord(
            questionId = "q1",
            kind = QuestionKind.SINGLE,
            selected = listOf("A"),
            submittedAt = updatedAt - 1000,
            correct = false,
            answerMessageId = "u2",
        )
        val multiAnswer = AnswerRecord(
            questionId = "q3",
            kind = QuestionKind.MULTI,
            selected = listOf("A", "B"),
            submittedAt = updatedAt - 500,
            correct = true,
            answerMessageId = "u3",
        )
        val s = session(
            messages = listOf(
                user("u1", "出题"),
                assistant("a1", "$singleQuestion\n\n$multiQuestion"),
                user("u2", "我选 A", at = updatedAt - 1000),
                user("u3", "我选 A、B", at = updatedAt - 500),
            ),
            answers = mapOf("q1" to singleAnswer, "q3" to multiAnswer),
        )
        val md = assistantMarkdown(canonical(s))
        assertTrue(md.contains("**你的答案：** A. 选项甲"))
        assertTrue(md.contains("**结果：** 错误"))
        assertTrue(md.contains("**正确答案：** B. 正确选项乙"))
        assertTrue(md.contains("**解析：** 这是秘密解析内容"))
        assertTrue(md.contains("**你的答案：** A. 2；B. 4"))
        assertTrue(md.contains("**结果：** 正确"))
        assertTrue(md.contains("**正确答案：** A. 2；B. 4"))
        assertTrue(md.contains("**解析：** 2 和 4 是偶数"))
        // 用户作答消息保留
        val all = canonical(s).toString()
        assertTrue(all.contains("我选 A"))
        assertTrue(all.contains("我选 A、B"))
    }

    @Test
    fun `short answer shows reference only after AI feedback is received`() {
        val answer = AnswerRecord(
            questionId = "q2",
            kind = QuestionKind.SHORT,
            text = "我的回答",
            submittedAt = updatedAt - 1000,
            correct = null,
            answerMessageId = "u2",
        )
        // 等待点评：提交后还没有已完成的 AI 回复
        val waiting = session(
            messages = listOf(
                user("u1", "出题"),
                assistant("a1", shortQuestion),
                user("u2", "我的回答", at = updatedAt - 1000),
            ),
            answers = mapOf("q2" to answer),
        )
        val waitingMd = assistantMarkdownFor(canonical(waiting), "a1")
        assertFalse(waitingMd.contains("简答参考答案秘密"))
        assertFalse(waitingMd.contains("简答解析秘密"))
        assertFalse(waitingMd.contains("**参考答案：**"))
        assertTrue(waitingMd.contains("等待 AI 点评"))

        // 失败/停止的 AI 回复不算已点评
        val stoppedReply = session(
            messages = listOf(
                user("u1", "出题"),
                assistant("a1", shortQuestion),
                user("u2", "我的回答", at = updatedAt - 1000),
                assistant("r1", "点评到一半", status = MessageStatus.STOPPED, at = updatedAt - 500),
            ),
            answers = mapOf("q2" to answer),
        )
        assertFalse(assistantMarkdownFor(canonical(stoppedReply), "a1").contains("简答参考答案秘密"))

        // 点评到达：显示参考答案与解析
        val feedback = session(
            messages = listOf(
                user("u1", "出题"),
                assistant("a1", shortQuestion),
                user("u2", "我的回答", at = updatedAt - 1000),
                assistant("r1", "你的回答基本正确。", at = updatedAt - 500),
            ),
            answers = mapOf("q2" to answer),
        )
        val feedbackMd = assistantMarkdownFor(canonical(feedback), "a1")
        assertTrue(feedbackMd.contains("**参考答案：** 简答参考答案秘密"))
        assertTrue(feedbackMd.contains("**解析：** 简答解析秘密"))
        assertFalse(feedbackMd.contains("等待 AI 点评"))
    }

    @Test
    fun `error streaming and reasoning content are excluded and stopped message uses interrupted parsing`() {
        val unclosed = "前半段讲解\n\n```lh-question\n{\"id\":\"q9\",\"kind\":\"single\",\"prompt\":\"未完成题\",\"options\":[{\"id\":\"A\",\"text\":\"未完成A\"}],\"answer\":[\"A\"],\"explanation\":\"未完成解析秘密\"}"
        val s = session(
            messages = listOf(
                user("u1", "开始"),
                assistant("err", "错误正文：机密堆栈", status = MessageStatus.ERROR, reasoning = "错误思考秘密"),
                assistant("stream", "半截流式内容", status = MessageStatus.STREAMING),
                assistant("stop", unclosed, status = MessageStatus.STOPPED, reasoning = "停止前思考秘密"),
                assistant("err2", "只返回思考", status = MessageStatus.ERROR, reasoning = "仅思考秘密"),
            ),
        )
        val c = canonical(s)
        val raw = c.toString()
        assertFalse(raw.contains("错误正文"))
        assertFalse(raw.contains("机密堆栈"))
        assertFalse(raw.contains("错误思考秘密"))
        assertFalse(raw.contains("半截流式内容"))
        assertFalse(raw.contains("停止前思考秘密"))
        assertFalse(raw.contains("仅思考秘密"))
        assertFalse(raw.contains("未完成解析秘密"))
        assertFalse(raw.contains("lh-question"))
        val stoppedMd = assistantMarkdownFor(c, "stop")
        assertTrue(stoppedMd.contains("前半段讲解"))
        assertFalse(stoppedMd.contains("未完成解析秘密"))
        // 只保留 user + STOPPED assistant
        val ids = c["messages"]!!.jsonArray.map { it.jsonObject["id"]!!.jsonPrimitive.content }
        assertEquals(listOf("u1", "stop"), ids)
    }

    @Test
    fun `plan and notes blocks render as readable markdown and notePoints use current session notes only`() {
        val notes = listOf(
            NotePoint(id = "s1:p1", sessionId = "s1", sessionTitle = "数学复习", title = "要点A", content = "内容A", createdAt = createdAt, updatedAt = updatedAt),
            NotePoint(id = "s2:p1", sessionId = "s2", sessionTitle = "其他", title = "其他会话要点", content = "不应出现", createdAt = createdAt, updatedAt = updatedAt),
        )
        val s = session(
            messages = listOf(
                user("u1", "计划"),
                assistant("a1", "学习计划如下：\n\n$planBlock\n\n$notesBlock\n\n继续加油。"),
            ),
        )
        val c = canonical(s, notes)
        val md = assistantMarkdown(c)
        assertTrue(md.contains("**学习计划**"))
        assertTrue(md.contains("1. [已完成] 第一步"))
        assertTrue(md.contains("2. [进行中] 第二步"))
        assertTrue(md.contains("3. [待学习] 第三步"))
        assertTrue(md.contains("**本课要点**"))
        assertTrue(md.contains("- **要点一**：要点内容一"))
        assertFalse(md.contains("lh-plan"))
        assertFalse(md.contains("lh-notes"))
        assertFalse(md.contains("其他会话要点"))
        val notePoints = c["notePoints"]!!.jsonArray
        assertEquals(1, notePoints.size)
        assertEquals("要点A", notePoints[0].jsonObject["title"]!!.jsonPrimitive.content)
        assertEquals("内容A", notePoints[0].jsonObject["content"]!!.jsonPrimitive.content)
        assertFalse(c.toString().contains("其他会话要点"))
        // 同一会话的要点为空时不输出 notePoints 字段
        val withoutNotes = canonical(s, emptyList())
        assertFalse(withoutNotes.containsKey("notePoints"))
    }

    @Test
    fun `canonical header uses ISO UTC times and Android source fields`() {
        val s = session(
            messages = listOf(
                user("u1", "你好", at = createdAt + 1000),
                assistant("a1", "回答", at = updatedAt),
            ),
        )
        val c = canonical(s)
        assertEquals(1, c["schemaVersion"]!!.jsonPrimitive.int)
        assertEquals("android:s1", c["id"]!!.jsonPrimitive.content)
        assertEquals("android", c["sourcePlatform"]!!.jsonPrimitive.content)
        assertEquals("s1", c["sourceSessionId"]!!.jsonPrimitive.content)
        assertEquals("数学复习", c["title"]!!.jsonPrimitive.content)
        assertEquals("learn", c["mode"]!!.jsonPrimitive.content)
        val createdIso = c["createdAt"]!!.jsonPrimitive.content
        val updatedIso = c["updatedAt"]!!.jsonPrimitive.content
        assertTrue(createdIso.endsWith("Z"))
        assertTrue(updatedIso.endsWith("Z"))
        assertEquals(createdAt, SyncTime.parseMillis(createdIso))
        assertEquals(updatedAt, SyncTime.parseMillis(updatedIso))
        val messages = c["messages"]!!.jsonArray
        assertEquals(2, messages.size)
        val userMessage = messages[0].jsonObject
        assertEquals("user", userMessage["role"]!!.jsonPrimitive.content)
        assertEquals(createdAt + 1000, SyncTime.parseMillis(userMessage["createdAt"]!!.jsonPrimitive.content))
        assertEquals("你好", userMessage["markdown"]!!.jsonPrimitive.content)
        assertEquals("assistant", messages[1].jsonObject["role"]!!.jsonPrimitive.content)
        assertEquals(updatedAt, SyncTime.parseMillis(messages[1].jsonObject["createdAt"]!!.jsonPrimitive.content))
        // 本地 Session 时间仍为 epoch 毫秒（不被 canonical 转换影响）
        assertEquals(updatedAt, s.updatedAt)
    }

    @Test
    fun `blank title falls back and practice mode maps to practice`() {
        val s = session(
            messages = listOf(user("u1", "练习")),
            title = "   ",
            mode = SessionMode.PRACTICE,
        )
        val c = canonical(s)
        assertEquals("未命名会话", c["title"]!!.jsonPrimitive.content)
        assertEquals("practice", c["mode"]!!.jsonPrimitive.content)
    }

    @Test
    fun `read roundtrips Android canonical`() {
        val s = session(
            messages = listOf(
                user("u1", "你好"),
                assistant("a1", "先看题目：\n\n$singleQuestion"),
            ),
            answers = mapOf(
                "q1" to AnswerRecord(questionId = "q1", kind = QuestionKind.SINGLE, selected = listOf("B"), submittedAt = updatedAt - 1, correct = true, answerMessageId = "u2"),
            ),
        )
        val notes = listOf(NotePoint(id = "s1:p1", sessionId = "s1", sessionTitle = "数学复习", title = "要点A", content = "内容A"))
        val c = canonical(s, notes)
        val read = CanonicalConversation.read(c)
        assertTrue(read is CanonicalReadResult.Ok)
        val conversation = (read as CanonicalReadResult.Ok).conversation
        assertEquals("android:s1", conversation.id)
        assertEquals("android", conversation.sourcePlatform)
        assertEquals("s1", conversation.sourceSessionId)
        assertEquals("数学复习", conversation.title)
        assertEquals("learn", conversation.mode)
        assertEquals(createdAt, conversation.createdAtMs)
        assertEquals(updatedAt, conversation.updatedAtMs)
        assertEquals(2, conversation.messages.size)
        assertEquals("user", conversation.messages[0].role)
        assertEquals("assistant", conversation.messages[1].role)
        assertTrue(conversation.messages[1].markdown.contains("正确选项乙"))
        assertEquals(1, conversation.notePoints.size)
        assertEquals("要点A", conversation.notePoints[0].title)
        assertEquals("android:s1", CanonicalConversation.canonicalId("s1"))
    }

    // -----------------------------------------------------------------------
    // 桌面 → 安卓只读
    // -----------------------------------------------------------------------

    @Test
    fun `read desktop canonical ignores unknown fields and renders only markdown`() {
        val desktop = Json.parseToJsonElement(
            """
            {
              "schemaVersion": 1,
              "id": "desktop:chat_abc",
              "sourcePlatform": "desktop",
              "sourceSessionId": "chat_abc",
              "title": "桌面会话",
              "mode": "teach",
              "createdAt": "2026-12-27T10:00:00.000+00:00",
              "updatedAt": "2026-12-27T10:30:00.000Z",
              "messages": [
                {"id":"m1","role":"user","createdAt":"2026-12-27T10:00:01.000Z","markdown":"你好，**桌面**","futureField":true},
                {"id":"m2","role":"assistant","createdAt":"2026-12-27T10:00:05.000Z","markdown":"回答内容","extra":{"a":1}},
                {"id":"m3","role":"system","createdAt":"2026-12-27T10:00:06.000Z","markdown":"应被忽略的角色"},
                {"id":"m4","role":"assistant","createdAt":"bad-date","markdown":"坏时间应跳过"}
              ],
              "unknownTop": {"x": 1},
              "notePoints": [{"title":"桌面要点","content":"桌面内容","unknown":1},{"title":"","content":"缺标题跳过"}]
            }
            """.trimIndent(),
        )
        val read = CanonicalConversation.read(desktop)
        assertTrue(read is CanonicalReadResult.Ok)
        val c = (read as CanonicalReadResult.Ok).conversation
        assertEquals("desktop:chat_abc", c.id)
        assertEquals("desktop", c.sourcePlatform)
        assertEquals("电脑", c.sourceLabel)
        assertEquals("桌面会话", c.title)
        assertEquals("unknown", c.mode) // teach → unknown（安卓只读展示层）
        assertEquals("会话", c.modeLabel)
        assertEquals(SyncTime.parseMillis("2026-12-27T10:00:00.000+00:00"), c.createdAtMs)
        assertEquals(SyncTime.parseMillis("2026-12-27T10:30:00.000Z"), c.updatedAtMs)
        assertEquals(listOf("m1", "m2"), c.messages.map { it.id })
        assertEquals("你好，**桌面**", c.messages[0].markdown)
        assertEquals("回答内容", c.messages[1].markdown)
        assertEquals(1, c.notePoints.size)
        assertEquals("桌面要点", c.notePoints[0].title)
    }

    @Test
    fun `read higher schemaVersion degrades without crashing and invalid shapes are rejected`() {
        fun payload(overrides: String = ""): String =
            """{"schemaVersion":1,"id":"desktop:c1","sourcePlatform":"desktop","sourceSessionId":"c1","title":"T","mode":"learn","createdAt":"2026-12-27T10:00:00.000Z","updatedAt":"2026-12-27T10:30:00.000Z","messages":[]$overrides}"""

        assertTrue(CanonicalConversation.read(Json.parseToJsonElement(payload().replace("\"schemaVersion\":1", "\"schemaVersion\":2"))) is CanonicalReadResult.Unsupported)
        assertTrue(CanonicalConversation.read(Json.parseToJsonElement(payload().replace("\"schemaVersion\":1", "\"schemaVersion\":0"))) is CanonicalReadResult.Invalid)
        assertTrue(CanonicalConversation.read(Json.parseToJsonElement(payload().replace("\"schemaVersion\":1", "\"schemaVersion\":\"1\""))) is CanonicalReadResult.Invalid)
        assertTrue(CanonicalConversation.read(Json.parseToJsonElement(payload().replace("\"id\":\"desktop:c1\",", ""))) is CanonicalReadResult.Invalid)
        assertTrue(CanonicalConversation.read(Json.parseToJsonElement(payload().replace("2026-12-27T10:30:00.000Z", "not-a-date"))) is CanonicalReadResult.Invalid)
        assertTrue(CanonicalConversation.read(Json.parseToJsonElement(payload().replace("\"messages\":[]", "\"messages\":{}"))) is CanonicalReadResult.Invalid)
        assertTrue(CanonicalConversation.read(Json.parseToJsonElement("[]")) is CanonicalReadResult.Invalid)
        assertTrue(CanonicalConversation.read(null) is CanonicalReadResult.Invalid)

        // 空 messages 合法；title 缺失回退；notePoints 非数组忽略（不失败）
        val minimal = Json.parseToJsonElement(
            """{"schemaVersion":1,"id":"desktop:c1","sourcePlatform":"desktop","sourceSessionId":"c1","createdAt":"2026-12-27T10:00:00.000Z","updatedAt":"2026-12-27T10:30:00.000Z","messages":[],"notePoints":"oops"}""",
        )
        val read = CanonicalConversation.read(minimal)
        assertTrue(read is CanonicalReadResult.Ok)
        val c = (read as CanonicalReadResult.Ok).conversation
        assertEquals("未命名会话", c.title)
        assertEquals("unknown", c.mode)
        assertTrue(c.messages.isEmpty())
        assertTrue(c.notePoints.isEmpty())
    }

    @Test
    fun `read handles messages with missing fields and unknown roles without failing`() {
        val desktop = Json.parseToJsonElement(
            """{"schemaVersion":1,"id":"desktop:c1","sourcePlatform":"desktop","sourceSessionId":"c1","title":"T","mode":"practice","createdAt":"2026-12-27T10:00:00.000Z","updatedAt":"2026-12-27T10:30:00.000Z","messages":[{"id":"m1","role":"user","markdown":"缺时间"},{"id":"","role":"user","createdAt":"2026-12-27T10:00:00.000Z","markdown":"缺id"},{"id":"m2","role":"assistant","createdAt":"2026-12-27T10:00:00.000Z"},{"id":"m3","role":"assistant","createdAt":"2026-12-27T10:00:00.000Z","markdown":3},null]}""",
        )
        val read = CanonicalConversation.read(desktop)
        assertTrue(read is CanonicalReadResult.Ok)
        assertTrue((read as CanonicalReadResult.Ok).conversation.messages.isEmpty())
    }
}
