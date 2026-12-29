package com.mychen.learnharness.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

/** 提醒时间/摘要纯计算（每日触发、稍后触发、摘要文案、无任务不发）。 */
class ReviewReminderPlanTest {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val now = ReviewTime.atLocalTime("2027-01-02", 19, 30)
    private val today = ReviewTime.localDay(now, zone)
    private val tomorrow = Fsrs.addDays(today, 1)

    private fun item(
        id: String,
        dueDay: String,
        title: String = "知识点$id",
        suspended: Boolean = false,
        snoozeUntil: String? = null,
    ): ReviewItem = ReviewItem(
        id = id,
        origin = ReviewLimits.ORIGIN_DESKTOP,
        sourceId = id,
        title = title,
        content = "内容",
        createdAt = ReviewTime.iso(now),
        updatedAt = ReviewTime.iso(now),
        fsrs = Fsrs.createCard(dueDay, now),
        suspended = suspended,
        snoozeUntil = snoozeUntil,
    )

    // -----------------------------------------------------------------------
    // 每日触发时间
    // -----------------------------------------------------------------------

    @Test
    fun `parse reminder time accepts valid and falls back to 20 00`() {
        assertEquals(20 to 0, ReviewReminderPlan.parseReminderTime("20:00"))
        assertEquals(7 to 5, ReviewReminderPlan.parseReminderTime("07:05"))
        assertEquals(0 to 0, ReviewReminderPlan.parseReminderTime("00:00"))
        assertEquals(23 to 59, ReviewReminderPlan.parseReminderTime("23:59"))
        assertEquals(20 to 0, ReviewReminderPlan.parseReminderTime("25:99"))
        assertEquals(20 to 0, ReviewReminderPlan.parseReminderTime("8:00"))
        assertEquals(20 to 0, ReviewReminderPlan.parseReminderTime(""))
    }

    @Test
    fun `next daily trigger is today when reminder time is still ahead`() {
        val trigger = ReviewReminderPlan.nextDailyTriggerMs("20:00", now, zone)
        assertEquals(ReviewTime.atLocalTime(today, 20, 0, zone), trigger)
    }

    @Test
    fun `next daily trigger is tomorrow when reminder time has passed or equals now`() {
        val at20 = ReviewTime.atLocalTime(today, 20, 0, zone)
        assertEquals(ReviewTime.atLocalTime(tomorrow, 20, 0, zone), ReviewReminderPlan.nextDailyTriggerMs("20:00", at20, zone))
        assertEquals(ReviewTime.atLocalTime(tomorrow, 20, 0, zone), ReviewReminderPlan.nextDailyTriggerMs("20:00", at20 + 60_000, zone))
        // 提前 1ms：20:00 仍未来到 → 今天
        assertEquals(at20, ReviewReminderPlan.nextDailyTriggerMs("20:00", at20 - 1, zone))
    }

    @Test
    fun `next daily trigger skips a day already marked as sent`() {
        // 已发标记 = 今天；当前 19:30（20:00 尚未到）→ 明天，不重复发今天
        val trigger = ReviewReminderPlan.nextDailyTriggerMs("20:00", now, zone, alreadySentDay = today)
        assertEquals(ReviewTime.atLocalTime(tomorrow, 20, 0, zone), trigger)
        // 已发标记是昨天（跨天残留）→ 今天
        val trigger2 = ReviewReminderPlan.nextDailyTriggerMs("20:00", now, zone, alreadySentDay = Fsrs.addDays(today, -1))
        assertEquals(ReviewTime.atLocalTime(today, 20, 0, zone), trigger2)
    }

    @Test
    fun `custom reminder time 07 30 after midnight computes same day`() {
        val early = ReviewTime.atLocalTime(today, 7, 0, zone)
        assertEquals(ReviewTime.atLocalTime(today, 7, 30, zone), ReviewReminderPlan.nextDailyTriggerMs("07:30", early, zone))
    }

    // -----------------------------------------------------------------------
    // 提醒包含 / 摘要
    // -----------------------------------------------------------------------

    @Test
    fun `due reminder items include overdue and today but exclude future suspended and active snoozes`() {
        val activeSnooze = ReviewTime.iso(now + 10 * 60_000)
        val expiredSnooze = ReviewTime.iso(now - 1_000)
        val items = listOf(
            item("overdue", Fsrs.addDays(today, -2), "逾期项"),
            item("today", today, "今日项"),
            item("future", tomorrow, "未来项"),
            item("suspended", today, "暂停项", suspended = true),
            item("snoozed", today, "稍后项", snoozeUntil = activeSnooze),
            item("snoozeExpired", today, "稍后已到项", snoozeUntil = expiredSnooze),
        )
        val due = ReviewReminderPlan.dueReminderItems(items, today, now)
        assertEquals(setOf("overdue", "today", "snoozeExpired"), due.map { it.id }.toSet())
        // 排序：逾期在前（按 dueDay），再按标题
        assertEquals("overdue", due.first().id)
        // 逾期数量：未暂停且 dueDay < today（暂停的逾期项不计）→ 仅 overdue 1 个
        assertEquals(1, ReviewReminderPlan.overdueCount(items, today))
        assertTrue(ReviewReminderPlan.reminderEligible(items[0], today, now))
        assertFalse(ReviewReminderPlan.reminderEligible(items[3], today, now))
        assertFalse(ReviewReminderPlan.reminderEligible(items[4], today, now))
        assertTrue(ReviewReminderPlan.reminderEligible(items[5], today, now))
    }

