package com.mychen.learnharness.ui.components

import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewSettings
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * 复习界面的纯计算/文案辅助（不依赖 Android 与 Compose，便于单测）。
 *
 * 约定：
 * - 到期日取自 `item.fsrs.dueDay`（本地日历日 `YYYY-MM-DD`），字符串可直接按字典序比较；
 * - 完成标记按 `history[].at`（ISO 时间）换算到本地日历日归组；
 * - 逾期 = 未暂停且 `dueDay < today`；暂停项不进入到期/提醒/统计；
 * - 被稍后（snoozeUntil 未到）的到期项仍出现在日历与列表中，仅追加“已稍后至 HH:mm”提示。
 */
internal object ReviewDateText {

    const val UNKNOWN_DUE = "到期日未知"

    /** 解析 `YYYY-MM-DD`；非法/空返回 null。 */
    fun parseDate(raw: String?): LocalDate? {
        val text = raw?.trim().orEmpty()
        if (text.length != 10) return null
        return runCatching { LocalDate.parse(text) }.getOrNull()
    }

    fun parseInstant(raw: String?): Instant? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return null
        return runCatching { Instant.parse(text) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(text).toInstant() }.getOrNull()
    }

    /** 把 history[].at 归到本地日历日；无法解析时用前 10 位兜底。 */
    fun localDateOfHistory(entry: ReviewHistoryEntry, zone: ZoneId = ZoneId.systemDefault()): String? {
        val instant = parseInstant(entry.at)
        if (instant != null) return instant.atZone(zone).toLocalDate().toString()
        val text = entry.at.trim()
        return if (text.length >= 10) text.take(10) else null
    }

    fun weekdayLabel(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "周一"
        DayOfWeek.TUESDAY -> "周二"
        DayOfWeek.WEDNESDAY -> "周三"
        DayOfWeek.THURSDAY -> "周四"
        DayOfWeek.FRIDAY -> "周五"
        DayOfWeek.SATURDAY -> "周六"
        DayOfWeek.SUNDAY -> "周日"
    }

    fun two(value: Int): String = if (value < 10) "0$value" else value.toString()

    fun formatHm(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String {
        val time = instant.atZone(zone).toLocalTime()
        return "${two(time.hour)}:${two(time.minute)}"
    }

    /** 顶栏「当前时钟」：HH:mm:ss（每秒刷新）。 */
    fun clockText(nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val time = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalTime()
        return "${two(time.hour)}:${two(time.minute)}:${two(time.second)}"
    }

    /** 顶栏日期行：`2026年12月29日 周二`。 */
    fun dateLine(nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val date = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        return "${date.year}年${date.monthValue}月${date.dayOfMonth}日 ${weekdayLabel(date.dayOfWeek)}"
    }

    /** 顶栏副标题：`2026年12月29日 周二 · 14:03:05`。 */
    fun headerLine(nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        "${dateLine(nowMs, zone)} · ${clockText(nowMs, zone)}"

    fun reminderWhen(targetMs: Long, nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        val target = Instant.ofEpochMilli(targetMs).atZone(zone)
        val day = target.toLocalDate()
        val dayLabel = when (day) {
            today -> "今天"
            today.plusDays(1) -> "明天"
            else -> "${day.monthValue}月${day.dayOfMonth}日"
        }
        return "$dayLabel ${formatHm(target.toInstant(), zone)}"
    }

    fun reminderCountdown(targetMs: Long, nowMs: Long): String {
        val remain = targetMs - nowMs
        return when {
            remain <= 0L -> "即将提醒"
            remain < 60_000L -> "还有不到 1 分钟"
            remain < 3_600_000L -> "还有 ${remain / 60_000L} 分钟"
            else -> {
                val hours = remain / 3_600_000L
                val minutes = (remain % 3_600_000L) / 60_000L
                if (minutes == 0L) "还有 $hours 小时" else "还有 $hours 小时 $minutes 分钟"
            }
        }
    }
}

internal data class ReminderSummary(val text: String, val countdown: String?)

/** 「下次提醒」摘要：关闭/无计划/具体时间 + 倒计时。 */
internal fun reminderSummary(
    enabled: Boolean,
    nextReminderAt: Long?,
    nowMs: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): ReminderSummary {
    if (!enabled) return ReminderSummary("提醒已关闭", null)
    if (nextReminderAt == null) return ReminderSummary("暂无计划提醒", null)
    return ReminderSummary(
        text = "下次提醒：${ReviewDateText.reminderWhen(nextReminderAt, nowMs, zone)}",
        countdown = ReviewDateText.reminderCountdown(nextReminderAt, nowMs),
    )
}

// ---------------------------------------------------------------------------
// 评分文案
// ---------------------------------------------------------------------------

internal const val RATING_FORGOT = 1
internal const val RATING_HARD = 2
internal const val RATING_GOOD = 3
internal const val RATING_EASY = 4

internal val REVIEW_RATINGS: List<Int> = listOf(RATING_FORGOT, RATING_HARD, RATING_GOOD, RATING_EASY)

internal fun ratingLabel(rating: Int): String = when (rating) {
    RATING_FORGOT -> "忘记"
    RATING_HARD -> "模糊"
    RATING_GOOD -> "记得"
    RATING_EASY -> "轻松"
    else -> "未评分"
}

internal fun ratingHint(rating: Int): String = when (rating) {
    RATING_FORGOT -> "几乎完全想不起来，需要重新学"
    RATING_HARD -> "想起来了，但很吃力、不确定"
    RATING_GOOD -> "正常回忆起来，基本掌握"
    RATING_EASY -> "毫不费力，非常熟练"
    else -> ""
}

// ---------------------------------------------------------------------------
// 条目到期/完成/筛选
// ---------------------------------------------------------------------------

internal fun ReviewItem.dueDayText(): String = dueDay

internal fun ReviewItem.dueDate(): LocalDate? = ReviewDateText.parseDate(dueDayText())

/** 该条目当前是否处于「稍后提醒」窗口内（snoozeUntil 在未来）。 */
internal fun ReviewItem.snoozeActive(nowMs: Long): Boolean {
    val until = ReviewDateText.parseInstant(snoozeUntil) ?: return false
    return until.toEpochMilli() > nowMs
}

/** 计划在 date 到期（非暂停、dueDay == date）；含被稍后的条目（仍显示为到期）。 */
internal fun plannedOn(items: List<ReviewItem>, date: String): List<ReviewItem> =
    items.filter { !it.suspended && it.dueDayText() == date }

/** 今日待复习：非暂停且 dueDay <= today（含逾期），逾期在前、按到期日升序。 */
internal fun todayTasksOf(items: List<ReviewItem>, today: String): List<ReviewItem> =
    items.filter { !it.suspended && it.dueDayText().isNotBlank() && it.dueDayText() <= today }
        .sortedWith(compareBy<ReviewItem> { it.dueDayText() }.thenBy { it.title })

/** 逾期任务：非暂停且 dueDay < today。 */
internal fun overdueTasksOf(items: List<ReviewItem>, today: String): List<ReviewItem> =
    items.filter { !it.suspended && it.dueDayText().isNotBlank() && it.dueDayText() < today }
        .sortedWith(compareBy<ReviewItem> { it.dueDayText() }.thenBy { it.title })

/** 某日已完成数：history[].at 的本地日期等于 date 的条目数（同一条目同日多次只计一次）。 */
internal fun completedCountOn(
    items: List<ReviewItem>,
    date: String,
    zone: ZoneId = ZoneId.systemDefault(),
): Int = items.count { item ->
    item.history.any { ReviewDateText.localDateOfHistory(it, zone) == date }
}

/** 选中日期任务：今天包含全部逾期；其他日期仅该日到期项。 */
internal fun tasksForSelectedDate(items: List<ReviewItem>, selected: String, today: String): List<ReviewItem> =
    if (selected == today) {
        todayTasksOf(items, today)
    } else {
        plannedOn(items, selected).sortedWith(compareBy<ReviewItem> { it.title })
    }

/** 条目到期状态文案：逾期天数/今天到期/明天到期/具体日期，以及“已稍后至 HH:mm”。 */
internal fun taskStatusText(
    item: ReviewItem,
    today: LocalDate,
    nowMs: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): String {
    val due = item.dueDate()
    val base = when {
        due == null -> ReviewDateText.UNKNOWN_DUE
        due.isBefore(today) -> "已逾期 ${ChronoUnit.DAYS.between(due, today)} 天（${due.monthValue}月${due.dayOfMonth}日到期）"
        due == today -> "今天到期"
        due == today.plusDays(1) -> "明天到期"
        else -> "到期 ${due.monthValue}月${due.dayOfMonth}日"
    }
    val snoozed = if (item.snoozeActive(nowMs)) {
        ReviewDateText.parseInstant(item.snoozeUntil)?.let { " · 已稍后至 ${ReviewDateText.formatHm(it, zone)}" }.orEmpty()
    } else {
        ""
    }
    return base + snoozed
}

/** 「上次复习：2026-12-20 · 记得」或「尚未复习」。 */
internal fun lastReviewedText(item: ReviewItem, zone: ZoneId = ZoneId.systemDefault()): String {
    val last = item.history.lastOrNull() ?: return "尚未复习"
    val date = ReviewDateText.localDateOfHistory(last, zone) ?: last.at.take(10)
    return "上次复习：$date · ${ratingLabel(last.rating)}"
}

/** 日历条目完成标记的本地日期集合（用于展示/测试）。 */
internal fun completedDatesOf(item: ReviewItem, zone: ZoneId = ZoneId.systemDefault()): Set<String> =
    item.history.mapNotNull { ReviewDateText.localDateOfHistory(it, zone) }.toSet()

// ---------------------------------------------------------------------------
// 题量/难度生效值与日历模型
// ---------------------------------------------------------------------------

internal fun effectiveCount(itemId: String, settings: ReviewSettings): Int =
    settings.overrides[itemId]?.questionCount ?: settings.quiz.perPointCount

internal fun effectiveDifficulty(itemId: String, settings: ReviewSettings): Difficulty =
    settings.overrides[itemId]?.difficulty ?: settings.quiz.difficulty

internal fun itemOverrideOf(itemId: String, settings: ReviewSettings): Override? = settings.overrides[itemId]

/** 题量与难度概览：`题量 2 题 · 难度 标准`（单点覆盖时追加标记）。 */
internal fun taskMetaText(itemId: String, settings: ReviewSettings): String {
    val count = effectiveCount(itemId, settings)
    val difficulty = effectiveDifficulty(itemId, settings)
    val overridden = itemOverrideOf(itemId, settings) != null
    val suffix = if (overridden) " · 已单点设置" else ""
    return "题量 $count 题 · 难度 ${difficulty.label}$suffix"
}

internal fun difficultyLabelOf(difficulty: Difficulty): String = difficulty.label

/** 月历中的一天（由纯函数计算，便于测试）。 */
internal data class ReviewCalendarDay(
    val date: LocalDate,
    val inMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    /** 当天计划到期（非暂停 dueDay == date）数量。 */
    val dueCount: Int,
    /** 当天有复习记录的条目数（完成标记）。 */
    val completedCount: Int,
    /** 过去日期仍未完成的数量（到期日 < today 且 dueDay == date）。 */
    val overdueCount: Int,
    /** 是否显示逾期警示（过去日期有未完成项，或今天仍有逾期项）。 */
    val hasOverdue: Boolean,
)

/**
 * 生成月历网格（周一为一周第一天，固定 6 行 = 42 格，含前后月补位）。
 * 过去的日期若仍有计划到期项，视为逾期（红字 + 逾期数）；今天若仍有更早到期的逾期项，显示红点。
 */
internal fun buildReviewMonth(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    items: List<ReviewItem>,
    weeks: Int = 6,
    zone: ZoneId = ZoneId.systemDefault(),
): List<List<ReviewCalendarDay>> {
    val first = month.atDay(1)
    val gridStart = first.minusDays((first.dayOfWeek.value - 1).toLong())
    val todayStr = today.toString()
    val hasAnyOverdueForToday = overdueTasksOf(items, todayStr).isNotEmpty()
    val dueByDate = items.filter { !it.suspended && it.dueDayText().isNotBlank() }
        .groupingBy { it.dueDayText() }.eachCount()
    val completedByDate = HashMap<String, Int>()
    for (item in items) {
        // 同一条目同日只计一次（completedDatesOf 返回 set）；按条目计数。
        for (date in completedDatesOf(item, zone)) {
            completedByDate[date] = (completedByDate[date] ?: 0) + 1
        }
    }
    return (0 until weeks).map { week ->
        (0 until 7).map { dayOfWeek ->
            val date = gridStart.plusDays((week * 7 + dayOfWeek).toLong())
            val key = date.toString()
            val due = dueByDate[key] ?: 0
            val overdue = if (date.isBefore(today)) due else 0
            ReviewCalendarDay(
                date = date,
                inMonth = YearMonth.from(date) == month,
                isToday = date == today,
                isSelected = date == selected,
                dueCount = due,
                completedCount = completedByDate[key] ?: 0,
                overdueCount = overdue,
                hasOverdue = overdue > 0 || (date == today && hasAnyOverdueForToday),
            )
        }
    }
}

/** 日历格无障碍描述：`12月29日，到期 2 个，完成 1 个，已逾期，今天，已选中`。 */
internal fun calendarDayDescription(day: ReviewCalendarDay): String = buildString {
    append("${day.date.monthValue}月${day.date.dayOfMonth}日")
    if (day.isToday) append("，今天")
    if (day.isSelected) append("，已选中")
    if (day.dueCount > 0) append("，到期 ${day.dueCount} 个")
    if (day.completedCount > 0) append("，已完成 ${day.completedCount} 个")
    if (day.overdueCount > 0) append("，逾期 ${day.overdueCount} 个")
    else if (day.hasOverdue) append("，有逾期任务")
}

/** 把月历选中日期的标题格式化：`12月29日`。 */
internal fun selectedDayLabel(date: LocalDate): String = "${date.monthValue}月${date.dayOfMonth}日"

/** 已入队条目的排序：未暂停优先，其次按到期日与标题。 */
internal fun sortedAllItems(items: List<ReviewItem>): List<ReviewItem> =
    items.sortedWith(
        compareBy<ReviewItem> { it.suspended }
            .thenBy { it.dueDayText().ifBlank { "9999-12-31" } }
            .thenBy { it.title },
    )
