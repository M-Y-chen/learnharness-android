package com.mychen.learnharness.ui.screens

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 对话优先新入口：只有一句问题 + 对话框；导航与旧功能都收进菜单。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class LandingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val started = mutableListOf<String>()
    private var menuClicks = 0
    private var settingsClicks = 0

    private fun setLanding(
        configured: Boolean = true,
        usingFreeTier: Boolean = false,
        usingProTier: Boolean = false,
        currentModel: String = "gpt-4o-mini",
        startResult: Boolean = true,
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                LandingScreen(
                    configured = configured,
                    usingFreeTier = usingFreeTier,
                    usingProTier = usingProTier,
                    currentModel = currentModel,
                    onOpenMenu = { menuClicks++ },
                    onStartLearning = { text ->
                        started += text
                        startResult
                    },
                    onOpenSettings = { settingsClicks++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun inputText(): String =
        composeRule.onNodeWithTag("landing_input").fetchSemanticsNode()
            .config[SemanticsProperties.EditableText].text

    @Test
    fun `entry shows only the conversation box and no old home or bottom navigation`() {
        setLanding()

        composeRule.onNodeWithTag("landing_open_menu").assertExists()
        composeRule.onNodeWithText("理阶").assertDoesNotExist()
        composeRule.onNodeWithText("你想学什么？").assertExists()
        composeRule.onNodeWithText("说说你想学的内容，我们先聊两句，确认起点。").assertExists()
        composeRule.onNodeWithTag("landing_composer").assertExists()
        composeRule.onNodeWithTag("landing_input").assertExists().assertIsEnabled()
        composeRule.onNodeWithTag("landing_send").assertIsNotEnabled()

        // 旧首页表单、最近会话、底部导航、出题设置不再出现在入口页。
        composeRule.onNodeWithText("学习目标").assertDoesNotExist()
        composeRule.onNodeWithText("我的基础 / 补充说明（可选）").assertDoesNotExist()
        composeRule.onNodeWithText("开始学习").assertDoesNotExist()
        composeRule.onNodeWithText("最近会话").assertDoesNotExist()
        composeRule.onNodeWithText("参考已学知识要点").assertDoesNotExist()
        composeRule.onNodeWithText("出题设置（本次）").assertDoesNotExist()
        composeRule.onNodeWithText("历史对话").assertDoesNotExist()
        composeRule.onNodeWithText("知识要点").assertDoesNotExist()
        composeRule.onNodeWithText("复习").assertDoesNotExist()
        composeRule.onNodeWithText("设置").assertDoesNotExist()
        composeRule.onNodeWithText("要点", substring = false).assertDoesNotExist()
        // 1.9.3：输入框内小字提示与底部老师/代理说明不再出现在入口页（老师信息在抽屉与设置）。
        composeRule.onNodeWithText("先聊两句，再开始学习").assertDoesNotExist()
        composeRule.onNodeWithText("经发布者代理", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("landing_plan_hint").assertDoesNotExist()

        composeRule.onNodeWithTag("landing_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }
    }

    @Test
    fun `unconfigured landing guides to settings instead of starting`() {
        setLanding(configured = false)

        composeRule.onNodeWithTag("landing_input").assertIsNotEnabled()
        composeRule.onNodeWithTag("landing_send").assertIsNotEnabled()
        composeRule.onNodeWithText("尚未配置老师。").assertExists()
        composeRule.onNodeWithTag("landing_open_settings").performClick()
        composeRule.runOnIdle { assertEquals(1, settingsClicks) }
        composeRule.runOnIdle { assertTrue(started.isEmpty()) }
    }

    @Test
    fun `teacher and proxy disclosures are removed from the landing screen`() {
        setLanding(configured = true, usingFreeTier = true, usingProTier = true)
        composeRule.onNodeWithText("高级教师 · 经发布者代理（内测）").assertDoesNotExist()
        composeRule.onNodeWithText("初级教师 · 免费体验（经发布者代理，每日限额）").assertDoesNotExist()
        composeRule.onNodeWithText("经发布者代理", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("智谱", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("deepseek-v4-pro", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("理阶 Pro", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("deepseek-chat", substring = true).assertDoesNotExist()
    }

    @Test
    fun `sending a raw learning request invokes callback and clears input on success`() {
        setLanding()

        composeRule.onNodeWithTag("landing_input")
            .performTextInput("Learn Bayes theorem with a simple example")
        composeRule.onNodeWithTag("landing_send").assertIsEnabled().performClick()
        composeRule.runOnIdle {
            assertEquals(listOf("Learn Bayes theorem with a simple example"), started)
        }
        composeRule.runOnIdle { assertEquals("", inputText()) }
    }

    @Test
    fun `failed start keeps the learner text`() {
        setLanding(startResult = false)

        composeRule.onNodeWithTag("landing_input").performTextInput("想学概率论")
        composeRule.onNodeWithTag("landing_send").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(listOf("想学概率论"), started) }
        composeRule.runOnIdle { assertEquals("想学概率论", inputText()) }
    }

    @Test
    fun `blank input cannot be sent`() {
        setLanding()

        composeRule.onNodeWithTag("landing_input").performTextInput("   ")
        composeRule.onNodeWithTag("landing_send").assertIsNotEnabled()
        composeRule.runOnIdle { assertFalse(started.isNotEmpty()) }
    }
}
