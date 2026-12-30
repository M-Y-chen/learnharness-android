package com.mychen.learnharness.domain.discover

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewUiState

/**
 * 发现页的本地推荐：不请求模型、不上传学习数据。
 *
 * 排序依据（按优先级）：
 *  1. 卡片标签与「最近学习内容」的重合度：最近会话的目标/标题、知识要点、复习条目；
 *  2. 当前出题难度偏好：基础偏好「基础」卡，挑战偏好「进阶」卡；
 *  3. 分类多样性：任意连续卡片尽量不重复同一分类，保证一屏 4 张来自不同方向。
 *
 * 没有学习记录的新用户所有卡片同分，输出按分类轮流展开的基础均衡内容。
 */
data class DiscoverContext(
    val difficulty: Difficulty = Difficulty.ADAPTIVE,
    val learningText: List<String> = emptyList(),
)

object DiscoverRecommender {

    fun contextFrom(
        sessions: List<Session>,
        notes: List<NotePoint>,
        review: ReviewUiState,
        difficulty: Difficulty,
    ): DiscoverContext {
        val text = ArrayList<String>()
        sessions.forEach { session ->
            if (session.title.isNotBlank()) text += session.title
            if (session.goal.isNotBlank()) text += session.goal
        }
        notes.forEach { note ->
            if (note.title.isNotBlank()) text += note.title
            if (note.sessionTitle.isNotBlank()) text += note.sessionTitle
            if (note.content.isNotBlank()) text += note.content
        }
        review.items.forEach { item ->
            if (item.title.isNotBlank()) text += item.title
            if (item.content.isNotBlank()) text += item.content
        }
        return DiscoverContext(difficulty = difficulty, learningText = text)
    }

    fun rank(
        cards: List<DiscoverCard> = DiscoverCatalog.cards,
        context: DiscoverContext = DiscoverContext(),
    ): List<DiscoverCard> {
        if (cards.isEmpty()) return emptyList()
        val corpus = context.learningText.joinToString("\n").lowercase()
        val scores = cards.associate { card -> card.id to score(card, corpus, context.difficulty) }

        // 先按匹配/难度得分排序；同分按 id 稳定排序。
        val remaining = cards.sortedWith(
            compareByDescending<DiscoverCard> { scores[it.id] ?: 0.0 }.thenBy { it.id },
        ).toMutableList()

        // 轮流取分类：最多连续两张同分类；新用户无匹配时自然变成分类轮播。
        val result = ArrayList<DiscoverCard>(cards.size)
        while (remaining.isNotEmpty()) {
            val recentCategories = result.takeLast(2).map { it.category }.toSet()
            val index = remaining.indexOfFirst { it.category !in recentCategories }
                .let { if (it >= 0) it else 0 }
            result += remaining.removeAt(index)
        }
        return result
    }

    private fun score(card: DiscoverCard, corpus: String, difficulty: Difficulty): Double {
        var score = 0.0
        if (corpus.isNotEmpty()) {
            card.tags.distinct().forEach { tag ->
                if (tag.isNotBlank() && corpus.contains(tag.lowercase())) {
                    // 长标签更具体，权重略高；同一标签只计一次。
                    score += 2.0 + tag.length * 0.25
                }
            }
        }
        score += when (difficulty) {
            Difficulty.BASIC -> if (card.level == DiscoverLevel.BASIC) 1.0 else -0.5
            Difficulty.STANDARD -> if (card.level == DiscoverLevel.BASIC) 0.25 else 0.0
            Difficulty.CHALLENGE -> if (card.level == DiscoverLevel.ADVANCED) 1.0 else -0.2
            Difficulty.ADAPTIVE -> 0.0
        }
        return score
    }
}
