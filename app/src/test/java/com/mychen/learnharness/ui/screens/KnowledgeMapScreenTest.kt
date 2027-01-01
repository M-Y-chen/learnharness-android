package com.mychen.learnharness.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.mychen.learnharness.data.model.NotePoint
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

/**
 * 1.9.5 统一星图（无种子参数，纯笔记/复习聚类）：数据展示、节点详情、掌握度与操作入口；
 * 顶部只显示已掌握/学习中（都为 0 时隐藏整行），不显示未开始与总数；默认不显示任何标题；
 * 「框图」按钮/树状视图已彻底移除（不再有 map_mode_block / map_block_list / block_node_*）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class KnowledgeMapScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var reviewCalls = mutableListOf<String>()
    private var notesCalls = 0
    private var learningCalls = 0

    private fun note(
        id: String,
        title: String,
        sessionId: String = "s1",
        sessionTitle: String = "贝叶斯定理",
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 1,
        title = title,
        content = "**$title** 的详细内容。\n\n第二段内容。",
        createdAt = 1,
        updatedAt = 1,
    )

    private fun item(
        noteId: String,
        title: String,
        stability: Double,
        reps: Int,
        rating: Int,
        dueDay: String = "2027-01-01",
    ) = ReviewItem(
        id = ReviewSources.itemIdFor(noteId),
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = noteId,
        sourceSessionId = "s1",
        sourceTitle = "贝叶斯定理",
        title = title,
        content = "**$title** 的详细内容。",
        createdAt = "2026-12-29T00:00:00Z",
        updatedAt = "2026-12-29T00:00:00Z",
        fsrs = FsrsCard(stability = stability, reps = reps, dueDay = dueDay),
        history = listOf(ReviewHistoryEntry(at = "2026-12-30T00:00:00Z", rating = rating)),
    )

    private val notes = listOf(
        note("n1", "条件概率"),
        note("n2", "贝叶斯公式"),
        note("n3", "全概率公式"),
    )

    private val mastered = item("n1", "条件概率", stability = 12.0, reps = 3, rating = 4)
    private val learning = item("n2", "贝叶斯公式", stability = 2.31, reps = 1, rating = 3)

    private fun setMap(
        mapNotes: List<NotePoint> = notes,
        items: List<ReviewItem> = listOf(mastered, learning),
    ) {
        reviewCalls = mutableListOf()
        notesCalls = 0
        learningCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                KnowledgeMapScreen(
                    notes = mapNotes,
                    review = ReviewUiState(loaded = true, items = items, today = "2026-12-30"),
                    onOpenMenu = {},
                    onStartReview = { id ->
                        reviewCalls += id
                        true
                    },
                    onOpenNotes = { notesCalls++ },
                    onStartLearning = { learningCalls++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `shows mastery counts and cloud nodes`() {
        setMap()
        composeRule.onNodeWithTag("map_summary").assertExists()
        composeRule.onNodeWithText("已掌握 1").assertExists()
        composeRule.onNodeWithText("学习中 1").assertExists()
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("个知识点", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(1)
        composeRule.onNodeWithTag("map_cloud_list").assertDoesNotExist()
        composeRule.onNodeWithTag("map_node_android:note:n1").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n2").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n3").assertExists()
        // 默认全图（缩放 1.0 倍）不显示知识点标题与任何层级标签。
        composeRule.onAllNodesWithText("条件概率").assertCountEquals(0)
        composeRule.onAllNodesWithText("贝叶斯公式").assertCountEquals(0)
        assertEquals(emptyList<String>(), tagsWithPrefix("map_node_title_"))
        assertEquals(emptyList<String>(), tagsWithPrefix("map_subject_"))
        assertEquals(emptyList<String>(), tagsWithPrefix("map_constellation_"))
        assertEquals("缩放 1.0 倍", zoomState())
    }

    @Test
    fun `opening a mastered node shows details and can start review`() {
        setMap()
        composeRule.onNodeWithTag("map_node_android:note:n1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("已掌握")
        composeRule.onNodeWithText("复习稳定度 12 天", substring = true).assertExists()
        composeRule.onNodeWithText("已复习 3 次", substring = true).assertExists()
        composeRule.onNodeWithText("最近自评：轻松", substring = true).assertExists()
        composeRule.onNodeWithText("下次复习：2027-01-01", substring = true).assertExists()

        composeRule.onNodeWithTag("map_detail_review").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf("android:note:n1"), reviewCalls) }
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
    }

    @Test
    fun `block diagram mode and its tags no longer exist while legacy cloud stays usable`() {
        setMap()
        // 1.9.5 移除框图：模式切换按钮、框图列表与框图节点 tag 均不存在；主界面也不再出现「框图」文案。
        composeRule.onNodeWithTag("map_mode_block").assertDoesNotExist()
        composeRule.onNodeWithTag("map_mode_cloud").assertDoesNotExist()
        composeRule.onNodeWithTag("map_block_list").assertDoesNotExist()
        composeRule.onAllNodesWithTag("block_node_android:note:n2").assertCountEquals(0)
        composeRule.onAllNodesWithText("框图", substring = true).assertCountEquals(0)
        composeRule.onNodeWithText("掌握规则", substring = true).assertDoesNotExist()

        // 统一星图仍可打开详情（不再有框图视图）。
        composeRule.onNodeWithTag("map_cloud_canvas").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithTag("map_detail_mastery").assertTextContains("学习中")
        composeRule.onNodeWithTag("map_detail_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertDoesNotExist()
    }

    @Test
    fun `not yet enrolled note has no review action and can open notes library`() {
        setMap(mapNotes = listOf(note("n3", "全概率公式")), items = emptyList())
        // 已掌握与学习中均为 0：顶部计数行整行隐藏，也不显示未开始与总数。
        composeRule.onNodeWithTag("map_summary").assertDoesNotExist()
        composeRule.onAllNodesWithText("未开始", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("已掌握", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("学习中", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithTag("map_cloud_canvas").assertCountEquals(1)
        composeRule.onNodeWithTag("map_node_android:note:n3").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("map_detail_review").assertDoesNotExist()
        composeRule.onNodeWithTag("map_detail_notes").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(1, notesCalls) }
    }

    @Test
    fun `empty map offers starting a conversation or opening notes`() {
        setMap(mapNotes = emptyList(), items = emptyList())
        composeRule.onNodeWithText("知识云图还在等第一颗星").assertExists()
        composeRule.onNodeWithTag("map_empty_start").performClick()
        composeRule.runOnIdle { assertEquals(1, learningCalls) }
        composeRule.onNodeWithTag("map_empty_notes").performClick()
        composeRule.runOnIdle { assertEquals(1, notesCalls) }
    }

    @Test
    fun `map rules live in the info dialog instead of the main canvas`() {
        setMap()
        // 1.9.3：主界面不再有说明段与重复图例；说明收进顶栏 ⓘ。
        composeRule.onNodeWithText("点开节点看知识点与掌握程度", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("不会伪造 AI 推理链", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("map_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_info_dialog").assertExists()
        // 1.9.6 统一星图说明：固定 2.5D 视角（不旋转）、按距离区分学科、仅画布带星云肌理、三层缩放标题、学习计划与掌握规则。
        composeRule.onNodeWithText("同一张固定视角的 2.5D 星图", substring = true).assertExists()
        composeRule.onNodeWithText("不同学科靠距离区分", substring = true).assertExists()
        composeRule.onNodeWithText("只有星图画布带星云肌理", substring = true).assertExists()
        composeRule.onNodeWithText("浅色主题使用柔和的浅色星云", substring = true).assertExists()
        composeRule.onNodeWithText("固定 2.5D 视角，不支持拖动旋转", substring = true).assertExists()
        composeRule.onNodeWithText("单指拖动旋转视角", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("单指拖动平移", substring = true).assertExists()
        composeRule.onNodeWithText("双指捏合缩放（朝捏合中心放大）", substring = true).assertExists()
        composeRule.onNodeWithText("放大后先显示学科名", substring = true).assertExists()
        composeRule.onNodeWithText("分组名（锚点 / 模块 / 课程 / 岗位族）", substring = true).assertExists()
        composeRule.onNodeWithText("星座主题名来自内容 v3", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("放大到具体星球时才显示知识点标题", substring = true).assertExists()
        composeRule.onNodeWithText("连线只表示树形归属", substring = true).assertExists()
        composeRule.onNodeWithText("不表示先修关系", substring = true).assertExists()
        composeRule.onNodeWithText("点亮与掌握", substring = true).assertExists()
        composeRule.onNodeWithText("不会伪造推理链", substring = true).assertExists()
        composeRule.onNodeWithText("框图", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("map_info_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_info_dialog").assertDoesNotExist()
    }

    @Test
    fun `unified map supports pinch zoom and reset while tap still opens node detail`() {
        setMap()
        val canvas = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst()
        canvas.assertExists()
        composeRule.onNodeWithTag("map_cloud_reset").assertDoesNotExist()
        assertEquals("缩放 1.0 倍", zoomState())

        // 双指张开：放大该聚类画布。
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
        val zoomed = zoomValue()
        assertTrue("双指张开后应放大（实际 $zoomed 倍）", zoomed > 1.15f)

        // 重置视图：回到初始比例。
        composeRule.onNodeWithTag("map_cloud_reset").assertExists().performClick()
        composeRule.waitForIdle()
        assertEquals("缩放 1.0 倍", zoomState())
        composeRule.onNodeWithTag("map_cloud_reset").assertDoesNotExist()

        // 缩放后点按节点仍能打开知识点内容。
        composeRule.onNodeWithTag("map_node_android:note:n1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_node_detail").assertExists()
        composeRule.onNodeWithText("复习稳定度 12 天", substring = true).assertExists()
    }

    private fun zoomState(): String {
        val node = composeRule.onAllNodesWithTag("map_cloud_canvas").onFirst().fetchSemanticsNode()
        return node.config[SemanticsProperties.StateDescription]
    }

    private fun zoomValue(): Float =
        zoomState().removePrefix("缩放 ").removeSuffix(" 倍").toFloatOrNull() ?: -1f

    private fun tagsWithPrefix(prefix: String): List<String> =
        composeRule.onAllNodes(
            androidx.compose.ui.test.SemanticsMatcher("testTag starts with $prefix") { node ->
                node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)?.startsWith(prefix) == true
            },
        ).fetchSemanticsNodes().mapNotNull {
            it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)
        }
}
