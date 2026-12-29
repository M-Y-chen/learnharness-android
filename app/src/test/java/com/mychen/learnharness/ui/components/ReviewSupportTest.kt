package com.mychen.learnharness.ui.components

import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.ui.screens.TEST_OVERDUE_DAY
import com.mychen.learnharness.ui.screens.TEST_TODAY
import com.mychen.learnharness.ui.screens.TEST_TOMORROW
import com.mychen.learnharness.ui.screens.defaultTestItems
import com.mychen.learnharness.ui.screens.testDayMs
import com.mychen.learnharness.ui.screens.testIso
import com.mychen.learnharness.ui.screens.testNowMs
import com.mychen.learnharness.ui.screens.testReviewState
import com.mychen.learnharness.ui.screens.testSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** 复习界面纯逻辑（无 Compose/Android）：时钟/提醒摘要、到期/逾期/完成分组、月历网格、状态文案。 */
class ReviewSupportTest {

    private val nowMs = testNowMs() // 2026-12-29 14:03:05 本地时间
    private val today = LocalDate.parse(TEST_TODAY)
    private val items = defaultTestItems()

    @Test
    fun `clock and date header use local time`() {
        assertEquals("14:03:05", ReviewDateText.clockText(nowMs))
        assertEquals("2026年12月29日 周二", ReviewDateText.dateLine(nowMs))
        assertEquals("2026年12月29日 周二 · 14:03:05", ReviewDateText.headerLine(nowMs))
    }

    @Test
    fun `reminder summary shows today time countdown and off state`() {
        val twenty = testDayMs(TEST_TODAY, 20, 0)
        val summary = reminderSummary(enabled = true, nextReminderAt = twenty, nowMs = nowMs)
        assertEquals("下次提醒：今天 20:00", summary.text)
        assertEquals("还有 5 小时 56 分钟", summary.countdown)

        val disabled = reminderSummary(enabled = false, nextReminderAt = twenty, nowMs = nowMs)
        assertEquals("提醒已关闭", disabled.text)
        assertNull(disabled.countdown)

        val none = reminderSummary(enabled = true, nextReminderAt = null, nowMs = nowMs)
        assertEquals("暂无计划提醒", none.text)
        assertNull(none.countdown)

        // 明天 20:00（从 12-29 14:03 起还有 29 小时 56 分）
        val tomorrow = testDayMs(TEST_TOMORROW, 20, 0)
        val next = reminderSummary(enabled = true, nextReminderAt = tomorrow, nowMs = nowMs)
        assertEquals("下次提醒：明天 20:00", next.text)
        assertEquals("还有 29 小时 56 分钟", next.countdown)

        // 跨到后天 → 显示具体日期
        val later = testDayMs("2026-12-31", 20, 0)
        assertEquals("下次提醒：12月31日 20:00", reminderSummary(true, later, nowMs).text)

        // 已到时间点
        val dueNow = reminderSummary(true, nowMs, nowMs)
        assertEquals("即将提醒", dueNow.countdown)
    }

    @Test
    fun `today tasks include overdue sorted by due day and exclude suspended`() {
        val todayTasks = todayTasksOf(items, TEST_TODAY)
        assertEquals(listOf("条件概率", "贝叶斯公式"), todayTasks.map { it.title })
        assertEquals(listOf("android:note:nB", "android:note:nA"), todayTasks.map { it.id })

        val overdue = overdueTasksOf(items, TEST_TODAY)
        assertEquals(listOf("条件概率"), overdue.map { it.title })

        // 暂停项不进今天任务/逾期/日历到期
        assertTrue(todayTasks.none { it.id == "android:note:nD" })
        assertTrue(overdue.none { it.id == "android:note:nD" })
        assertTrue(plannedOn(items, "2026-12-28").isEmpty())
    }

