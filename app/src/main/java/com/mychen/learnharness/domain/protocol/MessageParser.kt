package com.mychen.learnharness.domain.protocol

import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.NotePointInput

/**
 * 把 AI 消息拆分为 Markdown 文本与结构化协议片段。
 *
 * - COMPLETE：识别 lh-plan / lh-question / lh-notes；合法块渲染为原生卡片/提示并从 Markdown 中剥离；
 *   无效或未闭合的协议块降级为“可读代码块”片段，不抛异常。
 * - STREAMING：所有 lh-* 块（含未闭合）都被隐藏并替换为“正在整理…”占位；尚未写完的围栏行也被隐藏，
 *   避免流式过程中裸露 JSON。
 * - INTERRUPTED：停止/失败后的半截消息，隐藏协议块并不渲染卡片。
 */
object MessageParser {

    fun parse(content: String, mode: ParseMode = ParseMode.COMPLETE): ParsedMessage {
        val text = normalizeNewlines(content)
        if (text.isEmpty()) return ParsedMessage()
        val blocks = scanFences(text)
        val protocolBlocks = blocks.mapNotNull { block ->
            ProtocolTag.fromInfo(block.info)?.let { tag -> block to tag }
        }
        return when (mode) {
            ParseMode.COMPLETE -> parseComplete(text, protocolBlocks)
            ParseMode.STREAMING, ParseMode.INTERRUPTED -> parseInProgress(text, blocks, protocolBlocks, mode)
        }
    }

    /**
     * 用户停止生成后，历史中会保留半截回复。再次请求时去掉尾部未闭合的 lh-* 块与未成形的协议围栏行，
     * 避免把半截 JSON 发给模型。
     */
    fun sanitizeForHistory(content: String): String {
        val text = normalizeNewlines(content)
        val blocks = scanFences(text)
        val last = blocks.lastOrNull()
        if (last != null && !last.closed && ProtocolTag.fromInfo(last.info) != null) {
            return text.substring(0, last.openStart).trimEnd()
        }
        val opener = trailingOpenerStart(text, 0, blocks)
        if (opener != null) return text.substring(0, opener).trimEnd()
        return text
    }

    // -----------------------------------------------------------------------
    // COMPLETE
    // -----------------------------------------------------------------------

    private fun parseComplete(
        text: String,
        protocolBlocks: List<Pair<FenceBlock, ProtocolTag>>,
    ): ParsedMessage {
        val segments = mutableListOf<MessageSegment>()
        var cursor = 0
        var lastPlan: LearningPlan? = null
        val questions = mutableListOf<LearningQuestion>()
        var lastNotes: List<NotePointInput>? = null
        var hasUnclosed = false

        for ((block, tag) in protocolBlocks) {
            if (block.openStart > cursor) addMarkdown(segments, text.substring(cursor, block.openStart))
            val end = block.closeEnd ?: text.length
            val raw = text.substring(block.openStart, end)
            if (!block.closed) {
                hasUnclosed = true
                segments += MessageSegment.InvalidBlock(tag.wire, raw)
                cursor = text.length
                break
            }
            val content = text.substring(block.contentStart, block.contentEnd)
            val segment: MessageSegment = when (tag) {
                ProtocolTag.PLAN -> {
                    val parsed = PlanParser.parse(content)
                    if (parsed != null) {
                        lastPlan = parsed
                        MessageSegment.PlanNotice(parsed)
                    } else {
                        MessageSegment.InvalidBlock(tag.wire, raw)
                    }
                }

                ProtocolTag.QUESTION -> {
                    val parsed = QuestionParser.parse(content)
                    if (parsed != null) {
                        questions += parsed
                        MessageSegment.QuestionCard(parsed)
                    } else {
                        MessageSegment.InvalidBlock(tag.wire, raw)
                    }
                }

                ProtocolTag.NOTES -> {
                    val parsed = NotesParser.parse(content)
                    if (parsed != null) {
                        lastNotes = parsed
                        MessageSegment.NotesNotice(parsed)
                    } else {
                        MessageSegment.InvalidBlock(tag.wire, raw)
                    }
                }
            }
            segments += segment
            cursor = end
        }
        if (cursor < text.length) addMarkdown(segments, text.substring(cursor))

        return ParsedMessage(
            segments = segments,
            plan = lastPlan,
            questions = questions,
            notePoints = lastNotes,
            hasUnclosedProtocolBlock = hasUnclosed,
        )
    }

    // -----------------------------------------------------------------------
    // STREAMING / INTERRUPTED
    // -----------------------------------------------------------------------

    private fun parseInProgress(
        text: String,
        blocks: List<FenceBlock>,
        protocolBlocks: List<Pair<FenceBlock, ProtocolTag>>,
        mode: ParseMode,
    ): ParsedMessage {
        val pendingLabel = if (mode == ParseMode.STREAMING) "正在整理…" else "未完成的结构化内容已隐藏"
        val segments = mutableListOf<MessageSegment>()
        var cursor = 0

        for ((block, _) in protocolBlocks) {
            if (block.openStart > cursor) addMarkdown(segments, text.substring(cursor, block.openStart))
            // 连续的多个协议块只显示一个占位，避免刷屏。
            if (segments.lastOrNull() !is MessageSegment.PendingBlock) {
                segments += MessageSegment.PendingBlock(pendingLabel)
            }
            if (!block.closed) {
                cursor = text.length
                break
            }
            cursor = block.closeEnd ?: text.length
        }

        if (cursor < text.length) {
            val tailEnd = trailingOpenerStart(text, cursor, blocks) ?: text.length
            if (tailEnd > cursor) addMarkdown(segments, text.substring(cursor, tailEnd))
            if (tailEnd < text.length) {
                if (segments.lastOrNull() !is MessageSegment.PendingBlock) {
                    segments += MessageSegment.PendingBlock(pendingLabel)
                }
            }
        }

        return ParsedMessage(segments = segments)
    }

