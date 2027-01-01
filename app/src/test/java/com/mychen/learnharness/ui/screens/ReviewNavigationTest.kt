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
import com.mychen.learnharness.data.seed.LearningProfileStore
import com.mychen.learnharness.domain.seed.LearningProfile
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
 * 通知点击打开复习 + 根导航集成：真实 MainActivity + LearnHarnessApp + MainViewModel（Robolectric）。
 * 验证冷启动 extra、onNewIntent、消费 extra；发现/云图/对话三主入口；隐藏抽屉进入历史/复习/设置等。
 *
 * 说明：用 `Robolectric.buildActivity` 而非 `ActivityScenario`（在 Robolectric 下 ActivityScenario
 * 的 onNewIntent 后再 close 会等待销毁回调而死锁）；ActivityController 的生命周期推进同步，更稳定。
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
        // 1.9.4：首次进入主界面前须先有「学段 + 学习方向」档案（引导页）；本组测试聚焦通知导航，
        // 先写入一个最小档案，等价于已完成首次选择的老用户。
        val app = ApplicationProvider.getApplicationContext<Application>()
        val profiles = LearningProfileStore(app)
        if (profiles.load() == null) {
            profiles.save(LearningProfile(stageId = "junior", directions = listOf("junior-math")))
        }
        val c = if (intent != null) {
            Robolectric.buildActivity(MainActivity::class.java, intent)
        } else {
            Robolectric.buildActivity(MainActivity::class.java)
        }
        controller = c
        return c.setup().get()
    }

    private fun waitForDiscover() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("discover_open_menu").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_filter_ai").assertExists()
    }

    private fun waitForLanding() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("landing_heading").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("landing_heading").assertExists()
    }

    private fun waitForMap() {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("map_cloud_canvas").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("map_empty_start").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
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
        composeRule.onNodeWithTag("drawer_discover").assertIsDisplayed()
    }

    private fun openReviewFromDrawer(menuTag: String = "discover_open_menu") {
        openDrawerFrom(menuTag)
        composeRule.onNodeWithTag("drawer_review").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForReview()
    }

    private fun clickPrimary(tag: String) {
        composeRule.onNodeWithTag(tag).performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()
    }

    @Test
    fun `cold start with open_review extra lands on review and consumes extra`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val intent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)

        val activity = launch(intent)
        waitForReview()
        composeRule.onNodeWithTag("review_open_menu").assertExists()
        // 次级页不显示三主入口底栏
        composeRule.onNodeWithTag("primary_tab_discover").assertDoesNotExist()
        assertFalse(
            "open_review extra 应被消费，避免重建重复跳转",
            activity.intent.hasExtra(MainActivity.EXTRA_OPEN_REVIEW),
        )
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `onNewIntent while running switches from discovery to review`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val activity = launch()
        waitForDiscover()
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
        waitForDiscover()

        openReviewFromDrawer()
        composeRule.onNodeWithTag("review_list")
            .performScrollToNode(hasTestTag("review_open_settings"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_back").assertExists()

        // 模拟通知点击（已在复习设置子页；仅切 tab 不会关闭子页）
        val newIntent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_REVIEW, true)
        controller?.newIntent(newIntent)
        composeRule.waitForIdle()

        waitForReview()
        composeRule.onNodeWithTag("review_settings_back").assertDoesNotExist()
        assertFalse("请求应已被 UI 消费", activity.viewModel.openReview.value)
    }

    @Test
    fun `discovery is home with three primary entries and secondary destinations stay in drawer`() {
        launch()
        waitForDiscover()

        // 启动落在发现：三主入口底栏存在；旧的四个底栏 tab 不存在。
        composeRule.onNodeWithTag("primary_tab_discover").assertIsDisplayed()
        composeRule.onNodeWithTag("primary_tab_map").assertIsDisplayed()
        composeRule.onNodeWithTag("primary_tab_chat").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_home").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_notes").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_review").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_settings").assertDoesNotExist()

        // 对话：只有对话框的新学习入口，仍保留三主入口底栏。
        clickPrimary("primary_tab_chat")
        waitForLanding()
        composeRule.onNodeWithTag("primary_tab_chat").assertIsDisplayed()
        composeRule.onNodeWithTag("primary_tab_discover").assertIsDisplayed()

        // 云图：测试数据为空时显示空状态。
        clickPrimary("primary_tab_map")
        waitForMap()
        // 1.9.5：有种子内容库时，无学习记录也显示预置知识星系的统一星图（不再空态）；
        // 已掌握/学习中都是 0 时顶部计数行隐藏（不显示未开始与总数）。
        composeRule.onNodeWithTag("map_cloud_canvas").assertExists()
        composeRule.onNodeWithTag("map_summary").assertDoesNotExist()
        composeRule.onNodeWithTag("map_empty_start").assertDoesNotExist()
        composeRule.onNodeWithTag("primary_tab_map").assertIsDisplayed()

        // 回到发现。
        clickPrimary("primary_tab_discover")
        waitForDiscover()

        // 隐藏抽屉：完整入口 + 底部当前老师。
        openDrawerFrom("discover_open_menu")
        composeRule.onNodeWithTag("drawer_discover").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_map").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_chat").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_history").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_notes").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_review").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_practice").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_learning_options").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_settings").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_plan_hint").assertExists()

        // 进入复习：次级页不显示三主入口底栏，仍可用左上菜单。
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
        composeRule.onNodeWithTag("primary_tab_discover").assertDoesNotExist()

        // 从复习页抽屉回到对话入口，再回到发现。
        openDrawerFrom("review_open_menu")
        composeRule.onNodeWithTag("drawer_chat").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForLanding()
        composeRule.onNodeWithTag("review_list").assertDoesNotExist()
    }

    @Test
    fun `history is reachable from drawer and returns to chat entry`() {
        launch()
        waitForDiscover()

        openDrawerFrom("discover_open_menu")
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
        composeRule.onNodeWithTag("drawer_chat").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        waitForLanding()
    }
}
