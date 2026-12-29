package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** ReviewStore：reconcile / 排期 / 手动增删 / 暂停 / snooze / 明天 / 评分 / settings / 原子写。 */
class ReviewStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private var now: Long = ReviewTime.atLocalTime("2027-01-01", 10, 0)
    private val today: String get() = Fsrs.studyDay(now)
    private val tomorrow: String get() = Fsrs.addDays(today, 1)

    private fun newStore(dir: File = tempFolder.root, clock: () -> Long = { now }): ReviewStore =
        ReviewStore(dir, clock = clock)

    private fun note(
        id: String,
        title: String = "要点$id",
        content: String = "内容$id",
        sessionId: String = "s1",
        sessionTitle: String = "会话一",
        updatedAt: Long = 100L,
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 50L,
        title = title,
        content = content,
        createdAt = 50L,
        updatedAt = updatedAt,
    )

    private fun notes(count: Int): List<NotePoint> = (1..count).map { note("n$it") }

    private fun itemId(noteId: String): String = ReviewSources.itemIdFor(noteId)

    private fun ReviewStore.rateNew(itemId: String, rating: Int = 3, sessionId: String = "session-1"): ReviewRateResult? {
        val stats = ReviewAnswerStats(answered = 2, knownCorrect = 1, knownIncorrect = 0, unknown = 1)
        return rate(
            itemId = itemId,
            rating = rating,
            questionCount = stats.answered,
            correctCount = stats.knownCorrect,
            sessionId = sessionId,
            targetCount = 2,
            difficulty = Difficulty.STANDARD,
            nowMs = now,
        )
    }

    // -----------------------------------------------------------------------
    // reconcile / 排期
    // -----------------------------------------------------------------------

    @Test
    fun `first reconcile with 10 notes spreads stock over five days of two and marks initialized`() {
        val store = newStore()
        val result = store.reconcileWithSources(notes(10), now)

        assertTrue(result.changed)
        assertEquals(10, result.added)
        val state = store.currentState()
        assertTrue(state.reconcileInitialized)
        val byDay = state.items.values.groupingBy { it.dueDay }.eachCount()
        assertEquals(
            mapOf(
                Fsrs.addDays(today, 1) to 2,
                Fsrs.addDays(today, 2) to 2,
                Fsrs.addDays(today, 3) to 2,
                Fsrs.addDays(today, 4) to 2,
                Fsrs.addDays(today, 5) to 2,
            ),
            byDay,
        )
        val first = state.items[itemId("n1")]!!
        assertEquals(ReviewLimits.ORIGIN_ANDROID, first.origin)
        assertEquals("n1", first.sourceId)
        assertEquals("s1", first.sourceSessionId)
        assertEquals("会话一", first.sourceTitle)
        assertEquals("要点n1", first.title)
        assertEquals("内容n1", first.content)
        assertEquals(ReviewTime.iso(now), first.createdAt)
        assertEquals(ReviewTime.iso(now), first.updatedAt)
        assertEquals(0, first.fsrs.state)
        assertEquals(0, first.fsrs.reps)
        assertEquals(tomorrow, first.dueDay)
        assertEquals(Fsrs.localMidnight(tomorrow), first.fsrs.due)
        assertTrue(first.history.isEmpty())
        assertNull(first.snoozeUntil)
        assertFalse(first.suspended)
        // 来源顺序：同一天内 n1、n2；n3、n4 ……
        val day1 = state.items.values.filter { it.dueDay == tomorrow }.map { it.sourceId }.sorted()
        assertEquals(listOf("n1", "n2"), day1)
    }

    @Test
    fun `stock schedule for 100 notes is 15 per day for seven days and 200 is 20 per day for ten`() {
        val store100 = newStore(File(tempFolder.root, "s100"))
        store100.reconcileWithSources(notes(100), now)
        val days100 = store100.currentState().items.values.groupingBy { it.dueDay }.eachCount()
        assertEquals(7, days100.size)
        assertEquals(15, days100[Fsrs.addDays(today, 1)])
        assertEquals(10, days100[Fsrs.addDays(today, 7)])
        assertEquals(100, days100.values.sum())

        val store200 = newStore(File(tempFolder.root, "s200"))
        store200.reconcileWithSources(notes(200), now)
        val days200 = store200.currentState().items.values.groupingBy { it.dueDay }.eachCount()
        assertEquals(10, days200.size)
        assertEquals(20, days200[Fsrs.addDays(today, 1)])
        assertEquals(20, days200[Fsrs.addDays(today, 10)])
        assertEquals(200, days200.values.sum())
    }

    @Test
    fun `single first note is scheduled tomorrow and existing new cards consume the daily quota`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        assertEquals(tomorrow, store.currentState().items[itemId("n1")]!!.dueDay)

        // 已有另一端的未暂停新卡占用明天 1 个额度：limit=1 时本机新来源顺延到后天。
        store.applyRemoteItem(
            desktopItem(id = "desktop:graph:x1", dueDay = tomorrow, updatedAtMs = now + 10),
        )
        val second = newStore(File(tempFolder.root, "s2"))
        val settings = ReviewSettings(review = ReviewPrefs(dailyNewLimit = 1))
        second.saveSettings(settings, now)
        second.reconcileWithSources(listOf(note("a")), now)
        assertEquals(tomorrow, second.currentState().items[itemId("a")]!!.dueDay)
        // 新排期：下一张新卡最早 ≥ 明天且当天已满 → 后天。
        val list = second.addManual(note("b"), now)
        assertEquals(Fsrs.addDays(today, 2), list!!.dueDay)
    }

    @Test
    fun `suspended new cards do not consume daily quota`() {
        val existing = listOf(
            desktopItem("desktop:graph:s", dueDay = tomorrow, suspended = true, updatedAtMs = now + 5),
        )
        val schedule = ReviewQueuePlanner.newSchedule(1, today, 1, existing)
        assertEquals(tomorrow, schedule.single())
    }

    @Test
    fun `auto enroll off keeps existing items and still handles source updates and deletions but adds nothing`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = false)), now)

        // 新来源不入队
        val added = store.reconcileWithSources(listOf(note("n1"), note("n2"), note("n3")), now)
        assertFalse(added.changed)
        assertNull(store.currentState().items[itemId("n3")])

        // 已有来源内容更新仍同步（autoEnroll 关闭也执行）
        val updated = store.reconcileWithSources(
            listOf(note("n1", title = "新标题", content = "新内容"), note("n2")),
            now + 1_000,
        )
        assertTrue(updated.changed)
        assertEquals(1, updated.updated)
        val n1 = store.currentState().items[itemId("n1")]!!
        assertEquals("新标题", n1.title)
        assertEquals("新内容", n1.content)
        assertEquals(ReviewTime.iso(now + 1_000), n1.updatedAt)

        // 来源消失 → 删除 + suppressed（即使 autoEnroll=false）
        val removed = store.reconcileWithSources(listOf(note("n1", title = "新标题", content = "新内容")), now + 2_000)
        assertTrue(removed.changed)
        assertEquals(1, removed.removed)
        assertNull(store.currentState().items[itemId("n2")])
        assertTrue(itemId("n2") in store.currentState().suppressedIds)
    }

    @Test
    fun `reconcile updates only changed source fields and leaves desktop-origin items untouched`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1", title = "A", content = "X")), now)
        val before = store.currentState().items[itemId("n1")]!!
        // 同步来的桌面条目（非本端来源）
        val desktop = desktopItem("desktop:graph:d1", dueDay = tomorrow, updatedAtMs = now + 100)
        store.applyRemoteItem(desktop)

        // 相同来源：不变
        val same = store.reconcileWithSources(listOf(note("n1", title = "A", content = "X")), now + 500)
        assertFalse(same.changed)
        assertEquals(before.updatedAt, store.currentState().items[itemId("n1")]!!.updatedAt)

        // 桌面条目即使没有对应 note 来源也不被删除
        val after = store.reconcileWithSources(listOf(note("n1", title = "A", content = "X")), now + 900)
        assertFalse(after.changed)
        assertEquals(desktop, store.currentState().items["desktop:graph:d1"])
    }

    @Test
    fun `removed source is suppressed and not auto enrolled again until manually added`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        assertTrue(store.removeItem(itemId("n1")))
        assertTrue(itemId("n1") in store.currentState().suppressedIds)
        assertNull(store.currentState().items[itemId("n1")])

        // 来源仍在 → reconcile 不自动重新入队
        val result = store.reconcileWithSources(listOf(note("n1"), note("n2")), now + 1_000)
        assertFalse(result.changed)
        assertNull(store.currentState().items[itemId("n1")])

        // 手动加入：清 suppressed，按 new 排期（不是 stock），新 FSRS/新时间
        val added = store.addManual(note("n1"), now + 2_000)
        assertNotNull(added)
        assertFalse(itemId("n1") in store.currentState().suppressedIds)
        assertEquals(itemId("n1"), added!!.id)
        assertNull(added.history.firstOrNull())
        assertEquals(ReviewTime.iso(now + 2_000), added.createdAt)
        assertEquals(tomorrow, added.dueDay)
    }

    @Test
    fun `manual add ignores autoEnroll and uses new schedule starting tomorrow`() {
        val store = newStore()
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = false, dailyNewLimit = 1)), now)
        val a = store.addManual(note("a"), now)
        val b = store.addManual(note("b"), now)
        assertNotNull(a)
        assertNotNull(b)
        assertEquals(tomorrow, a!!.dueDay)
        assertEquals(Fsrs.addDays(today, 2), b!!.dueDay)
        // 已存在：重复手动加入无操作
        val again = store.addManual(note("a"), now + 5_000)
        assertEquals(a.updatedAt, again!!.updatedAt)
    }

    @Test
    fun `title falls back to first content line then unnamed`() {
        val store = newStore()
        store.reconcileWithSources(
            listOf(
                note("n1", title = "  ", content = "\n  第一行标题  \n第二行"),
                note("n2", title = "", content = ""),
            ),
            now,
        )
        val items = store.currentState().items
        assertEquals("第一行标题", items[itemId("n1")]!!.title)
        assertEquals("未命名知识点", items[itemId("n2")]!!.title)
    }

    // -----------------------------------------------------------------------
    // settings / overrides
    // -----------------------------------------------------------------------

    @Test
    fun `settings save normalizes invalid values back to defaults and sets savedAt`() {
        val store = newStore()
        val dirty = ReviewSettings(
            schemaVersion = 9,
            quiz = QuizPrefs(
                difficulty = Difficulty.CHALLENGE,
                probeCount = 99,
                checkCount = 0,
                perPointCount = 11,
                practiceCount = 21,
            ),
            review = ReviewPrefs(
                autoEnroll = false,
                reminderEnabled = false,
                reminderTime = "25:99",
                dailyNewLimit = 999,
            ),
            overrides = mapOf(
                "android:note:n1" to Override(questionCount = 0, difficulty = null),
                "desktop:graph:g1" to Override(questionCount = 5, difficulty = Difficulty.BASIC),
                "bad:key" to Override(questionCount = 3),
                "android:note:" to Override(questionCount = 3),
                "android:note:n2" to Override(questionCount = 99, difficulty = Difficulty.STANDARD),
            ),
        )
        val saved = store.saveSettings(dirty, now)
        assertNotNull(saved)
        val normalized = saved!!
        assertEquals(1, normalized.schemaVersion)
        assertEquals(Difficulty.CHALLENGE, normalized.quiz.difficulty)
        assertEquals(3, normalized.quiz.probeCount)
        assertEquals(1, normalized.quiz.checkCount)
        assertEquals(2, normalized.quiz.perPointCount)
        assertEquals(5, normalized.quiz.practiceCount)
        assertEquals("20:00", normalized.review.reminderTime)
        assertEquals(20, normalized.review.dailyNewLimit)
        assertFalse(normalized.review.autoEnroll)
        assertFalse(normalized.review.reminderEnabled)
        assertEquals(
            mapOf(
                "desktop:graph:g1" to Override(questionCount = 5, difficulty = Difficulty.BASIC),
                "android:note:n2" to Override(questionCount = null, difficulty = Difficulty.STANDARD),
            ),
            normalized.overrides,
        )
        assertEquals(now, store.currentState().settingsSavedAt)
        assertEquals(normalized, store.currentState().settings)
    }

    @Test
    fun `fresh empty reconcile completes initialization so first learned notes are all due tomorrow`() {
        val store = newStore()
        // 全新安装：首次 reconcile 时还没有任何知识要点 → 空批次也完成初始化（与桌面一致）
        val empty = store.reconcileWithSources(emptyList(), now)
        assertTrue(empty.changed)
        assertTrue(store.currentState().reconcileInitialized)
        assertTrue(store.currentState().items.isEmpty())

        // 之后第一轮学习产出 3 个要点 → 全部按 new 排期（次日首次复习），而不是 stock 分摊到 3 天
        val learnedAt = now + 60_000
        store.reconcileWithSources(notes(3), learnedAt)
        val items = store.currentState().items.values
        assertEquals(3, items.size)
        assertEquals(setOf(tomorrow), items.map { it.dueDay }.toSet())
        assertTrue(store.currentState().reconcileInitialized)
        // 再来 2 个新要点：limit=20，明天已有 3 张 < 20 → 仍全部明天
        store.reconcileWithSources(notes(5), learnedAt + 60_000)
        val all = store.currentState().items.values
        assertEquals(5, all.size)
        assertEquals(setOf(tomorrow), all.map { it.dueDay }.toSet())
    }

    @Test
    fun `empty reconcile with auto enroll off does not initialize until enabled and then existing notes are stock`() {
        val store = newStore()
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = false)), now)
        store.reconcileWithSources(emptyList(), now)
        assertFalse(store.currentState().reconcileInitialized)
        store.reconcileWithSources(notes(3), now + 1_000)
        assertTrue(store.currentState().items.isEmpty())
        assertFalse(store.currentState().reconcileInitialized)

        // 开启自动收录 → 重置 false；随后 reconcile 把已有 3 个要点按 stock（1/天，3 天）纳入
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = true, dailyNewLimit = 20)), now + 2_000)
        assertFalse(store.currentState().reconcileInitialized)
        store.reconcileWithSources(notes(3), now + 2_000)
        assertTrue(store.currentState().reconcileInitialized)
        val counts = store.currentState().items.values.groupingBy { it.dueDay }.eachCount()
        assertEquals(3, counts.size)
        assertEquals(1, counts[tomorrow])
        assertEquals(1, counts[Fsrs.addDays(today, 2)])
        assertEquals(1, counts[Fsrs.addDays(today, 3)])
    }

    @Test
    fun `settings decoding drops invalid override difficulty and non-integer counts`() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false }
        val raw = """
            {
              "schemaVersion": 1,
              "quiz": { "difficulty": "bogus", "probeCount": 99, "checkCount": 0, "perPointCount": 11, "practiceCount": 21 },
              "review": { "autoEnroll": true, "reminderEnabled": true, "reminderTime": "25:99", "dailyNewLimit": 0 },
              "overrides": {
                "android:note:n1": { "questionCount": "5", "difficulty": "challenge" },
                "android:note:n2": { "questionCount": "abc", "difficulty": "bogus" },
                "desktop:graph:g1": { "questionCount": 99, "difficulty": 5 },
                "bad:key": { "questionCount": 3 }
              }
            }
        """.trimIndent()
        val decoded = json.decodeFromString(ReviewSettings.serializer(), raw)
        val normalized = decoded.normalized()
        // 非法难度/题量回退默认；非法 override 字段丢弃（未知 difficulty 不应被回退成 adaptive 覆盖全局）
        assertEquals(Difficulty.ADAPTIVE, normalized.quiz.difficulty)
        assertEquals(3, normalized.quiz.probeCount)
        assertEquals(1, normalized.quiz.checkCount)
        assertEquals(2, normalized.quiz.perPointCount)
        assertEquals(5, normalized.quiz.practiceCount)
        assertEquals("20:00", normalized.review.reminderTime)
        assertEquals(20, normalized.review.dailyNewLimit)
        assertEquals(
            mapOf("android:note:n1" to Override(questionCount = 5, difficulty = Difficulty.CHALLENGE)),
            normalized.overrides,
        )

        // 序列化：未设置字段省略（不写 null）
        val encoded = Json { encodeDefaults = true; explicitNulls = false }
            .encodeToString(ReviewSettings.serializer(), normalized)
        val root = Json.parseToJsonElement(encoded) as kotlinx.serialization.json.JsonObject
        val overridesJson = root["overrides"].toString()
        assertTrue(overridesJson.contains("\"questionCount\":5"))
        assertFalse(overridesJson.contains("null"))
        assertFalse(overridesJson.contains("difficulty\":null"))
    }

    @Test
    fun `auto enroll off to on resets reconcile initialized so existing sources are stocked again`() {
        val store = newStore()
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = false)), now)
        assertFalse(store.currentState().reconcileInitialized)

        store.reconcileWithSources(notes(10), now)
        assertTrue(store.currentState().items.isEmpty())

        // 开启自动收录 → 重置初始化标记；随后 reconcile 按 stock 排期（2/天，5 天）
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = true, dailyNewLimit = 20)), now)
        assertFalse(store.currentState().reconcileInitialized)
        store.reconcileWithSources(notes(10), now)
        assertTrue(store.currentState().reconcileInitialized)
        val counts = store.currentState().items.values.groupingBy { it.dueDay }.eachCount()
        assertEquals(2, counts[tomorrow])
        assertEquals(5, counts.size)
    }

    @Test
    fun `settingsSavedAt is monotonic for same millisecond saves clock rollback and after remote adopt`() {
        val store = newStore()
        // 首次保存：max(now, 0+1) = now
        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "08:00")), now)
        assertEquals(now, store.currentState().settingsSavedAt)
        // 同毫秒第二次保存：+1（与桌面一致，避免同毫秒 LWW 冲突）
        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "08:01")), now)
        assertEquals(now + 1, store.currentState().settingsSavedAt)
        // 时钟回拨（now 更小）：仍递增到 old+1
        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "08:02")), now - 50_000)
        assertEquals(now + 2, store.currentState().settingsSavedAt)
        // override 保存同样单调
        assertTrue(store.setOverride(itemId("n1"), Override(questionCount = 3), now - 50_000))
        assertEquals(now + 3, store.currentState().settingsSavedAt)
        assertTrue(store.setOverride(itemId("n1"), null, now - 50_000))
        assertEquals(now + 4, store.currentState().settingsSavedAt)

        // 采用“未来”的远端设置（远端时钟略快）：savedAt = 远端时间（原样）
        val remoteTs = now + 300_000
        assertTrue(store.applyRemoteSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:00")), remoteTs))
        assertEquals(remoteTs, store.currentState().settingsSavedAt)
        // 本机随后保存（本机时钟仍落后于远端时间）→ max(now, remote+1) = remote+1，必赢旧远端
        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "09:30")), now)
        assertEquals(remoteTs + 1, store.currentState().settingsSavedAt)
        // 再保存 override → remote+2
        assertTrue(store.setOverride(itemId("n99"), Override(difficulty = Difficulty.CHALLENGE), now))
        assertEquals(remoteTs + 2, store.currentState().settingsSavedAt)
    }

    @Test
    fun `set override updates settingsSavedAt and removes empty overrides`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        assertTrue(store.setOverride(id, Override(questionCount = 5, difficulty = Difficulty.CHALLENGE), now + 10))
        assertEquals(Override(5, Difficulty.CHALLENGE), store.currentState().settings.overrides[id])
        assertEquals(now + 10, store.currentState().settingsSavedAt)

        assertTrue(store.setOverride(id, Override(questionCount = 99, difficulty = null), now + 20))
        assertNull(store.currentState().settings.overrides[id])
        assertEquals(now + 20, store.currentState().settingsSavedAt)

        assertFalse(store.setOverride("bad:key", Override(questionCount = 2), now + 30))
    }

    // -----------------------------------------------------------------------
    // 暂停 / snooze / 明天
    // -----------------------------------------------------------------------

    @Test
    fun `suspending keeps state and history and updates updatedAt`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        val before = store.currentState().items[id]!!
        assertTrue(store.setSuspended(id, true, now + 1_000))
        val paused = store.currentState().items[id]!!
        assertTrue(paused.suspended)
        assertEquals(before.fsrs, paused.fsrs)
        assertEquals(before.history, paused.history)
        assertEquals(ReviewTime.iso(now + 1_000), paused.updatedAt)
        assertFalse(paused.isDue(today))
        assertFalse(store.remindTomorrow(id, now + 2_000))

        assertTrue(store.setSuspended(id, false, now + 3_000))
        assertFalse(store.currentState().items[id]!!.suspended)
        assertEquals(before.dueDay, store.currentState().items[id]!!.dueDay)
    }

    @Test
    fun `snooze writes snoozeUntil from now plus minutes and keeps due day`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        assertTrue(store.snooze(id, 10, now))
        val snoozed = store.currentState().items[id]!!
        assertEquals(ReviewTime.iso(now + 10 * 60_000), snoozed.snoozeUntil)
        assertEquals(ReviewTime.iso(now + 1), snoozed.updatedAt) // 同毫秒：单调递增
        assertEquals(tomorrow, snoozed.dueDay)

        assertTrue(store.snooze(id, 60, now + 1_000))
        assertEquals(ReviewTime.iso(now + 1_000 + 60 * 60_000), store.currentState().items[id]!!.snoozeUntil)
        assertFalse(store.snooze(id, 0, now))
        assertFalse(store.snooze("missing", 10, now))
        assertFalse(store.snooze(id, 10_000, now))
    }

    @Test
    fun `remind tomorrow moves due day to local tomorrow clears snooze and keeps fsrs memory fields`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")

        // 未来条目（明天到期）不可“明天再提醒”
        assertFalse(store.remindTomorrow(id, now))

        // 让条目今天到期 / 逾期
        store.applyRemoteItem(
            store.currentState().items[id]!!.copy(
                fsrs = store.currentState().items[id]!!.fsrs.copy(
                    due = Fsrs.localMidnight(today),
                    dueDay = today,
                    reps = 1,
                    state = 2,
                    stability = 2.5,
                    difficulty = 4.5,
                ),
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 5),
            ),
        )
        val before = store.currentState().items[id]!!
        assertTrue(store.remindTomorrow(id, now + 1_000))
        val after = store.currentState().items[id]!!
        assertEquals(tomorrow, after.dueDay)
        assertEquals(Fsrs.localMidnight(tomorrow), after.fsrs.due)
        assertEquals(tomorrow, after.fsrs.dueDay)
        assertNull(after.snoozeUntil)
        assertEquals(before.fsrs.stability, after.fsrs.stability, 0.0)
        assertEquals(before.fsrs.difficulty, after.fsrs.difficulty, 0.0)
        assertEquals(before.fsrs.reps, after.fsrs.reps)
        assertEquals(before.history, after.history)
        assertEquals(ReviewTime.iso(now + 1_000), after.updatedAt)
        assertFalse(store.remindTomorrow(id, now + 2_000)) // 已不在到期/逾期范围
    }

    @Test
    fun `clear expired snoozes clears only past ones and bumps updatedAt`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        val id1 = itemId("n1")
        val id2 = itemId("n2")
        store.snooze(id1, 10, now) // 过期时间 now+10min
        store.snooze(id2, 60, now)
        assertFalse(store.clearExpiredSnoozes(now + 5 * 60_000))
        assertTrue(store.clearExpiredSnoozes(now + 20 * 60_000))
        assertNull(store.currentState().items[id1]!!.snoozeUntil)
        assertNotNull(store.currentState().items[id2]!!.snoozeUntil)
        // 清空 snooze 用当前时间更新 updatedAt（item 原 updatedAt 更早，取 max(now, old+1)）
        assertEquals(ReviewTime.iso(now + 20 * 60_000), store.currentState().items[id1]!!.updatedAt)
    }

    // -----------------------------------------------------------------------
    // 评分
    // -----------------------------------------------------------------------

    @Test
    fun `rate applies fsrs updates history clears snooze bumps updatedAt and rejects duplicate session`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        // 构造“今天到期”的条目，并设置 snooze
        val base = store.currentState().items[id]!!
        store.applyRemoteItem(
            base.copy(
                fsrs = base.fsrs.copy(due = Fsrs.localMidnight(today), dueDay = today),
                snoozeUntil = ReviewTime.iso(now + 60_000),
                updatedAt = ReviewTime.iso(now + 2),
            ),
        )
        val before = store.currentState().items[id]!!
        val result = store.rate(
            itemId = id,
            rating = ReviewSelfAssessment.RATING_GOOD,
            questionCount = 3,
            correctCount = 2,
            sessionId = "session-1",
            targetCount = 4,
            difficulty = Difficulty.CHALLENGE,
            nowMs = now + 1_000,
        )
        assertNotNull(result)
        val after = result!!.item
        assertEquals(id, after.id)
        assertNull(after.snoozeUntil)
        assertEquals(ReviewTime.iso(now + 1_000), after.updatedAt)
        assertEquals(1, after.history.size)
        val entry = after.history.single()
        assertEquals(ReviewTime.iso(now + 1_000), entry.at)
        assertEquals(ReviewSelfAssessment.RATING_GOOD, entry.rating)
        assertEquals(3, entry.questionCount)
        assertEquals(2, entry.correctCount)
        assertEquals("session-1", entry.sessionId)
        assertEquals(today, entry.dueBefore)
        assertEquals(after.dueDay, entry.dueAfter)
        assertEquals(after.dueDay, result.nextDueDay)
        assertEquals(setOf(1, 2, 3, 4), result.preview.keys)
        // history.dueAfter / fsrs.dueDay 与 FSRS preview 一致；preview 为评分前卡的四档（与桌面 rateReviewItem 语义一致）
        assertEquals(Fsrs.preview(before.fsrs, now + 1_000)[ReviewSelfAssessment.RATING_GOOD]!!.dueDay, after.dueDay)
        assertEquals(after.dueDay, result.preview[ReviewSelfAssessment.RATING_GOOD]!!.dueDay)
        assertEquals(Fsrs.preview(before.fsrs, now + 1_000), result.preview)
        assertEquals(Fsrs.localMidnight(after.dueDay), after.fsrs.due)
        assertTrue(after.dueDay > today)
        assertEquals(2, after.fsrs.state)
        assertEquals(1, after.fsrs.reps)
        // 会话映射完成
        val mapping = store.currentState().sessions["session-1"]!!
        assertEquals(id, mapping.itemId)
        assertEquals(4, mapping.targetCount)
        assertEquals(Difficulty.CHALLENGE, mapping.difficulty)
        assertEquals(ReviewTime.iso(now + 1_000), mapping.completedAt)
        assertTrue(store.isSessionRated("session-1", after))

        // 同一会话重复评分被拒绝（不改 FSRS/历史）
        assertNull(store.rate(id, 1, 3, 2, "session-1", nowMs = now + 5_000))
        assertEquals(after, store.currentState().items[id])

        // 同一条目以后可用新会话再次评分
        val again = store.rate(id, ReviewSelfAssessment.RATING_EASY, 2, 2, "session-2", nowMs = now + 10_000)
        assertNotNull(again)
        assertEquals(2, again!!.item.history.size)
        assertEquals("session-1", again.item.history[0].sessionId)
        assertEquals("session-2", again.item.history[1].sessionId)
    }

    @Test
    fun `invalid rating and unknown item are rejected`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        assertNull(store.rate(id, 0, 1, 0, "s", nowMs = now))
        assertNull(store.rate(id, 5, 1, 0, "s", nowMs = now))
        assertNull(store.rate("missing", 3, 1, 0, "s", nowMs = now))
        assertTrue(store.currentState().items[id]!!.history.isEmpty())
    }

    @Test
    fun `history keeps the newest fifty entries`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        var t = now
        for (i in 1..55) {
            t += 60_000
            assertNotNull(store.rate(id, 3, 1, 1, "session-$i", nowMs = t))
        }
        val history = store.currentState().items[id]!!.history
        assertEquals(50, history.size)
        assertEquals("session-6", history.first().sessionId)
        assertEquals("session-55", history.last().sessionId)
    }

    // -----------------------------------------------------------------------
    // 同步应用 / 清空 / 持久化
    // -----------------------------------------------------------------------

    @Test
    fun `apply remote item stores payload as is and remote tombstone removes and suppresses`() {
        val store = newStore()
        val remote = desktopItem(
            id = "desktop:graph:n_x",
            dueDay = "2027-01-03",
            updatedAtMs = 1_800_000_000_000L,
            title = "桌面知识点",
            content = "桌面内容",
        )
        assertTrue(store.applyRemoteItem(remote))
        assertEquals(remote, store.currentState().items[remote.id])
        // 不改写 updatedAt / dueDay 等字段
        assertEquals(ReviewTime.iso(1_800_000_000_000L), store.currentState().items[remote.id]!!.updatedAt)

        assertTrue(store.applyRemoteTombstone(remote.id))
        assertNull(store.currentState().items[remote.id])
        assertTrue(remote.id in store.currentState().suppressedIds)
        // 幂等
        assertTrue(store.applyRemoteTombstone(remote.id))
        assertEquals(1, store.currentState().suppressedIds.count { it == remote.id })
    }

    @Test
    fun `apply remote settings sets savedAt and normalizes`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        store.saveSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = false)), now)
        val remote = ReviewSettings(
            quiz = QuizPrefs(probeCount = 5, checkCount = 2),
            review = ReviewPrefs(autoEnroll = true, reminderEnabled = true, reminderTime = "07:30", dailyNewLimit = 30),
            overrides = mapOf("desktop:graph:g1" to Override(questionCount = 4, difficulty = Difficulty.CHALLENGE)),
        )
        assertTrue(store.applyRemoteSettings(remote, 4_000L))
        val state = store.currentState()
        assertEquals(remote.normalized(), state.settings)
        assertEquals(4_000L, state.settingsSavedAt)
        // 远端 autoEnroll 关→开：重置初始化标记（下一次 reconcile 重新按 stock 处理）
        assertFalse(state.reconcileInitialized)
    }

    @Test
    fun `clear all resets state and removes files`() {
        val store = newStore()
        store.reconcileWithSources(notes(3), now)
        store.saveSettings(ReviewSettings(), now)
        val stateFile = File(tempFolder.root, "state.json")
        assertTrue(stateFile.isFile)
        assertTrue(store.clearAll())
        val state = store.currentState()
        assertTrue(state.items.isEmpty())
        assertTrue(state.suppressedIds.isEmpty())
        assertEquals(0L, state.settingsSavedAt)
        // 清空后空状态视为“初始化已完成”：之后新学到的知识点走 new（次日），不被当成存量 stock
        assertTrue(state.reconcileInitialized)
        assertFalse(stateFile.isFile)
        assertFalse(File(tempFolder.root, "state.json.bak").isFile)
    }

    @Test
    fun `state persists across instances and corrupt main recovers from backup`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1"), note("n2")), now)
        // 第二次写入会保留上一版为 .bak
        store.saveSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "08:15")), now + 1_000)

        val reopened = newStore(tempFolder.root)
        val loaded = reopened.load()
        assertEquals(2, loaded.items.size)
        assertEquals("08:15", loaded.settings.review.reminderTime)
        assertEquals(now + 1_000, loaded.settingsSavedAt)

        // 损坏主文件 → 回退 .bak（上一版：settings 尚未保存）
        File(tempFolder.root, "state.json").writeText("{not-json")
        val recovered = newStore(tempFolder.root).load()
        assertEquals(2, recovered.items.size)
        assertEquals(0L, recovered.settingsSavedAt)
        // 恢复后主文件重新可读
        assertEquals(2, newStore(tempFolder.root).load().items.size)
    }

    @Test
    fun `corrupt main and backup set recovery marker and block auto enroll until consumed`() {
        val store = newStore()
        store.reconcileWithSources(notes(2), now)
        // 第二次写盘 → .bak 存在
        store.saveSettings(ReviewSettings(), now + 1_000)
        File(tempFolder.root, "state.json").writeText("{broken")
        File(tempFolder.root, "state.json.bak").writeText("{also-broken")

        val reopened = newStore()
        val loaded = reopened.load()
        // 不是“全部删除”：空状态 + 损坏恢复标记；清空/恢复语义下视为已初始化
        assertTrue(loaded.items.isEmpty())
        assertTrue(loaded.reconcileInitialized)
        assertTrue(reopened.hasRecoveryPending())
        val marker = File(tempFolder.root, "state.recovery")
        assertTrue(marker.isFile)

        // 恢复待处理：reconcile 不自动新建条目（避免新 updatedAt 覆盖远端 FSRS）
        val blocked = reopened.reconcileWithSources(notes(2), now + 2_000)
        assertFalse(blocked.changed)
        assertTrue(reopened.currentState().items.isEmpty())

        // 手动加入仍可用
        val manual = reopened.addManual(note("n1"), now + 3_000)
        assertNotNull(manual)
        assertTrue(marker.isFile)

        // 同步层消费标记后：reconcile 可为剩余来源按 new 排期补建
        assertTrue(reopened.consumeRecoveryPending())
        assertFalse(reopened.hasRecoveryPending())
        assertFalse(marker.isFile)
        reopened.reconcileWithSources(notes(2), now + 4_000)
        val items = reopened.currentState().items
        assertEquals(2, items.size)
        assertEquals(setOf(tomorrow), items.values.map { it.dueDay }.toSet())
    }

    @Test
    fun `corrupt recovery marker survives restart and clearAll removes it`() {
        val store = newStore()
        store.reconcileWithSources(notes(1), now)
        File(tempFolder.root, "state.json").writeText("{broken") // 首次写后无 .bak
        val restarted = newStore()
        assertTrue(restarted.hasRecoveryPending())
        assertTrue(File(tempFolder.root, "state.recovery").isFile)
        // 即使主文件后来被写成有效空状态（如 reconcile 提交），边车标记仍保留直到同步层消费
        restarted.saveSettings(ReviewSettings(), now + 1_000)
        assertTrue(newStore().hasRecoveryPending())
        // 显式清空本地数据（换号/清空）清除标记
        assertTrue(restarted.clearAll())
        assertFalse(newStore().hasRecoveryPending())
        assertFalse(File(tempFolder.root, "state.recovery").isFile)
    }

    @Test
    fun `absent state files are not treated as corruption`() {
        val dir = File(tempFolder.root, "brand-new")
        val store = newStore(dir)
        val loaded = store.load()
        assertTrue(loaded.items.isEmpty())
        assertFalse("全新安装不是损坏", store.hasRecoveryPending())
        assertFalse(loaded.reconcileInitialized)
        assertFalse(File(dir, "state.recovery").isFile)
    }

    @Test
    fun `shared store returns the same instance per directory`() {
        val dir = File(tempFolder.root, "shared")
        val a = ReviewStore.shared(dir)
        val b = ReviewStore.shared(dir)
        assertTrue(a === b)
        a.reconcileWithSources(listOf(note("n1")), now)
        assertEquals(1, b.currentState().items.size)
    }

    @Test
    fun `updatedAt is monotonically increasing even for same millisecond mutations`() {
        val store = newStore()
        store.reconcileWithSources(listOf(note("n1")), now)
        val id = itemId("n1")
        val t0 = store.currentState().items[id]!!.updatedAt
        store.snooze(id, 10, now)
        val t1 = store.currentState().items[id]!!.updatedAt
        store.setSuspended(id, true, now)
        val t2 = store.currentState().items[id]!!.updatedAt
        assertTrue(ReviewTime.parseMs(t1)!! > ReviewTime.parseMs(t0)!!)
        assertTrue(ReviewTime.parseMs(t2)!! > ReviewTime.parseMs(t1)!!)
    }

    // -----------------------------------------------------------------------
    // 测试数据
    // -----------------------------------------------------------------------

    private fun desktopItem(
        id: String,
        dueDay: String,
        updatedAtMs: Long,
        title: String = "桌面条目",
        content: String = "桌面内容",
        suspended: Boolean = false,
    ): ReviewItem = ReviewItem(
        schemaVersion = 1,
        id = id,
        origin = ReviewLimits.ORIGIN_DESKTOP,
        sourceId = id.substringAfterLast(':'),
        title = title,
        content = content,
        createdAt = ReviewTime.iso(updatedAtMs),
        updatedAt = ReviewTime.iso(updatedAtMs),
        fsrs = Fsrs.createCard(dueDay, updatedAtMs),
        suspended = suspended,
        history = emptyList(),
    )
}
