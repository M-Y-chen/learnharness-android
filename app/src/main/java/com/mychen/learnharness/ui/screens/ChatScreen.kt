package com.mychen.learnharness.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mychen.learnharness.R
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.SessionAnalysis
import com.mychen.learnharness.domain.SessionProgress
import com.mychen.learnharness.domain.Titles
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.MessageSegment
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.domain.protocol.wrapAsCodeBlock
import com.mychen.learnharness.review.ReviewSessionInfo
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.components.MarkdownText
import com.mychen.learnharness.ui.components.QuestionCard
import com.mychen.learnharness.ui.components.ReviewRatingChoice
import com.mychen.learnharness.ui.components.ReviewRatingDialog
import com.mychen.learnharness.ui.components.ratingHint
import com.mychen.learnharness.ui.components.ratingLabel
import com.mychen.learnharness.ui.theme.LocalLearnColors
import com.mychen.learnharness.voice.VoiceState
import com.mychen.learnharness.voice.VoiceText
import kotlin.math.roundToInt

/**
 * 会话页（学习/练习共用）：顶栏 + 进度条 + 消息列表 + 底部输入栏。
 * 自动滚动：新消息/发送/打开会话/键盘弹出时回到底部；流式生成时仅在用户处于底部时保持贴底。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    session: Session,
    notes: List<NotePoint>,
    isGenerating: Boolean,
    isThisSessionGenerating: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onSubmitAnswer: (LearningQuestion, List<String>, String, String) -> Unit,
    onDraftChange: (String) -> Unit,
    onDelete: () -> Unit,
    /**
     * 打开隐藏菜单（根组件传入）。为 null 时顶栏保留返回箭头，兼容既有调用/测试。
     */
    onOpenMenu: (() -> Unit)? = null,
    /** 应用内语音（DeepSeek 云端 ASR）状态与回调；默认 Idle/未配置，便于既有调用与测试。 */
    voiceState: VoiceState = VoiceState.Idle,
    asrKeyAvailable: Boolean = false,
    onStartVoice: () -> Unit = {},
    onStopVoice: () -> Unit = {},
    onCancelVoice: () -> Unit = {},
    onCancelTranscription: () -> Unit = {},
    onVoiceInfo: (String) -> Unit = {},
    /**
     * 复习会话条信息：仅 review session（`session.reviewItemId != null`）由 LearnHarnessApp 传入
     * `viewModel.reviewSessionInfo(session.id)`；非复习会话为 null → 不显示复习条/自评。
     */
    reviewInfo: ReviewSessionInfo? = null,
    /** 自评四档的下次日期预览（key 1..4 → `YYYY-MM-DD`，来自 `viewModel.reviewPreview(itemId)`）。 */
    reviewPreview: Map<Int, String> = emptyMap(),
    /**
     * 确认自评：调用 `viewModel.rateReviewSession(session.id, rating)`，返回是否成功。
     * 成功后 ViewModel 刷新 review 状态，上层传入的 [reviewInfo] 变为 completed，复习条显示“已完成 · 下次 YYYY-MM-DD”。
     */
    onRateReview: ((rating: Int) -> Boolean)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val messages = session.messages
    val sessionNotes = remember(notes, session.id) { notes.filter { it.sessionId == session.id } }
    val planProgress = remember(session.plan) { SessionProgress.planProgress(session.plan) }
    val listState = rememberLazyListState()
    val reversedMessages = remember(messages) { messages.asReversed() }

    var menuExpanded by remember { mutableStateOf(false) }
    var showPlanDialog by rememberSaveable { mutableStateOf(false) }
    var showNotesDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var micDenied by rememberSaveable { mutableStateOf(false) }
    var showRatingDialog by rememberSaveable { mutableStateOf(false) }
    var ratingError by rememberSaveable { mutableStateOf<String?>(null) }
    val ratingChoices = remember(reviewPreview) {
        listOf(1, 2, 3, 4).map { rating ->
            ReviewRatingChoice(
                rating = rating,
                label = ratingLabel(rating),
                hint = ratingHint(rating),
                nextDueDay = reviewPreview[rating],
            )
        }
    }
    // 会话已完成（例如已评分/外部同步）时关闭自评框，避免重复提交。
    LaunchedEffect(reviewInfo?.completed) {
        if (reviewInfo?.completed == true) {
            showRatingDialog = false
            ratingError = null
        }
    }

    // 运行时麦克风权限：仅在用户主动点麦克风时请求；拒绝后给出明确提示，不静默失败。
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            micDenied = false
            onStartVoice()
        } else {
            micDenied = true
            onVoiceInfo("未授予麦克风权限，无法使用应用内语音；可在系统设置中开启，或使用输入法语音输入。")
        }
    }

    fun onMicClick() {
        if (!asrKeyAvailable) {
            onVoiceInfo("请先在「设置 → 高级设置」配置 DeepSeek 语音识别 Key（模型服务为 DeepSeek 时可直接复用模型 Key）")
            return
        }
        if (voiceState != VoiceState.Idle) return
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            micDenied = false
            onStartVoice()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val atBottom by remember {
        derivedStateOf { listState.layoutInfo.visibleItemsInfo.any { it.index == 0 } }
    }
    val streamingTick = messages.lastOrNull()?.let { message ->
        if (message.status == MessageStatus.STREAMING) message.content.length + message.reasoning.length else 0
    } ?: 0
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    // 打开会话 / 新消息 / 提交题卡：回到底部。
    LaunchedEffect(session.id, messages.size) {
        if (messages.isNotEmpty()) listState.scrollToItem(0)
    }
    // 流式增长：用户停留在底部时保持贴底；用户上滑阅读时不打扰。
    LaunchedEffect(streamingTick) {
        if (streamingTick > 0 && messages.isNotEmpty() && atBottom) {
            listState.scrollToItem(0)
        }
    }
    // 键盘弹出时保持在最新消息。
    LaunchedEffect(imeBottom) {
        if (imeBottom > 0 && messages.isNotEmpty()) listState.scrollToItem(0)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${SessionProgress.modeLabel(session.mode)} · ${SessionProgress.subtitle(session)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    if (onOpenMenu != null) {
                        IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("chat_open_menu")) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "打开菜单",
                                tint = colors.onSurface,
                            )
                        }
                    } else {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回",
                                tint = colors.onSurface,
                            )
                        }
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("chat_menu"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "更多操作",
                                tint = colors.onSurface,
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            if (session.mode == SessionMode.LEARN) {
                                DropdownMenuItem(
                                    text = { Text("查看学习计划") },
                                    leadingIcon = { Icon(Icons.Default.List, contentDescription = null) },
                                    modifier = Modifier.testTag("chat_menu_plan"),
                                    onClick = {
                                        menuExpanded = false
                                        showPlanDialog = true
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("查看本课要点") },
                                leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                                modifier = Modifier.testTag("chat_menu_notes"),
                                onClick = {
                                    menuExpanded = false
                                    showNotesDialog = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("删除会话") },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                modifier = Modifier.testTag("chat_menu_delete"),
                                onClick = {
                                    menuExpanded = false
                                    showDeleteDialog = true
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    scrolledContainerColor = colors.background,
                ),
            )
        },
        bottomBar = {
            ChatInputBar(
                draft = session.draft,
                onDraftChange = onDraftChange,
                isThisSessionGenerating = isThisSessionGenerating,
                isAnyGenerating = isGenerating,
                onSend = { onSend(session.draft) },
                onStop = onStop,
                voiceState = voiceState,
                micDenied = micDenied,
                onMicClick = { onMicClick() },
                onStopVoice = onStopVoice,
                onCancelVoice = onCancelVoice,
                onCancelTranscription = onCancelTranscription,
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (reviewInfo != null) {
                ReviewSessionBar(
                    info = reviewInfo,
                    onRateClick = {
                        ratingError = null
                        showRatingDialog = true
                    },
                )
            }
            if (session.mode == SessionMode.LEARN && planProgress != null) {
                PlanProgressRow(progress = planProgress)
            }
            // 消息列在宽屏居中、手机全宽；左右 padding 对称（各 20dp），题卡不再被头像占去左侧空间。
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    modifier = Modifier.fillMaxHeight().widthIn(max = 720.dp).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(reversedMessages, key = { it.id }) { message ->
                        MessageItem(
                            message = message,
                            session = session,
                            isLastMessage = message.id == messages.lastOrNull()?.id,
                            isGenerating = isGenerating,
                            answersEnabled = !isGenerating && voiceState == VoiceState.Idle,
                            onRetry = onRetry,
                            onSubmitAnswer = onSubmitAnswer,
                            onShowPlan = { showPlanDialog = true },
                            onShowNotes = { showNotesDialog = true },
                        )
                    }
                }
            }
        }
    }

    if (showPlanDialog) {
        PlanDialog(plan = session.plan, onDismiss = { showPlanDialog = false })
    }
    if (showNotesDialog) {
        NotesDialog(notes = sessionNotes, onDismiss = { showNotesDialog = false })
    }
    if (showDeleteDialog) {
        ConfirmDialog(
            title = "删除会话？",
            text = "删除「${session.title}」后，该会话的消息以及它生成的知识要点都会一并删除，且无法恢复。",
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
    if (showRatingDialog && reviewInfo != null) {
        ReviewRatingDialog(
            title = reviewInfo.itemTitle,
            answeredCount = reviewInfo.answeredCount,
            targetCount = reviewInfo.targetCount,
            choices = ratingChoices,
            suggestedRating = reviewInfo.suggestedRating,
            errorMessage = ratingError,
            onDismiss = {
                showRatingDialog = false
                ratingError = null
            },
            onConfirm = { rating ->
                val callback = onRateReview
                if (callback == null) {
                    ratingError = "当前无法提交自评，请稍后重试"
                } else {
                    val ok = runCatching { callback(rating) }.getOrDefault(false)
                    if (ok) {
                        showRatingDialog = false
                        ratingError = null
                    } else {
                        ratingError = "自评保存失败，请重试"
                    }
                }
            },
        )
    }
}

/**
 * 会话内复习条（仅复习会话）：
 * - 未完成：知识点标题、目标/已答、难度、“完成并自评”按钮；未答题时提示先作答；
 * - 已完成：对勾 + “已完成 · 下次 YYYY-MM-DD”，不再显示按钮（同一会话防重复评分）。
 */
@Composable
private fun ReviewSessionBar(
    info: ReviewSessionInfo,
    onRateClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    val completed = info.completed
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("review_bar"),
        shape = RoundedCornerShape(14.dp),
        color = if (completed) extended.correctContainer else colors.secondaryContainer,
        contentColor = if (completed) extended.onCorrectContainer else colors.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.Star,
                contentDescription = null,
                tint = if (completed) extended.correct else colors.secondary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.itemTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("review_bar_title"),
                )
                if (completed) {
                    Text(
                        text = "已完成 · 下次 ${info.nextDueDay ?: "—"}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("review_bar_completed"),
                    )
                    Text(
                        text = "目标 ${info.targetCount} 题 · 已答 ${info.answeredCount} 题 · 难度 ${info.difficulty.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onCorrectContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text = "目标 ${info.targetCount} 题 · 已答 ${info.answeredCount} 题 · 难度 ${info.difficulty.label}",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("review_bar_meta"),
                    )
                    if (info.answeredCount == 0) {
                        Text(
                            text = "先作答至少一题，再完成并自评",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSecondaryContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("review_bar_hint"),
                        )
                    }
                }
            }
            if (!completed) {
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = onRateClick,
                    modifier = Modifier.height(38.dp).testTag("review_bar_rate"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = "完成并自评",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanProgressRow(progress: com.mychen.learnharness.domain.PlanProgress) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("chat_progress"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val label = when {
                    progress.allDone -> "学习计划已完成（${progress.totalSteps}/${progress.totalSteps}）"
                    progress.started -> "第 ${progress.currentStep}/${progress.totalSteps} 步" +
                        (progress.activeTitle?.takeIf { it.isNotBlank() }?.let { " · 当前：${Titles.shorten(it, 24)}" } ?: "")

                    else -> "第 ${progress.currentStep}/${progress.totalSteps} 步 · 准备开始"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${(progress.progress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = colors.primary,
                trackColor = colors.surfaceVariant,
            )
        }
    }
}

@Composable
private fun ChatInputBar(
    draft: String,
    onDraftChange: (String) -> Unit,
    isThisSessionGenerating: Boolean,
    isAnyGenerating: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
    voiceState: VoiceState,
    micDenied: Boolean,
    onMicClick: () -> Unit,
    onStopVoice: () -> Unit,
    onCancelVoice: () -> Unit,
    onCancelTranscription: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface, tonalElevation = 2.dp) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
            if (isAnyGenerating && !isThisSessionGenerating) {
                Text(
                    text = "另一个会话正在生成回复；可返回该会话查看或停止。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                )
            }
            if (micDenied && voiceState == VoiceState.Idle) {
                InfoBanner(
                    text = "未授予麦克风权限，无法使用应用内语音；可在系统设置中开启，或使用输入法语音输入。",
                    icon = Icons.Default.Info,
                    modifier = Modifier.padding(bottom = 6.dp).testTag("voice_permission_hint"),
                )
            }
            when (voiceState) {
                is VoiceState.Recording -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().testTag("chat_recording"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colors.error),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "录音中 ${VoiceText.formatElapsed(voiceState.elapsedMs)} / 最长 2:00",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "录音仅暂存在内存；停止后将上传 DeepSeek 云端识别（按量计费），不会自动发送。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = onCancelVoice,
                            modifier = Modifier
                                .testTag("chat_record_cancel")
                                .semantics { contentDescription = "取消录音" },
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = colors.onSurfaceVariant)
                        }
                        FilledIconButton(
                            onClick = onStopVoice,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_record_stop")
                                .semantics { contentDescription = "停止录音并识别" },
                            shape = CircleShape,
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                VoiceState.Transcribing -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("chat_transcribing"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "正在识别语音…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "上传至 DeepSeek 云端识别，最多等待 30 秒；不会自动重试。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onCancelTranscription,
                            modifier = Modifier
                                .testTag("chat_transcribe_cancel")
                                .semantics { contentDescription = "取消语音识别" },
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = colors.onSurfaceVariant)
                        }
                    }
                }

                VoiceState.Idle -> Row(verticalAlignment = Alignment.Bottom) {
                    IconButton(
                        onClick = onMicClick,
                        enabled = !isAnyGenerating,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_mic")
                            .semantics { contentDescription = "语音输入（DeepSeek 云端识别）" },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_mic),
                            contentDescription = null,
                            tint = if (isAnyGenerating) colors.onSurface.copy(alpha = 0.38f) else colors.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    OutlinedTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        modifier = Modifier.weight(1f).testTag("chat_input"),
                        placeholder = {
                            Text(if (isThisSessionGenerating) "生成中…可先输入下一句" else "输入消息或追问…")
                        },
                        maxLines = 5,
                        shape = RoundedCornerShape(22.dp),
                        textStyle = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.width(8.dp))
                    if (isThisSessionGenerating) {
                        FilledIconButton(
                            onClick = onStop,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_stop")
                                .semantics { contentDescription = "停止生成" },
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = colors.errorContainer,
                                contentColor = colors.onErrorContainer,
                            ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(colors.onErrorContainer),
                            )
                        }
                    } else {
                        FilledIconButton(
                            onClick = onSend,
                            enabled = draft.isNotBlank() && !isAnyGenerating,
                            modifier = Modifier.size(48.dp).testTag("chat_send"),
                            shape = CircleShape,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "发送",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun MessageItem(
    message: ChatMessage,
    session: Session,
    isLastMessage: Boolean,
    isGenerating: Boolean,
    answersEnabled: Boolean,
    onRetry: () -> Unit,
    onSubmitAnswer: (LearningQuestion, List<String>, String, String) -> Unit,
    onShowPlan: () -> Unit,
    onShowNotes: () -> Unit,
) {
    when (message.role) {
        MessageRole.USER -> UserMessageBubble(message.content)
        MessageRole.ASSISTANT -> AssistantMessage(
            message = message,
            session = session,
            isLastMessage = isLastMessage,
            isGenerating = isGenerating,
            answersEnabled = answersEnabled,
            onRetry = onRetry,
            onSubmitAnswer = onSubmitAnswer,
            onShowPlan = onShowPlan,
            onShowNotes = onShowNotes,
        )
    }
}

@Composable
private fun UserMessageBubble(text: String) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Surface(
            modifier = Modifier.widthIn(max = 320.dp).testTag("user_message"),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 6.dp, bottomStart = 18.dp),
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun AssistantMessage(
    message: ChatMessage,
    session: Session,
    isLastMessage: Boolean,
    isGenerating: Boolean,
    answersEnabled: Boolean,
    onRetry: () -> Unit,
    onSubmitAnswer: (LearningQuestion, List<String>, String, String) -> Unit,
    onShowPlan: () -> Unit,
    onShowNotes: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val streaming = message.status == MessageStatus.STREAMING
    val parseMode = when (message.status) {
        MessageStatus.COMPLETE -> ParseMode.COMPLETE
        MessageStatus.STREAMING -> ParseMode.STREAMING
        MessageStatus.ERROR, MessageStatus.STOPPED -> ParseMode.INTERRUPTED
    }
    val parsed = remember(message.content, parseMode) { MessageParser.parse(message.content, parseMode) }

    // 0 = 跟随默认（思考中自动展开），1 = 用户收起，2 = 用户展开
    var reasoningChoice by rememberSaveable(message.id) { mutableStateOf(0) }
    val autoExpandReasoning = streaming && message.content.isBlank() && message.reasoning.isNotBlank()
    val reasoningExpanded = when (reasoningChoice) {
        1 -> false
        2 -> true
        else -> autoExpandReasoning
    }

    Column(modifier = Modifier.fillMaxWidth().testTag("assistant_message")) {
        // 头像只作为内容上方的一枚小标识，不再占据左侧列宽：正文、题卡与底部输入栏左右对称居中。
        Row(
            modifier = Modifier.padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AssistantAvatar()
            Spacer(Modifier.width(8.dp))
            Text(
                text = "理阶 AI 助手",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
            if (message.reasoning.isNotBlank()) {
                ReasoningSection(
                    reasoning = message.reasoning,
                    expanded = reasoningExpanded,
                    thinking = streaming && message.content.isBlank(),
                    onToggle = { reasoningChoice = if (reasoningExpanded) 1 else 2 },
                )
                Spacer(Modifier.height(8.dp))
            }

            if (parsed.segments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    parsed.segments.forEach { segment ->
                        when (segment) {
                            is MessageSegment.Markdown -> MarkdownText(
                                markdown = segment.markdown,
                                fontSize = 16.sp,
                                lineHeightMultiplier = 1.4f,
                            )

                            is MessageSegment.QuestionCard -> {
                                val question = segment.question
                                val answer = session.answers[question.id]
                                val shortFeedback = question.kind == QuestionKind.SHORT && answer != null &&
                                    SessionAnalysis.isShortFeedbackReceived(session, answer)
                                QuestionCard(
                                    question = question,
                                    answer = answer,
                                    shortFeedbackReceived = shortFeedback,
                                    enabled = answersEnabled,
                                    isGenerating = isGenerating,
                                    onSubmit = onSubmitAnswer,
                                )
                            }

                            is MessageSegment.PlanNotice -> {
                                if (session.mode == SessionMode.LEARN) {
                                    NoticeCard(
                                        icon = Icons.Default.List,
                                        title = "学习计划已更新",
                                        subtitle = "共 ${segment.plan.steps.size} 步 · 点击查看完整计划",
                                        onClick = onShowPlan,
                                        testTag = "plan_notice",
                                        container = colors.primaryContainer.copy(alpha = 0.7f),
                                    )
                                }
                            }

                            is MessageSegment.NotesNotice -> NoticeCard(
                                icon = Icons.Default.Star,
                                title = "知识要点已保存",
                                subtitle = "共 ${segment.points.size} 条 · 点击查看本课要点",
                                onClick = onShowNotes,
                                testTag = "notes_notice",
                                container = colors.secondaryContainer.copy(alpha = 0.7f),
                            )

                            is MessageSegment.InvalidBlock -> InvalidBlockView(segment)

                            is MessageSegment.PendingBlock -> PendingBlockRow(
                                label = segment.label,
                                streaming = streaming,
                            )
                        }
                    }
                }
            } else if (streaming && message.reasoning.isBlank()) {
                TypingIndicator()
            }

            when (message.status) {
                MessageStatus.ERROR -> {
                    Spacer(Modifier.height(8.dp))
                    ErrorCard(
                        message = message.error ?: "生成失败，请重试。",
                        showRetry = isLastMessage,
                        retryEnabled = !isGenerating,
                        onRetry = onRetry,
                    )
                }

                MessageStatus.STOPPED -> {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "已停止生成",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                else -> Unit
            }
    }
}

@Composable
private fun AssistantAvatar() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(colors.primary)
            .semantics { contentDescription = "理阶 AI 助手" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "理",
            color = colors.onPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ReasoningSection(
    reasoning: String,
    expanded: Boolean,
    thinking: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(horizontal = 2.dp, vertical = 6.dp)
                .testTag("reasoning_toggle"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "思考过程",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
            if (thinking) {
                Text(
                    text = " · 思考中…",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "收起思考过程" else "展开思考过程",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
            ) {
                MarkdownText(
                    markdown = reasoning,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    textColor = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeightMultiplier = 1.35f,
                    throttleMs = 80L,
                )
            }
        }
    }
}

@Composable
private fun NoticeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    container: Color,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = container,
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PendingBlockRow(label: String, streaming: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().testTag("pending_block"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (streaming) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 1.5.dp,
                color = colors.primary,
            )
        } else {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun InvalidBlockView(block: MessageSegment.InvalidBlock) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = colors.error,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "这段结构化内容格式异常，已按原文显示",
                style = MaterialTheme.typography.labelMedium,
                color = colors.error,
            )
        }
        Spacer(Modifier.height(6.dp))
        MarkdownText(
            markdown = wrapAsCodeBlock(block.rawBlock),
            fontSize = 13.sp,
            lineHeightMultiplier = 1.3f,
            throttleMs = 0L,
        )
    }
}

@Composable
private fun TypingIndicator() {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("typing_indicator"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = colors.primary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "正在思考…",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorCard(
    message: String,
    showRetry: Boolean,
    retryEnabled: Boolean,
    onRetry: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("error_card"),
        shape = RoundedCornerShape(14.dp),
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = colors.onErrorContainer,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "生成失败",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(text = message, style = MaterialTheme.typography.bodySmall)
            if (showRetry) {
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = onRetry,
                    enabled = retryEnabled,
                    modifier = Modifier.testTag("chat_retry"),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colors.onErrorContainer,
                        disabledContentColor = colors.onErrorContainer.copy(alpha = 0.5f),
                    ),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("重试", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PlanDialog(plan: LearningPlan?, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("学习计划") },
        text = {
            if (plan == null || plan.steps.isEmpty()) {
                Text(
                    text = "还没有学习计划。完成摸底后，AI 会用 lh-plan 制定学习计划。",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    plan.steps.forEachIndexed { index, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            StepStatusBadge(status = step.status)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${step.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                )
                                Text(
                                    text = when (step.status) {
                                        PlanStatus.DONE -> "已完成"
                                        PlanStatus.ACTIVE -> "进行中"
                                        PlanStatus.PENDING -> "待学习"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (step.status) {
                                        PlanStatus.ACTIVE -> colors.primary
                                        else -> colors.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

@Composable
private fun StepStatusBadge(status: PlanStatus) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    when (status) {
        PlanStatus.DONE -> Box(
            modifier = Modifier.size(22.dp).clip(CircleShape).background(extended.correctContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "已完成",
                tint = extended.correct,
                modifier = Modifier.size(14.dp),
            )
        }

        PlanStatus.ACTIVE -> Box(
            modifier = Modifier.size(22.dp).clip(CircleShape).background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "进行中",
                tint = colors.onPrimary,
                modifier = Modifier.size(14.dp),
            )
        }

        PlanStatus.PENDING -> Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(colors.outline))
        }
    }
}

@Composable
private fun NotesDialog(notes: List<NotePoint>, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("本课知识要点") },
        text = {
            if (notes.isEmpty()) {
                Text(
                    text = "本课还没有生成知识要点。完成学习节点或课程结束时，AI 会自动整理要点。",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    notes.forEach { note ->
                        Column {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(4.dp))
                            MarkdownText(
                                markdown = note.content,
                                fontSize = 14.sp,
                                throttleMs = 0L,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}
