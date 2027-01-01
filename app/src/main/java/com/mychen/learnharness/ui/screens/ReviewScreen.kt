package com.mychen.learnharness.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewSource
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.components.LearnAlertDialog
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnDropdownMenu
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnOutlinedButton
import com.mychen.learnharness.ui.components.LearnSwitch
import com.mychen.learnharness.ui.components.ReviewCalendarCard
import com.mychen.learnharness.ui.components.ReviewIcsShare
import com.mychen.learnharness.ui.components.ReviewOverrideDialog
import com.mychen.learnharness.ui.components.ReviewPermissionsSection
import com.mychen.learnharness.ui.components.ReviewSettingsEditor
import com.mychen.learnharness.ui.components.ReviewStartDialog
import com.mychen.learnharness.ui.components.ReviewDateText
import com.mychen.learnharness.ui.components.completedCountOn
import com.mychen.learnharness.ui.components.dueDayText
import com.mychen.learnharness.ui.components.lastReviewedText
import com.mychen.learnharness.ui.components.markdownToReadableText
import com.mychen.learnharness.ui.components.overdueTasksOf
import com.mychen.learnharness.ui.components.reminderSummary
import com.mychen.learnharness.ui.components.selectedDayLabel
import com.mychen.learnharness.ui.components.snoozeActive
import com.mychen.learnharness.ui.components.sortedAllItems
import com.mychen.learnharness.ui.components.taskMetaText
import com.mychen.learnharness.ui.components.taskStatusText
import com.mychen.learnharness.ui.components.tasksForSelectedDate
import com.mychen.learnharness.ui.components.todayTasksOf
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LocalLearnColors
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.delay

