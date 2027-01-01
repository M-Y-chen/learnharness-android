package com.mychen.learnharness.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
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
 * 1.9.4 知识星系（云图 / 框图）：
 *  - 无记录：预置种子星系整片灰色骨架（未开始）；
 *  - 自学命中/显式关联：学习中（领域色微亮）→ 已掌握（领域色高亮+光晕）；
 *  - 未被吸收的笔记：中性白星「我的星团」；
 *  - 灰点详情 = 简介 + 关联卡片正文 +「学习这个知识点」；已点亮 = 掌握度/稳定度 + 要点正文 + 去复习；
 *  - 框图同规则；方向过滤；缩放/重置保留；ⓘ 规则更新。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class KnowledgeMapSeedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun point(id: String, clusterId: String, title: String, recommended: Boolean, order: Int, vararg aliases: String) =
        SeedPoint(
            id = id,
            clusterId = clusterId,
            cardId = id,
            title = title,
            summary = "$title 的简介。",
            aliases = aliases.toList(),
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
        version = 2,
        publishedAt = "2026-12-31",
        stages = listOf(SeedStage("junior", "初中", "初中内容", 1)),
        clusters = listOf(
            SeedCluster("junior-math", "junior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
            SeedCluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, "#5B9CF6", 2),
        ),
        points = listOf(
            point("jm-1", "junior-math", "二元一次方程组", true, 1, "消元法").copy(relatedPointIds = listOf("jm-2")),
            point("jm-2", "junior-math", "反比例函数", true, 2, "反比例函数图象").copy(relatedPointIds = listOf("jm-1")),
            point("jm-3", "junior-math", "全等三角形", false, 3, "三角形全等"),
            point("jp-1", "junior-physics", "密度与物质鉴别", true, 1, "物质的密度").copy(relatedPointIds = listOf("jp-2")),
            point("jp-2", "junior-physics", "声音的产生与传播", true, 2, "声音的传播").copy(relatedPointIds = listOf("jp-1")),
            point("jp-3", "junior-physics", "串联与并联电路", false, 3, "串并联电路"),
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
    ) {
        reviewCalls.clear()
        learned.clear()
        notesCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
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

    @Test
    fun `no records shows the grey seed galaxy skeleton with counts`() {
        setMapSeed(profile = allJunior)

        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("已掌握 0").assertExists()
        composeRule.onNodeWithText("学习中 0").assertExists()
        composeRule.onNodeWithText("未开始 6").assertExists()
        composeRule.onNodeWithTag("map_empty_start").assertDoesNotExist()
        composeRule.onNodeWithTag("map_cloud_list").assertExists()
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(2)
        composeRule.onNodeWithText("数学").assertExists()
        composeRule.onNodeWithText("物理").assertExists()
        // 星图不常驻任何知识点标题（星系名与计数仍在）；标题只在点按后的详情与框图里出现。
        listOf("二元一次方程组", "反比例函数", "全等三角形", "密度与物质鉴别", "声音的产生与传播", "串联与并联电路").forEach { title ->
            composeRule.onAllNodesWithText(title).assertCountEquals(0)
        }

        listOf("jm-1", "jm-2", "jm-3", "jp-1", "jp-2", "jp-3").forEach { id ->
            composeRule.onNodeWithTag("map_node_seed:$id").assertExists()
        }
        assertEquals("二元一次方程组，未开始", nodeDescription("map_node_seed:jm-1"))
        assertEquals("声音的产生与传播，未开始", nodeDescription("map_node_seed:jp-2"))
    }

    @Test
    fun `info dialog explains domain lighting white stars and matching rules`() {
        setMapSeed(profile = mathOnly)
        composeRule.onNodeWithTag("map_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_info_dialog").assertExists()
        composeRule.onNodeWithText("领域色", substring = true).assertExists()
        composeRule.onNodeWithText("中性星点", substring = true).assertExists()
        composeRule.onNodeWithText("不常驻标题", substring = true).assertExists()
        composeRule.onNodeWithText("真实关联", substring = true).assertExists()
        composeRule.onNodeWithText("固定随机布局", substring = true).assertExists()
        composeRule.onNodeWithText("框图保留知识点标题", substring = true).assertExists()
        // 第一段（关联来源）与第三段（连线含义）都提到同一学习会话。
        composeRule.onAllNodesWithText("同一学习会话", substring = true).onFirst().assertExists()
        composeRule.onNodeWithText("点亮方式", substring = true).assertExists()
        composeRule.onNodeWithText("不会伪造推理链", substring = true).assertExists()
        composeRule.onNodeWithTag("map_info_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_info_dialog").assertDoesNotExist()
    }

    @Test
    fun `matched notes light seeds as learning and grey point opens intro with learn action`() {
        val notes = listOf(
            note("n1", "二元一次方程组的解法", content = "用消元法解方程组。"),
            note("n2", "全等三角形的判定", content = "全等三角形的判定方法。"),
        )
        setMapSeed(profile = mathOnly, notes = notes)

        composeRule.onNodeWithText("已掌握 0").assertExists()
        composeRule.onNodeWithText("学习中 2").assertExists()
        composeRule.onNodeWithText("未开始 1").assertExists()
        assertEquals("二元一次方程组，学习中", nodeDescription("map_node_seed:jm-1"))
        assertEquals("全等三角形，学习中", nodeDescription("map_node_seed:jm-3"))
        assertEquals("反比例函数，未开始", nodeDescription("map_node_seed:jm-2"))

        // 已点亮（学习中）：掌握度、简介、你的要点正文；无复习条目时不得出现去复习。
        composeRule.onNodeWithTag("map_node_seed:jm-1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("学习中")
        composeRule.onNodeWithText("二元一次方程组 的简介。").assertExists()
        composeRule.onNodeWithText("来源：预置知识星系 · 数学").assertExists()
        // 要点正文由 MarkdownText（AndroidView）渲染，不在 Compose 语义树里：断言内容容器存在；
        // 正文文本本身由 SeedMapBuilderTest 在数据层断言。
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

        composeRule.onNodeWithText("已掌握 1").assertExists()
        composeRule.onNodeWithText("未开始 2").assertExists()
        assertEquals("反比例函数，已掌握", nodeDescription("map_node_seed:jm-2"))
        // 笔记已被吸收，不重复显示白星。
        composeRule.onNodeWithTag("map_node_android:note:n1").assertDoesNotExist()
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(1)

        composeRule.onNodeWithTag("map_node_seed:jm-2").performClick()
        composeRule.waitForIdle()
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
    fun `unmatched notes stay as neutral stars in my clusters`() {
        val n = note("n1", "我的独立主题", sessionTitle = "我的自学", content = "我的独立内容。")
        setMapSeed(profile = mathOnly, notes = listOf(n))

        composeRule.onNodeWithText("未开始 4").assertExists()
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(2)
        composeRule.onNodeWithText("我的自学").assertExists()
        composeRule.onNodeWithTag("map_node_seed:jm-1").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n1").assertExists()
        assertEquals("我的独立主题，未开始", nodeDescription("map_node_android:note:n1"))
        // 我的星团同样只画星点、不显示标题、不连线。
        composeRule.onAllNodesWithText("我的独立主题").assertCountEquals(0)

        composeRule.onNodeWithTag("map_node_android:note:n1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("我的独立主题").assertExists()
        composeRule.onNodeWithText("来源：安卓端知识").assertExists()
        composeRule.onNodeWithTag("map_detail_seed_summary").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_learn").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_content").assertExists()
        composeRule.onNodeWithTag("map_detail_notes").assertExists()
    }

    @Test
    fun `block diagram uses the same grey and lit rules and opens seed detail`() {
        val n = note("n1", "二元一次方程组的解法", content = "用消元法解方程组。")
        val mastered = item("n1", "二元一次方程组的解法")
        setMapSeed(profile = mathOnly, notes = listOf(n), items = listOf(mastered))

        composeRule.onNodeWithTag("map_mode_block").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_block_list").assertExists()
        // 框图保留文字标题（与星图的无标题相对）。
        composeRule.onNodeWithText("二元一次方程组").assertExists()
        composeRule.onNodeWithText("反比例函数").assertExists()
        composeRule.onNodeWithText("全等三角形").assertExists()
        composeRule.onNodeWithTag("block_node_seed:jm-1").assertExists()
        composeRule.onNodeWithTag("block_node_seed:jm-2").assertExists()
        composeRule.onNodeWithTag("block_node_seed:jm-3").assertExists()
        composeRule.onNodeWithText("已掌握 · 稳定度 12 天", substring = true).assertExists()
        composeRule.onAllNodesWithText("未开始 · 点开看简介").assertCountEquals(2)

        composeRule.onNodeWithTag("block_node_seed:jm-2").performClick()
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

        composeRule.onNodeWithText("未开始 3").assertExists()
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(1)
        composeRule.onNodeWithTag("map_node_seed:jm-1").assertExists()
        composeRule.onNodeWithTag("map_node_seed:jp-1").assertDoesNotExist()
        composeRule.onNodeWithText("物理").assertDoesNotExist()
    }

    @Test
    fun `pinch zoom and reset still work on seed galaxies and tap opens detail`() {
        setMapSeed(profile = allJunior)
        val canvas = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst()
        assertEquals("缩放 1.0 倍", zoomState())

        canvas.performTouchInput {
            val c = center
            down(0, c + Offset(-30f, 0f))
            down(1, c + Offset(30f, 0f))
            moveTo(0, c + Offset(-90f, 0f), delayMillis = 64L)
            moveTo(1, c + Offset(90f, 0f), delayMillis = 64L)
            moveTo(0, c + Offset(-150f, 0f), delayMillis = 64L)
            moveTo(1, c + Offset(150f, 0f), delayMillis = 64L)
            up(0)
            up(1)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_cloud_reset").assertExists()
        val zoomed = zoomState().removePrefix("缩放 ").removeSuffix(" 倍").toFloatOrNull() ?: -1f
        assertTrue("双指张开后应放大（实际 $zoomed 倍）", zoomed > 1.15f)

        composeRule.onNodeWithTag("map_cloud_reset").assertExists().performClick()
        composeRule.waitForIdle()
        assertEquals("缩放 1.0 倍", zoomState())
        composeRule.onNodeWithTag("map_cloud_reset").assertDoesNotExist()

        composeRule.onNodeWithTag("map_node_seed:jm-1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithText("二元一次方程组 的简介。").assertExists()
    }

    private fun zoomState(): String {
        val node = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst().fetchSemanticsNode()
        return node.config[SemanticsProperties.StateDescription]
    }

    @Test
    fun `related stars cluster together while isolated stars stay apart`() {
        setMapSeed(profile = allJunior)
        val m1 = center("map_node_seed:jm-1")
        val m2 = center("map_node_seed:jm-2")
        val m3 = center("map_node_seed:jm-3")
        val p1 = center("map_node_seed:jp-1")
        val p2 = center("map_node_seed:jp-2")
        val p3 = center("map_node_seed:jp-3")

        assertTrue("数学关联对 jm-1/jm-2 应靠近（实际 ${distance(m1, m2)}dp）", distance(m1, m2) < 55f)
        assertTrue("数学孤立点 jm-3 应远离关联对", distance(m1, m3) > distance(m1, m2))
        assertTrue("数学孤立点 jm-3 应远离关联对", distance(m2, m3) > distance(m1, m2))
        assertTrue("物理关联对 jp-1/jp-2 应靠近（实际 ${distance(p1, p2)}dp）", distance(p1, p2) < 55f)
        assertTrue("物理孤立点 jp-3 应远离关联对", distance(p1, p3) > distance(p1, p2))
        assertTrue("物理孤立点 jp-3 应远离关联对", distance(p2, p3) > distance(p1, p2))
        // 两个星系用各自固定的种子，布局不重合。
        assertTrue("不同星系应有各自独立的星点位置", distance(m1, p1) > 5f)
    }

    @Test
    fun `same session notes add runtime relation so three points form one small cluster`() {
        val notes = listOf(
            note("n1", "二元一次方程组的解法", sessionId = "s-shared"),
            note("n2", "全等三角形的判定", sessionId = "s-shared"),
        )
        setMapSeed(profile = mathOnly, notes = notes)
        val m1 = center("map_node_seed:jm-1")
        val m2 = center("map_node_seed:jm-2")
        val m3 = center("map_node_seed:jm-3")
        // jm-1-jm-2 为内容标注；jm-1 与 jm-3 同属 s-shared → 运行时补边，三点成一个小簇。
        assertTrue("同会话应把 jm-1/jm-3 聚到一起（实际 ${distance(m1, m3)}dp）", distance(m1, m3) < 55f)
        assertTrue("三点簇内 jm-2/jm-3 也应靠近（实际 ${distance(m2, m3)}dp）", distance(m2, m3) < 55f)
        assertTrue("三点簇内 jm-1/jm-2 也应靠近（实际 ${distance(m1, m2)}dp）", distance(m1, m2) < 55f)
    }

    @Test
    fun `tapping a star center on the map canvas opens its detail without a title label`() {
        setMapSeed(profile = mathOnly)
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
    }
}
