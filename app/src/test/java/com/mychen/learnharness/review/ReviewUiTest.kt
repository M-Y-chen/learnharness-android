package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** ReviewUiState / ReviewUiStates 纯函数：sources、today、due/overdue、日历 helper、sessionInfo、preview。 */
class ReviewUiTest {

    private val now = ReviewTime.atLocalTime("2027-01-02", 9, 0)
    private val today = ReviewTime.localDay(now)
    private val yesterday = Fsrs.addDays(today, -1)
    private val tomorrow = Fsrs.addDays(today, 1)

    private fun note(id: String, title: String = "要点$id") = NotePoint(
        id = id,
        sessionId = "s1",
        sessionTitle = "会话一",
        title = title,
        content = "内容$id",
        createdAt = 1,
        updatedAt = 1,
    )

    private fun item(
        id: String,
        dueDay: String,
        title: String = "条目$id",
        suspended: Boolean = false,
        snoozeUntil: String? = null,
        history: List<ReviewHistoryEntry> = emptyList(),
    ): ReviewItem = ReviewItem(
        id = id,
        origin = if (id.startsWith("desktop:")) ReviewLimits.ORIGIN_DESKTOP else ReviewLimits.ORIGIN_ANDROID,
        sourceId = id.substringAfterLast(':'),
        title = title,
        content = "内容",
        createdAt = ReviewTime.iso(now),
        updatedAt = ReviewTime.iso(now),
        fsrs = Fsrs.createCard(dueDay, now),
        suspended = suspended,
        snoozeUntil = snoozeUntil,
        history = history,
    )

    private fun historyOn(atMs: Long, rating: Int = 3) = ReviewHistoryEntry(
        at = ReviewTime.iso(atMs),
        rating = rating,
        questionCount = 2,
        correctCount = 1,
        sessionId = "s",
        dueBefore = today,
        dueAfter = tomorrow,
    )

    @Test
    fun `build computes today counts sources enrollment suppressed and next reminder`() {
        val state = ReviewState(
            items = mapOf(
                "android:note:n1" to item("android:note:n1", yesterday, "逾期"),
                "android:note:n2" to item("android:note:n2", today, "今日"),
                "android:note:n3" to item("android:note:n3", tomorrow, "未来"),
                "android:note:n4" to item("android:note:n4", yesterday, "暂停", suspended = true),
                "desktop:graph:g1" to item("desktop:graph:g1", today, "桌面今日"),
            ),
            settings = ReviewSettings(review = ReviewPrefs(reminderTime = "20:00")),
            suppressedIds = listOf("android:note:n5"),
        )
        val notes = listOf(note("n1"), note("n2"), note("n3"), note("n4"), note("n5"))

        val ui = ReviewUiStates.build(state, notes, now)

        assertTrue(ui.loaded)
        assertEquals(today, ui.today)
        assertEquals(5, ui.items.size)
        // 今日待复习 = 未暂停 dueDay <= today：逾期 n1 + 今日 n2 + 桌面今日 g1
        assertEquals(3, ui.dueCount)
        // 逾期 = 未暂停 dueDay < today：n1（n4 已暂停不计）
        assertEquals(1, ui.overdueCount)
        assertEquals(listOf("android:note:n1", "android:note:n2", "desktop:graph:g1"), ui.todayItems().map { it.id })
        assertEquals(listOf("android:note:n1"), ui.overdueItems().map { it.id })
        assertEquals(listOf("android:note:n3"), ui.plannedItemsOn(tomorrow).map { it.id })
        assertEquals(listOf("android:note:n2", "desktop:graph:g1"), ui.plannedItemsOn(today).map { it.id })
        assertEquals(1, ui.suspendedItems.size)

        // sources = 全部 notes；未入队/已 suppressed 标记
        assertEquals(notes.map { it.id }, ui.sources.map { it.id })
        val s1 = ui.sources.first { it.id == "n1" }
        assertEquals("android:note:n1", s1.itemId)
        assertTrue(s1.enrolled)
        assertFalse(s1.suppressed)
        val s5 = ui.sources.first { it.id == "n5" }
        assertFalse(s5.enrolled)
        assertTrue(s5.suppressed)
        assertEquals(listOf("n5"), ui.unenrolledSources.map { it.id })
        assertEquals("会话一", s1.sessionTitle)

        // 下次提醒：今天 20:00
        assertEquals(ReviewTime.atLocalTime(today, 20, 0), ui.nextReminderAt)
        assertEquals("20:00", ui.settings.review.reminderTime)
        assertEquals(0L, ui.savedAt)

        // 查找/到期/稍后 helper
        assertEquals("今日", ui.findItem("android:note:n2")!!.title)
        assertTrue(ui.findItem("android:note:n1")!!.isOverdue(today))
        assertTrue(ui.findItem("android:note:n2")!!.isDue(today))
        assertFalse(ui.findItem("android:note:n3")!!.isDue(today))
        assertFalse(ui.findItem("android:note:n4")!!.isDue(today))
        val snoozed = item("x", today, snoozeUntil = ReviewTime.iso(now + 60_000))
        assertTrue(snoozed.isSnoozed(now))
        assertFalse(snoozed.isSnoozed(now + 120_000))
    }

