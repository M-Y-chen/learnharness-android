package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.domain.discover.DiscoverLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * 种子点「标题自动匹配」：精确优先、别名、包含（≥3 字）、最长键优先、规范化与保守不匹配。
 * 纯 JVM 测试。
 */
class SeedTitleMatcherTest {

    private fun point(id: String, title: String, vararg aliases: String) = SeedPoint(
        id = id,
        clusterId = "c",
        cardId = id,
        title = title,
        summary = "简介",
        aliases = aliases.toList(),
        level = DiscoverLevel.BASIC,
    )

    private val points = listOf(
        point("p-bayes", "贝叶斯定理", "贝叶斯公式", "贝叶斯"),
        point("p-cond", "条件概率", "条件概率的定义"),
        point("p-newton", "牛顿第一定律", "惯性定律", "惯性"),
        point("p-network", "计算机网络的分层", "网络分层模型", "TCP/IP 分层"),
    )

    @Test
    fun `exact title and alias match`() {
        assertEquals("p-bayes", SeedTitleMatcher.match("贝叶斯定理", points)?.id)
        assertEquals("p-bayes", SeedTitleMatcher.match("贝叶斯公式", points)?.id)
        assertEquals("p-cond", SeedTitleMatcher.match("条件概率的定义", points)?.id)
    }

    @Test
    fun `note title containing a seed title or alias lights the point`() {
        assertEquals("p-bayes", SeedTitleMatcher.match("贝叶斯公式在医疗检测中的应用", points)?.id)
        assertEquals("p-cond", SeedTitleMatcher.match("我的笔记：条件概率的定义与例题", points)?.id)
        assertEquals("p-newton", SeedTitleMatcher.match("牛顿第一定律与惯性", points)?.id)
    }

    @Test
    fun `normalization ignores spaces punctuation and case`() {
        assertEquals("p-bayes", SeedTitleMatcher.match("  贝叶斯 定理！ ", points)?.id)
        assertEquals("p-cond", SeedTitleMatcher.match("《条件概率的定义》", points)?.id)
        assertEquals("p-network", SeedTitleMatcher.match("tcp/ip 分层", points)?.id)
        assertEquals("p-network", SeedTitleMatcher.match("计算机网络的分层：五层结构", points)?.id)
    }

    @Test
    fun `short keys never match by containment`() {
        // 别名「惯性」仅 2 个字：只做精确匹配，不参与包含匹配（避免「惯性思维」等误点亮）。
        assertEquals("p-newton", SeedTitleMatcher.match("惯性", points)?.id)
        assertNull(SeedTitleMatcher.match("惯性思维与日常决策", points))
    }

    @Test
    fun `longest matching key wins and exact beats contains`() {
        val candidates = listOf(
            point("p-short", "概率", "概率论"),
            point("p-long", "条件概率", "条件概率的定义"),
        )
        // 「条件概率」精确命中 p-long；即使 p-short 的「概率」被包含，也应选更长的键。
        assertEquals("p-long", SeedTitleMatcher.match("条件概率", candidates)?.id)
        assertEquals("p-long", SeedTitleMatcher.match("条件概率的定义", candidates)?.id)
        // 仅含「概率论」：p-short 的别名包含匹配。
        assertEquals("p-short", SeedTitleMatcher.match("概率论入门", candidates)?.id)
    }

    @Test
    fun `unmatched and blank titles return null`() {
        assertNull(SeedTitleMatcher.match("勾股定理", points))
        assertNull(SeedTitleMatcher.match("我的学习方法总结", points))
        assertNull(SeedTitleMatcher.match("", points))
        assertNull(SeedTitleMatcher.match("   ", points))
        assertNull(SeedTitleMatcher.match("贝叶斯定理", emptyList()))
    }
}
