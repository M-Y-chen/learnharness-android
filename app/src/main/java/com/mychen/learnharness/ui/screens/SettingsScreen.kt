package com.mychen.learnharness.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.BuildConfig
import com.mychen.learnharness.R
import com.mychen.learnharness.account.ProUiState
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.BaseUrl
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.SettingsValidator
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.components.LearnAlertDialog
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnDropdownMenu
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnOutlinedButton
import com.mychen.learnharness.ui.components.LearnRadioButton
import com.mychen.learnharness.ui.components.LearnSwitch
import com.mychen.learnharness.ui.components.LocalAsrSection
import com.mychen.learnharness.ui.components.ProSection
import com.mychen.learnharness.ui.components.ReviewPermissionsSection
import com.mychen.learnharness.ui.components.ReviewSettingsEditor
import com.mychen.learnharness.ui.components.VoiceInputSection
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LocalLearnColors
import com.mychen.learnharness.voice.LocalAsrState
import com.mychen.learnharness.voice.VoiceInputSource

private const val UPSTREAM_URL = "https://github.com/amosblomqvist/learnharness"

/**
 * 设置页：默认只展示易懂的「初级教师 / 高级教师」选择、账号与同步、学习偏好和关于；
 * 高级教师开通/用量/兑换码与自定义模型（Base URL、API Key、语音 Key、连接测试等）收进「高级设置」子页。
 * 关于（版本、原创品牌与图标、非官方社区二创与上游致谢声明、本项目/上游源码链接、技术标识说明、AGPL-3.0、第三方许可、隐私说明）；清空本地数据（二次确认）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: ModelSettings,
    connectionTest: ConnectionTestState,
    onSave: (ModelSettings) -> Boolean,
    onTestConnection: (baseUrl: String, apiKey: String) -> Unit,
    onClearTestResult: () -> Unit,
    onClearAllData: () -> Unit,
    /** 账号与同步入口（可选；为 null 时不显示入口，保持既有调用/测试兼容）。 */
    accountLabel: String? = null,
    onOpenAccount: (() -> Unit)? = null,
    /** 出题与复习默认设置（`viewModel.review.settings`）。 */
    reviewSettings: ReviewSettings = ReviewSettings(),
    /** 保存出题与复习设置（调用 ViewModel.updateReviewSettings）；返回 false 时界面提示失败。 */
    onSaveReviewSettings: ((ReviewSettings) -> Boolean)? = null,
    /** 发送测试通知（调用 ViewModel.sendTestReviewNotification）；为 null 时不显示测试按钮。 */
    onTestReviewNotification: (() -> Boolean)? = null,
    /** 通知/精确闹钟权限授予或从系统设置返回后重排提醒（调用 ViewModel.rescheduleReviewReminders）。 */
    onRescheduleReviewReminders: () -> Unit = {},
    /** 理阶 Pro 状态与操作（账号登录后由 MainViewModel/ProManager 提供；默认值保持既有测试/调用兼容）。 */
    proState: ProUiState = ProUiState(),
    onRefreshPro: () -> Unit = {},
    onRedeemPro: (String) -> Unit = {},
    onUsePro: () -> Unit = {},
    onStopPro: () -> Unit = {},
    /** 切换到初级教师（免费体验）；默认空实现，保持既有调用/测试兼容。 */
    onUseFree: () -> Unit = {},
    /** 1.9.4 种子内容库与当前学习档案（设置里可修改学段/学习方向）；默认 null 时隐藏入口（兼容旧测试）。 */
    seedCatalog: SeedCatalog? = null,
    learningProfile: LearningProfile? = null,
    onSaveLearningProfile: (LearningProfile) -> Unit = {},
    /** 打开隐藏菜单（根组件传入）；为 null 时不显示菜单按钮，兼容既有调用/测试。 */
    onOpenMenu: (() -> Unit)? = null,
    /** 本地语音识别（SenseVoiceSmall）模型状态与操作；默认未安装，保持既有调用/测试兼容。 */
    localAsrState: LocalAsrState = LocalAsrState.NotInstalled,
    onDownloadLocalModel: () -> Unit = {},
    onCancelLocalModelDownload: () -> Unit = {},
    onDeleteLocalModel: () -> Unit = {},
    /** 「语音输入」总开关与当前来源（设置主页；默认关闭/无来源以兼容既有调用）。 */
    voiceInputEnabled: Boolean = false,
    voiceInputSource: VoiceInputSource = VoiceInputSource.NONE,
    onSetVoiceInputEnabled: (Boolean) -> Unit = {},
    /** 复习测试模式（本机开关，默认关；仅用于测试加速入口）。 */
    reviewTestMode: Boolean = false,
    onReviewTestModeChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    var providerName by rememberSaveable { mutableStateOf(settings.provider.name) }
    var baseUrl by rememberSaveable { mutableStateOf(settings.baseUrl) }
    var model by rememberSaveable { mutableStateOf(settings.model) }
    var apiKey by rememberSaveable { mutableStateOf(settings.apiKey) }
    var showKey by rememberSaveable { mutableStateOf(false) }
    var deepseekAsrKey by rememberSaveable { mutableStateOf(settings.deepseekAsrKey) }
    var showAsrKey by rememberSaveable { mutableStateOf(false) }
    var baseUrlError by rememberSaveable { mutableStateOf("") }
    var modelError by rememberSaveable { mutableStateOf("") }
    var apiKeyError by rememberSaveable { mutableStateOf("") }
    var presetMenuOpen by remember { mutableStateOf(false) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var showLicensesDialog by rememberSaveable { mutableStateOf(false) }
    var showAgplDialog by rememberSaveable { mutableStateOf(false) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    var showHelpDialog by rememberSaveable { mutableStateOf(false) }
    var showProfileDialog by rememberSaveable { mutableStateOf(false) }
    // 高级设置为页面内子页：离开设置再回来默认回到易懂的主设置；旋转/进程重建也回到主设置。
    var showAdvanced by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // 主设置 ↔ 高级设置切换时回到顶部；高级页内系统返回先回主设置。
    LaunchedEffect(showAdvanced) { scrollState.scrollTo(0) }
    BackHandler(enabled = showAdvanced) { showAdvanced = false }

    val provider = ProviderPreset.fromName(providerName)
    val freeDraft = provider == ProviderPreset.CUSTOM && FreeTier.isFreeBaseUrl(baseUrl)
    val proDraft = provider == ProviderPreset.CUSTOM && ProTier.isProBaseUrl(baseUrl)
    val usingProApplied = ProTier.isPro(settings)
    // 当前老师模式的边界说明：主界面不再常驻，收进顶栏「更多 → 说明」。
    val modeNote = when {
        proDraft -> "当前使用高级教师（理阶 Pro，DeepSeek ${ProTier.MODEL}）：请求经发布者代理转发，凭证由账号管理。要改用自定义老师，可在下方选择其它服务商并保存。"
        freeDraft -> "当前使用初级教师（免费体验，智谱 GLM）。要改用自定义老师，可在下方选择其它服务商并保存。"
        else -> "当前使用自定义老师：请求从本机直接发送到你配置的模型服务（需兼容 OpenAI 接口）。"
    }
    val appliedKey = buildString {
        append(settings.provider.name).append('|').append(settings.baseUrl).append('|')
            .append(settings.model).append('|').append(settings.apiKey).append('|')
            .append(settings.deepseekAsrKey)
    }
    var appliedKeyState by rememberSaveable { mutableStateOf(appliedKey) }

    // 外部设置变更（保存后规范化、清空数据）时同步草稿；仅切换 tab 返回不会覆盖未保存的编辑。
    LaunchedEffect(settings) {
        val key = buildString {
            append(settings.provider.name).append('|').append(settings.baseUrl).append('|')
                .append(settings.model).append('|').append(settings.apiKey).append('|')
                .append(settings.deepseekAsrKey)
        }
        if (key != appliedKeyState) {
            providerName = settings.provider.name
            baseUrl = settings.baseUrl
            model = settings.model
            apiKey = settings.apiKey
            deepseekAsrKey = settings.deepseekAsrKey
            baseUrlError = ""
            modelError = ""
            apiKeyError = ""
            appliedKeyState = key
        }
    }

    fun validateAndSave() {
        val validation = SettingsValidator.validate(provider, baseUrl, model, apiKey)
        baseUrlError = validation.baseUrlError.orEmpty()
        modelError = validation.modelError.orEmpty()
        apiKeyError = validation.apiKeyError.orEmpty()
        if (!validation.isValid) return
        val draft = ModelSettings(
            provider = provider,
            baseUrl = baseUrl,
            model = model,
            apiKey = apiKey,
            deepseekAsrKey = deepseekAsrKey,
        )
        if (onSave(draft)) {
            val normalized = draft.normalized()
            baseUrl = normalized.baseUrl
            model = normalized.model
            apiKey = normalized.apiKey
            deepseekAsrKey = normalized.deepseekAsrKey
            baseUrlError = ""
            modelError = ""
            apiKeyError = ""
            showKey = false
            showAsrKey = false
        }
    }

    fun testConnection() {
        onClearTestResult()
        val urlError = BaseUrl.validate(baseUrl)
        baseUrlError = urlError.orEmpty()
        if (urlError == null) {
            onTestConnection(baseUrl, apiKey)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                if (showAdvanced) {
                    LearnIconButton(
                        icon = LearnIcons.Back,
                        contentDescription = "返回设置",
                        onClick = { showAdvanced = false },
                        modifier = Modifier.testTag("settings_advanced_back"),
                    )
                } else if (onOpenMenu != null) {
                    LearnIconButton(
                        icon = LearnIcons.Menu,
                        contentDescription = "打开菜单",
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("settings_open_menu"),
                    )
                }
            },
            title = {
                Text(
                    text = if (showAdvanced) "高级设置" else "设置",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
            },
            actions = {
                Box {
                    LearnIconButton(
                        icon = LearnIcons.More,
                        contentDescription = "更多",
                        onClick = { moreMenuOpen = true },
                        modifier = Modifier.testTag("settings_more"),
                    )
                    LearnDropdownMenu(
                        expanded = moreMenuOpen,
                        onDismissRequest = { moreMenuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("说明", style = MaterialTheme.typography.bodyMedium) },
                            onClick = {
                                moreMenuOpen = false
                                showHelpDialog = true
                            },
                            modifier = Modifier.testTag("settings_help_item"),
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 30.dp),
        ) {
            if (showAdvanced) {
                // ---------------- 高级教师（理阶 Pro） ----------------
                ProSection(
                    proState = proState,
                    usingPro = usingProApplied,
                    onOpenAccount = onOpenAccount,
                    onRefresh = onRefreshPro,
                    onRedeem = onRedeemPro,
                    onUsePro = onUsePro,
                    onStopPro = onStopPro,
                )
                Spacer(Modifier.height(20.dp))

                // ---------------- 自定义老师（自带模型服务） ----------------
                Text(
                    text = "自定义老师（自带模型）",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(12.dp))

            Text(
                text = "服务预设",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Box {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { presetMenuOpen = true }
                        .testTag("settings_provider"),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = when {
                                proDraft -> "高级教师（发布者代理）"
                                freeDraft -> "初级教师（免费体验）"
                                else -> provider.label
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = LearnIcons.ChevronDown,
                            contentDescription = "选择模型服务预设",
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
                LearnDropdownMenu(
                    expanded = presetMenuOpen,
                    onDismissRequest = { presetMenuOpen = false },
                ) {
                    ProviderPreset.entries.forEach { preset ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(preset.label, style = MaterialTheme.typography.titleSmall)
                                    if (!preset.isCustom) {
                                        Text(
                                            text = preset.defaultBaseUrl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            },
                            onClick = {
                                presetMenuOpen = false
                                if (providerName != preset.name) {
                                    providerName = preset.name
                                    onClearTestResult()
                                    if (!preset.isCustom) {
                                        baseUrl = preset.defaultBaseUrl
                                        model = preset.defaultModel
                                    }
                                    baseUrlError = ""
                                    modelError = ""
                                    apiKeyError = ""
                                }
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = baseUrl,
                onValueChange = {
                    baseUrl = it
                    baseUrlError = ""
                    onClearTestResult()
                },
                modifier = Modifier.fillMaxWidth().testTag("settings_base_url"),
                label = { Text("Base URL") },
                placeholder = { Text("https://api.example.com/v1") },
                isError = baseUrlError.isNotEmpty(),
                supportingText = if (baseUrlError.isNotEmpty()) {
                    { Text(baseUrlError) }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Next,
                ),
            )

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = model,
                onValueChange = {
                    model = it
                    modelError = ""
                },
                modifier = Modifier.fillMaxWidth().testTag("settings_model"),
                label = { Text("模型名称") },
                placeholder = { Text("例如：deepseek-chat") },
                isError = modelError.isNotEmpty(),
                supportingText = if (modelError.isNotEmpty()) {
                    { Text(modelError) }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            if (provider.suggestedModels.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    provider.suggestedModels.forEach { suggestion ->
                        val isSelected = model.trim() == suggestion
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    model = suggestion
                                    modelError = ""
                                }
                                .testTag("settings_model_suggestion"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
                            contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            if (proDraft) {
                Text(
                    text = "高级教师凭证由账号管理，无需填写 API Key；当前模型为 ${ProTier.MODEL}。",
                    modifier = Modifier.testTag("settings_pro_api_note"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        apiKeyError = ""
                        onClearTestResult()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("settings_api_key"),
                    label = { Text("API Key") },
                    placeholder = {
                        Text(
                            when {
                                freeDraft -> "免费体验无需填写 API Key（由发布者代理）"
                                provider.isCustom -> "本地免鉴权服务可留空"
                                else -> "粘贴你的 API Key"
                            },
                        )
                    },
                    isError = apiKeyError.isNotEmpty(),
                    supportingText = if (apiKeyError.isNotEmpty()) {
                        { Text(apiKeyError) }
                    } else {
                        null
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(
                            onClick = { showKey = !showKey },
                            modifier = Modifier.testTag("settings_toggle_key"),
                        ) {
                            Text(if (showKey) "隐藏" else "显示")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "DeepSeek 语音识别（可选）",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "自备 DeepSeek 语音识别 Key（可选付费）：在「设置」打开「语音输入」后，来源按 自备 Key → 理阶 Pro 语音 → 本地语音模型 的顺序选择；这里填写后优先级最高，录音会直接上传到 DeepSeek 云端转写并按量计费（本地模型不会被使用）。当前模型服务为 DeepSeek 时直接复用上方 API Key，其他服务商请在此单独填写；Pro 用户也可填写自己的 Key。不填写时 Pro 用户使用 Pro 语音，否则可用本地模型。不配置时可使用系统输入法自带的语音输入。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = deepseekAsrKey,
                onValueChange = {
                    deepseekAsrKey = it
                },
                modifier = Modifier.fillMaxWidth().testTag("settings_asr_key"),
                label = { Text("DeepSeek 语音识别 Key") },
                placeholder = {
                    Text(
                        if (provider == ProviderPreset.DEEPSEEK) {
                            "留空即可复用上方 DeepSeek API Key"
                        } else {
                            "sk-…（仅用于云端语音识别）"
                        },
                    )
                },
                supportingText = {
                    Text("可选。仅保存在本机；账号同步时纳入端到端加密的 API Key 保险库，不会明文上传；不记录音频与 Key。")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (showAsrKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(
                        onClick = { showAsrKey = !showAsrKey },
                        modifier = Modifier.testTag("settings_toggle_asr_key"),
                    ) {
                        Text(if (showAsrKey) "隐藏" else "显示")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LearnOutlinedButton(
                    onClick = { testConnection() },
                    enabled = connectionTest !is ConnectionTestState.Loading,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_test"),
                ) {
                    if (connectionTest is ConnectionTestState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("测试中…")
                    } else {
                        Icon(LearnIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("测试连接")
                    }
                }
                LearnButton(
                    onClick = { validateAndSave() },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_save"),
                ) {
                    Icon(LearnIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("保存设置")
                }
            }

            Spacer(Modifier.height(12.dp))
            ConnectionTestResultCard(state = connectionTest)

            Spacer(Modifier.height(20.dp))
            // ---------------- 本地语音识别（免费 · 离线；SenseVoiceSmall / sherpa-onnx） ----------------
            LocalAsrSection(
                state = localAsrState,
                onDownload = onDownloadLocalModel,
                onCancelDownload = onCancelLocalModelDownload,
                onDelete = onDeleteLocalModel,
            )
            } else {
                TeacherPicker(
                    usingFreeTier = FreeTier.isFree(settings),
                    usingProTier = usingProApplied,
                    proState = proState,
                    onUseFree = onUseFree,
                    onUsePro = onUsePro,
                    onOpenAdvanced = { showAdvanced = true },
                )
            }

            if (!showAdvanced) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(Modifier.height(18.dp))
                VoiceInputSection(
                    enabled = voiceInputEnabled,
                    source = voiceInputSource,
                    onEnabledChange = onSetVoiceInputEnabled,
                )
            }

            if (!showAdvanced && onOpenAccount != null && accountLabel != null) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "账号与同步",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_account")
                        .clickable(role = Role.Button, onClick = onOpenAccount),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "账号与同步",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = accountLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "进入",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "可选功能：登录后可同步会话、要点与设置；API Key 仅在设置同步口令后以密文上传。不登录不影响本地使用。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            if (!showAdvanced) {
            // ---------------- 学习阶段与方向（1.9.4 种子内容库） ----------------
            if (seedCatalog != null && learningProfile != null) {
                Spacer(Modifier.height(26.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "学习阶段与方向",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                val stageTitle = seedCatalog.stage(learningProfile.stageId)?.title ?: learningProfile.stageId
                val directionTitles = learningProfile.directions.mapNotNull { seedCatalog.cluster(it)?.title }
                    .ifEmpty { learningProfile.directions }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_learning_profile")
                        .clickable(role = Role.Button) { showProfileDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$stageTitle · ${directionTitles.joinToString("、")}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "推荐、基础卡、分类与知识星系按学段和方向显示；收藏显示全部。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "修改",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                        )
                    }
                }
            }

            // ---------------- 出题与复习 ----------------
            Spacer(Modifier.height(26.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(18.dp))
            ReviewSettingsEditor(
                settings = reviewSettings,
                onSave = { draft -> onSaveReviewSettings?.invoke(draft) ?: true },
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(14.dp))
            // ---------------- 复习测试模式（仅本机、仅用于测试） ----------------
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("settings_review_test_section"),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "复习测试模式",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "打开后复习页出现「测试：全部立即到期」和条目菜单「立即到期」。仅用于测试。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        LearnSwitch(
                            checked = reviewTestMode,
                            onCheckedChange = onReviewTestModeChange,
                            modifier = Modifier.testTag("settings_review_test_mode"),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "仅把到期日改为今天并清除 snooze，不改变稳定度/记忆历史；评分后仍按真实 FSRS 排期。仅本机生效、不参与云同步；关闭后测试入口隐藏。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("settings_review_test_note"),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(16.dp))
            ReviewPermissionsSection(
                onTestNotification = onTestReviewNotification,
                onReschedule = onRescheduleReviewReminders,
            )

            // ---------------- 关于 ----------------
            Spacer(Modifier.height(26.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(18.dp))
            Text(
                text = "关于",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "理阶",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "版本 ${BuildConfig.VERSION_NAME}（${BuildConfig.VERSION_CODE}）",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "理阶是基于 Amos Blomqvist 的 LearnHarness（AGPL-3.0）的独立衍生作品，属非官方社区中文二创版；与上游项目没有隶属关系，也未获得其背书。上游 LearnHarness 的名称、图标与官方发布归其作者所有；本应用使用独立的「理阶」品牌与原创图标，特此致谢上游。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "上游项目：$UPSTREAM_URL",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "本项目源码（对应版本的完整源码与修改）：https://github.com/M-Y-chen/learnharness-android",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "本应用以 GNU AGPL-3.0 许可发布；第三方组件及其许可见下方声明。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "技术标识说明：applicationId 为 com.mychen.qingxue，代码命名空间为 com.mychen.learnharness，本机存储沿用 qingxue_* 名称；这些标识为兼容既有安装与数据而保留，不是应用显示名。旧版 1.0.0 的本机数据不会自动迁移，两者可共存，卸载旧版会删除其数据。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TextButton(
                            onClick = { showLicensesDialog = true },
                            modifier = Modifier.testTag("settings_licenses"),
                        ) {
                            Text("开源许可与第三方声明")
                        }
                        TextButton(
                            onClick = { showAgplDialog = true },
                            modifier = Modifier.testTag("settings_agpl"),
                        ) {
                            Text("AGPL-3.0 全文")
                        }
                    }
                    TextButton(
                        onClick = {
                            runCatching { uriHandler.openUri(UPSTREAM_URL) }
                        },
                    ) {
                        Text("访问上游 GitHub 仓库")
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "隐私说明",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    PrivacyBullet("API Key 保存在本机应用私有存储（SharedPreferences，未额外加密），不参与系统备份，不会发送给除你配置的模型服务之外的任何一方——除非你主动在「账号与同步」设置同步口令并解锁保险库后保存设置，此时 API Key 仅以 AES-256-GCM 密文上传到你的 Supabase 账号；同步口令与明文 Key 不会上传。")
                    PrivacyBullet("应用只与你配置的模型服务地址（或默认「免费体验」的发布者代理转发服务）、你主动使用的 DeepSeek 云端语音、你主动使用的理阶 Pro 模型/语音代理、你主动下载本地语音模型时的模型文件地址（hf-mirror / Hugging Face）、以及可选的 Supabase 账号服务通信。没有遥测、广告或自动更新；免费体验代理只保存加盐哈希后的限额计数，不保存对话内容。")
                    PrivacyBullet("会话、知识要点、出题/复习设置、复习队列与复习历史默认只保存在本机应用私有目录（其中通知权限、精确闹钟状态与“今天是否已提醒”标记仅存本机、不参与同步）；若你登录并同步，会话、知识要点、设置与复习数据会以明文保存到你的 Supabase 项目中（RLS 仅本人可读写；项目所有者可在控制台查看）。云端不保存登录密码、同步口令、派生密钥或明文 API Key。")
                    PrivacyBullet("不登录时全部功能仍在本机使用，不会创建账号绑定或触碰云同步元数据。退出登录保留本机数据；「清空本地数据」会解除本机账号绑定并清除登录状态、保险库本地信封与缓存，但不会删除云端数据（重新登录可恢复）。切换账号需确认并清理本机旧账号数据。")
                    PrivacyBullet("卸载应用或在下方「清空本地数据」会删除全部本机会话、要点、设置与 API Key。")
                    PrivacyBullet("为支持本地/局域网模型服务，自定义 Base URL 允许 http://。使用 http 时 API Key 与对话内容会以明文经过网络，请仅在可信网络中使用，并优先选择 https。")
                    PrivacyBullet("应用申请网络权限（INTERNET）、录音权限（RECORD_AUDIO，仅在你主动点击麦克风开始应用内语音时请求），以及仅用于复习提醒的通知权限（POST_NOTIFICATIONS）、开机/时间变更后重排提醒所需的 RECEIVE_BOOT_COMPLETED 与精确闹钟特殊权限（SCHEDULE_EXACT_ALARM，Android 12+）。通知与精确闹钟权限可拒绝，拒绝后只是不发送系统提醒，应用内复习不受影响；不含存储、相册、位置等其他权限，也不做文件/图片上传（导出的 .ics 仅写入应用缓存并经系统分享面板交给你选择的应用）。")
                    PrivacyBullet("应用内语音识别仅在「设置 → 语音输入」总开关开启且存在可用来源时启用，来源按以下顺序选择：① 自备 DeepSeek 语音识别 Key：录音直连 DeepSeek 云端转写（按量计费，受 DeepSeek 服务条款与隐私政策约束）；② 理阶 Pro 语音：录音经发布者托管的 Pro 代理调用 DeepSeek 识别（单次最长 60 秒，计入 Pro 请求额度，发布者不保存音频）；③ 本地语音模型：在本机离线识别（免费、不需要 Key、录音不出设备、不上传）。开关关闭或没有可用来源时，输入栏不显示麦克风；也可继续使用系统输入法语音（由输入法处理，不会自动替代）。录音只在内存中暂存，应用不把录音写入磁盘或日志、不保留音频；识别结果只写入输入框草稿、不会自动发送。")
                    PrivacyBullet("本地语音模型（SenseVoiceSmall，基于 sherpa-onnx）为可选下载：仅在你于「设置 → 高级设置」确认后下载，并保存在本机应用私有目录（约 229 MB）；下载时只访问模型文件地址（hf-mirror / Hugging Face），识别过程不联网。下载模型不会自动打开「语音输入」开关；删除本地模型即清理这些文件，删除后按上面的来源顺序回退云端或隐藏麦克风。")
                    PrivacyBullet("对话内容会发送给你配置的模型服务商，其数据处理方式受该服务商的隐私政策约束。使用免费体验时，内容会经发布者代理转发给智谱 GLM，适用智谱的条款与隐私政策；代理本身不保存对话内容。")
                    PrivacyBullet("使用理阶 Pro 时，对话内容会经发布者托管的 Pro 代理转发给 DeepSeek（模型 deepseek-v4-pro），适用 DeepSeek 的条款与隐私政策；Pro 代理会记录每次请求的 token 用量（含输入、缓存命中、输出与推理 token）用于额度统计与计费核对，不保存对话正文。Pro 语音由同一 Pro 代理调用 DeepSeek 识别，音频不保存，单次最长 60 秒，计入 Pro 请求额度（以服务端规则为准）。Pro 凭证只保存在本机应用私有存储，不进入设置云同步与 API Key 保险库。")
                }
            }

            Spacer(Modifier.height(20.dp))
            LearnOutlinedButton(
                onClick = { showClearDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_clear"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f)),
            ) {
                Icon(LearnIcons.Trash, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("清空本地数据")
            }
            }
        }
    }

    if (showClearDialog) {
        ConfirmDialog(
            title = "清空本地数据？",
            text = "将删除本机保存的全部会话、知识要点、设置、学习阶段与方向档案、API Key 与种子点关联，并解除本机账号绑定、清除登录状态与保险库缓存；不会删除云端数据（重新登录可恢复）。本机数据清除后无法恢复。",
            confirmLabel = "全部清空",
            destructive = true,
            onConfirm = {
                showClearDialog = false
                onClearAllData()
            },
            onDismiss = { showClearDialog = false },
        )
    }
    if (showLicensesDialog) {
        LicensesDialog(onDismiss = { showLicensesDialog = false })
    }
    if (showAgplDialog) {
        AgplDialog(
            context = context,
            onDismiss = { showAgplDialog = false },
        )
    }
    if (showHelpDialog) {
        SettingsHelpDialog(
            showAdvanced = showAdvanced,
            modeNote = modeNote,
            onDismiss = { showHelpDialog = false },
        )
    }
    if (showProfileDialog && seedCatalog != null && learningProfile != null) {
        LearningProfileDialog(
            catalog = seedCatalog,
            initial = learningProfile,
            onSave = { profile ->
                showProfileDialog = false
                onSaveLearningProfile(profile)
            },
            onDismiss = { showProfileDialog = false },
        )
    }
}

@Composable
private fun TeacherPicker(
    usingFreeTier: Boolean,
    usingProTier: Boolean,
    proState: ProUiState,
    onUseFree: () -> Unit,
    onUsePro: () -> Unit,
    onOpenAdvanced: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = "选择老师",
        style = MaterialTheme.typography.titleMedium,
        color = colors.onSurface,
    )
    Spacer(Modifier.height(12.dp))

    TeacherOption(
        name = "初级教师",
        description = "免费 · 日常学习够用",
        status = if (usingFreeTier) "使用中" else "免费",
        selected = usingFreeTier,
        tag = "settings_teacher_basic",
        onClick = { if (!usingFreeTier) onUseFree() },
    )
    Spacer(Modifier.height(10.dp))
    val advancedStatus = when {
        !proState.available -> "暂不可用"
        usingProTier && proState.active -> "使用中"
        proState.busy -> "读取中"
        // 只有状态已读取且确实未开通/已到期时才提示已失效，避免启动读取中误报。
        usingProTier && proState.loaded -> "已失效"
        usingProTier -> "使用中"
        proState.active -> "已开通"
        proState.signedIn && proState.loaded -> "未开通"
        else -> "内测中"
    }
    TeacherOption(
        name = "高级教师",
        description = "更强模型 · 适合难题与深度讲解",
        status = advancedStatus,
        selected = usingProTier,
        tag = "settings_teacher_advanced",
        onClick = {
            if (!usingProTier) {
                if (proState.active) onUsePro() else onOpenAdvanced()
            } else if (!proState.active) {
                // 已到期但仍指向高级教师：进入高级设置续期或切回。
                onOpenAdvanced()
            }
        },
    )

    Spacer(Modifier.height(8.dp))
    val current = when {
        usingProTier -> "高级教师"
        usingFreeTier -> "初级教师"
        else -> "自定义老师"
    }
    Text(
        text = "当前：$current",
        style = MaterialTheme.typography.labelMedium,
        color = colors.primary,
        modifier = Modifier.testTag("settings_current_teacher"),
    )

    Spacer(Modifier.height(14.dp))
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onOpenAdvanced)
            .testTag("settings_open_advanced"),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = LearnIcons.Sliders,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "高级设置",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "开通高级教师 · 查看用量 · 接入自己的模型",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = LearnIcons.ChevronRight,
                contentDescription = "进入高级设置",
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TeacherOption(
    name: String,
    description: String,
    status: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .testTag(tag),
        shape = shape,
        color = if (selected) colors.primaryContainer.copy(alpha = 0.65f) else colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.7f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = if (selected) colors.primary else colors.surfaceContainerHigh,
                        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                    ) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            LearnRadioButton(selected = selected, onClick = onClick)
        }
    }
}

@Composable
private fun PrivacyBullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(14.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ConnectionTestResultCard(state: ConnectionTestState) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    when (state) {
        is ConnectionTestState.Idle -> Unit
        is ConnectionTestState.Loading -> InfoBanner(
            text = "正在请求 {base}/models 测试连接…",
            icon = LearnIcons.Refresh,
            modifier = Modifier.testTag("settings_test_result"),
        )

        is ConnectionTestState.Success -> {
            val result = state.result
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("settings_test_result"),
                shape = RoundedCornerShape(14.dp),
                color = extended.correctContainer,
                contentColor = extended.onCorrectContainer,
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = LearnIcons.CheckCircle,
                            contentDescription = null,
                            tint = extended.correct,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "连接成功",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    if (result.modelCount > 0) {
                        Text(
                            text = "发现 ${result.modelCount} 个模型",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(2.dp))
                        val shown = result.modelNames.take(8).joinToString("、")
                        val more = if (result.modelCount > 8) " 等" else ""
                        Text(
                            text = "$shown$more",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        Text(
                            text = result.message.ifBlank { "连接成功，但服务未返回可识别的模型列表。" },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        is ConnectionTestState.Failure -> {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("settings_test_result"),
                shape = RoundedCornerShape(14.dp),
                color = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Icon(
                        imageVector = LearnIcons.Warning,
                        contentDescription = null,
                        tint = colors.onErrorContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (state.httpStatus != null) "连接失败（HTTP ${state.httpStatus}）" else "连接失败",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.message.ifBlank { "请检查 Base URL 与网络后重试。" },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LicensesDialog(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("开源许可与第三方声明", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "理阶（基于 LearnHarness 的非官方社区中文二创版）以 GNU AGPL-3.0 许可发布，是基于 Amos Blomqvist 的 LearnHarness（AGPL-3.0）的独立衍生作品。完整许可见「AGPL-3.0 全文」、仓库 LICENSE 文件，或 https://www.gnu.org/licenses/agpl-3.0.html。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                )
                LicenseItem(
                    name = "Markwon 4.6.2（core / inline-parser / ext-latex / ext-tables / linkify）",
                    license = "Apache License 2.0",
                    note = "Markdown 渲染与 GFM 表格、自动链接；LaTeX 扩展桥接 JLaTeXMath。",
                )
                LicenseItem(
                    name = "JLaTeXMath / ru.noties:jlatexmath-android 0.2.0",
                    license = "GPL-2.0（GNU General Public License v2）",
                    note = "LaTeX 公式排版与渲染。上游 JLaTeXMath 采用 GPLv2 with Classpath Exception；jlatexmath-android 的 POM 声明 GPL-2.0。该库作为独立组件随应用分发，其许可与源码获取方式见 docs/THIRD_PARTY_LICENSES.md。",
                )
                LicenseItem(
                    name = "CommonMark 0.13.0 及 GFM 扩展（表格、删除线）",
                    license = "BSD 2-Clause",
                    note = "Markwon 的 Markdown 解析依赖。",
                )
                LicenseItem(
                    name = "sherpa-onnx 2.0.4（本地语音运行时，含 ONNX Runtime）",
                    license = "Apache License 2.0（sherpa-onnx）；ONNX Runtime 为 MIT",
                    note = "本地离线语音识别的原生库（仅随 AAR 打包，不内置语音模型）；ONNX Runtime 随 sherpa-onnx 的 AAR 分发。",
                )
                LicenseItem(
                    name = "SenseVoiceSmall 模型（可选下载，不随 APK 分发）",
                    license = "FunASR Model Open Source License Agreement v1.1",
                    note = "来自 FunAudioLLM / SenseVoice 的语音识别模型（sherpa-onnx 转换版）；保留模型名称与来源，仅保存在本机应用私有目录，按需下载。",
                )
                LicenseItem(
                    name = "OkHttp 4.12.0 / Okio",
                    license = "Apache License 2.0",
                    note = "HTTP 与 SSE 流式请求、测试连接。",
                )
                LicenseItem(
                    name = "Kotlin、kotlinx.coroutines、kotlinx.serialization",
                    license = "Apache License 2.0",
                    note = "语言运行时、协程与 JSON 序列化。",
                )
                LicenseItem(
                    name = "AndroidX：Core、Activity、Lifecycle、Compose、Material 3、SplashScreen",
                    license = "Apache License 2.0",
                    note = "界面、主题、生命周期与启动页。",
                )
                LicenseItem(
                    name = "仅用于测试、不随 APK 分发",
                    license = "JUnit 4（EPL-1.0）、Robolectric（MIT）、MockWebServer（Apache-2.0）、AndroidX Test（Apache-2.0）、kotlinx-coroutines-test（Apache-2.0）",
                    note = "JVM 单元测试与 Robolectric 界面测试。",
                )
                Text(
                    text = "完整第三方许可说明见仓库 docs/THIRD_PARTY_LICENSES.md；各组件版权归其各自作者所有。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

@Composable
private fun LicenseItem(name: String, license: String, note: String) {
    val colors = MaterialTheme.colorScheme
    Column {
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = license,
            style = MaterialTheme.typography.labelMedium,
            color = colors.primary,
        )
        Text(
            text = note,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun AgplDialog(context: android.content.Context, onDismiss: () -> Unit) {
    val licenseText = remember {
        runCatching {
            context.resources.openRawResource(R.raw.agpl_3_0)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
        }.getOrDefault("无法加载许可全文，请查看仓库中的 LICENSE 文件。")
    }
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("GNU AGPL-3.0 许可全文", style = MaterialTheme.typography.titleLarge) },
        text = {
            SelectionContainer {
                Text(
                    text = licenseText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 20.sp,
                    ),
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

/**
 * 顶栏「更多 → 说明」：原先常驻在表单里的解释性小字集中到这里，
 * 保留当前老师模式、连接与存储边界；正文 15sp，不再把说明铺在主界面。
 */
@Composable
private fun SettingsHelpDialog(
    showAdvanced: Boolean,
    modeNote: String,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val notes = if (showAdvanced) {
        listOf(
            modeNote,
            "服务预设：选择预设会自动填入 Base URL 与常用模型，模型名仍可手动修改。",
            "Base URL：兼容 OpenAI 接口，无需填写 /chat/completions；本地或局域网服务可用 http://。",
            "模型名称：可手动输入，也可点击下方建议快速填入。",
            "API Key：仅保存在本机应用私有存储，不写入日志，也不会随备份上传。",
            "测试连接：使用当前填写的 Base URL 与 API Key 请求 {base}/models，不会保存或记录 Key。",
        )
    } else {
        listOf(
            "日常学习用初级教师就够了；遇到难题或想学得更深，可以选高级教师。",
            "高级设置里可开通高级教师、查看用量或接入自己的模型；普通使用无需打开。",
        )
    }
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("settings_help_dialog"),
        title = { Text("说明", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                notes.forEach { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}
