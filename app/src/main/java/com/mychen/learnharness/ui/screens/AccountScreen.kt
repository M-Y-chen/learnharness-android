package com.mychen.learnharness.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.account.AccountUiState
import com.mychen.learnharness.account.CloudConversation
import com.mychen.learnharness.account.PendingKind
import com.mychen.learnharness.account.SyncPhase
import com.mychen.learnharness.account.SyncUiState
import com.mychen.learnharness.account.VaultStatus
import com.mychen.learnharness.account.VaultUiState
import com.mychen.learnharness.domain.TimeFormat
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.theme.LocalLearnColors

private enum class AuthMode { LOGIN, REGISTER }

private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

/**
 * 账号与同步（全屏子页；从设置「账号与同步」与首页品牌旁入口打开）。
 *
 * 覆盖：未配置 Supabase 的降级提示；登录/注册表单与校验；忘记密码指引；
 * 登录后的资料/昵称、同步状态与「立即同步」、云端会话入口（只读列表/详情）、
 * 同步口令与 API Key 保险库三态（未设置/已锁定/已解锁 + 重设）、退出登录与账号隔离说明。
 * 待确认（首次合并本机数据 / 切换账号）以不可静默通过的确认框呈现。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    account: AccountUiState,
    sync: SyncUiState,
    vault: VaultUiState,
    cloudConversations: List<CloudConversation>,
    onBack: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String, displayName: String) -> Unit,
    onConfirmPending: () -> Unit,
    onCancelPending: () -> Unit,
    onLogout: () -> Unit,
    onSyncNow: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onSetPassphrase: (String) -> Unit,
    onUnlockVault: (String) -> Unit,
    onLockVault: () -> Unit,
    onResetPassphrase: (String) -> Unit,
    onDismissMessages: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    BackHandler(onBack = onBack)

    var showCloud by rememberSaveable { mutableStateOf(false) }
    var openCloudId by rememberSaveable { mutableStateOf<String?>(null) }

    // 会话过期/退出后自动离开云端会话子页（避免看到空列表或旧账号缓存）。
    LaunchedEffect(account.signedIn, account.pending) {
        if (!account.signedIn) {
            showCloud = false
            openCloudId = null
        }
    }

    if (showCloud) {
        val opened = openCloudId?.let { id -> cloudConversations.firstOrNull { it.id == id } }
        if (opened != null) {
            CloudConversationDetailScreen(
                conversation = opened,
                onBack = { openCloudId = null },
                modifier = modifier,
            )
        } else {
            CloudConversationsScreen(
                conversations = cloudConversations,
                syncing = sync.phase == SyncPhase.SYNCING,
                onBack = { showCloud = false },
                onRefresh = onSyncNow,
                onOpen = { openCloudId = it },
                modifier = modifier,
            )
        }
        return
    }

    var authModeName by rememberSaveable { mutableStateOf(AuthMode.LOGIN.name) }
    val authMode = AuthMode.valueOf(authModeName)
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var localError by rememberSaveable { mutableStateOf("") }
    var showForgotDialog by rememberSaveable { mutableStateOf(false) }

    var editingName by rememberSaveable { mutableStateOf(false) }
    var nameDraft by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf("") }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var resetMode by rememberSaveable { mutableStateOf(false) }

    var newPassphrase by rememberSaveable { mutableStateOf("") }
    var confirmPassphrase by rememberSaveable { mutableStateOf("") }
    var showNewPassphrase by rememberSaveable { mutableStateOf(false) }
    var unlockPassphrase by rememberSaveable { mutableStateOf("") }
    var showUnlockPassphrase by rememberSaveable { mutableStateOf(false) }
    var vaultLocalError by rememberSaveable { mutableStateOf("") }

    // 成功后清空口令/密码字段（不在内存/状态中长期保留）。
    LaunchedEffect(account.signedIn) {
        if (account.signedIn) {
            password = ""
            localError = ""
        } else {
            newPassphrase = ""
            confirmPassphrase = ""
            unlockPassphrase = ""
            vaultLocalError = ""
            resetMode = false
            editingName = false
            nameError = ""
        }
    }
    LaunchedEffect(vault.status) {
        if (vault.status == VaultStatus.UNLOCKED) {
            newPassphrase = ""
            confirmPassphrase = ""
            unlockPassphrase = ""
            vaultLocalError = ""
            resetMode = false
        }
        if (vault.status == VaultStatus.NONE) {
            unlockPassphrase = ""
            resetMode = false
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("账号与同步", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = "可选 · 不登录也能在本地使用全部功能",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("account_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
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
                .padding(top = 6.dp, bottom = 32.dp),
        ) {
            if (!account.configured) {
                InfoBanner(
                    text = "账号服务未配置（构建时未提供 SUPABASE_URL / SUPABASE_ANON_KEY）。本地学习、语音与设置不受影响。",
                    modifier = Modifier.testTag("account_unconfigured"),
                    icon = Icons.Default.Warning,
                    containerColor = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                )
                Spacer(Modifier.height(12.dp))
                InfoBanner(
                    text = "账号与云同步需要发布者或你自建的 Supabase 项目（Project URL + anon/publishable key），并在项目中执行 supabase/schema.sql。应用绝不使用 service_role 或数据库密码。",
                )
                Spacer(Modifier.height(18.dp))
                AccountPrivacyCard()
                return@Column
            }

            if (account.pending != null) {
                PendingWaitingPanel(
                    account = account,
                    onConfirmPending = onConfirmPending,
                    onCancelPending = onCancelPending,
                )
                ModalPendingDialog(
                    account = account,
                    onConfirmPending = onConfirmPending,
                    onCancelPending = onCancelPending,
                )
                return@Column
            }

            if (account.signedIn) {
                SignedInContent(
                    account = account,
                    sync = sync,
                    vault = vault,
                    cloudCount = cloudConversations.size,
                    newPassphrase = newPassphrase,
                    onNewPassphraseChange = {
                        newPassphrase = it
                        vaultLocalError = ""
                        onDismissMessages()
                    },
                    confirmPassphrase = confirmPassphrase,
                    onConfirmPassphraseChange = {
                        confirmPassphrase = it
                        vaultLocalError = ""
                    },
                    showNewPassphrase = showNewPassphrase,
                    onToggleNewPassphrase = { showNewPassphrase = !showNewPassphrase },
                    unlockPassphrase = unlockPassphrase,
                    onUnlockPassphraseChange = {
                        unlockPassphrase = it
                        vaultLocalError = ""
                        onDismissMessages()
                    },
                    showUnlockPassphrase = showUnlockPassphrase,
                    onToggleUnlockPassphrase = { showUnlockPassphrase = !showUnlockPassphrase },
                    vaultLocalError = vaultLocalError,
                    editingName = editingName,
                    nameDraft = nameDraft,
                    nameError = nameError,
                    onNameDraftChange = {
                        nameDraft = it
                        nameError = ""
                    },
                    onSaveName = {
                        val trimmed = nameDraft.trim()
                        if (trimmed.isEmpty() || trimmed.length > 30) {
                            nameError = "昵称需为 1–30 个字符"
                        } else {
                            editingName = false
                            nameError = ""
                            onUpdateDisplayName(trimmed)
                        }
                    },
                    onCancelEditName = {
                        editingName = false
                        nameError = ""
                    },
                    onEditName = {
                        nameDraft = account.displayName
                        nameError = ""
                        editingName = true
                    },
                    onSyncNow = onSyncNow,
                    onOpenCloud = { showCloud = true },
                    onLockVault = onLockVault,
                    resetMode = resetMode,
                    onOpenResetVault = {
                        vaultLocalError = ""
                        newPassphrase = ""
                        confirmPassphrase = ""
                        resetMode = true
                    },
                    onCancelResetVault = {
                        resetMode = false
                        newPassphrase = ""
                        confirmPassphrase = ""
                        vaultLocalError = ""
                    },
                    onConfirmResetVault = {
                        val error = validatePassphrase(newPassphrase, confirmPassphrase)
                        if (error != null) {
                            vaultLocalError = error
                        } else {
                            vaultLocalError = ""
                            onResetPassphrase(newPassphrase)
                            resetMode = false
                        }
                    },
                    onSetPassphrase = {
                        val error = validatePassphrase(newPassphrase, confirmPassphrase)
                        if (error != null) {
                            vaultLocalError = error
                        } else {
                            vaultLocalError = ""
                            onSetPassphrase(newPassphrase)
                        }
                    },
                    onUnlockVault = {
                        if (unlockPassphrase.isEmpty()) {
                            vaultLocalError = "请输入同步口令。"
                        } else {
                            vaultLocalError = ""
                            onUnlockVault(unlockPassphrase)
                        }
                    },
                    onLogout = { showLogoutDialog = true },
                )
            } else {
                SignedOutContent(
                    account = account,
                    authMode = authMode,
                    email = email,
                    onEmailChange = {
                        email = it
                        localError = ""
                        onDismissMessages()
                    },
                    password = password,
                    onPasswordChange = {
                        password = it
                        localError = ""
                        onDismissMessages()
                    },
                    showPassword = showPassword,
                    onToggleShowPassword = { showPassword = !showPassword },
                    displayName = displayName,
                    onDisplayNameChange = {
                        displayName = it
                        localError = ""
                        onDismissMessages()
                    },
                    localError = localError,
                    onSwitchMode = { target ->
                        authModeName = target.name
                        localError = ""
                        onDismissMessages()
                    },
                    onSubmit = {
                        localError = ""
                        val trimmedEmail = email.trim()
                        val trimmedName = displayName.trim()
                        val error = when {
                            !EMAIL_REGEX.matches(trimmedEmail) -> "请输入正确的邮箱地址"
                            authMode == AuthMode.LOGIN && password.isEmpty() -> "请输入密码"
                            authMode == AuthMode.REGISTER && password.length < 6 -> "密码至少 6 位"
                            authMode == AuthMode.REGISTER && trimmedName.isEmpty() -> "请输入昵称（1–30 个字符）"
                            authMode == AuthMode.REGISTER && trimmedName.length > 30 -> "昵称最多 30 个字符"
                            else -> null
                        }
                        if (error != null) {
                            localError = error
                        } else if (authMode == AuthMode.LOGIN) {
                            onSignIn(trimmedEmail, password)
                        } else {
                            onSignUp(trimmedEmail, password, trimmedName)
                        }
                    },
                    onForgotPassword = { showForgotDialog = true },
                )
            }

            Spacer(Modifier.height(18.dp))
            AccountPrivacyCard()
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("忘记密码？") },
            text = {
                Text(
                    "本期不提供短信或自助找回密码。请联系项目管理员在 Supabase 控制台 → Authentication → Users 中重置密码（或按部署文档由管理员操作）；本地学习数据不受影响，重置后可重新登录。",
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }, modifier = Modifier.testTag("account_forgot_close")) {
                    Text("知道了")
                }
            },
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("退出登录？") },
            text = {
                Text(
                    "本机的会话、知识要点、设置与 API Key 会保留，云端数据不变。退出后会清除本机登录状态与保险库解锁缓存，重新登录需再次输入同步口令。",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    modifier = Modifier.testTag("account_logout_confirm"),
                ) {
                    Text("退出登录", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("取消") }
            },
        )
    }

}

// ---------------------------------------------------------------------------
// 未配置 / 未登录
// ---------------------------------------------------------------------------

@Composable
private fun SignedOutContent(
    account: AccountUiState,
    authMode: AuthMode,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onToggleShowPassword: () -> Unit,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    localError: String,
    onSwitchMode: (AuthMode) -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    InfoBanner(
        text = "登录是可选的：不登录时所有功能照常在本机使用。登录后可把会话、知识要点与设置同步到你的云端账号（由你/发布者自建的 Supabase 项目），并在「云端会话」查看电脑端的只读会话。",
    )
    if (account.sessionExpired) {
        Spacer(Modifier.height(10.dp))
        InfoBanner(
            text = "登录已过期，请重新登录；本机数据与待同步内容均已保留。",
            icon = Icons.Default.Warning,
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
            modifier = Modifier.testTag("account_expired"),
        )
    }
    account.error?.let { message ->
        Spacer(Modifier.height(10.dp))
        InfoBanner(
            text = message,
            icon = Icons.Default.Warning,
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
            modifier = Modifier.testTag("account_error"),
        )
    }
    account.notice?.let { message ->
        Spacer(Modifier.height(10.dp))
        InfoBanner(text = message, modifier = Modifier.testTag("account_notice"))
    }
    Spacer(Modifier.height(16.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuthModeButton(
                    label = "登录",
                    selected = authMode == AuthMode.LOGIN,
                    onClick = { onSwitchMode(AuthMode.LOGIN) },
                    modifier = Modifier.weight(1f).testTag("account_tab_login"),
                )
                AuthModeButton(
                    label = "注册",
                    selected = authMode == AuthMode.REGISTER,
                    onClick = { onSwitchMode(AuthMode.REGISTER) },
                    modifier = Modifier.weight(1f).testTag("account_tab_register"),
                )
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                modifier = Modifier.fillMaxWidth().testTag("account_email"),
                label = { Text("邮箱") },
                placeholder = { Text("name@example.com") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth().testTag("account_password"),
                label = { Text("密码") },
                supportingText = {
                    Text(if (authMode == AuthMode.REGISTER) "至少 6 位；由 Supabase Auth 处理，不保存在本机" else "登录密码仅发送给 Supabase Auth，不保存在本机")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(
                        onClick = onToggleShowPassword,
                        modifier = Modifier.testTag("account_toggle_password"),
                    ) {
                        Text(if (showPassword) "隐藏" else "显示")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (authMode == AuthMode.REGISTER) ImeAction.Next else ImeAction.Done,
                ),
            )
            if (authMode == AuthMode.REGISTER) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = onDisplayNameChange,
                    modifier = Modifier.fillMaxWidth().testTag("account_display_name"),
                    label = { Text("昵称") },
                    placeholder = { Text("1–30 个字符") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "注册时昵称会写入 profiles.display_name；若项目仍开启 Confirm email，需要管理员在 Supabase 关闭后才能直接登录。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (localError.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                InfoBanner(
                    text = localError,
                    icon = Icons.Default.Warning,
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    modifier = Modifier.testTag("account_form_error"),
                )
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSubmit,
                enabled = !account.busy,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("account_submit"),
                shape = RoundedCornerShape(14.dp),
            ) {
                if (account.busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (authMode == AuthMode.LOGIN) "登录中…" else "注册中…")
                } else {
                    Text(if (authMode == AuthMode.LOGIN) "登录" else "注册并登录")
                }
            }
            if (authMode == AuthMode.LOGIN) {
                TextButton(
                    onClick = onForgotPassword,
                    modifier = Modifier.testTag("account_forgot"),
                ) {
                    Text("忘记密码？")
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Text(
        text = "登录即表示你同意使用所选 Supabase 项目处理邮箱、昵称与同步数据。登录密码只发送给 Supabase Auth；同步口令与明文 API Key 不会上传。",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
    )
}

@Composable
private fun AuthModeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primary else colors.surfaceContainerHigh,
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 登录后的资料 / 同步 / 口令 / 退出
// ---------------------------------------------------------------------------

@Composable
private fun SignedInContent(
    account: AccountUiState,
    sync: SyncUiState,
    vault: VaultUiState,
    cloudCount: Int,
    newPassphrase: String,
    onNewPassphraseChange: (String) -> Unit,
    confirmPassphrase: String,
    onConfirmPassphraseChange: (String) -> Unit,
    showNewPassphrase: Boolean,
    onToggleNewPassphrase: () -> Unit,
    unlockPassphrase: String,
    onUnlockPassphraseChange: (String) -> Unit,
    showUnlockPassphrase: Boolean,
    onToggleUnlockPassphrase: () -> Unit,
    vaultLocalError: String,
    editingName: Boolean,
    nameDraft: String,
    nameError: String,
    onNameDraftChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onCancelEditName: () -> Unit,
    onEditName: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenCloud: () -> Unit,
    onLockVault: () -> Unit,
    resetMode: Boolean,
    onOpenResetVault: () -> Unit,
    onCancelResetVault: () -> Unit,
    onConfirmResetVault: () -> Unit,
    onSetPassphrase: () -> Unit,
    onUnlockVault: () -> Unit,
    onLogout: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current

    account.error?.let { message ->
        InfoBanner(
            text = message,
            icon = Icons.Default.Warning,
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
            modifier = Modifier.testTag("account_error"),
        )
        Spacer(Modifier.height(10.dp))
    }
    account.notice?.let { message ->
        InfoBanner(text = message, modifier = Modifier.testTag("account_notice"))
        Spacer(Modifier.height(10.dp))
    }

    // 资料卡
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(extended.brandGradient)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (account.displayName.trim().firstOrNull() ?: '轻').toString(),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.displayName.ifBlank { "已登录" },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("account_display_name_text"),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = account.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    onClick = onEditName,
                    modifier = Modifier.testTag("account_edit_name"),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("编辑昵称")
                }
            }
            if (editingName) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = onNameDraftChange,
                    label = { Text("昵称") },
                    singleLine = true,
                    isError = nameError.isNotEmpty(),
                    supportingText = { Text(nameError.ifEmpty { "1–30 个字符；仅同步到你的 profiles" }) },
                    modifier = Modifier.fillMaxWidth().testTag("account_name_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onCancelEditName,
                        modifier = Modifier.testTag("account_name_cancel"),
                    ) { Text("取消") }
                    Button(
                        onClick = onSaveName,
                        enabled = !account.busy,
                        modifier = Modifier.testTag("account_name_save"),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("保存昵称") }
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    // 同步卡
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "云同步",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                SyncStatusLine(sync = sync)
            }
            sync.error?.let { message ->
                Spacer(Modifier.height(8.dp))
                InfoBanner(
                    text = message,
                    icon = Icons.Default.Warning,
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    modifier = Modifier.testTag("sync_error"),
                )
            }
            val lastSynced = sync.lastSyncedAt
            if (lastSynced != null && lastSynced > 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "上次成功同步：${TimeFormat.formatUpdatedAt(lastSynced)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("sync_last_time"),
                )
            }
            sync.summary?.let { summary ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "本次：上传 ${summary.pushed} 条 · 采用远端 ${summary.pulled} 条 · 删除 ${summary.deleted} 条 · 云端会话 ${summary.cloudConversations} 条",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("sync_summary"),
                )
                if (summary.hasWarnings) {
                    Spacer(Modifier.height(6.dp))
                    InfoBanner(
                        text = "部分记录未处理（不会覆盖本地，下轮会重试）：\n" +
                            summary.recordErrors.distinct().take(4).joinToString("\n"),
                        icon = Icons.Default.Warning,
                        containerColor = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                        modifier = Modifier.testTag("sync_warnings"),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onSyncNow,
                    enabled = sync.phase != SyncPhase.SYNCING && !account.busy,
                    modifier = Modifier.weight(1f).height(46.dp).testTag("account_sync_now"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (sync.phase == SyncPhase.SYNCING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("同步中…")
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("立即同步")
                    }
                }
                OutlinedButton(
                    onClick = onOpenCloud,
                    modifier = Modifier.weight(1f).height(46.dp).testTag("account_cloud_entry"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("云端会话（$cloudCount）")
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "自动同步：登录后、本地会话/要点/设置变化后（约 1.5 秒去抖）与手动点击。云端会话为只读，不会改动本机会话。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }

    Spacer(Modifier.height(14.dp))

    // 同步口令与保险库
    SyncVaultCard(
        vault = vault,
        newPassphrase = newPassphrase,
        onNewPassphraseChange = onNewPassphraseChange,
        confirmPassphrase = confirmPassphrase,
        onConfirmPassphraseChange = onConfirmPassphraseChange,
        showNewPassphrase = showNewPassphrase,
        onToggleNewPassphrase = onToggleNewPassphrase,
        unlockPassphrase = unlockPassphrase,
        onUnlockPassphraseChange = onUnlockPassphraseChange,
        showUnlockPassphrase = showUnlockPassphrase,
        onToggleUnlockPassphrase = onToggleUnlockPassphrase,
        localError = vaultLocalError,
        resetMode = resetMode,
        onOpenResetVault = onOpenResetVault,
        onCancelResetVault = onCancelResetVault,
        onConfirmResetVault = onConfirmResetVault,
        onSetPassphrase = onSetPassphrase,
        onUnlockVault = onUnlockVault,
        onLockVault = onLockVault,
    )

    Spacer(Modifier.height(16.dp))
    OutlinedButton(
        onClick = onLogout,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("account_logout"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
        border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f)),
    ) {
        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("退出登录")
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = "退出登录保留本机数据与账号绑定；如需切换到其他账号，请先退出再登录其他邮箱，届时会要求确认清理本机旧账号数据。",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
    )
}

@Composable
private fun SyncStatusLine(sync: SyncUiState) {
    val colors = MaterialTheme.colorScheme
    when (sync.phase) {
        SyncPhase.SYNCING -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = colors.primary)
            Spacer(Modifier.width(6.dp))
            Text("同步中…", style = MaterialTheme.typography.labelMedium, color = colors.primary)
        }

        SyncPhase.SUCCESS -> Text(
            text = "已同步",
            style = MaterialTheme.typography.labelMedium,
            color = colors.primary,
            modifier = Modifier.testTag("sync_phase"),
        )

        SyncPhase.FAILED -> Text(
            text = "同步失败",
            style = MaterialTheme.typography.labelMedium,
            color = colors.error,
            modifier = Modifier.testTag("sync_phase"),
        )

        SyncPhase.IDLE -> Text(
            text = "尚未同步",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.testTag("sync_phase"),
        )
    }
}

@Composable
private fun SyncVaultCard(
    vault: VaultUiState,
    newPassphrase: String,
    onNewPassphraseChange: (String) -> Unit,
    confirmPassphrase: String,
    onConfirmPassphraseChange: (String) -> Unit,
    showNewPassphrase: Boolean,
    onToggleNewPassphrase: () -> Unit,
    unlockPassphrase: String,
    onUnlockPassphraseChange: (String) -> Unit,
    showUnlockPassphrase: Boolean,
    onToggleUnlockPassphrase: () -> Unit,
    localError: String,
    resetMode: Boolean,
    onOpenResetVault: () -> Unit,
    onCancelResetVault: () -> Unit,
    onConfirmResetVault: () -> Unit,
    onSetPassphrase: () -> Unit,
    onUnlockVault: () -> Unit,
    onLockVault: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "同步口令与 API Key 保险库",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "API Key 只在本机用同步口令加密后上传（AES-256-GCM）；云端只保存密文，口令与明文 Key 不会上传，也不会写日志。遗忘口令只能重设（旧密文不可恢复，仅影响 API Key，不影响其他数据）。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))

            if (vault.error != null) {
                InfoBanner(
                    text = vault.error,
                    icon = Icons.Default.Warning,
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    modifier = Modifier.testTag("vault_error"),
                )
                Spacer(Modifier.height(8.dp))
            }
            if (vault.notice != null) {
                InfoBanner(
                    text = vault.notice,
                    modifier = Modifier.testTag("vault_notice"),
                )
                Spacer(Modifier.height(6.dp))
            }

            if (resetMode) {
                ResetVaultSection(
                    changingPassphrase = vault.status == VaultStatus.UNLOCKED,
                    newPassphrase = newPassphrase,
                    onNewPassphraseChange = onNewPassphraseChange,
                    confirmPassphrase = confirmPassphrase,
                    onConfirmPassphraseChange = onConfirmPassphraseChange,
                    showPassphrase = showNewPassphrase,
                    onToggleShow = onToggleNewPassphrase,
                    localError = localError,
                    busy = vault.busy,
                    onCancel = onCancelResetVault,
                    onConfirm = onConfirmResetVault,
                )
                return@Column
            }

            when (vault.status) {
                VaultStatus.UNSUPPORTED -> {
                    InfoBanner(
                        text = "云端保险库的版本/算法不受支持。应用不会覆盖云端内容，请升级应用后再试；本机 API Key 与其他数据的同步不受影响。",
                        icon = Icons.Default.Warning,
                        containerColor = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                        modifier = Modifier.testTag("vault_unsupported"),
                    )
                }

                VaultStatus.NONE -> {
                    Text(
                        text = "尚未设置同步口令。设置后，本机当前已有的 API Key 会加密同步；之后每次「保存设置」也会自动合并进云端保险库。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    PassphraseField(
                        value = newPassphrase,
                        onValueChange = onNewPassphraseChange,
                        label = "同步口令（至少 8 位）",
                        visible = showNewPassphrase,
                        onToggleVisible = onToggleNewPassphrase,
                        tag = "vault_new_passphrase",
                        toggleTag = "vault_toggle_new",
                    )
                    Spacer(Modifier.height(8.dp))
                    PassphraseField(
                        value = confirmPassphrase,
                        onValueChange = onConfirmPassphraseChange,
                        label = "再次输入同步口令",
                        visible = showNewPassphrase,
                        onToggleVisible = null,
                        tag = "vault_confirm_passphrase",
                        toggleTag = null,
                    )
                    if (confirmPassphrase.isNotEmpty() && confirmPassphrase != newPassphrase) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "两次输入的同步口令不一致",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.testTag("vault_mismatch"),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onSetPassphrase,
                        enabled = !vault.busy && newPassphrase.length >= 8 && newPassphrase == confirmPassphrase,
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("vault_set"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (vault.busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colors.onPrimary,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("处理中…")
                        } else {
                            Text("设置同步口令")
                        }
                    }
                    if (localError.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = localError,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.testTag("vault_local_error"),
                        )
                    }
                }

                VaultStatus.LOCKED -> {
                    Text(
                        text = if (vault.remotePassphraseChanged) {
                            "云端同步口令已更改（与本机缓存不一致）。请输入新的同步口令解锁；应用不会用旧缓存覆盖云端。"
                        } else {
                            "云端已有加密的 API Key 保险库，需要输入同步口令解锁后才能恢复或更新本机缺失的 Key。未解锁时其他数据照常同步，仅 API Key 暂停。"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (vault.remotePassphraseChanged) colors.error else colors.onSurfaceVariant,
                        modifier = Modifier.testTag("vault_locked_hint"),
                    )
                    Spacer(Modifier.height(10.dp))
                    PassphraseField(
                        value = unlockPassphrase,
                        onValueChange = onUnlockPassphraseChange,
                        label = "同步口令",
                        visible = showUnlockPassphrase,
                        onToggleVisible = onToggleUnlockPassphrase,
                        tag = "vault_passphrase",
                        toggleTag = "vault_toggle_passphrase",
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onUnlockVault,
                        enabled = !vault.busy && unlockPassphrase.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("vault_unlock"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (vault.busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colors.onPrimary,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("解锁中…")
                        } else {
                            Text("解锁")
                        }
                    }
                    if (localError.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = localError,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.testTag("vault_local_error"),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = onOpenResetVault,
                        enabled = !vault.busy,
                        modifier = Modifier.testTag("vault_open_reset"),
                    ) {
                        Text("重设口令（忘记口令）", color = colors.error)
                    }
                    Text(
                        text = "重设后用本机当前 Key 重新加密并替换云端保险库；旧密文不可恢复。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                VaultStatus.UNLOCKED -> {
                    Text(
                        text = "已解锁：云端保险库中有 ${vault.keyCount} 个 API Key。本机缺失的当前服务商 Key 与独立 DeepSeek 语音 Key 会在解锁时恢复；本机非空 Key 优先，并会合并写回云端。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                        modifier = Modifier.testTag("vault_unlocked_hint"),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenResetVault,
                            enabled = !vault.busy,
                            modifier = Modifier.weight(1f).height(46.dp).testTag("vault_open_reset"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("修改口令")
                        }
                        Button(
                            onClick = onLockVault,
                            enabled = !vault.busy,
                            modifier = Modifier.weight(1f).height(46.dp).testTag("vault_lock"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("锁定")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "锁定会清除本机派生密钥缓存；再次保存 Key 或同步前需重新输入同步口令。修改口令会生成新 salt 与新 IV，其他设备需输入新口令解锁。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PassphraseField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: (() -> Unit)?,
    tag: String,
    toggleTag: String?,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = if (onToggleVisible != null && toggleTag != null) {
            {
                TextButton(
                    onClick = onToggleVisible,
                    modifier = Modifier.testTag(toggleTag),
                ) {
                    Text(if (visible) "隐藏" else "显示")
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
    )
}

// ---------------------------------------------------------------------------
// 待确认
// ---------------------------------------------------------------------------

/**
 * 修改/重设同步口令的内联确认区（展开在保险库卡片内；不覆盖云端未知版本；旧密文不可恢复需明确确认）。
 */