    @Test
    fun `disabled reminders yield null nextReminderAt`() {
        val state = ReviewState(
            settings = ReviewSettings(review = ReviewPrefs(reminderEnabled = false)),
        )
        val ui = ReviewUiStates.build(state, emptyList(), now)
        assertNull(ui.nextReminderAt)
        assertEquals(0, ui.dueCount)
        assertEquals(0, ui.overdueCount)
        assertTrue(ui.items.isEmpty())
    }

    @Test
    fun `completedCountOn groups history by local date and dedupes per item`() {
        val todayStart = ReviewTime.atLocalTime(today, 8, 0)
        val state = ReviewState(
            items = mapOf(
                "a" to item("a", today, history = listOf(historyOn(todayStart), historyOn(todayStart + 60_000))),
                "b" to item("b", tomorrow, history = listOf(historyOn(todayStart + 3_600_000))),
                "c" to item("c", tomorrow, history = listOf(historyOn(todayStart - 86_400_000))),
            ),
        )
        val ui = ReviewUiStates.build(state, emptyList(), now)
        assertEquals(2, ui.completedCountOn(today))
        assertEquals(1, ui.completedCountOn(yesterday))
        assertEquals(0, ui.completedCountOn(tomorrow))
    }

    @Test
    fun `session info reports counts suggestion and completion`() {
        val item = item("android:note:n1", today, title = "贝叶斯", history = emptyList())
        val study = StudyConfig(
            kind = ReviewLimits.KIND_REVIEW,
            difficulty = Difficulty.CHALLENGE,
            practiceCount = 3,
            points = listOf(StudyPoint("android:note:n1", "贝叶斯", 3, Difficulty.CHALLENGE)),
            review = StudyReviewRef("android:note:n1", 3),
        )
        val session = Session(
            id = "s1",
            mode = SessionMode.PRACTICE,
            title = "复习：贝叶斯",
            goal = "贝叶斯",
            study = study,
            reviewItemId = "android:note:n1",
            answers = mapOf(
                "q1" to AnswerRecord("q1", QuestionKind.SINGLE, listOf("A"), submittedAt = 1, correct = true),
                "q2" to AnswerRecord("q2", QuestionKind.SINGLE, listOf("A"), submittedAt = 2, correct = false),
                "q3" to AnswerRecord("q3", QuestionKind.SHORT, text = "答案", submittedAt = 3, correct = null),
            ),
        )
        val info = ReviewUiStates.sessionInfo(session, item, completed = false)!!
        assertEquals("s1", info.sessionId)
        assertEquals("android:note:n1", info.itemId)
        assertEquals("贝叶斯", info.itemTitle)
        assertEquals(3, info.targetCount)
        assertEquals(Difficulty.CHALLENGE, info.difficulty)
        assertEquals(3, info.answeredCount)
        assertEquals(1, info.correctCount)
        assertEquals(1, info.unknownCount)
        // 1 对 1 错 1 未知 → 模糊（2）
        assertEquals(2, info.suggestedRating)
        assertFalse(info.completed)
        assertNull(info.nextDueDay)

        val completed = ReviewUiStates.sessionInfo(session, item, completed = true)!!
        assertTrue(completed.completed)
        assertEquals(item.dueDay, completed.nextDueDay)

        val unanswered = session.copy(answers = emptyMap())
        val none = ReviewUiStates.sessionInfo(unanswered, item, completed = false)!!
        assertEquals(0, none.answeredCount)
        assertNull(none.suggestedRating)

        assertNull(ReviewUiStates.sessionInfo(session.copy(reviewItemId = null), item, false))
        assertNull(ReviewUiStates.sessionInfo(session, null, false))
    }

    @Test
    fun `preview returns four next due days matching fsrs preview`() {
        val item = item("android:note:n1", today)
        val preview = ReviewUiStates.preview(item, now)
        assertEquals(setOf(1, 2, 3, 4), preview.keys)
        val fsrsPreview = Fsrs.preview(item.fsrs, now)
        for (rating in 1..4) {
            assertEquals(fsrsPreview[rating]!!.dueDay, preview[rating])
            assertTrue(preview[rating]!! > today)
        }
        assertNotNull(preview[4])
    }
}
