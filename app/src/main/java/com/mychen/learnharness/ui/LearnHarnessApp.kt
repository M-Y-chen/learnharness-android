package com.mychen.learnharness.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCatalog
import com.mychen.learnharness.ui.components.QuizOverrideDraft
import com.mychen.learnharness.ui.components.QuizOverrideDraftSaver
import com.mychen.learnharness.ui.components.errors
import com.mychen.learnharness.ui.components.isEmptyOverride
import com.mychen.learnharness.ui.components.learningOverrides
import com.mychen.learnharness.ui.screens.AccountScreen
import com.mychen.learnharness.ui.screens.ChatScreen
import com.mychen.learnharness.ui.screens.DiscoverScreen
import com.mychen.learnharness.ui.screens.HistoryScreen
import com.mychen.learnharness.ui.screens.KnowledgeMapScreen
import com.mychen.learnharness.ui.screens.LandingScreen
import com.mychen.learnharness.ui.screens.LearningOptionsDialog
import com.mychen.learnharness.ui.screens.NotesScreen
import com.mychen.learnharness.ui.screens.PracticeSetupScreen
import com.mychen.learnharness.ui.screens.ReviewScreen
import com.mychen.learnharness.ui.screens.SettingsScreen
import com.mychen.learnharness.ui.theme.LocalLearnColors
import com.mychen.learnharness.voice.AsrKeys
import com.mychen.learnharness.voice.VoiceState
import kotlinx.coroutines.launch

/** 主页面（均从隐藏菜单进入；不再有底部导航）。 */
enum class MainTab(val label: String, val icon: ImageVector) {
    DISCOVER("发现", Icons.Default.Home),
    MAP("云图", Icons.Default.Star),
    CHAT("对话", Icons.AutoMirrored.Filled.Send),
    HISTORY("历史对话", Icons.Default.List),
    NOTES("知识要点", Icons.Default.Star),
    REVIEW("复习", Icons.Default.DateRange),
    SETTINGS("设置", Icons.Default.Settings),
    ;

    companion object {
        fun fromName(name: String?): MainTab = entries.firstOrNull { it.name == name } ?: DISCOVER
    }
}

