package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.domain.SessionProgress
import com.mychen.learnharness.domain.TimeFormat
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.components.ModeBadge
import com.mychen.learnharness.ui.components.QuizOverrideDraft
import com.mychen.learnharness.ui.components.QuizOverrideDraftSaver
import com.mychen.learnharness.ui.components.QuizOverridesSection
import com.mychen.learnharness.ui.components.errors
import com.mychen.learnharness.ui.components.isEmptyOverride
import com.mychen.learnharness.ui.components.learningOverrides
import com.mychen.learnharness.ui.components.plainText
import com.mychen.learnharness.ui.components.practiceOverrides
import com.mychen.learnharness.ui.theme.LocalLearnColors

enum class HomeMode { LEARN, PRACTICE }

/**
 * 首页（学习 tab）：品牌头部、未配置提示、学习/练习切换、各自表单与最近会话列表。
 * 表单校验在界面完成；返回 true 表示会话已创建（用于清空表单）。
 */
@Composable
fun HomeScreen(
    sessions: List<Session>,
    notes: List<NotePoint>,
    configured: Boolean,
    generatingSessionId: String?,
    onStartLearning: (goal: String, background: String, useNotes: Boolean) -> Boolean,
    onStartPractice: (topic: String, noteIds: List<String>) -> Boolean,
    onOpenSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenSettings: () -> Unit,
    /**
     * 首页品牌区账号入口（可选；为 null 时不显示，保持既有调用/测试兼容）。
     * 入口固定显示「账号」，不使用此标签，避免长昵称被截断；该参数保留用于兼容既有调用。
     */
    accountLabel: String? = null,
    onOpenAccount: (() -> Unit)? = null,
    /** 全局出题默认（来自 `review.settings.quiz`）；用于“本次设置”占位与默认值展示。 */
    quizDefaults: QuizPrefs = QuizPrefs(),
    /** 单点覆盖（`review.settings.overrides`，key 为 `android:note:<noteId>`）；练习选了要点时用于默认展示。 */
    overrides: Map<String, Override> = emptyMap(),
    /**
     * 带“本次出题覆盖”的开始会话回调（学习）。为 null 时回退到旧的 [onStartLearning]（保持既有调用/测试兼容）。
     * LearnHarnessApp 接 `viewModel.startLearning(goal, background, useNotes, overrides)`。
     */
    onStartLearningWithOverrides: ((goal: String, background: String, useNotes: Boolean, overrides: StudyOverrides?) -> Boolean)? = null,
    /** 带“本次出题覆盖”的开始会话回调（练习），回退到旧的 [onStartPractice]。 */
    onStartPracticeWithOverrides: ((topic: String, noteIds: List<String>, overrides: StudyOverrides?) -> Boolean)? = null,
    /** 当前是否使用发布者代理的「免费体验」模型；用于首页透明提示与限额说明。 */
    usingFreeTier: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    val sortedSessions = remember(sessions) { sessions.sortedByDescending { it.updatedAt } }
    val sortedNotes = remember(notes) { notes.sortedByDescending { it.updatedAt } }
    val notesAvailable = notes.isNotEmpty()

    var modeName by rememberSaveable { mutableStateOf(HomeMode.LEARN.name) }
    val mode = HomeMode.valueOf(modeName)
    var goal by rememberSaveable { mutableStateOf("") }
    var background by rememberSaveable { mutableStateOf("") }
    var goalError by rememberSaveable { mutableStateOf("") }
    var useNotes by rememberSaveable { mutableStateOf(notesAvailable) }
    var lastNotesAvailable by rememberSaveable { mutableStateOf(notesAvailable) }
    var topic by rememberSaveable { mutableStateOf("") }
    var practiceError by rememberSaveable { mutableStateOf("") }
    var practiceSelected by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var pendingDelete by remember { mutableStateOf<Session?>(null) }
    // 出题设置（本次）：草稿通过 Saver 保存，切换 tab 后仍保留；折叠状态同样保留。
    var overrideDraft by rememberSaveable(stateSaver = QuizOverrideDraftSaver) { mutableStateOf(QuizOverrideDraft.EMPTY) }
    var quizExpanded by rememberSaveable { mutableStateOf(false) }
    var quizSubmitError by rememberSaveable { mutableStateOf("") }

    // 学习/练习表单共用同一“出题设置（本次）”折叠区。
    val quizSection: @Composable () -> Unit = {
        QuizOverridesSection(
            practice = mode == HomeMode.PRACTICE,
            hasSelectedNotes = practiceSelected.isNotEmpty(),
            selectedNoteIds = practiceSelected.toList(),
            draft = overrideDraft,
            onDraftChange = { overrideDraft = it },
            quiz = quizDefaults,
            overrides = overrides,
            expanded = quizExpanded,
            onExpandedChange = { quizExpanded = it },
            submitError = quizSubmitError,
            onClearSubmitError = { quizSubmitError = "" },
        )
    }

    // 要点库发生变化时：首次出现要点默认开启“参考已学知识要点”；清理已不存在的勾选。
    LaunchedEffect(notesAvailable, notes) {
        if (notesAvailable != lastNotesAvailable) {
            if (notesAvailable) useNotes = true
            lastNotesAvailable = notesAvailable
        }
        val validIds = notes.map { it.id }.toSet()
        if (practiceSelected.any { it !in validIds }) {
            practiceSelected = ArrayList(practiceSelected.filter { it in validIds })
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 28.dp),
    ) {
        // 品牌头部：有意设计成两行品牌区——第一行 LearnHarness（单行不折行），
        // 第二行「非官方二创版」琥珀徽标，其下 tagline；整个品牌区提供完整显示名的无障碍描述。
        // 账号入口固定显示「账号」，不展示可能被截断的长昵称。
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(extended.brandGradient)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "LH",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "LearnHarness 非官方二创版" },
            ) {
                Text(
                    text = "LearnHarness",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = Color(0xFFF59E0B),
                    contentColor = Color(0xFF111827),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "非官方二创版",
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = Color(0xFF111827),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "一步一步，把知识真正学会",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (onOpenAccount != null) {
                TextButton(
                    onClick = onOpenAccount,
                    modifier = Modifier.testTag("home_account"),
                ) {
                    Text(
                        text = "账号",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (!configured) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
                        Text(
                            text = "尚未配置模型服务",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "填写 Base URL、模型名与 API Key 后即可开始学习。",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_open_settings"),
                    ) {
                        Text(
                            text = "去设置",
                            color = colors.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (configured && usingFreeTier) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("home_free_tier_notice"),
                shape = RoundedCornerShape(14.dp),
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "免费体验已启用（智谱 GLM，经发布者代理）· 每日有限额；可在设置中改用你自己的 Key。",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        ModeToggle(selected = mode, onSelect = { modeName = it.name })

        Spacer(Modifier.height(16.dp))

        when (mode) {
            HomeMode.LEARN -> {
                OutlinedTextField(
                    value = goal,
                    onValueChange = {
                        goal = it
                        if (goalError.isNotEmpty()) goalError = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("home_goal_input"),
                    label = { Text("学习目标") },
                    placeholder = { Text("例如：理解贝叶斯定理，并能解决实际问题") },
                    isError = goalError.isNotEmpty(),
                    supportingText = {
                        Text(goalError.ifEmpty { "必填 · 想学什么、学到什么程度，越具体越好" })
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = background,
                    onValueChange = { background = it },
                    modifier = Modifier.fillMaxWidth().testTag("home_background_input"),
                    label = { Text("我的基础 / 补充说明（可选）") },
                    placeholder = { Text("例如：学过概率论基础，但公式推导不熟") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "参考已学知识要点",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                        )
                        Text(
                            text = if (notesAvailable) {
                                "共 ${notes.size} 条要点会带入本次学习，AI 会按需参考"
                            } else {
                                "还没有知识要点，完成一次学习后会自动积累"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = useNotes && notesAvailable,
                        onCheckedChange = { useNotes = it },
                        enabled = notesAvailable,
                        modifier = Modifier
                            .testTag("home_use_notes")
                            .semantics { contentDescription = "参考已学知识要点" },
                    )
                }
                Spacer(Modifier.height(16.dp))
                quizSection()
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (goal.isBlank()) {
                            goalError = "请输入学习目标"
                        } else {
                            val overrideErrors = overrideDraft.errors(practice = false, hasSelectedNotes = false)
                            if (overrideErrors.hasAny) {
                                quizSubmitError = "请先修正出题设置中的输入"
                                quizExpanded = true
                            } else {
                                goalError = ""
                                quizSubmitError = ""
                                val rawOverrides = overrideDraft.learningOverrides()
                                val studyOverrides = if (rawOverrides.isEmptyOverride()) null else rawOverrides
                                val started = onStartLearningWithOverrides
                                    ?.invoke(goal, background, useNotes && notesAvailable, studyOverrides)
                                    ?: onStartLearning(goal, background, useNotes && notesAvailable)
                                if (started) {
                                    goal = ""
                                    background = ""
                                    goalError = ""
                                    overrideDraft = QuizOverrideDraft.EMPTY
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("home_start_learning"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("开始学习", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            HomeMode.PRACTICE -> {
                OutlinedTextField(
                    value = topic,
                    onValueChange = {
                        topic = it
                        if (practiceError.isNotEmpty()) practiceError = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("home_topic_input"),
                    label = { Text("练习主题（可选）") },
                    placeholder = { Text("例如：贝叶斯公式的应用") },
                    isError = practiceError.isNotEmpty(),
                    supportingText = {
                        Text(practiceError.ifEmpty { "填写主题，或在下方勾选知识要点（至少一项）" })
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(10.dp))

                if (notesAvailable) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "选择知识要点",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        if (practiceSelected.isNotEmpty()) {
                            Text(
                                text = "已选 ${practiceSelected.size} 条",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                            )
                            TextButton(
                                onClick = { practiceSelected = ArrayList() },
                                modifier = Modifier.testTag("home_practice_clear"),
                            ) {
                                Text("清空")
                            }
                        }
                    }
                    sortedNotes.forEach { note ->
                        val checked = note.id in practiceSelected
                        val rowShape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                    onValueChange = { nowChecked ->
                                        practiceSelected = ArrayList(practiceSelected).also { list ->
                                            if (nowChecked) {
                                                if (note.id !in list) list.add(note.id)
                                            } else {
                                                list.remove(note.id)
                                            }
                                        }
                                        if (practiceError.isNotEmpty()) practiceError = ""
                                    },
                                )
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "来自：${note.sessionTitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = plainText(note.content),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                } else {
                    InfoBanner(
                        text = "还没有知识要点：可以先完成一次学习，或只填写练习主题开始练习。",
                    )
                    Spacer(Modifier.height(6.dp))
                }

                Spacer(Modifier.height(12.dp))
                quizSection()
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (topic.isBlank() && practiceSelected.isEmpty()) {
                            practiceError = "请输入练习主题，或至少选择一条知识要点"
                        } else {
                            val hasSelectedNotes = practiceSelected.isNotEmpty()
                            val overrideErrors = overrideDraft.errors(practice = true, hasSelectedNotes = hasSelectedNotes)
                            if (overrideErrors.hasAny) {
                                quizSubmitError = "请先修正出题设置中的输入"
                                quizExpanded = true
                            } else {
                                practiceError = ""
                                quizSubmitError = ""
                                val rawOverrides = overrideDraft.practiceOverrides(hasSelectedNotes)
                                val studyOverrides = if (rawOverrides.isEmptyOverride()) null else rawOverrides
                                val started = onStartPracticeWithOverrides
                                    ?.invoke(topic, practiceSelected.toList(), studyOverrides)
                                    ?: onStartPractice(topic, practiceSelected.toList())
                                if (started) {
                                    topic = ""
                                    practiceSelected = ArrayList()
                                    practiceError = ""
                                    overrideDraft = QuizOverrideDraft.EMPTY
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("home_start_practice"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("开始练习", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "最近会话",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.weight(1f))
            if (sortedSessions.isNotEmpty()) {
                Text(
                    text = "共 ${sortedSessions.size} 个",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        if (sortedSessions.isEmpty()) {
            EmptyState(
                icon = Icons.Default.Edit,
                title = "还没有学习记录",
                message = "在上方输入学习目标或练习主题，开始你的第一课。",
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sortedSessions.forEach { session ->
                    SessionCard(
                        session = session,
                        generating = generatingSessionId == session.id,
                        onClick = { onOpenSession(session.id) },
                        onDeleteRequest = { pendingDelete = session },
                    )
                }
            }
        }
    }

    pendingDelete?.let { session ->
        ConfirmDialog(
            title = "删除会话？",
            text = "删除「${session.title}」后，该会话的消息以及它生成的知识要点都会一并删除，且无法恢复。",
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                onDeleteSession(session.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun ModeToggle(selected: HomeMode, onSelect: (HomeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            HomeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                val label = if (mode == HomeMode.LEARN) "学习" else "练习"
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(mode) },
                        )
                        .testTag(if (mode == HomeMode.LEARN) "home_mode_learn" else "home_mode_practice"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) colors.primary else Color.Transparent,
                    contentColor = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SessionCard(
    session: Session,
    generating: Boolean,
    onClick: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onDeleteRequest)
            .testTag("session_card_${session.id}"),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ModeBadge(session.mode)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = TimeFormat.formatUpdatedAt(session.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (generating) {
                        Spacer(Modifier.width(8.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(11.dp),
                            strokeWidth = 1.5.dp,
                            color = colors.primary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "生成中",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = SessionProgress.subtitle(session),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "会话更多操作：${session.title}",
                        tint = colors.onSurfaceVariant,
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("删除会话") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onDeleteRequest()
                        },
                    )
                }
            }
        }
    }
}

/** 供其他页面复用：可点击的设置跳转入口（保留以便后续扩展）。 */
@Composable
internal fun SettingsLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier.clickable(onClick = onClick).padding(4.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}
