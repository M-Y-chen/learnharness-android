package com.mychen.learnharness.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.content.Intent
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.ui.components.ReviewIcsShare
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ReviewScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var state: MutableState<ReviewUiState>
    private val started = mutableListOf<Pair<String, StudyOverrides?>>()
    private val enrolled = mutableListOf<String>()
    private val removed = mutableListOf<String>()
    private val suspendCalls = mutableListOf<Pair<String, Boolean>>()
    private val snoozeCalls = mutableListOf<Pair<String, Int>>()
    private val tomorrowCalls = mutableListOf<String>()
    private val overrideCalls = mutableListOf<Pair<String, Override?>>()
    private val settingsCalls = mutableListOf<ReviewSettings>()
    private var testNotificationCalls = 0
    private var rescheduleCalls = 0
    private var icsContent: String? = null
    private var saveSettingsResult = true
    private val shareCalls = mutableListOf<String>()
    private var shareResult = true

    @After
    fun resetExactAlarmFlag() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
    }

    private fun setReview(
        initial: ReviewUiState = testReviewState(),
        nowMs: Long = testNowMs(),
        ics: String? = null,
        saveResult: Boolean = true,
    ) {
        started.clear()
        enrolled.clear()
        removed.clear()
        suspendCalls.clear()
        snoozeCalls.clear()
        tomorrowCalls.clear()
        overrideCalls.clear()
        settingsCalls.clear()
        testNotificationCalls = 0
        rescheduleCalls = 0
        icsContent = ics
        saveSettingsResult = saveResult
        shareCalls.clear()
        shareResult = true
        state = mutableStateOf(initial)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ReviewScreen(
                    review = state.value,
                    now = { nowMs },
                    clockTickMillis = 0L,
                    onStartReview = { id, overrides ->
                        started += id to overrides
                        true
                    },
                    onEnrollSource = { enrolled += it; true },
                    onRemoveItem = { removed += it; true },
                    onSetSuspended = { id, suspended -> suspendCalls += id to suspended; true },
                    onSnooze = { id, minutes -> snoozeCalls += id to minutes; true },
                    onRemindTomorrow = { tomorrowCalls += it; true },
                    onSaveOverride = { id, override -> overrideCalls += id to override; true },
                    onSaveSettings = { next ->
                        settingsCalls += next
                        if (saveSettingsResult) {
                            val parts = next.review.reminderTime.split(":")
                            val nextAt = if (next.review.reminderEnabled) {
                                testDayMs(TEST_TODAY, parts[0].toInt(), parts[1].toInt())
                            } else {
                                null
                            }
                            state.value = state.value.copy(settings = next, nextReminderAt = nextAt)
                        }
                        saveSettingsResult
                    },
                    onTestNotification = { testNotificationCalls++; true },
                    onBuildIcs = { icsContent },
                    onShareIcs = { content ->
                        shareCalls += content
                        shareResult
                    },
                    onRescheduleReminders = { rescheduleCalls++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun fieldText(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    private fun contentDescription(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.ContentDescription]
            .joinToString("，")

    private fun scrollListTo(tag: String) {
        composeRule.onNodeWithTag("review_list").performScrollToNode(hasTestTag(tag))
        composeRule.waitForIdle()
    }

    // -----------------------------------------------------------------------
    // 主视图：时钟 / 统计 / 提醒 / 月历 / 任务 / 全部知识点
    // -----------------------------------------------------------------------

    @Test
    fun `shows title live clock stats reminder calendar tasks and all points`() {
        setReview()

        // 顶栏标题 + 当前时钟（固定 now → 2026-12-29 周二 14:03:05）
        composeRule.onNodeWithText("复习").assertExists()
        composeRule.onNodeWithTag("review_clock").assertTextEquals("2026年12月29日 周二 · 14:03:05")

        // 今日统计：待复习 2（nA + 逾期 nB）、逾期 1、今日已复习 1（nC）；暂停 nD 不计入
        composeRule.onNodeWithTag("review_stat_today").assertTextEquals("2")
        composeRule.onNodeWithTag("review_stat_overdue").assertTextEquals("1")
        composeRule.onNodeWithTag("review_stat_done").assertTextEquals("1")

        // 下次提醒 + 倒计时
        composeRule.onNodeWithTag("review_reminder_text").assertTextEquals("下次提醒：今天 20:00")
        composeRule.onNodeWithTag("review_reminder_countdown").assertTextEquals("还有 5 小时 56 分钟")
        composeRule.onNodeWithTag("review_reminder_switch").assertIsOn()

        // 月历：每日到期数/完成标记/逾期
        scrollListTo("review_calendar")
        composeRule.onNodeWithTag("review_calendar_title").assertTextEquals("2026年12月")
        assertEquals("12月26日，到期 1 个，逾期 1 个", contentDescription("review_day_2026-12-26"))
        assertEquals("12月27日，已完成 1 个", contentDescription("review_day_2026-12-27"))
        assertEquals("12月29日，今天，已选中，到期 1 个，已完成 1 个，有逾期任务", contentDescription("review_day_2026-12-29"))
        assertEquals("12月30日，到期 1 个", contentDescription("review_day_2026-12-30"))
        // 暂停项 nD（12-28）不进日历到期
        assertEquals("12月28日", contentDescription("review_day_2026-12-28"))

        // 选中日期（今天）任务列表：含逾期，逾期在前
        scrollListTo("review_selected_title")
        composeRule.onNodeWithTag("review_selected_title").assertTextEquals("今日任务")
        composeRule.onNodeWithTag("review_selected_subtitle").assertTextContains("含逾期 1 个", substring = true)
        scrollListTo("review_task_android:note:nA")
        composeRule.onNodeWithTag("review_task_title_android:note:nA").assertTextEquals("贝叶斯公式")
        composeRule.onNodeWithTag("review_task_status_android:note:nA").assertTextEquals("今天到期")
        composeRule.onNodeWithTag("review_task_last_android:note:nA").assertTextEquals("上次复习：2026-12-27 · 记得")
        composeRule.onNodeWithTag("review_task_meta_android:note:nA").assertTextEquals("题量 5 题 · 难度 挑战 · 已单点设置")
        // 逾期任务 nB
        scrollListTo("review_task_android:note:nB")
        composeRule.onNodeWithTag("review_task_status_android:note:nB").assertTextEquals("已逾期 3 天（12月26日到期）")
        composeRule.onNodeWithTag("review_task_meta_android:note:nB").assertTextEquals("题量 2 题 · 难度 标准")
        composeRule.onNodeWithTag("review_task_last_android:note:nB").assertTextEquals("尚未复习")

        // 全部知识点：已入队 4 个、可加入 2 个；暂停项标记；未入队来源可加入
        scrollListTo("review_all_title")
        composeRule.onNodeWithTag("review_all_subtitle").assertTextEquals("已入队 4 个 · 可加入 2 个")
        scrollListTo("review_all_item_android:note:nD")
        composeRule.onNodeWithTag("review_all_paused_android:note:nD").assertTextEquals("已暂停")
        composeRule.onNodeWithTag("review_all_status_android:note:nD").assertTextContains("已暂停 ·", substring = true)
        scrollListTo("review_source_nE")
        composeRule.onNodeWithTag("review_source_title_nE").assertTextEquals("未入队的要点")
        composeRule.onNodeWithTag("review_source_status_nE").assertTextContains("未入队", substring = true)
        scrollListTo("review_source_nF")
        composeRule.onNodeWithTag("review_source_status_nF").assertTextContains("曾手动移除", substring = true)
    }

    @Test
    fun `calendar prev next today and selecting dates filters tasks`() {
        setReview()
        scrollListTo("review_calendar")

        // 下月 → 2027年1月；上个月两次 → 2026年11月；今天 → 回到 2026年12月并选中今天
        composeRule.onNodeWithTag("review_calendar_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_calendar_title").assertTextEquals("2027年1月")
        composeRule.onNodeWithTag("review_calendar_prev").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_calendar_title").assertTextEquals("2026年12月")
        composeRule.onNodeWithTag("review_calendar_prev").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_calendar_title").assertTextEquals("2026年11月")
        composeRule.onNodeWithTag("review_calendar_today").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_calendar_title").assertTextEquals("2026年12月")
        scrollListTo("review_selected_title")
        composeRule.onNodeWithTag("review_selected_title").assertTextEquals("今日任务")

        // 选中 12-30：仅显示该日到期任务 nC
        scrollListTo("review_day_2026-12-30")
        composeRule.onNodeWithTag("review_day_2026-12-30").performClick()
        composeRule.waitForIdle()
        scrollListTo("review_selected_title")
        composeRule.onNodeWithTag("review_selected_title").assertTextEquals("12月30日 任务")
        composeRule.onNodeWithTag("review_selected_subtitle").assertTextEquals("共 1 个任务")
        scrollListTo("review_task_android:note:nC")
        composeRule.onNodeWithTag("review_task_title_android:note:nC").assertTextEquals("全概率公式")
        composeRule.onNodeWithTag("review_task_status_android:note:nC").assertTextEquals("明天到期")
        composeRule.onNodeWithTag("review_task_android:note:nA").assertDoesNotExist()
        // 完成标记：nC 今天已复习，但 12-30 当天无完成记录
        scrollListTo("review_day_2026-12-30")
        assertEquals("12月30日，已选中，到期 1 个", contentDescription("review_day_2026-12-30"))

        // 选中过去的 12-26：显示逾期任务
        composeRule.onNodeWithTag("review_day_2026-12-26").performClick()
        composeRule.waitForIdle()
        scrollListTo("review_selected_title")
        composeRule.onNodeWithTag("review_selected_title").assertTextEquals("12月26日 任务")
        composeRule.onNodeWithTag("review_selected_subtitle").assertTextEquals("共 1 个任务 · 均已逾期")
        scrollListTo("review_task_android:note:nB")
        composeRule.onNodeWithTag("review_task_status_android:note:nB").assertTextEquals("已逾期 3 天（12月26日到期）")
        composeRule.onNodeWithTag("review_task_android:note:nA").assertDoesNotExist()

        // 选中没有任务的 12-25
        scrollListTo("review_day_2026-12-25")
        composeRule.onNodeWithTag("review_day_2026-12-25").performClick()
        composeRule.waitForIdle()
        scrollListTo("review_selected_title")
        composeRule.onNodeWithTag("review_selected_subtitle").assertTextEquals("共 0 个任务")
        scrollListTo("review_tasks_empty")
        composeRule.onNodeWithTag("review_tasks_empty").assertExists()
    }

    @Test
    fun `snoozed overdue task still appears with snooze hint`() {
        val snoozed = defaultTestItems().map { item ->
            if (item.id == "android:note:nB") {
                item.copy(snoozeUntil = testIso(TEST_TODAY, 14, 13))
            } else {
                item
            }
        }
        setReview(initial = testReviewState(items = snoozed))

        scrollListTo("review_task_android:note:nB")
        composeRule.onNodeWithTag("review_task_status_android:note:nB")
            .assertTextEquals("已逾期 3 天（12月26日到期） · 已稍后至 14:13")
        composeRule.onNodeWithTag("review_task_snoozed_android:note:nB").assertExists()
    }

    // -----------------------------------------------------------------------
    // 开始本次复习对话框（默认取单点/全局；题量/难度临时覆盖）
    // -----------------------------------------------------------------------

    @Test
    fun `start review dialog defaults to item override then global and passes overrides`() {
        setReview()

        // nA 有单点覆盖（5 题/挑战）→ 对话框默认值取单点
        scrollListTo("review_task_start_android:note:nA")
        composeRule.onNodeWithTag("review_task_start_android:note:nA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_dialog").assertExists()
        composeRule.onNodeWithTag("review_start_count").assertTextEquals("5 题")
        composeRule.onNodeWithTag("review_start_default_hint")
            .assertTextContains("题量来自该知识点的单点设置", substring = true)
        composeRule.onNodeWithTag("review_start_default_hint")
            .assertTextContains("难度来自该知识点的单点设置", substring = true)
        // 难度默认选中单点的“挑战”
        composeRule.onNodeWithTag("review_start_difficulty_challenge").assertIsSelected()

        // 步进器 5 → 3（点两次 −）、难度改选 基础 → 本次覆盖 = {perPointCount=3, difficulty=BASIC}
        composeRule.onNodeWithTag("review_start_count_dec").performClick()
        composeRule.onNodeWithTag("review_start_count_dec").performClick()
        composeRule.onNodeWithTag("review_start_difficulty_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_count").assertTextEquals("3 题")
        composeRule.onNodeWithTag("review_start_difficulty_basic").assertIsSelected()
        composeRule.onNodeWithTag("review_start_difficulty_challenge").assertIsNotSelected()
        composeRule.onNodeWithTag("review_start_confirm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_dialog").assertDoesNotExist()
        composeRule.runOnIdle {
            assertEquals(
                listOf("android:note:nA" to StudyOverrides(perPointCount = 3, difficulty = Difficulty.BASIC)),
                started,
            )
        }

        // nB 无单点覆盖 → 默认取全局（2 题/标准），启动传 null 以外不传其他字段
        scrollListTo("review_task_start_android:note:nB")
        composeRule.onNodeWithTag("review_task_start_android:note:nB").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_count").assertTextEquals("2 题")
        composeRule.onNodeWithTag("review_start_difficulty_standard").assertIsSelected()
        composeRule.onNodeWithTag("review_start_default_hint")
            .assertTextContains("默认跟随全局设置（2 题 · 标准）", substring = true)
        // 步进器边界：1 时 − 禁用、10 时 + 禁用（不会出现非法题量）
        repeat(8) { composeRule.onNodeWithTag("review_start_count_inc").performClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_count").assertTextEquals("10 题")
        composeRule.onNodeWithTag("review_start_count_inc").assertIsNotEnabled()
        repeat(9) { composeRule.onNodeWithTag("review_start_count_dec").performClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_count").assertTextEquals("1 题")
        composeRule.onNodeWithTag("review_start_count_dec").assertIsNotEnabled()
        composeRule.onNodeWithTag("review_start_count_inc").assertIsEnabled()
        composeRule.onNodeWithTag("review_start_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(1, started.size) }
    }

    // -----------------------------------------------------------------------
    // 更多菜单：稍后 / 明天再提醒 / 暂停恢复 / 移除
    // -----------------------------------------------------------------------

    @Test
    fun `task and all menus trigger snooze tomorrow suspend and remove`() {
        setReview()
        val idA = "android:note:nA"

        // 稍后 10 分钟
        scrollListTo("review_task_more_$idA")
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_snooze10_$idA").performClick()
        composeRule.waitForIdle()
        // 稍后 1 小时
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_snooze60_$idA").performClick()
        composeRule.waitForIdle()
        // 明天再提醒
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_tomorrow_$idA").performClick()
        composeRule.waitForIdle()
        // 暂停
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_suspend_$idA").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(listOf(idA to 10, idA to 60), snoozeCalls)
            assertEquals(listOf(idA), tomorrowCalls)
            assertEquals(listOf(idA to true), suspendCalls)
        }

        // 全部知识点中恢复暂停项 nD
        val idD = "android:note:nD"
        scrollListTo("review_all_more_$idD")
        composeRule.onNodeWithTag("review_all_more_$idD").performClick()
        composeRule.onNodeWithText("恢复复习").assertExists()
        composeRule.onNodeWithTag("review_all_start_$idD").assertDoesNotExist()
        composeRule.onNodeWithTag("review_all_suspend_$idD").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf(idA to true, idD to false), suspendCalls) }

        // 移除：先取消再确认
        scrollListTo("review_task_more_$idA")
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_remove_$idA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("移除知识点？").assertExists()
        composeRule.onNodeWithText("取消").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("移除知识点？").assertDoesNotExist()
        composeRule.runOnIdle { assertTrue(removed.isEmpty()) }

        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_remove_$idA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("移除").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf(idA), removed) }
        composeRule.onNodeWithText("移除知识点？").assertDoesNotExist()
    }

    @Test
    fun `override dialog edits and clears per item count and difficulty`() {
        setReview()

        // nA 已有单点（5 题/挑战）→ 题量跟随全局并跟随全局难度 → 保存 null（清除单点）
        val idA = "android:note:nA"
        scrollListTo("review_task_more_$idA")
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_override_$idA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_dialog").assertExists()
        composeRule.onNodeWithTag("review_override_count").assertTextEquals("5 题")
        composeRule.onNodeWithTag("review_override_count_custom").assertIsSelected()
        composeRule.onNodeWithTag("review_override_difficulty_challenge").assertIsSelected()
        composeRule.onNodeWithTag("review_override_count_follow").performClick()
        composeRule.onNodeWithTag("review_override_difficulty_follow").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_count").assertDoesNotExist()
        composeRule.onNodeWithTag("review_override_count_follow").assertIsSelected()
        composeRule.onNodeWithTag("review_override_difficulty_follow").assertIsSelected()
        composeRule.onNodeWithTag("review_override_save").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_dialog").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(listOf(idA to null), overrideCalls) }

        // nB 无单点 → 默认跟随全局；清除按钮禁用；切到自定义 4 题/挑战 保存 Override(4, CHALLENGE)
        val idB = "android:note:nB"
        scrollListTo("review_all_more_$idB")
        composeRule.onNodeWithTag("review_all_more_$idB").performClick()
        composeRule.onNodeWithTag("review_all_override_$idB").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_count").assertDoesNotExist()
        composeRule.onNodeWithTag("review_override_count_follow").assertIsSelected()
        composeRule.onNodeWithTag("review_override_difficulty_follow").assertIsSelected()
        composeRule.onNodeWithTag("review_override_clear").assertIsNotEnabled()
        composeRule.onNodeWithTag("review_override_count_custom").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_count").assertTextEquals("2 题")
        composeRule.onNodeWithTag("review_override_count_inc").performClick()
        composeRule.onNodeWithTag("review_override_count_inc").performClick()
        // 难度选项在弹窗滚动区下方，先滚动到可见再点（360dp/小屏同样适用）
        composeRule.onNodeWithTag("review_override_difficulty_challenge").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_count").assertTextEquals("4 题")
        composeRule.onNodeWithTag("review_override_difficulty_challenge").assertIsSelected()
        composeRule.onNodeWithTag("review_override_save").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(
                listOf(idA to null, idB to Override(questionCount = 4, difficulty = Difficulty.CHALLENGE)),
                overrideCalls,
            )
        }
        // 已有单点的条目：清除按钮可用，点击直接清除
        scrollListTo("review_task_more_$idA")
        composeRule.onNodeWithTag("review_task_more_$idA").performClick()
        composeRule.onNodeWithTag("review_override_$idA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_override_clear").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(
                listOf(
                    idA to null,
                    idB to Override(questionCount = 4, difficulty = Difficulty.CHALLENGE),
                    idA to null,
                ),
                overrideCalls,
            )
        }
    }

    // -----------------------------------------------------------------------
    // 全部知识点：加入复习
    // -----------------------------------------------------------------------

    @Test
    fun `unenrolled sources can be enrolled manually`() {
        setReview()
        scrollListTo("review_source_join_nE")
        composeRule.onNodeWithTag("review_source_join_nE").performClick()
        scrollListTo("review_source_join_nF")
        composeRule.onNodeWithTag("review_source_join_nF").performClick()
        composeRule.runOnIdle {
            assertEquals(listOf("android:note:nE", "android:note:nF"), enrolled)
        }
    }

    @Test
    fun `empty review shows guidance and reminder switch toggles settings`() {
        setReview(
            initial = testReviewState(items = emptyList()).copy(sources = emptyList()),
        )
        composeRule.onNodeWithTag("review_stat_today").assertTextEquals("0")
        scrollListTo("review_all_title")
        composeRule.onNodeWithText("还没有可复习的知识点").assertExists()

        // 关闭每日提醒：保存 settings（reminderEnabled=false）并显示“提醒已关闭”
        scrollListTo("review_reminder_switch")
        composeRule.onNodeWithTag("review_reminder_switch").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(1, settingsCalls.size)
            assertFalse(settingsCalls.single().review.reminderEnabled)
        }
        composeRule.onNodeWithTag("review_reminder_text").assertTextEquals("提醒已关闭")
        composeRule.onNodeWithTag("review_reminder_switch").assertIsOff()
        composeRule.onNodeWithTag("review_reminder_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_reminder_text").assertTextEquals("下次提醒：今天 20:00")
        composeRule.onNodeWithTag("review_reminder_switch").assertIsOn()
    }

    // -----------------------------------------------------------------------
    // 设置子页：编辑保存 / 权限 / 测试通知 / 返回
    // -----------------------------------------------------------------------

    @Test
    fun `settings page saves quiz and review defaults and returns`() {
        setReview()
        scrollListTo("review_open_settings")
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_list").assertDoesNotExist()
        composeRule.onNodeWithText("提醒与出题设置").assertExists()

        // 修改摸底题量、默认难度、每日上限、提醒时间 → 保存
        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("5")
        composeRule.onNodeWithTag("review_settings_check").performScrollTo().performTextReplacement("2")
        composeRule.onNodeWithTag("review_settings_per_point").performScrollTo().performTextReplacement("3")
        composeRule.onNodeWithTag("review_settings_practice").performScrollTo().performTextReplacement("8")
        composeRule.onNodeWithTag("review_settings_daily_limit").performScrollTo().performTextReplacement("30")
        composeRule.onNodeWithTag("review_settings_reminder_time").performScrollTo().performTextReplacement("21:30")
        composeRule.onNodeWithTag("review_settings_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("review_settings_difficulty_challenge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_auto_enroll").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(1, settingsCalls.size)
            val next = settingsCalls.single()
            assertEquals(Difficulty.CHALLENGE, next.quiz.difficulty)
            assertEquals(5, next.quiz.probeCount)
            assertEquals(2, next.quiz.checkCount)
            assertEquals(3, next.quiz.perPointCount)
            assertEquals(8, next.quiz.practiceCount)
            assertEquals(30, next.review.dailyNewLimit)
            assertEquals("21:30", next.review.reminderTime)
            assertFalse(next.review.autoEnroll)
            assertTrue(next.review.reminderEnabled)
            // 单点 overrides 保留
            assertEquals(5, next.overrides["android:note:nA"]?.questionCount)
        }
        composeRule.onNodeWithTag("review_settings_saved").assertExists()

        // 返回复习页
        composeRule.onNodeWithTag("review_settings_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_list").assertExists()
        // 提醒时间改变后下一次提醒随 state 更新：21:30
        composeRule.onNodeWithTag("review_reminder_text").assertTextEquals("下次提醒：今天 21:30")
    }

    @Test
    fun `settings page validates errors and shows save failure`() {
        setReview(saveResult = false)
        scrollListTo("review_open_settings")
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("9")
        composeRule.onNodeWithTag("review_settings_reminder_time").performScrollTo().performTextReplacement("25:99")
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertTrue(settingsCalls.isEmpty()) }
        composeRule.onNodeWithText("请输入 1–8 的整数").assertExists()
        composeRule.onNodeWithText("请输入 00:00–23:59 的时间（如 20:00）").assertExists()
        composeRule.onNodeWithTag("review_settings_error").assertTextContains("请修正标红的设置项后再保存", substring = true)

        // 修正并保存；但 ViewModel 保存失败（不更新 state）→ 错误提示
        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("4")
        composeRule.onNodeWithTag("review_settings_reminder_time").performScrollTo().performTextReplacement("20:00")
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_saved").assertDoesNotExist()
        composeRule.onNodeWithTag("review_settings_error").assertTextContains("保存失败，请重试", substring = true)
        composeRule.runOnIdle { assertEquals(4, settingsCalls.single().quiz.probeCount) }

        // 恢复成功后再保存 → 提示“已保存”
        composeRule.runOnIdle { saveSettingsResult = true }
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_saved").assertExists()
        composeRule.onNodeWithTag("review_settings_error").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(4, state.value.settings.quiz.probeCount) }
    }

    @Test
    fun `permission states and test notification are shown when granted`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        setReview()

        // 主页面提示开关正常
        composeRule.onNodeWithTag("review_reminder_switch").assertIsOn()

        scrollListTo("review_open_settings")
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("review_perm_notifications_status").assertTextEquals("已开启")
        composeRule.onNodeWithTag("review_perm_exact_status").assertTextEquals("已允许")
        composeRule.onNodeWithTag("review_perm_notifications_hint").assertDoesNotExist()
        composeRule.onNodeWithTag("review_perm_exact_hint").assertDoesNotExist()

        composeRule.onNodeWithTag("review_perm_test_notification").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(1, testNotificationCalls) }
        composeRule.onNodeWithTag("review_perm_test_result").assertTextContains("已发送测试通知", substring = true)
    }

    @Test
    fun `permission states show guidance when denied but review stays usable`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        setReview()

        // 未授权也能正常看到复习主界面与任务（仅提示，不阻塞）
        composeRule.onNodeWithTag("review_stat_today").assertTextEquals("2")
        scrollListTo("review_open_settings")
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("review_perm_notifications_status").assertTextEquals("未开启")
        composeRule.onNodeWithTag("review_perm_notifications_hint").assertTextContains("应用内复习功能仍可正常使用", substring = true)
        composeRule.onNodeWithTag("review_perm_notifications_action").assertExists()

        // 点击测试通知（默认未授权）→ 触发权限请求/引导，不调用发送
        composeRule.onNodeWithTag("review_perm_test_notification").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(0, testNotificationCalls) }
        composeRule.onNodeWithTag("review_perm_test_result").assertTextContains("需要先开启通知权限", substring = true)
    }

    // -----------------------------------------------------------------------
    // 导出 .ics
    // -----------------------------------------------------------------------

    @Test
    fun `export ics shares built content and reports missing or failed export`() {
        val ics = "BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//LearnHarness//Review//ZH\r\nEND:VCALENDAR\r\n"
        setReview(ics = ics)

        composeRule.onNodeWithTag("review_export_ics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_export_error").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(listOf(ics), shareCalls) }
        composeRule.onNodeWithTag("review_export_ics").assertExists()

        // 无条目可导出（buildReviewIcs 返回 null）→ 不调用分享，显示错误提示
        composeRule.runOnIdle { icsContent = null }
        composeRule.onNodeWithTag("review_export_ics").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(1, shareCalls.size) }
        composeRule.onNodeWithTag("review_export_error").assertExists()
        composeRule.onNodeWithTag("review_export_error")
            .assertTextContains("暂无可导出的复习任务", substring = true)

        // 分享失败（写入缓存/FileProvider/启动分享面板失败）→ 错误提示
        composeRule.runOnIdle {
            icsContent = ics
            shareResult = false
        }
        composeRule.onNodeWithTag("review_export_ics").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(2, shareCalls.size) }
        composeRule.onNodeWithTag("review_export_error").assertTextContains("导出失败", substring = true)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `narrow 360dp screen renders review center dialogs and settings page`() {
        setReview()
        composeRule.onNodeWithTag("review_clock").assertExists()
        scrollListTo("review_calendar")
        composeRule.onNodeWithTag("review_calendar_title").assertExists()
        composeRule.onNodeWithTag("review_calendar_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_calendar_today").performClick()
        composeRule.waitForIdle()

        // 360dp 下“开始本次复习”对话框可操作
        scrollListTo("review_task_start_android:note:nA")
        composeRule.onNodeWithTag("review_task_start_android:note:nA").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_start_dialog").assertExists()
        composeRule.onNodeWithTag("review_start_confirm").assertIsEnabled()
        composeRule.onNodeWithTag("review_start_cancel").performClick()
        composeRule.waitForIdle()

        // 360dp 下设置子页（含权限与导出入口）可滚动访问
        scrollListTo("review_open_settings")
        composeRule.onNodeWithTag("review_open_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_editor").assertExists()
        composeRule.onNodeWithTag("review_perm_notifications_status").assertExists()
        composeRule.onNodeWithTag("review_settings_export").performScrollTo().assertExists()
        composeRule.onNodeWithTag("review_settings_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_list").assertExists()
    }

    @Test
    fun `live clock refreshes on ticker without reopening the screen`() {
        val base = testNowMs() // 2026-12-29 14:03:05
        var current = base
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ReviewScreen(
                    review = testReviewState(),
                    now = { current },
                    clockTickMillis = 40L,
                    onRefresh = {},
                    onBuildIcs = { null },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_clock").assertTextEquals("2026年12月29日 周二 · 14:03:05")

        // 外部把时钟拨到下一秒，不改任何 Compose 状态；等待轮询自动刷新文本（生产默认每 1000ms 一次）。
        composeRule.runOnIdle { current = base + 1_000L }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                val text = composeRule.onNodeWithTag("review_clock")
                    .fetchSemanticsNode().config[SemanticsProperties.Text]
                    .joinToString("") { it.text }
                text == "2026年12月29日 周二 · 14:03:06"
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("review_clock").assertTextEquals("2026年12月29日 周二 · 14:03:06")
    }
}
