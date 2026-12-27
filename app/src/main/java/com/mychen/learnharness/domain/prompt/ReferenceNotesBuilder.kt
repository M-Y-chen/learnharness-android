package com.mychen.learnharness.domain.prompt

import com.mychen.learnharness.data.model.NotePoint

/**
 * 把参考知识要点格式化为 system prompt 的上下文文本，并施加条数与字符预算：
 * 最多 30 条、正文最多 4000 字符（超出时截断最后一条并加省略号）。
 */
object ReferenceNotesBuilder {
    const val MAX_NOTES = 30
    const val MAX_CHARS = 4_000
    private const val MIN_NOTE_CHARS = 40

    /** 返回正文（不含标题），长度 ≤ maxChars，条目数 ≤ maxCount。 */
    fun build(
        notes: List<NotePoint>,
        maxCount: Int = MAX_NOTES,
        maxChars: Int = MAX_CHARS,
    ): String {
        if (notes.isEmpty() || maxCount <= 0 || maxChars <= 0) return ""
        val builder = StringBuilder()
        var included = 0
        for (note in notes) {
            if (included >= maxCount) break
            val index = included + 1
            val header = "[$index] 《${oneLine(note.title)}》（来源：${oneLine(note.sessionTitle)}）\n"
            val separator = if (included == 0) "" else "\n\n"
            val remaining = maxChars - builder.length - separator.length - header.length
            if (remaining < MIN_NOTE_CHARS) break
            val content = note.content.trim().ifEmpty { "（无内容）" }
            val body = if (content.length <= remaining) {
                content
            } else {
                content.take(remaining - 1).trimEnd() + "…"
            }
            builder.append(separator).append(header).append(body)
            included++
        }
        return builder.toString()
    }

    private fun oneLine(text: String): String = text.trim().replace(Regex("\\s+"), " ")
}
