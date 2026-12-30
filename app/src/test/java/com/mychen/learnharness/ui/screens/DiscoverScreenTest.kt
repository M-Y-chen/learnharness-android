package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.discover.DiscoverRecommender
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

/** 发现页：一屏 2×2 四张卡、收藏/发布筛选、详情与回调。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class DiscoverScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val fixture = listOf(
        card("math-bayes", DiscoverCategory.MATH, DiscoverLevel.ADVANCED, DiscoverArt.PROBABILITY, listOf("概率", "贝叶斯")),
        card("math-triangle", DiscoverCategory.MATH, DiscoverLevel.BASIC, DiscoverArt.TRIANGLE, listOf("几何", "勾股")),
        card("physics-force", DiscoverCategory.PHYSICS, DiscoverLevel.BASIC, DiscoverArt.FORCE, listOf("力", "惯性")),
        card("physics-wave", DiscoverCategory.PHYSICS, DiscoverLevel.BASIC, DiscoverArt.WAVE, listOf("波", "频率")),
        card("bio-leaf", DiscoverCategory.BIOLOGY, DiscoverLevel.BASIC, DiscoverArt.LEAF, listOf("植物", "光合")),
        card("chem-flask", DiscoverCategory.CHEMISTRY, DiscoverLevel.BASIC, DiscoverArt.FLASK, listOf("酸", "碱")),
        card("econ-balance", DiscoverCategory.ECONOMICS, DiscoverLevel.BASIC, DiscoverArt.BALANCE, listOf("成本", "选择")),
        card("learn-memory", DiscoverCategory.LEARNING, DiscoverLevel.BASIC, DiscoverArt.MEMORY, listOf("记忆", "复习")),
    )

    private val favorites = mutableListOf<String>()
    private val published = mutableListOf<DiscoverCard>()
    private var menuClicks = 0

    private fun card(
        id: String,
        category: DiscoverCategory,
        level: DiscoverLevel,
        art: DiscoverArt,
        tags: List<String>,
    ) = DiscoverCard(
        id = id,
        title = "标题-$id",
        summary = "这是摘要文字，用来说明这张卡的主题。",
        body = "这是正文内容。\n\n第二段正文，用来验证详情展示。",
        category = category,
        level = level,
        tags = tags,
        art = art,
    )

    private fun setDiscover(
        cards: List<DiscoverCard> = fixture,
        favoriteIds: Set<String> = emptySet(),
        publishedIds: Set<String> = emptySet(),
    ) {
        favorites.clear()
        published.clear()
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                DiscoverScreen(
                    cards = cards,
                    favoriteIds = favoriteIds,
                    publishedIds = publishedIds,
                    onToggleFavorite = { favorites += it },
                    onPublish = { published += it },
                    onOpenMenu = { menuClicks++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `first page lays out exactly four cards in a two by two grid`() {
        setDiscover()

        val expected = DiscoverRecommender.rank(fixture).take(4).map { it.id }
        assertEquals(4, expected.size)
        val bounds = expected.map { composeRule.onNodeWithTag("discover_card_$it").getUnclippedBoundsInRoot() }
        val root = composeRule.onRoot().getUnclippedBoundsInRoot()

        // 第一行两张、第二行两张；左右两列对齐。
        assertTrue("第一行两张应顶部对齐", abs(bounds[0].top.value - bounds[1].top.value) <= 2f)
        assertTrue("第二行两张应顶部对齐", abs(bounds[2].top.value - bounds[3].top.value) <= 2f)
        assertTrue("第一行应在第二行上方", bounds[0].top.value < bounds[2].top.value)
        assertTrue("左列应左对齐", abs(bounds[0].left.value - bounds[2].left.value) <= 2f)
        assertTrue("右列应左对齐", abs(bounds[1].left.value - bounds[3].left.value) <= 2f)
        assertTrue("第一列在左侧", bounds[0].left.value < bounds[1].left.value)
        assertTrue("卡片应完整落在页面内", bounds[3].bottom.value <= root.bottom.value + 1f)

        composeRule.onNodeWithText("发现").assertExists()
        composeRule.onNodeWithTag("discover_filter_recommend").assertExists()
        composeRule.onNodeWithTag("discover_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }
    }

    @Test
    fun `card opens detail and favorite and publish callbacks fire`() {
        val firstId = DiscoverRecommender.rank(fixture).first().id
        setDiscover(publishedIds = setOf(firstId))
        val first = fixture.first { it.id == firstId }
        composeRule.onNodeWithTag("discover_card_$firstId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_detail").assertExists()
        // 详情弹窗与底层卡片同处语义树，标题会同时出现两份；这里断言“详情弹窗内包含该标题”。
        composeRule.onNode(hasTestTag("discover_detail") and hasAnyDescendant(hasText("标题-$firstId")))
            .assertExists()
        composeRule.onNodeWithText("这是正文内容。", substring = true).assertExists()
        composeRule.onNodeWithText("已发布 · 再分享").assertExists()

        composeRule.onNodeWithTag("discover_detail_favorite").performClick()
        composeRule.runOnIdle { assertEquals(listOf(firstId), favorites) }

        composeRule.onNodeWithTag("discover_detail_publish").performClick()
        composeRule.runOnIdle { assertEquals(listOf(first), published) }

        composeRule.onNodeWithTag("discover_detail_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `favorite toggle on card does not open detail`() {
        setDiscover()
        val firstId = DiscoverRecommender.rank(fixture).first().id
        composeRule.onNodeWithTag("discover_favorite_$firstId").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf(firstId), favorites) }
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `favorites filter shows only favorites and empty state can return to recommendations`() {
        setDiscover(favoriteIds = setOf("math-bayes"))
        composeRule.onNodeWithTag("discover_filter_favorites").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("我收藏的知识卡 · 仅保存在本机").assertExists()
        composeRule.onNodeWithTag("discover_card_math-bayes").assertExists()
        composeRule.onNodeWithTag("discover_card_math-triangle").assertDoesNotExist()
    }

    @Test
    fun `empty favorites shows guidance and returns to recommendation`() {
        setDiscover(favoriteIds = emptySet())
        composeRule.onNodeWithTag("discover_filter_favorites").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("还没有收藏").assertExists()
        composeRule.onNodeWithTag("discover_empty_recommend").performClick()
        composeRule.waitForIdle()
        // 返回推荐后显示的是推荐排序第一页的卡片，不保证固定为某一张。
        val firstId = DiscoverRecommender.rank(fixture).first().id
        composeRule.onNodeWithTag("discover_card_$firstId").assertExists()
    }

    @Test
    fun `published filter shows locally published cards`() {
        setDiscover(publishedIds = setOf("bio-leaf"))
        composeRule.onNodeWithTag("discover_filter_published").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("我发布的知识卡 · 本机记录 + 系统分享").assertExists()
        composeRule.onNodeWithTag("discover_card_bio-leaf").assertExists()
        composeRule.onNodeWithTag("discover_card_math-bayes").assertDoesNotExist()
    }

    @Test
    fun `category filter narrows cards`() {
        setDiscover()
        composeRule.onNodeWithTag("discover_filter_math").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("分类 · 数学").assertExists()
        composeRule.onNodeWithTag("discover_card_math-bayes").assertExists()
        composeRule.onNodeWithTag("discover_card_physics-force").assertDoesNotExist()
    }

    @Test
    fun `swiping left moves to the next page of cards`() {
        setDiscover()
        composeRule.onNodeWithTag("discover_page_indicator").assertExists()
        composeRule.onNodeWithTag("discover_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("2 / 2").assertExists()
    }
}
