package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.mychen.learnharness.account.ProLimits
import com.mychen.learnharness.account.ProUiState
import com.mychen.learnharness.account.ProUsage
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 设置页与理阶 Pro 的集成：Pro 设置下不显示 API Key 输入，显示 Pro 区域与“切回原设置”。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ProSettingsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var stopClicks = 0
    private var useClicks = 0
    private var freeClicks = 0

    private fun setSettings(active: Boolean, usingPro: Boolean, enterAdvanced: Boolean = true) {
        val settings = if (usingPro) {
            ProTier.settings("https://proj.supabase.co", 1L)
        } else {
            ModelSettings(
                provider = ProviderPreset.DEEPSEEK,
                baseUrl = "https://api.deepseek.com",
                model = "deepseek-chat",
                apiKey = "sk-byok",
                savedAt = 1L,
            )
        }
        val proState = ProUiState(
            available = true,
            signedIn = true,
            loaded = true,
            active = active,
            plan = "pro_monthly",
            planName = "理阶 Pro（月）",
            priceCny = 29.0,
            activeUntilMs = 1_800_000_000_000L,
            limits = ProLimits(inputTokens = 2_000_000, outputTokens = 300_000, requests = 1500),
            usage = ProUsage(inputTokens = 1000, outputTokens = 200, cachedTokens = 0, requests = 2),
            remaining = ProLimits(inputTokens = 1_999_000, outputTokens = 299_800, requests = 1498),
            hasToken = true,
            hasLocalToken = usingPro,
        )
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = settings,
                    connectionTest = ConnectionTestState.Idle,
                    onSave = { true },
                    onTestConnection = { _, _ -> },
                    onClearTestResult = {},
                    onClearAllData = {},
                    proState = proState.copy(active = active),
                    onRefreshPro = {},
                    onRedeemPro = {},
                    onUsePro = { useClicks++ },
                    onStopPro = { stopClicks++ },
                    onUseFree = { freeClicks++ },
                )
            }
        }
        composeRule.waitForIdle()
        if (enterAdvanced) {
            composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun `pro settings show pro section and hide api key field`() {
        setSettings(active = true, usingPro = true)

        composeRule.onNodeWithTag("pro_section").assertExists()
        composeRule.onNodeWithTag("pro_usage_input").assertExists()
        composeRule.onNodeWithTag("pro_stop").performClick()
        composeRule.runOnIdle { assertEquals(1, stopClicks) }
        composeRule.onNodeWithText("高级教师（发布者代理）").assertExists()
        composeRule.onNodeWithTag("settings_api_key").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_pro_api_note").performScrollTo().assertExists()
        composeRule.onNodeWithText("高级教师凭证由账号管理，无需填写 API Key", substring = true).assertExists()
    }

    @Test
    fun `active pro not in use shows enable button`() {
        setSettings(active = true, usingPro = false)

        composeRule.onNodeWithTag("pro_use").assertExists()
        composeRule.onNodeWithTag("pro_use").performClick()
        composeRule.runOnIdle { assertEquals(1, useClicks) }
        composeRule.onNodeWithTag("pro_stop").assertDoesNotExist()
    }

    @Test
    fun `main settings shows friendly teacher choices and hides pro usage and connection details`() {
        setSettings(active = true, usingPro = true, enterAdvanced = false)

        composeRule.onNodeWithText("选择老师").assertExists()
        composeRule.onNodeWithText("当前：高级教师").assertExists()
        composeRule.onNodeWithTag("settings_teacher_advanced").assertIsSelected()
        composeRule.onNodeWithTag("settings_teacher_basic").assertExists()
        composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().assertExists()

        // 高级教师用量、兑换码、Base URL、API Key 等只在高级设置里出现。
        composeRule.onNodeWithTag("pro_section").assertDoesNotExist()
        composeRule.onNodeWithTag("pro_usage_input").assertDoesNotExist()
        composeRule.onNodeWithText("输入 tokens").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_base_url").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_api_key").assertDoesNotExist()
    }

    @Test
    fun `tapping basic teacher from pro asks to switch to free`() {
        setSettings(active = true, usingPro = true, enterAdvanced = false)

        composeRule.onNodeWithTag("settings_teacher_basic").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, freeClicks) }
    }

    @Test
    fun `tapping inactive advanced teacher opens advanced setup to activate`() {
        setSettings(active = false, usingPro = false, enterAdvanced = false)

        composeRule.onNodeWithTag("settings_teacher_advanced").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_advanced_back").assertExists()
        composeRule.onNodeWithTag("pro_section").assertExists()
    }

    @Test
    fun `advanced settings back button returns to friendly teacher choices`() {
        setSettings(active = true, usingPro = true, enterAdvanced = true)

        composeRule.onNodeWithTag("settings_advanced_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("选择老师").assertExists()
        composeRule.onNodeWithText("当前：高级教师").assertExists()
        composeRule.onNodeWithTag("pro_section").assertDoesNotExist()
    }

    @Test
    fun `expired pro still on advanced teacher shows expired and opens advanced setup`() {
        setSettings(active = false, usingPro = true, enterAdvanced = false)

        composeRule.onNodeWithText("当前：高级教师").assertExists()
        composeRule.onNodeWithText("已失效").performScrollTo().assertExists()
        composeRule.onNodeWithTag("settings_teacher_advanced").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_advanced_back").assertExists()
        composeRule.onNodeWithTag("pro_section").assertExists()
    }
}
