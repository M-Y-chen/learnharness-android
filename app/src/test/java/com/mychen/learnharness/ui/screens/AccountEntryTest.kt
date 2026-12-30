package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 账号入口：新入口只保留对话框，不显示账号入口；设置页「账号与同步」在传入回调时显示。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AccountEntryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var accountClicks = 0
    private var menuClicks = 0

    private fun setLanding(configured: Boolean = true) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                LandingScreen(
                    configured = configured,
                    usingFreeTier = false,
                    usingProTier = false,
                    currentModel = "gpt-4o-mini",
                    onOpenMenu = { menuClicks++ },
                    onStartLearning = { true },
                    onOpenSettings = {},
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun setSettings(accountLabel: String?, onOpenAccount: (() -> Unit)?) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = ModelSettings(apiKey = "sk-old"),
                    connectionTest = ConnectionTestState.Idle,
                    onSave = { true },
                    onTestConnection = { _, _ -> },
                    onClearTestResult = {},
                    onClearAllData = {},
                    accountLabel = accountLabel,
                    onOpenAccount = onOpenAccount,
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `landing no longer shows account entry`() {
        setLanding()
        // 主 Tab 顶栏不再显示品牌/大标题，只保留菜单入口；页面内容仍有「你想学什么？」。
        composeRule.onNodeWithTag("landing_open_menu").assertExists()
        composeRule.onNodeWithText("你想学什么？").assertExists()
        composeRule.onNodeWithText("LearnHarness").assertDoesNotExist()
        composeRule.onNodeWithText("非官方二创版").assertDoesNotExist()
        composeRule.onNodeWithText("账号").assertDoesNotExist()
        composeRule.onNodeWithText("账号与同步").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(0, accountClicks) }
        composeRule.onNodeWithTag("landing_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }
    }

    @Test
    fun `unconfigured landing still shows composer without account entry`() {
        setLanding(configured = false)
        composeRule.onNodeWithTag("landing_open_menu").assertExists()
        composeRule.onNodeWithText("你想学什么？").assertExists()
        composeRule.onNodeWithText("LearnHarness").assertDoesNotExist()
        composeRule.onNodeWithText("非官方二创版").assertDoesNotExist()
        composeRule.onNodeWithText("账号").assertDoesNotExist()
    }

    @Test
    fun `settings shows account and sync entry with label and invokes callback`() {
        setSettings(accountLabel = "未登录 · 本地模式", onOpenAccount = { accountClicks++ })
        composeRule.onNodeWithTag("settings_account").performScrollTo().assertExists()
        composeRule.onNodeWithText("未登录 · 本地模式").performScrollTo().assertExists()
        composeRule.onNodeWithText("可选功能：登录后可同步会话、要点与设置", substring = true).assertExists()
        composeRule.onNodeWithTag("settings_account").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, accountClicks)
        assertTrue(accountClicks == 1)
    }

    @Test
    fun `settings hides account entry when callback is absent`() {
        setSettings(accountLabel = null, onOpenAccount = null)
        composeRule.onNodeWithTag("settings_account").assertDoesNotExist()
        composeRule.onNodeWithText("设置").assertExists()
    }
}