/**
 * 复习中心（底部「复习」tab）：
 * 顶栏标题 + 实时时钟；今日待复习/逾期/已完成统计；下次提醒与开关；月历（每日到期数/完成标记/逾期）；
 * 选中日期任务列表（今天含逾期；开始复习、更多：稍后 10 分钟/1 小时、明天再提醒、暂停/恢复、题量难度、移除）；
 * 「全部知识点」列表（含未入队来源可加入、暂停/恢复、单点设置、移除）；提醒与出题设置子页（含权限引导、测试通知、导出 .ics）。
 *
 * 数据全部来自 [review]（`viewModel.review`）；所有操作通过回调交给 MainViewModel（android-core）。
 * 支持 360dp 宽度（无横向滚动/溢出）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    review: ReviewUiState,
    /** 通知点击等外部“打开复习”请求的序号；递增时关闭设置子页与弹窗，回到复习根页面。 */
    openRequest: Int = 0,
    modifier: Modifier = Modifier,
    now: () -> Long = System::currentTimeMillis,
    /**
     * 实时时钟轮询间隔（毫秒，默认 1000 = 每秒刷新）。传 0 表示只取一次当前时间、不再轮询
     * （供确定性 UI 测试使用，避免 Robolectric 在弹窗打开时空转;生产始终用默认值）。
     */
    clockTickMillis: Long = 1_000L,
    onRefresh: () -> Unit = {},
    onStartReview: (itemId: String, overrides: StudyOverrides?) -> Boolean = { _, _ -> true },
    onEnrollSource: (sourceId: String) -> Boolean = { true },
    onRemoveItem: (itemId: String) -> Boolean = { true },
    onSetSuspended: (itemId: String, suspended: Boolean) -> Boolean = { _, _ -> true },
    /** 复习测试模式：开启后显示「测试：全部立即到期」按钮与条目菜单「立即到期（测试）」；默认关闭保持兼容。 */
    testMode: Boolean = false,
    /** 测试模式：把所有未暂停条目设为今天到期并清 snooze，返回实际修改条数。 */
    onForceAllDue: () -> Int = { 0 },
    /** 测试模式：把单个未暂停条目设为今天到期并清 snooze，返回是否成功。 */
    onForceDue: (String) -> Boolean = { false },
    onSnooze: (itemId: String, minutes: Int) -> Boolean = { _, _ -> true },
    onRemindTomorrow: (itemId: String) -> Boolean = { true },
    onSaveOverride: (itemId: String, override: Override?) -> Boolean = { _, _ -> true },
    onSaveSettings: (ReviewSettings) -> Boolean = { true },
    onTestNotification: () -> Boolean = { false },
    onBuildIcs: () -> String? = { null },
    /**
     * 分享 `.ics` 文本（默认：写 cacheDir/review-exports + FileProvider URI + ACTION_SEND 系统分享面板）。
     * 返回是否成功启动分享；失败时界面显示错误。可注入以便在不支持 FileProvider 的测试环境验证编排。
     */
    onShareIcs: ((icsContent: String) -> Boolean)? = null,
    onRescheduleReminders: () -> Unit = {},
    /** 打开隐藏菜单（根组件传入）；为 null 时不显示菜单按钮，兼容既有调用/测试。 */
    onOpenMenu: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val zone = remember { ZoneId.systemDefault() }

    // ---- 实时时钟：每秒对齐刷新（显示 HH:mm:ss；日期/提醒倒计时随同一 tick 更新） ----
    val currentNow by rememberUpdatedState(now)
    var nowMs by remember { mutableStateOf(now()) }
    LaunchedEffect(clockTickMillis) {
        while (true) {
            val current = currentNow()
            nowMs = current
            if (clockTickMillis <= 0L) break
            // 对齐到下一个整秒（或注入间隔）边界，避免累积漂移。
            val remainder = current % clockTickMillis
            delay((clockTickMillis - remainder).coerceIn(1L, clockTickMillis))
        }
    }

    // 打开复习页时触发一次 reconcile + 刷新（core 负责 notes 自动收录与重算提醒）；不影响后续状态更新。
    LaunchedEffect(Unit) { onRefresh() }

    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    var selectedDateText by rememberSaveable { mutableStateOf("") }
    var monthText by rememberSaveable { mutableStateOf("") }
    var startTarget by remember { mutableStateOf<ReviewItem?>(null) }
    var overrideTarget by remember { mutableStateOf<ReviewItem?>(null) }
    var removeTarget by remember { mutableStateOf<ReviewItem?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }
    var testForceResult by rememberSaveable { mutableStateOf<String?>(null) }

    // 通知点击应落在复习根页面（而非已恢复/停留的设置子页或弹窗）。openRequest 在
    // LearnHarnessApp 消费 open_review 时自增；这里响应式关闭所有覆层。
    LaunchedEffect(openRequest) {
        if (openRequest > 0) {
            showSettings = false
            showInfo = false
            moreMenuOpen = false
            startTarget = null
            overrideTarget = null
            removeTarget = null
        }
    }

    fun exportIcs() {
        val ics = runCatching { onBuildIcs() }.getOrNull()
        if (ics.isNullOrBlank()) {
            exportError = "暂无可导出的复习任务（没有未暂停的知识点，或生成失败）。"
            return
        }
        val share: (String) -> Boolean = onShareIcs ?: { content -> ReviewIcsShare.share(context, content) }
        exportError = if (share(ics)) {
            null
        } else {
            "导出失败：无法写入缓存文件或打开系统分享面板。"
        }
    }

    if (showSettings) {
        ReviewSettingsPage(
            settings = review.settings,
            onSave = onSaveSettings,
            onTestNotification = onTestNotification,
            onReschedule = onRescheduleReminders,
            onExportIcs = { exportIcs() },
            exportError = exportError,
            onBack = { showSettings = false },
            modifier = modifier,
        )
        return
    }

    val todayDate = remember(nowMs) { Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate() }
    val todayStr = todayDate.toString()
    val selectedDate = remember(selectedDateText, todayDate) {
        ReviewDateText.parseDate(selectedDateText) ?: todayDate
    }
    val selectedStr = selectedDate.toString()
    val month = remember(monthText, selectedDate) {
        runCatching { YearMonth.parse(monthText) }.getOrNull() ?: YearMonth.from(selectedDate)
    }

    val allItems = review.items
    val todayTasks = remember(allItems, todayStr) { todayTasksOf(allItems, todayStr) }
    val overdueTasks = remember(allItems, todayStr) { overdueTasksOf(allItems, todayStr) }
    val completedToday = remember(allItems, todayStr) { completedCountOn(allItems, todayStr) }
    val selectedTasks = remember(allItems, selectedStr, todayStr) {
        tasksForSelectedDate(allItems, selectedStr, todayStr)
    }
    val enrolledIds = remember(allItems) { allItems.map { it.id }.toSet() }
    val unenrolledSources = review.sources.filter { !it.enrolled && it.itemId !in enrolledIds }
    val reminder = reminderSummary(
        enabled = review.settings.review.reminderEnabled,
        nextReminderAt = review.nextReminderAt,
        nowMs = nowMs,
        zone = zone,
    )

    fun selectDate(date: LocalDate) {
        selectedDateText = date.toString()
        if (YearMonth.from(date) != month) monthText = YearMonth.from(date).toString()
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                if (onOpenMenu != null) {
                    LearnIconButton(
                        icon = LearnIcons.Menu,
                        contentDescription = "打开菜单",
                        onClick = onOpenMenu,
                        tint = colors.onSurface,
                        modifier = Modifier.testTag("review_open_menu"),
                    )
                }
            },
            title = {
                Column {
                    Text(
                        text = "复习",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        text = ReviewDateText.headerLine(nowMs, zone),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("review_clock"),
                    )
                }
            },
            actions = {
                LearnIconButton(
                    icon = LearnIcons.Share,
                    contentDescription = "导出 .ics",
                    onClick = { exportIcs() },
                    tint = colors.onSurface,
                    modifier = Modifier.testTag("review_export_ics"),
                )
                Box {
                    LearnIconButton(
                        icon = LearnIcons.More,
                        contentDescription = "更多",
                        onClick = { moreMenuOpen = true },
                        tint = colors.onSurface,
                        modifier = Modifier.testTag("review_more"),
                    )
                    LearnDropdownMenu(
                        expanded = moreMenuOpen,
                        onDismissRequest = { moreMenuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("说明") },
                            leadingIcon = { Icon(LearnIcons.Info, contentDescription = null) },
                            onClick = {
                                moreMenuOpen = false
                                showInfo = true
                            },
                            modifier = Modifier.testTag("review_info"),
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("review_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!review.loaded) {
                item(key = "loading") {
                    InfoBanner(
                        text = "正在加载复习计划…",
                        icon = LearnIcons.Info,
                        modifier = Modifier.testTag("review_loading"),
                    )
                }
            }

            exportError?.let { message ->
                item(key = "export_error") {
                    InfoBanner(
                        text = message,
                        icon = LearnIcons.Warning,
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                        modifier = Modifier.testTag("review_export_error"),
                    )
                }
            }

            // ---------------- 复习测试模式（仅 testMode 开启且存在未暂停条目时显示） ----------------
            if (testMode && allItems.any { !it.suspended }) {
                item(key = "review_test_mode") {
                    ReviewTestForceAllCard(
                        result = testForceResult,
                        onForceAll = {
                            val changed = runCatching { onForceAllDue() }.getOrDefault(0)
                            testForceResult = if (changed > 0) {
                                "已将 $changed 条设为今天到期"
                            } else {
                                "没有需要修改的条目"
                            }
                        },
                    )
                }
            }

            // ---------------- 今日统计 ----------------
            item(key = "stats") {
                TodaySummaryCard(
                    todayCount = todayTasks.size,
                    overdueCount = overdueTasks.size,
                    completedToday = completedToday,
                )
            }

            // ---------------- 下次提醒 + 开关 + 设置入口 ----------------
            item(key = "reminder") {
                ReminderCard(
                    reminderText = reminder.text,
                    countdown = reminder.countdown,
                    reminderEnabled = review.settings.review.reminderEnabled,
                    onToggleReminder = { checked ->
                        onSaveSettings(
                            review.settings.copy(
                                review = review.settings.review.copy(reminderEnabled = checked),
                            ),
                        )
                    },
                    onOpenSettings = { showSettings = true },
                )
            }

            // ---------------- 月历 ----------------
            item(key = "calendar") {
                ReviewCalendarCard(
                    month = month,
                    today = todayDate,
                    selected = selectedDate,
                    items = allItems,
                    onSelectDate = { date -> selectDate(date) },
                    onPrevMonth = { monthText = month.minusMonths(1).toString() },
                    onNextMonth = { monthText = month.plusMonths(1).toString() },
                    onToday = {
                        selectedDateText = todayStr
                        monthText = YearMonth.from(todayDate).toString()
                    },
                )
            }

            // ---------------- 选中日期任务 ----------------
            item(key = "selected_header") {
                val isToday = selectedDate == todayDate
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isToday) "今日任务" else "${selectedDayLabel(selectedDate)} 任务",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            modifier = Modifier.testTag("review_selected_title"),
                        )
                        Text(
                            text = when {
                                isToday && overdueTasks.isNotEmpty() -> "含逾期 ${overdueTasks.size} 个 · 共 ${selectedTasks.size} 个任务"
                                isToday -> "共 ${selectedTasks.size} 个任务（今日到期）"
                                selectedDate.isBefore(todayDate) && selectedTasks.isNotEmpty() ->
                                    "共 ${selectedTasks.size} 个任务 · 均已逾期"
                                else -> "共 ${selectedTasks.size} 个任务"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("review_selected_subtitle"),
                        )
                    }
                }
            }

            if (selectedTasks.isEmpty()) {
                item(key = "tasks_empty") {
                    InfoBanner(
                        text = if (selectedDate == todayDate) {
                            "今天没有待复习任务。可以休息一下，或在下方「全部知识点」中提前复习。"
                        } else {
                            "这一天没有计划到期的任务。"
                        },
                        icon = LearnIcons.CheckCircle,
                        modifier = Modifier.testTag("review_tasks_empty"),
                    )
                }
            } else {
                items(
                    items = selectedTasks,
                    key = { "task_${it.id}" },
                ) { item ->
                    ReviewTaskCard(
                        item = item,
                        settings = review.settings,
                        todayDate = todayDate,
                        nowMs = nowMs,
                        onStart = { startTarget = item },
                        onSnooze = { minutes -> onSnooze(item.id, minutes) },
                        onRemindTomorrow = { onRemindTomorrow(item.id) },
                        onToggleSuspend = { onSetSuspended(item.id, !item.suspended) },
                        onEditOverride = { overrideTarget = item },
                        onRemove = { removeTarget = item },
                        testMode = testMode,
                        onForceDue = onForceDue,
                    )
                }
            }

            // ---------------- 全部知识点 ----------------
            item(key = "all_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "全部知识点",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            modifier = Modifier.testTag("review_all_title"),
                        )
                        Text(
                            text = "已入队 ${allItems.size} 个 · 可加入 ${unenrolledSources.size} 个",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("review_all_subtitle"),
                        )
                    }
                }
            }

            if (allItems.isEmpty() && unenrolledSources.isEmpty() && review.loaded) {
                item(key = "all_empty") {
                    EmptyState(
                        icon = LearnIcons.Calendar,
                        title = "还没有可复习的知识点",
                        message = "完成一次学习并生成知识要点后，会自动加入复习队列；也可在「设置 → 出题与复习」中调整自动收录。",
                    )
                }
            }

            items(
                items = sortedAllItems(allItems),
                key = { "all_${it.id}" },
            ) { item ->
                AllItemRow(
                    item = item,
                    settings = review.settings,
                    todayDate = todayDate,
                    nowMs = nowMs,
                    onStart = { startTarget = item },
                    onToggleSuspend = { onSetSuspended(item.id, !item.suspended) },
                    onEditOverride = { overrideTarget = item },
                    onRemove = { removeTarget = item },
                    testMode = testMode,
                    onForceDue = onForceDue,
                )
            }

            items(
                items = unenrolledSources,
                key = { "source_${it.id}" },
            ) { source ->
                UnenrolledSourceRow(
                    source = source,
                    onEnroll = { onEnrollSource(source.itemId) },
                )
            }

        }
    }

    // ---------------- 对话框 ----------------
    startTarget?.let { item ->
        ReviewStartDialog(
            item = item,
            settings = review.settings,
            onDismiss = { startTarget = null },
            onConfirm = { overrides ->
                startTarget = null
                onStartReview(item.id, overrides)
            },
        )
    }
    overrideTarget?.let { item ->
        ReviewOverrideDialog(
            item = item,
            settings = review.settings,
            onDismiss = { overrideTarget = null },
            onSave = { override ->
                overrideTarget = null
                onSaveOverride(item.id, override)
            },
        )
    }
    removeTarget?.let { item ->
        ConfirmDialog(
            title = "移除知识点？",
            text = "将「${item.title}」从复习队列移除，并暂停其自动收录；不会删除来源知识要点。之后可在「全部知识点」中手动重新加入（会按新任务重新排期并重置本次 FSRS）。",
            confirmLabel = "移除",
            destructive = true,
            onConfirm = {
                removeTarget = null
                onRemoveItem(item.id)
            },
            onDismiss = { removeTarget = null },
        )
    }
    if (showInfo) {
        ReviewInfoDialog(onDismiss = { showInfo = false })
    }
}

