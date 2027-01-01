package com.mychen.learnharness.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.domain.seed.SeedPoint
import com.mychen.learnharness.domain.seed.SeedStage
import com.mychen.learnharness.review.FsrsCard
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.hypot

/**
 * 1.9.5/1.9.6 统一固定视角 2.5D 星图（无框图、无学科分卡）：
 *  - 当前学段/方向内所有学科画在同一张星图：同星座靠近、同学科成片、不同学科靠距离区分；
 *    自学记录按内容归入相近学科、与相近种子点连线，不再有独立「我的星团/自学记录」分区与标题；
 *  - 画布随主题使用浅色星云（浅色 UI）或深空星云（深色 UI），页面与底部导航跟随主题；
 *  - 默认全图不显示任何文字；放大依次显示 学科名 → 星座主题名 → 知识点标题（只显示当前层级）；
 *  - 顶部只显示已掌握/学习中计数（都为 0 时整行隐藏），不显示未开始与知识点总数；
 *  - 固定 2.5D 斜视角（不旋转）：双指捏合朝捏合中心缩放、双指拖动平移、单指点按、右上角重置；
 *  - 旧的「框图」按钮/模式切换/tag 全部不存在；点亮/详情/吸收/方向过滤/同会话关联沿用。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class KnowledgeMapSeedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun point(
        id: String,
        clusterId: String,
        title: String,
        recommended: Boolean,
        order: Int,
        constellationName: String = "",
        vararg aliases: String,
    ) = SeedPoint(
        id = id,
        clusterId = clusterId,
        cardId = id,
        title = title,
        summary = "$title 的简介。",
        aliases = aliases.toList(),
        constellationName = constellationName,
        level = DiscoverLevel.BASIC,
        recommended = recommended,
        sortOrder = order,
    )

    private fun card(id: String, title: String, category: DiscoverCategory, subject: String, clusterId: String) =
        DiscoverCard(
            id = id,
            title = title,
            summary = "$title 的简介。",
            body = "《$title》卡片正文第一段。\n\n《$title》卡片正文第二段。",
            category = category,
            level = DiscoverLevel.BASIC,
            tags = listOf("测试"),
            art = DiscoverArt.TRIANGLE,
            readMinutes = 1,
            isAi = false,
            basis = null,
            subjectLabel = subject,
            seedClusterId = clusterId,
        )

    private val catalog = SeedCatalog(
        version = 3,
        publishedAt = "2027-01-01",
        stages = listOf(SeedStage("junior", "初中", "初中内容", 1)),
        clusters = listOf(
            SeedCluster("junior-math", "junior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
            SeedCluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, "#5B9CF6", 2),
        ),
        points = listOf(
            point("jm-1", "junior-math", "二元一次方程组", true, 1, "几何证明", "消元法")
                .copy(relatedPointIds = listOf("jm-2")),
            point("jm-2", "junior-math", "反比例函数", true, 2, "几何证明", "反比例函数图象")
                .copy(relatedPointIds = listOf("jm-1")),
            point("jm-3", "junior-math", "全等三角形", false, 3, "", "三角形全等"),
            point("jp-1", "junior-physics", "密度与物质鉴别", true, 1, "质量与惯性", "物质的密度")
                .copy(relatedPointIds = listOf("jp-2")),
            point("jp-2", "junior-physics", "声音的产生与传播", true, 2, "质量与惯性", "声音的传播")
                .copy(relatedPointIds = listOf("jp-1")),
            point("jp-3", "junior-physics", "串联与并联电路", false, 3, "", "串并联电路"),
        ),
        cards = listOf(
            card("jm-1", "二元一次方程组", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jm-2", "反比例函数", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jm-3", "全等三角形", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jp-1", "密度与物质鉴别", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("jp-2", "声音的产生与传播", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("jp-3", "串联与并联电路", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
        ),
    )

    private val mathOnly = LearningProfile("junior", listOf("junior-math"))
    private val allJunior = LearningProfile("junior", listOf("junior-math", "junior-physics"))

    private val seedTitles = listOf(
        "二元一次方程组", "反比例函数", "全等三角形",
        "密度与物质鉴别", "声音的产生与传播", "串联与并联电路",
    )

    private val reviewCalls = mutableListOf<String>()
    private val learned = mutableListOf<DiscoverCard>()
    private var notesCalls = 0

    private fun note(
        id: String,
        title: String,
        sessionId: String = "s1",
        sessionTitle: String = "自学记录",
        content: String = "要点正文-$id",
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 1L,
        title = title,
        content = content,
        createdAt = 1L,
        updatedAt = 1L,
    )

    private fun item(
        noteId: String,
        title: String,
        stability: Double = 12.0,
        reps: Int = 3,
        rating: Int = 4,
    ) = ReviewItem(
        id = ReviewSources.itemIdFor(noteId),
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = noteId,
        sourceSessionId = "s1",
        sourceTitle = "自学记录",
        title = title,
        content = "复习正文-$title",
        createdAt = "2026-12-29T00:00:00Z",
        updatedAt = "2026-12-30T00:00:00Z",
        fsrs = FsrsCard(stability = stability, reps = reps, dueDay = "2027-01-01"),
        history = listOf(ReviewHistoryEntry(at = "2026-12-30T00:00:00Z", rating = rating)),
    )

    private fun setMapSeed(
        profile: LearningProfile = allJunior,
        notes: List<NotePoint> = emptyList(),
        items: List<ReviewItem> = emptyList(),
        links: Map<String, String> = emptyMap(),
        darkTheme: Boolean = false,
    ) {
        reviewCalls.clear()
        learned.clear()
        notesCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = darkTheme) {
                KnowledgeMapScreen(
                    notes = notes,
                    review = ReviewUiState(loaded = true, items = items, today = "2026-12-31"),
                    onOpenMenu = {},
                    onStartReview = { id ->
                        reviewCalls += id
                        true
                    },
                    onOpenNotes = { notesCalls++ },
                    onStartLearning = {},
                    seedCatalog = catalog,
                    learningProfile = profile,
                    seedSessionLinks = links,
                    onLearnCard = { learned += it },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun nodeDescription(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()

    private fun center(tag: String): Pair<Float, Float> {
        val bounds = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        return ((bounds.left + bounds.right) / 2).value to ((bounds.top + bounds.bottom) / 2).value
    }

    private fun distance(a: Pair<Float, Float>, b: Pair<Float, Float>): Float =
        hypot(a.first - b.first, a.second - b.second)

    private fun tagsWithPrefix(prefix: String): List<String> =
        composeRule.onAllNodes(
            SemanticsMatcher("testTag starts with $prefix") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true
            },
        ).fetchSemanticsNodes().mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }

    private fun subjectLabels(): List<String> = tagsWithPrefix("map_subject_")
        .map { it.removePrefix("map_subject_") }

    private fun constellationLabels(): List<String> = tagsWithPrefix("map_constellation_")
        .map { it.removePrefix("map_constellation_") }

    private fun nodeTitleTags(): List<String> = tagsWithPrefix("map_node_title_")

    private fun zoomState(): String {
        val node = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst().fetchSemanticsNode()
        return node.config[SemanticsProperties.StateDescription]
    }

    private fun zoomValue(): Float =
        zoomState().removePrefix("缩放 ").removeSuffix(" 倍").toFloatOrNull() ?: -1f

    private fun canvasBounds() = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst().getUnclippedBoundsInRoot()

    private fun canvasCenter(): Pair<Float, Float> {
        val bounds = canvasBounds()
        return ((bounds.left + bounds.right) / 2).value to ((bounds.top + bounds.bottom) / 2).value
    }

    /** 以 root 坐标 (rootX, rootY) 为捏合中心做双指张开（factor 为相对放大倍数）。 */
    private fun pinchAt(rootX: Float, rootY: Float, factor: Float, startRadiusDp: Float = 18f) {
        val bounds = canvasBounds()
        val localXDp = (rootX - bounds.left.value).dp
        val localYDp = (rootY - bounds.top.value).dp
        val canvas = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst()
        canvas.performTouchInput {
            val c = Offset(localXDp.toPx(), localYDp.toPx())
            val r = startRadiusDp.dp.toPx()
            down(0, c + Offset(-r, 0f))
            down(1, c + Offset(r, 0f))
            for (step in 1..4) {
                val f = 1f + (factor - 1f) * step / 4f
                moveTo(0, c + Offset(-r * f, 0f), delayMillis = 40L)
                moveTo(1, c + Offset(r * f, 0f), delayMillis = 40L)
            }
            up(0)
            up(1)
        }
        composeRule.waitForIdle()
    }

    private fun resetView() {
        composeRule.onNodeWithTag("map_cloud_reset").performClick()
        composeRule.waitForIdle()
    }

    /** 默认全图（1.0 倍）不显示任何层级标题；也没有学科分卡/未开始/总数文案。 */
    private fun assertDefaultMapChrome() {
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(1)
        composeRule.onNodeWithTag("map_cloud_list").assertDoesNotExist()
        composeRule.onAllNodesWithText("个知识点", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)
        assertEquals(emptyList<String>(), subjectLabels())
        assertEquals(emptyList<String>(), constellationLabels())
        assertEquals(emptyList<String>(), nodeTitleTags())
        assertEquals("缩放 1.0 倍", zoomState())
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(0)
    }

    /** 1.9.5 已彻底移除框图：模式切换按钮/框图列表/框图节点 tag 与「框图」文案都不应存在。 */
    private fun assertNoBlockDiagramUi() {
        composeRule.onNodeWithTag("map_mode_block").assertDoesNotExist()
        composeRule.onNodeWithTag("map_mode_cloud").assertDoesNotExist()
        composeRule.onNodeWithTag("map_block_list").assertDoesNotExist()
        composeRule.onAllNodesWithTag("map_mode_block").assertCountEquals(0)
        composeRule.onAllNodesWithTag("map_mode_cloud").assertCountEquals(0)
        composeRule.onAllNodesWithTag("map_block_list").assertCountEquals(0)
        assertTrue("不应再有 map_mode_* 切换控件：${tagsWithPrefix("map_mode_")}", tagsWithPrefix("map_mode_").isEmpty())
        assertTrue("不应再有 block_node_* 框图节点：${tagsWithPrefix("block_node_")}", tagsWithPrefix("block_node_").isEmpty())
        composeRule.onAllNodesWithText("框图", substring = true).assertCountEquals(0)
    }

    private fun assertNoSeedTitlesOnCanvas() {
        seedTitles.forEach { title ->
            composeRule.onAllNodesWithText(title).assertCountEquals(0)
        }
    }

    // ---------------------------------------------------------------------
    // 统一星图骨架 / 默认状态
    // ---------------------------------------------------------------------

    @Test
    fun `no records shows one unified grey star map with counts hidden and no labels`() {
        setMapSeed(profile = allJunior)

        assertNoBlockDiagramUi()
        // 已掌握与学习中均为 0：顶部计数行隐藏；不显示未开始与总数；不再有学科分卡。
        composeRule.onNodeWithTag("map_summary").assertDoesNotExist()
        composeRule.onAllNodesWithText("已掌握", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("学习中", substring = true).assertCountEquals(0)
        assertDefaultMapChrome()
        composeRule.onNodeWithTag("map_empty_start").assertDoesNotExist()
        composeRule.onNodeWithText("数学").assertDoesNotExist()
        composeRule.onNodeWithText("物理").assertDoesNotExist()

        listOf("jm-1", "jm-2", "jm-3", "jp-1", "jp-2", "jp-3").forEach { id ->
            composeRule.onNodeWithTag("map_node_seed:$id").assertExists()
        }
        assertEquals("二元一次方程组，未开始", nodeDescription("map_node_seed:jm-1"))
        assertEquals("声音的产生与传播，未开始", nodeDescription("map_node_seed:jp-2"))

        // 默认不常驻知识点标题，也不显示星座主题名（星座名只在缩放到对应层级后出现）。
        assertNoSeedTitlesOnCanvas()
        assertEquals("缩放 1.0 倍", zoomState())
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(0)
    }

    @Test
    fun `light theme keeps light page and light nebula canvas`() {
        setMapSeed(profile = mathOnly)
        composeRule.onNodeWithTag("map_canvas_theme_light").assertExists()
        composeRule.onNodeWithTag("map_canvas_theme_dark").assertDoesNotExist()
        listOf("jm-1", "jm-2", "jm-3").forEach { id ->
            composeRule.onNodeWithTag("map_node_seed:$id").assertExists()
        }
        composeRule.onNodeWithTag("map_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("只有星图画布带星云肌理", substring = true).assertExists()
        composeRule.onNodeWithText("浅色主题使用柔和的浅色星云", substring = true).assertExists()
        composeRule.onNodeWithText("深色主题使用深空星云", substring = true).assertExists()
        composeRule.onNodeWithTag("map_info_close").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `dark theme uses deep space nebula canvas while page follows dark theme`() {
        setMapSeed(profile = mathOnly, darkTheme = true)
        composeRule.onNodeWithTag("map_canvas_theme_dark").assertExists()
        composeRule.onNodeWithTag("map_canvas_theme_light").assertDoesNotExist()
        listOf("jm-1", "jm-2", "jm-3").forEach { id ->
            composeRule.onNodeWithTag("map_node_seed:$id").assertExists()
        }
        assertDefaultMapChrome()
    }

    @Test
    fun `zooming reveals subject then constellation then node titles in order`() {
        setMapSeed(profile = mathOnly)

        // 1.0 倍：无任何文字标签。
        assertDefaultMapChrome()

        // 1.6 倍：显示学科名「数学」，不显示星座名与知识点标题。
        pinchAt(canvasCenter().first, canvasCenter().second, factor = 1.6f)
        composeRule.onNodeWithTag("map_cloud_reset").assertExists()
        val subjectZoom = zoomValue()
        assertTrue("1.6 倍捏合后应落在学科标签层级（实际 $subjectZoom 倍）", subjectZoom in 1.3f..1.8f)
        assertEquals(listOf("数学"), subjectLabels())
        assertEquals(emptyList<String>(), constellationLabels())
        assertEquals(emptyList<String>(), nodeTitleTags())
        composeRule.onNodeWithText("数学").assertExists()
        composeRule.onNodeWithText("二元一次方程组").assertDoesNotExist()
        resetView()
        assertDefaultMapChrome()

        // 2.4 倍：显示星座主题名「几何证明」，学科名淡出，知识点标题仍未出现。
        val jm1 = center("map_node_seed:jm-1")
        val jm2 = center("map_node_seed:jm-2")
        pinchAt((jm1.first + jm2.first) / 2f, (jm1.second + jm2.second) / 2f, factor = 2.4f)
        val constellationZoom = zoomValue()
        assertTrue("2.4 倍捏合后应落在星座标签层级（实际 $constellationZoom 倍）", constellationZoom in 2.1f..2.7f)
        assertEquals(listOf("几何证明"), constellationLabels())
        assertEquals(emptyList<String>(), subjectLabels())
        assertEquals(emptyList<String>(), nodeTitleTags())
        composeRule.onNodeWithTag("map_constellation_几何证明").assertExists()
        composeRule.onNodeWithText("几何证明").assertExists()
        resetView()
        assertDefaultMapChrome()

        // 4.0 倍：显示具体星球的知识点标题；学科名与星座名均已淡出。
        val star = center("map_node_seed:jm-1")
        pinchAt(star.first, star.second, factor = 4.0f, startRadiusDp = 16f)
        val nodeZoom = zoomValue()
        assertTrue("4.0 倍捏合后应落在知识点标题层级（实际 $nodeZoom 倍）", nodeZoom in 3.4f..4.6f)
        assertEquals(emptyList<String>(), subjectLabels())
        assertEquals(emptyList<String>(), constellationLabels())
        composeRule.onNodeWithTag("map_node_title_seed:jm-1").assertExists()
        composeRule.onNodeWithText("二元一次方程组").assertExists()
        composeRule.onNodeWithTag("map_node_title_seed:jm-1").assertTextContains("二元一次方程组")

        resetView()
        assertDefaultMapChrome()
        assertNoSeedTitlesOnCanvas()
    }

    @Test
    fun `info dialog explains unified map zoom labels nebula and learning plan rules`() {
        setMapSeed(profile = mathOnly)
        composeRule.onNodeWithTag("map_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_info_dialog").assertExists()
        // 一张统一星图 + 按距离区分学科 + 仅画布带星云肌理（浅色/深色各自适配）。
        composeRule.onNodeWithText("同一张固定视角的 2.5D 星图", substring = true).assertExists()
        composeRule.onNodeWithText("不同学科靠距离区分", substring = true).assertExists()
        composeRule.onNodeWithText("只有星图画布带星云肌理", substring = true).assertExists()
        composeRule.onNodeWithText("浅色主题使用柔和的浅色星云", substring = true).assertExists()
        composeRule.onNodeWithText("深色主题使用深空星云", substring = true).assertExists()
        // 操作与缩放层级。
        composeRule.onNodeWithText("固定 2.5D 视角，不支持拖动旋转", substring = true).assertExists()
        composeRule.onNodeWithText("单指拖动旋转视角", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("单指拖动平移", substring = true).assertExists()
        composeRule.onNodeWithText("单指点按星点", substring = true).assertExists()
        composeRule.onNodeWithText("双指捏合缩放（朝捏合中心放大）", substring = true).assertExists()
        composeRule.onNodeWithText("双指拖动平移", substring = true).assertExists()
        composeRule.onNodeWithText("右上角重置", substring = true).assertExists()
        composeRule.onNodeWithText("默认全图不显示文字", substring = true).assertExists()
        composeRule.onNodeWithText("放大后先显示学科名", substring = true).assertExists()
        composeRule.onNodeWithText("分组名（锚点 / 模块 / 课程 / 岗位族）", substring = true).assertExists()
        composeRule.onNodeWithText("星座主题名来自内容 v3", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("放大到具体星球时才显示知识点标题", substring = true).assertExists()
        // 2.0.0：连线只表示树形归属，不展示未复核的语义关系；关系图另做。
        composeRule.onNodeWithText("连线只表示树形归属", substring = true).assertExists()
        composeRule.onNodeWithText("不表示先修关系", substring = true).assertExists()
        composeRule.onNodeWithText("点亮与掌握", substring = true).assertExists()
        composeRule.onNodeWithText("不会伪造推理链", substring = true).assertExists()
        // 自学记录归入学科：不再有「我的星团」或独立自学分区，本地相似度归类与同色同规则写进说明。
        composeRule.onNodeWithText("不再另设独立的自学分区", substring = true).assertExists()
        composeRule.onNodeWithText("本地文本相似度", substring = true).assertExists()
        composeRule.onNodeWithText("自学要点归入分组后与种子点采用同一套领域色与掌握度样式", substring = true)
            .assertExists()
        composeRule.onNodeWithText("纯通用栏目标题", substring = true).assertExists()
        composeRule.onNodeWithText("只保留在知识要点库中", substring = true).assertExists()
        composeRule.onAllNodesWithText("我的星团", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("我的自学记录", substring = true).assertCountEquals(0)
        // 计数口径：只显示已掌握/学习中，不显示未开始与总数。
        composeRule.onNodeWithText("不显示未开始与总数", substring = true).assertExists()
        // 框图相关旧文案已移除。
        composeRule.onNodeWithText("框图", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("框图保留知识点标题", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("固定为深空黑背景", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("每门学科一张 3D 星图卡", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("map_info_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_info_dialog").assertDoesNotExist()
    }

    // ---------------------------------------------------------------------
    // 点亮 / 详情 / 掌握度
    // ---------------------------------------------------------------------

    @Test
    fun `matched notes light seeds and grey point opens intro with learn action`() {
        val notes = listOf(
            note("n1", "二元一次方程组的解法", content = "用消元法解方程组。"),
            note("n2", "全等三角形的判定", content = "全等三角形的判定方法。"),
        )
        setMapSeed(profile = mathOnly, notes = notes)

        // 已掌握 0 / 学习中 2：保留已掌握与学习中两个计数；不显示未开始与总数。
        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("已掌握 0").assertExists()
        composeRule.onNodeWithText("学习中 2").assertExists()
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("1 个知识点", substring = true).assertCountEquals(0)
        assertEquals("二元一次方程组，学习中", nodeDescription("map_node_seed:jm-1"))
        assertEquals("全等三角形，学习中", nodeDescription("map_node_seed:jm-3"))
        assertEquals("反比例函数，未开始", nodeDescription("map_node_seed:jm-2"))
        assertDefaultMapChrome()

        // 已点亮（学习中）：掌握度、简介等；无复习条目时不得出现去复习。
        composeRule.onNodeWithTag("map_node_seed:jm-1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithText("二元一次方程组").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("学习中")
        composeRule.onNodeWithText("二元一次方程组 的简介。").assertExists()
        composeRule.onNodeWithText("来源：预置知识星系 · 数学").assertExists()
        composeRule.onNodeWithTag("map_detail_content").assertExists()
        composeRule.onNodeWithTag("map_detail_review").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_learn").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_notes").assertExists()
        composeRule.onNodeWithTag("map_detail_notes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(1, notesCalls) }

        // 灰点：简介 + 关联卡片正文 +「学习这个知识点」。
        composeRule.onNodeWithTag("map_node_seed:jm-2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("未开始")
        composeRule.onNodeWithText("反比例函数 的简介。").assertExists()
        composeRule.onNodeWithTag("map_detail_seed_body").assertExists()
        composeRule.onNodeWithText("《反比例函数》卡片正文第一段。", substring = true).assertExists()
        composeRule.onNodeWithText("《反比例函数》卡片正文第二段。", substring = true).assertExists()
        composeRule.onNodeWithTag("map_detail_review").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_learn").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf("jm-2"), learned.map { it.id }) }
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
    }

    @Test
    fun `explicit link plus mastered review shows mastery details and review action`() {
        val n = note("n1", "随便记的声音笔记", sessionId = "s-link", content = "我的要点正文：共振与回声。")
        val mastered = item("n1", "随便记的声音笔记")
        setMapSeed(
            profile = mathOnly,
            notes = listOf(n),
            items = listOf(mastered),
            links = mapOf("s-link" to "jm-2"),
        )

        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("已掌握 1").assertExists()
        composeRule.onNodeWithText("学习中 0").assertExists()
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)
        assertEquals("反比例函数，已掌握", nodeDescription("map_node_seed:jm-2"))
        // 笔记已被吸收，不重复显示白星；仍只有一张统一星图且默认无标签。
        composeRule.onNodeWithTag("map_node_android:note:n1").assertDoesNotExist()
        assertDefaultMapChrome()
        assertNoSeedTitlesOnCanvas()

        composeRule.onNodeWithTag("map_node_seed:jm-2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("已掌握")
        composeRule.onNodeWithText("复习稳定度 12 天", substring = true).assertExists()
        composeRule.onNodeWithText("已复习 3 次", substring = true).assertExists()
        composeRule.onNodeWithText("下次复习：2027-01-01", substring = true).assertExists()
        composeRule.onNodeWithTag("map_detail_content").assertExists()
        composeRule.onNodeWithTag("map_detail_learn").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_review").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf("android:note:n1"), reviewCalls) }
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
    }

    @Test
    fun `unmatched notes join the nearest field without a self-study region or title`() {
        val n = note("n1", "我的独立主题", sessionTitle = "我的自学", content = "我的独立内容。")
        setMapSeed(profile = mathOnly, notes = listOf(n))

        // 数学 3 个未开始 + 归入数学的 1 个未开始自学要点：计数行隐藏；仍只有一张统一星图。
        composeRule.onNodeWithTag("map_summary").assertDoesNotExist()
        assertDefaultMapChrome()
        composeRule.onNodeWithTag("map_node_seed:jm-1").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n1").assertExists()
        assertEquals("我的独立主题，未开始", nodeDescription("map_node_android:note:n1"))
        composeRule.onAllNodesWithText("我的独立主题").assertCountEquals(0)

        // 学科层级只有「数学」；不再出现「我的自学」这样的独立分区标题。
        val noteStar = center("map_node_android:note:n1")
        pinchAt(noteStar.first, noteStar.second, factor = 1.6f)
        val labels = subjectLabels()
        assertEquals(listOf("数学"), labels)
        assertEquals(emptyList<String>(), constellationLabels())
        assertEquals(emptyList<String>(), nodeTitleTags())
        resetView()

        // 归入学科后详情显示学科名，但仍是学习要点，不伪装成种子点；无相近匹配时不显示关联。
        composeRule.onNodeWithTag("map_node_android:note:n1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("我的独立主题").assertExists()
        composeRule.onNodeWithText("来源：安卓端知识 · 数学").assertExists()
        composeRule.onNodeWithTag("map_detail_related_seed_points").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_seed_summary").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_learn").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_content").assertExists()
        composeRule.onNodeWithTag("map_detail_notes").assertExists()
    }

    @Test
    fun `unmatched note is linked to a similar seed point inside the physics field`() {
        val n = note(
            "n1",
            "振动与传播笔记",
            sessionTitle = "我的自学记录",
            content = "物体振动产生声音；声音的传播需要介质，真空不能传声。声音遇到障碍物会反射形成回声。",
        )
        val learning = item("n1", "振动与传播笔记", stability = 2.31, reps = 1, rating = 3)
        setMapSeed(profile = allJunior, notes = listOf(n), items = listOf(learning))

        // 自学要点归入物理后同样参与已掌握/学习中计数。
        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("学习中 1").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n1").assertExists()
        assertEquals("振动与传播笔记，学习中", nodeDescription("map_node_android:note:n1"))
        composeRule.onAllNodesWithText("我的自学记录", substring = true).assertCountEquals(0)

        // 1.6 倍学科层级只显示学科名，不再显示会话标题「我的自学记录」。
        val noteStar = center("map_node_android:note:n1")
        pinchAt(noteStar.first, noteStar.second, factor = 1.6f)
        val labels = subjectLabels()
        assertTrue("归入物理后应显示物理学科名（实际 $labels）", labels.contains("物理"))
        assertTrue("学科标签只能是数学/物理，不能出现自学记录标题（实际 $labels）", labels.all { it == "数学" || it == "物理" })
        resetView()

        // 详情：学科名 + 相近种子点；与种子点同属物理，但内容仍是自学要点本身。
        composeRule.onNodeWithTag("map_node_android:note:n1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("振动与传播笔记").assertExists()
        composeRule.onNodeWithText("来源：安卓端知识 · 物理").assertExists()
        composeRule.onNodeWithTag("map_detail_related_seed_points").assertExists()
        composeRule.onNodeWithText("关联相近知识点：声音的产生与传播").assertExists()
        composeRule.onNodeWithTag("map_detail_seed_summary").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_learn").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_content").assertExists()
        composeRule.onNodeWithTag("map_detail_review").assertExists()
        composeRule.onNodeWithTag("map_detail_notes").assertExists()
    }

    // ---------------------------------------------------------------------
    // 框图已移除
    // ---------------------------------------------------------------------

    @Test
    fun `block diagram mode is gone from the seed map and does not fall back to titled list`() {
        val n = note("n1", "二元一次方程组的解法", content = "用消元法解方程组。")
        val mastered = item("n1", "二元一次方程组的解法")
        setMapSeed(profile = mathOnly, notes = listOf(n), items = listOf(mastered))

        assertNoBlockDiagramUi()
        composeRule.onNodeWithTag("map_mode_block").assertDoesNotExist()
        composeRule.onNodeWithTag("map_mode_cloud").assertDoesNotExist()
        composeRule.onNodeWithTag("map_block_list").assertDoesNotExist()
        composeRule.onNodeWithTag("block_node_seed:jm-1").assertDoesNotExist()
        composeRule.onNodeWithTag("block_node_seed:jm-2").assertDoesNotExist()
        composeRule.onNodeWithTag("block_node_seed:jm-3").assertDoesNotExist()

        // 只有统一星图：没有框图列表、没有学科分卡、没有常驻知识点标题。
        assertDefaultMapChrome()
        assertNoSeedTitlesOnCanvas()
        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("已掌握 1").assertExists()
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)
        composeRule.onNodeWithTag("map_node_seed:jm-2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithText("反比例函数 的简介。").assertExists()
        composeRule.onNodeWithText("《反比例函数》卡片正文第一段。", substring = true).assertExists()
        composeRule.onNodeWithTag("map_detail_learn").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf("jm-2"), learned.map { it.id }) }
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
    }

    @Test
    fun `direction filter hides unselected seed clusters`() {
        setMapSeed(profile = mathOnly)

        composeRule.onNodeWithTag("map_summary").assertDoesNotExist()
        assertDefaultMapChrome()
        composeRule.onNodeWithTag("map_node_seed:jm-1").assertExists()
        composeRule.onNodeWithTag("map_node_seed:jp-1").assertDoesNotExist()
        composeRule.onNodeWithText("物理").assertDoesNotExist()
        // 学科层级只显示选中方向的学科名。
        pinchAt(canvasCenter().first, canvasCenter().second, factor = 1.6f)
        assertEquals(listOf("数学"), subjectLabels())
        assertEquals(emptyList<String>(), constellationLabels())
    }

    // ---------------------------------------------------------------------
    // 手势：旋转 / 缩放 / 重置 / 点按
    // ---------------------------------------------------------------------

    @Test
    fun `single finger drag pans the 2_5D map keeps zoom and reset restores the view`() {
        setMapSeed(profile = allJunior)
        val canvas = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst()
        val initial = listOf("jm-1", "jm-2", "jm-3").map { center("map_node_seed:$it") }
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(0)
        assertEquals("缩放 1.0 倍", zoomState())

        // 固定 2.5D：单指拖动改为平移（不缩放、不旋转）；拖动后出现重置、不误开详情。
        canvas.performTouchInput {
            val c = center
            down(0, c)
            moveTo(0, c + Offset(40f, 4f), delayMillis = 40L)
            moveTo(0, c + Offset(120f, 12f), delayMillis = 40L)
            moveTo(0, c + Offset(150f, 16f), delayMillis = 40L)
            up(0)
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(1)
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
        val afterDrag = listOf("jm-1", "jm-2", "jm-3").map { center("map_node_seed:$it") }
        val moves = initial.indices.map { i -> distance(initial[i], afterDrag[i]) }
        assertTrue("单指拖动应平移星点（位移 $moves dp）", moves.any { it > 10f })
        // 平移是整体屏幕位移：各星点位移应基本一致（避免误缩放）。
        val avgDx = initial.indices.map { afterDrag[it].first - initial[it].first }.average().toFloat()
        val avgDy = initial.indices.map { afterDrag[it].second - initial[it].second }.average().toFloat()
        initial.indices.forEach { i ->
            val dx = afterDrag[i].first - initial[i].first
            val dy = afterDrag[i].second - initial[i].second
            assertTrue("星点 $i 应随整体平移（dx=$dx, dy=$dy, 平均 $avgDx/$avgDy）", kotlin.math.abs(dx - avgDx) < 1.5f && kotlin.math.abs(dy - avgDy) < 1.5f)
        }
        assertEquals("单指拖动不应改变缩放倍数", "缩放 1.0 倍", zoomState())
        assertEquals(emptyList<String>(), subjectLabels())
        assertEquals(emptyList<String>(), constellationLabels())
        assertEquals(emptyList<String>(), nodeTitleTags())

        // 重置恢复默认缩放与位置。
        composeRule.onNodeWithTag("map_cloud_reset").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(0)
        val afterReset = listOf("jm-1", "jm-2", "jm-3").map { center("map_node_seed:$it") }
        initial.indices.forEach { i ->
            assertTrue(
                "重置后星点应回到原位（第 $i 颗位移 ${distance(initial[i], afterReset[i])}dp）",
                distance(initial[i], afterReset[i]) < 0.75f,
            )
        }

        // 单指点按仍然正常打开详情。
        composeRule.onNodeWithTag("map_node_seed:jm-1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithText("二元一次方程组 的简介。").assertExists()
    }

    @Test
    fun `generic common mistakes note stays out of the cloud map while specific notes remain`() {
        val generic = note("g1", "常见易错点", content = "极限与连续、矩阵变换中的常见错误。")
        val specific = note("n1", "错题整理的三步法", content = "先标出卡住的一步，再写错误想法，最后总结同类陷阱。")
        setMapSeed(profile = allJunior, notes = listOf(generic, specific))

        composeRule.onNodeWithTag("map_node_android:note:g1").assertDoesNotExist()
        composeRule.onNodeWithTag("map_node_android:note:n1").assertExists()
        assertDefaultMapChrome()
    }

    @Test
    fun `pinch zoom scales toward the pinch center and reset restores the view`() {
        setMapSeed(profile = mathOnly)
        val canvas = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst()
        val initial = listOf("jm-1", "jm-2", "jm-3").map { center("map_node_seed:$it") }
        assertEquals("缩放 1.0 倍", zoomState())

        // 以 jm-1 为捏合中心放大 2 倍：该星点应保持在捏合中心附近，其他星点随缩放移动。
        val anchor = initial[0]
        pinchAt(anchor.first, anchor.second, factor = 2.0f, startRadiusDp = 16f)
        composeRule.onNodeWithTag("map_cloud_reset").assertExists()
        val zoomed = zoomValue()
        assertTrue("双指张开后应放大（实际 $zoomed 倍）", zoomed in 1.7f..2.3f)
        val scaled = listOf("jm-1", "jm-2", "jm-3").map { center("map_node_seed:$it") }
        val anchorDrift = distance(initial[0], scaled[0])
        assertTrue("朝捏合中心缩放后，锚点星应留在原位置附近（实际漂移 ${anchorDrift}dp）", anchorDrift < 8f)
        val moved = initial.indices.maxOf { distance(initial[it], scaled[it]) }
        assertTrue("缩放后至少一颗星点的投影位置应明显变化（实际最大位移 ${moved}dp）", moved > 3f)
        // 2 倍属于星座标签层级：可见星座名，学科名与知识点标题不可见。
        assertEquals(listOf("几何证明"), constellationLabels())
        assertEquals(emptyList<String>(), subjectLabels())
        assertEquals(emptyList<String>(), nodeTitleTags())

        resetView()
        assertEquals("重置后缩放恢复 1.0 倍", "缩放 1.0 倍", zoomState())
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(0)
        val restored = listOf("jm-1", "jm-2", "jm-3").map { center("map_node_seed:$it") }
        initial.indices.forEach { i ->
            assertTrue(
                "重置后第 $i 颗星应回到初始投影（位移 ${distance(initial[i], restored[i])}dp）",
                distance(initial[i], restored[i]) < 0.75f,
            )
        }
        composeRule.onNodeWithTag("map_node_seed:jm-2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("未开始")
    }

    // ---------------------------------------------------------------------
    // 布局 / 运行时关联
    // ---------------------------------------------------------------------

    @Test
    fun `related stars cluster together while isolated stars stay apart and subjects stay separated`() {
        setMapSeed(profile = allJunior)
        val m1 = center("map_node_seed:jm-1")
        val m2 = center("map_node_seed:jm-2")
        val m3 = center("map_node_seed:jm-3")
        val p1 = center("map_node_seed:jp-1")
        val p2 = center("map_node_seed:jp-2")
        val p3 = center("map_node_seed:jp-3")

        val mathPair = distance(m1, m2)
        val physicsPair = distance(p1, p2)
        assertTrue("数学关联对 jm-1/jm-2 应靠近（实际 ${mathPair}dp）", mathPair < 45f)
        assertTrue("物理关联对 jp-1/jp-2 应靠近（实际 ${physicsPair}dp）", physicsPair < 45f)
        // 孤立点不应与星座星点重叠；星座的视觉辨识由星座主题名（缩放后）与连线给出，
        // 3D 布局层面的组内/组间距离由 SeedStarLayoutTest/UnifiedStarLayoutTest 锁定。
        assertTrue("数学孤立点 jm-3 不应与关联对重叠", distance(m1, m3) > 4f && distance(m2, m3) > 4f)
        assertTrue("物理孤立点 jp-3 不应与关联对重叠", distance(p1, p3) > 4f && distance(p2, p3) > 4f)

        // 不同学科之间靠距离区分：任意跨学科星点距离都应明显大于同学科内关联对距离。
        val cross = listOf(m1, m2, m3).flatMap { m -> listOf(p1, p2, p3).map { p -> distance(m, p) } }
        val minCross = cross.minOrNull() ?: 0f
        assertTrue("不同学科的星点应相距较远（最近跨学科距离 ${minCross}dp，学科内关联对 ${minOf(mathPair, physicsPair)}dp）", minCross > 80f)
        assertTrue("跨学科距离应明显大于同学科关联距离（${minCross}dp vs ${maxOf(mathPair, physicsPair)}dp）", minCross > maxOf(mathPair, physicsPair) * 4f)
        assertNoSeedTitlesOnCanvas()
    }

    @Test
    fun `same session notes add runtime relation so three points form one small cluster`() {
        val notes = listOf(
            note("n1", "二元一次方程组的解法", sessionId = "s-shared"),
            note("n2", "全等三角形的判定", sessionId = "s-shared"),
        )
        setMapSeed(profile = mathOnly, notes = notes)
        // 同会话运行时补边后仍是一张统一星图；学科层级出现「数学」，星座名「几何证明」由内容簇给出。
        assertDefaultMapChrome()
        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("学习中 2").assertExists()
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)

        val m1 = center("map_node_seed:jm-1")
        val m2 = center("map_node_seed:jm-2")
        val m3 = center("map_node_seed:jm-3")
        // jm-1-jm-2 为内容标注；jm-1 与 jm-3 同属 s-shared → 运行时补边，三点成一个小簇。
        assertTrue("同会话应把 jm-1/jm-3 聚到一起（实际 ${distance(m1, m3)}dp）", distance(m1, m3) < 45f)
        assertTrue("三点簇内 jm-2/jm-3 也应靠近（实际 ${distance(m2, m3)}dp）", distance(m2, m3) < 45f)
        assertTrue("三点簇内 jm-1/jm-2 也应靠近（实际 ${distance(m1, m2)}dp）", distance(m1, m2) < 45f)
    }

    @Test
    fun `tapping a star center on the map canvas opens its detail without a title label`() {
        setMapSeed(profile = mathOnly)
        assertNoSeedTitlesOnCanvas()
        assertEquals(emptyList<String>(), nodeTitleTags())

        val canvas = composeRule.onNodeWithTag("map_cloud_canvas")
        val canvasBounds = canvas.getUnclippedBoundsInRoot()
        val starBounds = composeRule.onNodeWithTag("map_node_seed:jm-2").getUnclippedBoundsInRoot()
        val dx = (starBounds.left + starBounds.right) / 2 - canvasBounds.left
        val dy = (starBounds.top + starBounds.bottom) / 2 - canvasBounds.top
        canvas.performTouchInput {
            val point = Offset(dx.toPx(), dy.toPx())
            down(0, point)
            up(0)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithText("反比例函数").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("未开始")
        composeRule.onNodeWithText("反比例函数 的简介。").assertExists()
        // 轻触不应触发缩放/平移，故不出现重置。
        composeRule.onAllNodesWithTag("map_cloud_reset").assertCountEquals(0)
    }
}
