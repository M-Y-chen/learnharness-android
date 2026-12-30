package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.ui.theme.LearnIcons

/**
 * 「出题设置（本次）」折叠区的草稿状态（全部为空 = 跟随默认）。
 * 由「本次学习选项」弹窗或练习设置页保存，作为“本次覆盖”传给 startLearning/startPractice；
 * 只影响本次会话，不修改全局或单点设置。
 */
data class QuizOverrideDraft(
    val probeText: String = "",
    val checkText: String = "",
    val perPointText: String = "",
    val practiceText: String = "",
    /** 空串 = 跟随默认；否则为 [Difficulty.name]。 */
    val difficultyName: String = "",
) {
    val difficulty: Difficulty? get() = Difficulty.entries.firstOrNull { it.name == difficultyName }

    val hasAnyOverride: Boolean
        get() = probeText.isNotBlank() || checkText.isNotBlank() || perPointText.isNotBlank() ||
            practiceText.isNotBlank() || difficulty != null

    companion object {
        val EMPTY = QuizOverrideDraft()
    }
}

/** rememberSaveable 用的 Saver：切换 tab 后保留本次出题草稿。 */
val QuizOverrideDraftSaver = listSaver<QuizOverrideDraft, String>(
    save = { listOf(it.probeText, it.checkText, it.perPointText, it.practiceText, it.difficultyName) },
    restore = { values ->
        if (values.size >= 5) {
            QuizOverrideDraft(values[0], values[1], values[2], values[3], values[4])
        } else {
            QuizOverrideDraft.EMPTY
        }
    },
)

internal fun StudyOverrides.isEmptyOverride(): Boolean =
    difficulty == null && probeCount == null && checkCount == null && perPointCount == null && practiceCount == null

/** 学习会话本次覆盖：仅摸底、每步检查、难度（学习不使用题量单点覆盖）。 */
internal fun QuizOverrideDraft.learningOverrides(): StudyOverrides = StudyOverrides(
    difficulty = difficulty,
    probeCount = probeText.trim().toIntOrNull(),
    checkCount = checkText.trim().toIntOrNull(),
)

/**
 * 练习会话本次覆盖：
 * - 已选知识要点 → 统一每知识点题量 + 难度（不传 practiceCount）；
 * - 未选要点 → 总题量 + 难度（不传 perPointCount）。
 */
internal fun QuizOverrideDraft.practiceOverrides(hasSelectedNotes: Boolean): StudyOverrides =
    if (hasSelectedNotes) {
        StudyOverrides(
            difficulty = difficulty,
            perPointCount = perPointText.trim().toIntOrNull(),
        )
    } else {
        StudyOverrides(
            difficulty = difficulty,
            practiceCount = practiceText.trim().toIntOrNull(),
        )
    }

/** 各字段校验错误（空 = 跟随默认，合法）。仅当前模式相关字段会产生错误。 */
internal data class QuizOverrideErrors(
    val probe: String = "",
    val check: String = "",
    val perPoint: String = "",
    val practice: String = "",
) {
    val hasAny: Boolean get() = probe.isNotEmpty() || check.isNotEmpty() || perPoint.isNotEmpty() || practice.isNotEmpty()
}

private fun optionalRangeError(text: String, range: IntRange): String {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return ""
    val value = trimmed.toIntOrNull()
    return if (value != null && value in range) "" else "请输入 ${range.first}–${range.last} 的整数"
}

internal fun QuizOverrideDraft.errors(practice: Boolean, hasSelectedNotes: Boolean): QuizOverrideErrors =
    if (practice) {
        if (hasSelectedNotes) {
            QuizOverrideErrors(perPoint = optionalRangeError(perPointText, 1..10))
        } else {
            QuizOverrideErrors(practice = optionalRangeError(practiceText, 1..20))
        }
    } else {
        QuizOverrideErrors(
            probe = optionalRangeError(probeText, 1..8),
            check = optionalRangeError(checkText, 1..5),
        )
    }

private fun noteItemId(noteId: String): String = "android:note:$noteId"

