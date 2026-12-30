package com.mychen.learnharness.domain.discover

import com.mychen.learnharness.review.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 发现页本机推荐：标签匹配、难度偏好、分类多样性、稳定性。
 * 使用显式卡片夹具，测试不依赖内置内容库的具体文案。
 */
class DiscoverRecommenderTest {

    private fun card(
        id: String,
        category: DiscoverCategory,
        level: DiscoverLevel = DiscoverLevel.BASIC,
        tags: List<String> = listOf("学习"),
        art: DiscoverArt = DiscoverArt.LOGIC,
    ) = DiscoverCard(
        id = id,
        title = "标题 $id",
        summary = "一句话导语",
        body = "正文",
        category = category,
        level = level,
        tags = tags,
        art = art,
    )

    private val fixture = listOf(
        card("math-bayes", DiscoverCategory.MATH, DiscoverLevel.ADVANCED, listOf("概率", "贝叶斯", "条件概率"), DiscoverArt.PROBABILITY),
        card("math-triangle", DiscoverCategory.MATH, DiscoverLevel.BASIC, listOf("几何", "勾股", "三角形"), DiscoverArt.TRIANGLE),
        card("physics-force", DiscoverCategory.PHYSICS, DiscoverLevel.BASIC, listOf("力", "惯性", "运动"), DiscoverArt.FORCE),
        card("physics-wave", DiscoverCategory.PHYSICS, DiscoverLevel.ADVANCED, listOf("波", "频率", "波长"), DiscoverArt.WAVE),
        card("bio-leaf", DiscoverCategory.BIOLOGY, DiscoverLevel.BASIC, listOf("植物", "光合作用", "叶绿体"), DiscoverArt.LEAF),
        card("chem-flask", DiscoverCategory.CHEMISTRY, DiscoverLevel.BASIC, listOf("酸", "碱", "中和"), DiscoverArt.FLASK),
        card("econ-balance", DiscoverCategory.ECONOMICS, DiscoverLevel.BASIC, listOf("成本", "选择", "取舍"), DiscoverArt.BALANCE),
        card("learning-memory", DiscoverCategory.LEARNING, DiscoverLevel.ADVANCED, listOf("记忆", "遗忘", "复习"), DiscoverArt.MEMORY),
    )

    @Test
    fun `empty history keeps all cards and opens with one card from four different categories`() {
        val result = DiscoverRecommender.rank(fixture, DiscoverContext())

        assertEquals(fixture.size, result.size)
        assertEquals(fixture.map { it.id }.toSet(), result.map { it.id }.toSet())
        // 首屏 4 张来自四个不同分类（分类轮播，不把同一类堆在一起）
        assertEquals(4, result.take(4).map { it.category }.toSet().size)
        // 稳定：重复调用同一顺序
        assertEquals(result.map { it.id }, DiscoverRecommender.rank(fixture, DiscoverContext()).map { it.id })
    }

    @Test
    fun `learning history boosts matching cards`() {
        val context = DiscoverContext(
            difficulty = Difficulty.ADAPTIVE,
            learningText = listOf("我想理解贝叶斯定理", "概率和条件概率"),
        )

        val result = DiscoverRecommender.rank(fixture, context)

        assertEquals("最近学习贝叶斯时，相关卡片应排在第一位", "math-bayes", result.first().id)
        assertTrue("所有卡片仍保留", result.map { it.id }.toSet() == fixture.map { it.id }.toSet())
    }

    @Test
    fun `basic difficulty prefers basic cards and challenge prefers advanced`() {
        val basic = DiscoverRecommender.rank(
            fixture,
            DiscoverContext(difficulty = Difficulty.BASIC),
        )
        val basicFirstPage = basic.take(4)
        assertTrue("基础难度首屏应全是基础卡", basicFirstPage.all { it.level == DiscoverLevel.BASIC })

        val challenge = DiscoverRecommender.rank(
            fixture,
            DiscoverContext(difficulty = Difficulty.CHALLENGE),
        )
        val advancedFirstPage = challenge.take(4)
        assertFalse("挑战难度首屏不应全是基础卡", advancedFirstPage.all { it.level == DiscoverLevel.BASIC })
        assertTrue("挑战难度应优先把进阶卡放进首屏", advancedFirstPage.any { it.level == DiscoverLevel.ADVANCED })
    }

    @Test
    fun `no more than two consecutive cards share a category when possible`() {
        // 8 个分类、每类 2 张；分类轮播应避免连续三张同类。
        val cards = DiscoverCategory.entries.flatMap { category ->
            (1..2).map { n ->
                card("${category.id}-$n", category, tags = listOf("无关"))
            }
        }
        val result = DiscoverRecommender.rank(cards, DiscoverContext())
        for (i in 2 until result.size) {
            val three = result.subList(i - 2, i + 1).map { it.category }
            assertFalse("不应出现连续三张同分类：$three", three.distinct().size == 1)
        }
        assertEquals(cards.size, result.size)
    }

    @Test
    fun `empty cards returns empty list`() {
        assertTrue(DiscoverRecommender.rank(emptyList(), DiscoverContext()).isEmpty())
    }
}