    @Test
    fun `selected date uses planned items except today includes overdue`() {
        assertEquals(listOf("条件概率", "贝叶斯公式"), tasksForSelectedDate(items, TEST_TODAY, TEST_TODAY).map { it.title })
        assertEquals(listOf("全概率公式"), tasksForSelectedDate(items, TEST_TOMORROW, TEST_TODAY).map { it.title })
        assertEquals(listOf("条件概率"), tasksForSelectedDate(items, TEST_OVERDUE_DAY, TEST_TODAY).map { it.title })
        assertTrue(tasksForSelectedDate(items, "2026-12-25", TEST_TODAY).isEmpty())
    }

    @Test
    fun `completed count groups history by local date and dedups items`() {
        assertEquals(1, completedCountOn(items, TEST_TODAY))
        assertEquals(1, completedCountOn(items, "2026-12-27"))
        assertEquals(0, completedCountOn(items, "2026-12-28"))
        // 同一条目同日多条历史只算 1（history 的本地日期集合去重）
        val twice = items.first().copy(
            history = items.first().history + items.first().history,
        )
        assertEquals(1, completedCountOn(listOf(twice), "2026-12-27"))
    }

    @Test
    fun `status text covers overdue today tomorrow future and snooze`() {
        val a = items.first { it.id == "android:note:nA" }
        val b = items.first { it.id == "android:note:nB" }
        val c = items.first { it.id == "android:note:nC" }
        assertEquals("今天到期", taskStatusText(a, today, nowMs))
        assertEquals("已逾期 3 天（12月26日到期）", taskStatusText(b, today, nowMs))
        assertEquals("明天到期", taskStatusText(c, today, nowMs))
        assertEquals("到期 1月2日", taskStatusText(c.copy(fsrs = c.fsrs.copy(dueDay = "2027-01-02")), today, nowMs))

        // snooze 未到：追加“已稍后至 HH:mm”
        val snoozed = b.copy(snoozeUntil = testIso(TEST_TODAY, 14, 13))
        assertEquals("已逾期 3 天（12月26日到期） · 已稍后至 14:13", taskStatusText(snoozed, today, nowMs))
        assertTrue(snoozed.snoozeActive(nowMs))
        // snooze 已过期：不再提示
        val stale = b.copy(snoozeUntil = testIso(TEST_TODAY, 13, 0))
        assertEquals("已逾期 3 天（12月26日到期）", taskStatusText(stale, today, nowMs))
        assertFalse(stale.snoozeActive(nowMs))
    }

    @Test
    fun `last reviewed text and meta use override fallback`() {
        val a = items.first { it.id == "android:note:nA" }
        val b = items.first { it.id == "android:note:nB" }
        assertEquals("上次复习：2026-12-27 · 记得", lastReviewedText(a))
        assertEquals("尚未复习", lastReviewedText(b))
        assertEquals("上次复习：2026-12-29 · 轻松", lastReviewedText(items.first { it.id == "android:note:nC" }))

        val settings = testSettings()
        assertEquals("题量 5 题 · 难度 挑战 · 已单点设置", taskMetaText("android:note:nA", settings))
        assertEquals("题量 2 题 · 难度 标准", taskMetaText("android:note:nB", settings))
        assertEquals(5, effectiveCount("android:note:nA", settings))
        assertEquals(2, effectiveCount("android:note:nB", settings))
        assertEquals("挑战", effectiveDifficulty("android:note:nA", settings).label)
    }

