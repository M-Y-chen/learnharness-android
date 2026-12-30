package com.mychen.learnharness.domain.discover

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscoverShareTest {

    private val card = DiscoverCard(
        id = "math-bayes",
        title = "贝叶斯定理",
        summary = "用新证据更新原来的判断。",
        body = "先验概率给出初始判断，新证据通过似然修正它，得到后验概率。\n\n它提醒我们：证据越可靠，越应该改变看法。",
        category = DiscoverCategory.MATH,
        level = DiscoverLevel.ADVANCED,
        tags = listOf("概率", "贝叶斯"),
        art = DiscoverArt.PROBABILITY,
    )

    @Test
    fun `share text carries title summary body and attribution`() {
        val text = DiscoverShare.text(card)

        assertTrue(text.contains("【发现】贝叶斯定理"))
        assertTrue(text.contains("用新证据更新原来的判断。"))
        assertTrue(text.contains("先验概率给出初始判断"))
        assertTrue(text.contains("——来自理阶 App「发现」"))
        assertFalse("不应泄漏任何本机路径或 id", text.contains("F:\\") || text.contains("math-bayes"))
    }

    @Test
    fun `subject is short and bounded`() {
        assertEquals("理阶 · 发现：贝叶斯定理", DiscoverShare.subject(card))
    }
}
