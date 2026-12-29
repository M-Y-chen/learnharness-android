package com.mychen.learnharness.review

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.MainActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

/**
 * 提醒调度/通知的 Android 集成（Robolectric）：
 * AlarmManager 每日 + 稍后闹钟时间、精确/非精确降级、提醒关闭取消、Receiver 触发通知（标题/正文/open_review）、
 * 通知权限拒绝静默、稍后提醒清空 snooze、系统广播重排。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReviewReminderAndroidTest {

    private lateinit var context: Context
    private lateinit var store: ReviewStore
    private lateinit var alarmManager: AlarmManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var marker: InMemoryReviewReminderMarker
    private var fixedNow: Long = ReviewTime.atLocalTime("2027-01-02", 19, 30)

    private val today: String get() = Fsrs.studyDay(fixedNow)
    private val tomorrow: String get() = Fsrs.addDays(today, 1)

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        store = ReviewStore.shared(ReviewReminderScheduler.reviewDirectory(context))
        store.clearAll()
        alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        marker = InMemoryReviewReminderMarker()
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        shadowOf(alarmManager).scheduledAlarms // touch
    }

    @After
    fun tearDown() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        store.clearAll()
    }

    private fun item(
        id: String,
        dueDay: String,
        title: String = "知识点$id",
        suspended: Boolean = false,
        snoozeUntil: String? = null,
        updatedAtMs: Long = fixedNow,
    ): ReviewItem = ReviewItem(
        id = id,
        origin = ReviewLimits.ORIGIN_DESKTOP,
        sourceId = id,
        title = title,
        content = "内容",
        createdAt = ReviewTime.iso(updatedAtMs),
        updatedAt = ReviewTime.iso(updatedAtMs),
        fsrs = Fsrs.createCard(dueDay, updatedAtMs),
        suspended = suspended,
        snoozeUntil = snoozeUntil,
    )

    private fun scheduler(now: () -> Long = { fixedNow }): ReviewReminderScheduler =
        ReviewReminderScheduler(context, store, clock = now, marker = marker)

    private fun alarms(): List<ShadowAlarmManager.ScheduledAlarm> = shadowOf(alarmManager).scheduledAlarms

    private fun dailyAlarms() = alarms().filter { shadowOf(it.operation).savedIntent.action == ReviewNotificationReceiver.ACTION_REVIEW_DAILY }

    private fun snoozeAlarms() = alarms().filter { shadowOf(it.operation).savedIntent.action == ReviewNotificationReceiver.ACTION_REVIEW_SNOOZE }

    private fun realItem(
        id: String,
        dueDay: String,
        title: String,
        overdue: Boolean = false,
        snoozeUntil: String? = null,
    ): ReviewItem {
        val realNow = System.currentTimeMillis()
        val due = if (overdue) Fsrs.addDays(dueDay, -1) else dueDay
        return item(id, due, title, snoozeUntil = snoozeUntil, updatedAtMs = realNow)
    }

    // -----------------------------------------------------------------------
    // 调度
    // -----------------------------------------------------------------------

    @Test
    fun `scheduleAll sets daily alarm at reminder time and one alarm per future snooze`() {
        val snoozeAt = fixedNow + 10 * 60_000
        store.applyRemoteItem(item("snoozed", today, "稍后项", snoozeUntil = ReviewTime.iso(snoozeAt)))
        store.applyRemoteItem(item("plain", today, "普通到期"))
        store.applyRemoteItem(item("future", tomorrow, "未来项"))
        store.applyRemoteItem(item("suspended", today, "暂停项", suspended = true, snoozeUntil = ReviewTime.iso(snoozeAt)))
        store.applyRemoteItem(item("pastSnooze", today, "过期稍后", snoozeUntil = ReviewTime.iso(fixedNow - 1_000)))

        scheduler().scheduleAll()

        val daily = dailyAlarms().single()
        assertEquals(ReviewTime.atLocalTime(today, 20, 0), daily.triggerAtTime)
        assertEquals(0L, daily.windowLengthMs) // 精确闹钟（canScheduleExactAlarms=true）
        assertTrue(daily.allowWhileIdle)
        val dailyIntent = shadowOf(daily.operation).savedIntent
        assertEquals(ReviewNotificationReceiver::class.java.name, dailyIntent.component?.className)
        assertTrue(shadowOf(daily.operation).isBroadcast)

        val snooze = snoozeAlarms().single()
        assertEquals(snoozeAt, snooze.triggerAtTime)
        assertEquals(0L, snooze.windowLengthMs)
        assertTrue(snooze.allowWhileIdle)
        val snoozeIntent = shadowOf(snooze.operation).savedIntent
        assertEquals("snoozed", snoozeIntent.getStringExtra(ReviewNotificationReceiver.EXTRA_ITEM_ID))
        assertEquals(setOf("snoozed"), marker.scheduledSnoozeIds)
        // 只排了一个稍后闹钟（暂停/过期/未来到期不排）
        assertEquals(1, snoozeAlarms().size)
        assertEquals(2, alarms().size)
    }

    @Test
    fun `exact alarms fall back to inexact allow-while-idle when not permitted`() {
        store.applyRemoteItem(item("a", today, snoozeUntil = ReviewTime.iso(fixedNow + 10 * 60_000)))
        ShadowAlarmManager.setCanScheduleExactAlarms(false)

        scheduler().scheduleAll()

        val daily = dailyAlarms().single()
        val snooze = snoozeAlarms().single()
        assertEquals(-1L, daily.windowLengthMs) // WINDOW_HEURISTIC / setAndAllowWhileIdle
        assertEquals(-1L, snooze.windowLengthMs)
        assertTrue(daily.allowWhileIdle)
        assertTrue(snooze.allowWhileIdle)
        assertEquals(ReviewTime.atLocalTime(today, 20, 0), daily.triggerAtTime)
        assertEquals(fixedNow + 10 * 60_000, snooze.triggerAtTime)
    }

    @Test
    fun `scheduleAll rolls daily alarm to tomorrow after reminder time and drops past snoozes`() {
        store.applyRemoteItem(item("snoozed", today, snoozeUntil = ReviewTime.iso(fixedNow + 10 * 60_000)))
        scheduler().scheduleAll()
        assertEquals(2, alarms().size)

        fixedNow = ReviewTime.atLocalTime(today, 20, 0) + 60_000
        marker.dailySentDay = today
        scheduler().scheduleAll()

        val daily = dailyAlarms().single()
        assertEquals(ReviewTime.atLocalTime(tomorrow, 20, 0), daily.triggerAtTime)
        // 稍后时间已过 → 不再排；旧闹钟被取消
        assertTrue(snoozeAlarms().isEmpty())
        assertTrue(marker.scheduledSnoozeIds.isEmpty())
        assertEquals(1, alarms().size)
    }

    @Test
    fun `scheduleAll cancels everything when reminders are disabled`() {
        store.applyRemoteItem(item("a", today, snoozeUntil = ReviewTime.iso(fixedNow + 10 * 60_000)))
        scheduler().scheduleAll()
        assertEquals(2, alarms().size)
        assertTrue(marker.scheduledSnoozeIds.isNotEmpty())

        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderEnabled = false)), fixedNow)
        scheduler().scheduleAll()
        assertTrue("关闭提醒应取消每日与稍后闹钟", alarms().isEmpty())
        assertTrue(marker.scheduledSnoozeIds.isEmpty())
    }

    @Test
    fun `already sent marker rolls today's remaining reminder to tomorrow when time is changed earlier`() {
        // 今天已发过摘要；应用把提醒时刻改到更晚（20:00）且当前 19:30 → 不应今天再发，应排到明天
        marker.dailySentDay = today
        store.applyRemoteItem(item("a", today))
        scheduler().scheduleAll()
        assertEquals(ReviewTime.atLocalTime(tomorrow, 20, 0), dailyAlarms().single().triggerAtTime)
    }

    // -----------------------------------------------------------------------
    // 每日摘要通知（Receiver 端到端）
    // -----------------------------------------------------------------------

    @Test
    fun `daily receiver posts digest with open_review pending intent and reschedules`() {
        val realNow = System.currentTimeMillis()
        val realToday = Fsrs.studyDay(realNow)
        store.applyRemoteItem(
            ReviewItem(
                id = "android:note:n1",
                origin = ReviewLimits.ORIGIN_ANDROID,
                sourceId = "n1",
                title = "贝叶斯定理",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(realToday, realNow),
            ),
        )
        store.applyRemoteItem(
            ReviewItem(
                id = "android:note:n2",
                origin = ReviewLimits.ORIGIN_ANDROID,
                sourceId = "n2",
                title = "极限",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(Fsrs.addDays(realToday, -1), realNow),
            ),
        )
        store.applyRemoteItem(
            ReviewItem(
                id = "android:note:n3",
                origin = ReviewLimits.ORIGIN_ANDROID,
                sourceId = "n3",
                title = "未来的",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(Fsrs.addDays(realToday, 1), realNow),
            ),
        )

        ReviewNotificationReceiver().onReceive(context, ReviewReminderScheduler.dailyIntent(context))

        val shadowNotificationManager = shadowOf(notificationManager)
        val notification = shadowNotificationManager.getNotification(ReviewNotificationConstants.NOTIFICATION_ID_DAILY)
        assertNotNull("到期任务应发每日摘要", notification)
        assertEquals("该复习了 · 2 个知识点", notification.extras.getString(Notification.EXTRA_TITLE))
        val body = notification.extras.getString(Notification.EXTRA_BIG_TEXT) ?: notification.extras.getString(Notification.EXTRA_TEXT)!!
        assertTrue(body.contains("· 极限"))
        assertTrue(body.contains("· 贝叶斯定理"))
        assertTrue(body.contains("其中 1 个已逾期"))
        // 点击通知 → 打开 MainActivity 并带 open_review=true
        val clickIntent = shadowOf(notification.contentIntent).savedIntent
        assertEquals(MainActivity::class.java.name, clickIntent.component?.className)
        assertTrue(clickIntent.getBooleanExtra("open_review", false))
        // 通知渠道
        assertTrue(shadowNotificationManager.notificationChannels.any { it.id == "review_reminders" })
        // “今天已发”标记 + 重排（每日闹钟仍在）
        assertEquals(realToday, PrefsReviewReminderMarker(context).dailySentDay)
        assertTrue(dailyAlarms().isNotEmpty())

        // 同一天再次触发：不重复发（取消旧通知后再次触发不应出现新通知）
        notificationManager.cancelAll()
        ReviewNotificationReceiver().onReceive(context, ReviewReminderScheduler.dailyIntent(context))
        assertNull(shadowNotificationManager.getNotification(ReviewNotificationConstants.NOTIFICATION_ID_DAILY))
    }

    @Test
    fun `daily receiver posts nothing when there are no due tasks`() {
        val realNow = System.currentTimeMillis()
        val realToday = Fsrs.studyDay(realNow)
        store.applyRemoteItem(
            ReviewItem(
                id = "future",
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "future",
                title = "未来",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(Fsrs.addDays(realToday, 1), realNow),
            ),
        )
        ReviewNotificationReceiver().onReceive(context, ReviewReminderScheduler.dailyIntent(context))
        assertNull(shadowOf(notificationManager).getNotification(ReviewNotificationConstants.NOTIFICATION_ID_DAILY))
        assertNull("无任务不发也不记已发", PrefsReviewReminderMarker(context).dailySentDay)
        // 每日闹钟仍会被重排，以便后续到期
        assertTrue(dailyAlarms().isNotEmpty())
    }

    @Test
    fun `daily receiver is silent when notifications are disabled`() {
        val realNow = System.currentTimeMillis()
        val realToday = Fsrs.studyDay(realNow)
        store.applyRemoteItem(
            ReviewItem(
                id = "due",
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "due",
                title = "到期",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(realToday, realNow),
            ),
        )
        shadowOf(notificationManager).setNotificationsEnabled(false)
        ReviewNotificationReceiver().onReceive(context, ReviewReminderScheduler.dailyIntent(context))
        assertNull(shadowOf(notificationManager).getNotification(ReviewNotificationConstants.NOTIFICATION_ID_DAILY))
        assertNull("通知权限被拒绝时不记已发", PrefsReviewReminderMarker(context).dailySentDay)
        assertFalse(AndroidReviewNotifier(context).areNotificationsEnabled())
    }

    // -----------------------------------------------------------------------
    // 稍后提醒通知
    // -----------------------------------------------------------------------

    @Test
    fun `snooze receiver posts single item notification and clears snooze`() {
        val realNow = System.currentTimeMillis()
        val realToday = Fsrs.studyDay(realNow)
        val itemId = "android:note:n1"
        store.applyRemoteItem(
            ReviewItem(
                id = itemId,
                origin = ReviewLimits.ORIGIN_ANDROID,
                sourceId = "n1",
                title = "贝叶斯定理",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(realToday, realNow),
                snoozeUntil = ReviewTime.iso(realNow - 1_000),
            ),
        )

        ReviewNotificationReceiver().onReceive(context, ReviewReminderScheduler.snoozeIntent(context, itemId))

        val id = AndroidReviewNotifier.snoozeNotificationId(itemId)
        val notification = shadowOf(notificationManager).getNotification(id)
        assertNotNull("稍后到点应发单条通知", notification)
        assertEquals("该复习了 · 1 个知识点", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("· 贝叶斯定理", notification.extras.getString(Notification.EXTRA_BIG_TEXT))
        assertTrue(shadowOf(notification.contentIntent).savedIntent.getBooleanExtra("open_review", false))
        // 通知发出后清空 snoozeUntil（持久化到 state 文件），且 updatedAt 更新
        val after = store.currentState().items[itemId]!!
        assertNull(after.snoozeUntil)
        assertTrue(after.updatedAtMs >= realNow)
        // 稍后闹钟已清理
        assertTrue(snoozeAlarms().isEmpty())
    }

    @Test
    fun `snooze receiver is silent when notifications are disabled and keeps snooze`() {
        val realNow = System.currentTimeMillis()
        val realToday = Fsrs.studyDay(realNow)
        val itemId = "snoozed"
        store.applyRemoteItem(
            ReviewItem(
                id = itemId,
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "n1",
                title = "条目",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(realToday, realNow),
                snoozeUntil = ReviewTime.iso(realNow - 1_000),
            ),
        )
        shadowOf(notificationManager).setNotificationsEnabled(false)
        ReviewNotificationReceiver().onReceive(context, ReviewReminderScheduler.snoozeIntent(context, itemId))
        assertNull(shadowOf(notificationManager).getNotification(AndroidReviewNotifier.snoozeNotificationId(itemId)))
        assertNotNull("未发出通知时不清空 snooze", store.currentState().items[itemId]!!.snoozeUntil)
    }

    // -----------------------------------------------------------------------
    // 测试通知 / 系统广播重排
    // -----------------------------------------------------------------------

    @Test
    fun `test notification is posted with channel and without requiring due tasks`() {
        assertTrue(AndroidReviewNotifier(context).showTest())
        val notification = shadowOf(notificationManager).getNotification(ReviewNotificationConstants.NOTIFICATION_ID_TEST)
        assertNotNull(notification)
        assertEquals("复习提醒测试", notification.extras.getString(Notification.EXTRA_TITLE))
        // 同一点击行为：打开复习页
        assertTrue(shadowOf(notification.contentIntent).savedIntent.getBooleanExtra("open_review", false))

        shadowOf(notificationManager).setNotificationsEnabled(false)
        assertFalse("无通知权限时返回 false", AndroidReviewNotifier(context).showTest())
    }

    @Test
    fun `reschedule receiver handles boot time timezone and package replaced broadcasts`() {
        val realNow = System.currentTimeMillis()
        val realToday = Fsrs.studyDay(realNow)
        store.applyRemoteItem(
            ReviewItem(
                id = "due",
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "due",
                title = "到期",
                content = "内容",
                createdAt = ReviewTime.iso(realNow),
                updatedAt = ReviewTime.iso(realNow),
                fsrs = Fsrs.createCard(realToday, realNow),
            ),
        )
        val receiver = ReviewRescheduleReceiver()
        for (action in listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )) {
            alarmManager.cancel(android.app.PendingIntent.getBroadcast(
                context,
                ReviewReminderScheduler.REQUEST_DAILY,
                ReviewReminderScheduler.dailyIntent(context),
                android.app.PendingIntent.FLAG_NO_CREATE or android.app.PendingIntent.FLAG_IMMUTABLE,
            ) ?: continue)
            receiver.onReceive(context, Intent(action))
            assertTrue("$action 应重排每日提醒", dailyAlarms().isNotEmpty())
        }
    }

    @Test
    fun `reschedule receiver ignores unrelated broadcasts`() {
        val receiver = ReviewRescheduleReceiver()
        receiver.onReceive(context, Intent("com.example.UNRELATED"))
        assertTrue(alarms().isEmpty())
    }
}