/**
 * 「出题设置（本次）」折叠区（本次学习选项弹窗 / 练习设置页共用）。
 * - 默认收起，标题行摘要显示当前生效的本次设置（或“跟随默认”）；
 * - 展开后：难度、题量字段；留空字段跟随默认（学习跟全局；练习选了要点时跟各要点单点/全局）；
 * - 「重置为默认」清空全部本次覆盖；校验错误就地显示，开始会话按钮由上层页面阻断。
 */
@Composable
internal fun QuizOverridesSection(
    practice: Boolean,
    hasSelectedNotes: Boolean,
    selectedNoteIds: List<String>,
    draft: QuizOverrideDraft,
    onDraftChange: (QuizOverrideDraft) -> Unit,
    quiz: QuizPrefs,
    overrides: Map<String, Override>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    submitError: String,
    onClearSubmitError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var difficultyMenuOpen by remember { mutableStateOf(false) }
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val errors = draft.errors(practice, hasSelectedNotes)

    // 练习选要点时：每知识点默认可能来自该要点的单点覆盖；未选要点/学习则来自全局。
    val countDefaults = if (practice && hasSelectedNotes) {
        selectedNoteIds.map { overrides[noteItemId(it)]?.questionCount ?: quiz.perPointCount }.distinct()
    } else {
        emptyList()
    }
    val diffDefaults = if (practice && hasSelectedNotes) {
        selectedNoteIds.map { overrides[noteItemId(it)]?.difficulty ?: quiz.difficulty }.distinct()
    } else {
        emptyList()
    }
    val perPointDefaultLabel = when {
        countDefaults.isEmpty() -> "${quiz.perPointCount} 题"
        countDefaults.size == 1 -> "${countDefaults.single()} 题"
        else -> "按各要点设置（${quiz.perPointCount} 题）"
    }
    val difficultyDefaultLabel = when {
        diffDefaults.isEmpty() -> quiz.difficulty.label
        diffDefaults.size == 1 -> diffDefaults.single().label
        else -> "按各要点设置"
    }
    val difficultyEffective = draft.difficulty?.label ?: difficultyDefaultLabel
    val summary = buildString {
        if (draft.hasAnyOverride) append("已自定义 · ") else append("跟随默认 · ")
        if (practice) {
            if (hasSelectedNotes) {
                append(if (draft.perPointText.isBlank()) "每知识点 $perPointDefaultLabel" else "每知识点 ${draft.perPointText.trim()} 题")
            } else {
                append(if (draft.practiceText.isBlank()) "自由练习 ${quiz.practiceCount} 题" else "自由练习 ${draft.practiceText.trim()} 题")
            }
        } else {
            append("摸底 ${draft.probeText.ifBlank { quiz.probeCount.toString() }} 题")
            append(" · 每步检查 ${draft.checkText.ifBlank { quiz.checkCount.toString() }} 题")
        }
        append(" · 难度 $difficultyEffective")
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onExpandedChange(!expanded) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("home_quiz_toggle"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "出题设置（本次）",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_quiz_summary"),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) LearnIcons.ChevronUp else LearnIcons.ChevronDown,
                    contentDescription = if (expanded) "收起出题设置" else "展开出题设置",
                    tint = colors.onSurfaceVariant,
                )
            }
            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 12.dp)
                        .testTag("home_quiz_section"),
                ) {
                    Text(
                        text = "难度",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { difficultyMenuOpen = true }
                                .testTag("home_quiz_difficulty"),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceContainer,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = draft.difficulty?.label ?: "跟随默认（$difficultyDefaultLabel）",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Icon(
                                    imageVector = LearnIcons.ChevronDown,
                                    contentDescription = "选择本次难度",
                                    tint = colors.onSurfaceVariant,
                                )
                            }
                        }
                        LearnDropdownMenu(
                            expanded = difficultyMenuOpen,
                            onDismissRequest = { difficultyMenuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("跟随默认（$difficultyDefaultLabel）") },
                                onClick = {
                                    onDraftChange(draft.copy(difficultyName = ""))
                                    difficultyMenuOpen = false
                                    onClearSubmitError()
                                },
                                modifier = Modifier.testTag("home_quiz_difficulty_follow"),
                            )
                            Difficulty.entries.forEach { difficulty ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(difficulty.label)
                                            Text(
                                                text = difficultyHint(difficulty),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant,
                                            )
                                        }
                                    },
                                    onClick = {
                                        onDraftChange(draft.copy(difficultyName = difficulty.name))
                                        difficultyMenuOpen = false
                                        onClearSubmitError()
                                    },
                                    modifier = Modifier.testTag("home_quiz_difficulty_${difficulty.wire}"),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    when {
                        !practice -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            QuizNumberField(
                                value = draft.probeText,
                                onValueChange = {
                                    onDraftChange(draft.copy(probeText = it))
                                    onClearSubmitError()
                                },
                                label = "摸底题量",
                                placeholder = "跟随默认：${quiz.probeCount} 题",
                                hint = "1–8 题",
                                error = errors.probe,
                                tag = "home_quiz_probe",
                                modifier = Modifier.weight(1f),
                            )
                            QuizNumberField(
                                value = draft.checkText,
                                onValueChange = {
                                    onDraftChange(draft.copy(checkText = it))
                                    onClearSubmitError()
                                },
                                label = "每步检查题量",
                                placeholder = "跟随默认：${quiz.checkCount} 题",
                                hint = "1–5 题",
                                error = errors.check,
                                tag = "home_quiz_check",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        hasSelectedNotes -> QuizNumberField(
                            value = draft.perPointText,
                            onValueChange = {
                                onDraftChange(draft.copy(perPointText = it))
                                onClearSubmitError()
                            },
                            label = "每知识点题量",
                            placeholder = "跟随默认：$perPointDefaultLabel",
                            hint = "1–10 题/知识点",
                            error = errors.perPoint,
                            tag = "home_quiz_per_point",
                            modifier = Modifier.fillMaxWidth(),
                        )

                        else -> QuizNumberField(
                            value = draft.practiceText,
                            onValueChange = {
                                onDraftChange(draft.copy(practiceText = it))
                                onClearSubmitError()
                            },
                            label = "总题量",
                            placeholder = "跟随默认：${quiz.practiceCount} 题",
                            hint = "1–20 题",
                            error = errors.practice,
                            tag = "home_quiz_practice",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LearnIconButton(
                            icon = LearnIcons.Info,
                            contentDescription = "出题设置说明",
                            onClick = { showHelp = true },
                            modifier = Modifier.testTag("home_quiz_help"),
                            tint = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = {
                                onDraftChange(QuizOverrideDraft.EMPTY)
                                onClearSubmitError()
                            },
                            enabled = draft.hasAnyOverride,
                            modifier = Modifier.testTag("home_quiz_reset"),
                        ) {
                            Text("重置为默认")
                        }
                    }
                    if (submitError.isNotEmpty()) {
                        InfoBanner(
                            text = submitError,
                            icon = LearnIcons.Info,
                            containerColor = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                            modifier = Modifier.testTag("home_quiz_error"),
                        )
                    }
                }
            }
        }
    }

    if (showHelp) {
        QuizOverridesHelpDialog(
            practice = practice,
            hasSelectedNotes = hasSelectedNotes,
            onDismiss = { showHelp = false },
        )
    }
}

