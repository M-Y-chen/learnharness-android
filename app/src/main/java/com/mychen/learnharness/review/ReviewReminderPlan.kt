package com.mychen.learnharness.review

import java.time.Instant
import java.time.ZoneId

/** 每日摘要通知内容（中文）。 */
data class ReviewDigest(
    val title: String,
    val body: String,
    val count: Int,
    val overdueCount: Int,
)

/** 一个未来 snoozeUntil 对应的单条一次性提醒。 */
data class SnoozeAlarm(
    val itemId: String,
    val atMs: Long,
)

/**
 * 提醒时间/摘要的纯计算（SPEC §3.3；可单测，不依赖 Android Framework）。
 *
 *  - 每日提醒：本地 `reminderTime`（默认 20:00）到点触发；今天已发过则排到明天；
 *  - 提醒包含：`isDue && (snoozeUntil == null || snoozeUntil <= now)`（暂停项不提醒）；
 *  - 摘要标题“该复习了 · N 个知识点”；正文最多 3 个标题，超过则“等 N 个”，逾期时附“其中 M 个已逾期”；
 *  - 无到期任务 → [digestFor] 返回 null（不发通知）；
 *  - 稍后提醒：仅对未来 snoozeUntil 且届时已到期的未暂停项安排一次性 alarm。
 */
object ReviewReminderPlan {

    const val DIGEST_TITLE_PREFIX = "该复习了 · "
    private const val MAX_LISTED_TITLES = 3

    /** "HH:MM" → (hour, minute)；非法时间回退 20:00。 */
    fun parseReminderTime(time: String): Pair<Int, Int> {
        val normalized = ReviewLimits.normalizeReminderTime(time)
        return normalized.substring(0, 2).toInt() to normalized.substring(3, 5).toInt()
    }

    fun localDay(ms: Long, zone: ZoneId = ZoneId.systemDefault()): String = ReviewTime.localDay(ms, zone)

    /**
     * 下一次每日提醒触发时间（epoch ms）：
     *  - 今天尚未到提醒时刻 → 今天；已过/正好到点 → 明天；
     *  - 若候选日已记录为“已发”（[alreadySentDay]），继续顺延到次日。
     */
    fun nextDailyTriggerMs(
        reminderTime: String,
        nowMs: Long,
        zone: ZoneId = ZoneId.systemDefault(),
        alreadySentDay: String? = null,
    ): Long {
        val (hour, minute) = parseReminderTime(reminderTime)
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        var candidateDate = today
        var candidate = candidateDate.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
        if (candidate <= nowMs) {
            candidateDate = candidateDate.plusDays(1)
            candidate = candidateDate.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
        }
        var guard = 0
        while (alreadySentDay != null && candidateDate.toString() == alreadySentDay && guard < 3) {
            candidateDate = candidateDate.plusDays(1)
            candidate = candidateDate.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
            guard++
        }
        return candidate
    }

    /** 是否进入提醒（到期、未暂停、snooze 已到或无 snooze）。 */
    fun reminderEligible(item: ReviewItem, today: String, nowMs: Long): Boolean {
        if (item.suspended) return false
        if (!item.isDue(today)) return false
        val snooze = item.snoozeUntilMs()
        return snooze == null || snooze <= nowMs
    }

    /** 提醒摘要包含的条目（到期 + 未暂停 + snooze 已到），按 dueDay 再 id 稳定排序（逾期在前）。 */
    fun dueReminderItems(items: Collection<ReviewItem>, today: String, nowMs: Long): List<ReviewItem> =
        items.filter { reminderEligible(it, today, nowMs) }
            .sortedWith(compareBy({ it.dueDay }, { it.id }))

    /** 逾期数量（未暂停且 dueDay < today；UI/统计口径）。 */
    fun overdueCount(items: Collection<ReviewItem>, today: String): Int =
        items.count { it.isOverdue(today) }

    /**
     * 构造摘要；传入的应是 [dueReminderItems] 的结果（已过滤）。无条目 → null。
     */
    fun buildDigest(eligibleItems: List<ReviewItem>, today: String): ReviewDigest? {
        if (eligibleItems.isEmpty()) return null
        val sorted = eligibleItems.sortedWith(compareBy({ it.dueDay }, { it.id }))
        val count = sorted.size
        val overdue = sorted.count { it.dueDay < today }
        val lines = ArrayList<String>()
        sorted.take(MAX_LISTED_TITLES).forEach { lines += "· ${it.title}" }
        if (count > MAX_LISTED_TITLES) lines += "等 $count 个"
        if (overdue > 0) lines += "其中 $overdue 个已逾期"
        return ReviewDigest(
            title = "$DIGEST_TITLE_PREFIX$count 个知识点",
            body = lines.joinToString("\n"),
            count = count,
            overdueCount = overdue,
        )
    }

    /** 一次算出每日摘要（无到期任务 → null）。 */
    fun digestFor(items: Collection<ReviewItem>, today: String, nowMs: Long): ReviewDigest? =
        buildDigest(dueReminderItems(items, today, nowMs), today)

    /** 单条稍后提醒的摘要（该条；到点时已到期才能触发）。 */
    fun snoozeDigestFor(item: ReviewItem, nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): ReviewDigest? {
        val snoozeMs = item.snoozeUntilMs() ?: return null
        val day = localDay(snoozeMs, zone)
        return buildDigest(dueReminderItems(listOf(item), day, snoozeMs), day)
    }

    /**
     * 未来 snoozeUntil 的一次性提醒：仅未暂停、snoozeUntil > now、且到点当天该条已到期。
     * 返回按时间升序；同一 item 多次稍后只保留最新 snoozeUntil（已存于 item）。
     */
    fun futureSnoozeAlarms(
        items: Collection<ReviewItem>,
        nowMs: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<SnoozeAlarm> = items.mapNotNull { item ->
        if (item.suspended) return@mapNotNull null
        val at = item.snoozeUntilMs() ?: return@mapNotNull null
        if (at <= nowMs) return@mapNotNull null
        val day = localDay(at, zone)
        if (!item.isDue(day)) return@mapNotNull null
        SnoozeAlarm(itemId = item.id, atMs = at)
    }.sortedWith(compareBy({ it.atMs }, { it.itemId }))
}
