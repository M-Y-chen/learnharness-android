package com.mychen.learnharness.review

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.io.File
import java.time.ZoneId
import kotlin.math.abs

/**
 * 设备本地的提醒调度状态（不同步；SPEC §1.3）：
 *  - `dailySentDay`：今天是否已发摘要（YYYY-MM-DD；避免时区/时间调整后同一天重复提醒）；
 *  - `scheduledSnoozeIds`：上一次调度过的稍后提醒条目（用于取消已失效的闹钟）。
 */
interface ReviewReminderMarker {
    var dailySentDay: String?
    var scheduledSnoozeIds: Set<String>
}

/** SharedPreferences 实现（私有 prefs，不参与系统备份/同步）。 */
class PrefsReviewReminderMarker(context: Context) : ReviewReminderMarker {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override var dailySentDay: String?
        get() = prefs.getString(KEY_DAILY_SENT_DAY, null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_DAILY_SENT_DAY) else putString(KEY_DAILY_SENT_DAY, value)
            }.commit()
        }

    override var scheduledSnoozeIds: Set<String>
        get() = prefs.getStringSet(KEY_SNOOZE_IDS, emptySet())?.toSet() ?: emptySet()
        set(value) {
            prefs.edit().putStringSet(KEY_SNOOZE_IDS, value).commit()
        }

    companion object {
        const val PREFS_NAME = "review_reminder_local"
        const val KEY_DAILY_SENT_DAY = "daily_sent_day"
        const val KEY_SNOOZE_IDS = "scheduled_snooze_ids"
    }
}

/** 内存实现（测试用）。 */
class InMemoryReviewReminderMarker(
    override var dailySentDay: String? = null,
    override var scheduledSnoozeIds: Set<String> = emptySet(),
) : ReviewReminderMarker

/** ViewModel 只依赖该接口；真实实现是 [ReviewReminderScheduler]。 */
fun interface ReviewReminderScheduling {
    fun scheduleAll()
}

/** 无操作实现（测试/未接入调度时使用）。 */
object NoOpReviewReminderScheduling : ReviewReminderScheduling {
    override fun scheduleAll() = Unit
}

/**
 * 复习提醒调度器（AlarmManager，SPEC §7.1 通知）：
 *  - 每日固定时刻摘要：本地 `reminderTime`；已发过当天则排次日；提醒关闭则取消；
 *  - 每个未来 snoozeUntil 单独一次性 alarm（同一 item 取最新值；已过期/已取消的闹钟清理）；
 *  - 精确闹钟：API 31+ 且 `canScheduleExactAlarms()` → `setExactAndAllowWhileIdle`，否则 `setAndAllowWhileIdle`；
 *  - 无任务不发通知（由 Receiver 在触发时判断，调度仍保留每日闹钟以便后续到期）；
 *  - 开机/时区/时间变化/Boot 由 [ReviewRescheduleReceiver] 重排；应用打开/设置/评分/同步后由 ViewModel 重排；
 *  - 通知权限与“是否已发”均在触发时检查（Receiver / 通知实现），调度本身不依赖 UI 存活。
 */