/**
 * 应用根组件：加载态 → 隐藏抽屉 + 当前页面。
 *
 * - 新入口（HOME）= 对话优先的 Landing：只显示“你想学什么？”与一个对话框；无底部导航。
 * - 会话页 / 历史对话 / 知识要点 / 复习 / 设置 / 练习设置 均可从左上角隐藏菜单进入。
 * - 会话页也包在抽屉里（顶栏左上角为菜单按钮）；系统返回会退出会话并回到进入前的来源页。
 * - 通知点击打开复习仍由 `viewModel.openReview` 驱动。
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    val pro by viewModel.proState.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val cloudConversations by viewModel.cloudConversations.collectAsStateWithLifecycle()
    val review by viewModel.review.collectAsStateWithLifecycle()
    val openReview by viewModel.openReview.collectAsStateWithLifecycle()
    val discover by viewModel.discover.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentTabName by rememberSaveable { mutableStateOf(MainTab.DISCOVER.name) }
    var openSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var chatReturnTabName by rememberSaveable { mutableStateOf(MainTab.CHAT.name) }
    var showAccount by rememberSaveable { mutableStateOf(false) }
    var showPractice by rememberSaveable { mutableStateOf(false) }
    var showLearningOptions by rememberSaveable { mutableStateOf(false) }
    var learningUseNotes by rememberSaveable { mutableStateOf(true) }
    var learningDraft by rememberSaveable(stateSaver = QuizOverrideDraftSaver) { mutableStateOf(QuizOverrideDraft.EMPTY) }
    // 通知点击的复习页“回到根页面”请求；自增一次，ReviewScreen 收到后关闭设置子页/弹窗。
    var reviewOpenRequest by rememberSaveable { mutableStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val stateHolder = rememberSaveableStateHolder()

    val currentTab = MainTab.fromName(currentTabName)
    val configured = settings.isConfigured
    val usingFreeTier = FreeTier.isFree(settings)
    val usingProTier = ProTier.isPro(settings)

    fun closeChat() {
        if (openSessionId != null) {
            openSessionId = null
            viewModel.onChatClosed()
        }
    }

    fun goToTab(tab: MainTab) {
        closeChat()
        showPractice = false
        showLearningOptions = false
        currentTabName = tab.name
        scope.launch { drawerState.close() }
    }

    fun openSession(sessionId: String, returnTab: MainTab = currentTab) {
        chatReturnTabName = returnTab.name
        openSessionId = sessionId
    }

    fun returnFromChat() {
        closeChat()
        currentTabName = MainTab.fromName(chatReturnTabName).name
    }

    // 进入设置页且已登录时刷新一次 Pro 状态（额度/有效期）；未登录时不主动请求。
    LaunchedEffect(currentTabName, account.signedIn) {
        if (MainTab.fromName(currentTabName) == MainTab.SETTINGS && account.signedIn) {
            viewModel.refreshPro()
        }
    }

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

    // 打开会话不存在（例如被删除或数据被清空）时自动回到来源页面。
    LaunchedEffect(loaded, openSessionId, sessions) {
        if (loaded && openSessionId != null && sessions.none { it.id == openSessionId }) {
            openSessionId = null
            viewModel.onChatClosed()
            currentTabName = MainTab.fromName(chatReturnTabName).name
        }
    }

    // 通知点击（冷启动 onCreate / 已运行 onNewIntent）：退出会话/账号/练习，切到复习 tab 并回到复习根页。
    LaunchedEffect(openReview) {
        if (openReview) {
            closeChat()
            showAccount = false
            showPractice = false
            showLearningOptions = false
            currentTabName = MainTab.REVIEW.name
            reviewOpenRequest += 1
            viewModel.consumeOpenReview()
            scope.launch { drawerState.close() }
        }
    }

    if (!loaded) {
        LoadingScreen()
        return
    }

    val openSession = openSessionId?.let { id -> sessions.firstOrNull { it.id == id } }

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

    fun startLearningFromLanding(text: String): Boolean {
        if (!configured) {
            viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
            currentTabName = MainTab.SETTINGS.name
            return false
        }
        if (learningDraft.errors(practice = false, hasSelectedNotes = false).hasAny) {
            viewModel.notifyUser("请先修正「本次学习选项」中的出题设置")
            showLearningOptions = true
            return false
        }
        val raw = learningDraft.learningOverrides()
        val studyOverrides = if (raw.isEmptyOverride()) null else raw
        val id = viewModel.startLearning(
            goal = text,
            background = "",
            useNotes = learningUseNotes && notes.isNotEmpty(),
            overrides = studyOverrides,
            goalSetup = true,
        )
        return if (id != null) {
            chatReturnTabName = MainTab.CHAT.name
            openSessionId = id
            learningDraft = QuizOverrideDraft.EMPTY
            true
        } else {
            false
        }
    }

    fun startPracticeFromSetup(topic: String, noteIds: List<String>, overrides: com.mychen.learnharness.review.StudyOverrides?): Boolean {
        if (!configured) {
            viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
            currentTabName = MainTab.SETTINGS.name
            showPractice = false
            return false
        }
        val id = viewModel.startPractice(topic, noteIds, overrides)
        return if (id != null) {
            showPractice = false
            currentTabName = MainTab.CHAT.name
            openSession(id, MainTab.CHAT)
            true
        } else {
            false
        }
    }

    /** 从发现卡一键开始学习：新会话自动带入卡片内容与系统记录的基础，首轮由 AI 确认起点。 */
    fun startLearningFromCard(card: DiscoverCard): Boolean {
        if (!configured) {
            viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
            currentTabName = MainTab.SETTINGS.name
            return false
        }
        val id = viewModel.startLearningFromCard(card) ?: return false
        openSession(id, MainTab.DISCOVER)
        return true
    }

    fun startReview(
        itemId: String,
        overrides: com.mychen.learnharness.review.StudyOverrides?,
        returnTab: MainTab = MainTab.REVIEW,
    ): Boolean {
        if (!configured) {
            viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
            currentTabName = MainTab.SETTINGS.name
            return false
        }
        val id = viewModel.startReview(itemId, overrides)
        return if (id != null) {
            openSession(id, returnTab)
            true
        } else {
            false
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                modifier = Modifier.width(312.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                DrawerContent(
                    currentTab = if (openSessionId != null) MainTab.fromName(chatReturnTabName) else currentTab,
                    hasOpenSession = openSessionId != null,
                    showPractice = showPractice,
                    configured = configured,
                    usingFreeTier = usingFreeTier,
                    usingProTier = usingProTier,
                    currentModel = settings.model,
                    onDiscover = { goToTab(MainTab.DISCOVER) },
                    onMap = { goToTab(MainTab.MAP) },
                    onChat = { goToTab(MainTab.CHAT) },
                    onHistory = { goToTab(MainTab.HISTORY) },
                    onNotes = { goToTab(MainTab.NOTES) },
                    onReview = { goToTab(MainTab.REVIEW) },
                    onPractice = {
                        closeChat()
                        currentTabName = MainTab.CHAT.name
                        showLearningOptions = false
                        showPractice = true
                        scope.launch { drawerState.close() }
                    },
                    onLearningOptions = {
                        showLearningOptions = true
                        scope.launch { drawerState.close() }
                    },
                    onSettings = { goToTab(MainTab.SETTINGS) },
                )
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val drawerOpen = drawerState.isOpen
            val canBack = drawerOpen || openSessionId != null || showPractice || currentTab != MainTab.DISCOVER
            BackHandler(enabled = canBack) {
                when {
                    drawerOpen -> scope.launch { drawerState.close() }
                    openSessionId != null -> returnFromChat()
                    showPractice -> showPractice = false
                    else -> currentTabName = MainTab.DISCOVER.name
                }
            }

            if (openSession != null) {
                val reviewInfo = if (openSession.reviewItemId != null) {
                    remember(openSession, review) { viewModel.reviewSessionInfo(openSession.id) }
                } else {
                    null
                }
                val reviewPreview = if (reviewInfo != null) {
                    remember(reviewInfo.itemId, review) { viewModel.reviewPreview(reviewInfo.itemId) }
                } else {
                    emptyMap()
                }
                ChatScreen(
                    session = openSession,
                    notes = notes,
                    isGenerating = generation.isGenerating,
                    isThisSessionGenerating = generation.isGenerating && generation.sessionId == openSession.id,
                    snackbarHostState = snackbarHostState,
                    onBack = { returnFromChat() },
                    onOpenMenu = { scope.launch { drawerState.open() } },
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
                    reviewInfo = reviewInfo,
                    reviewPreview = reviewPreview,
                    onRateReview = { rating -> viewModel.rateReviewSession(openSession.id, rating) != null },
                    onDelete = {
                        openSessionId = null
                        viewModel.deleteSession(openSession.id)
                        currentTabName = MainTab.fromName(chatReturnTabName).name
                    },
                )
            } else if (showPractice) {
                PracticeSetupScreen(
                    notes = notes,
                    configured = configured,
                    quizDefaults = review.settings.quiz,
                    overrides = review.settings.overrides,
                    onStartPractice = { topic, noteIds, overrides ->
                        startPracticeFromSetup(topic, noteIds, overrides)
                    },
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    modifier = Modifier.imePadding(),
                )
            } else {
                val isPrimary = currentTab == MainTab.DISCOVER || currentTab == MainTab.MAP || currentTab == MainTab.CHAT
                Scaffold(
                    modifier = Modifier.fillMaxSize().imePadding(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (isPrimary) {
                            PrimaryNavBar(current = currentTab, onSelect = { goToTab(it) })
                        }
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        stateHolder.SaveableStateProvider(currentTab.name) {
                            when (currentTab) {
                                MainTab.DISCOVER -> DiscoverScreen(
                                    cards = DiscoverCatalog.cards,
                                    aiCards = discover.aiCards,
                                    favoriteIds = discover.favorites,
                                    sessions = sessions,
                                    notes = notes,
                                    review = review,
                                    difficulty = review.settings.quiz.difficulty,
                                    aiLoading = discover.aiLoading,
                                    aiError = discover.aiError,
                                    aiAvailable = configured,
                                    autoReady = loaded,
                                    preferBasic = usingFreeTier,
                                    onToggleFavorite = { viewModel.toggleDiscoverFavorite(it) },
                                    onShareCard = { card ->
                                        if (!shareDiscoverCard(context, card)) {
                                            viewModel.notifyUser("无法生成分享图或打开分享面板，请稍后重试")
                                        }
                                    },
                                    onLearnCard = { card -> startLearningFromCard(card) },
                                    onGenerateAi = { direction -> viewModel.generateDiscoverAi(direction) },
                                    onDeleteAiCard = { cardId -> viewModel.deleteDiscoverAiCard(cardId) },
                                    onAutoGenerate = { viewModel.maybeAutoGenerateDiscoverAi() },
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                )

                                MainTab.MAP -> KnowledgeMapScreen(
                                    notes = notes,
                                    review = review,
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                    onStartReview = { itemId -> startReview(itemId, null, MainTab.MAP) },
                                    onOpenNotes = { goToTab(MainTab.NOTES) },
                                    onStartLearning = { goToTab(MainTab.CHAT) },
                                )

                                MainTab.CHAT -> LandingScreen(
                                    configured = configured,
                                    usingFreeTier = usingFreeTier,
                                    usingProTier = usingProTier,
                                    currentModel = settings.model,
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                    onStartLearning = { text -> startLearningFromLanding(text) },
                                    onOpenSettings = { currentTabName = MainTab.SETTINGS.name },
                                )

                                MainTab.HISTORY -> HistoryScreen(
                                    sessions = sessions,
                                    generatingSessionId = generation.sessionId.takeIf { generation.isGenerating },
                                    onOpenSession = { id -> openSession(id, MainTab.HISTORY) },
                                    onDeleteSession = { viewModel.deleteSession(it) },
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                    onNewLearning = { goToTab(MainTab.CHAT) },
                                )

                                MainTab.NOTES -> NotesScreen(
                                    notes = notes,
                                    selectedIds = selectedNoteIds,
                                    onToggleSelect = { viewModel.toggleNoteSelection(it) },
                                    onDeleteNote = { viewModel.deleteNote(it) },
                                    onStartPractice = {
                                        if (!configured) {
                                            viewModel.notifyUser("请先配置模型服务：在「设置」填写 Base URL、模型名与 API Key 并保存")
                                            currentTabName = MainTab.SETTINGS.name
                                        } else {
                                            val validIds = selectedNoteIds.filter { id -> notes.any { it.id == id } }
                                            if (validIds.isEmpty()) {
                                                viewModel.notifyUser("请先勾选至少一条知识要点")
                                            } else {
                                                val id = viewModel.startPractice("", validIds)
                                                if (id != null) openSession(id, MainTab.NOTES)
                                            }
                                        }
                                    },
                                    onClearSelection = { viewModel.clearNoteSelection() },
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                )

                                MainTab.REVIEW -> ReviewScreen(
                                    review = review,
                                    openRequest = reviewOpenRequest,
                                    onRefresh = { viewModel.refreshReview() },
                                    onStartReview = { itemId, studyOverrides -> startReview(itemId, studyOverrides) },
                                    onEnrollSource = { sourceId -> viewModel.addReviewItem(sourceId) },
                                    onRemoveItem = { itemId -> viewModel.removeReviewItem(itemId) },
                                    onSetSuspended = { itemId, suspended -> viewModel.setReviewSuspended(itemId, suspended) },
                                    onSnooze = { itemId, minutes -> viewModel.snoozeReviewItem(itemId, minutes) },
                                    onRemindTomorrow = { itemId -> viewModel.remindReviewTomorrow(itemId) },
                                    onSaveOverride = { itemId, override -> viewModel.setReviewOverride(itemId, override) },
                                    onSaveSettings = { next -> viewModel.updateReviewSettings(next) },
                                    onTestNotification = { viewModel.sendTestReviewNotification() },
                                    onBuildIcs = { viewModel.buildReviewIcs() },
                                    onRescheduleReminders = { viewModel.rescheduleReviewReminders() },
                                    onOpenMenu = { scope.launch { drawerState.open() } },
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
                                    reviewSettings = review.settings,
                                    onSaveReviewSettings = { draft -> viewModel.updateReviewSettings(draft) },
                                    onTestReviewNotification = { viewModel.sendTestReviewNotification() },
                                    onRescheduleReviewReminders = { viewModel.rescheduleReviewReminders() },
                                    proState = pro,
                                    onRefreshPro = { viewModel.refreshPro() },
                                    onRedeemPro = { code -> viewModel.redeemPro(code) },
                                    onUsePro = { viewModel.useProModel() },
                                    onStopPro = { viewModel.stopProModel() },
                                    onUseFree = { viewModel.useFreeModel() },
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLearningOptions) {
        LearningOptionsDialog(
            noteCount = notes.size,
            useNotes = learningUseNotes,
            quizDefaults = review.settings.quiz,
            overrides = review.settings.overrides,
            initialDraft = learningDraft,
            onApply = { use, draft ->
                learningUseNotes = use
                learningDraft = draft
                showLearningOptions = false
            },
            onDismiss = { showLearningOptions = false },
        )
    }
}

@Composable
private fun PrimaryNavBar(current: MainTab, onSelect: (MainTab) -> Unit) {
    val tabs = listOf(MainTab.DISCOVER, MainTab.MAP, MainTab.CHAT)
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("primary_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun DrawerContent(
    currentTab: MainTab,
    hasOpenSession: Boolean,
    showPractice: Boolean,
    configured: Boolean,
    usingFreeTier: Boolean,
    usingProTier: Boolean,
    currentModel: String,
    onDiscover: () -> Unit,
    onMap: () -> Unit,
    onChat: () -> Unit,
    onHistory: () -> Unit,
    onNotes: () -> Unit,
    onReview: () -> Unit,
    onPractice: () -> Unit,
    onLearningOptions: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    val planHint = when {
        !configured -> "尚未配置模型服务"
        usingProTier -> "高级教师"
        usingFreeTier -> "初级教师 · 免费体验"
        currentModel.isNotBlank() -> "自定义老师 · $currentModel"
        else -> "已配置模型服务"
    }
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 18.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(extended.brandGradient)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "理",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "理阶",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Text(
                    text = "先聊目标，再开始学",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp),
        ) {
            DrawerItem(
                label = "发现",
                icon = Icons.Default.Home,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.DISCOVER,
                tag = "drawer_discover",
                onClick = onDiscover,
            )
            DrawerItem(
                label = "云图",
                icon = Icons.Default.Star,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.MAP,
                tag = "drawer_map",
                onClick = onMap,
            )
            DrawerItem(
                label = "对话",
                icon = Icons.AutoMirrored.Filled.Send,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.CHAT,
                tag = "drawer_chat",
                onClick = onChat,
            )
            DrawerItem(
                label = "历史对话",
                icon = Icons.Default.List,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.HISTORY,
                tag = "drawer_history",
                onClick = onHistory,
            )
            DrawerItem(
                label = "知识要点",
                icon = Icons.Default.Star,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.NOTES,
                tag = "drawer_notes",
                onClick = onNotes,
            )
            DrawerItem(
                label = "复习",
                icon = Icons.Default.DateRange,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.REVIEW,
                tag = "drawer_review",
                onClick = onReview,
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
            Spacer(Modifier.height(6.dp))
            DrawerItem(
                label = "开始练习",
                icon = Icons.Default.PlayArrow,
                selected = showPractice,
                tag = "drawer_practice",
                onClick = onPractice,
            )
            DrawerItem(
                label = "本次学习选项",
                icon = Icons.Default.CheckCircle,
                selected = false,
                tag = "drawer_learning_options",
                onClick = onLearningOptions,
            )
            DrawerItem(
                label = "设置",
                icon = Icons.Default.Settings,
                selected = !showPractice && !hasOpenSession && currentTab == MainTab.SETTINGS,
                tag = "drawer_settings",
                onClick = onSettings,
            )
        }

        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
        Text(
            text = "当前：$planHint",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 16.dp)
                .testTag("drawer_plan_hint"),
        )
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.testTag(tag),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.NavigationDrawerItemDefaults.colors(
            selectedContainerColor = colors.primaryContainer,
            selectedIconColor = colors.onPrimaryContainer,
            selectedTextColor = colors.onPrimaryContainer,
            unselectedIconColor = colors.onSurfaceVariant,
            unselectedTextColor = colors.onSurface,
        ),
    )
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
                    text = "理",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "理阶",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(18.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = colors.primary,
            )
        }
    }
}
