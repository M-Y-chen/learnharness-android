package com.mychen.learnharness.ui.screens

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 复习页「复习测试模式」UI：
 * - testMode 关：不显示全局按钮与条目菜单测试入口；
 * - testMode 开：列表顶部「测试：全部立即到期」+ 结果反馈；条目菜单「立即到期（测试）」仅在确实会变更时显示
 *   （未到期或带 snooze，未暂停），点击回调并关闭菜单；暂停项不显示。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ReviewTestModeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var state: MutableState<ReviewUiState>
    private var forceAllCalls = 0
    private var forceAllResult = 0
    private var forceDueResult = true
    private val forceDueCalls = mutableListOf<String>()

    @Before
    fun setUp() {
        forceAllCalls = 0
        forceAllResult = 0
        forceDueResult = true
        forceDueCalls.clear()
    }

    private fun setReview(
        initial: ReviewUiState = testReviewState(),
        testMode: Boolean = true,
    ) {
        state = mutableStateOf(initial)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ReviewScreen(
                    review = state.value,
                    now = { testNowMs() },
                    clockTickMillis = 0L,
                    testMode = testMode,
                    onForceAllDue = {
                        forceAllCalls++
                        forceAllResult
                    },
                    onForceDue = { id ->
                        forceDueCalls += id
                        forceDueResult
                    },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun scrollListTo(tag: String) {
        composeRule.onNodeWithTag("review_list").performScrollToNode(hasTestTag(tag))
    }

    private val itemNA = "android:note:nA" // 今天到期（无 snooze）
    private val itemNB = "android:note:nB" // 逾期（无 snooze）
    private val itemNC = "android:note:nC" // 明天到期
    private val itemND = "android:note:nD" // 已暂停
    private val itemNS = "android:note:nS" // 今天到期但有 snooze

    private fun stateWithSnoozed(): ReviewUiState {
        val snoozed = testItem(
            id = itemNS,
            title = "稍后项",
            dueDay = TEST_TODAY,
            snoozeUntil = testIso(TEST_TODAY, 15, 0),
        )
        return testReviewState(items = defaultTestItems() + snoozed)
    }

    // -----------------------------------------------------------------------
    // testMode 关
    // -----------------------------------------------------------------------

    @Test
    fun `test mode off hides global button and per-item force due entry`() {
        setReview(testMode = false)

        composeRule.onNodeWithTag("review_test_force_all").assertDoesNotExist()
        composeRule.onNodeWithTag("review_test_force_all_result").assertDoesNotExist()

        scrollListTo("review_all_more_$itemNC")
        composeRule.onNodeWithTag("review_all_more_$itemNC").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemNC").assertDoesNotExist()
        // 既有菜单仍在。
        composeRule.onNodeWithTag("review_all_start_$itemNC").assertExists()
    }

    // -----------------------------------------------------------------------
    // 全局「全部立即到期」
    // -----------------------------------------------------------------------

    @Test
    fun `test mode on shows global force all and reports changed count near the button`() {
        forceAllResult = 2
        setReview(testMode = true)

        composeRule.onNodeWithTag("review_test_force_all").assertExists()
        composeRule.onNodeWithText("测试：全部立即到期").assertExists()
        composeRule.onNodeWithTag("review_test_force_all").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(1, forceAllCalls) }
        composeRule.onNodeWithTag("review_test_force_all_result").assertExists()
        composeRule.onNodeWithText("已将 2 条设为今天到期").assertExists()
    }

    @Test
    fun `test mode force all with zero changed reports no items need change`() {
        forceAllResult = 0
        setReview(testMode = true)

        composeRule.onNodeWithTag("review_test_force_all").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(1, forceAllCalls) }
        composeRule.onNodeWithTag("review_test_force_all_result").assertExists()
        composeRule.onNodeWithText("没有需要修改的条目").assertExists()
    }

    @Test
    fun `global force all is hidden when all items are suspended`() {
        val suspendedOnly = defaultTestItems().filter { it.suspended }
        setReview(initial = testReviewState(items = suspendedOnly), testMode = true)

        composeRule.onNodeWithTag("review_test_force_all").assertDoesNotExist()
    }

    // -----------------------------------------------------------------------
    // 条目菜单「立即到期（测试）」
    // -----------------------------------------------------------------------

    @Test
    fun `future item shows force due in all-items menu and invokes callback then closes menu`() {
        setReview(testMode = true)

        scrollListTo("review_all_more_$itemNC")
        composeRule.onNodeWithTag("review_all_more_$itemNC").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemNC").assertExists()
        composeRule.onNodeWithText("立即到期（测试）").assertExists()

        composeRule.onNodeWithTag("review_force_due_$itemNC").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(listOf(itemNC), forceDueCalls) }
        composeRule.onNodeWithTag("review_force_due_$itemNC").assertDoesNotExist()
    }

    @Test
    fun `snoozed due item shows force due in both task card and all-items menus`() {
        setReview(initial = stateWithSnoozed(), testMode = true)

        // 今日任务卡片（当天到期但有 snooze → 仍会变更）。
        scrollListTo("review_task_more_$itemNS")
        composeRule.onNodeWithTag("review_task_more_$itemNS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemNS").assertExists()

        composeRule.onNodeWithTag("review_force_due_$itemNS").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf(itemNS), forceDueCalls) }
        composeRule.onNodeWithTag("review_force_due_$itemNS").assertDoesNotExist()

        // 全部知识点列表菜单同样显示。
        scrollListTo("review_all_more_$itemNS")
        composeRule.onNodeWithTag("review_all_more_$itemNS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemNS").assertExists()
    }

    @Test
    fun `already due item without snooze hides force due entry`() {
        setReview(testMode = true)

        scrollListTo("review_all_more_$itemNA")
        composeRule.onNodeWithTag("review_all_more_$itemNA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemNA").assertDoesNotExist()
        // 既有操作不受影响。
        composeRule.onNodeWithTag("review_all_start_$itemNA").assertExists()
        composeRule.onNodeWithTag("review_all_suspend_$itemNA").assertExists()
    }

    @Test
    fun `overdue item without snooze hides force due entry`() {
        setReview(testMode = true)

        scrollListTo("review_all_more_$itemNB")
        composeRule.onNodeWithTag("review_all_more_$itemNB").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemNB").assertDoesNotExist()
    }

    @Test
    fun `suspended item hides force due entry`() {
        setReview(testMode = true)

        scrollListTo("review_all_more_$itemND")
        composeRule.onNodeWithTag("review_all_more_$itemND").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_force_due_$itemND").assertDoesNotExist()
        composeRule.onNodeWithTag("review_all_suspend_$itemND").assertExists()
    }
}
