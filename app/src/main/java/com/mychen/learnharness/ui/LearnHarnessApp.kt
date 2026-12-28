package com.mychen.learnharness.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mychen.learnharness.ui.screens.AccountScreen
import com.mychen.learnharness.ui.screens.ChatScreen
import com.mychen.learnharness.ui.screens.HomeScreen
import com.mychen.learnharness.ui.screens.NotesScreen
import com.mychen.learnharness.ui.screens.SettingsScreen
import com.mychen.learnharness.ui.theme.LocalLearnColors
import com.mychen.learnharness.voice.AsrKeys
import com.mychen.learnharness.voice.VoiceState

enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("学习", Icons.Default.Home),
    NOTES("要点", Icons.Default.List),
    SETTINGS("设置", Icons.Default.Settings),
    ;

    companion object {
        fun fromName(name: String?): MainTab = entries.firstOrNull { it.name == name } ?: HOME
    }
}

/**
 * 应用根组件：加载态 → 会话页（打开会话时，隐藏底部导航）或主标签页（学习 / 要点 / 设置）。
 * 使用单一 Activity + 状态驱动导航；当前标签与会话 id 通过 rememberSaveable 恢复。
 */
@Composable
fun LearnHarnessApp(viewModel: MainViewModel) {
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val generation by viewModel.generation.collectAsStateWithLifecycle()
    val connectionTest by viewModel.connectionTest.collectAsStateWithLifecycle()
    val selectedNoteIds by viewModel.selectedNoteIds.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val account by viewModel.accountState.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val cloudConversations by viewModel.cloudConversations.collectAsStateWithLifecycle()

    var currentTabName by rememberSaveable { mutableStateOf(MainTab.HOME.name) }
    var openSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAccount by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                withDismissAction = true,
                duration = SnackbarDuration.Short,
            )
        }
    }

    // 打开会话不存在（例如被删除或数据被清空）时自动回到主界面。
    LaunchedEffect(loaded, openSessionId, sessions) {
        if (loaded && openSessionId != null && sessions.none { it.id == openSessionId }) {
            openSessionId = null
            viewModel.onChatClosed()
        }
    }

    if (!loaded) {
        LoadingScreen()
        return
    }

    val currentTab = MainTab.fromName(currentTabName)
    val openSession = openSessionId?.let { id -> sessions.firstOrNull { it.id == id } }

    if (openSession != null) {
        BackHandler {
            openSessionId = null
            viewModel.onChatClosed()
        }
        ChatScreen(
            session = openSession,
            notes = notes,
            isGenerating = generation.isGenerating,
            isThisSessionGenerating = generation.isGenerating && generation.sessionId == openSession.id,
            snackbarHostState = snackbarHostState,
            onBack = {
                openSessionId = null
                viewModel.onChatClosed()
            },
            onSend = { text -> viewModel.sendMessage(openSession.id, text) },
            onStop = { viewModel.stopGeneration() },
            onRetry = { viewModel.retry(openSession.id) },
            onSubmitAnswer = { question, selected, text, reasoning ->
                viewModel.submitAnswer(openSession.id, question, selected, text, reasoning)
            },
            onDraftChange = { viewModel.updateDraft(openSession.id, it) },
            voiceState = voiceState,
            asrKeyAvailable = AsrKeys.resolve(settings) != null,
            onStartVoice = { viewModel.startVoiceRecording(openSession.id) },
            onStopVoice = { viewModel.stopVoiceRecording() },
            onCancelVoice = { viewModel.cancelVoiceRecording() },
            onCancelTranscription = { viewModel.cancelVoiceTranscription() },
            onVoiceInfo = { message -> viewModel.notifyUser(message) },
            onDelete = {
                openSessionId = null
                viewModel.deleteSession(openSession.id)
            },
        )
        return
    }

    if (showAccount) {
        BackHandler { showAccount = false }
        AccountScreen(
            account = account,
            sync = syncState,
            vault = vaultState,
            cloudConversations = cloudConversations,
            onBack = { showAccount = false },
            onSignIn = { email, password -> viewModel.accountSignIn(email, password) },
            onSignUp = { email, password, name -> viewModel.accountSignUp(email, password, name) },
            onConfirmPending = { viewModel.accountConfirmPending() },
            onCancelPending = { viewModel.accountCancelPending() },
            onLogout = { viewModel.accountLogout() },
            onSyncNow = { viewModel.accountSyncNow() },
            onUpdateDisplayName = { viewModel.accountUpdateDisplayName(it) },
            onSetPassphrase = { viewModel.vaultSetPassphrase(it) },
            onUnlockVault = { viewModel.vaultUnlock(it) },
            onLockVault = { viewModel.vaultLock() },
            onResetPassphrase = { viewModel.vaultResetPassphrase(it) },
            onDismissMessages = { viewModel.accountDismissMessages() },
        )
        return
    }

    BackHandler(enabled = currentTab != MainTab.HOME) {
        currentTabName = MainTab.HOME.name
    }

    val stateHolder = rememberSaveableStateHolder()

    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTabName = tab.name },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            stateHolder.SaveableStateProvider(currentTab.name) {
                when (currentTab) {
                    MainTab.HOME -> HomeScreen(
                        sessions = sessions,
                        notes = notes,
                        configured = settings.isConfigured,
                        generatingSessionId = generation.sessionId.takeIf { generation.isGenerating },
                        onStartLearning = { goal, background, useNotes ->
                            if (!settings.isConfigured) {
                                viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
                                currentTabName = MainTab.SETTINGS.name
                                false
                            } else {
                                val id = viewModel.startLearning(goal, background, useNotes)
                                if (id != null) {
                                    openSessionId = id
                                    true
                                } else {
                                    false
                                }
                            }
                        },
                        onStartPractice = { topic, noteIds ->
                            if (!settings.isConfigured) {
                                viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
                                currentTabName = MainTab.SETTINGS.name
                                false
                            } else {
                                val id = viewModel.startPractice(topic, noteIds)
                                if (id != null) {
                                    openSessionId = id
                                    true
                                } else {
                                    false
                                }
                            }
                        },
                        onOpenSession = { openSessionId = it },
                        onDeleteSession = { viewModel.deleteSession(it) },
                        onOpenSettings = { currentTabName = MainTab.SETTINGS.name },
                        accountLabel = when {
                            account.signedIn -> account.displayName.ifBlank { "账号" }
                            account.pending != null -> "待确认"
                            account.sessionExpired -> "已过期"
                            else -> "账号"
                        },
                        onOpenAccount = {
                            viewModel.accountDismissMessages()
                            showAccount = true
                        },
                    )

                    MainTab.NOTES -> NotesScreen(
                        notes = notes,
                        selectedIds = selectedNoteIds,
                        onToggleSelect = { viewModel.toggleNoteSelection(it) },
                        onDeleteNote = { viewModel.deleteNote(it) },
                        onStartPractice = {
                            if (!settings.isConfigured) {
                                viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
                                currentTabName = MainTab.SETTINGS.name
                            } else {
                                val validIds = selectedNoteIds.filter { id -> notes.any { it.id == id } }
                                if (validIds.isEmpty()) {
                                    viewModel.notifyUser("请先勾选至少一条知识要点")
                                } else {
                                    val id = viewModel.startPractice("", validIds)
                                    if (id != null) openSessionId = id
                                }
                            }
                        },
                        onClearSelection = { viewModel.clearNoteSelection() },
                    )

                    MainTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        connectionTest = connectionTest,
                        onSave = { draft ->
                            val ok = viewModel.saveSettings(draft)
                            if (ok) viewModel.notifyUser("设置已保存")
                            ok
                        },
                        onTestConnection = { baseUrl, apiKey -> viewModel.testConnection(baseUrl, apiKey) },
                        onClearTestResult = { viewModel.clearConnectionTest() },
                        onClearAllData = { viewModel.clearAllData() },
                        accountLabel = account.shortLabel,
                        onOpenAccount = {
                            viewModel.accountDismissMessages()
                            showAccount = true
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    Box(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(extended.brandGradient)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "轻",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "轻学",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Qingxue",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = colors.primary,
            )
        }
    }
}
