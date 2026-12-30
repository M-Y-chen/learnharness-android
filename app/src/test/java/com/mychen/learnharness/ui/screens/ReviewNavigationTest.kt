package com.mychen.learnharness.ui.screens

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.MainActivity
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

/**
 * 通知点击打开复习 + 隐藏抽屉导航：真实 MainActivity + LearnHarnessApp + MainViewModel（Robolectric 集成）。
 * 验证冷启动 extra、onNewIntent、消费 extra、抽屉进入复习/历史/新的学习，以及不再存在底部导航。
 *
 * 说明：这里用 `Robolectric.buildActivity` 而非 `ActivityScenario`（在 Robolectric 下 ActivityScenario
 * 的 onNewIntent 后再 close 会等待销毁回调而死锁）；ActivityController 的生命周期推进是同步的，更稳定。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ReviewNavigationTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var controller: ActivityController<MainActivity>? = null

    @After
    fun tearDown() {
        runCatching { controller?.pause()?.stop()?.destroy() }
        controller = null
    }

    private fun launch(intent: Intent? = null): MainActivity {
        val c = if (intent != null) {
            Robolectric.buildActivity(MainActivity::class.java, intent)
        } else {
            Robolectric.buildActivity(MainActivity::class.java)
        }
        controller = c
        return c.setup().get()
    }

    private fun waitForLanding() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("landing_heading").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("landing_heading").assertExists()
    }

    private fun waitForReview() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("review_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_list").assertExists()
    }

    /** 点开当前页左上角菜单并等抽屉动画结束。 */
    private fun openDrawerFrom(tag: String) {
        composeRule.onNodeWithTag(tag).performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_new_learning").assertIsDisplayed()
    }

    private fun openReviewFromDrawer() {
        openDrawerFrom("landing_open_menu")
        composeRule.onNodeWithTag("drawer_review").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForReview()
    }

    @Test
    fun `cold start with open_review extra lands on review and consumes extra`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val intent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)

        val activity = launch(intent)
        waitForReview()
        composeRule.onNodeWithTag("review_open_menu").assertExists()
        assertFalse(
            "open_review extra 应被消费，避免重建重复跳转",
            activity.intent.hasExtra(MainActivity.EXTRA_OPEN_REVIEW),
        )
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `onNewIntent while running switches from landing to review`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val activity = launch()
        waitForLanding()
        composeRule.onNodeWithTag("review_list").assertDoesNotExist()

        // 模拟通知点击（Manifest singleTop → 系统回调 onNewIntent）
        val newIntent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)
        controller?.newIntent(newIntent)
        composeRule.waitForIdle()
        waitForReview()

        assertFalse(
            "open_review extra 应被消费",
            activity.intent.hasExtra(MainActivity.EXTRA_OPEN_REVIEW),
        )
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `onNewIntent while review settings page is open returns to review root`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val activity = launch()
        waitForLanding()

        openReviewFromDrawer()
        composeRule.onNodeWithTag("review_list")
            .performScrollToNode(hasTestTag("review_open_settings"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_back").assertExists()

        // 模拟通知点击（已在复习 tab 的设置子页；仅切 tab 不会关闭子页）
        val newIntent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)
        controller?.newIntent(newIntent)
        composeRule.waitForIdle()

        waitForReview()
        composeRule.onNodeWithTag("review_settings_back").assertDoesNotExist()
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `hidden drawer exposes every destination and replaces bottom navigation`() {
        launch()
        waitForLanding()

        // 不再有底部导航；入口页只有对话与左上角菜单。
        composeRule.onNodeWithTag("tab_home").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_notes").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_review").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_settings").assertDoesNotExist()

        openDrawerFrom("landing_open_menu")
        composeRule.onNodeWithTag("drawer_history").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_notes").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_review").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_practice").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_learning_options").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_settings").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_plan_hint").assertExists()

        // 进入复习：顶栏变成菜单按钮；通知点击所依赖的复习页仍完整可用。
        composeRule.onNodeWithTag("drawer_review").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForReview()
        composeRule.onNodeWithTag("review_open_menu").assertExists()
        composeRule.onNodeWithTag("review_clock").assertExists()
        composeRule.onNodeWithTag("review_list").performScrollToNode(hasTestTag("review_stat_today"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_stat_today").assertTextEquals("0")

        // 从复习页菜单回到「新的学习」，恢复只有对话框的入口。
        openDrawerFrom("review_open_menu")
        composeRule.onNodeWithTag("drawer_new_learning").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForLanding()
        composeRule.onNodeWithTag("review_list").assertDoesNotExist()
    }

    @Test
    fun `history is reachable from drawer and new learning returns to landing`() {
        launch()
        waitForLanding()

        openDrawerFrom("landing_open_menu")
        composeRule.onNodeWithTag("drawer_history").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("history_open_menu").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("history_open_menu").assertExists()
        composeRule.onNodeWithTag("history_list").assertDoesNotExist()
        composeRule.onNodeWithTag("history_new_learning").assertExists()

        openDrawerFrom("history_open_menu")
        composeRule.onNodeWithTag("drawer_new_learning").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForLanding()
    }
}
