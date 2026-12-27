package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.QuestionOption
import com.mychen.learnharness.domain.QuestionGrader
import com.mychen.learnharness.ui.theme.LocalLearnColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info

/**
 * 原生题卡：支持单选 / 多选 / 简答。
 *
 *  - 作答前可填写“我的思路”（可选、多行）；
 *  - 单选/多选：本地即时判分，展示对错、正确答案与解析，并锁定；答案/解析提交前不展示；
 *  - 简答：提交后显示“已提交，等待 AI 点评…”，AI 回复到达后展示参考答案并标记“AI 已点评”；
 *  - 同一题（按题号）只作答一次；生成中禁止提交；已作答卡片不可再交互。
 */
@Composable
fun QuestionCard(
    question: LearningQuestion,
    answer: AnswerRecord?,
    shortFeedbackReceived: Boolean,
    enabled: Boolean,
    isGenerating: Boolean,
    onSubmit: (LearningQuestion, List<String>, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    val locked = answer != null
    val canAnswer = !locked && enabled

    var selected by rememberSaveable(question.id) { mutableStateOf(ArrayList<String>()) }
    var answerText by rememberSaveable(question.id) { mutableStateOf("") }
    var reasoning by rememberSaveable(question.id) { mutableStateOf("") }

    fun toggleOption(optionId: String) {
        if (!canAnswer) return
        selected = when (question.kind) {
            QuestionKind.SINGLE -> arrayListOf(optionId)
            QuestionKind.MULTI -> ArrayList(selected).also { list ->
                if (optionId in list) list.remove(optionId) else list.add(optionId)
            }

            QuestionKind.SHORT -> selected
        }
    }

    val selectedForSubmit: List<String> = if (locked) answer!!.selected else selected
    val submittable = QuestionGrader.isSubmittable(question, selectedForSubmit, answerText)

    Surface(
        modifier = modifier.fillMaxWidth().testTag("question_card_${question.id}"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KindBadge(question.kind)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "题号 ${question.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                if (locked) {
                    val stateLabel = when {
                        question.kind == QuestionKind.SHORT && shortFeedbackReceived -> "已反馈"
                        question.kind == QuestionKind.SHORT -> "已提交"
                        else -> "已作答"
                    }
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            MarkdownText(
                markdown = question.prompt,
                fontSize = 16.sp,
                lineHeightMultiplier = 1.4f,
                throttleMs = 0L,
            )
            if (question.topic.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "知识点：${question.topic}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(12.dp))

            if (!locked) {
                // ---------- 作答区 ----------
                OutlinedTextField(
                    value = reasoning,
                    onValueChange = { reasoning = it },
                    modifier = Modifier.fillMaxWidth().testTag("question_reasoning"),
                    enabled = canAnswer,
                    label = { Text("我的思路（可选）") },
                    placeholder = { Text("写下你的分析过程或还不确定的地方，AI 会据此反馈") },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.height(10.dp))

                when (question.kind) {
                    QuestionKind.SINGLE, QuestionKind.MULTI -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.options.forEach { option ->
                                OptionRow(
                                    question = question,
                                    option = option,
                                    selected = option.id in selected,
                                    enabled = canAnswer,
                                    showResult = false,
                                    onClick = { toggleOption(option.id) },
                                )
                            }
                        }
                    }

                    QuestionKind.SHORT -> {
                        OutlinedTextField(
                            value = answerText,
                            onValueChange = { answerText = it },
                            modifier = Modifier.fillMaxWidth().testTag("question_answer"),
                            enabled = canAnswer,
                            label = { Text("我的答案") },
                            placeholder = { Text("写下你的答案（简答题）") },
                            textStyle = MaterialTheme.typography.bodyMedium,
                            minLines = 3,
                            maxLines = 8,
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }

                if (!enabled && !locked) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "AI 正在回复中，请稍候再作答。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                } else if (!submittable) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (question.kind == QuestionKind.SHORT) "填写答案后即可提交。" else "选择答案后即可提交。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onSubmit(question, selected.toList(), answerText, reasoning) },
                    enabled = canAnswer && submittable,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("question_submit"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("提交答案", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                // ---------- 已作答（锁定） ----------
                val record = answer!!
                if (question.kind == QuestionKind.SHORT) {
                    Text(
                        text = "我的答案",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = record.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                    if (record.reasoning.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        ReasoningSummary(record.reasoning)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (shortFeedbackReceived) {
                        FeedbackBadge()
                        Spacer(Modifier.height(10.dp))
                        if (question.reference.isNotBlank()) {
                            Text(
                                text = "参考答案",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primary,
                            )
                            Spacer(Modifier.height(4.dp))
                            MarkdownText(
                                markdown = question.reference,
                                fontSize = 15.sp,
                                throttleMs = 0L,
                            )
                        }
                        if (question.explanation.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "补充解析",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primary,
                            )
                            Spacer(Modifier.height(4.dp))
                            MarkdownText(
                                markdown = question.explanation,
                                fontSize = 15.sp,
                                throttleMs = 0L,
                            )
                        }
                    } else {
                        WaitingFeedbackBadge(isGenerating = isGenerating)
                    }
                } else {
                    val correct = record.correct == true
                    ChoiceResultBanner(
                        correct = correct,
                        userAnswer = QuestionGrader.formatChoiceAnswer(question, record.selected),
                        correctAnswer = QuestionGrader.formatChoiceAnswer(question, question.answer),
                    )
                    if (record.reasoning.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        ReasoningSummary(record.reasoning)
                    }
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        question.options.forEach { option ->
                            OptionRow(
                                question = question,
                                option = option,
                                selected = option.id in record.selected,
                                enabled = false,
                                showResult = true,
                                onClick = {},
                            )
                        }
                    }
                    if (question.explanation.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "解析",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        MarkdownText(
                            markdown = question.explanation,
                            fontSize = 15.sp,
                            throttleMs = 0L,
                        )
                    }
                    if (question.reference.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "参考答案",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        MarkdownText(
                            markdown = question.reference,
                            fontSize = 15.sp,
                            throttleMs = 0L,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isGenerating) "AI 正在针对你的作答给出反馈…" else "AI 的个性化反馈见下方对话。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun KindBadge(kind: QuestionKind) {
    val colors = MaterialTheme.colorScheme
    val (label, background, foreground) = when (kind) {
        QuestionKind.SINGLE -> Triple("单选题", colors.primaryContainer, colors.onPrimaryContainer)
        QuestionKind.MULTI -> Triple("多选题", colors.secondaryContainer, colors.onSecondaryContainer)
        QuestionKind.SHORT -> Triple("简答题", colors.tertiaryContainer, colors.onTertiaryContainer)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = background, contentColor = foreground) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun OptionRow(
    question: LearningQuestion,
    option: QuestionOption,
    selected: Boolean,
    enabled: Boolean,
    showResult: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    val isCorrectOption = showResult && option.id in question.answer
    val isWrongSelected = showResult && selected && option.id !in question.answer
    val container: Color = when {
        isCorrectOption -> extended.correctContainer
        isWrongSelected -> extended.wrongContainer
        selected -> colors.primaryContainer.copy(alpha = 0.6f)
        else -> colors.surfaceContainerLowest
    }
    val contentColor: Color = when {
        isCorrectOption -> extended.onCorrectContainer
        isWrongSelected -> extended.onWrongContainer
        else -> colors.onSurface
    }
    val checkedTint: Color = when {
        isWrongSelected -> extended.wrong
        isCorrectOption -> extended.correct
        else -> colors.primary
    }
    val uncheckedTint: Color = if (isCorrectOption) extended.correct else colors.outline

    val accessibility = buildString {
        append("选项 ").append(option.id).append("：").append(plainText(option.text))
        when {
            showResult && isCorrectOption -> append("，正确答案")
            showResult && isWrongSelected -> append("，你的选择，错误")
            showResult && selected -> append("，已选择")
            selected -> append("，已选择")
        }
    }
    val shape = RoundedCornerShape(14.dp)
    val role = if (question.kind == QuestionKind.MULTI) Role.Checkbox else Role.RadioButton

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (enabled) {
                        Modifier.toggleable(
                            value = selected,
                            role = role,
                            onValueChange = { onClick() },
                        )
                    } else {
                        Modifier
                    },
                )
                .semantics { contentDescription = accessibility }
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (question.kind == QuestionKind.MULTI) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = checkedTint,
                        uncheckedColor = uncheckedTint,
                    ),
                )
            } else {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = checkedTint,
                        unselectedColor = uncheckedTint,
                    ),
                )
            }
            Spacer(Modifier.width(6.dp))
            MarkdownText(
                markdown = option.text,
                modifier = Modifier.weight(1f),
                textColor = contentColor,
                fontSize = 15.sp,
                lineHeightMultiplier = 1.35f,
                throttleMs = 0L,
                linksClickable = false,
            )
            if (showResult && (isCorrectOption || isWrongSelected)) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (isCorrectOption) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = if (isCorrectOption) "正确答案" else "你的选择（错误）",
                    tint = if (isCorrectOption) extended.correct else extended.wrong,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (enabled) {
            // 透明触摸层：AndroidView 中的 Markdown 文本会拦截触摸，这里覆盖一层 clickable，
            // 保证点击选项文字/空白处也能选中整行。无障碍语义仍由下方 Row 的 toggleable 提供
            //（clearAndSetSemantics 避免产生重复的、无标签的可点击节点）。
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = role,
                        onClick = onClick,
                    )
                    .clearAndSetSemantics { },
            )
        }
    }
}

