package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.StudyOverrides

// ---------------------------------------------------------------------------
// 自评对话框（ReviewScreen 规格与 ChatScreen 共用）
// ---------------------------------------------------------------------------

/** 自评选项：4 档 + 来自 FSRS preview 的下次日期。 */
internal data class ReviewRatingChoice(
    val rating: Int,
    val label: String,
    val hint: String,
    val nextDueDay: String?,
)

/**
 * 完成并自评对话框：4 档评分（忘记/模糊/记得/轻松）+ 各档“下次 YYYY-MM-DD”预览 + 建议预选。
 * - 至少作答一题才能提交（0 题时选项与确认禁用，并显示提示）；
 * - 预选来自答题表现（[suggestedRating]），用户可改选；
 * - 确认按钮回调 [onConfirm]；重复提交由上层防抖（[submitting]）。
 */
@Composable
internal fun ReviewRatingDialog(
    title: String,
    answeredCount: Int,
    targetCount: Int,
    choices: List<ReviewRatingChoice>,
    suggestedRating: Int?,
    submitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val canAnswer = answeredCount > 0
    var selected by rememberSaveable(title, suggestedRating, canAnswer) { mutableStateOf(suggestedRating) }
    val canSubmit = canAnswer && selected != null && !submitting

    AlertDialog(
        modifier = Modifier.testTag("review_rating_dialog"),
        onDismissRequest = { if (!submitting) onDismiss() },
        title = {
            Column {
                Text("完成并自评", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "「$title」",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = if (targetCount > 0) {
                        "已作答 $answeredCount / 目标 $targetCount 题"
                    } else {
                        "已作答 $answeredCount 题"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    modifier = Modifier.testTag("review_rating_progress"),
                )
                Spacer(Modifier.height(6.dp))
                when {
                    !canAnswer -> InfoBanner(
                        text = "至少作答一题后才能完成自评；可先关闭本框继续作答，完成后随时再点「完成并自评」。",
                        icon = Icons.Default.Info,
                        modifier = Modifier.testTag("review_rating_need_answer"),
                    )

                    suggestedRating != null -> Text(
                        text = "已根据答题表现预选「${ratingLabel(suggestedRating)}」，可改选；下次复习日期随评分自动计算（FSRS-6）。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                        modifier = Modifier.testTag("review_rating_suggestion"),
                    )
                }
                Spacer(Modifier.height(8.dp))
                choices.forEach { choice ->
                    val isSelected = selected == choice.rating
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .selectable(
                                selected = isSelected,
                                enabled = canAnswer && !submitting,
                                role = Role.RadioButton,
                                onClick = { selected = choice.rating },
                            )
                            .padding(vertical = 4.dp)
                            .testTag("review_rating_${choice.rating}"),
                        verticalAlignment = Alignment.Top,
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                            enabled = canAnswer && !submitting,
                        )
                        Spacer(Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "下次：${choice.nextDueDay ?: "—"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                                    modifier = Modifier.testTag("review_rating_next_${choice.rating}"),
                                )
                            }
                            Text(
                                text = choice.hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    if (choice.rating != choices.lastOrNull()?.rating) {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Surface(color = colors.outlineVariant, modifier = Modifier.fillMaxWidth().height(1.dp)) {}
                        }
                    }
                }
                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    InfoBanner(
                        text = errorMessage,
                        icon = Icons.Default.Info,
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                        modifier = Modifier.testTag("review_rating_error"),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selected?.let(onConfirm) },
                enabled = canSubmit,
                modifier = Modifier.testTag("review_rating_confirm"),
            ) {
                Text(if (submitting) "保存中…" else "完成自评")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !submitting,
                modifier = Modifier.testTag("review_rating_cancel"),
            ) {
                Text("取消")
            }
        },
    )
}

// ---------------------------------------------------------------------------
// 题量步进器 / 选项行（弹窗内不使用键盘输入与下拉弹层：360dp 更友好，也避免 Robolectric 下
// AlertDialog 内文本输入框/弹层导致 Compose 永不 idle 的问题）
// ---------------------------------------------------------------------------

