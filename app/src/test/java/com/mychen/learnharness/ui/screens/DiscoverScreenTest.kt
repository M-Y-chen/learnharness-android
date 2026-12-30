package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverBasis
import com.mychen.learnharness.domain.discover.DiscoverBasisPoint
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.discover.DiscoverRecommender
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

/** 发现页：一屏 2×2 四张卡、收藏筛选、详情、学习与分享回调。 */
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
    private val shared = mutableListOf<DiscoverCard>()
    private var menuClicks = 0
    private val aiDirections = mutableListOf<String?>()
    private val deletedAi = mutableListOf<String>()
    private val learned = mutableListOf<DiscoverCard>()
    private var autoGenerateCalls = 0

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

    private fun aiCard(
        id: String,
        title: String = "AI 知识卡-$id",
        category: DiscoverCategory = DiscoverCategory.MATH,
        basis: DiscoverBasis? = null,
    ) = DiscoverCard(
        id = id,
        title = title,
        summary = "AI 根据云图生成的导语，用来说明这张卡的主题。",
        body = "AI 生成的正文第一段，用来验证详情展示。\n\n第二段正文，带 AI 标记与免责声明。",
        category = category,
        level = DiscoverLevel.BASIC,
        tags = listOf("云图", "AI 推荐"),
        art = DiscoverArt.PROBABILITY,
        readMinutes = 1,
        isAi = true,
        basis = basis,
    )

    private fun setDiscover(
        cards: List<DiscoverCard> = fixture,
        aiCards: List<DiscoverCard> = emptyList(),
        favoriteIds: Set<String> = emptySet(),
        aiLoading: Boolean = false,
        aiError: String? = null,
        aiAvailable: Boolean = true,
        autoReady: Boolean = true,
        notes: List<NotePoint> = emptyList(),
        preferBasic: Boolean = false,
    ) {
        favorites.clear()
        shared.clear()
        aiDirections.clear()
        deletedAi.clear()
        learned.clear()
        autoGenerateCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                DiscoverScreen(
                    cards = cards,
                    aiCards = aiCards,
                    favoriteIds = favoriteIds,
                    aiLoading = aiLoading,
                    aiError = aiError,
                    aiAvailable = aiAvailable,
                    autoReady = autoReady,
                    notes = notes,
                    preferBasic = preferBasic,
                    onToggleFavorite = { favorites += it },
                    onShareCard = { shared += it },
                    onLearnCard = { learned += it },
                    onGenerateAi = { aiDirections += it },
                    onDeleteAiCard = { deletedAi += it },
                    onAutoGenerate = { autoGenerateCalls += 1 },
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

        composeRule.onNodeWithTag("discover_open_menu").assertExists()
        composeRule.onNodeWithText("每天一点，把基础打牢").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_filter_ai").assertExists()
        composeRule.onNodeWithTag("discover_filter_basic").assertExists()
        composeRule.onNodeWithTag("discover_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }
        composeRule.runOnIdle { assertEquals(1, autoGenerateCalls) }
    }

    @Test
    fun `free tier defaults to basic cards and generates ai only after opening ai tab`() {
        setDiscover(preferBasic = true)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_filter_basic").assertIsSelected()
        composeRule.runOnIdle { assertEquals("免费默认不应自动生成", 0, autoGenerateCalls) }

        composeRule.onNodeWithTag("discover_filter_ai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        composeRule.runOnIdle { assertEquals("进入 AI 推荐后才生成一次", 1, autoGenerateCalls) }
    }

    @Test
    fun `card opens detail and favorite and share callbacks fire`() {
        val firstId = DiscoverRecommender.rank(fixture).first().id
        setDiscover()
        val first = fixture.first { it.id == firstId }
        composeRule.onNodeWithTag("discover_card_$firstId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_detail").assertExists()
        // 详情弹窗与底层卡片同处语义树，标题会同时出现两份；这里断言“详情弹窗内包含该标题”。
        composeRule.onNode(hasTestTag("discover_detail") and hasAnyDescendant(hasText("标题-$firstId")))
            .assertExists()
        composeRule.onNodeWithText("这是正文内容。", substring = true).assertExists()
        composeRule.onNodeWithText("分享卡片").assertExists()
        composeRule.onNodeWithTag("discover_detail_publish").assertDoesNotExist()

        composeRule.onNodeWithTag("discover_detail_favorite").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(listOf(firstId), favorites) }

        composeRule.onNodeWithTag("discover_detail_share").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(listOf(first), shared) }

        composeRule.onNodeWithTag("discover_detail_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `card detail shows current system basis and learn callback starts without retyping`() {
        val firstId = DiscoverRecommender.rank(fixture).first().id
        val note = NotePoint(
            id = "n1",
            sessionId = "s1",
            sessionTitle = "贝叶斯学习",
            sessionCreatedAt = 1L,
            title = "贝叶斯公式",
            content = "用先验概率和似然更新后验概率。",
            createdAt = 1L,
            updatedAt = 1L,
        )
        setDiscover(notes = listOf(note))
        composeRule.onNodeWithTag("discover_card_$firstId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_detail_basis").performScrollTo().assertExists()
        composeRule.onNodeWithText("系统记录 · 当前").assertExists()
        composeRule.onNodeWithText("未开始（1）").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()
        composeRule.onNodeWithText("出题难度：自适应").assertExists()

        composeRule.onNodeWithTag("discover_detail_learn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf(firstId), learned.map { it.id }) }
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `ai card detail shows recorded generation basis and learn callback`() {
        val basis = DiscoverBasis(
            mastered = listOf(DiscoverBasisPoint("贝叶斯公式", 8.3)),
            learning = listOf(DiscoverBasisPoint("条件概率的定义", 2.3)),
            notStarted = listOf(DiscoverBasisPoint("常见误区")),
            difficulty = Difficulty.CHALLENGE,
            direction = "概率在医疗检测中的应用",
            recordedAtMs = 123L,
        )
        val ai = aiCard("ai-1", "AI 概率卡", basis = basis)
        setDiscover(aiCards = listOf(ai))
        composeRule.onNodeWithTag("discover_card_ai-1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_detail_basis").performScrollTo().assertExists()
        composeRule.onNodeWithText("系统记录 · 生成时").assertExists()
        composeRule.onNodeWithText("已掌握（1）").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()
        composeRule.onNodeWithText("学习中（1）").assertExists()
        composeRule.onNodeWithText("条件概率的定义（2.3 天）").assertExists()
        composeRule.onNodeWithText("未开始（1）").assertExists()
        composeRule.onNodeWithText("出题难度：挑战").assertExists()
        composeRule.onNodeWithText("生成时的探索方向：概率在医疗检测中的应用").assertExists()

        composeRule.onNodeWithTag("discover_detail_learn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf("ai-1"), learned.map { it.id }) }
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `ai card without recorded basis falls back to current record`() {
        setDiscover(aiCards = listOf(aiCard("ai-1")))
        composeRule.onNodeWithTag("discover_card_ai-1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("系统记录 · 当前（生成时未记录）").assertExists()
        composeRule.onNodeWithText("系统暂无学习记录，将从基础入门开始。").assertExists()
        composeRule.onNodeWithTag("discover_detail_learn").performScrollTo().assertExists()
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
        composeRule.onNodeWithTag("discover_empty_ai").performClick()
        composeRule.waitForIdle()
        // 返回推荐后显示的是推荐排序第一页的卡片，不保证固定为某一张。
        val firstId = DiscoverRecommender.rank(fixture).first().id
        composeRule.onNodeWithTag("discover_card_$firstId").assertExists()
    }

    @Test
    fun `publish filter and publish action are removed`() {
        setDiscover()
        composeRule.onNodeWithTag("discover_filter_published").assertDoesNotExist()
        composeRule.onNodeWithText("发布", substring = true).assertDoesNotExist()
        val firstId = DiscoverRecommender.rank(fixture).first().id
        composeRule.onNodeWithTag("discover_card_$firstId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_publish").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_detail_share").performScrollTo().assertExists()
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

    @Test
    fun `ai recommendation is default and basic filter keeps built-in cards`() {
        val ai = listOf(aiCard("ai-1", "AI 卡一"), aiCard("ai-2", "AI 卡二"))
        val firstBuiltIn = DiscoverRecommender.rank(fixture).first().id
        setDiscover(aiCards = ai)

        composeRule.onNodeWithTag("discover_card_ai-1").assertExists()
        composeRule.onNodeWithTag("discover_card_ai-2").assertExists()
        composeRule.onNodeWithTag("discover_ai_badge_ai-1", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("discover_ai_badge_ai-2", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("AI 根据云图生成 · 2 张 · 左右滑动看更多").assertExists()
        // 不足 4 张的整数页用内置推荐卡补位；内置卡没有 AI 标记。
        composeRule.onNodeWithTag("discover_card_$firstBuiltIn").assertExists()
        composeRule.onNodeWithTag("discover_ai_badge_$firstBuiltIn", useUnmergedTree = true).assertDoesNotExist()

        composeRule.onNodeWithTag("discover_ai_refresh").performClick()
        composeRule.runOnIdle { assertEquals(listOf<String?>(null), aiDirections) }

        composeRule.onNodeWithTag("discover_filter_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("内置基础卡 8 张 · 按当前难度与最近学习排序").assertExists()
        composeRule.onNodeWithTag("discover_card_ai-1").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_ai-2").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_$firstBuiltIn").assertExists()
    }

    @Test
    fun `ai direction dialog forwards the typed direction`() {
        setDiscover(aiCards = listOf(aiCard("ai-1")))
        composeRule.onNodeWithTag("discover_ai_direction").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_ai_dialog").assertExists()
        composeRule.onNodeWithTag("discover_ai_direction_input").performTextInput("概率应用")
        composeRule.onNodeWithTag("discover_ai_generate").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(listOf<String?>("概率应用"), aiDirections) }
        composeRule.onNodeWithTag("discover_ai_dialog").assertDoesNotExist()
    }

    @Test
    fun `ai loading shows progress and disables refresh while fallback cards remain`() {
        setDiscover(aiCards = emptyList(), aiLoading = true)
        composeRule.onNodeWithText("AI 正在根据你的云图生成… 可先看基础卡").assertExists()
        composeRule.onNodeWithTag("discover_ai_refresh").assertIsNotEnabled()
        // 生成中仍可浏览内置卡。
        composeRule.onNodeWithTag("discover_card_${DiscoverRecommender.rank(fixture).first().id}").assertExists()
        composeRule.onNodeWithTag("discover_filter_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_${DiscoverRecommender.rank(fixture).first().id}").assertExists()
    }

    @Test
    fun `ai failure keeps fallback cards and shows the error in the dialog`() {
        setDiscover(aiCards = emptyList(), aiError = "网络连接失败")
        composeRule.onNodeWithText("AI 生成失败：网络连接失败 · 当前展示基础卡").assertExists()
        composeRule.onNodeWithTag("discover_ai_direction").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_dialog_error").assertExists()
        composeRule.onNodeWithText("上次失败：网络连接失败").assertExists()
        composeRule.onNodeWithTag("discover_ai_dialog_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_dialog").assertDoesNotExist()
    }

    @Test
    fun `unconfigured ai explains requirement and disables generation`() {
        setDiscover(aiCards = emptyList(), aiAvailable = false)
        composeRule.onNodeWithText("配置老师后，AI 会根据你的云图生成发现卡 · 当前展示基础卡").assertExists()
        composeRule.onNodeWithTag("discover_ai_refresh").assertIsNotEnabled()
        composeRule.onNodeWithTag("discover_ai_direction").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_dialog_unavailable").assertExists()
        composeRule.onNodeWithTag("discover_ai_generate").assertIsNotEnabled()
        composeRule.onNodeWithTag("discover_ai_dialog_cancel").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `ai card detail shows ai badge disclaimer and delete callback`() {
        setDiscover(aiCards = listOf(aiCard("ai-1", "AI 概率卡")))
        composeRule.onNodeWithTag("discover_card_ai-1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_detail_ai_badge").assertExists()
        composeRule.onNodeWithTag("discover_detail_ai_note").assertExists()
        composeRule.onNodeWithText("AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。").assertExists()
        composeRule.onNodeWithTag("discover_detail_delete_ai").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(listOf("ai-1"), deletedAi) }
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `ai card can be favorited and shows in favorites filter`() {
        setDiscover(aiCards = listOf(aiCard("ai-1")), favoriteIds = setOf("ai-1"))
        composeRule.onNodeWithTag("discover_filter_favorites").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_ai-1").assertExists()
        composeRule.onNodeWithTag("discover_ai_badge_ai-1", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("discover_filter_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_ai-1").assertDoesNotExist()
    }

    @Test
    fun `auto generation is not requested before data is ready`() {
        setDiscover(autoReady = false)
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(0, autoGenerateCalls) }
    }
}