@Composable
private fun ResetVaultSection(
    changingPassphrase: Boolean,
    newPassphrase: String,
    onNewPassphraseChange: (String) -> Unit,
    confirmPassphrase: String,
    onConfirmPassphraseChange: (String) -> Unit,
    showPassphrase: Boolean,
    onToggleShow: () -> Unit,
    localError: String,
    busy: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = if (changingPassphrase) "修改同步口令" else "重设同步口令",
        style = MaterialTheme.typography.titleSmall,
        color = colors.onSurface,
        modifier = Modifier.testTag("vault_reset_title"),
    )
    Spacer(Modifier.height(8.dp))
    InfoBanner(
        text = if (changingPassphrase) {
            "将生成新的 salt 与新 IV 重新加密云端保险库（旧密文被替换，不可恢复）。若当前已解锁，会先合并云端旧键与本机当前 Key；其他设备需输入新口令解锁。"
        } else {
            "忘记口令只能重设：旧密文不可恢复，仅影响 API Key，不影响会话/要点/设置。将用本机当前 Key（若缓存仍可解密则同时保留云端旧键）重新加密并替换云端保险库；其他设备需输入新口令。"
        },
        icon = Icons.Default.Warning,
        containerColor = colors.tertiaryContainer,
        contentColor = colors.onTertiaryContainer,
        modifier = Modifier.testTag("vault_reset_warning"),
    )
    Spacer(Modifier.height(10.dp))
    PassphraseField(
        value = newPassphrase,
        onValueChange = onNewPassphraseChange,
        label = "新同步口令（至少 8 位）",
        visible = showPassphrase,
        onToggleVisible = onToggleShow,
        tag = "vault_reset_new",
        toggleTag = "vault_toggle_reset",
    )
    Spacer(Modifier.height(8.dp))
    PassphraseField(
        value = confirmPassphrase,
        onValueChange = onConfirmPassphraseChange,
        label = "再次输入新同步口令",
        visible = showPassphrase,
        onToggleVisible = null,
        tag = "vault_reset_confirm",
        toggleTag = null,
    )
    if (confirmPassphrase.isNotEmpty() && confirmPassphrase != newPassphrase) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = "两次输入的同步口令不一致",
            style = MaterialTheme.typography.bodySmall,
            color = colors.error,
            modifier = Modifier.testTag("vault_reset_mismatch"),
        )
    }
    if (localError.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = localError,
            style = MaterialTheme.typography.bodySmall,
            color = colors.error,
            modifier = Modifier.testTag("vault_reset_error"),
        )
    }
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCancel,
            enabled = !busy,
            modifier = Modifier.weight(1f).height(46.dp).testTag("vault_reset_cancel"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("取消")
        }
        Button(
            onClick = onConfirm,
            enabled = !busy && newPassphrase.length >= 8 && newPassphrase == confirmPassphrase,
            modifier = Modifier.weight(1f).height(46.dp).testTag("vault_reset_confirm_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
        ) {
            Text(if (changingPassphrase) "确认修改" else "确认重设")
        }
    }
}

