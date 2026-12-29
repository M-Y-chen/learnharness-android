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

/** 账号入口：首页已移除（HomeScreen 的账号参数仅保留调用兼容）；设置页「账号与同步」在传入回调时显示。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AccountEntryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var accountClicks = 0

    private fun setHome(accountLabel: String?, onOpenAccount: (() -> Unit)?) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                HomeScreen(
                    sessions = emptyList(),
                    notes = emptyList(),
                    configured = true,
                    generatingSessionId = null,
                    onStartLearning = { _, _, _ -> true },
                    onStartPractice = { _, _ -> true },
                    onOpenSession = {},
                    onDeleteSession = {},
                    onOpenSettings = {},
                    accountLabel = accountLabel,
                    onOpenAccount = onOpenAccount,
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
    fun `home no longer shows account entry even when callback is provided`() {
        setHome(
            accountLabel = "一个非常长的账号昵称用于测试截断",
            onOpenAccount = { accountClicks++ },
        )
        composeRule.onNodeWithText("理阶").assertExists()
        composeRule.onNodeWithContentDescription("理阶").assertExists()
        composeRule.onNodeWithText("LearnHarness").assertDoesNotExist()
        composeRule.onNodeWithText("非官方二创版").assertDoesNotExist()
        composeRule.onNodeWithTag("home_account").assertDoesNotExist()
        composeRule.onNodeWithText("账号").assertDoesNotExist()
        composeRule.onNodeWithText("一个非常长的账号昵称用于测试截断").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(0, accountClicks) }
    }

    @Test
    fun `home uses the new brand and has no account entry when callback is absent`() {
        setHome(accountLabel = null, onOpenAccount = null)
        composeRule.onNodeWithTag("home_account").assertDoesNotExist()
        composeRule.onNodeWithText("理阶").assertExists()
        composeRule.onNodeWithContentDescription("理阶").assertExists()
        composeRule.onNodeWithText("LearnHarness").assertDoesNotExist()
        composeRule.onNodeWithText("非官方二创版").assertDoesNotExist()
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