@Composable
private fun ChoiceResultBanner(correct: Boolean, userAnswer: String, correctAnswer: String) {
    val extended = LocalLearnColors.current
    val container = if (correct) extended.correctContainer else extended.wrongContainer
    val content = if (correct) extended.onCorrectContainer else extended.onWrongContainer
    val accent = if (correct) extended.correct else extended.wrong
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = container,
        contentColor = content,
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Icon(
                imageVector = if (correct) Icons.Default.CheckCircle else Icons.Default.Close,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = if (correct) "回答正确" else "回答错误",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "你的答案：$userAnswer",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "正确答案：$correctAnswer",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun WaitingFeedbackBadge(isGenerating: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceVariant,
        contentColor = colors.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = colors.primary,
                )
            } else {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "已提交，等待 AI 点评…",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun FeedbackBadge() {
    val extended = LocalLearnColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = extended.correctContainer,
        contentColor = extended.onCorrectContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = extended.correct,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "AI 已点评",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "参考答案与点评见下方",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ReasoningSummary(reasoning: String) {
    val colors = MaterialTheme.colorScheme
    Column {
        Text(
            text = "我的思路",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = reasoning,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

/** 把 Markdown 粗略转为纯文本，用于无障碍 contentDescription。 */
internal fun plainText(markdown: String): String = markdown
    .replace(Regex("!\\[([^\\]]*)\\]\\([^)]*\\)"), "$1")
    .replace(Regex("\\[([^\\]]+)\\]\\([^)]*\\)"), "$1")
    .replace(Regex("[`*_~#>]+"), "")
    .replace(Regex("\\s+"), " ")
    .trim()
