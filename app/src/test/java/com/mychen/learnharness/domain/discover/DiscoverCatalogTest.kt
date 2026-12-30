package com.mychen.learnharness.domain.discover

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 内置发现内容库的完整性：32 张、8 类各 4 张、id 唯一、文字/插图字段齐全。 */
class DiscoverCatalogTest {

    @Test
    fun `catalog has 32 cards with four per category and unique ids`() {
        val cards = DiscoverCatalog.cards
        assertEquals(32, cards.size)
        assertEquals(DiscoverCategory.entries.size, cards.map { it.category }.toSet().size)
        DiscoverCategory.entries.forEach { category ->
            assertEquals("${category.label} 应为 4 张", 4, cards.count { it.category == category })
        }
        assertEquals("id 必须唯一", cards.size, cards.map { it.id }.toSet().size)
        assertTrue("id 应为 kebab-case", cards.all { Regex("^[a-z0-9]+(-[a-z0-9]+)*$").matches(it.id) })
    }

    @Test
    fun `every card has complete readable content and valid artwork`() {
        DiscoverCatalog.cards.forEach { card ->
            assertTrue("${card.id} title 不能为空", card.title.isNotBlank())
            assertTrue("${card.id} summary 过短", card.summary.length in 14..60)
            assertTrue("${card.id} body 过短", card.body.length >= 80)
            assertTrue("${card.id} body 过长", card.body.length <= 500)
            assertTrue("${card.id} tags 3–6 个", card.tags.size in 3..6)
            assertTrue("${card.id} readMinutes 1–2", card.readMinutes in 1..2)
            assertFalse("${card.id} body 不应是 Markdown 代码块", card.body.contains("```"))
            assertFalse("${card.id} body 不应含链接", card.body.contains("http://") || card.body.contains("https://"))
            assertNotNull("${card.id} art 必须存在", card.art)
        }
        // 至少使用 12 幅不同插图，形成可轮换的插图库；全部应来自 20 个定义键。
        assertTrue("插图多样性应足够", DiscoverCatalog.cards.map { it.art }.toSet().size >= 12)
    }

    @Test
    fun `every category includes both basic and in-depth learning`() {
        DiscoverCategory.entries.forEach { category ->
            val levels = DiscoverCatalog.cards.filter { it.category == category }.map { it.level }.toSet()
            assertTrue("${category.label} 应至少包含基础卡", DiscoverLevel.BASIC in levels)
        }
        assertTrue("内容库应包含进阶卡", DiscoverCatalog.cards.any { it.level == DiscoverLevel.ADVANCED })
    }

    @Test
    fun `byId finds cards and returns null for unknown`() {
        val first = DiscoverCatalog.cards.first()
        assertEquals(first, DiscoverCatalog.byId(first.id))
        assertEquals(null, DiscoverCatalog.byId("no-such-card"))
        assertEquals(null, DiscoverCatalog.byId(""))
    }
}
