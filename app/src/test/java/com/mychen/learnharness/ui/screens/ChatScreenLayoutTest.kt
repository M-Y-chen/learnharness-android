package com.mychen.learnharness.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import com.mychen.learnharness.voice.VoiceInputSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

/** 题卡/消息列/输入栏在画面中左右对称居中；顶栏在根导航下用菜单按钮。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ChatScreenLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val questionContent = """
        先看一道题：

        ```lh-question
        {"id":"q1","kind":"single","prompt":"条件概率 P(A|B) 的分母是什么？","options":[{"id":"A","text":"P(A)"},{"id":"B","text":"P(B)"}],"answer":["B"],"explanation":"条件概率以 P(B) 为分母"}
        ```
    """.trimIndent()

    private val session = Session(
        id = "s1",
        mode = SessionMode.LEARN,
        title = "条件概率",
        goal = "理解条件概率",
        createdAt = 1,
        updatedAt = 2,
        draft = "继续",
        messages = listOf(
            ChatMessage("u1", MessageRole.USER, "我想理解条件概率", createdAt = 10, status = MessageStatus.COMPLETE),
            ChatMessage("a1", MessageRole.ASSISTANT, questionContent, createdAt = 20, status = MessageStatus.COMPLETE),
        ),
        questionIds = listOf("q1"),
    )

    private var menuClicks = 0
    private var backClicks = 0

    private fun setChat(
        openMenu: Boolean = true,
        voiceInputEnabled: Boolean = true,
        voiceInputSource: VoiceInputSource = VoiceInputSource.CLOUD,
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ChatScreen(
                    session = session,
                    notes = emptyList(),
                    isGenerating = false,
                    isThisSessionGenerating = false,
                    snackbarHostState = SnackbarHostState(),
                    onBack = { backClicks++ },
                    onOpenMenu = if (openMenu) ({ menuClicks++ }) else null,
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onSubmitAnswer = { _, _, _, _ -> },
                    onDraftChange = {},
                    onDelete = {},
                    voiceInputEnabled = voiceInputEnabled,
                    voiceInputSource = voiceInputSource,
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `input bar hides mic when no asr is available but input and send stay usable`() {
        setChat(voiceInputEnabled = true, voiceInputSource = VoiceInputSource.NONE)

        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        val root = composeRule.onRoot().getUnclippedBoundsInRoot()
        val input = composeRule.onNodeWithTag("chat_input").getUnclippedBoundsInRoot()
        val send = composeRule.onNodeWithTag("chat_send").getUnclippedBoundsInRoot()
        val inputLeft = (input.left - root.left).value
        val sendRight = (root.right - send.right).value
        assertTrue("隐藏麦克风后输入框左边距应仍接近 12dp，实际 $inputLeft", inputLeft in 8f..16f)
        assertTrue("发送按钮右边距应仍接近 12dp，实际 $sendRight", sendRight in 8f..16f)
    }

    @Test
    fun `input bar hides mic when switch is off but keeps input and send`() {
        setChat(voiceInputEnabled = false, voiceInputSource = VoiceInputSource.CLOUD)

        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_input").assertExists()
        composeRule.onNodeWithTag("chat_send").assertExists()
    }

    @Test
    fun `question card and assistant content are horizontally centered`() {
        setChat()

        val root = composeRule.onRoot().getUnclippedBoundsInRoot()
        val message = composeRule.onNodeWithTag("assistant_message").getUnclippedBoundsInRoot()
        val card = composeRule.onNodeWithTag("question_card_q1").getUnclippedBoundsInRoot()

        val messageLeft = (message.left - root.left).value
        val messageRight = (root.right - message.right).value
        assertTrue(
            "助手消息应左右等距，实际左=$messageLeft 右=$messageRight",
            abs(messageLeft - messageRight) <= 1.5f,
        )

        val cardLeft = (card.left - root.left).value
        val cardRight = (root.right - card.right).value
        assertTrue(
            "题卡应左右等距，实际左=$cardLeft 右=$cardRight",
            abs(cardLeft - cardRight) <= 1.5f,
        )
        // 题卡不再被头像列推向右：左/右边距应在对称的 20dp 内容边距附近。
        assertTrue("题卡左边距应接近 20dp，实际 $cardLeft", cardLeft in 16f..24f)
        assertTrue("题卡右边距应接近 20dp，实际 $cardRight", cardRight in 16f..24f)
    }

    @Test
    fun `input bar content is symmetric and aligned with the centered column`() {
        setChat()

        val root = composeRule.onRoot().getUnclippedBoundsInRoot()
        val mic = composeRule.onNodeWithTag("chat_mic").getUnclippedBoundsInRoot()
        val send = composeRule.onNodeWithTag("chat_send").getUnclippedBoundsInRoot()
        val micLeft = (mic.left - root.left).value
        val sendRight = (root.right - send.right).value
        assertTrue(
            "输入栏左右边距应对称，实际左=$micLeft 右=$sendRight",
            abs(micLeft - sendRight) <= 1.5f,
        )
        assertTrue("输入栏左边距应接近 12dp，实际 $micLeft", micLeft in 8f..16f)
    }

    @Test
    fun `root navigation uses the hidden menu button in chat top bar`() {
        setChat(openMenu = true)

        composeRule.onNodeWithTag("chat_open_menu").assertExists().performClick()
        composeRule.onNodeWithTag("chat_back").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }
    }

    @Test
    fun `standalone chat keeps back arrow fallback for existing callers`() {
        setChat(openMenu = false)

        composeRule.onNodeWithTag("chat_back").assertExists().performClick()
        composeRule.onNodeWithTag("chat_open_menu").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(1, backClicks) }
    }
}
