package com.mychen.learnharness.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.BaseUrl
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.SettingsValidator
import com.mychen.learnharness.ui.ConnectionTestState
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.theme.LocalLearnColors

private const val UPSTREAM_URL = "https://github.com/amosblomqvist/learnharness"

/**
 * 设置页：模型服务预设 / Base URL / 模型 / API Key / 测试连接 / 保存校验；
 * 关于（版本、非官方声明、上游致谢、AGPL-3.0、第三方许可、隐私说明）；清空本地数据（二次确认）。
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
    var baseUrlError by rememberSaveable { mutableStateOf("") }
    var modelError by rememberSaveable { mutableStateOf("") }
    var apiKeyError by rememberSaveable { mutableStateOf("") }
    var presetMenuOpen by remember { mutableStateOf(false) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var showLicensesDialog by rememberSaveable { mutableStateOf(false) }
    var showAgplDialog by rememberSaveable { mutableStateOf(false) }

    val provider = ProviderPreset.fromName(providerName)
    val appliedKey = buildString {
        append(settings.provider.name).append('|').append(settings.baseUrl).append('|')
            .append(settings.model).append('|').append(settings.apiKey)
    }
    var appliedKeyState by rememberSaveable { mutableStateOf(appliedKey) }

    // 外部设置变更（保存后规范化、清空数据）时同步草稿；仅切换 tab 返回不会覆盖未保存的编辑。
    LaunchedEffect(settings) {
        val key = buildString {
            append(settings.provider.name).append('|').append(settings.baseUrl).append('|')
                .append(settings.model).append('|').append(settings.apiKey)
        }
        if (key != appliedKeyState) {
            providerName = settings.provider.name
            baseUrl = settings.baseUrl
            model = settings.model
            apiKey = settings.apiKey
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
        val draft = ModelSettings(provider = provider, baseUrl = baseUrl, model = model, apiKey = apiKey)
        if (onSave(draft)) {
            val normalized = draft.normalized()
            baseUrl = normalized.baseUrl
            model = normalized.model
            apiKey = normalized.apiKey
            baseUrlError = ""
            modelError = ""
            apiKeyError = ""
            showKey = false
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
            title = {
                Column {
                    Text("设置", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = "模型服务与本地数据",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 30.dp),
        ) {
            // ---------------- 模型服务 ----------------
            Text(
                text = "模型服务",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "所有请求从本机直接发送到你配置的模型服务（需兼容 OpenAI 接口），不经过任何中间服务器。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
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
                            text = provider.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "选择模型服务预设",
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
                DropdownMenu(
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
            Text(
                text = "选择预设会自动填入 Base URL 与常用模型，模型名仍可手动修改。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )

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
                supportingText = {
                    Text(
                        baseUrlError.ifEmpty {
                            "兼容 OpenAI 接口，无需填写 /chat/completions；本地/局域网服务可用 http://"
                        },
                    )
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
                supportingText = {
                    Text(modelError.ifEmpty { "模型名可手动输入；可点击下方建议快速填入" })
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
                    Text(if (provider.isCustom) "本地免鉴权服务可留空" else "粘贴你的 API Key")
                },
                isError = apiKeyError.isNotEmpty(),
                supportingText = {
                    Text(apiKeyError.ifEmpty { "仅保存在本机应用私有存储，不写入日志，也不会随备份上传" })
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

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { testConnection() },
                    enabled = connectionTest !is ConnectionTestState.Loading,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_test"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (connectionTest is ConnectionTestState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("测试中…")
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("测试连接")
                    }
                }
                Button(
                    onClick = { validateAndSave() },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_save"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("保存设置")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "「测试连接」使用当前填写的 Base URL 与 API Key 请求 {base}/models，不会保存或记录 Key。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Spacer(Modifier.height(10.dp))
            ConnectionTestResultCard(state = connectionTest)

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
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "轻学 LearnHarness",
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
                        text = "非官方社区安卓版：基于 Amos Blomqvist 的 LearnHarness 教学理念，与上游项目没有官方关联，也未获得其背书。",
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
                        text = "本应用以 GNU AGPL-3.0 许可发布；第三方组件及其许可见下方声明。",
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
                shape = RoundedCornerShape(18.dp),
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
                    PrivacyBullet("API Key 仅保存在本机应用私有存储（SharedPreferences，未额外加密），不参与系统备份，也不会发送给除你配置的模型服务之外的任何一方。")
                    PrivacyBullet("应用只与你配置的模型服务地址通信。没有账号、云同步、遥测、广告、自动更新或自建中转服务器。")
                    PrivacyBullet("会话与知识要点只保存在本机应用私有目录；卸载应用或在下方「清空本地数据」会删除全部会话、要点、设置与 API Key。")
                    PrivacyBullet("为支持本地/局域网模型服务，自定义 Base URL 允许 http://。使用 http 时 API Key 与对话内容会以明文经过网络，请仅在可信网络中使用，并优先选择 https。")
                    PrivacyBullet("应用仅申请网络权限（INTERNET），不含麦克风、存储、相册、位置等权限，也没有应用内语音或文件上传功能；如需语音输入，可使用系统键盘自带的语音输入。")
                    PrivacyBullet("对话内容会发送给你配置的模型服务商，其数据处理方式受该服务商的隐私政策约束。")
                }
            }

            Spacer(Modifier.height(20.dp))
            OutlinedButton(
                onClick = { showClearDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_clear"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f)),
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("清空本地数据")
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "将删除本机保存的全部会话、知识要点、设置与 API Key，且无法恢复。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }

    if (showClearDialog) {
        ConfirmDialog(
            title = "清空本地数据？",
            text = "将删除本机保存的全部会话、知识要点、设置与 API Key，且无法恢复。",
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
            icon = Icons.Default.Refresh,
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
                            imageVector = Icons.Default.CheckCircle,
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
                        imageVector = Icons.Default.Warning,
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("开源许可与第三方声明") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "轻学 LearnHarness 以 GNU AGPL-3.0 许可发布。完整许可见「AGPL-3.0 全文」、仓库 LICENSE 文件，或 https://www.gnu.org/licenses/agpl-3.0.html。",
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("GNU AGPL-3.0 许可全文") },
        text = {
            SelectionContainer {
                Text(
                    text = licenseText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 18.sp,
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
