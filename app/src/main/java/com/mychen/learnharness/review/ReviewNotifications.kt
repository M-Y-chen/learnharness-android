package com.mychen.learnharness.review

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mychen.learnharness.MainActivity
import com.mychen.learnharness.R
import kotlin.math.abs

/** 通知渠道 / Intent extra / 通知 ID 常量（与 android-ui 约定）。 */
object ReviewNotificationConstants {
    const val CHANNEL_ID = "review_reminders"
    const val CHANNEL_NAME = "复习提醒"
    const val CHANNEL_DESCRIPTION = "每日复习摘要与稍后提醒"

    /** 通知点击打开 MainActivity 时附带的 extra（Boolean true）；MainActivity onCreate/onNewIntent 读取。 */
    const val EXTRA_OPEN_REVIEW = "open_review"

    const val NOTIFICATION_ID_DAILY = 7001
    const val NOTIFICATION_ID_TEST = 7999
    const val SNOOZE_ID_BASE = 7100
    const val SNOOZE_ID_SPAN = 800
    const val CONTENT_INTENT_REQUEST_CODE = 7001
}

/** 通知发送接口（可注入假实现用于测试）。 */
interface ReviewNotifier {
    fun areNotificationsEnabled(): Boolean

    /** 每日摘要；无权限/失败返回 false。 */
    fun showDigest(digest: ReviewDigest): Boolean

    /** 单条稍后提醒；无权限/失败返回 false。 */
    fun showSnooze(digest: ReviewDigest, itemId: String): Boolean

    /** 设置页“测试通知”；无权限/失败返回 false。 */
    fun showTest(): Boolean
}

/**
 * Android 本地通知实现：
 *  - 渠道 `review_reminders`（中文名“复习提醒”，IMPORTANCE_HIGH）；
 *  - 通知小图标使用白色单色 vector `ic_stat_review`；
 *  - 点击 PendingIntent 打开 MainActivity（FLAG_ACTIVITY_SINGLE_TOP|CLEAR_TOP），extra `open_review=true`；
 *  - POST_NOTIFICATIONS 未授权时静默跳过（返回 false，由 UI 引导）。
 */
class AndroidReviewNotifier(context: Context) : ReviewNotifier {
    private val appContext = context.applicationContext

    override fun areNotificationsEnabled(): Boolean =
        runCatching { NotificationManagerCompat.from(appContext).areNotificationsEnabled() }.getOrDefault(false)

    override fun showDigest(digest: ReviewDigest): Boolean =
        post(ReviewNotificationConstants.NOTIFICATION_ID_DAILY, digest.title, digest.body)

    override fun showSnooze(digest: ReviewDigest, itemId: String): Boolean =
        post(snoozeNotificationId(itemId), digest.title, digest.body)

    override fun showTest(): Boolean = post(
        ReviewNotificationConstants.NOTIFICATION_ID_TEST,
        "复习提醒测试",
        "这是一条测试通知：到点会提醒你复习到期的知识点。",
    )

    private fun post(notificationId: Int, title: String, body: String): Boolean {
        if (!areNotificationsEnabled()) return false
        return runCatching {
            ensureChannel(appContext)
            val notification = build(appContext, title, body)
            NotificationManagerCompat.from(appContext).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }

    companion object {
        /** 创建通知渠道（幂等；API 26+）。 */
        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.applicationContext.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(ReviewNotificationConstants.CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                ReviewNotificationConstants.CHANNEL_ID,
                ReviewNotificationConstants.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = ReviewNotificationConstants.CHANNEL_DESCRIPTION
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        /** 点击通知打开 MainActivity 并带 `open_review=true`。 */
        fun contentIntent(context: Context): PendingIntent {
            val appContext = context.applicationContext
            val intent = Intent(appContext, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_LAUNCHER)
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(ReviewNotificationConstants.EXTRA_OPEN_REVIEW, true)
            }
            return PendingIntent.getActivity(
                appContext,
                ReviewNotificationConstants.CONTENT_INTENT_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        fun build(context: Context, title: String, body: String): Notification =
            NotificationCompat.Builder(context.applicationContext, ReviewNotificationConstants.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_review)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setOnlyAlertOnce(false)
                .setContentIntent(contentIntent(context))
                .build()

        fun snoozeNotificationId(itemId: String): Int =
            ReviewNotificationConstants.SNOOZE_ID_BASE +
                (abs(itemId.hashCode()) % ReviewNotificationConstants.SNOOZE_ID_SPAN)
    }
}
