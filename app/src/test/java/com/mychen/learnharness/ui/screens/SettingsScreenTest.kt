package com.mychen.learnharness.ui.screens

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val savedDrafts = mutableListOf<ModelSettings>()
    private val testCalls = mutableListOf<Pair<String, String>>()
    private var clearCalls = 0
    private var nextTestState: ConnectionTestState? = null

    private fun setSettings(
        initial: ModelSettings = ModelSettings(apiKey = "sk-old"),
        initialState: ConnectionTestState = ConnectionTestState.Idle,
        saveResult: Boolean = true,
    ) {
        val settingsState = mutableStateOf(initial)
        val connectionState = mutableStateOf(initialState)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                SettingsScreen(
                    settings = settingsState.value,
                    connectionTest = connectionState.value,
                    onSave = { draft ->
                        savedDrafts += draft
                        if (saveResult) settingsState.value = draft.normalized()
                        saveResult
                    },
                    onTestConnection = { baseUrl, apiKey ->
                        testCalls += baseUrl to apiKey
                        nextTestState?.let { connectionState.value = it }
                    },
                    onClearTestResult = { connectionState.value = ConnectionTestState.Idle },
                    onClearAllData = { clearCalls++ },
                )
            }
        }
    }

    private fun fieldText(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    // -----------------------------------------------------------------------
    // 表单展示 / 关于 / 隐私
    // -----------------------------------------------------------------------

    @Test
    fun `shows model form about attribution privacy and clear data entry`() {
        setSettings()

        composeRule.onNodeWithText("设置").assertExists()
        composeRule.onNodeWithText("模型服务").assertExists()
        composeRule.onNodeWithText("DeepSeek").assertExists()
        composeRule.onNodeWithTag("settings_base_url").performScrollTo().assertExists()

        assertEquals("https://api.deepseek.com", fieldText("settings_base_url"))
        assertEquals("deepseek-chat", fieldText("settings_model"))
        // API Key 默认以密码样式显示（6 个字符 → 6 个掩码点）
        assertEquals("••••••", fieldText("settings_api_key"))
        composeRule.onNodeWithText("测试连接").assertExists()
        composeRule.onNodeWithText("保存设置").assertExists()

        // 关于：版本、非官方声明、上游链接、AGPL 与隐私说明
        composeRule.onNodeWithText("版本 1.0.0（1）").performScrollTo().assertExists()
        composeRule.onNodeWithText("非官方社区安卓版", substring = true).assertExists()
        composeRule.onNodeWithText("上游项目：https://github.com/amosblomqvist/learnharness").assertExists()
        composeRule.onNodeWithText("本应用以 GNU AGPL-3.0 许可发布；第三方组件及其许可见下方声明。").assertExists()
        composeRule.onNodeWithText("隐私说明").performScrollTo().assertExists()
        composeRule.onNodeWithText("API Key 仅保存在本机应用私有存储", substring = true).assertExists()
        composeRule.onNodeWithText("应用只与你配置的模型服务地址通信", substring = true).assertExists()
        composeRule.onNodeWithText("为支持本地/局域网模型服务", substring = true).assertExists()
        composeRule.onNodeWithText("清空本地数据").performScrollTo().assertExists()
    }

    @Test
    fun `api key visibility can be toggled`() {
        setSettings()
        composeRule.onNodeWithTag("settings_api_key").performScrollTo()

        composeRule.onNodeWithText("显示").performClick()
        composeRule.waitForIdle()
        assertEquals("sk-old", fieldText("settings_api_key"))
        composeRule.onNodeWithText("隐藏").assertExists()
        composeRule.onNodeWithText("显示").assertDoesNotExist()

        composeRule.onNodeWithText("隐藏").performClick()
        composeRule.waitForIdle()
        assertEquals("••••••", fieldText("settings_api_key"))
        composeRule.onNodeWithText("显示").assertExists()
    }

    @Test
    fun `selecting a preset fills base url and model suggestions remain editable`() {
        setSettings()

        composeRule.onNodeWithTag("settings_provider").performScrollTo().performClick()
        composeRule.onNodeWithText("OpenAI").performClick()
        composeRule.waitForIdle()

        assertEquals("https://api.openai.com/v1", fieldText("settings_base_url"))
        assertEquals("gpt-4o-mini", fieldText("settings_model"))

        // 建议模型可点击填入
        composeRule.onNodeWithText("gpt-4o").performScrollTo().performClick()
        assertEquals("gpt-4o", fieldText("settings_model"))

        // 模型名仍可手动编辑
        composeRule.onNodeWithTag("settings_model").performScrollTo().performTextReplacement("my-custom-model")
        assertEquals("my-custom-model", fieldText("settings_model"))
        assertEquals("https://api.openai.com/v1", fieldText("settings_base_url"))
    }

    // -----------------------------------------------------------------------
    // 保存校验
    // -----------------------------------------------------------------------

    @Test
    fun `save validates required fields and normalizes values`() {
        setSettings(
            initial = ModelSettings(provider = ProviderPreset.DEEPSEEK, baseUrl = "", model = "", apiKey = ""),
        )

        // 空表单：三个字段都报错，不调用保存
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertTrue(savedDrafts.isEmpty()) }
        composeRule.onNodeWithText("请输入 Base URL").assertExists()
        composeRule.onNodeWithText("请输入模型名称").assertExists()
        composeRule.onNodeWithText("请输入 API Key（本地免鉴权服务请选择「自定义」）").assertExists()

        // 非法 Base URL：本地校验拦截
        composeRule.onNodeWithTag("settings_base_url").performScrollTo().performTextInput("not a url")
        composeRule.onNodeWithTag("settings_model").performScrollTo().performTextInput("deepseek-chat")
        composeRule.onNodeWithTag("settings_api_key").performScrollTo().performTextInput("sk-abc")
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertTrue(savedDrafts.isEmpty()) }
        composeRule.onNodeWithText("Base URL 不能包含空格").assertExists()

        // 修正为带多余空格的完整端点：保存时规范化（去空格/去端点/去尾斜杠）
        composeRule.onNodeWithTag("settings_base_url").performScrollTo()
            .performTextReplacement("  https://api.deepseek.com/v1/chat/completions/  ")
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(1, savedDrafts.size)
            assertEquals("  https://api.deepseek.com/v1/chat/completions/  ", savedDrafts.single().baseUrl)
            assertEquals("deepseek-chat", savedDrafts.single().model)
            assertEquals("sk-abc", savedDrafts.single().apiKey)
        }
        // 保存成功后界面展示规范化后的值
        assertEquals("https://api.deepseek.com/v1", fieldText("settings_base_url"))
        assertEquals("deepseek-chat", fieldText("settings_model"))
    }

    @Test
    fun `custom provider allows saving without api key`() {
        setSettings()

        composeRule.onNodeWithTag("settings_provider").performScrollTo().performClick()
        composeRule.onNodeWithText("自定义").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_api_key").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(1, savedDrafts.size)
            assertEquals(ProviderPreset.CUSTOM, savedDrafts.single().provider)
            assertEquals("", savedDrafts.single().apiKey)
            assertEquals("https://api.deepseek.com", savedDrafts.single().baseUrl)
        }
    }

    // -----------------------------------------------------------------------
    // 测试连接
    // -----------------------------------------------------------------------

    @Test
    fun `test connection shows model count names success and failure with http status`() {
        setSettings()

        nextTestState = ConnectionTestState.Success(
            ConnectionTestResult(
                success = true,
                httpStatus = 200,
                modelCount = 3,
                modelNames = listOf("deepseek-chat", "deepseek-reasoner", "deepseek-coder"),
                message = "连接成功",
            ),
        )
        composeRule.onNodeWithTag("settings_test").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(listOf("https://api.deepseek.com" to "sk-old"), testCalls)
        }
        composeRule.onNodeWithText("连接成功").performScrollTo().assertExists()
        composeRule.onNodeWithText("发现 3 个模型").assertExists()
        composeRule.onNodeWithText("deepseek-chat、deepseek-reasoner、deepseek-coder").assertExists()

        nextTestState = ConnectionTestState.Failure(
            "API Key 无效或未授权（HTTP 401），请到「设置」检查 API Key。 服务端信息：invalid key",
            httpStatus = 401,
        )
        composeRule.onNodeWithTag("settings_test").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle { assertEquals(2, testCalls.size) }
        composeRule.onNodeWithText("连接失败（HTTP 401）").performScrollTo().assertExists()
        composeRule.onNodeWithText("API Key 无效或未授权（HTTP 401）", substring = true).assertExists()
        composeRule.onNodeWithText("服务端信息：invalid key", substring = true).assertExists()
        composeRule.onNodeWithText("连接成功").assertDoesNotExist()

        // 修改 Base URL 会清掉旧测试结果
        composeRule.onNodeWithTag("settings_base_url").performScrollTo().performTextReplacement("ftp://bad")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("连接失败（HTTP 401）").assertDoesNotExist()

        // 非法 Base URL：界面本地校验，不发起请求，并显示错误
        nextTestState = null
        composeRule.onNodeWithTag("settings_test").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Base URL 格式不正确，请填写如 https://api.example.com/v1 的地址").assertExists()
        composeRule.runOnIdle { assertEquals(2, testCalls.size) }
    }

    @Test
    fun `loading state disables test button and shows progress text`() {
        setSettings(initialState = ConnectionTestState.Loading)

        composeRule.onNodeWithTag("settings_test").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("测试中…").performScrollTo().assertExists()
        composeRule.onNodeWithText("正在请求 {base}/models 测试连接…").performScrollTo().assertExists()
    }

    // -----------------------------------------------------------------------
    // 清空数据 / 许可
    // -----------------------------------------------------------------------

    @Test
    fun `clear local data requires confirmation`() {
        setSettings()

        composeRule.onNodeWithTag("settings_clear").performScrollTo().performClick()
        composeRule.onNodeWithText("清空本地数据？").assertExists()
        composeRule.runOnIdle { assertEquals(0, clearCalls) }

        composeRule.onNodeWithText("取消").performClick()
        composeRule.onNodeWithText("清空本地数据？").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(0, clearCalls) }

        composeRule.onNodeWithTag("settings_clear").performScrollTo().performClick()
        composeRule.onNodeWithText("全部清空").performClick()
        composeRule.runOnIdle { assertEquals(1, clearCalls) }
        composeRule.onNodeWithText("清空本地数据？").assertDoesNotExist()
    }

    @Test
    fun `licenses dialog lists third party components and closes`() {
        setSettings()

        composeRule.onNodeWithTag("settings_licenses").performScrollTo().performClick()
        composeRule.onNodeWithText("JLaTeXMath / ru.noties:jlatexmath-android 0.2.0").assertExists()
        composeRule.onNodeWithText("GPL-2.0（GNU General Public License v2）").assertExists()
        composeRule.onNodeWithText("关闭").performClick()
        composeRule.onNodeWithText("GPL-2.0（GNU General Public License v2）").assertDoesNotExist()
    }
}
