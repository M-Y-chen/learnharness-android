package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.NotePoint

/** 会话标题生成（自动、可读、截断）。 */
object Titles {
    const val MAX_TITLE_LENGTH = 28

    fun forLearning(goal: String): String {
        val title = shorten(collapse(goal), MAX_TITLE_LENGTH)
        return title.ifEmpty { "学习会话" }
    }

    fun forPractice(topic: String, selectedNotes: List<NotePoint>): String {
        val topicText = collapse(topic)
        if (topicText.isNotEmpty()) return shorten(topicText, MAX_TITLE_LENGTH)
        val firstNoteTitle = collapse(selectedNotes.firstOrNull()?.title.orEmpty())
        val base = if (firstNoteTitle.isNotEmpty()) {
            "要点练习：$firstNoteTitle"
        } else {
            "要点练习"
        }
        return shorten(base, MAX_TITLE_LENGTH)
    }

    fun collapse(text: String): String = text.trim().replace(Regex("\\s+"), " ")

    fun shorten(text: String, maxLength: Int = MAX_TITLE_LENGTH): String {
        if (maxLength <= 0) return ""
        if (text.length <= maxLength) return text
        return text.take(maxLength - 1).trimEnd() + "…"
    }
}
