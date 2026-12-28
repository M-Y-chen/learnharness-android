package com.mychen.learnharness.ui.screens

import android.Manifest
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import com.mychen.learnharness.voice.VoiceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class ChatScreenVoiceTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var startCalls = 0
    private var stopCalls = 0
    private var cancelCalls = 0
    private var cancelTranscriptionCalls = 0
    private val infos = mutableListOf<String>()
    private val snackbarHostState = SnackbarHostState()

    private val session = Session(
        id = "s-voice",
        mode = SessionMode.LEARN,
        title = "语音测试会话",
        goal = "目标",
        createdAt = 1,
        updatedAt = 2,
        messages = listOf(
            ChatMessage("u1", MessageRole.USER, "请解释一下", createdAt = 1, status = MessageStatus.COMPLETE),
            ChatMessage("a1", MessageRole.ASSISTANT, "好的，我们开始。", createdAt = 2, status = MessageStatus.COMPLETE),
        ),
    )

    @Before
    fun setUp() {
        startCalls = 0
        stopCalls = 0
        cancelCalls = 0
        cancelTranscriptionCalls = 0
        infos.clear()
    }

    private fun setChat(
        voiceState: VoiceState = VoiceState.Idle,
        asrKeyAvailable: Boolean = false,
        isGenerating: Boolean = false,
    ) {
        val state = mutableStateOf(voiceState)
        val anyGenerating = mutableStateOf(isGenerating)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ChatScreen(
                    session = session,
                    notes = emptyList(),
                    isGenerating = anyGenerating.value,
                    isThisSessionGenerating = anyGenerating.value,
                    snackbarHostState = snackbarHostState,
                    onBack = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onSubmitAnswer = { _, _, _, _ -> },
                    onDraftChange = {},
                    onDelete = {},
                    voiceState = state.value,
                    asrKeyAvailable = asrKeyAvailable,
                    onStartVoice = { startCalls++ },
                    onStopVoice = { stopCalls++ },
                    onCancelVoice = { cancelCalls++ },
                    onCancelTranscription = { cancelTranscriptionCalls++ },
                    onVoiceInfo = { infos += it },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `mic click without asr key gives guidance instead of failing silently`() {
        setChat(voiceState = VoiceState.Idle, asrKeyAvailable = false)

        composeRule.onNodeWithTag("chat_mic").performClick()
        composeRule.waitForIdle()

        assertEquals(0, startCalls)
        assertEquals(1, infos.size)
        assertTrue(infos.single().contains("DeepSeek 语音识别 Key"))
        assertTrue(infos.single().contains("设置"))
    }

    @Test
    fun `mic click with key and granted permission starts recording`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.RECORD_AUDIO)
        setChat(voiceState = VoiceState.Idle, asrKeyAvailable = true)

        composeRule.onNodeWithContentDescription("语音输入（DeepSeek 云端识别）").performClick()
        composeRule.waitForIdle()

        assertEquals(1, startCalls)
        assertTrue(infos.isEmpty())
    }

    @Test
    fun `recording state shows elapsed time and stop cancel actions`() {
        setChat(voiceState = VoiceState.Recording(5_000L), asrKeyAvailable = true)

        composeRule.onNodeWithText("录音中 0:05 / 最长 2:00").assertExists()
        composeRule.onNodeWithContentDescription("停止录音并识别").assertExists()
        composeRule.onNodeWithContentDescription("取消录音").assertExists()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将上传 DeepSeek 云端识别（按量计费），不会自动发送。").assertExists()
        // 录音时隐藏普通输入框、发送按钮与麦克风按钮
        composeRule.onNodeWithTag("chat_input").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_send").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_recording").assertExists()

        composeRule.onNodeWithTag("chat_record_stop").performClick()
        composeRule.runOnIdle { assertEquals(1, stopCalls) }
        composeRule.onNodeWithTag("chat_record_cancel").performClick()
        composeRule.runOnIdle { assertEquals(1, cancelCalls) }
    }

    @Test
    fun `recording elapsed formats minutes and seconds`() {
        setChat(voiceState = VoiceState.Recording(61_000L), asrKeyAvailable = true)
        composeRule.onNodeWithText("录音中 1:01 / 最长 2:00").assertExists()
    }

    @Test
    fun `transcribing state shows progress and cancel`() {
        setChat(voiceState = VoiceState.Transcribing, asrKeyAvailable = true)

        composeRule.onNodeWithText("正在识别语音…").assertExists()
        composeRule.onNodeWithText("上传至 DeepSeek 云端识别，最多等待 30 秒；不会自动重试。").assertExists()
        composeRule.onNodeWithContentDescription("取消语音识别").assertExists()
        composeRule.onNodeWithTag("chat_transcribing").assertExists()
        composeRule.onNodeWithTag("chat_input").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_send").assertDoesNotExist()

        composeRule.onNodeWithTag("chat_transcribe_cancel").performClick()
        composeRule.runOnIdle { assertEquals(1, cancelTranscriptionCalls) }
    }

    @Test
    fun `mic is disabled while a reply is generating`() {
        setChat(voiceState = VoiceState.Idle, asrKeyAvailable = true, isGenerating = true)

        composeRule.onNodeWithTag("chat_mic").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("语音输入（DeepSeek 云端识别）").assertExists()
        composeRule.onNodeWithTag("chat_stop").assertExists()
        composeRule.onNodeWithTag("chat_input").assertExists()
    }

    @Test
    fun `draft from voice result is shown in the input field`() {
        // 与 ChatScreenTest 相同的草稿来源：session.draft；语音识别成功只更新草稿。
        val withDraft = session.copy(draft = "语音识别写入的草稿")
        val state = mutableStateOf(VoiceState.Idle)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                ChatScreen(
                    session = withDraft,
                    notes = emptyList(),
                    isGenerating = false,
                    isThisSessionGenerating = false,
                    snackbarHostState = snackbarHostState,
                    onBack = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onSubmitAnswer = { _, _, _, _ -> },
                    onDraftChange = {},
                    onDelete = {},
                    voiceState = state.value,
                    asrKeyAvailable = true,
                    onStartVoice = {},
                    onStopVoice = {},
                    onCancelVoice = {},
                    onCancelTranscription = {},
                    onVoiceInfo = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("语音识别写入的草稿").assertExists()
        // 未自动发送：会话消息仍为 2 条
        assertEquals(2, withDraft.messages.size)
        assertFalse(withDraft.messages.any { it.content == "语音识别写入的草稿" })
        assertNull(infos.firstOrNull())
    }
}