// ---------------------------------------------------------------------------
// 今日统计 / 提醒卡片
// ---------------------------------------------------------------------------

@Composable
private fun TodaySummaryCard(
    todayCount: Int,
    overdueCount: Int,
    completedToday: Int,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("review_today_summary"),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SummaryStat(
                label = "今日待复习",
                value = todayCount,
                valueColor = colors.primary,
                tag = "review_stat_today",
                modifier = Modifier.weight(1f),
            )
            SummaryStat(
                label = "已逾期",
                value = overdueCount,
                valueColor = if (overdueCount > 0) colors.error else colors.onSurfaceVariant,
                tag = "review_stat_overdue",
                modifier = Modifier.weight(1f),
            )
            SummaryStat(
                label = "今日已复习",
                value = completedToday,
                valueColor = if (completedToday > 0) extended.correct else colors.onSurfaceVariant,
                tag = "review_stat_done",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: Int,
    valueColor: androidx.compose.ui.graphics.Color,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            modifier = Modifier.testTag(tag),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun ReminderCard(
    reminderText: String,
    countdown: String?,
    reminderEnabled: Boolean,
    onToggleReminder: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("review_reminder_card"),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = LearnIcons.Bell,
                    contentDescription = null,
                    tint = if (reminderEnabled) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminderText,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("review_reminder_text"),
                    )
                    if (countdown != null) {
                        Text(
                            text = countdown,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("review_reminder_countdown"),
                        )
                    }
                }
                LearnSwitch(
                    checked = reminderEnabled,
                    onCheckedChange = onToggleReminder,
                    modifier = Modifier
                        .testTag("review_reminder_switch")
                        .semantics { contentDescription = "每日提醒开关" },
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("review_open_settings"),
                ) {
                    Text("提醒与出题设置")
                }
            }
        }
    }
}