@Composable
private fun PendingWaitingPanel(
    account: AccountUiState,
    onConfirmPending: () -> Unit,
    onCancelPending: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    InfoBanner(
        text = "登录待确认：请先确认是否合并本机数据 / 切换账号。确认前不会绑定账号、不会上传任何本机数据，也不会持久化登录状态。",
        icon = Icons.Default.Warning,
        containerColor = colors.tertiaryContainer,
        contentColor = colors.onTertiaryContainer,
        modifier = Modifier.testTag("account_pending_waiting"),
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = onCancelPending,
            enabled = !account.busy,
            modifier = Modifier.weight(1f).testTag("account_pending_cancel_panel"),
        ) { Text("取消登录") }
        Button(
            onClick = onConfirmPending,
            enabled = !account.busy,
            modifier = Modifier.weight(1f).testTag("account_pending_confirm_panel"),
        ) { Text("继续") }
    }
}

@Composable
private fun ModalPendingDialog(
    account: AccountUiState,
    onConfirmPending: () -> Unit,
    onCancelPending: () -> Unit,
) {
    val pending = account.pending ?: return
    val colors = MaterialTheme.colorScheme
    val isMerge = pending.kind == PendingKind.MERGE_LOCAL
    val title = if (isMerge) "合并本机数据并登录？" else "切换账号？"
    val text = if (isMerge) {
        "检测到本机已有学习数据（${pending.summary.description}）。\n\n" +
            "确认后会以 ${pending.session.user.email} 登录，并把本机会话、知识要点与已保存的设置同步到你的云端账号；云端同键较新的数据按时间合并。\n\n" +
            "API Key 不会以明文上传：只有在你设置同步口令后才会加密保存到云端保险库；不设置口令时不会上传任何 API Key。\n\n" +
            "取消将放弃本次登录，本机数据与绑定保持不变。"
    } else {
        "本机当前绑定的是另一个账号。继续将以 ${pending.session.user.email} 登录，并清除本机旧账号的全部会话、知识要点、设置、API Key 与本地保险库缓存；云端旧账号数据不受影响。\n\n" +
            "取消将放弃本次登录，保留本机旧账号数据与绑定。"
    }
    AlertDialog(
        onDismissRequest = { if (!account.busy) onCancelPending() },
        title = { Text(title, modifier = Modifier.testTag("account_pending_title")) },
        text = { Text(text, modifier = Modifier.testTag("account_pending_text")) },
        confirmButton = {
            TextButton(
                onClick = onConfirmPending,
                enabled = !account.busy,
                modifier = Modifier.testTag("account_pending_confirm"),
            ) {
                Text(
                    text = if (isMerge) "合并并同步" else "清除本机数据并切换",
                    color = if (isMerge) colors.primary else colors.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancelPending,
                enabled = !account.busy,
                modifier = Modifier.testTag("account_pending_cancel"),
            ) {
                Text("取消")
            }
        },
    )
}

// ---------------------------------------------------------------------------
// 隐私与账号隔离说明
// ---------------------------------------------------------------------------

@Composable
private fun AccountPrivacyCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "账号、数据与隐私",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            AccountBullet("账号与同步是可选的；未登录时全部功能仍只在本机，不创建账号绑定、不触碰云同步元数据。")
            AccountBullet("云端保存：邮箱、昵称（Supabase Auth / profiles）、会话（含草稿）、知识要点、非敏感设置（服务商 / Base URL / 模型 / 语音引擎）、只读云端会话，以及加密后的 API Key 保险库。")
            AccountBullet("云端不保存：登录密码（仅发送给 Supabase Auth 校验，本机不保存）、同步口令、派生密钥、明文 API Key、access/refresh token 的明文。API Key 只以 AES-256-GCM 密文离开本机。")
            AccountBullet("登录密码与同步口令请使用不同口令。同步口令由你在本机设置，云端只收到密文信封；遗忘后只能重设（旧密文不可恢复，仅影响 API Key）。")
            AccountBullet("退出登录保留本机会话、要点、设置与账号绑定，仅清除登录状态与保险库解锁缓存；重新登录同一账号可继续同步。")
            AccountBullet("切换账号必须先确认：会清除本机旧账号的全部会话、要点、设置、API Key 与本地保险库缓存；云端旧账号数据不受影响。")
            AccountBullet("「清空本地数据」会同时解除本机账号绑定并清除登录状态、保险库本地信封与缓存、同步元数据；不会删除云端数据，重新登录后可再次拉取恢复。")
            AccountBullet("会话/要点/设置会以明文保存到云端的 sync_records（RLS 仅本人可读写）；只有 API Key 是端到端加密的。项目所有者可在 Supabase 控制台查看这些明文同步数据。")
            AccountBullet("账号服务由你或发布者自建 Supabase；publishable/anon key 可公开，数据安全依赖 RLS。不要使用或泄露 service_role/数据库密码。")
        }
    }
}

@Composable
private fun AccountBullet(text: String) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = Modifier.padding(bottom = 6.dp)) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodySmall,
            color = colors.primary,
            modifier = Modifier.width(14.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun validatePassphrase(passphrase: String, confirm: String): String? = when {
    passphrase.length < 8 -> "同步口令至少 8 位，请重新输入。"
    passphrase != confirm -> "两次输入的同步口令不一致，请重新输入。"
    else -> null
}
