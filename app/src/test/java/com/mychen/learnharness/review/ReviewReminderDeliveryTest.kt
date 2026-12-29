package com.mychen.learnharness.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 提醒触发逻辑（不依赖 Android Framework；注入 store/scheduler/marker/notifier）：
 * 每日摘要、无任务不发、无权限不发且不记已发、稍后提醒清空 snooze、过期/未到点/暂停项忽略。
 */
class ReviewReminderDeliveryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val zone = java.time.ZoneId.systemDefault()
    private val now = ReviewTime.atLocalTime("2027-01-02", 20, 0, zone)
    private val today = ReviewTime.localDay(now, zone)
    private val tomorrow = Fsrs.addDays(today, 1)

    private val marker = InMemoryReviewReminderMarker()
    private val scheduler = RecordingScheduler()
    private val notifier = RecordingNotifier()
    private lateinit var store: ReviewStore

    private fun newStore(): ReviewStore = ReviewStore(File(tempFolder.root, "review"), clock = { now })

    private fun item(
        id: String,
        dueDay: String = today,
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

    private fun setup(vararg items: ReviewItem) {
        store = newStore()
        for (item in items) store.applyRemoteItem(item)
    }

    // -----------------------------------------------------------------------
    // 每日摘要
    // -----------------------------------------------------------------------

    @Test
    fun `daily digest is posted for due items and marks today sent`() {
        setup(
            item("a", today, "今日甲"),
            item("b", tomorrow, "明日乙"),
            item("c", Fsrs.addDays(today, -1), "逾期丙"),
        )
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now, zone)

        assertEquals(1, notifier.digests.size)
        val digest = notifier.digests.single()
        assertEquals("该复习了 · 2 个知识点", digest.title)
        assertEquals("· 逾期丙\n· 今日甲\n其中 1 个已逾期", digest.body)
        assertEquals(2, digest.count)
        assertEquals(1, digest.overdueCount)
        assertEquals(today, marker.dailySentDay)
        assertEquals(1, scheduler.calls)

        // 同一天再次触发（例如时区/时间调整后重排）：不重复发
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now + 60_000, zone)
        assertEquals(1, notifier.digests.size)
        assertEquals(2, scheduler.calls)
    }

    @Test
    fun `daily digest is not posted when there are no due tasks and the day is not marked sent`() {
        setup(item("future", tomorrow), item("paused", today, suspended = true), item("snoozed", today, snoozeUntil = ReviewTime.iso(now + 10 * 60_000)))
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now, zone)
        assertTrue(notifier.digests.isEmpty())
        assertNull(marker.dailySentDay)
        assertEquals(1, scheduler.calls)
    }

    @Test
    fun `daily digest is not posted without notification permission and retries later same day`() {
        setup(item("a", today, "今日甲"))
        notifier.enabled = false
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now, zone)
        assertTrue(notifier.digests.isEmpty())
        assertNull("未授权不应记为已发", marker.dailySentDay)

        // 用户随后授权（同一天、提醒时间已过也不再自动触发每日；但 ViewModel 重新调用时若已授权仍可补发）
        notifier.enabled = true
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now + 60_000, zone)
        assertEquals(1, notifier.digests.size)
        assertEquals(today, marker.dailySentDay)
    }

    @Test
    fun `daily digest is not posted when reminder setting is disabled`() {
        setup(item("a", today, "今日甲"))
        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderEnabled = false)), now)
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now, zone)
        assertTrue(notifier.digests.isEmpty())
        assertNull(marker.dailySentDay)
        assertEquals(1, scheduler.calls)
    }

    @Test
    fun `next day sends again even if yesterday was marked sent`() {
        setup(item("a", today, "今日甲"))
        marker.dailySentDay = Fsrs.addDays(today, -1)
        ReviewReminderDelivery.handleDaily(store, scheduler, marker, notifier, now, zone)
        assertEquals(1, notifier.digests.size)
        assertEquals(today, marker.dailySentDay)
    }

    // -----------------------------------------------------------------------
    // 稍后提醒
    // -----------------------------------------------------------------------

    @Test
    fun `snooze reminder posts only that item and clears its snooze until`() {
        val snoozeAt = now - 1_000
        setup(
            item("a", today, "今日甲", snoozeUntil = ReviewTime.iso(snoozeAt)),
            item("b", today, "今日乙"),
            item("c", today, "暂停丙", suspended = true, snoozeUntil = ReviewTime.iso(snoozeAt)),
        )
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "a", now, zone)

        assertEquals(1, notifier.snoozes.size)
        val (itemId, digest) = notifier.snoozes.single()
        assertEquals("a", itemId)
        assertEquals("该复习了 · 1 个知识点", digest.title)
        assertEquals("· 今日甲", digest.body)
        assertEquals(1, scheduler.calls)

        val after = store.currentState().items["a"]!!
        assertNull("稍后提醒发出后应清空 snoozeUntil", after.snoozeUntil)
        // 清空 snooze 更新 updatedAt：max(now, old+1)（条目创建于同一毫秒 now → now+1）
        assertEquals(ReviewTime.iso(now + 1), after.updatedAt)
        // 其它条目不受影响
        assertNotNull(store.currentState().items["b"])
        assertNull(store.currentState().items["b"]!!.snoozeUntil) // b 本来无 snooze
        assertNotNull(store.currentState().items["c"]!!.snoozeUntil) // 暂停项保留（不会被误清）
    }

    @Test
    fun `snooze reminder keeps snooze when notifications are disabled`() {
        setup(item("a", today, "今日甲", snoozeUntil = ReviewTime.iso(now - 1_000)))
        notifier.enabled = false
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "a", now, zone)
        assertTrue(notifier.snoozes.isEmpty())
        assertNotNull("未授权提醒时不丢 snooze", store.currentState().items["a"]!!.snoozeUntil)
        assertEquals(1, scheduler.calls)
    }

    @Test
    fun `stale snooze alarm whose snooze was rescheduled to the future is ignored`() {
        setup(item("a", today, "今日甲", snoozeUntil = ReviewTime.iso(now + 10 * 60_000)))
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "a", now, zone)
        assertTrue(notifier.snoozes.isEmpty())
        assertNotNull(store.currentState().items["a"]!!.snoozeUntil)
    }

    @Test
    fun `snooze reminder is ignored when item is missing suspended or reminder disabled`() {
        setup(
            item("suspended", today, "暂停", suspended = true, snoozeUntil = ReviewTime.iso(now - 1_000)),
            item("normal", today, "正常", snoozeUntil = ReviewTime.iso(now - 1_000)),
        )
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "missing", now, zone)
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "suspended", now, zone)
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, null, now, zone)
        assertTrue(notifier.snoozes.isEmpty())

        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderEnabled = false)), now)
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "normal", now, zone)
        assertTrue(notifier.snoozes.isEmpty())
        assertNotNull(store.currentState().items["normal"]!!.snoozeUntil)
    }

    @Test
    fun `snooze reminder tolerates alarm firing slightly early but not before its time`() {
        setup(item("a", today, "今日甲", snoozeUntil = ReviewTime.iso(now + 500)))
        ReviewReminderDelivery.handleSnooze(store, scheduler, notifier, "a", now, zone)
        assertEquals(1, notifier.snoozes.size)
        assertNull(store.currentState().items["a"]!!.snoozeUntil)
    }

    // -----------------------------------------------------------------------
    // 替身
    // -----------------------------------------------------------------------

    private class RecordingScheduler : ReviewReminderScheduling {
        var calls = 0
        override fun scheduleAll() {
            calls++
        }
    }

    private class RecordingNotifier : ReviewNotifier {
        var enabled = true
        val digests = mutableListOf<ReviewDigest>()
        val snoozes = mutableListOf<Pair<String, ReviewDigest>>()

        override fun areNotificationsEnabled(): Boolean = enabled

        override fun showDigest(digest: ReviewDigest): Boolean {
            if (!enabled) return false
            digests += digest
            return true
        }

        override fun showSnooze(digest: ReviewDigest, itemId: String): Boolean {
            if (!enabled) return false
            snoozes += itemId to digest
            return true
        }

        override fun showTest(): Boolean = enabled
    }
}
