package com.mychen.learnharness.domain

import java.time.Instant
import java.time.ZoneId

/** 中文时间展示（不依赖 Android，便于单元测试）。 */
object TimeFormat {

    /** 最近会话列表：今天 14:32 / 昨天 09:10 / 12月25日 18:00 / 2025年12月25日。 */
    fun formatUpdatedAt(
        timestamp: Long,
        now: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        if (timestamp <= 0L) return ""
        val time = Instant.ofEpochMilli(timestamp).atZone(zone)
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val date = time.toLocalDate()
        val clock = "${two(time.hour)}:${two(time.minute)}"
        return when {
            date == today -> "今天 $clock"
            date == today.minusDays(1) -> "昨天 $clock"
            date.year == today.year -> "${date.monthValue}月${date.dayOfMonth}日 $clock"
            else -> "${date.year}年${date.monthValue}月${date.dayOfMonth}日"
        }
    }

    /** 要点来源日期：2025年12月25日。 */
    fun formatDate(timestamp: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        if (timestamp <= 0L) return ""
        val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return "${date.year}年${date.monthValue}月${date.dayOfMonth}日"
    }

    private fun two(value: Int): String = if (value < 10) "0$value" else value.toString()
}
