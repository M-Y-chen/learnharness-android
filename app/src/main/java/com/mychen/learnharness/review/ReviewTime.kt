package com.mychen.learnharness.review

import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * 复习数据里的 ISO-8601 UTC 时间（与桌面 `Date.toISOString()` 相同格式：`yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`）。
 *  - 写入统一 3 位毫秒 + `Z`；
 *  - 读取容错：`Z`、`+00:00` 等偏移都能解析（PostgREST 可能返回 `+00:00`）；
 *  - 比较一律用 epoch ms。
 * 本地日历日（`YYYY-MM-DD`）语义由 `Fsrs.studyDay/addDays/localMidnight` 提供。
 */
object ReviewTime {
    private val ISO_MILLIS: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

    /** epoch ms → `yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`。 */
    fun iso(ms: Long): String = ISO_MILLIS.format(Instant.ofEpochMilli(ms))

    /** ISO-8601 → epoch ms；非法/空返回 null。 */
    fun parseMs(text: String?): Long? {
        val raw = text?.trim().orEmpty()
        if (raw.isEmpty()) return null
        val instant = runCatching { Instant.parse(raw) }
            .getOrElse { runCatching { OffsetDateTime.parse(raw).toInstant() }.getOrNull() }
            ?: return null
        return instant.toEpochMilli()
    }

    /** 该时间戳在指定时区的本地日期（YYYY-MM-DD）。 */
    fun localDay(ms: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(ms).atZone(zone).toLocalDate().toString()

    /** ISO 时间字符串对应的本地日期；非法返回 null。 */
    fun localDayOfIso(text: String?, zone: ZoneId = ZoneId.systemDefault()): String? =
        parseMs(text)?.let { localDay(it, zone) }

    /** 给定本地日期和 HH:MM 的 epoch ms（指定时区；夏令时由 [java.time.ZonedDateTime] 处理）。 */
    fun atLocalTime(date: String, hour: Int, minute: Int, zone: ZoneId = ZoneId.systemDefault()): Long {
        val localDate = LocalDate.parse(date)
        return localDate.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
    }

    /**
     * 单调递增的 updatedAt（SPEC §2.4：`max(now, old+1)`），避免同毫秒冲突导致 LWW 丢更新。
     * 返回毫秒值；写回 payload 时用 [iso]。
     */
    fun nextUpdatedAtMs(oldIso: String?, nowMs: Long): Long {
        val old = parseMs(oldIso) ?: 0L
        return maxOf(nowMs, old + 1)
    }

    fun bump(oldIso: String?, nowMs: Long): String = iso(nextUpdatedAtMs(oldIso, nowMs))
}