/** 数字步进器：− 值 +（范围 1..10）。 */
@Composable
private fun CountStepper(
    count: Int,
    onCountChange: (Int) -> Unit,
    valueTag: String,
    decTag: String,
    incTag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = { onCountChange((count - 1).coerceAtLeast(1)) },
            enabled = count > 1,
            modifier = Modifier
                .height(40.dp)
                .testTag(decTag)
                .semantics { contentDescription = "减少题量" },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        ) {
            Text("−", style = MaterialTheme.typography.titleMedium, fontSize = 18.sp)
        }
        Text(
            text = "$count 题",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp).testTag(valueTag),
        )
        OutlinedButton(
            onClick = { onCountChange((count + 1).coerceAtMost(10)) },
            enabled = count < 10,
            modifier = Modifier
                .height(40.dp)
                .testTag(incTag)
                .semantics { contentDescription = "增加题量" },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        ) {
            Text("+", style = MaterialTheme.typography.titleMedium, fontSize = 18.sp)
        }
    }
}

/** 单选行：难度/题量模式等。 */
@Composable
private fun ChoiceRow(
    label: String,
    hint: String?,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) colors.primary else colors.onSurface,
            )
            if (!hint.isNullOrBlank()) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

/** 小选择片：题量“跟随全局 / 自定义”。 */
@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// 开始本次复习（临时覆盖题量/难度）
// ---------------------------------------------------------------------------

/**
 * 开始本次复习对话框：题量（步进器 1..10）+ 难度（单选 4 档）。
 * 默认值取该知识点单点设置，其次全局默认；仅本次会话生效。
 * 确认时把当前选择的题量与难度作为 [StudyOverrides] 传给上层（单次复习只有一个知识点，
 * 因此等价于“本次统一覆盖”且不影响其他知识点）。
 */
