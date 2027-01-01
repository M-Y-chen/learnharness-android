package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint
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
 * ReviewStore：复习测试加速（forceDue / forceAllDue）。
 *
 * 语义锁定：
 *  - 未到期条目 → 今天到期（fsrs.due = 今天本地 00:00，dueDay = today），清 snooze，updatedAt 单调 bump；
 *  - 已到期且无 snooze → 不写盘、不 bump（forceDue 返回 true，forceAllDue 不计入修改数）；
 *  - 已到期但有 snooze → 归一到今天到期、清 snooze 并 bump（逾期项也归一到今天）；
 *  - 暂停条目 → 完全不动（forceDue 返回 false，forceAllDue 不计数）；
 *  - 只改 due/dueDay、snoozeUntil、updatedAt，FSRS 记忆字段与 history 不动；之后 rate 走真实 FSRS。
 */
class ReviewStoreForceDueTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private var now: Long = ReviewTime.atLocalTime("2027-01-01", 10, 0)
    private val today: String get() = Fsrs.studyDay(now)
    private val tomorrow: String get() = Fsrs.addDays(today, 1)
    private val yesterday: String get() = Fsrs.addDays(today, -1)

    private fun newStore(dir: File = tempFolder.root, clock: () -> Long = { now }): ReviewStore =
        ReviewStore(dir, clock = clock)

    private fun note(id: String) = NotePoint(
        id = id,
        sessionId = "s1",
        sessionTitle = "会话一",
        sessionCreatedAt = 50L,
        title = "要点$id",
        content = "内容$id",
        createdAt = 50L,
        updatedAt = 100L,
    )

    private fun itemId(noteId: String): String = ReviewSources.itemIdFor(noteId)

    private fun stateFile(dir: File = tempFolder.root): File = File(dir, "state.json")

    private fun backupFile(dir: File = tempFolder.root): File = File(dir, "state.json.bak")

    /** 通过真实评分把条目推进到未来，带上非零 FSRS 记忆字段与一条 history。 */
    private fun ReviewStore.seedReviewed(itemId: String, sessionId: String, atMs: Long = now): ReviewItem {
        val result = rate(
            itemId = itemId,
            rating = ReviewSelfAssessment.RATING_GOOD,
            questionCount = 2,
            correctCount = 2,
            sessionId = sessionId,
            targetCount = 2,
            difficulty = Difficulty.STANDARD,
            nowMs = atMs,
        )
        assertNotNull(result)
        return result!!.item
    }

    /** 直接覆盖条目（模拟同步来的/既有状态）；返回覆盖后的条目。 */
    private fun ReviewStore.replaceItem(itemId: String, transform: (ReviewItem) -> ReviewItem): ReviewItem {
        val updated = transform(currentState().items.getValue(itemId))
        assertTrue(applyRemoteItem(updated))
        return currentState().items.getValue(itemId)
    }

    @Test
    fun `force due makes a future reviewed item due today clears snooze bumps updatedAt and keeps fsrs memory and history`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        val reviewed = store.seedReviewed(id, "seed-session", now)
        assertTrue(reviewed.dueDay > today)
        assertTrue(store.snooze(id, 60, now + 1_000))
        val before = store.currentState().items.getValue(id)
        assertNotNull(before.snoozeUntil)
        assertTrue(before.history.isNotEmpty())
        assertTrue(before.fsrs.stability > 0.0)
        assertTrue(before.fsrs.difficulty > 0.0)
        assertNotNull(before.fsrs.last_review)

        val forceAt = now + 2_000
        assertTrue(store.forceDue(id, forceAt))
        val after = store.currentState().items.getValue(id)

        assertEquals(today, after.dueDay)
        assertEquals(today, after.fsrs.dueDay)
        assertEquals(Fsrs.localMidnight(today), after.fsrs.due)
        assertNull(after.snoozeUntil)
        assertEquals(ReviewTime.iso(forceAt), after.updatedAt)
        // 只改 due/dueDay/snoozeUntil/updatedAt；FSRS 记忆字段与历史原样保留。
        assertEquals(
            before.copy(
                fsrs = before.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                snoozeUntil = null,
                updatedAt = ReviewTime.iso(forceAt),
            ),
            after,
        )
        assertEquals(before.history, after.history)
        assertEquals(before.fsrs.stability, after.fsrs.stability, 0.0)
        assertEquals(before.fsrs.difficulty, after.fsrs.difficulty, 0.0)
        assertEquals(before.fsrs.state, after.fsrs.state)
        assertEquals(before.fsrs.reps, after.fsrs.reps)
        assertEquals(before.fsrs.lapses, after.fsrs.lapses)
        assertEquals(before.fsrs.scheduled_days, after.fsrs.scheduled_days)
        assertEquals(before.fsrs.elapsed_days, after.fsrs.elapsed_days)
        assertEquals(before.fsrs.learning_steps, after.fsrs.learning_steps)
        assertEquals(before.fsrs.last_review, after.fsrs.last_review)
        assertFalse(after.isSnoozed(forceAt))
        assertTrue(after.isDue(today))

        // 已通过 commit 落盘；新实例可读回。
        assertEquals(after, newStore().load().items.getValue(id))

        // 重复调用：已是立即到期且无 snooze，返回 true 但不写数据 / 不 bump updatedAt。
        assertTrue(store.forceDue(id, forceAt + 1_000))
        assertEquals(after, store.currentState().items.getValue(id))
    }

    @Test
    fun `force due rejects missing and suspended items without touching state or files`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("active"), note("paused")), now)
        val activeId = itemId("active")
        val pausedId = itemId("paused")
        store.seedReviewed(activeId, "seed-active", now)
        assertTrue(store.snooze(pausedId, 60, now))
        assertTrue(store.setSuspended(pausedId, true, now + 1_000))
        val before = store.currentState()
        val mainBefore = stateFile().readText()
        val backupBefore = backupFile().readText()

        val forceAt = now + 2_000
        assertFalse(store.forceDue("android:note:missing", forceAt))
        assertFalse(store.forceDue(pausedId, forceAt))
        assertEquals(before, store.currentState())
        assertEquals("暂停/缺失条目不应触发写盘", mainBefore, stateFile().readText())
        assertEquals(backupBefore, backupFile().readText())
    }

    @Test
    fun `already due items without snooze are successful no-ops and keep their due dates and updatedAt`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("due-today"), note("overdue")), now)
        val dueTodayId = itemId("due-today")
        val overdueId = itemId("overdue")
        val dueTodayBefore = store.replaceItem(dueTodayId) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                updatedAt = ReviewTime.iso(now + 100),
            )
        }
        val overdueBefore = store.replaceItem(overdueId) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(yesterday), dueDay = yesterday),
                updatedAt = ReviewTime.iso(now + 200),
            )
        }
        assertEquals(today, dueTodayBefore.dueDay)
        assertEquals(yesterday, overdueBefore.dueDay)
        val mainBefore = stateFile().readText()
        val backupBefore = backupFile().readText()

        val forceAt = now + 5_000
        assertTrue(store.forceDue(dueTodayId, forceAt))
        assertTrue("逾期但已到期且无 snooze：已是立即到期，返回 true 不写盘", store.forceDue(overdueId, forceAt))
        assertEquals(dueTodayBefore, store.currentState().items.getValue(dueTodayId))
        assertEquals(overdueBefore, store.currentState().items.getValue(overdueId))
        assertEquals("forceDue 对已到期且无 snooze 的条目不应写盘", mainBefore, stateFile().readText())
        assertEquals(backupBefore, backupFile().readText())

        // 全部立即到期同样跳过它们：计数 0，且不写盘。
        assertEquals(0, store.forceAllDue(forceAt + 1_000))
        assertEquals(dueTodayBefore, store.currentState().items.getValue(dueTodayId))
        assertEquals(overdueBefore, store.currentState().items.getValue(overdueId))
        assertEquals(mainBefore, stateFile().readText())
        assertEquals(backupBefore, backupFile().readText())
    }

    @Test
    fun `force due on due items with snooze clears snooze and normalizes them to today`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("due-today"), note("overdue")), now)
        val dueTodayId = itemId("due-today")
        val overdueId = itemId("overdue")
        val dueTodayBefore = store.replaceItem(dueTodayId) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 10),
            )
        }
        val overdueBefore = store.replaceItem(overdueId) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(yesterday), dueDay = yesterday),
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 20),
            )
        }
        val forceAt = now + 1_000

        assertTrue(store.forceDue(dueTodayId, forceAt))
        assertTrue(store.forceDue(overdueId, forceAt))

        val dueTodayAfter = store.currentState().items.getValue(dueTodayId)
        val overdueAfter = store.currentState().items.getValue(overdueId)
        assertEquals(today, dueTodayAfter.dueDay)
        assertEquals(today, dueTodayAfter.fsrs.dueDay)
        assertEquals(Fsrs.localMidnight(today), dueTodayAfter.fsrs.due)
        assertNull(dueTodayAfter.snoozeUntil)
        assertEquals(ReviewTime.iso(forceAt), dueTodayAfter.updatedAt)
        assertEquals(
            dueTodayBefore.copy(
                fsrs = dueTodayBefore.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                snoozeUntil = null,
                updatedAt = ReviewTime.iso(forceAt),
            ),
            dueTodayAfter,
        )

        assertEquals("已逾期且有 snooze：归一到今天", today, overdueAfter.dueDay)
        assertEquals(today, overdueAfter.fsrs.dueDay)
        assertEquals(Fsrs.localMidnight(today), overdueAfter.fsrs.due)
        assertEquals(overdueBefore.fsrs.reps, overdueAfter.fsrs.reps)
        assertEquals(overdueBefore.fsrs.state, overdueAfter.fsrs.state)
        assertEquals(overdueBefore.fsrs.last_review, overdueAfter.fsrs.last_review)
        assertNull(overdueAfter.snoozeUntil)
        assertEquals(ReviewTime.iso(forceAt), overdueAfter.updatedAt)
        assertEquals(
            overdueBefore.copy(
                fsrs = overdueBefore.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                snoozeUntil = null,
                updatedAt = ReviewTime.iso(forceAt),
            ),
            overdueAfter,
        )

        // 再次调用已无可清 snooze：no-op。
        assertTrue(store.forceDue(overdueId, forceAt + 1_000))
        assertEquals(overdueAfter, store.currentState().items.getValue(overdueId))
    }

    @Test
    fun `force all due changes only unpaused items that need it in one commit and is idempotent`() {
        val store = newStore()
        val names = listOf(
            "future",
            "future-snoozed",
            "today-snoozed",
            "today",
            "overdue",
            "suspended",
            "overdue-snoozed",
        )
        store.reconcileWithSources(names.map { note(it) }, now)
        fun id(name: String): String = itemId(name)

        // a) 已评过分、未来到期：验证 history/FSRS 记忆字段在 forceAllDue 后仍保留。
        val futureBefore = store.seedReviewed(id("future"), "history-a", now)
        assertTrue(futureBefore.dueDay > today)
        // b) 已评过分、未来到期且 snooze 未到点。
        store.seedReviewed(id("future-snoozed"), "history-b", now)
        assertTrue(store.snooze(id("future-snoozed"), 60, now + 1_000))
        // c) 今天到期且 snooze 未到点。
        store.replaceItem(id("today-snoozed")) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 30),
            )
        }
        // d) 今天到期、无 snooze（no-op）。
        store.replaceItem(id("today")) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                updatedAt = ReviewTime.iso(now + 40),
            )
        }
        // e) 逾期、无 snooze（no-op，保留逾期日）。
        store.replaceItem(id("overdue")) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(yesterday), dueDay = yesterday),
                updatedAt = ReviewTime.iso(now + 50),
            )
        }
        // f) 暂停、未来到期且 snooze 未到点（完全不动）。
        store.replaceItem(id("suspended")) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(tomorrow), dueDay = tomorrow),
                suspended = true,
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 60),
            )
        }
        // g) 逾期且 snooze 未到点（归一到今天并清 snooze）。
        store.replaceItem(id("overdue-snoozed")) { item ->
            item.copy(
                fsrs = item.fsrs.copy(due = Fsrs.localMidnight(yesterday), dueDay = yesterday),
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 70),
            )
        }

        // 无关状态不应被 forceAllDue 触碰。
        assertNotNull(
            store.saveSettings(
                ReviewSettings(review = ReviewPrefs(dailyNewLimit = 7, reminderTime = "08:30")),
                now,
            ),
        )
        assertTrue(store.recordSessionStart("session-keep", id("future"), 4, Difficulty.STANDARD, now))
        assertTrue(store.applyRemoteTombstone("android:note:gone"))

        val before = store.currentState()
        assertEquals(7, before.items.size)
        assertTrue("android:note:gone" in before.suppressedIds)
        val mainBefore = stateFile().readText()

        val forceAt = now + 10_000
        // 修改：future、future-snoozed、today-snoozed、overdue-snoozed；today/overdue/suspended 不动。
        assertEquals(4, store.forceAllDue(forceAt))
        val after = store.currentState()

        // 所有被修改的条目（未到期或带 snooze）→ 今天到期、清 snooze、bump updatedAt；
        // history 与 FSRS 记忆字段保留，逾期且带 snooze 的也归一到今天。
        for (name in listOf("future", "future-snoozed", "today-snoozed", "overdue-snoozed")) {
            val beforeItem = before.items.getValue(id(name))
            val afterItem = after.items.getValue(id(name))
            assertEquals(today, afterItem.dueDay)
            assertEquals(today, afterItem.fsrs.dueDay)
            assertEquals(Fsrs.localMidnight(today), afterItem.fsrs.due)
            assertNull(afterItem.snoozeUntil)
            assertEquals(ReviewTime.iso(forceAt), afterItem.updatedAt)
            assertEquals(beforeItem.history, afterItem.history)
            assertEquals(
                beforeItem.copy(
                    fsrs = beforeItem.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                    snoozeUntil = null,
                    updatedAt = ReviewTime.iso(forceAt),
                ),
                afterItem,
            )
        }
        // 已到期且无 snooze、暂停项：完全不动。
        for (name in listOf("today", "overdue", "suspended")) {
            assertEquals(before.items.getValue(id(name)), after.items.getValue(id(name)))
        }
        // 无关状态保持。
        assertEquals(before.settings, after.settings)
        assertEquals(before.settingsSavedAt, after.settingsSavedAt)
        assertEquals(before.sessions, after.sessions)
        assertEquals(before.suppressedIds, after.suppressedIds)
        assertEquals(before.reconcileInitialized, after.reconcileInitialized)
        assertEquals(before.version, after.version)

        // 一次 commit：.bak 正好是调用前的主文件（多次 commit 会留下中间态）。
        assertEquals(mainBefore, backupFile().readText())
        assertEquals(after, newStore().load())

        // 重复调用幂等：全部已到期（或暂停），计数 0，不写盘。
        val mainAfter = stateFile().readText()
        val backupAfter = backupFile().readText()
        assertEquals(0, store.forceAllDue(forceAt + 1_000))
        assertEquals(after, store.currentState())
        assertEquals(mainAfter, stateFile().readText())
        assertEquals(backupAfter, backupFile().readText())
    }

    @Test
    fun `rating after force due reschedules through real fsrs and records history`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("reviewed"), note("new")), now)
        val reviewedId = itemId("reviewed")
        val newId = itemId("new")

        // 已复习过的未来条目：评分后已进入 review 状态并带 history。
        val first = store.seedReviewed(reviewedId, "session-1", now)
        assertTrue(first.dueDay > today)
        assertTrue(store.snooze(reviewedId, 60, now + 1_000))

        // 新条目（state=0）与已复习条目都强制到今天到期。
        val forceAt = now + 2_000
        assertEquals(2, store.forceAllDue(forceAt))
        val forcedReviewed = store.currentState().items.getValue(reviewedId)
        val forcedNew = store.currentState().items.getValue(newId)
        assertEquals(today, forcedReviewed.dueDay)
        assertEquals(today, forcedNew.dueDay)
        assertEquals(today, forcedNew.fsrs.dueDay)
        assertEquals(Fsrs.localMidnight(today), forcedNew.fsrs.due)
        assertEquals(0, forcedNew.fsrs.state)
        assertEquals(0, forcedNew.fsrs.reps)
        assertNull(forcedNew.fsrs.last_review)
        assertNull(forcedNew.snoozeUntil)

        val rateAt = now + 60_000
        val reviewedResult = store.rate(
            itemId = reviewedId,
            rating = ReviewSelfAssessment.RATING_GOOD,
            questionCount = 2,
            correctCount = 2,
            sessionId = "session-2",
            targetCount = 2,
            difficulty = Difficulty.STANDARD,
            nowMs = rateAt,
        )
        assertNotNull(reviewedResult)
        val reviewedAfter = reviewedResult!!.item
        val expectedReviewed = Fsrs.rate(forcedReviewed.fsrs, ReviewSelfAssessment.RATING_GOOD, rateAt)
        assertEquals(expectedReviewed, reviewedAfter.fsrs)
        assertEquals(expectedReviewed.dueDay, reviewedAfter.dueDay)
        assertEquals(Fsrs.localMidnight(reviewedAfter.dueDay), reviewedAfter.fsrs.due)
        assertTrue(reviewedAfter.dueDay > today)
        assertEquals(today, reviewedAfter.history.last().dueBefore)
        assertEquals(reviewedAfter.dueDay, reviewedAfter.history.last().dueAfter)
        assertNull(reviewedAfter.snoozeUntil)
        // 真实 FSRS：state 2、第二次评分后 reps=2，history 追加而非覆盖。
        assertEquals(2, reviewedAfter.fsrs.state)
        assertEquals(2, reviewedAfter.fsrs.reps)
        assertEquals(2, reviewedAfter.history.size)
        assertEquals("session-2", reviewedAfter.history.last().sessionId)
        assertEquals(rateAt, reviewedAfter.fsrs.last_review)

        val newResult = store.rate(
            itemId = newId,
            rating = ReviewSelfAssessment.RATING_GOOD,
            questionCount = 1,
            correctCount = 1,
            sessionId = "session-3",
            targetCount = 1,
            difficulty = Difficulty.STANDARD,
            nowMs = rateAt,
        )
        assertNotNull(newResult)
        val newAfter = newResult!!.item
        val expectedNew = Fsrs.rate(forcedNew.fsrs, ReviewSelfAssessment.RATING_GOOD, rateAt)
        assertEquals(expectedNew, newAfter.fsrs)
        assertEquals(2, newAfter.fsrs.state)
        assertEquals(1, newAfter.fsrs.reps)
        assertTrue(newAfter.dueDay > today)
        assertEquals(today, newAfter.history.single().dueBefore)
        assertEquals(newAfter.dueDay, newAfter.history.single().dueAfter)

        // 评分结果已落盘。
        val reloaded = newStore().load()
        assertEquals(reviewedAfter, reloaded.items.getValue(reviewedId))
        assertEquals(newAfter, reloaded.items.getValue(newId))
    }
}