/** 「出题设置（本次）」的说明弹窗：原先铺在展开区的规则文字收进信息按钮。 */
@Composable
private fun QuizOverridesHelpDialog(
    practice: Boolean,
    hasSelectedNotes: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val notes = buildList {
        add("留空即跟随默认；只影响本次会话，不会修改全局或知识点的单点设置。")
        add("本次覆盖只影响当前新会话；要长期生效请到「设置 → 出题与复习」。")
        if (practice) {
            add(
                if (hasSelectedNotes) {
                    "已选要点时按每知识点题量生效；单点设置优先于全局，未单独设置的要点跟随全局。"
                } else {
                    "未选要点时为自由练习，使用总题量。"
                },
            )
        } else {
            add("学习使用摸底题量与每步检查题量；难度可跟随默认或为本次单独选择。")
        }
        add("固定难度下不会因答对自动升档或答错降档。")
    }
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("home_quiz_help_dialog"),
        title = { Text("出题设置说明", style = MaterialTheme.typography.titleLarge) },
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

@Composable
private fun QuizNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    hint: String,
    error: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { ch -> ch.isDigit() }.take(2)) },
        modifier = modifier.testTag(tag),
        label = { Text(label) },
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        isError = error.isNotEmpty(),
        supportingText = { Text(error.ifEmpty { hint }) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
    )
}