    // -----------------------------------------------------------------------
    // 围栏扫描
    // -----------------------------------------------------------------------

    private fun addMarkdown(segments: MutableList<MessageSegment>, chunk: String) {
        val trimmed = chunk.trim('\n', '\r')
        if (trimmed.isBlank()) return
        segments += MessageSegment.Markdown(trimmed)
    }

    private fun normalizeNewlines(content: String): String =
        content.replace("\r\n", "\n").replace('\r', '\n')

    private data class Line(val start: Int, val end: Int, val next: Int)

    private data class FenceOpen(val char: Char, val length: Int, val info: String)

    internal data class FenceBlock(
        val openStart: Int,
        val contentStart: Int,
        val contentEnd: Int,
        val closeStart: Int?,
        val closeEnd: Int?,
        val info: String,
        val char: Char,
        val length: Int,
    ) {
        val closed: Boolean get() = closeEnd != null
    }

    private val OPENER = Regex("^ {0,3}(`{3,}|~{3,})(.*)$")
    private val TRAILING_OPENER = Regex("^ {0,3}(`{1,}|~{1,})(.*)$")

    private fun linesOf(text: String): List<Line> {
        val lines = ArrayList<Line>()
        var start = 0
        while (start < text.length) {
            val newline = text.indexOf('\n', start)
            if (newline < 0) {
                lines += Line(start, text.length, text.length)
                break
            }
            lines += Line(start, newline, newline + 1)
            start = newline + 1
        }
        return lines
    }

    private fun parseOpener(line: String): FenceOpen? {
        val match = OPENER.matchEntire(line) ?: return null
        val fence = match.groupValues[1]
        val info = match.groupValues[2].trim()
        if (fence[0] == '`' && info.contains('`')) return null
        return FenceOpen(fence[0], fence.length, info)
    }

    private fun isCloser(line: String, open: FenceOpen): Boolean {
        var spaces = 0
        while (spaces < line.length && line[spaces] == ' ') spaces++
        if (spaces > 3) return false
        var pos = spaces
        var count = 0
        while (pos < line.length && line[pos] == open.char) {
            pos++
            count++
        }
        if (count < open.length) return false
        return line.substring(pos).isBlank()
    }

    private fun scanFences(text: String): List<FenceBlock> {
        val lines = linesOf(text)
        val result = mutableListOf<FenceBlock>()
        var i = 0
        while (i < lines.size) {
            val open = parseOpener(text.substring(lines[i].start, lines[i].end))
            if (open == null) {
                i++
                continue
            }
            var j = i + 1
            while (j < lines.size && !isCloser(text.substring(lines[j].start, lines[j].end), open)) j++
            val closed = j < lines.size
            val contentStart = lines[i].next
            val contentEnd = if (closed) lines[j].start else text.length
            result += FenceBlock(
                openStart = lines[i].start,
                contentStart = contentStart,
                contentEnd = contentEnd,
                closeStart = if (closed) lines[j].start else null,
                closeEnd = if (closed) lines[j].next else null,
                info = open.info,
                char = open.char,
                length = open.length,
            )
            i = if (closed) j + 1 else lines.size
        }
        return result
    }

    /**
     * 流式末尾可能正在输入一个 lh-* 围栏开头（如 "```lh-q"、"``"）。
     * 返回应被隐藏的尾部行起始下标；不是协议开头或属于普通代码块时返回 null。
     */
    private fun trailingOpenerStart(text: String, from: Int, blocks: List<FenceBlock>): Int? {
        if (text.isEmpty() || text.endsWith("\n")) return null
        val last = blocks.lastOrNull()
        val lineStart = text.lastIndexOf('\n').let { if (it < 0) 0 else it + 1 }
        // 处于未闭合的普通代码围栏内部：尾部内容都是代码，不做协议猜测。
        // 若未闭合的“普通围栏”开场行本身就是最后一行（例如 "```"、"```lh-q"），则它仍可能是
        // 正在输入的 lh-* 协议围栏开头，继续按前缀判断。
        if (last != null && !last.closed && ProtocolTag.fromInfo(last.info) == null && last.openStart < lineStart) {
            return null
        }
        if (lineStart < from || lineStart >= text.length) return null
        // 该行是某个已闭合围栏的结束行 → 正常显示。
        if (blocks.any { it.closed && it.closeStart == lineStart }) return null
        val line = text.substring(lineStart)
        val match = TRAILING_OPENER.matchEntire(line) ?: return null
        val fence = match.groupValues[1]
        val info = match.groupValues[2]
        if (fence[0] == '`' && info.contains('`')) return null
        val token = info.trim().substringBefore(' ').substringBefore('\t')
        return if (ProtocolTag.isPrefixOfAny(token)) lineStart else null
    }
}
