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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LocalLearnColors

private val REMINDER_TIME_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

private fun rangeError(text: String, range: IntRange): String =
    if (text.trim().toIntOrNull()?.let { it in range } == true) "" else "请输入 ${range.first}–${range.last} 的整数"

private fun settingsFormKey(settings: ReviewSettings): String = listOf(
    settings.quiz.difficulty.name,
    settings.quiz.probeCount,
    settings.quiz.checkCount,
    settings.quiz.perPointCount,
    settings.quiz.practiceCount,
    settings.review.autoEnroll,
    settings.review.reminderEnabled,
    settings.review.reminderTime,
    settings.review.dailyNewLimit,
).joinToString("|")

/**
 * “出题与复习”默认设置编辑区（SettingsScreen 的「出题与复习」分组与 ReviewScreen 设置子页共用）：
 * - 出题默认：难度、摸底题量、每步检查题量、每知识点题量、自由练习总题量；
 * - 复习默认：自动收录、每日提醒开关、提醒时间、每日新任务上限；
 * - 保存调用 [onSave]（完整 ReviewSettings，保留 overrides）；失败/校验错误就地提示。
 * 外部设置变化（保存规范化/云同步）时同步草稿；未保存的本地编辑不会因切换 tab 被覆盖。
 */
@Composable
internal fun ReviewSettingsEditor(
    settings: ReviewSettings,
    onSave: (ReviewSettings) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current

    var difficultyName by rememberSaveable { mutableStateOf(settings.quiz.difficulty.name) }
    var probeText by rememberSaveable { mutableStateOf(settings.quiz.probeCount.toString()) }
    var checkText by rememberSaveable { mutableStateOf(settings.quiz.checkCount.toString()) }
    var perPointText by rememberSaveable { mutableStateOf(settings.quiz.perPointCount.toString()) }
    var practiceText by rememberSaveable { mutableStateOf(settings.quiz.practiceCount.toString()) }
    var autoEnroll by rememberSaveable { mutableStateOf(settings.review.autoEnroll) }
    var reminderEnabled by rememberSaveable { mutableStateOf(settings.review.reminderEnabled) }
    var reminderTimeText by rememberSaveable { mutableStateOf(settings.review.reminderTime) }
    var dailyLimitText by rememberSaveable { mutableStateOf(settings.review.dailyNewLimit.toString()) }

    var probeError by rememberSaveable { mutableStateOf("") }
    var checkError by rememberSaveable { mutableStateOf("") }
    var perPointError by rememberSaveable { mutableStateOf("") }
    var practiceError by rememberSaveable { mutableStateOf("") }
    var dailyLimitError by rememberSaveable { mutableStateOf("") }
    var reminderTimeError by rememberSaveable { mutableStateOf("") }
    var formError by rememberSaveable { mutableStateOf("") }
    var savedNotice by rememberSaveable { mutableStateOf(false) }
    var difficultyMenuOpen by remember { mutableStateOf(false) }
    var showHelp by rememberSaveable { mutableStateOf(false) }

    var appliedKey by rememberSaveable { mutableStateOf(settingsFormKey(settings)) }

    // 外部设置变化（保存后规范化、云同步采用远端）时同步草稿；仅切换 tab 返回不覆盖未保存编辑。
    LaunchedEffect(settings) {
        val key = settingsFormKey(settings)
        if (key != appliedKey) {
            difficultyName = settings.quiz.difficulty.name
            probeText = settings.quiz.probeCount.toString()
            checkText = settings.quiz.checkCount.toString()
            perPointText = settings.quiz.perPointCount.toString()
            practiceText = settings.quiz.practiceCount.toString()
            autoEnroll = settings.review.autoEnroll
            reminderEnabled = settings.review.reminderEnabled
            reminderTimeText = settings.review.reminderTime
            dailyLimitText = settings.review.dailyNewLimit.toString()
            probeError = ""
            checkError = ""
            perPointError = ""
            practiceError = ""
            dailyLimitError = ""
            reminderTimeError = ""
            formError = ""
            savedNotice = false
            appliedKey = key
        }
    }

    fun clearStatus() {
        formError = ""
        savedNotice = false
    }

    fun resetDraft() {
        difficultyName = settings.quiz.difficulty.name
        probeText = settings.quiz.probeCount.toString()
        checkText = settings.quiz.checkCount.toString()
        perPointText = settings.quiz.perPointCount.toString()
        practiceText = settings.quiz.practiceCount.toString()
        autoEnroll = settings.review.autoEnroll
        reminderEnabled = settings.review.reminderEnabled
        reminderTimeText = settings.review.reminderTime
        dailyLimitText = settings.review.dailyNewLimit.toString()
        probeError = ""
        checkError = ""
        perPointError = ""
        practiceError = ""
        dailyLimitError = ""
        reminderTimeError = ""
        formError = ""
        savedNotice = false
    }

    fun validateAndSave() {
        probeError = rangeError(probeText, 1..8)
        checkError = rangeError(checkText, 1..5)
        perPointError = rangeError(perPointText, 1..10)
        practiceError = rangeError(practiceText, 1..20)
        dailyLimitError = rangeError(dailyLimitText, 1..100)
        val time = reminderTimeText.trim()
        reminderTimeError = if (REMINDER_TIME_REGEX.matches(time)) "" else "请输入 00:00–23:59 的时间（如 20:00）"
        val hasError = listOf(
            probeError, checkError, perPointError, practiceError, dailyLimitError, reminderTimeError,
        ).any { it.isNotEmpty() }
        if (hasError) {
            formError = "请修正标红的设置项后再保存"
            savedNotice = false
            return
        }
        val difficulty = Difficulty.entries.firstOrNull { it.name == difficultyName } ?: settings.quiz.difficulty
        val draft = settings.copy(
            quiz = settings.quiz.copy(
                difficulty = difficulty,
                probeCount = probeText.trim().toInt(),
                checkCount = checkText.trim().toInt(),
                perPointCount = perPointText.trim().toInt(),
                practiceCount = practiceText.trim().toInt(),
            ),
            review = settings.review.copy(
                autoEnroll = autoEnroll,
                reminderEnabled = reminderEnabled,
                reminderTime = time,
                dailyNewLimit = dailyLimitText.trim().toInt(),
            ),
        )
        val ok = runCatching { onSave(draft) }.getOrDefault(false)
        if (ok) {
            formError = ""
            savedNotice = true
            appliedKey = settingsFormKey(draft)
        } else {
            formError = "保存失败，请重试"
            savedNotice = false
        }
    }

    Column(modifier = modifier.fillMaxWidth().testTag("review_settings_editor")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "出题与复习",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            LearnIconButton(
                icon = LearnIcons.Info,
                contentDescription = "出题与复习说明",
                onClick = { showHelp = true },
                modifier = Modifier.testTag("review_settings_help"),
                tint = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))

        // ---------------- 出题默认 ----------------
        Text(
            text = "出题默认",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.testTag("review_settings_quiz_title"),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "默认难度",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { difficultyMenuOpen = true }
                    .testTag("review_settings_difficulty"),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = Difficulty.entries.firstOrNull { it.name == difficultyName }?.label
                            ?: settings.quiz.difficulty.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = LearnIcons.ChevronDown,
                        contentDescription = "选择默认难度",
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
            LearnDropdownMenu(
                expanded = difficultyMenuOpen,
                onDismissRequest = { difficultyMenuOpen = false },
            ) {
                Difficulty.entries.forEach { difficulty ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(difficulty.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = difficultyHint(difficulty),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        },
                        onClick = {
                            difficultyName = difficulty.name
                            difficultyMenuOpen = false
                            clearStatus()
                        },
                        modifier = Modifier.testTag("review_settings_difficulty_${difficulty.wire}"),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NumberSettingField(
                value = probeText,
                onValueChange = { probeText = it; probeError = ""; clearStatus() },
                label = "摸底题量",
                error = probeError,
                hint = "1–8 题",
                tag = "review_settings_probe",
                modifier = Modifier.weight(1f),
            )
            NumberSettingField(
                value = checkText,
                onValueChange = { checkText = it; checkError = ""; clearStatus() },
                label = "每步检查题量",
                error = checkError,
                hint = "1–5 题",
                tag = "review_settings_check",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NumberSettingField(
                value = perPointText,
                onValueChange = { perPointText = it; perPointError = ""; clearStatus() },
                label = "每知识点题量",
                error = perPointError,
                hint = "1–10 题",
                tag = "review_settings_per_point",
                modifier = Modifier.weight(1f),
            )
            NumberSettingField(
                value = practiceText,
                onValueChange = { practiceText = it; practiceError = ""; clearStatus() },
                label = "自由练习总题量",
                error = practiceError,
                hint = "1–20 题",
                tag = "review_settings_practice",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = colors.outlineVariant)
        Spacer(Modifier.height(14.dp))

        // ---------------- 复习默认 ----------------
        Text(
            text = "复习默认",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.testTag("review_settings_review_title"),
        )
        Spacer(Modifier.height(8.dp))

        SettingToggleRow(
            title = "自动收录新知识点",
            checked = autoEnroll,
            onCheckedChange = { autoEnroll = it; clearStatus() },
            tag = "review_settings_auto_enroll",
        )
        Spacer(Modifier.height(4.dp))
        SettingToggleRow(
            title = "每日提醒",
            checked = reminderEnabled,
            onCheckedChange = { reminderEnabled = it; clearStatus() },
            tag = "review_settings_reminder_enabled",
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NumberSettingField(
                value = dailyLimitText,
                onValueChange = { dailyLimitText = it; dailyLimitError = ""; clearStatus() },
                label = "每日新任务上限",
                error = dailyLimitError,
                hint = "1–100 个",
                tag = "review_settings_daily_limit",
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = reminderTimeText,
                onValueChange = {
                    reminderTimeText = it.filter { ch -> ch.isDigit() || ch == ':' }.take(5)
                    reminderTimeError = ""
                    clearStatus()
                },
                modifier = Modifier.weight(1f).testTag("review_settings_reminder_time"),
                label = { Text("提醒时间") },
                placeholder = { Text("20:00") },
                isError = reminderTimeError.isNotEmpty(),
                supportingText = { Text(reminderTimeError.ifEmpty { "本地时间，24 小时制" }) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LearnOutlinedButton(
                onClick = { resetDraft() },
                modifier = Modifier.weight(1f).height(48.dp).testTag("review_settings_reset"),
            ) {
                Text("还原")
            }
            LearnButton(
                onClick = { validateAndSave() },
                modifier = Modifier.weight(1.6f).height(48.dp).testTag("review_settings_save"),
            ) {
                Text("保存复习设置")
            }
        }
        if (formError.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            InfoBanner(
                text = formError,
                icon = LearnIcons.Info,
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer,
                modifier = Modifier.testTag("review_settings_error"),
            )
        }
        if (savedNotice && formError.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("review_settings_saved")) {
                Icon(
                    imageVector = LearnIcons.CheckCircle,
                    contentDescription = null,
                    tint = extended.correct,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "已保存",
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.correct,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "出题设置与复习队列随账号同步；通知权限与精确闹钟由系统管理，不参与同步。不登录时全部本地可用。你自定义的提示词覆盖仍然有效。",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.testTag("review_settings_note"),
        )
    }

    if (showHelp) {
        ReviewSettingsHelpDialog(onDismiss = { showHelp = false })
    }
}

@Composable
private fun NumberSettingField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String,
    hint: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { ch -> ch.isDigit() }.take(3)) },
        modifier = modifier.testTag(tag),
        label = { Text(label) },
        isError = error.isNotEmpty(),
        supportingText = { Text(error.ifEmpty { hint }) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
        }
        Spacer(Modifier.width(8.dp))
        LearnSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .testTag(tag)
                .semantics { contentDescription = title },
        )
    }
}

/** 「出题与复习」说明弹窗：原本常驻的规则与开关解释集中到这里，主界面只保留控件与限额提示。 */
@Composable
private fun ReviewSettingsHelpDialog(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val notes = listOf(
        "出题默认用于新建学习/练习会话；练习与复习还可按知识点单独覆盖，每次开始也可临时调整。复习队列与这些设置会随账号同步。",
        "摸底与讲解检查使用全局/本次设置；按知识点的单点覆盖用于练习与复习。",
        "自动收录新知识点：开启后，学习产生的知识要点会自动加入复习队列；关闭后已有项保留，仍可在复习页手动加入。",
        "每日提醒：每天在设定时间汇总当天到期与逾期任务；没有到期任务时不打扰。",
        "首次启用会把已有知识要点纳入复习；新学完的知识点次日首次复习，存量分散到未来 7 天并受每日上限限制。",
        "提醒时间为本地时间 HH:mm（如 20:00）；修改并保存后会重新安排每日提醒。",
        "固定难度下不会因答对自动升档或答错降档；各难度说明见默认难度下拉菜单。",
    )
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("review_settings_help_dialog"),
        title = { Text("出题与复习说明", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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
