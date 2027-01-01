package com.mychen.learnharness.ui.screens

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.domain.seed.SeedStage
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
        enterAdvanced: Boolean = false,
        seedCatalog: SeedCatalog? = null,
        learningProfile: LearningProfile? = null,
        onSaveLearningProfile: (LearningProfile) -> Unit = {},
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
                    seedCatalog = seedCatalog,
                    learningProfile = learningProfile,
                    onSaveLearningProfile = onSaveLearningProfile,
                )
            }
        }
        composeRule.waitForIdle()
        if (enterAdvanced) {
            composeRule.onNodeWithTag("settings_open_advanced").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
    }

    private fun fieldText(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    // -----------------------------------------------------------------------
    // 1.9.4 学习阶段与方向（设置里可修改）
    // -----------------------------------------------------------------------

    @Test
    fun `learning stage and directions can be changed from settings`() {
        val catalog = SeedCatalog(
            version = 1,
            stages = listOf(
                SeedStage("junior", "初中", "初中内容", 1),
                SeedStage("senior", "高中", "高中内容", 2),
            ),
            clusters = listOf(
                SeedCluster("junior-math", "junior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
                SeedCluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, "#5B9CF6", 2),
                SeedCluster("senior-math", "senior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
            ),
        )
        val saved = mutableListOf<LearningProfile>()
        setSettings(
            seedCatalog = catalog,
            learningProfile = LearningProfile("junior", listOf("junior-math")),
            onSaveLearningProfile = { saved += it },
        )

        composeRule.onNodeWithTag("settings_learning_profile").performScrollTo().assertExists()
        composeRule.onNodeWithText("初中 · 数学").assertExists()
        composeRule.onNodeWithTag("settings_learning_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_profile_dialog").assertExists()
        composeRule.onNodeWithTag("profile_stage_senior").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_direction_senior-math").assertIsSelected()
        composeRule.onNodeWithTag("learning_profile_save").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(listOf(LearningProfile("senior", listOf("senior-math"))), saved)
        }
        composeRule.onNodeWithTag("learning_profile_dialog").assertDoesNotExist()
    }

    // -----------------------------------------------------------------------
    // 表单展示 / 关于 / 隐私
    // -----------------------------------------------------------------------

    @Test
    fun `shows teacher choices about attribution privacy and clear data entry on main settings`() {
        setSettings()

        composeRule.onNodeWithText("设置").assertExists()
        composeRule.onNodeWithText("选择老师").assertExists()
        composeRule.onNodeWithText("初级教师").assertExists()
        composeRule.onNodeWithText("高级教师").performScrollTo().assertExists()
        composeRule.onNodeWithText("当前：自定义老师").assertExists()
        composeRule.onNodeWithText("高级设置").performScrollTo().assertExists()
        // 模型技术配置与高级教师用量不在主设置页展示。
        composeRule.onNodeWithTag("settings_base_url").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_api_key").assertDoesNotExist()
        composeRule.onNodeWithTag("pro_section").assertDoesNotExist()
        composeRule.onNodeWithText("输入 tokens").assertDoesNotExist()
        composeRule.onNodeWithText("Base URL").assertDoesNotExist()

        // 关于：显示名、版本、原创品牌/图标声明、非官方社区二创声明、本项目/上游源码、技术标识、AGPL 与隐私说明
        composeRule.onNodeWithText("理阶").assertExists()
        composeRule.onNodeWithText("版本 2.0.0-preview（17）").performScrollTo().assertExists()
        composeRule.onNodeWithText("非官方社区中文二创版", substring = true).assertExists()
        composeRule.onNodeWithText("LearnHarness（AGPL-3.0）", substring = true).assertExists()
        composeRule.onNodeWithText("与上游项目没有隶属关系，也未获得其背书", substring = true).assertExists()
        composeRule.onNodeWithText("上游 LearnHarness 的名称、图标与官方发布归其作者所有", substring = true).assertExists()
        composeRule.onNodeWithText("本应用使用独立的「理阶」品牌与原创图标", substring = true).assertExists()
        composeRule.onNodeWithText("上游项目：https://github.com/amosblomqvist/learnharness").assertExists()
        composeRule.onNodeWithText("本项目源码（对应版本的完整源码与修改）：https://github.com/M-Y-chen/learnharness-android").assertExists()
        composeRule.onNodeWithText("本应用以 GNU AGPL-3.0 许可发布；第三方组件及其许可见下方声明。").assertExists()
        composeRule.onNodeWithText("技术标识说明", substring = true).assertExists()
        composeRule.onNodeWithText("applicationId 为 com.mychen.qingxue", substring = true).assertExists()
        composeRule.onNodeWithText("旧版 1.0.0 的本机数据不会自动迁移", substring = true).assertExists()
        // 不再把旧品牌作为显示名（技术标识 qingxue_* 仍保留）
        composeRule.onNodeWithText("轻学", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Qingxue", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("隐私说明").performScrollTo().assertExists()
        composeRule.onNodeWithText("API Key 保存在本机应用私有存储", substring = true).assertExists()
        composeRule.onNodeWithText("应用只与你配置的模型服务地址（或默认「免费体验」的发布者代理转发服务）、你主动使用的 DeepSeek 云端语音", substring = true).assertExists()
        composeRule.onNodeWithText("为支持本地/局域网模型服务", substring = true).assertExists()
        composeRule.onNodeWithText("清空本地数据").performScrollTo().assertExists()
    }

    @Test
    fun `api key visibility can be toggled`() {
        setSettings(enterAdvanced = true)
        composeRule.onNodeWithTag("settings_api_key").performScrollTo()

        composeRule.onNodeWithTag("settings_toggle_key").performClick()
        composeRule.waitForIdle()
        assertEquals("sk-old", fieldText("settings_api_key"))
        composeRule.onNodeWithText("隐藏").assertExists()

        composeRule.onNodeWithTag("settings_toggle_key").performClick()
        composeRule.waitForIdle()
        assertEquals("••••••", fieldText("settings_api_key"))
    }

    @Test
    fun `free tier is shown as the primary teacher without technical details`() {
        setSettings(
            initial = ModelSettings(
                provider = ProviderPreset.CUSTOM,
                baseUrl = FreeTier.baseUrl("https://proj.supabase.co", "1234567890abcdef"),
                model = FreeTier.MODEL,
                apiKey = "",
                savedAt = 1L,
            ),
        )

        composeRule.onNodeWithText("当前：初级教师").assertExists()
        composeRule.onNodeWithTag("settings_teacher_basic").assertIsSelected()
        composeRule.onNodeWithTag("settings_base_url").assertDoesNotExist()
    }

    @Test
    fun `selecting a preset fills base url and model suggestions remain editable`() {
        setSettings(enterAdvanced = true)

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
            enterAdvanced = true,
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
        setSettings(enterAdvanced = true)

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
        setSettings(enterAdvanced = true)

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
            "API Key 无效或未授权（HTTP 401），请到「设置 → 高级设置」检查 API Key。 服务端信息：invalid key",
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
        setSettings(initialState = ConnectionTestState.Loading, enterAdvanced = true)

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
        composeRule.onNodeWithText("sherpa-onnx 2.0.4（本地语音运行时，含 ONNX Runtime）").assertExists()
        composeRule.onNodeWithText("SenseVoiceSmall 模型（可选下载，不随 APK 分发）").assertExists()
        composeRule.onNodeWithText("关闭").performClick()
        composeRule.onNodeWithText("GPL-2.0（GNU General Public License v2）").assertDoesNotExist()
    }

    @Test
    fun `deepseek asr key is optional masked and saved separately from model key`() {
        setSettings(
            initial = ModelSettings(apiKey = "sk-old", deepseekAsrKey = "sk-asr"),
            enterAdvanced = true,
        )

        composeRule.onNodeWithText("DeepSeek 语音识别（可选）").performScrollTo().assertExists()
        composeRule.onNodeWithText("DeepSeek 语音识别 Key").assertExists()
        // 高级设置页只有 ASR 设置说明提到“按量计费”；隐私说明在主设置页，不在当前页。
        composeRule.onAllNodesWithText("按量计费", substring = true).assertCountEquals(1)
        composeRule.onNodeWithText("当前模型服务为 DeepSeek 时直接复用上方 API Key", substring = true).assertExists()

        // 独立语音 Key 同样默认掩码显示
        assertEquals("••••••", fieldText("settings_asr_key"))
        composeRule.onNodeWithTag("settings_toggle_asr_key").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("sk-asr", fieldText("settings_asr_key"))

        composeRule.onNodeWithTag("settings_asr_key").performTextReplacement("sk-new-asr")
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(1, savedDrafts.size)
            assertEquals("sk-new-asr", savedDrafts.single().deepseekAsrKey)
            assertEquals("sk-old", savedDrafts.single().apiKey)
        }
    }
}