/**
 * 与 [com.mychen.learnharness.review.ReviewStore.forceDue] 的变更条件一致：
 * 未暂停且（未到期或带 snooze）；已到期且无 snooze 时调用不会变更，不显示测试入口。
 */
private fun wouldChangeOnForceDue(item: ReviewItem, today: String): Boolean =
    !item.suspended && (!item.isDue(today) || item.snoozeUntil != null)

/** 复习测试模式顶部卡片：直接执行「全部立即到期」，并在按钮附近显示结果（无需额外确认）。 */
@Composable
private fun ReviewTestForceAllCard(
    result: String?,
    onForceAll: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("review_test_mode_card"),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            LearnOutlinedButton(
                onClick = onForceAll,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("review_test_force_all"),
            ) {
                Icon(LearnIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("测试：全部立即到期")
            }
            if (result != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = result,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primary,
                    modifier = Modifier.testTag("review_test_force_all_result"),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 任务卡片（选中日期列表）
// ---------------------------------------------------------------------------

@Composable
private fun ReviewTaskCard(
    item: ReviewItem,
    settings: ReviewSettings,
    todayDate: LocalDate,
    nowMs: Long,
    onStart: () -> Unit,
    onSnooze: (Int) -> Unit,
    onRemindTomorrow: () -> Unit,
    onToggleSuspend: () -> Unit,
    onEditOverride: () -> Unit,
    onRemove: () -> Unit,
    testMode: Boolean,
    onForceDue: (String) -> Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val dueText = item.dueDayText()
    val isOverdue = dueText.isNotBlank() && dueText < todayDate.toString()
    val isDueToday = dueText == todayDate.toString()
    val statusColor = when {
        isOverdue -> colors.error
        isDueToday -> colors.primary
        else -> colors.onSurfaceVariant
    }
    val status = taskStatusText(item, todayDate, nowMs)
    val last = lastReviewedText(item)
    val meta = taskMetaText(item.id, settings)
    val summary = itemSummary(item)

    Surface(
        modifier = Modifier.fillMaxWidth().testTag("review_task_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOverdue) colors.error.copy(alpha = 0.35f) else colors.outlineVariant.copy(alpha = 0.7f),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f).padding(top = 2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("review_task_title_${item.id}"),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("review_task_summary_${item.id}"),
                    )
                }
                Box {
                    LearnIconButton(
                        icon = LearnIcons.More,
                        contentDescription = "更多操作：${item.title}",
                        onClick = { menuOpen = true },
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("review_task_more_${item.id}"),
                    )
                    LearnDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (testMode && wouldChangeOnForceDue(item, todayDate.toString())) {
                            DropdownMenuItem(
                                text = { Text("立即到期（测试）") },
                                leadingIcon = { Icon(LearnIcons.Refresh, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    onForceDue(item.id)
                                },
                                modifier = Modifier.testTag("review_force_due_${item.id}"),
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("稍后 10 分钟") },
                            leadingIcon = { Icon(LearnIcons.Bell, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onSnooze(10)
                            },
                            modifier = Modifier.testTag("review_snooze10_${item.id}"),
                        )
                        DropdownMenuItem(
                            text = { Text("稍后 1 小时") },
                            leadingIcon = { Icon(LearnIcons.Bell, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onSnooze(60)
                            },
                            modifier = Modifier.testTag("review_snooze60_${item.id}"),
                        )
                        DropdownMenuItem(
                            text = { Text("明天再提醒") },
                            leadingIcon = { Icon(LearnIcons.Calendar, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onRemindTomorrow()
                            },
                            modifier = Modifier.testTag("review_tomorrow_${item.id}"),
                        )
                        DropdownMenuItem(
                            text = { Text(if (item.suspended) "恢复复习" else "暂停复习") },
                            leadingIcon = { Icon(LearnIcons.CheckCircle, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onToggleSuspend()
                            },
                            modifier = Modifier.testTag("review_suspend_${item.id}"),
                        )
                        DropdownMenuItem(
                            text = { Text("题量与难度设置") },
                            leadingIcon = { Icon(LearnIcons.Info, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onEditOverride()
                            },
                            modifier = Modifier.testTag("review_override_${item.id}"),
                        )
                        DropdownMenuItem(
                            text = { Text("移除") },
                            leadingIcon = { Icon(LearnIcons.Warning, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onRemove()
                            },
                            modifier = Modifier.testTag("review_remove_${item.id}"),
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                color = statusColor,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.testTag("review_task_status_${item.id}"),
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = last,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("review_task_last_${item.id}"),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("review_task_meta_${item.id}"),
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.snoozeActive(nowMs)) {
                    Text(
                        text = "已稍后",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.correct,
                        modifier = Modifier
                            .testTag("review_task_snoozed_${item.id}"),
                    )
                }
                Spacer(Modifier.weight(1f))
                LearnButton(
                    onClick = onStart,
                    modifier = Modifier.height(40.dp).testTag("review_task_start_${item.id}"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                ) {
                    Icon(LearnIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("开始复习", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 全部知识点行 / 未入队来源行
// ---------------------------------------------------------------------------

@Composable
private fun AllItemRow(
    item: ReviewItem,
    settings: ReviewSettings,
    todayDate: LocalDate,
    nowMs: Long,
    onStart: () -> Unit,
    onToggleSuspend: () -> Unit,
    onEditOverride: () -> Unit,
    onRemove: () -> Unit,
    testMode: Boolean,
    onForceDue: (String) -> Boolean,
) {
    val colors = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }
    val baseStatus = taskStatusText(item, todayDate, nowMs)
    val status = if (item.suspended) "已暂停 · $baseStatus" else baseStatus
    val meta = taskMetaText(item.id, settings)
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("review_all_item_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.suspended) colors.onSurfaceVariant else colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("review_all_title_${item.id}"),
                )
                if (item.suspended) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "已暂停",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("review_all_paused_${item.id}"),
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.suspended) colors.onSurfaceVariant else colors.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("review_all_status_${item.id}"),
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("review_all_meta_${item.id}"),
                )
            }
            Box {
                LearnIconButton(
                    icon = LearnIcons.More,
                    contentDescription = "更多操作：${item.title}",
                    onClick = { menuOpen = true },
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("review_all_more_${item.id}"),
                )
                LearnDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    if (testMode && wouldChangeOnForceDue(item, todayDate.toString())) {
                        DropdownMenuItem(
                            text = { Text("立即到期（测试）") },
                            leadingIcon = { Icon(LearnIcons.Refresh, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onForceDue(item.id)
                            },
                            modifier = Modifier.testTag("review_force_due_${item.id}"),
                        )
                    }
                    if (!item.suspended) {
                        DropdownMenuItem(
                            text = { Text("开始复习") },
                            leadingIcon = { Icon(LearnIcons.Play, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onStart()
                            },
                            modifier = Modifier.testTag("review_all_start_${item.id}"),
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(if (item.suspended) "恢复复习" else "暂停复习") },
                        leadingIcon = { Icon(LearnIcons.CheckCircle, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onToggleSuspend()
                        },
                        modifier = Modifier.testTag("review_all_suspend_${item.id}"),
                    )
                    DropdownMenuItem(
                        text = { Text("题量与难度设置") },
                        leadingIcon = { Icon(LearnIcons.Info, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onEditOverride()
                        },
                        modifier = Modifier.testTag("review_all_override_${item.id}"),
                    )
                    DropdownMenuItem(
                        text = { Text("移除") },
                        leadingIcon = { Icon(LearnIcons.Warning, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onRemove()
                        },
                        modifier = Modifier.testTag("review_all_remove_${item.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun UnenrolledSourceRow(
    source: ReviewSource,
    onEnroll: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val summary = buildString {
        val session = source.sessionTitle?.trim().orEmpty()
        if (session.isNotEmpty()) append("来自：$session")
        // 单行摘要用轻量可读化，避免 `$...$` / `\frac` 源码漏出；真正的公式排版见要点正文与练习简介。
        val body = markdownToReadableText(source.content)
        if (body.isNotEmpty()) {
            if (isNotEmpty()) append(" · ")
            append(body)
        }
    }.ifBlank { "来自：知识要点" }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("review_source_${source.id}"),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = source.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("review_source_title_${source.id}"),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("review_source_summary_${source.id}"),
                )
                Text(
                    text = if (source.suppressed) "未入队 · 曾手动移除，可重新加入" else "未入队 · 不参与到期与提醒",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("review_source_status_${source.id}"),
                )
            }
            Spacer(Modifier.width(8.dp))
            LearnOutlinedButton(
                onClick = onEnroll,
                modifier = Modifier.height(40.dp).testTag("review_source_join_${source.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                Text("加入复习", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 提醒与出题设置子页（复习 tab 内；与 SettingsScreen 复用同一套组件）
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewSettingsPage(
    settings: ReviewSettings,
    onSave: (ReviewSettings) -> Boolean,
    onTestNotification: () -> Boolean,
    onReschedule: () -> Unit,
    onExportIcs: () -> Unit,
    exportError: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    BackHandler(onBack = onBack)
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "提醒与出题设置",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
            },
            navigationIcon = {
                LearnIconButton(
                    icon = LearnIcons.Back,
                    contentDescription = "返回复习",
                    onClick = onBack,
                    tint = colors.onSurface,
                    modifier = Modifier.testTag("review_settings_back"),
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 30.dp),
        ) {
            ReviewSettingsEditor(settings = settings, onSave = onSave)
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(16.dp))
            ReviewPermissionsSection(
                onTestNotification = onTestNotification,
                onReschedule = onReschedule,
            )
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "导出与限制",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "导出全部未暂停的复习任务（按到期日）为 .ics 快照，含提醒时间；通过系统分享发送到日历或文件应用。这是快照，之后计划变化需要重新导出；不做系统日历双向同步。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            LearnOutlinedButton(
                onClick = onExportIcs,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("review_settings_export"),
            ) {
                Icon(LearnIcons.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("导出 .ics 复习计划")
            }
            exportError?.let { message ->
                Spacer(Modifier.height(8.dp))
                InfoBanner(
                    text = message,
                    icon = LearnIcons.Warning,
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    modifier = Modifier.testTag("review_export_error"),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "限制：不把现有 Flashcards 插件并入复习队列；Android 本地通知受系统省电/厂商策略影响可能延迟；强制停止应用后闹钟可能取消，重新打开应用会重排；未授予通知权限时仅应用内提醒。跨设备同时离线复习同一知识点按 LWW 合并（后同步者胜出）。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("review_settings_limits"),
            )
        }
    }
}

/** 顶栏「⋯ → 说明」：原主界面底部的提醒权限与同步说明收进 15sp 正文对话框。 */
@Composable
private fun ReviewInfoDialog(onDismiss: () -> Unit) {
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("review_info_dialog"),
        title = {
            Text(
                text = "复习说明",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Text(
                text = "提醒依赖系统通知与（Android 12+）精确闹钟权限；未授权时仅应用内可见。\n\n" +
                    "复习队列与出题设置随账号同步，未登录时本地完整可用。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // 原主界面底部说明的 testTag 随文案一并迁移，保持既有定位方式。
                modifier = Modifier.testTag("review_footer_note"),
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("review_info_close")) {
                Text("知道了", style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

/** 条目摘要：优先来源标题，其次清洗后的正文；都没有时给兜底文案。 */
private fun itemSummary(item: ReviewItem): String {
    val source = item.sourceTitle?.trim().orEmpty()
    // 单行摘要无法承载 MarkdownText，先用轻量转换把常见 LaTeX 变为可读文本，避免 `$...$` / `\frac` 漏出。
    val body = markdownToReadableText(item.content).take(80)
    return when {
        source.isNotEmpty() && body.isNotEmpty() -> "来自：$source · $body"
        source.isNotEmpty() -> "来自：$source"
        body.isNotEmpty() -> body
        else -> "来自：知识要点"
    }
}