    @Test
    fun `digest is null when there are no due tasks`() {
        val items = listOf(item("future", tomorrow), item("suspended", today, suspended = true))
        assertNull(ReviewReminderPlan.digestFor(items, today, now))
        assertNull(ReviewReminderPlan.buildDigest(emptyList(), today))
    }

    @Test
    fun `digest title counts items and body lists up to three titles with overdue suffix`() {
        val items = listOf(
            item("a", Fsrs.addDays(today, -1), "逾期一"),
            item("b", today, "今日二"),
            item("c", today, "今日三"),
            item("d", today, "今日四"),
        )
        val digest = ReviewReminderPlan.digestFor(items, today, now)!!
        assertEquals("该复习了 · 4 个知识点", digest.title)
        assertEquals(4, digest.count)
        assertEquals(1, digest.overdueCount)
        val lines = digest.body.split("\n")
        assertEquals(
            listOf("· 逾期一", "· 今日二", "· 今日三", "等 4 个", "其中 1 个已逾期"),
            lines,
        )
    }

    @Test
    fun `digest without overdue lists at most three and no overdue line`() {
        val items = listOf(item("a", today, "甲"), item("b", today, "乙"))
        val digest = ReviewReminderPlan.digestFor(items, today, now)!!
        assertEquals("该复习了 · 2 个知识点", digest.title)
        assertEquals("· 甲\n· 乙", digest.body)
        assertEquals(0, digest.overdueCount)

        val three = listOf(item("a", today, "甲"), item("b", today, "乙"), item("c", today, "丙"))
        val threeDigest = ReviewReminderPlan.buildDigest(three, today)!!
        assertEquals("· 甲\n· 乙\n· 丙", threeDigest.body)
        assertFalse(threeDigest.body.contains("等 "))
    }

    @Test
    fun `snooze digest describes only that item`() {
        val snoozeAt = now + 10 * 60_000
        val one = item("a", today, "甲", snoozeUntil = ReviewTime.iso(snoozeAt))
        val digest = ReviewReminderPlan.snoozeDigestFor(one, now, zone)!!
        assertEquals("该复习了 · 1 个知识点", digest.title)
        assertEquals("· 甲", digest.body)
        // 无 snooze 的条目不适合作稍后提醒
        assertNull(ReviewReminderPlan.snoozeDigestFor(item("b", today, "乙"), now, zone))
    }

    // -----------------------------------------------------------------------
    // 稍后 alarm 时间
    // -----------------------------------------------------------------------

    @Test
    fun `future snooze alarms include only future non-suspended due items`() {
        val at10 = ReviewTime.iso(now + 10 * 60_000)
        val at60 = ReviewTime.iso(now + 60 * 60_000)
        val past = ReviewTime.iso(now - 1_000)
        val futureItemSnooze = ReviewTime.iso(now + 10 * 60_000)
        val items = listOf(
            item("a", today, snoozeUntil = at60),
            item("b", today, snoozeUntil = at10),
            item("past", today, snoozeUntil = past),
            item("none", today),
            item("suspended", today, suspended = true, snoozeUntil = at10),
            // 未来才到期，但 snoozeUntil 在那之前 → 不安排（到点当天还未到期）
            item("future", Fsrs.addDays(today, 5), snoozeUntil = futureItemSnooze),
        )
        val alarms = ReviewReminderPlan.futureSnoozeAlarms(items, now, zone)
        assertEquals(listOf("b", "a"), alarms.map { it.itemId })
        assertEquals(ReviewTime.parseMs(at10), alarms[0].atMs)
        assertEquals(ReviewTime.parseMs(at60), alarms[1].atMs)
    }

    @Test
    fun `snooze alarm is scheduled for an item whose snooze time falls on its due day`() {
        val tomorrowNoon = ReviewTime.atLocalTime(tomorrow, 12, 0, zone)
        val items = listOf(item("tomorrow", tomorrow, snoozeUntil = ReviewTime.iso(tomorrowNoon)))
        val alarms = ReviewReminderPlan.futureSnoozeAlarms(items, now, zone)
        assertEquals(listOf("tomorrow"), alarms.map { it.itemId })
        assertEquals(tomorrowNoon, alarms.single().atMs)
    }
}
