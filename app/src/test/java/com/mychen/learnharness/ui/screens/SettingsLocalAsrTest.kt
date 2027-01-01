package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import com.mychen.learnharness.voice.LocalAsrModelFiles
import com.mychen.learnharness.voice.LocalAsrModelSpec
import com.mychen.learnharness.voice.LocalAsrState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 设置 → 高级设置 →「本地语音识别（免费 · 离线）」各状态、确认下载/删除与回调。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class SettingsLocalAsrTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var downloadCalls = 0
    private var cancelCalls = 0
    private var deleteCalls = 0

    @Before
    fun setUp() {
        downloadCalls = 0
        cancelCalls = 0
        deleteCalls = 0
    }

    private fun setSettings(localState: LocalAsrState, enterAdvanced: Boolean = true) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = ModelSettings(apiKey = "sk-old"),
                    connectionTest = ConnectionTestState.Idle,
                    onSave = { true },
                    onTestConnection = { _, _ -> },
                    onClearTestResult = {},
                    onClearAllData = {},
                    localAsrState = localState,
                    onDownloadLocalModel = { downloadCalls++ },
                    onCancelLocalModelDownload = { cancelCalls++ },
                    onDeleteLocalModel = { deleteCalls++ },
                )
            }
        }
        composeRule.waitForIdle()
        if (enterAdvanced) {
            composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("local_asr_section").performScrollTo()
            composeRule.waitForIdle()
        }
    }

    // -----------------------------------------------------------------------
    // 位置与文案
    // -----------------------------------------------------------------------

    @Test
    fun `local asr section is only in advanced settings and explains priority and fallback`() {
        setSettings(LocalAsrState.NotInstalled, enterAdvanced = false)
        composeRule.onNodeWithTag("local_asr_section").assertDoesNotExist()
        composeRule.onNodeWithText("本地语音识别（免费 · 离线）").assertDoesNotExist()

        composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("local_asr_section").performScrollTo().assertExists()
        composeRule.onNodeWithText("本地语音识别（免费 · 离线）").assertExists()
        composeRule.onNodeWithText("未安装").assertExists()
        // 说明：来源优先级（自备 Key → Pro 语音 → 本地）、下载不改变开关、删除回退、无来源隐藏麦克风、录音不上传。
        composeRule.onNodeWithText("在「设置 → 语音输入」开关开启、且没有填写自备 Key、也未开通高级教师（理阶 Pro）时", substring = true)
            .assertExists()
        composeRule.onNodeWithText("免费、不需要 Key、录音不上传", substring = true).assertExists()
        composeRule.onNodeWithText("下载模型不会自动打开语音输入开关", substring = true).assertExists()
        composeRule.onNodeWithText("使用顺序（语音输入开关开启时）：自备 Key → 理阶 Pro 语音 → 本地模型", substring = true)
            .assertExists()
        composeRule.onNodeWithText("填写自备 Key 或 Pro 生效时会优先使用云端，本地模型不会被调用", substring = true).assertExists()
        composeRule.onNodeWithText("删除本地模型后按此顺序回退", substring = true).assertExists()
        composeRule.onNodeWithText("关闭「语音输入」开关则完全隐藏麦克风", substring = true).assertExists()
        composeRule.onNodeWithText("输入栏不显示麦克风", substring = true).assertExists()
        composeRule.onNodeWithText("仍可使用系统输入法语音", substring = true).assertExists()
        val sizeMentions = composeRule.onAllNodesWithText("约 229 MB", substring = true).fetchSemanticsNodes()
        assertTrue("应展示约 229 MB 大小提示", sizeMentions.isNotEmpty())
        composeRule.onNodeWithTag("local_asr_download").assertExists()
        // 高级设置里的 DeepSeek 自备 Key 说明也改为新优先级，不再写“本地优先”。
        composeRule.onNodeWithText("自备 DeepSeek 语音识别 Key（可选付费）", substring = true).assertExists()
        composeRule.onNodeWithText("来源按 自备 Key → 理阶 Pro 语音 → 本地语音模型 的顺序选择", substring = true).assertExists()
        composeRule.onNodeWithText("本地优先", substring = true).assertDoesNotExist()
    }

    @Test
    fun `download button asks for confirmation with model size before downloading`() {
        setSettings(LocalAsrState.NotInstalled)

        composeRule.onNodeWithTag("local_asr_download").performClick()
        composeRule.onNodeWithText("下载本地语音模型？").assertExists()
        composeRule.onNodeWithText("将下载 SenseVoiceSmall 离线语音识别模型", substring = true).assertExists()
        composeRule.onNodeWithText("大小约 229 MB", substring = true).assertExists()
        composeRule.onNodeWithText("下载不会打开「语音输入」开关", substring = true).assertExists()
        composeRule.onNodeWithText("未填写自备 Key", substring = true).assertExists()
        composeRule.onNodeWithText("未开通高级教师（理阶 Pro）时用于离线识别", substring = true).assertExists()
        composeRule.onNodeWithText("录音不上传、不需要 Key", substring = true).assertExists()
        composeRule.runOnIdle { assertEquals("未确认前不得开始下载", 0, downloadCalls) }

        composeRule.onNodeWithText("取消").performClick()
        composeRule.onNodeWithText("下载本地语音模型？").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(0, downloadCalls) }

        composeRule.onNodeWithTag("local_asr_download").performClick()
        composeRule.onNodeWithText("开始下载").performClick()
        composeRule.runOnIdle { assertEquals(1, downloadCalls) }
        composeRule.onNodeWithText("下载本地语音模型？").assertDoesNotExist()
    }

    // -----------------------------------------------------------------------
    // 下载中 / 校验中 / 失败
    // -----------------------------------------------------------------------

    @Test
    fun `downloading state shows progress and cancel callback`() {
        val downloading = LocalAsrState.Downloading(
            downloadedBytes = LocalAsrModelSpec.TOTAL_BYTES / 2,
            totalBytes = LocalAsrModelSpec.TOTAL_BYTES,
        )
        setSettings(downloading)

        composeRule.onNodeWithText("下载中").assertExists()
        composeRule.onNodeWithText("正在下载本地语音模型…").assertExists()
        composeRule.onNodeWithTag("local_asr_progress").assertExists()
        val progressText = "已下载 ${LocalAsrModelFiles.formatMb(downloading.downloadedBytes)} / 约 229 MB（${downloading.percent}%）"
        composeRule.onNodeWithText(progressText).assertExists()
        composeRule.onNodeWithText("取消会丢弃已下载的部分", substring = true).assertExists()
        composeRule.onNodeWithTag("local_asr_download").assertDoesNotExist()
        composeRule.onNodeWithTag("local_asr_delete").assertDoesNotExist()

        composeRule.onNodeWithTag("local_asr_cancel").performClick()
        composeRule.runOnIdle { assertEquals(1, cancelCalls) }
        assertEquals(0, deleteCalls)
    }

    @Test
    fun `verifying state shows checking and installing without action buttons`() {
        setSettings(LocalAsrState.Verifying)

        composeRule.onNodeWithText("校验中").assertExists()
        composeRule.onNodeWithText("正在校验并安装本地模型…").assertExists()
        composeRule.onNodeWithText("SHA-256", substring = true).assertExists()
        composeRule.onNodeWithTag("local_asr_verifying_progress").assertExists()
        composeRule.onNodeWithTag("local_asr_download").assertDoesNotExist()
        composeRule.onNodeWithTag("local_asr_cancel").assertDoesNotExist()
        composeRule.onNodeWithTag("local_asr_delete").assertDoesNotExist()
    }

    @Test
    fun `failed state shows chinese error and retry triggers download`() {
        val error = "下载失败：无法连接下载服务器。已尝试 2 个下载地址，请检查网络后重试。"
        setSettings(LocalAsrState.Failed(error))

        composeRule.onNodeWithText("下载失败").assertExists()
        composeRule.onNodeWithTag("local_asr_error").assertExists()
        composeRule.onNodeWithText(error).assertExists()
        composeRule.onNodeWithText("下载失败不会影响自备 Key、Pro 语音与系统输入法语音", substring = true).assertExists()
        composeRule.onNodeWithTag("local_asr_download").assertDoesNotExist()

        composeRule.onNodeWithTag("local_asr_retry").performClick()
        composeRule.runOnIdle { assertEquals(1, downloadCalls) }
    }

    @Test
    fun `deleting state shows progress without action buttons`() {
        setSettings(LocalAsrState.Deleting)

        composeRule.onNodeWithText("删除中").assertExists()
        composeRule.onNodeWithText("正在删除本地模型…").assertExists()
        composeRule.onNodeWithTag("local_asr_delete").assertDoesNotExist()
        composeRule.onNodeWithTag("local_asr_download").assertDoesNotExist()
        composeRule.onNodeWithTag("local_asr_retry").assertDoesNotExist()
    }

    // -----------------------------------------------------------------------
    // 已就绪 → 删除确认
    // -----------------------------------------------------------------------

    @Test
    fun `ready state enables local recognition and delete requires confirmation`() {
        setSettings(LocalAsrState.Ready)

        composeRule.onNodeWithText("已就绪").assertExists()
        composeRule.onNodeWithText("本地语音识别已就绪", substring = true).assertExists()
        composeRule.onNodeWithText("且没有自备 Key / Pro 语音时", substring = true).assertExists()
        composeRule.onNodeWithText("录音不会上传", substring = true).assertExists()
        composeRule.onNodeWithTag("local_asr_download").assertDoesNotExist()
        composeRule.onNodeWithTag("local_asr_delete").assertExists()

        // 第一次点删除：只弹确认，不删除。
        composeRule.onNodeWithTag("local_asr_delete").performClick()
        composeRule.onNodeWithText("删除本地语音模型？").assertExists()
        composeRule.onNodeWithText("删除后会释放约 229 MB 存储空间", substring = true).assertExists()
        composeRule.onNodeWithText("若已填写自备 Key 或 Pro 生效", substring = true).assertExists()
        composeRule.onNodeWithText("（录音会上传）", substring = true).assertExists()
        composeRule.onNodeWithText("输入栏也不显示麦克风", substring = true).assertExists()
        composeRule.runOnIdle { assertEquals("确认前不得删除", 0, deleteCalls) }

        composeRule.onNodeWithText("取消").performClick()
        composeRule.onNodeWithText("删除本地语音模型？").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(0, deleteCalls) }

        // 再次点删除并确认：调用删除回调。
        composeRule.onNodeWithTag("local_asr_delete").performClick()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.runOnIdle { assertEquals(1, deleteCalls) }
        composeRule.onNodeWithText("删除本地语音模型？").assertDoesNotExist()
    }
}
