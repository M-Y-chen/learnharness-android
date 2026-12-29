package com.mychen.learnharness.ui.screens

import com.mychen.learnharness.review.Fsrs
import com.mychen.learnharness.review.FsrsCard
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewPrefs
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewSource
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Override
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** 复习界面测试的固定日期：2026-12-29（周二）。 */
internal const val TEST_TODAY = "2026-12-29"
internal const val TEST_OVERDUE_DAY = "2026-12-26"
internal const val TEST_TOMORROW = "2026-12-30"

/** 本地时间 → epoch ms（与界面/核心使用同一系统时区）。 */
internal fun testDayMs(
    day: String,
    hour: Int = 12,
    minute: Int = 0,
    second: Int = 0,
    zone: ZoneId = ZoneId.systemDefault(),
): Long = LocalDate.parse(day).atTime(hour, minute, second).atZone(zone).toInstant().toEpochMilli()

/** 本地时间 → ISO 字符串（history[].at / snoozeUntil）。 */
internal fun testIso(
    day: String,
    hour: Int = 12,
    minute: Int = 0,
    second: Int = 0,
    zone: ZoneId = ZoneId.systemDefault(),
): String = Instant.ofEpochMilli(testDayMs(day, hour, minute, second, zone)).toString()

internal fun testCard(
    dueDay: String,
    reps: Int = 1,
    state: Int = 2,
): FsrsCard = FsrsCard(
    due = Fsrs.localMidnight(dueDay),
    stability = 2.3065,
    difficulty = 2.11810397,
    elapsed_days = 0,
    scheduled_days = 2,
    reps = reps,
    lapses = 0,
    learning_steps = 0,
    state = state,
    last_review = null,
    dueDay = dueDay,
)

internal fun testHistory(
    at: String,
    rating: Int = 3,
    sessionId: String? = null,
): ReviewHistoryEntry = ReviewHistoryEntry(
    at = at,
    rating = rating,
    questionCount = 2,
    correctCount = 2,
    sessionId = sessionId,
    dueBefore = TEST_OVERDUE_DAY,
    dueAfter = TEST_TODAY,
)

internal fun testItem(
    id: String,
    title: String,
    dueDay: String = TEST_TODAY,
    sourceTitle: String? = "旧课程",
    content: String = "这是知识点内容",
    suspended: Boolean = false,
    snoozeUntil: String? = null,
    history: List<ReviewHistoryEntry> = emptyList(),
    origin: String = "android",
): ReviewItem = ReviewItem(
    id = id,
    origin = origin,
    sourceId = if (origin == "android") id.removePrefix("android:note:") else id,
    sourceSessionId = "s0",
    sourceTitle = sourceTitle,
    title = title,
    content = content,
    createdAt = "2026-12-20T00:00:00Z",
    updatedAt = "2026-12-20T00:00:00Z",
    fsrs = testCard(dueDay),
    suspended = suspended,
    snoozeUntil = snoozeUntil,
    history = history,
)

/** 测试用设置：全局每知识点 2 题/标准难度；nA 单点覆盖为 5 题/挑战。 */
internal fun testSettings(): ReviewSettings = ReviewSettings(
    quiz = QuizPrefs(
        difficulty = Difficulty.STANDARD,
        probeCount = 3,
        checkCount = 1,
        perPointCount = 2,
        practiceCount = 5,
    ),
    review = ReviewPrefs(
        autoEnroll = true,
        reminderEnabled = true,
        reminderTime = "20:00",
        dailyNewLimit = 20,
    ),
    overrides = mapOf(
        "android:note:nA" to Override(questionCount = 5, difficulty = Difficulty.CHALLENGE),
    ),
)

/**
 * 复习测试的固定数据（today = 2026-12-29）：
 * - nA 贝叶斯公式：今天到期，上次 2026-12-27 复习（记得），单点 5 题/挑战；
 * - nB 条件概率：2026-12-26 到期 → 逾期 3 天；
 * - nC 全概率公式：明天（12-30）到期，今天已复习（轻松）；
 * - nD 暂停的知识点：12-28 到期但已暂停 → 不进今天任务/日历到期/统计；
 * - 来源：nA..nD 已入队；nE 未入队；nF 已移除（suppressed）。
 */
internal fun testReviewState(
    items: List<ReviewItem> = defaultTestItems(),
    settings: ReviewSettings = testSettings(),
    nowMs: Long = testNowMs(),
    nextReminderAt: Long? = testDayMs(TEST_TODAY, 20, 0),
): ReviewUiState = ReviewUiState(
    loaded = true,
    items = items,
    settings = settings,
    sources = listOf(
        ReviewSource(id = "nA", title = "贝叶斯公式", content = "后验 ∝ 似然 × 先验", sessionTitle = "概率课", enrolled = true),
        ReviewSource(id = "nB", title = "条件概率", content = "P(A|B) = P(AB)/P(B)", sessionTitle = "概率课", enrolled = true),
        ReviewSource(id = "nC", title = "全概率公式", content = "全概率展开", sessionTitle = "概率课", enrolled = true),
        ReviewSource(id = "nD", title = "暂停的知识点", content = "暂停内容", sessionTitle = "概率课", enrolled = true),
        ReviewSource(id = "nE", title = "未入队的要点", content = "尚未加入复习队列", sessionTitle = "旧课程", enrolled = false),
        ReviewSource(id = "nF", title = "被移除的要点", content = "手动移除后不再自动收录", sessionTitle = "旧课程", enrolled = false, suppressed = true),
    ),
    today = TEST_TODAY,
    dueCount = items.count { !it.suspended && it.dueDay <= TEST_TODAY },
    overdueCount = items.count { !it.suspended && it.dueDay < TEST_TODAY },
    nextReminderAt = nextReminderAt,
)

/** 固定“当前时刻”：2026-12-29 14:03:05（本地时区）。 */
internal fun testNowMs(): Long = testDayMs(TEST_TODAY, 14, 3, 5)

internal fun defaultTestItems(): List<ReviewItem> = listOf(
    testItem(
        id = "android:note:nA",
        title = "贝叶斯公式",
        dueDay = TEST_TODAY,
        content = "后验 ∝ 似然 × 先验",
        history = listOf(testHistory(testIso("2026-12-27", 9, 30), rating = 3)),
    ),
    testItem(
        id = "android:note:nB",
        title = "条件概率",
        dueDay = TEST_OVERDUE_DAY,
        content = "P(A|B) = P(AB)/P(B)",
    ),
    testItem(
        id = "android:note:nC",
        title = "全概率公式",
        dueDay = TEST_TOMORROW,
        content = "全概率展开",
        history = listOf(testHistory(testIso(TEST_TODAY, 8, 0), rating = 4)),
    ),
    testItem(
        id = "android:note:nD",
        title = "暂停的知识点",
        dueDay = "2026-12-28",
        content = "暂停内容",
        suspended = true,
    ),
)

/**
 * 清空 androidx FileProvider 的静态 PathStrategy 缓存。
 * Robolectric 每个测试方法的 cacheDir 不同，但 FileProvider 的 `sCache` 是静态的；不清空会让后续测试
 * 命中前一个测试的 root 配置而报 “Failed to find configured root”。真机上应用数据目录固定，无需处理。
 */
internal fun resetFileProviderCache() {
    runCatching {
        val field = androidx.core.content.FileProvider::class.java.getDeclaredField("sCache")
        field.isAccessible = true
        (field.get(null) as? MutableMap<*, *>)?.clear()
    }
}
