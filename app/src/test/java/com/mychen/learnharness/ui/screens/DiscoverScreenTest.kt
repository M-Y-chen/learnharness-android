package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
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
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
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

/** 发现页（1.9.3 桌面版风格）：单列列表、分段筛选 + 分类弹层、隐藏「⋯」说明、详情与学习/分享。 */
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

    /** 占位学习记录：让旧用例处于「已有学习记录」状态（1.9.4：首次无记录不自动生成）；
     *  文本刻意不命中任何卡片标签，保证本地推荐排序与空上下文一致。 */
    private val recordSession = Session(
        id = "seed-record-session",
        mode = SessionMode.LEARN,
        title = "占位学习记录",
        goal = "占位学习记录",
    )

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
        /** false = 首次使用（无会话/要点/复习条目）；默认 true 保持旧用例语义。 */
        hasRecords: Boolean = true,
        sessions: List<Session> = emptyList(),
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
                    sessions = if (hasRecords && notes.isEmpty() && sessions.isEmpty()) listOf(recordSession) else sessions,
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

    private fun openOverflowAndDirection() {
        composeRule.onNodeWithTag("discover_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_direction").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `discover is a single column list with large rows and no pager`() {
        setDiscover()

        val expected = DiscoverRecommender.rank(fixture).take(3).map { it.id }
        assertEquals(3, expected.size)
        val bounds = expected.map { composeRule.onNodeWithTag("discover_card_$it").getUnclippedBoundsInRoot() }
        val root = composeRule.onRoot().getUnclippedBoundsInRoot()

        // 单列：左对齐、从上到下排列；每行比旧 2×2 网格的卡片更高（有衬线标题 + 摘要 + 元信息）。
        assertTrue("左列应左对齐", kotlin.math.abs(bounds[0].left.value - bounds[1].left.value) <= 2f)
        assertTrue("第一行应在第二行上方", bounds[0].top.value < bounds[1].top.value)
        assertTrue("单列行应横跨内容宽度", bounds[0].right.value - bounds[0].left.value > 300f)
        assertTrue("行高应明显大于旧网格行", bounds[0].bottom.value - bounds[0].top.value >= 100f)
        assertTrue("卡片应完整落在页面内", bounds[2].bottom.value <= root.bottom.value + 1f)

        composeRule.onNodeWithTag("discover_list").assertExists()
        composeRule.onNodeWithTag("discover_pager").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_page_indicator").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_open_menu").assertExists()
        composeRule.onNodeWithText("每天一点，把基础打牢").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_filter_ai").assertExists()
        composeRule.onNodeWithTag("discover_filter_basic").assertExists()
        composeRule.onNodeWithTag("discover_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }
        composeRule.runOnIdle { assertEquals(1, autoGenerateCalls) }
    }

    @Test
    fun `single column list scrolls to the last card`() {
        setDiscover()
        val lastId = DiscoverRecommender.rank(fixture).last().id
        composeRule.onNodeWithTag("discover_list").performScrollToNode(hasTestTag("discover_card_$lastId"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_$lastId").assertExists()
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
        composeRule.onNodeWithTag("discover_detail_publish").assertDoesNotExist()
        // 收藏/分享改为顶栏自绘图标按钮（contentDescription 保留原语义）。
        composeRule.onNodeWithTag("discover_detail_favorite").assertExists()
        composeRule.onNodeWithTag("discover_detail_share").assertExists()

        composeRule.onNodeWithTag("discover_detail_favorite").performClick()
        composeRule.runOnIdle { assertEquals(listOf(firstId), favorites) }

        composeRule.onNodeWithTag("discover_detail_share").performClick()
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

        composeRule.onNodeWithTag("discover_detail_learn").performClick()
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

        composeRule.onNodeWithTag("discover_detail_learn").performClick()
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
        composeRule.onNodeWithTag("discover_detail_learn").assertExists()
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
    fun `favorites filter shows only favorites`() {
        setDiscover(favoriteIds = setOf("math-bayes"))
        composeRule.onNodeWithTag("discover_filter_favorites").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_card_math-bayes").assertExists()
        composeRule.onNodeWithTag("discover_card_math-triangle").assertDoesNotExist()
        // 说明性小字不再出现在主界面。
        composeRule.onNodeWithText("仅保存在本机", substring = true).assertDoesNotExist()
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
        composeRule.onNodeWithTag("discover_detail_share").assertExists()
    }

    @Test
    fun `category filter lives in a dialog and narrows cards`() {
        setDiscover()
        // 主界面没有横排的 8 个分类小标签。
        composeRule.onNodeWithTag("discover_filter_math").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_filter_category").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_category_dialog").assertExists()
        composeRule.onNodeWithTag("discover_filter_math").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_category_dialog").assertDoesNotExist()
        composeRule.onNodeWithText("数学").assertExists()
        composeRule.onNodeWithTag("discover_card_math-bayes").assertExists()
        composeRule.onNodeWithTag("discover_card_physics-force").assertDoesNotExist()
    }

    @Test
    fun `ai recommendation is default and basic filter keeps built-in cards`() {
        val ai = listOf(aiCard("ai-1", "AI 卡一"), aiCard("ai-2", "AI 卡二"))
        val firstBuiltIn = DiscoverRecommender.rank(fixture).first().id
        setDiscover(aiCards = ai)

        composeRule.onNodeWithTag("discover_card_ai-1").assertExists()
        composeRule.onNodeWithTag("discover_card_ai-2").assertExists()
        // 1.9.3 起界面不强调 AI：列表中不再有 AI 角标。
        composeRule.onNodeWithTag("discover_ai_badge_ai-1", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag("discover_ai_badge_ai-2", useUnmergedTree = true).assertDoesNotExist()
        // 旧说明行/页码不再出现。
        composeRule.onNodeWithText("左右滑动看更多", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("discover_page_indicator").assertDoesNotExist()
        // 不足 4 张的整数页用内置推荐卡补位；内置卡没有 AI 标记。
        composeRule.onNodeWithTag("discover_card_$firstBuiltIn").assertExists()
        composeRule.onNodeWithTag("discover_ai_badge_$firstBuiltIn", useUnmergedTree = true).assertDoesNotExist()

        composeRule.onNodeWithTag("discover_ai_refresh").performClick()
        composeRule.runOnIdle { assertEquals(listOf<String?>(null), aiDirections) }

        composeRule.onNodeWithTag("discover_filter_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_ai-1").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_ai-2").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_$firstBuiltIn").assertExists()
    }

    @Test
    fun `ai direction dialog forwards the typed direction from the overflow menu`() {
        setDiscover(aiCards = listOf(aiCard("ai-1")))
        composeRule.onNodeWithTag("discover_ai_direction").assertDoesNotExist()
        openOverflowAndDirection()

        composeRule.onNodeWithTag("discover_ai_dialog").assertExists()
        composeRule.onNodeWithTag("discover_ai_direction_input").performTextInput("概率应用")
        composeRule.onNodeWithTag("discover_ai_generate").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(listOf<String?>("概率应用"), aiDirections) }
        composeRule.onNodeWithTag("discover_ai_dialog").assertDoesNotExist()
    }

    @Test
    fun `ai rules and disclaimers live in the hidden info dialog`() {
        setDiscover(aiCards = listOf(aiCard("ai-1")))
        // 主界面不再有 AI 说明行或免责声明小字。
        composeRule.onNodeWithText("AI 生成内容仅供学习参考", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("discover_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_info_dialog").assertExists()
        composeRule.onNodeWithText("推荐说明").assertExists()
        composeRule.onNodeWithText("AI 生成内容仅供学习参考", substring = true).assertExists()
        composeRule.onNodeWithTag("discover_info_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_info_dialog").assertDoesNotExist()
    }

    @Test
    fun `ai loading shows progress and disables refresh while fallback cards remain`() {
        setDiscover(aiCards = emptyList(), aiLoading = true)
        composeRule.onNodeWithText("正在生成…").assertExists()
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
        composeRule.onNodeWithText("生成失败：网络连接失败").assertExists()
        openOverflowAndDirection()
        composeRule.onNodeWithTag("discover_ai_dialog_error").assertExists()
        composeRule.onNodeWithText("上次失败：网络连接失败").assertExists()
        composeRule.onNodeWithTag("discover_ai_dialog_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_ai_dialog").assertDoesNotExist()
    }

    @Test
    fun `unconfigured ai explains requirement and disables generation`() {
        setDiscover(aiCards = emptyList(), aiAvailable = false)
        composeRule.onNodeWithText("尚未配置老师，配置后可生成推荐。").assertExists()
        composeRule.onNodeWithTag("discover_ai_refresh").assertIsNotEnabled()
        openOverflowAndDirection()
        composeRule.onNodeWithTag("discover_ai_dialog_unavailable").assertExists()
        composeRule.onNodeWithTag("discover_ai_generate").assertIsNotEnabled()
        composeRule.onNodeWithTag("discover_ai_dialog_cancel").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `ai card detail shows ai badge and disclaimer and delete lives in overflow menu`() {
        setDiscover(aiCards = listOf(aiCard("ai-1", "AI 概率卡")))
        composeRule.onNodeWithTag("discover_card_ai-1").performClick()
        composeRule.waitForIdle()

        // 1.9.3 起详情也不强调 AI：无 AI 角标；生成说明与移除入口改称「生成说明」「移除这张卡」。
        composeRule.onNodeWithTag("discover_detail_ai_badge").assertDoesNotExist()
        // 详情主界面不再显示免责小字；在「⋯」→「AI 生成说明」中查看。
        composeRule.onNodeWithTag("discover_detail_ai_note").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_detail_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_ai_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_ai_note").assertExists()
        composeRule.onNodeWithText("AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。").assertExists()
        composeRule.onNodeWithTag("discover_info_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_ai_note").assertDoesNotExist()

        composeRule.onNodeWithTag("discover_detail_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_delete_ai").performClick()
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
        composeRule.onNodeWithTag("discover_ai_badge_ai-1", useUnmergedTree = true).assertDoesNotExist()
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