    @Test
    fun `calendar grid starts on monday and marks due completed overdue and today`() {
        val month = YearMonth.of(2026, 12)
        val weeks = buildReviewMonth(month, today, today, items)
        assertEquals(6, weeks.size)
        assertTrue(weeks.all { it.size == 7 })
        // 2026-12-01 是周二 → 网格第一格是 2026-11-30（周一）
        assertEquals(LocalDate.of(2026, 11, 30), weeks.first().first().date)
        assertFalse(weeks.first().first().inMonth)
        assertEquals(LocalDate.of(2026, 12, 1), weeks.first()[1].date)
        assertTrue(weeks.first()[1].inMonth)

        fun day(date: String) = weeks.flatten().first { it.date == LocalDate.parse(date) }

        val d26 = day("2026-12-26")
        assertEquals(1, d26.dueCount)
        assertEquals(1, d26.overdueCount)
        assertTrue(d26.hasOverdue)

        val d27 = day("2026-12-27")
        assertEquals(0, d27.dueCount)
        assertEquals(1, d27.completedCount)
        assertFalse(d27.hasOverdue)

        val d29 = day(TEST_TODAY)
        assertTrue(d29.isToday)
        assertTrue(d29.isSelected)
        assertEquals(1, d29.dueCount) // nA；nB 逾期显示在原到期日
        assertEquals(1, d29.completedCount) // nC 今天已复习
        assertTrue(d29.hasOverdue) // 今天仍有逾期任务（nB）→ 红点；逾期仍记在原到期日
        assertEquals(0, d29.overdueCount)

        val d30 = day(TEST_TOMORROW)
        assertEquals(1, d30.dueCount)
        assertEquals(0, d30.overdueCount)
        assertFalse(d30.hasOverdue)
    }

    @Test
    fun `calendar day descriptions are accessible`() {
        val weeks = buildReviewMonth(YearMonth.of(2026, 12), today, today, items)
        val d26 = weeks.flatten().first { it.date == LocalDate.parse(TEST_OVERDUE_DAY) }
        assertEquals("12月26日，到期 1 个，逾期 1 个", calendarDayDescription(d26))

        val d29 = weeks.flatten().first { it.date == today }
        assertEquals("12月29日，今天，已选中，到期 1 个，已完成 1 个，有逾期任务", calendarDayDescription(d29))
    }

    @Test
    fun `all items sort active first then due day`() {
        val sorted = sortedAllItems(items)
        assertEquals("android:note:nD", sorted.last().id) // 暂停项最后
        assertEquals(listOf("android:note:nB", "android:note:nA", "android:note:nC"), sorted.dropLast(1).map { it.id })
    }

    @Test
    fun `user-facing review state exposes sources and counts for ui`() {
        val state = testReviewState()
        assertEquals(TEST_TODAY, state.today)
        assertEquals(2, state.dueCount)
        assertEquals(1, state.overdueCount)
        assertEquals(2, state.unenrolledSources.size)
        assertNotNull(state.unenrolledSources.firstOrNull { it.id == "nF" && it.suppressed })
        assertNull(state.findItem("android:note:missing"))
        // 非暂停项：nA/nB/nC = 3；nD 暂停不计入
        assertEquals(3, state.items.count { !it.suspended })
    }

    @Test
    fun `rating labels and hints cover all four levels`() {
        assertEquals(listOf("忘记", "模糊", "记得", "轻松"), REVIEW_RATINGS.map { ratingLabel(it) })
        assertTrue(ratingHint(RATING_FORGOT).contains("想不起来"))
        assertTrue(ratingHint(RATING_EASY).contains("毫不费力"))
        assertEquals("未评分", ratingLabel(0))
    }

    @Test
    fun `parse invalid values gracefully`() {
        assertNull(ReviewDateText.parseDate(""))
        assertNull(ReviewDateText.parseDate("2026-13-40"))
        assertNull(ReviewDateText.parseDate("2026-12-1"))
        assertEquals("2026-12-29", ReviewDateText.parseDate("2026-12-29")?.toString())
        assertNull(ReviewDateText.parseInstant("not-a-time"))
        // dueDay 缺失时由 fsrs.due 推导本地日期（core 的 ReviewItem.dueDay 兜底）
        val item: ReviewItem = items.first().copy(fsrs = items.first().fsrs.copy(dueDay = null), snoozeUntil = "bad")
        assertFalse(item.snoozeActive(nowMs))
        assertEquals("2026-12-29", item.dueDayText())
        assertEquals("今天到期", taskStatusText(item, today, nowMs))
    }
}
