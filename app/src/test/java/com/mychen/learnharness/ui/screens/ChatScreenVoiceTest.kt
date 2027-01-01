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
import com.mychen.learnharness.voice.VoiceInputSource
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

/**
 * 输入栏语音 UI：
 * 麦克风可见 = 总开关开启 && 有来源（自备 Key / Pro 语音 / 本地模型）；三种来源与录音/转写提示区分。
 */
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
        voiceInputEnabled: Boolean = false,
        voiceInputSource: VoiceInputSource = VoiceInputSource.NONE,
        isGenerating: Boolean = false,
    ) {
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
                    voiceState = voiceState,
                    voiceInputEnabled = voiceInputEnabled,
                    voiceInputSource = voiceInputSource,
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

    // -----------------------------------------------------------------------
    // 麦克风可见性 = 开关 && 来源
    // -----------------------------------------------------------------------

    @Test
    fun `mic is hidden when switch is off even if a source is available`() {
        setChat(voiceInputEnabled = false, voiceInputSource = VoiceInputSource.CLOUD)

        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("语音输入（DeepSeek 云端识别）").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("语音输入（理阶 Pro 语音）").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("语音输入（本地离线识别）").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_input").assertExists()
        composeRule.onNodeWithTag("chat_send").assertExists()
        assertTrue("隐藏麦克风时不应弹出错误提示", infos.isEmpty())
        assertEquals(0, startCalls)
    }

    @Test
    fun `mic is hidden when switch is on but there is no available source`() {
        setChat(voiceInputEnabled = true, voiceInputSource = VoiceInputSource.NONE)

        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_input").assertExists()
        composeRule.onNodeWithTag("chat_send").assertExists()
        composeRule.onNodeWithText("输入消息或追问…").assertExists()
        assertTrue(infos.isEmpty())
        assertEquals(0, startCalls)
    }

    @Test
    fun `own key source shows deepseek mic and starts recording`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.RECORD_AUDIO)
        setChat(voiceInputEnabled = true, voiceInputSource = VoiceInputSource.CLOUD)

        composeRule.onNodeWithTag("chat_mic").assertExists()
        composeRule.onNodeWithContentDescription("语音输入（DeepSeek 云端识别）").performClick()
        composeRule.waitForIdle()

        assertEquals(1, startCalls)
        assertTrue(infos.isEmpty())
    }

    @Test
    fun `local source shows local mic and starts recording without cloud key`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.RECORD_AUDIO)
        setChat(voiceInputEnabled = true, voiceInputSource = VoiceInputSource.LOCAL)

        composeRule.onNodeWithTag("chat_mic").assertExists()
        composeRule.onNodeWithContentDescription("语音输入（本地离线识别）").performClick()
        composeRule.waitForIdle()

        assertEquals(1, startCalls)
        assertTrue(infos.isEmpty())
    }

    @Test
    fun `pro source shows pro mic description and starts recording`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.RECORD_AUDIO)
        setChat(voiceInputEnabled = true, voiceInputSource = VoiceInputSource.PRO)

        composeRule.onNodeWithTag("chat_mic").assertExists()
        composeRule.onNodeWithContentDescription("语音输入（理阶 Pro 语音）").assertExists()
        composeRule.onNodeWithContentDescription("语音输入（DeepSeek 云端识别）").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("语音输入（本地离线识别）").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("语音输入（理阶 Pro 语音）").performClick()
        composeRule.waitForIdle()

        assertEquals(1, startCalls)
        assertTrue(infos.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 录音态：来源对应提示与上限
    // -----------------------------------------------------------------------

    @Test
    fun `recording cloud state shows elapsed time and stop cancel actions`() {
        setChat(
            voiceState = VoiceState.Recording(5_000L, source = VoiceInputSource.CLOUD),
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.CLOUD,
        )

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
    fun `recording local source says offline recognition and never upload`() {
        setChat(
            voiceState = VoiceState.Recording(5_000L, source = VoiceInputSource.LOCAL),
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.LOCAL,
        )

        composeRule.onNodeWithText("录音中 0:05 / 最长 2:00").assertExists()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将使用本机模型离线识别（录音不上传），不会自动发送。").assertExists()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将上传 DeepSeek 云端识别（按量计费），不会自动发送。").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("停止录音并识别").assertExists()
        composeRule.onNodeWithContentDescription("取消录音").assertExists()
    }

    @Test
    fun `recording pro source shows 60 second limit and pro upload notice`() {
        setChat(
            voiceState = VoiceState.Recording(5_000L, source = VoiceInputSource.PRO),
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.PRO,
        )

        composeRule.onNodeWithText("录音中 0:05 / 最长 1:00").assertExists()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将上传至理阶 Pro 语音服务转写（计入 Pro 请求额度），不会自动发送。").assertExists()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将上传 DeepSeek 云端识别（按量计费），不会自动发送。").assertDoesNotExist()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将使用本机模型离线识别（录音不上传），不会自动发送。").assertDoesNotExist()
        composeRule.onNodeWithText("录音中 0:05 / 最长 2:00").assertDoesNotExist()
    }

    @Test
    fun `recording hint follows source pinned at start even if current mic source changed`() {
        // 开始录音时是自备 Key 云端；录音期间来源变为本地也不得显示“不上传”。
        setChat(
            voiceState = VoiceState.Recording(5_000L, source = VoiceInputSource.CLOUD),
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.LOCAL,
        )

        composeRule.onNodeWithText("录音仅暂存在内存；停止后将上传 DeepSeek 云端识别（按量计费），不会自动发送。").assertExists()
        composeRule.onNodeWithText("录音仅暂存在内存；停止后将使用本机模型离线识别（录音不上传），不会自动发送。").assertDoesNotExist()
    }

    @Test
    fun `recording elapsed formats minutes and seconds`() {
        setChat(
            voiceState = VoiceState.Recording(61_000L, source = VoiceInputSource.CLOUD),
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.CLOUD,
        )
        composeRule.onNodeWithText("录音中 1:01 / 最长 2:00").assertExists()
    }

    // -----------------------------------------------------------------------
    // 转写态：自备 Key / Pro / 本地各自文案
    // -----------------------------------------------------------------------

    @Test
    fun `cloud transcribing state shows deepseek copy and cancel`() {
        setChat(
            voiceState = VoiceState.Transcribing,
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.CLOUD,
        )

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
    fun `pro transcribing state shows pro copy without deepseek direct wording and cancel works`() {
        setChat(
            voiceState = VoiceState.ProTranscribing,
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.PRO,
        )

        composeRule.onNodeWithText("正在识别语音…").assertExists()
        composeRule.onNodeWithText("上传至理阶 Pro 语音服务转写（发布者调用 DeepSeek 识别），最多等待 60 秒，不自动重试。").assertExists()
        composeRule.onNodeWithText("上传至 DeepSeek 云端识别，最多等待 30 秒；不会自动重试。").assertDoesNotExist()
        composeRule.onNodeWithText("使用本机 SenseVoice 模型离线识别，录音不上传；不会自动重试。").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_pro_transcribing").assertExists()
        composeRule.onNodeWithTag("chat_transcribing").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_local_transcribing").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("取消语音识别").assertExists()
        composeRule.onNodeWithTag("chat_input").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_send").assertDoesNotExist()

        composeRule.onNodeWithTag("chat_transcribe_cancel").performClick()
        composeRule.runOnIdle { assertEquals(1, cancelTranscriptionCalls) }
    }

    @Test
    fun `local transcribing state shows local copy without cloud wording and cancel works`() {
        setChat(
            voiceState = VoiceState.LocalTranscribing,
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.LOCAL,
        )

        composeRule.onNodeWithText("本地识别中…").assertExists()
        composeRule.onNodeWithText("使用本机 SenseVoice 模型离线识别，录音不上传；不会自动重试。").assertExists()
        composeRule.onNodeWithText("上传至 DeepSeek 云端识别，最多等待 30 秒；不会自动重试。").assertDoesNotExist()
        composeRule.onNodeWithText("上传至理阶 Pro 语音服务转写（发布者调用 DeepSeek 识别），最多等待 60 秒，不自动重试。").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_local_transcribing").assertExists()
        composeRule.onNodeWithTag("chat_transcribing").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_pro_transcribing").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("取消语音识别").assertExists()
        composeRule.onNodeWithTag("chat_input").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_mic").assertDoesNotExist()
        composeRule.onNodeWithTag("chat_send").assertDoesNotExist()

        composeRule.onNodeWithTag("chat_transcribe_cancel").performClick()
        composeRule.runOnIdle { assertEquals(1, cancelTranscriptionCalls) }
    }

    @Test
    fun `local transcribing never mentions deepseek`() {
        setChat(
            voiceState = VoiceState.LocalTranscribing,
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.LOCAL,
        )

        composeRule.onNodeWithTag("chat_local_transcribing").assertExists()
        composeRule.onNodeWithText("本地识别中…").assertExists()
        composeRule.onNodeWithText("DeepSeek", substring = true).assertDoesNotExist()
    }

    @Test
    fun `mic is disabled while a reply is generating`() {
        setChat(
            voiceState = VoiceState.Idle,
            voiceInputEnabled = true,
            voiceInputSource = VoiceInputSource.CLOUD,
            isGenerating = true,
        )

        composeRule.onNodeWithTag("chat_mic").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("语音输入（DeepSeek 云端识别）").assertExists()
        composeRule.onNodeWithTag("chat_stop").assertExists()
        composeRule.onNodeWithTag("chat_input").assertExists()
    }

    @Test
    fun `draft from voice result is shown in the input field`() {
        // 与 ChatScreenTest 相同的草稿来源：session.draft；语音识别成功只更新草稿。
        val withDraft = session.copy(draft = "语音识别写入的草稿")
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
                    voiceState = VoiceState.Idle,
                    voiceInputEnabled = true,
                    voiceInputSource = VoiceInputSource.CLOUD,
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
