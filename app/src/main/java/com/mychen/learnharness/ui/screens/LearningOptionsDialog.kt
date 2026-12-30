package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.ui.components.LearnAlertDialog
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnSwitch
import com.mychen.learnharness.ui.components.QuizOverrideDraft
import com.mychen.learnharness.ui.components.QuizOverrideDraftSaver
import com.mychen.learnharness.ui.components.QuizOverridesSection
import com.mychen.learnharness.ui.components.errors
import com.mychen.learnharness.ui.theme.LearnIcons

/**
 * 隐藏菜单里的「本次学习选项」：参考已学知识要点 + 本次出题设置（摸底/检查题量、难度）。
 * 只影响接下来通过新入口开始的学习；取消不保存，保存后新会话才使用。
 */
@Composable
fun LearningOptionsDialog(
    noteCount: Int,
    useNotes: Boolean,
    quizDefaults: QuizPrefs,
    overrides: Map<String, Override>,
    initialDraft: QuizOverrideDraft,
    onApply: (useNotes: Boolean, draft: QuizOverrideDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val notesAvailable = noteCount > 0
    var draft by rememberSaveable(stateSaver = QuizOverrideDraftSaver) { mutableStateOf(initialDraft) }
    var useNotesDraft by rememberSaveable { mutableStateOf(useNotes) }
    var expanded by rememberSaveable { mutableStateOf(true) }
    var submitError by rememberSaveable { mutableStateOf("") }
    var showHelp by rememberSaveable { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 720.dp)
                    .testTag("learning_options_dialog"),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh,
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "本次学习选项",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        LearnIconButton(
                            icon = LearnIcons.Info,
                            contentDescription = "本次学习选项说明",
                            onClick = { showHelp = true },
                            modifier = Modifier.testTag("learning_options_help"),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
            "共 $noteCount 条要点会带入本次学习，老师会按需参考"
                                    } else {
                                        "暂无已学要点；完成学习后会自动出现在这里"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            LearnSwitch(
                                checked = notesAvailable && useNotesDraft,
                                onCheckedChange = {
                                    useNotesDraft = it
                                    submitError = ""
                                },
                                enabled = notesAvailable,
                                modifier = Modifier
                                    .testTag("learning_options_use_notes")
                                    .semantics { contentDescription = "参考已学知识要点" },
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        QuizOverridesSection(
                            practice = false,
                            hasSelectedNotes = false,
                            selectedNoteIds = emptyList(),
                            draft = draft,
                            onDraftChange = { draft = it },
                            quiz = quizDefaults,
                            overrides = overrides,
                            expanded = expanded,
                            onExpandedChange = { expanded = it },
                            submitError = submitError,
                            onClearSubmitError = { submitError = "" },
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("learning_options_cancel"),
                        ) {
                            Text("取消")
                        }
                        Spacer(Modifier.weight(1f))
                        LearnButton(
                            onClick = {
                                val errors = draft.errors(practice = false, hasSelectedNotes = false)
                                if (errors.hasAny) {
                                    submitError = "请先修正出题设置中的输入"
                                    expanded = true
                                } else {
                                    submitError = ""
                                    onApply(notesAvailable && useNotesDraft, draft)
                                }
                            },
                            modifier = Modifier.testTag("learning_options_apply"),
                        ) {
                            Text("保存")
                        }
                    }
                }
            }
        }
    }

    if (showHelp) {
        LearningOptionsHelpDialog(onDismiss = { showHelp = false })
    }
}

/** 「本次学习选项」的说明弹窗：原先铺在弹窗顶部的解释文字收进信息按钮。 */
@Composable
private fun LearningOptionsHelpDialog(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val notes = listOf(
        "只影响接下来开始的新学习；保存后生效，可随时从菜单回来调整。",
            "「参考已学知识要点」关闭后，本次学习不会带入已学要点；开启时老师会按需参考。",
        "出题设置留空即跟随默认；本次覆盖只影响当前新会话，不会修改全局或知识点的单点设置。要长期生效请到「设置 → 出题与复习」。",
    )
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("learning_options_help_dialog"),
        title = { Text("本次学习选项说明", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
