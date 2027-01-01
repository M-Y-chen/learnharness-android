package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.ui.components.LearnAlertDialog
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnCheckbox
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.MarkdownText
import com.mychen.learnharness.ui.components.QuizOverrideDraft
import com.mychen.learnharness.ui.components.QuizOverrideDraftSaver
import com.mychen.learnharness.ui.components.QuizOverridesSection
import com.mychen.learnharness.ui.components.errors
import com.mychen.learnharness.ui.components.isEmptyOverride
import com.mychen.learnharness.ui.components.practiceOverrides
import com.mychen.learnharness.ui.theme.LearnIcons

/**
 * 练习设置（从隐藏菜单进入）：主题（可选）+ 选择已学要点 + 本次出题设置。
 * 保留原首页的练习能力，但不再占用新的学习入口；练习会话开始后进入正常对话/题卡页。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeSetupScreen(
    notes: List<NotePoint>,
    configured: Boolean,
    quizDefaults: QuizPrefs,
    overrides: Map<String, Override>,
    onStartPractice: (topic: String, noteIds: List<String>, overrides: StudyOverrides?) -> Boolean,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val notesAvailable = notes.isNotEmpty()
    val sortedNotes = notes.sortedByDescending { it.updatedAt }

    var topic by rememberSaveable { mutableStateOf("") }
    var practiceSelected by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var practiceError by rememberSaveable { mutableStateOf("") }
    var overrideDraft by rememberSaveable(stateSaver = QuizOverrideDraftSaver) { mutableStateOf(QuizOverrideDraft.EMPTY) }
    var quizExpanded by rememberSaveable { mutableStateOf(false) }
    var quizSubmitError by rememberSaveable { mutableStateOf("") }
    var showHelp by rememberSaveable { mutableStateOf(false) }

    // 要点库变化时清理已不存在的勾选。
    LaunchedEffect(notes) {
        val validIds = notes.map { it.id }.toSet()
        if (practiceSelected.any { it !in validIds }) {
            practiceSelected = ArrayList(practiceSelected.filter { it in validIds })
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                LearnIconButton(
                    icon = LearnIcons.Menu,
                    contentDescription = "打开菜单",
                    onClick = onOpenMenu,
                    tint = colors.onSurface,
                    modifier = Modifier.testTag("practice_open_menu"),
                )
            },
            title = { Text("开始练习", style = MaterialTheme.typography.titleLarge, color = colors.onSurface) },
            actions = {
                LearnIconButton(
                    icon = LearnIcons.Info,
                    contentDescription = "说明",
                    onClick = { showHelp = true },
                    tint = colors.onSurface,
                    modifier = Modifier.testTag("practice_help"),
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 30.dp),
            ) {
                if (!configured) {
                    Text(
                        text = "尚未配置模型服务；请先从菜单进入「设置」完成配置。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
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
                    supportingText = if (practiceError.isNotEmpty()) {
                        { Text(practiceError) }
                    } else {
                        null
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
                        val onToggle: (Boolean) -> Unit = { nowChecked ->
                            practiceSelected = ArrayList(practiceSelected).also { list ->
                                if (nowChecked) {
                                    if (note.id !in list) list.add(note.id)
                                } else {
                                    list.remove(note.id)
                                }
                            }
                            if (practiceError.isNotEmpty()) practiceError = ""
                        }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .toggleable(
                                        value = checked,
                                        role = Role.Checkbox,
                                        onValueChange = onToggle,
                                    )
                                    .testTag("practice_note_row_${note.id}")
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LearnCheckbox(
                                    checked = checked,
                                    onCheckedChange = onToggle,
                                    modifier = Modifier.testTag("practice_note_check_${note.id}"),
                                )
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
                                    // 要点正文是 Markdown + LaTeX：用渲染后的公式预览替代原始源码，
                                    // 仍限制两行并关闭链接点击，保持列表紧凑。
                                    MarkdownText(
                                        markdown = note.content,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("practice_note_preview_${note.id}"),
                                        textColor = colors.onSurfaceVariant,
                                        fontSize = 13.sp,
                                        lineHeightMultiplier = 1.3f,
                                        throttleMs = 0L,
                                        linksClickable = false,
                                        maxLines = 2,
                                    )
                                }
                            }
                            // AndroidView（公式预览）会拦截触摸；覆盖一层透明点击层，保证点击标题、复选框
                            // 或公式预览都能切换选中。无障碍语义仍由下方 Row 的 toggleable 提供。
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(rowShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = LocalIndication.current,
                                        role = Role.Checkbox,
                                        onClick = { onToggle(!checked) },
                                    )
                                    .clearAndSetSemantics { },
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                } else {
                    Text(
                        text = "还没有已学知识要点。可以先只填主题，或完成一次学习后再回来按要点练习。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                }

                Spacer(Modifier.height(12.dp))
                LearnButton(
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
                                if (onStartPractice(topic, practiceSelected.toList(), studyOverrides)) {
                                    topic = ""
                                    practiceSelected = ArrayList()
                                    practiceError = ""
                                    overrideDraft = QuizOverrideDraft.EMPTY
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("home_start_practice"),
                ) {
                    Icon(LearnIcons.Play, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("开始练习", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(18.dp))
                QuizOverridesSection(
                    practice = true,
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
        }
    }

    if (showHelp) {
        LearnAlertDialog(
            onDismissRequest = { showHelp = false },
            modifier = Modifier.testTag("practice_help_dialog"),
            title = { Text("说明", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "围绕主题或已学要点开始练习，本次出题设置可调。\n\n" +
                        "可只填练习主题或只选知识要点，两者至少填写/选择一项。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showHelp = false },
                    modifier = Modifier.testTag("practice_help_close"),
                ) {
                    Text("知道了")
                }
            },
        )
    }
}
