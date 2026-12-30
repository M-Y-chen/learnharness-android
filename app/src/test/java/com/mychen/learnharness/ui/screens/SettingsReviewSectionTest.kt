package com.mychen.learnharness.ui.screens

import android.Manifest
import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

/** SettingsScreen 新增「出题与复习」分组：默认值、保存/校验/失败、还原、权限状态与测试通知。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class SettingsReviewSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var reviewState: MutableState<ReviewSettings>
    private val saved = mutableListOf<ReviewSettings>()
    private var saveResult = true
    private var notifyCalls = 0
    private var notifyResult = true
    private var rescheduleCalls = 0

    @After
    fun resetExactAlarmFlag() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
    }

    private fun setSection(
        initial: ReviewSettings = ReviewSettings(),
        saveResult: Boolean = true,
        notifyResult: Boolean = true,
        provideTestNotification: Boolean = true,
        grantNotifications: Boolean = false,
        exactAlarms: Boolean = false,
    ) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        if (grantNotifications) {
            Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        }
        ShadowAlarmManager.setCanScheduleExactAlarms(exactAlarms)

        saved.clear()
        notifyCalls = 0
        rescheduleCalls = 0
        this.saveResult = saveResult
        this.notifyResult = notifyResult
        reviewState = mutableStateOf(initial)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = ModelSettings(apiKey = "sk-test"),
                    connectionTest = ConnectionTestState.Idle,
                    onSave = { true },
                    onTestConnection = { _, _ -> },
                    onClearTestResult = {},
                    onClearAllData = {},
                    reviewSettings = reviewState.value,
                    onSaveReviewSettings = { draft ->
                        saved += draft
                        if (this.saveResult) reviewState.value = draft
                        this.saveResult
                    },
                    onTestReviewNotification = if (provideTestNotification) {
                        { notifyCalls++; this.notifyResult }
                    } else {
                        null
                    },
                    onRescheduleReviewReminders = { rescheduleCalls++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun fieldText(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    @Test
    fun `shows review defaults and sync limitation notes`() {
        setSection()

        composeRule.onNodeWithText("出题与复习").performScrollTo().assertExists()
        composeRule.onNodeWithTag("review_settings_quiz_title").performScrollTo().assertExists()
        assertEquals("3", fieldText("review_settings_probe"))
        assertEquals("1", fieldText("review_settings_check"))
        assertEquals("2", fieldText("review_settings_per_point"))
        assertEquals("5", fieldText("review_settings_practice"))
        composeRule.onNodeWithTag("review_settings_auto_enroll").performScrollTo().assertIsOn()
        composeRule.onNodeWithTag("review_settings_reminder_enabled").performScrollTo().assertIsOn()
        assertEquals("20", fieldText("review_settings_daily_limit"))
        assertEquals("20:00", fieldText("review_settings_reminder_time"))
        composeRule.onNodeWithTag("review_settings_difficulty").performScrollTo()
        composeRule.onNodeWithText("自适应").assertExists()
        composeRule.onNodeWithTag("review_settings_note").performScrollTo()
            .assertTextContains("你自定义的提示词覆盖仍然有效", substring = true)
        composeRule.onNodeWithTag("review_settings_note")
            .assertTextContains("随账号同步", substring = true)
        composeRule.onNodeWithTag("review_settings_note")
            .assertTextContains("通知权限与精确闹钟由系统管理，不参与同步", substring = true)
        // 权限分组使用同一套组件
        composeRule.onNodeWithTag("review_permissions").performScrollTo().assertExists()
        composeRule.onNodeWithText("系统通知与权限").assertExists()
        // 模型设置保存按钮仍在高级设置里，与复习分组互不影响
        composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_save").performScrollTo().assertExists()
    }

    @Test
    fun `saves edited quiz review defaults and preserves item overrides`() {
        setSection(
            initial = ReviewSettings(
                overrides = mapOf("desktop:graph:n1" to Override(questionCount = 6, difficulty = Difficulty.CHALLENGE)),
            ),
        )

        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("5")
        composeRule.onNodeWithTag("review_settings_check").performScrollTo().performTextReplacement("2")
        composeRule.onNodeWithTag("review_settings_per_point").performScrollTo().performTextReplacement("3")
        composeRule.onNodeWithTag("review_settings_practice").performScrollTo().performTextReplacement("8")
        composeRule.onNodeWithTag("review_settings_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("review_settings_difficulty_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_auto_enroll").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_reminder_enabled").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_daily_limit").performScrollTo().performTextReplacement("30")
        composeRule.onNodeWithTag("review_settings_reminder_time").performScrollTo().performTextReplacement("21:30")
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(1, saved.size)
            val next = saved.single()
            assertEquals(Difficulty.BASIC, next.quiz.difficulty)
            assertEquals(5, next.quiz.probeCount)
            assertEquals(2, next.quiz.checkCount)
            assertEquals(3, next.quiz.perPointCount)
            assertEquals(8, next.quiz.practiceCount)
            assertFalse(next.review.autoEnroll)
            assertFalse(next.review.reminderEnabled)
            assertEquals(30, next.review.dailyNewLimit)
            assertEquals("21:30", next.review.reminderTime)
            // 单点覆盖原样保留
            assertEquals(Override(questionCount = 6, difficulty = Difficulty.CHALLENGE), next.overrides["desktop:graph:n1"])
        }
        composeRule.onNodeWithTag("review_settings_saved").performScrollTo().assertExists()
        composeRule.onNodeWithTag("review_settings_auto_enroll").performScrollTo().assertIsOff()
        composeRule.onNodeWithTag("review_settings_reminder_enabled").assertIsOff()
        // 标签等状态保留（外部设置同步后草稿未被重置）
        assertEquals("5", fieldText("review_settings_probe"))
    }

    @Test
    fun `invalid numeric and time values show field errors and block save`() {
        setSection()

        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("9")
        composeRule.onNodeWithTag("review_settings_check").performScrollTo().performTextReplacement("6")
        composeRule.onNodeWithTag("review_settings_per_point").performScrollTo().performTextReplacement("11")
        composeRule.onNodeWithTag("review_settings_practice").performScrollTo().performTextReplacement("21")
        composeRule.onNodeWithTag("review_settings_daily_limit").performScrollTo().performTextReplacement("0")
        composeRule.onNodeWithTag("review_settings_reminder_time").performScrollTo().performTextReplacement("24:00")
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertTrue("非法值不应调用保存", saved.isEmpty()) }
        composeRule.onNodeWithText("请输入 1–8 的整数").assertExists()
        composeRule.onNodeWithText("请输入 1–5 的整数").assertExists()
        composeRule.onNodeWithText("请输入 1–10 的整数").assertExists()
        composeRule.onNodeWithText("请输入 1–20 的整数").assertExists()
        composeRule.onNodeWithText("请输入 1–100 的整数").assertExists()
        composeRule.onNodeWithText("请输入 00:00–23:59 的时间（如 20:00）").assertExists()
        composeRule.onNodeWithTag("review_settings_error").assertTextContains("请修正标红的设置项后再保存", substring = true)

        // 修正后保存成功
        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("4")
        composeRule.onNodeWithTag("review_settings_check").performScrollTo().performTextReplacement("2")
        composeRule.onNodeWithTag("review_settings_per_point").performScrollTo().performTextReplacement("5")
        composeRule.onNodeWithTag("review_settings_practice").performScrollTo().performTextReplacement("9")
        composeRule.onNodeWithTag("review_settings_daily_limit").performScrollTo().performTextReplacement("50")
        composeRule.onNodeWithTag("review_settings_reminder_time").performScrollTo().performTextReplacement("07:05")
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(1, saved.size)
            assertEquals(4, saved.single().quiz.probeCount)
            assertEquals(2, saved.single().quiz.checkCount)
            assertEquals(5, saved.single().quiz.perPointCount)
            assertEquals(9, saved.single().quiz.practiceCount)
            assertEquals(50, saved.single().review.dailyNewLimit)
            assertEquals("07:05", saved.single().review.reminderTime)
        }
        composeRule.onNodeWithTag("review_settings_error").assertDoesNotExist()
        composeRule.onNodeWithTag("review_settings_saved").assertExists()
    }

    @Test
    fun `save failure shows error and reset restores last saved values`() {
        setSection(saveResult = false)

        composeRule.onNodeWithTag("review_settings_probe").performScrollTo().performTextReplacement("5")
        composeRule.onNodeWithTag("review_settings_auto_enroll").performScrollTo().performClick()
        composeRule.onNodeWithTag("review_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(1, saved.size) }
        composeRule.onNodeWithTag("review_settings_error").performScrollTo()
            .assertTextContains("保存失败，请重试", substring = true)
        composeRule.onNodeWithTag("review_settings_saved").assertDoesNotExist()

        // 还原：恢复为当前 settings（未保存的修改丢弃），错误提示清除
        composeRule.onNodeWithTag("review_settings_reset").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_settings_probe").performScrollTo()
        assertEquals("3", fieldText("review_settings_probe"))
        composeRule.onNodeWithTag("review_settings_auto_enroll").performScrollTo().assertIsOn()
        composeRule.onNodeWithTag("review_settings_error").assertDoesNotExist()
    }

    @Test
    fun `permission states show granted and test notification reports result`() {
        setSection(grantNotifications = true, exactAlarms = true)

        composeRule.onNodeWithTag("review_perm_notifications_status").performScrollTo().assertTextContains("已开启", substring = true)
        composeRule.onNodeWithTag("review_perm_exact_status").assertTextContains("已允许", substring = true)
        composeRule.onNodeWithTag("review_perm_notifications_hint").assertDoesNotExist()
        composeRule.onNodeWithTag("review_perm_exact_hint").assertDoesNotExist()
        composeRule.onNodeWithTag("review_perm_notifications_action").assertExists()

        // 发送成功
        composeRule.onNodeWithTag("review_perm_test_notification").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(1, notifyCalls) }
        composeRule.onNodeWithTag("review_perm_test_result").assertTextContains("已发送测试通知", substring = true)

        // 发送失败（ViewModel 返回 false）→ 显示失败提示
        composeRule.runOnIdle { notifyResult = false }
        composeRule.onNodeWithTag("review_perm_test_notification").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(2, notifyCalls) }
        composeRule.onNodeWithTag("review_perm_test_result").assertTextContains("测试通知发送失败", substring = true)
    }

    @Test
    fun `permission denial shows guidance and hides test button when callback absent`() {
        setSection(grantNotifications = false, exactAlarms = false, provideTestNotification = false)

        composeRule.onNodeWithTag("review_perm_notifications_status").performScrollTo().assertTextContains("未开启", substring = true)
        composeRule.onNodeWithTag("review_perm_notifications_hint").assertTextContains("应用内复习功能仍可正常使用", substring = true)
        composeRule.onNodeWithTag("review_perm_notifications_action").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals("不应触发系统发送", 0, notifyCalls) }

        composeRule.onNodeWithTag("review_perm_exact_status").performScrollTo().assertTextContains("未允许", substring = true)
        composeRule.onNodeWithTag("review_perm_exact_hint").assertTextContains("应用内复习与自评不受影响", substring = true)
        composeRule.onNodeWithTag("review_perm_exact_action").assertExists()
        composeRule.onNodeWithTag("review_perm_test_notification").assertDoesNotExist()
        // 原有模型设置保存仍可用（在高级设置里，未被新分组影响）
        composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_save").performScrollTo().assertExists()
    }
}
