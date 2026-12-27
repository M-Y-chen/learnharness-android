package com.mychen.learnharness.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SseStreamDecoderTest {

    private fun decodeAll(lines: List<String>): List<StreamEvent> {
        val decoder = StreamChunkDecoder()
        val events = mutableListOf<StreamEvent>()
        for (line in lines) events += decoder.feed(line)
        events += decoder.finish()
        return events
    }

    private fun contentEvents(events: List<StreamEvent>) = events.filterIsInstance<StreamEvent.Content>().map { it.text }
    private fun reasoningEvents(events: List<StreamEvent>) = events.filterIsInstance<StreamEvent.Reasoning>().map { it.text }

    private val chunkContent = """data: {"id":"c1","object":"chat.completion.chunk","choices":[{"index":0,"delta":{"content":"你好"},"finish_reason":null}]}"""
    private val chunkContent2 = """data: {"choices":[{"delta":{"content":"，世界"},"finish_reason":"stop"}]}"""

    // -----------------------------------------------------------------------
    // 标准流式
    // -----------------------------------------------------------------------

    @Test
    fun `parses content reasoning finish and done in order`() {
        val events = decodeAll(
            listOf(
                """data: {"choices":[{"delta":{"role":"assistant","content":""}}]}""",
                "",
                """data: {"choices":[{"delta":{"reasoning_content":"先想"}}]}""",
                "",
                """data: {"choices":[{"delta":{"reasoning_content":"一想"}}]}""",
                "",
                """data: {"choices":[{"delta":{"content":"答案"}}]}""",
                "",
                """data: {"choices":[{"delta":{"content":"是 2"},"finish_reason":"stop"}]}""",
                "",
                "data: [DONE]",
                "",
            ),
        )

        assertEquals(listOf("先想", "一想"), reasoningEvents(events))
        assertEquals(listOf("答案", "是 2"), contentEvents(events))
        val finished = events.filterIsInstance<StreamEvent.Finished>()
        assertEquals(1, finished.size)
        assertEquals("stop", finished.single().finishReason)
        assertTrue(events.none { it is StreamEvent.Failed })
        // 顺序：推理在前，内容在后，最后 Finished
        assertTrue(events.indexOfFirst { it is StreamEvent.Content } > events.indexOfLast { it is StreamEvent.Reasoning })
        assertTrue(events.last() is StreamEvent.Finished)
    }

    @Test
    fun `multi-line data fields are joined before parsing`() {
        val events = decodeAll(
            listOf(
                """data: {"choices":[{"delta":""",
                """data: {"content":"多行 data"},"finish_reason":"stop"}]}""",
                "",
                "data:[DONE]",
                "",
            ),
        )
        assertEquals(listOf("多行 data"), contentEvents(events))
        assertEquals("stop", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
    }

    @Test
    fun `comments and sse metadata fields are ignored`() {
        val events = decodeAll(
            listOf(
                ": keep-alive",
                "event: message",
                "id: 42",
                "retry: 3000",
                chunkContent,
                "",
                chunkContent2,
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("你好", "，世界"), contentEvents(events))
        assertEquals("stop", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
    }

    @Test
    fun `data field works without a following space`() {
        val events = decodeAll(
            listOf(
                """data:{"choices":[{"delta":{"content":"紧凑"}}]}""",
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("紧凑"), contentEvents(events))
    }

    @Test
    fun `stream ending without done emits finished with last finish reason`() {
        val decoder = StreamChunkDecoder()
        val events = mutableListOf<StreamEvent>()
        events += decoder.feed("""data: {"choices":[{"delta":{"content":"结尾"},"finish_reason":"length"}]}""")
        events += decoder.feed("")
        assertTrue(events.none { it is StreamEvent.Finished })
        events += decoder.finish()
        assertEquals(listOf("结尾"), contentEvents(events))
        assertEquals("length", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
    }

    @Test
    fun `stream with content but no finish reason still finishes`() {
        val events = decodeAll(
            listOf(
                """data: {"choices":[{"delta":{"content":"只有内容"}}]}""",
                "",
            ),
        )
        assertEquals(listOf("只有内容"), contentEvents(events))
        assertEquals(1, events.filterIsInstance<StreamEvent.Finished>().size)
        assertEquals(null, events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
    }

    @Test
    fun `done is emitted only once and later lines are ignored`() {
        val decoder = StreamChunkDecoder()
        val events = mutableListOf<StreamEvent>()
        events += decoder.feed("data: [DONE]")
        events += decoder.feed("")
        events += decoder.feed("""data: {"choices":[{"delta":{"content":"迟到的内容"}}]}""")
        events += decoder.feed("")
        events += decoder.finish()
        assertEquals(1, events.filterIsInstance<StreamEvent.Finished>().size)
        assertTrue(contentEvents(events).isEmpty())
    }

    @Test
    fun `done with surrounding spaces is recognized`() {
        val events = decodeAll(listOf("data:  [DONE]  ", ""))
        assertEquals(1, events.filterIsInstance<StreamEvent.Finished>().size)
        assertTrue(events.none { it is StreamEvent.Failed })
    }

    @Test
    fun `usage-only and empty choices chunks are ignored without error`() {
        val events = decodeAll(
            listOf(
                chunkContent,
                "",
                """data: {"choices":[],"usage":{"prompt_tokens":10,"completion_tokens":5,"total_tokens":15}}""",
                "",
                """data: {"choices":[{"delta":{},"finish_reason":"stop"}]}""",
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("你好"), contentEvents(events))
        assertTrue(events.none { it is StreamEvent.Failed })
        assertEquals("stop", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
    }

    // -----------------------------------------------------------------------
    // reasoning / 兼容字段
    // -----------------------------------------------------------------------

    @Test
    fun `reasoning content and reasoning alias are both supported`() {
        val events = decodeAll(
            listOf(
                """data: {"choices":[{"delta":{"reasoning_content":"思考甲"}}]}""",
                "",
                """data: {"choices":[{"delta":{"reasoning":"思考乙"}}]}""",
                "",
                """data: {"choices":[{"delta":{"content":"结论"}}]}""",
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("思考甲", "思考乙"), reasoningEvents(events))
        assertEquals(listOf("结论"), contentEvents(events))
    }

    @Test
    fun `content as array of text parts is concatenated`() {
        val events = decodeAll(
            listOf(
                """data: {"choices":[{"delta":{"content":[{"type":"text","text":"A"},{"type":"text","text":"B"}]}}]}""",
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("AB"), contentEvents(events))
    }

    @Test
    fun `content null or absent does not emit events`() {
        val events = decodeAll(
            listOf(
                """data: {"choices":[{"delta":{"content":null}}]}""",
                "",
                """data: {"choices":[{"delta":{"content":"ok"},"finish_reason":"stop"}]}""",
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("ok"), contentEvents(events))
        assertTrue(events.none { it is StreamEvent.Failed })
    }

    // -----------------------------------------------------------------------
    // 错误事件
    // -----------------------------------------------------------------------

    @Test
    fun `error object in stream becomes failed with server summary`() {
        val events = decodeAll(
            listOf(
                """data: {"error":{"message":"Insufficient balance","type":"insufficient_quota","code":"insufficient_quota"}}""",
                "",
            ),
        )
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.startsWith("模型服务返回错误："))
        assertTrue(failed.error.message.contains("Insufficient balance"))
        assertTrue(failed.error.message.contains("insufficient_quota"))
        assertTrue(events.none { it is StreamEvent.Finished })
    }

    @Test
    fun `error string in stream becomes failed`() {
        val events = decodeAll(listOf("""data: {"error":"rate limited"}""", ""))
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("rate limited"))
        assertTrue(failed.error.message.startsWith("模型服务返回错误："))
    }

    @Test
    fun `events after an error are ignored`() {
        val decoder = StreamChunkDecoder()
        val events = mutableListOf<StreamEvent>()
        events += decoder.feed("""data: {"error":{"message":"boom"}}""")
        events += decoder.feed("")
        events += decoder.feed("""data: {"choices":[{"delta":{"content":"迟到"}}]}""")
        events += decoder.feed("")
        events += decoder.finish()
        assertEquals(1, events.filterIsInstance<StreamEvent.Failed>().size)
        assertTrue(contentEvents(events).isEmpty())
    }

    // -----------------------------------------------------------------------
    // 非流式回退
    // -----------------------------------------------------------------------

    @Test
    fun `non-streaming json response is decoded as a single completion`() {
        val events = decodeAll(
            listOf(
                """{"id":"chatcmpl-1","object":"chat.completion","choices":[{"index":0,"message":{"role":"assistant","content":"完整回答","reasoning_content":"完整思考"},"finish_reason":"stop"}],"usage":{"prompt_tokens":1,"completion_tokens":2,"total_tokens":3}}""",
            ),
        )
        assertEquals(listOf("完整思考"), reasoningEvents(events))
        assertEquals(listOf("完整回答"), contentEvents(events))
        assertEquals("stop", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
        assertTrue(events.none { it is StreamEvent.Failed })
    }

    @Test
    fun `pretty printed non-streaming json is decoded`() {
        val lines = listOf(
            "{",
            """  "id": "chatcmpl-2",""",
            """  "choices": [""",
            """    {"index": 0, "message": {"role": "assistant", "content": "多行 JSON 回答"}, "finish_reason": "stop"}""",
            "  ]",
            "}",
        )
        val events = decodeAll(lines)
        assertEquals(listOf("多行 JSON 回答"), contentEvents(events))
        assertEquals("stop", events.filterIsInstance<StreamEvent.Finished>().single().finishReason)
    }

    @Test
    fun `non-streaming json with missing usage is fine`() {
        val events = decodeAll(
            listOf("""{"choices":[{"message":{"content":"无 usage"},"finish_reason":"stop"}]}"""),
        )
        assertEquals(listOf("无 usage"), contentEvents(events))
        assertTrue(events.none { it is StreamEvent.Failed })
    }

    @Test
    fun `non-streaming json error body becomes failed`() {
        val events = decodeAll(
            listOf("""{"error":{"message":"invalid api key","code":"invalid_api_key"}}"""),
        )
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertTrue(failed.error.message.contains("invalid api key"))
        assertTrue(events.none { it is StreamEvent.Finished })
    }

    // -----------------------------------------------------------------------
    // 空响应 / 损坏数据
    // -----------------------------------------------------------------------

    @Test
    fun `empty stream yields empty response error`() {
        val events = decodeAll(emptyList())
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertEquals(ApiErrors.emptyResponse().message, failed.error.message)
    }

    @Test
    fun `only malformed chunks yield unparseable stream error`() {
        val events = decodeAll(listOf("data: not-json", ""))
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertEquals(ApiErrors.unparseableStream().message, failed.error.message)
    }

    @Test
    fun `malformed chunks among valid ones are skipped`() {
        val events = decodeAll(
            listOf(
                "data: not-json",
                "",
                chunkContent,
                "",
                "data: {broken",
                "",
                "data: [DONE]",
                "",
            ),
        )
        assertEquals(listOf("你好"), contentEvents(events))
        assertTrue(events.none { it is StreamEvent.Failed })
        assertTrue(events.any { it is StreamEvent.Finished })
    }

    @Test
    fun `plain non-json body becomes unparseable or empty error`() {
        val events = decodeAll(listOf("upstream error: bad gateway"))
        val failed = events.filterIsInstance<StreamEvent.Failed>().single()
        assertEquals(ApiErrors.emptyResponse().message, failed.error.message)
        assertFalse(events.any { it is StreamEvent.Finished })
    }

    // -----------------------------------------------------------------------
    // SseLineParser 细节
    // -----------------------------------------------------------------------

    @Test
    fun `line parser dispatches pending data at eof`() {
        val parser = SseLineParser()
        assertTrue(parser.push("""data: {"choices":[]}""").isEmpty())
        val frames = parser.end()
        assertEquals(1, frames.size)
        assertTrue(frames.single() is SseFrame.Data)
    }

    @Test
    fun `line parser returns raw fallback json as a single data frame`() {
        val parser = SseLineParser()
        assertTrue(parser.push("{").isEmpty())
        assertTrue(parser.push("""  "choices": []""").isEmpty())
        assertTrue(parser.push("}").isEmpty())
        val frames = parser.end()
        val payload = (frames.single() as SseFrame.Data).payload
        assertTrue(payload.startsWith("{"))
        assertTrue(payload.endsWith("}"))
        assertTrue(payload.contains("choices"))
    }

    @Test
    fun `line parser does not emit until blank line or eof`() {
        val parser = SseLineParser()
        assertTrue(parser.push("data: [DONE]").isEmpty())
        val frames = parser.push("")
        assertEquals(listOf(SseFrame.Done), frames)
    }
}
