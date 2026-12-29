package com.mychen.learnharness.ui.screens

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.assertIsSelected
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
 * 通知点击打开复习：真实 MainActivity + LearnHarnessApp + MainViewModel（Robolectric 集成）。
 * 验证冷启动 extra、onNewIntent、消费 extra 与底栏复习 tab。
 *
 * 说明：这里用 `Robolectric.buildActivity` 而非 `ActivityScenario`。在 Robolectric 下对
 * `ActivityScenario.onActivity { onNewIntent(...) }` 之后再 `close()` 会等待 Activity 销毁回调而死锁；
 * ActivityController 的生命周期推进是同步的，更稳定。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ReviewNavigationTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var controller: ActivityController<MainActivity>? = null

    @After
    fun tearDown() {
        // 同步推进生命周期到销毁，避免 Activity/Compose 残留影响后续测试。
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

    private fun waitForHomeTab() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("tab_home").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_home").assertIsSelected()
    }

    private fun waitForReviewTab() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("review_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_list").assertExists()
        composeRule.onNodeWithTag("tab_review").assertIsSelected()
    }

    @Test
    fun `cold start with open_review extra lands on review tab and consumes extra`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val intent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)

        val activity = launch(intent)
        waitForReviewTab()
        assertFalse(
            "open_review extra 应被消费，避免重建重复跳转",
            activity.intent.hasExtra(MainActivity.EXTRA_OPEN_REVIEW),
        )
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `onNewIntent while running switches from home to review tab`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val activity = launch()
        waitForHomeTab()
        composeRule.onNodeWithTag("review_list").assertDoesNotExist()

        // 模拟通知点击（Manifest singleTop → 系统回调 onNewIntent）
        val newIntent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)
        controller?.newIntent(newIntent)
        composeRule.waitForIdle()
        waitForReviewTab()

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
        waitForHomeTab()

        composeRule.onNodeWithTag("tab_review").performClick()
        composeRule.waitForIdle()
        waitForReviewTab()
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

        waitForReviewTab()
        composeRule.onNodeWithTag("review_settings_back").assertDoesNotExist()
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `review tab can be opened from bottom navigation and back returns home`() {
        launch()
        waitForHomeTab()

        // 四个底栏 tab：学习 / 要点 / 复习 / 设置
        composeRule.onNodeWithTag("tab_home").assertExists()
        composeRule.onNodeWithTag("tab_notes").assertExists()
        composeRule.onNodeWithTag("tab_review").assertExists()
        composeRule.onNodeWithTag("tab_settings").assertExists()

        composeRule.onNodeWithTag("tab_review").performClick()
        composeRule.waitForIdle()
        waitForReviewTab()
        composeRule.onNodeWithTag("review_clock").assertExists()
        // 空数据时统计为 0（滚动到统计卡片，避免窗口尺寸差异导致未组合）
        composeRule.onNodeWithTag("review_list").performScrollToNode(hasTestTag("review_stat_today"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_stat_today").assertTextEquals("0")

        // 返回学习 tab
        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_home").assertIsSelected()
        composeRule.onNodeWithTag("review_list").assertDoesNotExist()
    }
}
