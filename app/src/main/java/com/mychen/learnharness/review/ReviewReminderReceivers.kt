package com.mychen.learnharness.review

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.ZoneId

/**
 * 提醒触发逻辑（可注入 clock/zone/marker/notifier 单测；Receiver 只做薄转发）：
 *  - 每日：读取 review state → 计算今日到期（未暂停、snooze 已到）→ 有任务且有通知权限才发摘要并记录“今天已发”；
 *    无任务/未授权不发也不记录；随后重排（更新标记后下一次自动排到明天）；
 *  - 稍后：按 itemId 读取；snoozeUntil 仍需已到点（若已被重新调度为未来则忽略）；通知成功后清空 snoozeUntil 并重排。
 */
object ReviewReminderDelivery {

    /** 每日摘要触发（Receiver 入口）。 */
    fun handleDaily(
        context: Context,
        nowMs: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ) {
        val store = ReviewReminderScheduler.sharedStore(context)
        val scheduler = ReviewReminderScheduler(context, store, zone = { zone })
        handleDaily(
            store = store,
            scheduler = scheduler,
            marker = PrefsReviewReminderMarker(context),
            notifier = AndroidReviewNotifier(context),
            nowMs = nowMs,
            zone = zone,
        )
    }

    fun handleDaily(
        store: ReviewStore,
        scheduler: ReviewReminderScheduling,
        marker: ReviewReminderMarker,
        notifier: ReviewNotifier,
        nowMs: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ) {
        val state = runCatching { store.currentState() }.getOrNull()
        if (state != null && state.settings.review.reminderEnabled) {
            val today = ReviewTime.localDay(nowMs, zone)
            if (marker.dailySentDay != today) {
                val digest = ReviewReminderPlan.digestFor(state.items.values, today, nowMs)
                if (digest != null && notifier.showDigest(digest)) {
                    marker.dailySentDay = today
                }
            }
        }
        scheduler.scheduleAll()
    }

    /** 稍后提醒触发（Receiver 入口）。 */
    fun handleSnooze(
        context: Context,
        itemId: String?,
        nowMs: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ) {
        val store = ReviewReminderScheduler.sharedStore(context)
        val scheduler = ReviewReminderScheduler(context, store, zone = { zone })
        handleSnooze(
            store = store,
            scheduler = scheduler,
            notifier = AndroidReviewNotifier(context),
            itemId = itemId,
            nowMs = nowMs,
            zone = zone,
        )
    }

    fun handleSnooze(
        store: ReviewStore,
        scheduler: ReviewReminderScheduling,
        notifier: ReviewNotifier,
        itemId: String?,
        nowMs: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ) {
        if (itemId != null) {
            val state = runCatching { store.currentState() }.getOrNull()
            val item = state?.items?.get(itemId)
            val enabled = state?.settings?.review?.reminderEnabled == true
            if (enabled && item != null && !item.suspended) {
                val snoozeMs = item.snoozeUntilMs()
                // 仍未被重新调度（snoozeUntil 已改为未来）则忽略本次触发；到点（允许 1s 内时钟/调度抖动）才发。
                if (snoozeMs != null && snoozeMs <= nowMs + SNOOZE_EARLY_TOLERANCE_MS) {
                    val digest = ReviewReminderPlan.snoozeDigestFor(item, nowMs, zone)
                    if (digest != null && notifier.showSnooze(digest, itemId)) {
                        store.clearSnooze(listOf(itemId), nowMs)
                    }
                }
            }
        }
        scheduler.scheduleAll()
    }

    private const val SNOOZE_EARLY_TOLERANCE_MS = 1_000L
}

/** 每日摘要 / 稍后提醒的 AlarmManager 触发接收器（仅显式 PendingIntent；exported=false）。 */
class ReviewNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        runCatching {
            when (intent.action) {
                ACTION_REVIEW_DAILY -> ReviewReminderDelivery.handleDaily(appContext)
                ACTION_REVIEW_SNOOZE -> ReviewReminderDelivery.handleSnooze(
                    appContext,
                    intent.getStringExtra(EXTRA_ITEM_ID),
                )
            }
        }
    }

    companion object {
        const val ACTION_REVIEW_DAILY = "com.mychen.learnharness.action.REVIEW_DAILY"
        const val ACTION_REVIEW_SNOOZE = "com.mychen.learnharness.action.REVIEW_SNOOZE"
        const val EXTRA_ITEM_ID = "review_item_id"
    }
}

/**
 * 系统广播重排接收器：BOOT_COMPLETED / TIME_SET / TIMEZONE_CHANGED / MY_PACKAGE_REPLACED。
 * 直接读取本地 review state 文件重排每日与未来稍后提醒（不依赖 UI 存活）。
 */
class ReviewRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in HANDLED_ACTIONS) return
        val appContext = context.applicationContext
        runCatching { ReviewReminderScheduler(appContext).scheduleAll() }
    }

    companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
