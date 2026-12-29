package com.mychen.learnharness.review

/**
 * 复习入队排期（SPEC §3.2，纯函数，可单测）。
 *
 *  - 统一本地日历日；`tomorrow = addDays(today, 1)`；
 *  - `newCounts(date)`：现有 items（不含本批待加入）中 `fsrs.reps == 0 && dueDay == date` 的数量，
 *    只统计新卡；暂停（suspended）的新卡不占每日新任务额度；
 *  - Stock（首次自动收录 / autoEnroll 关→开后重置）：`targetDays = max(7, ceil(N/limit))`，
 *    `perDayCap = min(limit, ceil(N/targetDays))`，从明天起逐日放入至 perDayCap（已有新卡占额会顺延）；
 *  - New（新知识点 / 手动加入）：按来源顺序，每项取最早 ≥明天且当天新卡数（含本批已分配）< dailyNewLimit 的日期。
 */
object ReviewQueuePlanner {

    fun newCount(items: Collection<ReviewItem>, date: String): Int =
        items.count { !it.suspended && it.fsrs.reps == 0 && it.dueDay == date }

    /** Stock 批量排期：返回与 count 对应的 dueDay 列表（同一天内按来源顺序）。 */
    fun stockSchedule(
        count: Int,
        today: String,
        dailyNewLimit: Int,
        existing: Collection<ReviewItem>,
    ): List<String> {
        if (count <= 0) return emptyList()
        val limit = dailyNewLimit.coerceAtLeast(1)
        val targetDays = maxOf(7, ceilDiv(count, limit))
        val perDayCap = minOf(limit, ceilDiv(count, targetDays)).coerceAtLeast(1)
        val result = ArrayList<String>(count)
        val allocatedToday = HashMap<String, Int>()
        var day = Fsrs.addDays(today, 1)
        // 理论上只需要有限天；保险上限避免异常输入导致死循环。
        var guard = 0
        while (result.size < count && guard < MAX_DAYS_SCAN) {
            guard++
            val used = newCount(existing, day) + (allocatedToday[day] ?: 0)
            val room = (perDayCap - used).coerceAtLeast(0)
            repeat(room) {
                if (result.size < count) {
                    result += day
                    allocatedToday[day] = (allocatedToday[day] ?: 0) + 1
                }
            }
            day = Fsrs.addDays(day, 1)
        }
        return result
    }

    /** New 批量排期：每项选最早的 day ≥ tomorrow 使 `已有新卡 + 本批已分配 < dailyNewLimit`。 */
    fun newSchedule(
        count: Int,
        today: String,
        dailyNewLimit: Int,
        existing: Collection<ReviewItem>,
    ): List<String> {
        if (count <= 0) return emptyList()
        val limit = dailyNewLimit.coerceAtLeast(1)
        val result = ArrayList<String>(count)
        val allocated = HashMap<String, Int>()
        var day = Fsrs.addDays(today, 1)
        var guard = 0
        for (index in 0 until count) {
            while (guard < MAX_DAYS_SCAN) {
                guard++
                val used = newCount(existing, day) + (allocated[day] ?: 0)
                if (used < limit) {
                    result += day
                    allocated[day] = (allocated[day] ?: 0) + 1
                    break
                }
                day = Fsrs.addDays(day, 1)
            }
        }
        return result
    }

    /** 单条手动加入：走 new 排期。 */
    fun nextNewDay(today: String, dailyNewLimit: Int, existing: Collection<ReviewItem>): String =
        newSchedule(1, today, dailyNewLimit, existing).firstOrNull() ?: Fsrs.addDays(today, 1)

    private fun ceilDiv(a: Int, b: Int): Int = if (b <= 0) a else (a + b - 1) / b

    private const val MAX_DAYS_SCAN = 100_000
}
