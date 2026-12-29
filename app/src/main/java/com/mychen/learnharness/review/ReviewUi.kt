package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import java.time.ZoneId

/** 一个 Android 知识要点来源（`sources` 为全部当前 notes；未入队也可手动加入）。 */
data class ReviewSource(
    /** note.id。 */
    val id: String,
    val title: String,
    val content: String = "",
    val sessionTitle: String? = null,
    /** 对应的 review itemId：android:note:<note.id>。 */
    val itemId: String = ReviewSources.itemIdFor(id),
    /** 已入队（item 存在）。 */
    val enrolled: Boolean = false,
    /** 已被手动移除（suppressed；自动收录不会再加，需手动加入）。 */
    val suppressed: Boolean = false,
)

/**
 * 复习 UI 状态（`MainViewModel.review`）。纯数据；today/到期数量在每次状态变化或 refresh 时计算。
 * 日历纯逻辑见本类 helper（UI 也可直接按 items 自行分组；today 跨午夜由 UI 时钟自行刷新）。
 */
data class ReviewUiState(
    val loaded: Boolean = false,
    /** 全量条目（含暂停），按 dueDay/title 排序。 */
    val items: List<ReviewItem> = emptyList(),
    val settings: ReviewSettings = ReviewSettings(),
    /** 本地 settingsSavedAt（0 = 未显式保存，不推送）。 */
    val savedAt: Long = 0L,
    /** 全部当前知识要点来源（含未入队/已 suppressed）。 */
    val sources: List<ReviewSource> = emptyList(),
    /** 本地日期 YYYY-MM-DD。 */
    val today: String = "",
    /** 今日待复习数量（未暂停且 dueDay <= today，含逾期）。 */
    val dueCount: Int = 0,
    /** 逾期数量（未暂停且 dueDay < today）。 */
    val overdueCount: Int = 0,
    /** 下次每日提醒时间（epoch ms；提醒关闭时 null）。 */
    val nextReminderAt: Long? = null,
) {
    fun findItem(itemId: String): ReviewItem? = items.firstOrNull { it.id == itemId }

    /** 指定日期“计划到期”的条目（未暂停且 dueDay == date；不含其他日期的逾期）。 */
    fun plannedItemsOn(date: String): List<ReviewItem> =
        items.filter { !it.suspended && it.dueDay == date }

    /** 今日待复习列表：未暂停且 dueDay <= today（含逾期）。 */
    fun todayItems(): List<ReviewItem> =
        items.filter { !it.suspended && it.dueDay.isNotEmpty() && it.dueDay <= today }
            .sortedWith(compareBy({ it.dueDay }, { it.title }, { it.id }))

    /** 逾期条目（未暂停且 dueDay < today）。 */
    fun overdueItems(): List<ReviewItem> =
        items.filter { it.isOverdue(today) }.sortedWith(compareBy({ it.dueDay }, { it.title }, { it.id }))

    /** 某天完成的知识点数（history[].at 的本地日期归组，按 item 去重）。 */
    fun completedCountOn(date: String, zone: ZoneId = ZoneId.systemDefault()): Int =
        items.count { item ->
            item.history.any { entry -> ReviewTime.localDayOfIso(entry.at, zone) == date }
        }

    /** 未入队来源（含已 suppressed；UI 可区分“加入”按钮文案）。 */
    val unenrolledSources: List<ReviewSource> get() = sources.filter { !it.enrolled }

    /** 已暂停条目。 */
    val suspendedItems: List<ReviewItem> get() = items.filter { it.suspended }
}

/** 复习会话条所需信息（由 `MainViewModel.reviewSessionInfo(sessionId)` 提供）。 */
data class ReviewSessionInfo(
    val sessionId: String,
    val itemId: String,
    val itemTitle: String,
    val targetCount: Int,
    val difficulty: Difficulty,
    val answeredCount: Int,
    /** 可判定答对数（history.correctCount 口径）。 */
    val correctCount: Int,
    val unknownCount: Int,
    /** 自评建议（1..4；未答题时为 null）。 */
    val suggestedRating: Int?,
    /** 该会话是否已评分（同一会话不可重复评分）。 */
    val completed: Boolean,
    /** 已评分后的下次到期日；未评分 null。 */
    val nextDueDay: String?,
)

/** `rateReview` 的返回值：更新后的条目 + 四档预览 + 实际下次到期日。 */
data class ReviewRatingOutcome(
    val item: ReviewItem,
    val preview: Map<Int, FsrsCard>,
    val nextDueDay: String,
)

/** 由 ReviewState + notes 构建 [ReviewUiState]（纯函数，可单测）。 */
object ReviewUiStates {
    fun build(
        state: ReviewState,
        notes: List<NotePoint>,
        nowMs: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): ReviewUiState {
        val today = ReviewTime.localDay(nowMs, zone)
        val items = state.items.values
            .sortedWith(compareBy({ it.dueDay }, { it.title }, { it.id }))
        val sources = notes.map { note ->
            val itemId = ReviewSources.itemIdFor(note.id)
            ReviewSource(
                id = note.id,
                title = note.title,
                content = note.content,
                sessionTitle = note.sessionTitle,
                itemId = itemId,
                enrolled = state.items.containsKey(itemId),
                suppressed = itemId in state.suppressedIds,
            )
        }
        val dueItems = items.filter { it.isDue(today) }
        val overdueItems = items.filter { it.isOverdue(today) }
        val nextReminder = if (state.settings.review.reminderEnabled) {
            runCatching {
                ReviewReminderPlan.nextDailyTriggerMs(state.settings.review.reminderTime, nowMs, zone)
            }.getOrNull()
        } else {
            null
        }
        return ReviewUiState(
            loaded = true,
            items = items,
            settings = state.settings,
            savedAt = state.settingsSavedAt,
            sources = sources,
            today = today,
            dueCount = dueItems.size,
            overdueCount = overdueItems.size,
            nextReminderAt = nextReminder,
        )
    }

    /** 构建复习会话条信息；item 不存在返回 null。 */
    fun sessionInfo(
        session: Session,
        item: ReviewItem?,
        completed: Boolean,
    ): ReviewSessionInfo? {
        val itemId = session.reviewItemId ?: return null
        val resolved = item ?: return null
        val study = session.study
        val stats = ReviewSelfAssessment.stats(session)
        val targetCount = study?.let { ReviewStudy.targetCount(it) }?.takeIf { it > 0 }
            ?: study?.review?.targetCount
            ?: study?.points?.firstOrNull()?.count
            ?: 0
        return ReviewSessionInfo(
            sessionId = session.id,
            itemId = itemId,
            itemTitle = resolved.title,
            targetCount = targetCount,
            difficulty = study?.difficulty ?: Difficulty.DEFAULT,
            answeredCount = stats.answered,
            correctCount = stats.knownCorrect,
            unknownCount = stats.unknown,
            suggestedRating = stats.suggestedRating,
            completed = completed,
            nextDueDay = if (completed) resolved.dueDay else null,
        )
    }

    /** 自评预览：item 当前 FSRS 卡的四档下次到期日（key 1..4）。 */
    fun preview(item: ReviewItem, nowMs: Long): Map<Int, String> =
        runCatching {
            Fsrs.preview(item.fsrs, nowMs).mapValues { (_, card) ->
                card.dueDay ?: ReviewTime.localDay(card.due)
            }
        }.getOrDefault(emptyMap())
}
