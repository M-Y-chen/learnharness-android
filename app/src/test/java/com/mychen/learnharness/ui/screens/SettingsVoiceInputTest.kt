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
import com.mychen.learnharness.voice.VoiceInputSource
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 设置主页（TeacherPicker 之后）「语音输入」总开关、默认规则说明、当前来源与无来源提示。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class SettingsVoiceInputTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val toggles = mutableListOf<Boolean>()

    @Before
    fun setUp() {
        toggles.clear()
    }

    private fun setSettings(
        enabled: Boolean,
        source: VoiceInputSource,
        proState: com.mychen.learnharness.account.ProUiState = com.mychen.learnharness.account.ProUiState(),
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = ModelSettings(apiKey = "sk-old"),
                    connectionTest = ConnectionTestState.Idle,
                    onSave = { true },
                    onTestConnection = { _, _ -> },
                    onClearTestResult = {},
                    onClearAllData = {},
                    proState = proState,
                    voiceInputEnabled = enabled,
                    voiceInputSource = source,
                    onSetVoiceInputEnabled = { toggles += it },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_voice_section").performScrollTo()
        composeRule.waitForIdle()
    }

    @Test
    fun `voice switch appears on main settings after teacher picker and not in advanced`() {
        setSettings(enabled = true, source = VoiceInputSource.CLOUD)

        composeRule.onNodeWithTag("settings_voice_section").assertExists()
        composeRule.onNodeWithText("语音输入").assertExists()
        composeRule.onNodeWithText("允许 App 内语音输入").assertExists()
        composeRule.onNodeWithText("默认规则：选择「高级教师」时默认开启并直接使用理阶 Pro 语音；切回初级教师或自定义老师时默认关闭。你手动切换后，以你的选择为准。")
            .assertExists()
        composeRule.onNodeWithText("可用来源按以下顺序使用：自备 DeepSeek 语音识别 Key → 理阶 Pro 语音 → 本地语音模型", substring = true)
            .assertExists()
        composeRule.onNodeWithText("系统输入法语音不受影响", substring = true).assertExists()
        composeRule.onNodeWithTag("settings_voice_enabled").assertIsOn()

        // 切到高级设置：总开关只在设置主页，不在高级设置。
        composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_voice_section").assertDoesNotExist()
    }

    @Test
    fun `turning switch off reports callback`() {
        setSettings(enabled = true, source = VoiceInputSource.CLOUD)

        composeRule.onNodeWithTag("settings_voice_enabled").assertIsOn().performClick()
        composeRule.runOnIdle { assertEquals(listOf(false), toggles) }
    }

    @Test
    fun `disabled copy explains mic fully hidden and system ime unaffected`() {
        setSettings(enabled = false, source = VoiceInputSource.LOCAL)

        composeRule.onNodeWithTag("settings_voice_enabled").assertIsOff()
        composeRule.onNodeWithText("已关闭：输入栏完全隐藏麦克风，系统输入法语音仍可用。").assertExists()
        composeRule.onNodeWithTag("settings_voice_source").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_voice_no_source").assertDoesNotExist()
        // 关闭态即使内部来源仍为本地，也不显示“当前使用”。
        composeRule.onNodeWithText("当前使用：", substring = true).assertDoesNotExist()

        composeRule.onNodeWithTag("settings_voice_enabled").performClick()
        composeRule.runOnIdle { assertEquals(listOf(true), toggles) }
    }

    @Test
    fun `enabled own key source shows deepseek direct label`() {
        setSettings(enabled = true, source = VoiceInputSource.CLOUD)

        composeRule.onNodeWithText("已开启：有可用来源时输入栏显示麦克风。").assertExists()
        composeRule.onNodeWithTag("settings_voice_source").assertExists()
        composeRule.onNodeWithText("当前使用：自备 DeepSeek 语音识别 Key（直连 DeepSeek 云端，按量计费，单次最长 120 秒）。").assertExists()
        composeRule.onNodeWithTag("settings_voice_no_source").assertDoesNotExist()
    }

    @Test
    fun `enabled pro source shows pro proxy label and quota hint`() {
        setSettings(
            enabled = true,
            source = VoiceInputSource.PRO,
            proState = com.mychen.learnharness.account.ProUiState(available = true, signedIn = true, active = true, loaded = true),
        )

        composeRule.onNodeWithTag("settings_voice_source").assertExists()
        composeRule.onNodeWithText("当前使用：理阶 Pro 语音（经发布者代理转写，单次最长 60 秒，计入 Pro 请求额度）。").assertExists()
    }

    @Test
    fun `enabled local source shows offline label`() {
        setSettings(enabled = true, source = VoiceInputSource.LOCAL)

        composeRule.onNodeWithTag("settings_voice_source").assertExists()
        composeRule.onNodeWithText("当前使用：本地语音模型 SenseVoiceSmall（离线识别，录音不上传，单次最长 120 秒）。").assertExists()
    }

    @Test
    fun `enabled but no source shows how to configure and warns mic stays hidden`() {
        setSettings(enabled = true, source = VoiceInputSource.NONE)

        composeRule.onNodeWithTag("settings_voice_source").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_voice_no_source").assertExists()
        composeRule.onNodeWithText("语音输入已开启，但当前没有可用来源", substring = true).assertExists()
        composeRule.onNodeWithText("填写自己的 DeepSeek 语音识别 Key", substring = true).assertExists()
        composeRule.onNodeWithText("开通高级教师（理阶 Pro）", substring = true).assertExists()
        composeRule.onNodeWithText("或下载本地语音模型。否则输入栏仍不会显示麦克风", substring = true).assertExists()
        composeRule.onNodeWithText("也可以继续使用系统输入法语音", substring = true).assertExists()
    }
}
