package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 入队排期纯函数（SPEC §3.2 要求的向量）。 */
class ReviewQueuePlannerTest {

    private val now = ReviewTime.atLocalTime("2027-01-01", 9, 0)
    private val today = Fsrs.studyDay(now)
    private val tomorrow = Fsrs.addDays(today, 1)

    private fun newCard(dueDay: String, suspended: Boolean = false, reps: Int = 0): ReviewItem = ReviewItem(
        id = "desktop:graph:$dueDay-$suspended-$reps-${counter++}",
        origin = ReviewLimits.ORIGIN_DESKTOP,
        sourceId = "x",
        title = "x",
        content = "x",
        createdAt = ReviewTime.iso(now),
        updatedAt = ReviewTime.iso(now),
        fsrs = Fsrs.createCard(dueDay, now).copy(reps = reps, state = if (reps > 0) 2 else 0),
        suspended = suspended,
    )

    private var counter = 0

    private fun counts(days: List<String>): Map<String, Int> = days.groupingBy { it }.eachCount()

    @Test
    fun `stock N=10 limit=20 is two per day over five days`() {
        val days = ReviewQueuePlanner.stockSchedule(10, today, 20, emptyList())
        assertEquals(10, days.size)
        assertEquals(
            mapOf(
                Fsrs.addDays(today, 1) to 2,
                Fsrs.addDays(today, 2) to 2,
                Fsrs.addDays(today, 3) to 2,
                Fsrs.addDays(today, 4) to 2,
                Fsrs.addDays(today, 5) to 2,
            ),
            counts(days),
        )
        assertEquals(days.sorted(), days.take(2) + days.drop(2)) // 非递减
    }

    @Test
    fun `stock N=100 limit=20 is fifteen per day over seven days`() {
        val days = ReviewQueuePlanner.stockSchedule(100, today, 20, emptyList())
        assertEquals(100, days.size)
        val perDay = counts(days)
        assertEquals(7, perDay.size)
        assertEquals(15, perDay[Fsrs.addDays(today, 1)])
        assertEquals(15, perDay[Fsrs.addDays(today, 6)])
        assertEquals(10, perDay[Fsrs.addDays(today, 7)])
    }

    @Test
    fun `stock N=200 limit=20 is twenty per day over ten days`() {
        val days = ReviewQueuePlanner.stockSchedule(200, today, 20, emptyList())
        assertEquals(200, days.size)
        val perDay = counts(days)
        assertEquals(10, perDay.size)
        assertEquals(20, perDay[Fsrs.addDays(today, 1)])
        assertEquals(20, perDay[Fsrs.addDays(today, 10)])
    }

    @Test
    fun `stock N=1 goes tomorrow`() {
        assertEquals(listOf(tomorrow), ReviewQueuePlanner.stockSchedule(1, today, 20, emptyList()))
    }

    @Test
    fun `stock N=0 and new N=0 return empty`() {
        assertTrue(ReviewQueuePlanner.stockSchedule(0, today, 20, emptyList()).isEmpty())
        assertTrue(ReviewQueuePlanner.newSchedule(0, today, 20, emptyList()).isEmpty())
    }

    @Test
    fun `stock respects existing new cards occupying quota and skips full days`() {
        // N=10, limit=20 → targetDays=7, perDayCap=2；明天已有 2 张新卡占满 → 从后天起每天 2 张
        val existing = listOf(newCard(tomorrow), newCard(tomorrow))
        val days = ReviewQueuePlanner.stockSchedule(10, today, 20, existing)
        assertEquals(
            mapOf(
                Fsrs.addDays(today, 2) to 2,
                Fsrs.addDays(today, 3) to 2,
                Fsrs.addDays(today, 4) to 2,
                Fsrs.addDays(today, 5) to 2,
                Fsrs.addDays(today, 6) to 2,
            ),
            counts(days),
        )
    }

    @Test
    fun `suspended new cards and reviewed cards do not occupy quota`() {
        val existing = listOf(
            newCard(tomorrow, suspended = true),
            newCard(tomorrow, reps = 1), // 已复习过的卡不是新卡
        )
        assertEquals(0, ReviewQueuePlanner.newCount(existing, tomorrow))
        val days = ReviewQueuePlanner.stockSchedule(1, today, 20, existing)
        assertEquals(listOf(tomorrow), days)
    }

    @Test
    fun `new schedule fills earliest day with room and spreads the rest`() {
        // limit=2，无占用：前 2 个明天、再 2 个后天
        val days = ReviewQueuePlanner.newSchedule(5, today, 2, emptyList())
        assertEquals(
            mapOf(
                Fsrs.addDays(today, 1) to 2,
                Fsrs.addDays(today, 2) to 2,
                Fsrs.addDays(today, 3) to 1,
            ),
            counts(days),
        )
        // 明天已有 1 张新卡：本批第 1 张仍明天（凑满 2），其余顺延
        val shifted = ReviewQueuePlanner.newSchedule(3, today, 2, listOf(newCard(tomorrow)))
        assertEquals(Fsrs.addDays(today, 1), shifted[0])
        assertEquals(Fsrs.addDays(today, 2), shifted[1])
        assertEquals(Fsrs.addDays(today, 2), shifted[2])
    }

    @Test
    fun `newCount counts only non-suspended new cards due on that date`() {
        val items = listOf(
            newCard(tomorrow),
            newCard(tomorrow),
            newCard(tomorrow, suspended = true),
            newCard(tomorrow, reps = 2),
            newCard(Fsrs.addDays(today, 2)),
        )
        assertEquals(2, ReviewQueuePlanner.newCount(items, tomorrow))
        assertEquals(1, ReviewQueuePlanner.newCount(items, Fsrs.addDays(today, 2)))
        assertEquals(0, ReviewQueuePlanner.newCount(items, today))
    }

    @Test
    fun `single new item picks earliest day with room`() {
        val existing = listOf(newCard(tomorrow), newCard(tomorrow))
        assertEquals(Fsrs.addDays(today, 2), ReviewQueuePlanner.nextNewDay(today, 2, existing))
        assertEquals(tomorrow, ReviewQueuePlanner.nextNewDay(today, 20, existing))
    }

    @Test
    fun `existing note reconcile uses new schedule after first batch`() {
        // 直接通过 store 验证“存量完成后，新增来源按 new 排期”
        val dir = java.nio.file.Files.createTempDirectory("queue-planner").toFile()
        try {
            val store = ReviewStore(dir, clock = { now })
            val notes = (1..4).map { i ->
                NotePoint(
                    id = "n$i",
                    sessionId = "s",
                    sessionTitle = "会话",
                    title = "要点$i",
                    content = "内容$i",
                    createdAt = 1,
                    updatedAt = 1,
                )
            }
            // limit=2：stock 4 张 → targetDays=7, perDayCap=1 → 每天 1 张，4 天
            store.reconcileWithSources(notes, now)
            val stock = store.currentState().items.values.groupingBy { it.dueDay }.eachCount()
            assertEquals(4, stock.size)
            assertTrue(stock.values.all { it == 1 })
            assertTrue(store.currentState().reconcileInitialized)
            // 新来源：limit=2，明天已有 1 张 → 明天可再放 1 张
            val fifth = notes.first().copy(id = "n5", title = "要点5", content = "内容5")
            store.reconcileWithSources(notes + fifth, now + 1_000)
            assertEquals(tomorrow, store.currentState().items[ReviewSources.itemIdFor("n5")]!!.dueDay)
            assertFalse(store.currentState().reconcileInitialized.not())
        } finally {
            dir.deleteRecursively()
        }
    }
}