@Composable
internal fun ReviewStartDialog(
    item: ReviewItem,
    settings: ReviewSettings,
    onDismiss: () -> Unit,
    onConfirm: (StudyOverrides) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val override = settings.overrides[item.id]
    val defaultCount = (override?.questionCount ?: settings.quiz.perPointCount).coerceIn(1, 10)
    val defaultDifficulty = override?.difficulty ?: settings.quiz.difficulty
    var count by rememberSaveable(item.id) { mutableStateOf(defaultCount) }
    var difficultyName by rememberSaveable(item.id) { mutableStateOf(defaultDifficulty.name) }
    val selectedDifficulty = Difficulty.entries.firstOrNull { it.name == difficultyName } ?: defaultDifficulty
    val sourceHint = buildList {
        if (override?.questionCount != null) add("题量来自该知识点的单点设置")
        if (override?.difficulty != null) add("难度来自该知识点的单点设置")
    }.let { parts ->
        if (parts.isEmpty()) {
            "默认跟随全局设置（${settings.quiz.perPointCount} 题 · ${settings.quiz.difficulty.label}）；仅本次会话生效。"
        } else {
            "默认${parts.joinToString("、")}；其余跟随全局（${settings.quiz.perPointCount} 题 · ${settings.quiz.difficulty.label}）；仅本次会话生效。"
        }
    }

    AlertDialog(
        modifier = Modifier.testTag("review_start_dialog"),
        onDismissRequest = onDismiss,
        title = { Text("开始本次复习") },
        text = {
            Column(modifier = Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState())) {
                Text(
                    text = "「${item.title}」",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = sourceHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("review_start_default_hint"),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "题量（本次）",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                CountStepper(
                    count = count,
                    onCountChange = { count = it },
                    valueTag = "review_start_count",
                    decTag = "review_start_count_dec",
                    incTag = "review_start_count_inc",
                )
                Text(
                    text = "1–10 题；仅本次会话生效",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "难度（本次）",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Difficulty.entries.forEach { difficulty ->
                    ChoiceRow(
                        label = difficulty.label,
                        hint = difficultyHint(difficulty),
                        selected = difficulty == selectedDifficulty,
                        onClick = { difficultyName = difficulty.name },
                        tag = "review_start_difficulty_${difficulty.wire}",
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(StudyOverrides(perPointCount = count, difficulty = selectedDifficulty))
                },
                modifier = Modifier.testTag("review_start_confirm"),
            ) {
                Text("开始复习")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("review_start_cancel"),
            ) {
                Text("取消")
            }
        },
    )
}

// ---------------------------------------------------------------------------
// 单点题量/难度设置
// ---------------------------------------------------------------------------

/**
 * 某知识点的单点覆盖：
 * - 题量：跟随全局（全局默认 N 题）或自定义 1..10 题（步进器）；
 * - 难度：跟随全局（当前全局难度）或 4 档单选；
 * 保存时传 `Override`；都为跟随全局时传 null（清除单点设置）。弹窗内不使用键盘输入/下拉弹层。
 */
@Composable
internal fun ReviewOverrideDialog(
    item: ReviewItem,
    settings: ReviewSettings,
    onDismiss: () -> Unit,
    onSave: (Override?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val existing = settings.overrides[item.id]
    var customCount by rememberSaveable(item.id) { mutableStateOf(existing?.questionCount != null) }
    var count by rememberSaveable(item.id) {
        mutableStateOf((existing?.questionCount ?: settings.quiz.perPointCount).coerceIn(1, 10))
    }
    var difficultyName by rememberSaveable(item.id) { mutableStateOf(existing?.difficulty?.name.orEmpty()) }
    val chosenDifficulty = Difficulty.entries.firstOrNull { it.name == difficultyName }

    fun buildOverride(): Override? {
        val pickedCount = if (customCount) count else null
        return if (pickedCount == null && chosenDifficulty == null) {
            null
        } else {
            Override(questionCount = pickedCount, difficulty = chosenDifficulty)
        }
    }

    AlertDialog(
        modifier = Modifier.testTag("review_override_dialog"),
        onDismissRequest = onDismiss,
        title = { Text("题量与难度设置") },
        text = {
            Column(modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                Text(
                    text = "「${item.title}」",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "单点设置优先于全局默认，只影响该知识点的练习与复习；学习会话的摸底/检查仍使用全局或本次设置。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "题量（每个知识点）",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChoiceChip(
                        label = "跟随全局（${settings.quiz.perPointCount} 题）",
                        selected = !customCount,
                        onClick = { customCount = false },
                        tag = "review_override_count_follow",
                        modifier = Modifier.weight(1f),
                    )
                    ChoiceChip(
                        label = "自定义",
                        selected = customCount,
                        onClick = { customCount = true },
                        tag = "review_override_count_custom",
                        modifier = Modifier.weight(1f),
                    )
                }
                if (customCount) {
                    Spacer(Modifier.height(6.dp))
                    CountStepper(
                        count = count,
                        onCountChange = { count = it },
                        valueTag = "review_override_count",
                        decTag = "review_override_count_dec",
                        incTag = "review_override_count_inc",
                    )
                    Text(
                        text = "1–10 题",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "难度",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                ChoiceRow(
                    label = "跟随全局（${settings.quiz.difficulty.label}）",
                    hint = "不覆盖难度",
                    selected = chosenDifficulty == null,
                    onClick = { difficultyName = "" },
                    tag = "review_override_difficulty_follow",
                )
                Difficulty.entries.forEach { difficulty ->
                    ChoiceRow(
                        label = difficulty.label,
                        hint = difficultyHint(difficulty),
                        selected = chosenDifficulty == difficulty,
                        onClick = { difficultyName = difficulty.name },
                        tag = "review_override_difficulty_${difficulty.wire}",
                    )
                }
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(
                    onClick = { onSave(null) },
                    enabled = existing != null,
                    modifier = Modifier.testTag("review_override_clear"),
                ) {
                    Text("清除单点设置")
                }
                TextButton(
                    onClick = { onSave(buildOverride()) },
                    modifier = Modifier.testTag("review_override_save"),
                ) {
                    Text("保存")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("review_override_cancel"),
            ) {
                Text("取消")
            }
        },
    )
}

/** 难度语义短说明（与 SPEC §5.2 一致，用于选择器与设置说明）。 */
internal fun difficultyHint(difficulty: Difficulty): String = when (difficulty) {
    Difficulty.ADAPTIVE -> "按表现自动调节"
    Difficulty.BASIC -> "直接回忆与单步理解"
    Difficulty.STANDARD -> "理解与应用，1–2 步推理"
    Difficulty.CHALLENGE -> "多步应用与迁移，易混概念辨别"
}
