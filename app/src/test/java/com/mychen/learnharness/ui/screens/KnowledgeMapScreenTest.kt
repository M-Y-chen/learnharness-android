package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.review.FsrsCard
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 知识云图 / 框图：数据展示、节点详情、掌握度与操作入口。 */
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
        composeRule.onNodeWithTag("map_summary").assertTextContains("已掌握 1 · 学习中 1 · 未开始 1", substring = true)
        composeRule.onNodeWithTag("map_cloud_list").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n1").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n2").assertExists()
        composeRule.onNodeWithTag("map_node_android:note:n3").assertExists()
        composeRule.onNodeWithText("条件概率").assertExists()
        composeRule.onNodeWithText("贝叶斯公式").assertExists()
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
    fun `block diagram shows grouped boxes and opens node detail`() {
        setMap()
        composeRule.onNodeWithTag("map_mode_block").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("map_block_list").assertExists()
        composeRule.onNodeWithTag("block_node_android:note:n2").assertExists()
        composeRule.onNodeWithText("贝叶斯定理").assertExists()
        composeRule.onNodeWithTag("block_node_android:note:n2").performClick()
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
        composeRule.onNodeWithTag("map_summary").assertTextContains("已掌握 0 · 学习中 0 · 未开始 1", substring = true)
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
}
