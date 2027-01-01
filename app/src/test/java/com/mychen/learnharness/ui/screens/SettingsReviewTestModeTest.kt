package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 设置主页「出题与复习」区域的「复习测试模式」开关与说明。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class SettingsReviewTestModeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val toggles = mutableListOf<Boolean>()

    @Before
    fun setUp() {
        toggles.clear()
    }

    private fun setSettings(reviewTestMode: Boolean, enterAdvanced: Boolean = false) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = ModelSettings(apiKey = "sk-old"),
                    connectionTest = ConnectionTestState.Idle,
                    onSave = { true },
                    onTestConnection = { _, _ -> },
                    onClearTestResult = {},
                    onClearAllData = {},
                    reviewTestMode = reviewTestMode,
                    onReviewTestModeChange = { toggles += it },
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
    fun `review test mode switch lives in main settings with explanatory copy`() {
        setSettings(reviewTestMode = false)

        composeRule.onNodeWithTag("settings_review_test_section").performScrollTo().assertExists()
        composeRule.onNodeWithTag("settings_review_test_mode").assertIsOff()
        composeRule.onNodeWithText("复习测试模式").assertExists()
        composeRule.onNodeWithText("打开后复习页出现「测试：全部立即到期」和条目菜单「立即到期」", substring = true).assertExists()
        composeRule.onNodeWithText("仅用于测试", substring = true).assertExists()
        composeRule.onNodeWithText("仅把到期日改为今天并清除 snooze，不改变稳定度/记忆历史；评分后仍按真实 FSRS 排期", substring = true)
            .assertExists()
        composeRule.onNodeWithText("仅本机生效、不参与云同步", substring = true).assertExists()
        composeRule.onNodeWithText("关闭后测试入口隐藏", substring = true).assertExists()

        composeRule.onNodeWithTag("settings_review_test_mode").performClick()
        composeRule.runOnIdle { assertEquals(listOf(true), toggles) }
    }

    @Test
    fun `review test mode switch reflects enabled state and reports turning off`() {
        setSettings(reviewTestMode = true)

        composeRule.onNodeWithTag("settings_review_test_section").performScrollTo()
        composeRule.onNodeWithTag("settings_review_test_mode").assertIsOn()
        composeRule.onNodeWithTag("settings_review_test_mode").performClick()
        composeRule.runOnIdle { assertEquals(listOf(false), toggles) }
    }

    @Test
    fun `review test mode section is only on main settings not advanced`() {
        setSettings(reviewTestMode = true, enterAdvanced = true)

        composeRule.onNodeWithTag("settings_review_test_section").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_review_test_mode").assertDoesNotExist()
    }
}