class ReviewReminderScheduler(
    context: Context,
    private val store: ReviewStore = ReviewStore.shared(reviewDirectory(context)),
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = { ZoneId.systemDefault() },
    private val marker: ReviewReminderMarker = PrefsReviewReminderMarker(context),
) : ReviewReminderScheduling {

    private val appContext = context.applicationContext
    private val alarmManager: AlarmManager
        get() = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** 读取当前 review state（必要时从文件加载），重排每日提醒与全部未来稍后提醒。 */
    override fun scheduleAll() {
        val state = runCatching { store.currentState() }.getOrNull() ?: return
        val now = clock()
        val zoneId = zone()
        val settings = state.settings.normalized()
        val today = ReviewTime.localDay(now, zoneId)
        // 跨天后清理旧的“已发”标记。
        if (marker.dailySentDay != null && marker.dailySentDay != today) marker.dailySentDay = null

        if (!settings.review.reminderEnabled) {
            cancelDaily()
            marker.scheduledSnoozeIds.forEach { cancelSnooze(it) }
            marker.scheduledSnoozeIds = emptySet()
            return
        }

        // 每日摘要：本地 reminderTime；今天已发过则顺延到明天。
        val dailyAt = ReviewReminderPlan.nextDailyTriggerMs(
            reminderTime = settings.review.reminderTime,
            nowMs = now,
            zone = zoneId,
            alreadySentDay = marker.dailySentDay,
        )
        setAlarm(
            requestCode = REQUEST_DAILY,
            intent = dailyIntent(appContext),
            triggerAtMs = dailyAt,
        )

        // 稍后提醒：每个未来 snoozeUntil 单独 alarm；清理已失效的旧 alarm。
        val alarms = ReviewReminderPlan.futureSnoozeAlarms(state.items.values, now, zoneId)
        val currentIds = alarms.map { it.itemId }.toSet()
        (marker.scheduledSnoozeIds - currentIds).forEach { cancelSnooze(it) }
        for (alarm in alarms) {
            setAlarm(
                requestCode = snoozeRequestCode(alarm.itemId),
                intent = snoozeIntent(appContext, alarm.itemId),
                triggerAtMs = alarm.atMs,
            )
        }
        marker.scheduledSnoozeIds = currentIds
    }

    private fun setAlarm(requestCode: Int, intent: Intent, triggerAtMs: Long) {
        val pi = PendingIntent.getBroadcast(
            appContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || runCatching {
            alarmManager.canScheduleExactAlarms()
        }.getOrDefault(false)
        runCatching {
            if (exact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }
    }

    private fun cancelDaily() {
        cancelAlarm(REQUEST_DAILY, dailyIntent(appContext))
    }

    private fun cancelSnooze(itemId: String) {
        cancelAlarm(snoozeRequestCode(itemId), snoozeIntent(appContext, itemId))
    }

    private fun cancelAlarm(requestCode: Int, intent: Intent) {
        runCatching {
            val pi = PendingIntent.getBroadcast(
                appContext,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            ) ?: return
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    companion object {
        const val REQUEST_DAILY = 7001
        const val REQUEST_SNOOZE_BASE = 20_000
        const val REQUEST_SNOOZE_SPAN = 50_000

        /** 复习数据目录：`filesDir/learnharness-data/review`（与 LearnRepository 的 learnharness-data 同级）。 */
        fun reviewDirectory(context: Context): File =
            File(context.applicationContext.filesDir, "learnharness-data/review")

        /** 进程内共享 store（与 AppContainer / ViewModel / 同步引擎同一实例）。 */
        fun sharedStore(context: Context): ReviewStore = ReviewStore.shared(reviewDirectory(context))

        fun snoozeRequestCode(itemId: String): Int =
            REQUEST_SNOOZE_BASE + (abs(itemId.hashCode()) % REQUEST_SNOOZE_SPAN)

        fun dailyIntent(context: Context): Intent =
            Intent(context.applicationContext, ReviewNotificationReceiver::class.java).apply {
                action = ReviewNotificationReceiver.ACTION_REVIEW_DAILY
            }

        fun snoozeIntent(context: Context, itemId: String): Intent =
            Intent(context.applicationContext, ReviewNotificationReceiver::class.java).apply {
                action = ReviewNotificationReceiver.ACTION_REVIEW_SNOOZE
                putExtra(ReviewNotificationReceiver.EXTRA_ITEM_ID, itemId)
            }

        /** 便捷入口：按磁盘 review state 重排全部提醒（Receiver/UI 均可调用）。 */
        fun schedule(context: Context) {
            ReviewReminderScheduler(context).scheduleAll()
        }
    }
}
