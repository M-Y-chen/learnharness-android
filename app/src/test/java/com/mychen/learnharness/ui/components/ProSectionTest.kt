package com.mychen.learnharness.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.mychen.learnharness.account.ProLimits
import com.mychen.learnharness.account.ProUiState
import com.mychen.learnharness.account.ProUsage
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ProSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var redeemed: String? = null
    private var useClicks = 0
    private var stopClicks = 0
    private var openAccountClicks = 0

    private fun activeState() = ProUiState(
        available = true,
        signedIn = true,
        loaded = true,
        active = true,
        plan = "pro_monthly",
        planName = "理阶 Pro（月）",
        priceCny = 29.0,
        activeUntilMs = 1_800_000_000_000L,
        limits = ProLimits(inputTokens = 2_000_000, outputTokens = 300_000, requests = 1500),
        usage = ProUsage(inputTokens = 123_456, outputTokens = 7_890, cachedTokens = 20_000, requests = 12),
        remaining = ProLimits(inputTokens = 1_876_544, outputTokens = 292_110, requests = 1488),
        hasToken = true,
        hasLocalToken = true,
    )

    private fun setSection(
        state: ProUiState,
        usingPro: Boolean = false,
        onOpenAccount: (() -> Unit)? = null,
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ProSection(
                    proState = state,
                    usingPro = usingPro,
                    onOpenAccount = onOpenAccount,
                    onRefresh = {},
                    onRedeem = { redeemed = it },
                    onUsePro = { useClicks++ },
                    onStopPro = { stopClicks++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `inactive signed in user redeems code through the input`() {
        setSection(
            activeState().copy(active = false, loaded = true, usage = ProUsage(), hasToken = false),
        )

        composeRule.onNodeWithText("兑换并启用 Pro").assertExists()
        composeRule.onNodeWithTag("pro_code_input").performTextInput("ljpro-abcd")
        composeRule.onNodeWithTag("pro_redeem").performClick()
        composeRule.runOnIdle { assertEquals("LJPRO-ABCD", redeemed) }
    }

    @Test
    fun `active pro user sees usage and can stop using pro`() {
        setSection(activeState(), usingPro = true)

        composeRule.onNodeWithTag("pro_using").assertExists()
        composeRule.onNodeWithTag("pro_usage_input").assertExists()
        composeRule.onNodeWithTag("pro_usage_output").assertExists()
        composeRule.onNodeWithTag("pro_usage_requests").assertExists()
        composeRule.onNodeWithTag("pro_stop").performClick()
        composeRule.runOnIdle { assertEquals(1, stopClicks) }
    }

    @Test
    fun `active pro user not currently on pro model can enable it`() {
        setSection(activeState(), usingPro = false)

        composeRule.onNodeWithTag("pro_use").assertExists()
        composeRule.onNodeWithTag("pro_stop").assertDoesNotExist()
        composeRule.onNodeWithTag("pro_use").performClick()
        composeRule.runOnIdle { assertEquals(1, useClicks) }
    }

    @Test
    fun `pro settings without local token offer token fetch instead of claiming in use`() {
        setSection(activeState().copy(hasLocalToken = false), usingPro = true)

        composeRule.onNodeWithTag("pro_missing_token").assertExists()
        composeRule.onNodeWithTag("pro_using").assertDoesNotExist()
        composeRule.onNodeWithTag("pro_use").performClick()
        composeRule.runOnIdle { assertEquals(1, useClicks) }
    }

    @Test
    fun `signed out user is asked to sign in`() {
        var opened = 0
        setSection(
            ProUiState(available = true, signedIn = false),
            onOpenAccount = { opened++ },
        )

        composeRule.onNodeWithTag("pro_code_input").assertDoesNotExist()
        composeRule.onNodeWithTag("pro_open_account").performClick()
        composeRule.runOnIdle { assertEquals(1, opened) }
        composeRule.onNodeWithText("登录后可用兑换码开通", substring = true).assertExists()
    }

    @Test
    fun `busy state disables actions and error notice is shown`() {
        setSection(
            activeState().copy(active = false, busy = true, error = "兑换码无效或已被使用。", notice = "上一条提示"),
        )

        composeRule.onNodeWithTag("pro_error").assertExists()
        composeRule.onNodeWithTag("pro_notice").assertExists()
        composeRule.onNodeWithText("兑换码无效或已被使用。").assertExists()
        composeRule.onNodeWithTag("pro_redeem").assertIsNotEnabled()
    }
}
