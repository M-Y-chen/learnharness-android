package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint

/**
 * 新会话的出题配置解析（SPEC §1.1 优先级 + §5.1，纯函数）：
 *  - 学习：难度 = 本次.difficulty ?? 全局.difficulty；摸底 = 本次.probeCount ?? 全局.probeCount；
 *    检查 = 本次.checkCount ?? 全局.checkCount。
 *  - 练习（选了知识点）：每点 count = 本次统一 perPointCount ?? 该点 override.questionCount ?? 全局.perPointCount；
 *    difficulty = 本次统一 difficulty ?? 该点 override.difficulty ?? 全局.difficulty。
 *  - 练习（未选知识点）：total = 本次.practiceCount ?? 全局.practiceCount；difficulty 同上。
 *  - 复习：count = 本次 perPointCount ?? 该点 override.questionCount ?? 全局.perPointCount；
 *    difficulty = 本次 difficulty ?? 该点 override.difficulty ?? 全局.difficulty。
 * 本次 overrides 的非法/越界值视为未提供（回退全局）；会话创建后冻结进 [StudyConfig]。
 */
object ReviewStudy {

    fun resolveLearning(settings: ReviewSettings, overrides: StudyOverrides? = null): StudyConfig {
        val s = settings.normalized()
        val o = overrides
        return StudyConfig(
            schemaVersion = ReviewLimits.SCHEMA_VERSION,
            kind = ReviewLimits.KIND_LEARN,
            difficulty = o?.difficulty ?: s.quiz.difficulty,
            probeCount = o?.probeCount?.takeIf { it in ReviewLimits.PROBE_COUNT } ?: s.quiz.probeCount,
            checkCount = o?.checkCount?.takeIf { it in ReviewLimits.CHECK_COUNT } ?: s.quiz.checkCount,
            practiceCount = 0,
            points = emptyList(),
            review = null,
        )
    }

    /**
     * @param selectedNotes 教材/练习选择的要点（按传入顺序；调用方已去重、截断）。
     */
    fun resolvePractice(
        settings: ReviewSettings,
        selectedNotes: List<NotePoint>,
        overrides: StudyOverrides? = null,
    ): StudyConfig {
        val s = settings.normalized()
        val o = overrides
        val selected = selectedNotes.distinctBy { it.id }
        val uniformDifficulty = o?.difficulty
        if (selected.isEmpty()) {
            return StudyConfig(
                schemaVersion = ReviewLimits.SCHEMA_VERSION,
                kind = ReviewLimits.KIND_PRACTICE,
                difficulty = uniformDifficulty ?: s.quiz.difficulty,
                practiceCount = o?.practiceCount?.takeIf { it in ReviewLimits.PRACTICE_COUNT } ?: s.quiz.practiceCount,
                points = emptyList(),
                review = null,
            )
        }
        val points = selected.map { note ->
            val itemId = ReviewSources.itemIdFor(note.id)
            val pointOverride = s.overrides[itemId]
            val count = o?.perPointCount?.takeIf { it in ReviewLimits.PER_POINT_COUNT }
                ?: pointOverride?.questionCount
                ?: s.quiz.perPointCount
            val difficulty = uniformDifficulty
                ?: pointOverride?.difficulty
                ?: s.quiz.difficulty
            StudyPoint(
                id = itemId,
                title = note.title.trim().ifEmpty { "未命名知识点" },
                count = count,
                difficulty = difficulty,
            )
        }
        return StudyConfig(
            schemaVersion = ReviewLimits.SCHEMA_VERSION,
            kind = ReviewLimits.KIND_PRACTICE,
            difficulty = uniformDifficulty ?: s.quiz.difficulty,
            practiceCount = points.sumOf { it.count },
            points = points,
            review = null,
        )
    }

    fun resolveReview(
        settings: ReviewSettings,
        item: ReviewItem,
        overrides: StudyOverrides? = null,
    ): StudyConfig {
        val s = settings.normalized()
        val o = overrides
        val pointOverride = s.overrides[item.id]
        val count = o?.perPointCount?.takeIf { it in ReviewLimits.PER_POINT_COUNT }
            ?: pointOverride?.questionCount
            ?: s.quiz.perPointCount
        val difficulty = o?.difficulty
            ?: pointOverride?.difficulty
            ?: s.quiz.difficulty
        return StudyConfig(
            schemaVersion = ReviewLimits.SCHEMA_VERSION,
            kind = ReviewLimits.KIND_REVIEW,
            difficulty = difficulty,
            probeCount = 0,
            checkCount = 0,
            practiceCount = count,
            points = listOf(
                StudyPoint(
                    id = item.id,
                    title = item.title.trim().ifEmpty { "未命名知识点" },
                    count = count,
                    difficulty = difficulty,
                ),
            ),
            review = StudyReviewRef(itemId = item.id, targetCount = count),
        )
    }

    /** 本轮练习/复习的目标题量（points 之和；无 points 时用 practiceCount；复习用 targetCount）。 */
    fun targetCount(study: StudyConfig): Int = when (study.kind) {
        ReviewLimits.KIND_REVIEW -> study.review?.targetCount
            ?: study.points.firstOrNull()?.count
            ?: study.practiceCount

        ReviewLimits.KIND_PRACTICE -> if (study.points.isNotEmpty()) {
            study.points.sumOf { it.count }
        } else {
            study.practiceCount
        }

        else -> study.probeCount
    }

    /** 摸底阶段目标题量（学习模式）。 */
    fun probeTarget(study: StudyConfig): Int = if (study.isLearn) study.probeCount else 0
}
