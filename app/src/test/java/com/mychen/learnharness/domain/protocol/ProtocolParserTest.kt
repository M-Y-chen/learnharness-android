package com.mychen.learnharness.domain.protocol

import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.QuestionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtocolParserTest {

    private fun fence(tag: String, body: String): String = "```$tag\n$body\n```"

    private val singleQuestionJson =
        """{"id":"q1","kind":"single","prompt":"**1+1=?**","options":[{"id":"A","text":"1"},{"id":"B","text":"2"}],"answer":["B"],"explanation":"因为 1+1=2","topic":"算术"}"""

    private val planJson =
        """{"steps":[{"id":"s1","title":"摸底","status":"done"},{"id":"s2","title":"讲解","status":"active"},{"id":"s3","title":"练习","status":"pending"}]}"""

    // -----------------------------------------------------------------------
    // COMPLETE：顺序、多块、嵌套代码
    // -----------------------------------------------------------------------

    @Test
    fun `complete message parses markdown plan question and notes in order`() {
        val content = buildString {
            append("开场白 **加粗**，行内代码 `x`。\n\n")
            append(fence("lh-plan", planJson)).append("\n\n")
            append("讲解内容\n\n")
            append(fence("lh-question", singleQuestionJson)).append("\n\n")
            append(fence("lh-notes", """{"points":[{"id":"n1","title":"要点一","content":"内容 **A**"}]}""")).append("\n\n")
            append("结束语。")
        }

        val parsed = MessageParser.parse(content)

        assertEquals(
            listOf(
                MessageSegment.Markdown::class,
                MessageSegment.PlanNotice::class,
                MessageSegment.Markdown::class,
                MessageSegment.QuestionCard::class,
                MessageSegment.NotesNotice::class,
                MessageSegment.Markdown::class,
            ),
            parsed.segments.map { it::class },
        )

        val plan = parsed.plan
        assertNotNull(plan)
        assertEquals(3, plan!!.steps.size)
        assertEquals(PlanStatus.ACTIVE, plan.steps[1].status)
        assertEquals("s2", plan.steps[1].id)

        assertEquals(1, parsed.questions.size)
        val question = parsed.questions.single()
        assertEquals("q1", question.id)
        assertEquals(QuestionKind.SINGLE, question.kind)
        assertEquals("**1+1=?**", question.prompt)
        assertEquals(listOf("A", "B"), question.options.map { it.id })
        assertEquals(listOf("B"), question.answer)
        assertEquals("因为 1+1=2", question.explanation)
        assertEquals("算术", question.topic)

        assertEquals("n1", parsed.notePoints?.single()?.id)
        assertEquals("要点一", parsed.notePoints?.single()?.title)

        // 协议块已从 Markdown 中剥离，不裸露 JSON
        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertFalse(markdown.contains("lh-plan"))
        assertFalse(markdown.contains("lh-question"))
        assertFalse(markdown.contains("lh-notes"))
        assertFalse(markdown.contains("\"steps\""))
        assertTrue(markdown.contains("**加粗**"))
        assertTrue(markdown.contains("结束语。"))
    }

    @Test
    fun `multiple questions in one message are all parsed in order`() {
        val q2 = """{"id":"q2","kind":"short","prompt":"解释一下","options":[],"answer":[],"reference":"参考要点","explanation":"补充"}"""
        val content = fence("lh-question", singleQuestionJson) + "\n" + fence("lh-question", q2)

        val parsed = MessageParser.parse(content)

        assertEquals(listOf("q1", "q2"), parsed.questions.map { it.id })
        assertEquals(QuestionKind.SHORT, parsed.questions[1].kind)
        assertEquals("参考要点", parsed.questions[1].reference)
        assertTrue(parsed.questions[1].options.isEmpty())
        assertEquals(2, parsed.segments.count { it is MessageSegment.QuestionCard })
    }

    @Test
    fun `protocol fence inside a longer normal code fence is not parsed`() {
        val content = """
            示例：
            ````markdown
            ```lh-question
            $singleQuestionJson
            ```
            ````
            结束
        """.trimIndent()

        val parsed = MessageParser.parse(content)

        assertTrue(parsed.questions.isEmpty())
        assertNull(parsed.plan)
        assertTrue(parsed.segments.all { it is MessageSegment.Markdown })
        assertTrue(parsed.segments.single().let { (it as MessageSegment.Markdown).markdown.contains("```lh-question") })
    }

    @Test
    fun `normal code blocks and inline code remain in markdown`() {
        val content = "看代码：\n\n```kotlin\nval answer = 42\n```\n\n行内 `code` 保留。"

        val parsed = MessageParser.parse(content)

        assertTrue(parsed.segments.all { it is MessageSegment.Markdown })
        val markdown = (parsed.segments.single() as MessageSegment.Markdown).markdown
        assertTrue(markdown.contains("```kotlin"))
        assertTrue(markdown.contains("val answer = 42"))
        assertTrue(markdown.contains("行内 `code` 保留"))
    }

    @Test
    fun `tilde fences and info suffixes are accepted`() {
        val content = "~~~LH-PLAN java\n$planJson\n~~~"

        val parsed = MessageParser.parse(content)

        assertEquals(3, parsed.plan?.steps?.size)
        assertTrue(parsed.segments.any { it is MessageSegment.PlanNotice })
    }

    @Test
    fun `windows newlines are normalized`() {
        val content = "开头\r\n\r\n" + fence("lh-question", singleQuestionJson).replace("\n", "\r\n") + "\r\n\r\n结尾"

        val parsed = MessageParser.parse(content)

        assertEquals("q1", parsed.questions.single().id)
        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertFalse(markdown.contains("\r"))
        assertTrue(markdown.contains("开头"))
        assertTrue(markdown.contains("结尾"))
    }

    @Test
    fun `json with surrounding prose inside the block is recovered`() {
        val content = fence("lh-plan", "这是学习计划：\n$planJson\n请查收。")

        val parsed = MessageParser.parse(content)

        assertEquals(3, parsed.plan?.steps?.size)
        assertFalse(parsed.segments.any { it is MessageSegment.InvalidBlock })
    }

    // -----------------------------------------------------------------------
    // 无效 JSON / 缺字段 / 校验失败 → 降级为可读代码块
    // -----------------------------------------------------------------------

    private fun assertDegradesToInvalidBlock(tag: String, json: String) {
        val content = "前文\n\n" + fence(tag, json) + "\n\n后文"
        val parsed = MessageParser.parse(content)
        val invalid = parsed.segments.filterIsInstance<MessageSegment.InvalidBlock>()
        assertEquals("expected invalid block for: $json", 1, invalid.size)
        assertEquals(tag, invalid.single().tag)
        assertTrue(invalid.single().rawBlock.contains(tag))
        assertTrue(parsed.questions.isEmpty())
        assertNull(parsed.plan)
        assertNull(parsed.notePoints)
        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertTrue(markdown.contains("前文"))
        assertTrue(markdown.contains("后文"))
        assertFalse(markdown.contains("```$tag"))
    }

    @Test
    fun `invalid json degrades gracefully`() {
        assertDegradesToInvalidBlock("lh-question", "{not valid json")
        assertDegradesToInvalidBlock("lh-plan", "{\"steps\": [")
        assertDegradesToInvalidBlock("lh-notes", "[]")
    }

    @Test
    fun `question missing required fields degrades`() {
        val base = singleQuestionJson
        assertDegradesToInvalidBlock("lh-question", base.replace("\"prompt\":\"**1+1=?**\",", ""))
        assertDegradesToInvalidBlock("lh-question", base.replace("\"id\":\"q1\",", ""))
        assertDegradesToInvalidBlock("lh-question", base.replace("\"kind\":\"single\",", ""))
        assertDegradesToInvalidBlock("lh-question", base.replace("\"options\":[{\"id\":\"A\",\"text\":\"1\"},{\"id\":\"B\",\"text\":\"2\"}],", ""))
        assertDegradesToInvalidBlock("lh-question", base.replace("\"answer\":[\"B\"],", ""))
    }

    @Test
    fun `optional question fields may be omitted`() {
        // explanation / topic / reference 对选择题是可选的；缺省时为空字符串，而不是让整块失效。
        val json = """{"id":"q1","kind":"single","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":["A"]}"""
        val parsed = MessageParser.parse(fence("lh-question", json))
        val question = parsed.questions.single()
        assertEquals("", question.explanation)
        assertEquals("", question.reference)
        assertEquals("", question.topic)
        assertEquals(listOf("A"), question.answer)
    }

    @Test
    fun `question with invalid kind or option structure degrades`() {
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"essay","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":["A"]}""",
        )
        // single 的 answer 多于一个
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"single","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":["A","B"]}""",
        )
        // single 的 answer 为空
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"single","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":[]}""",
        )
        // answer 不在 options 中
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"single","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":["C"]}""",
        )
        // options 少于 2 个
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"single","prompt":"x","options":[{"id":"A","text":"a"}],"answer":["A"]}""",
        )
        // option id 重复
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"multi","prompt":"x","options":[{"id":"A","text":"a"},{"id":"A","text":"b"}],"answer":["A"]}""",
        )
        // option 缺 text
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"multi","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B"}],"answer":["A"]}""",
        )
    }

    @Test
    fun `multi answer validation`() {
        val invalid = """{"id":"q1","kind":"multi","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":["A","C"]}"""
        assertDegradesToInvalidBlock("lh-question", invalid)

        val empty = """{"id":"q1","kind":"multi","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"}],"answer":[]}"""
        assertDegradesToInvalidBlock("lh-question", empty)

        val valid = """{"id":"q1","kind":"multi","prompt":"x","options":[{"id":"A","text":"a"},{"id":"B","text":"b"},{"id":"C","text":"c"}],"answer":["A","C","A"]}"""
        val parsed = MessageParser.parse(fence("lh-question", valid))
        assertEquals(listOf("A", "C"), parsed.questions.single().answer)
    }

    @Test
    fun `short question requires reference`() {
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"short","prompt":"解释一下","options":[],"answer":[]}""",
        )
        assertDegradesToInvalidBlock(
            "lh-question",
            """{"id":"q1","kind":"short","prompt":"解释一下","options":[],"answer":[],"reference":"   "}""",
        )
        val valid = """{"id":"q1","kind":"short","prompt":"解释一下","options":[],"answer":[],"reference":"要点 A"}"""
        val parsed = MessageParser.parse(fence("lh-question", valid))
        assertEquals(QuestionKind.SHORT, parsed.questions.single().kind)
        assertEquals("要点 A", parsed.questions.single().reference)
    }

    @Test
    fun `plan requires valid statuses unique ids and at most one active`() {
        assertDegradesToInvalidBlock("lh-plan", """{"steps":[]}""")
        assertDegradesToInvalidBlock("lh-plan", """{"steps":[{"id":"s1","title":"a","status":"active"},{"id":"s2","title":"b","status":"active"}]}""")
        assertDegradesToInvalidBlock("lh-plan", """{"steps":[{"id":"s1","title":"a","status":"done"},{"id":"s1","title":"b","status":"pending"}]}""")
        assertDegradesToInvalidBlock("lh-plan", """{"steps":[{"id":"s1","title":"a","status":"working"}]}""")
        assertDegradesToInvalidBlock("lh-plan", """{"steps":[{"id":"s1","title":"a","status":"pending"},{"id":"s2","status":"pending"}]}""")
        assertDegradesToInvalidBlock("lh-plan", """{"steps":[{"title":"a","status":"pending"}]}""")
    }

    @Test
    fun `plan missing status defaults to pending`() {
        val parsed = MessageParser.parse(fence("lh-plan", """{"steps":[{"id":"s1","title":"第一步"}]}"""))
        assertEquals(PlanStatus.PENDING, parsed.plan?.steps?.single()?.status)
    }

    @Test
    fun `last valid plan and last valid notes win`() {
        val plan1 = """{"steps":[{"id":"s1","title":"一","status":"active"}]}"""
        val plan2 = """{"steps":[{"id":"s1","title":"一","status":"done"},{"id":"s2","title":"二","status":"active"}]}"""
        val notes1 = """{"points":[{"title":"旧","content":"旧内容"}]}"""
        val notes2 = """{"points":[{"id":"n2","title":"新","content":"新内容"}]}"""
        val content = listOf(
            fence("lh-plan", plan1),
            fence("lh-notes", notes1),
            fence("lh-plan", plan2),
            fence("lh-notes", notes2),
        ).joinToString("\n")

        val parsed = MessageParser.parse(content)

        assertEquals("s2", parsed.plan?.steps?.last()?.id)
        assertEquals(2, parsed.plan?.steps?.size)
        assertEquals(listOf("新"), parsed.notePoints?.map { it.title })
        assertEquals(2, parsed.segments.count { it is MessageSegment.PlanNotice })
        assertEquals(2, parsed.segments.count { it is MessageSegment.NotesNotice })
    }

    @Test
    fun `notes with missing fields degrade`() {
        assertDegradesToInvalidBlock("lh-notes", """{"points":[]}""")
        assertDegradesToInvalidBlock("lh-notes", """{"points":[{"title":"缺内容"}]}""")
        assertDegradesToInvalidBlock("lh-notes", """{"points":[{"content":"缺标题"}]}""")
        assertDegradesToInvalidBlock("lh-notes", """{"points":[{"title":"a","content":"b"},{"title":"c"}]}""")
    }

    @Test
    fun `notes without id keep null id for repository fallback`() {
        val parsed = MessageParser.parse(fence("lh-notes", """{"points":[{"title":"a","content":"b"},{"id":"n2","title":"c","content":"d"}]}"""))
        val points = parsed.notePoints
        assertNotNull(points)
        assertEquals(2, points!!.size)
        assertNull(points[0].id)
        assertEquals("n2", points[1].id)
    }

    @Test
    fun `unknown lh tag is treated as ordinary code block`() {
        val content = fence("lh-summary", """{"foo":"bar"}""")
        val parsed = MessageParser.parse(content)
        assertTrue(parsed.segments.all { it is MessageSegment.Markdown })
        assertTrue((parsed.segments.single() as MessageSegment.Markdown).markdown.contains("lh-summary"))
    }

    // -----------------------------------------------------------------------
    // 未闭合
    // -----------------------------------------------------------------------

    @Test
    fun `unclosed protocol fence at completion degrades and flags truncation`() {
        val content = "前文\n\n```lh-question\n$singleQuestionJson"

        val parsed = MessageParser.parse(content)

        assertTrue(parsed.hasUnclosedProtocolBlock)
        assertTrue(parsed.questions.isEmpty())
        val invalid = parsed.segments.filterIsInstance<MessageSegment.InvalidBlock>().single()
        assertEquals("lh-question", invalid.tag)
        assertTrue(invalid.rawBlock.contains("\"id\":\"q1\""))
        assertTrue(parsed.segments.filterIsInstance<MessageSegment.Markdown>().any { it.markdown.contains("前文") })
    }

    @Test
    fun `unclosed normal code fence stays markdown`() {
        val content = "代码：\n\n```python\nprint(1)\n"
        val parsed = MessageParser.parse(content)
        assertTrue(parsed.segments.all { it is MessageSegment.Markdown })
        assertFalse(parsed.hasUnclosedProtocolBlock)
        assertTrue((parsed.segments.single() as MessageSegment.Markdown).markdown.contains("```python"))
    }

    // -----------------------------------------------------------------------
    // 流式 / 中断：隐藏 lh 块与未成形围栏
    // -----------------------------------------------------------------------

    @Test
    fun `streaming hides closed protocol blocks and shows pending placeholder`() {
        val content = "讲解中\n\n" + fence("lh-question", singleQuestionJson) + "\n\n后续文字"
        val parsed = MessageParser.parse(content, ParseMode.STREAMING)

        assertTrue(parsed.questions.isEmpty())
        assertNull(parsed.plan)
        assertTrue(parsed.segments.any { it is MessageSegment.PendingBlock })
        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertTrue(markdown.contains("讲解中"))
        assertTrue(markdown.contains("后续文字"))
        assertFalse(markdown.contains("lh-question"))
        assertFalse(markdown.contains("1+1"))
    }

    @Test
    fun `streaming hides unclosed protocol block JSON`() {
        val content = "先看这道题：\n\n```lh-question\n{\"id\":\"q1\",\"kind\":\"single\",\"prompt\":\"1+1"
        val parsed = MessageParser.parse(content, ParseMode.STREAMING)

        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertEquals("先看这道题：", markdown)
        assertTrue(parsed.segments.any { it is MessageSegment.PendingBlock })
        assertFalse(markdown.contains("{"))
    }

    @Test
    fun `streaming hides a partial protocol opener line`() {
        for (tail in listOf("``", "```", "```lh", "```lh-q", "```lh-question", "```lh-question json", "~~~lh-pl")) {
            val content = "正在整理本节课内容。\n$tail"
            val parsed = MessageParser.parse(content, ParseMode.STREAMING)
            val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
            assertEquals("tail=[$tail]", "正在整理本节课内容。", markdown)
            assertTrue("tail=[$tail]", parsed.segments.any { it is MessageSegment.PendingBlock })
        }
    }

    @Test
    fun `streaming keeps normal code fences visible`() {
        val content = "示例：\n```python\nprint(1)"
        val parsed = MessageParser.parse(content, ParseMode.STREAMING)

        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertTrue(markdown.contains("```python"))
        assertTrue(markdown.contains("print(1)"))
        assertFalse(parsed.segments.any { it is MessageSegment.PendingBlock })
    }

    @Test
    fun `streaming keeps inline backticks that are not at line start`() {
        val content = "答案是 `"
        val parsed = MessageParser.parse(content, ParseMode.STREAMING)
        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertEquals("答案是 `", markdown)
        assertFalse(parsed.segments.any { it is MessageSegment.PendingBlock })
    }

    @Test
    fun `streaming keeps closing fence of a finished normal code block`() {
        val content = "代码：\n```kotlin\nval x = 1\n```"
        val parsed = MessageParser.parse(content, ParseMode.STREAMING)

        val markdown = parsed.segments.filterIsInstance<MessageSegment.Markdown>().joinToString("\n") { it.markdown }
        assertTrue(markdown.endsWith("```"))
        assertFalse(parsed.segments.any { it is MessageSegment.PendingBlock })
    }

    @Test
    fun `interrupted hides protocol blocks and never renders cards`() {
        val content = "讲解\n\n" + fence("lh-question", singleQuestionJson)
        val parsed = MessageParser.parse(content, ParseMode.INTERRUPTED)

        assertTrue(parsed.questions.isEmpty())
        val pending = parsed.segments.filterIsInstance<MessageSegment.PendingBlock>().single()
        assertEquals("未完成的结构化内容已隐藏", pending.label)
        assertFalse(parsed.segments.any { it is MessageSegment.QuestionCard })
    }

    @Test
    fun `streaming collapses consecutive protocol blocks into one pending notice`() {
        val content = fence("lh-plan", planJson) + "\n" + fence("lh-notes", """{"points":[{"title":"a","content":"b"}]}""") + "\n文字"
        val parsed = MessageParser.parse(content, ParseMode.STREAMING)
        assertEquals(1, parsed.segments.count { it is MessageSegment.PendingBlock })
        assertTrue(parsed.segments.filterIsInstance<MessageSegment.Markdown>().single().markdown == "文字")
    }

    // -----------------------------------------------------------------------
    // 历史消息清理
    // -----------------------------------------------------------------------

    @Test
    fun `sanitizeForHistory strips a trailing unclosed protocol block`() {
        val content = "结论：先理解概念。\n\n```lh-question\n{\"id\":\"q2\",\"kind\":\"single\""
        assertEquals("结论：先理解概念。", MessageParser.sanitizeForHistory(content))
    }

    @Test
    fun `sanitizeForHistory strips a trailing partial opener but keeps closed blocks`() {
        assertEquals("讲解内容", MessageParser.sanitizeForHistory("讲解内容\n```lh-q"))
        val closed = "讲解\n" + fence("lh-notes", """{"points":[{"title":"a","content":"b"}]}""")
        assertEquals(closed, MessageParser.sanitizeForHistory(closed))
    }

    @Test
    fun `wrapAsCodeBlock escapes longer backtick runs`() {
        val raw = "```lh-question\n{\"a\":\"```\"}\n````"
        val wrapped = wrapAsCodeBlock(raw)
        val lines = wrapped.lines()
        val fence = lines.first()
        assertTrue(fence.length >= 5)
        assertEquals(fence, lines.last())
        assertTrue(wrapped.contains(raw))
    }

    @Test
    fun `empty content yields no segments`() {
        assertTrue(MessageParser.parse("").segments.isEmpty())
        assertTrue(MessageParser.parse("   \n\n").segments.isEmpty())
    }
}
