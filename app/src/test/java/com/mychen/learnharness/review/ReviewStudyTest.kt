package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 出题配置解析（SPEC §1.1 优先级：本次 → 单点 override → 全局）。 */
class ReviewStudyTest {

    private fun note(id: String, title: String = "要点$id") = NotePoint(
        id = id,
        sessionId = "s1",
        sessionTitle = "会话一",
        title = title,
        content = "内容$id",
        createdAt = 1,
        updatedAt = 1,
    )

    private val settings = ReviewSettings(
        quiz = QuizPrefs(
            difficulty = Difficulty.STANDARD,
            probeCount = 4,
            checkCount = 2,
            perPointCount = 3,
            practiceCount = 6,
        ),
        overrides = mapOf(
            "android:note:n1" to Override(questionCount = 5, difficulty = Difficulty.CHALLENGE),
            "android:note:n2" to Override(questionCount = 1, difficulty = null),
        ),
    )

    private fun item(id: String = "android:note:n1") = ReviewItem(
        id = id,
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = id.removePrefix("android:note:"),
        title = "要点一",
        content = "内容一",
        createdAt = ReviewTime.iso(1_000),
        updatedAt = ReviewTime.iso(1_000),
        fsrs = Fsrs.createCard("2027-01-03", 1_000),
    )

    // -----------------------------------------------------------------------
    // 学习
    // -----------------------------------------------------------------------

    @Test
    fun `learning uses global defaults when no overrides`() {
        val study = ReviewStudy.resolveLearning(settings)
        assertEquals(ReviewLimits.KIND_LEARN, study.kind)
        assertEquals(Difficulty.STANDARD, study.difficulty)
        assertEquals(4, study.probeCount)
        assertEquals(2, study.checkCount)
        assertEquals(0, study.practiceCount)
        assertTrue(study.points.isEmpty())
        assertNull(study.review)
        assertEquals(4, ReviewStudy.targetCount(study))
        assertEquals(4, ReviewStudy.probeTarget(study))
    }

    @Test
    fun `learning session overrides beat global and invalid values fall back to global`() {
        val study = ReviewStudy.resolveLearning(
            settings,
            StudyOverrides(difficulty = Difficulty.BASIC, probeCount = 6, checkCount = 3, perPointCount = 9, practiceCount = 9),
        )
        assertEquals(Difficulty.BASIC, study.difficulty)
        assertEquals(6, study.probeCount)
        assertEquals(3, study.checkCount)

        val invalid = ReviewStudy.resolveLearning(
            settings,
            StudyOverrides(difficulty = null, probeCount = 99, checkCount = 0, perPointCount = 0, practiceCount = 0),
        )
        assertEquals(4, invalid.probeCount)
        assertEquals(2, invalid.checkCount)

        val defaults = ReviewStudy.resolveLearning(ReviewSettings())
        assertEquals(Difficulty.ADAPTIVE, defaults.difficulty)
        assertEquals(3, defaults.probeCount)
        assertEquals(1, defaults.checkCount)
    }

    // -----------------------------------------------------------------------
    // 练习
    // -----------------------------------------------------------------------

    @Test
    fun `practice with selected notes applies per point override and global difficulty`() {
        val study = ReviewStudy.resolvePractice(settings, listOf(note("n1"), note("n2"), note("n3")))
        assertEquals(ReviewLimits.KIND_PRACTICE, study.kind)
        assertEquals(Difficulty.STANDARD, study.difficulty)
        assertEquals(3, study.points.size)
        // n1: override count 5 + difficulty challenge
        assertEquals(StudyPoint("android:note:n1", "要点n1", 5, Difficulty.CHALLENGE), study.points[0])
        // n2: override count 1，difficulty 未覆盖 → 全局 standard
        assertEquals(StudyPoint("android:note:n2", "要点n2", 1, Difficulty.STANDARD), study.points[1])
        // n3: 无 override → 全局 3 / standard
        assertEquals(StudyPoint("android:note:n3", "要点n3", 3, Difficulty.STANDARD), study.points[2])
        assertEquals(5 + 1 + 3, study.practiceCount)
        assertEquals(9, ReviewStudy.targetCount(study))
        assertNull(study.review)
    }

    @Test
    fun `practice session uniform overrides beat point override and global`() {
        val study = ReviewStudy.resolvePractice(
            settings,
            listOf(note("n1"), note("n2")),
            StudyOverrides(perPointCount = 7, difficulty = Difficulty.BASIC),
        )
        assertEquals(StudyPoint("android:note:n1", "要点n1", 7, Difficulty.BASIC), study.points[0])
        assertEquals(StudyPoint("android:note:n2", "要点n2", 7, Difficulty.BASIC), study.points[1])
        assertEquals(14, ReviewStudy.targetCount(study))
        assertEquals(Difficulty.BASIC, study.difficulty)

        // 本次只覆盖难度：题量仍取各点 override/全局
        val diffOnly = ReviewStudy.resolvePractice(
            settings,
            listOf(note("n1"), note("n2")),
            StudyOverrides(difficulty = Difficulty.CHALLENGE, perPointCount = 99),
        )
        assertEquals(5, diffOnly.points[0].count)
        assertEquals(1, diffOnly.points[1].count)
        assertEquals(Difficulty.CHALLENGE, diffOnly.points[0].difficulty)
        assertEquals(Difficulty.CHALLENGE, diffOnly.points[1].difficulty)
    }

    @Test
    fun `free practice uses practiceCount and difficulty overrides with fallbacks`() {
        val study = ReviewStudy.resolvePractice(settings, emptyList())
        assertEquals(ReviewLimits.KIND_PRACTICE, study.kind)
        assertEquals(Difficulty.STANDARD, study.difficulty)
        assertEquals(6, study.practiceCount)
        assertTrue(study.points.isEmpty())
        assertEquals(6, ReviewStudy.targetCount(study))

        val overridden = ReviewStudy.resolvePractice(
            settings,
            emptyList(),
            StudyOverrides(practiceCount = 12, difficulty = Difficulty.CHALLENGE),
        )
        assertEquals(12, overridden.practiceCount)
        assertEquals(Difficulty.CHALLENGE, overridden.difficulty)
        assertEquals(12, ReviewStudy.targetCount(overridden))

        val invalid = ReviewStudy.resolvePractice(settings, emptyList(), StudyOverrides(practiceCount = 21))
        assertEquals(6, invalid.practiceCount)
        // 每点题量覆盖对自由练习无效
        val perPointIgnored = ReviewStudy.resolvePractice(settings, emptyList(), StudyOverrides(perPointCount = 9))
        assertEquals(6, perPointIgnored.practiceCount)
    }

    // -----------------------------------------------------------------------
    // 复习
    // -----------------------------------------------------------------------

    @Test
    fun `review resolves count and difficulty from override then point then global`() {
        val study = ReviewStudy.resolveReview(settings, item("android:note:n1"))
        assertEquals(ReviewLimits.KIND_REVIEW, study.kind)
        assertEquals(Difficulty.CHALLENGE, study.difficulty)
        assertEquals(5, study.practiceCount)
        assertEquals(5, study.points.single().count)
        assertEquals("android:note:n1", study.points.single().id)
        assertEquals("要点一", study.points.single().title)
        assertEquals(StudyReviewRef("android:note:n1", 5), study.review)
        assertEquals(5, ReviewStudy.targetCount(study))

        // 本次覆盖优先
        val overridden = ReviewStudy.resolveReview(
            settings,
            item("android:note:n1"),
            StudyOverrides(perPointCount = 2, difficulty = Difficulty.BASIC),
        )
        assertEquals(2, overridden.practiceCount)
        assertEquals(Difficulty.BASIC, overridden.difficulty)
        assertEquals(2, overridden.points.single().count)
        assertEquals(StudyReviewRef("android:note:n1", 2), overridden.review)

        // 无 override 的桌面知识点 → 全局
        val desktop = ReviewStudy.resolveReview(ReviewSettings(), item("desktop:graph:n_1"))
        assertEquals(Difficulty.ADAPTIVE, desktop.difficulty)
        assertEquals(2, desktop.practiceCount)
        assertEquals(2, ReviewStudy.targetCount(desktop))
        assertEquals("要点一", desktop.points.single().title)

        // 非法本次值回退全局/单点
        val invalid = ReviewStudy.resolveReview(
            settings,
            item("android:note:n1"),
            StudyOverrides(perPointCount = 0, practiceCount = 99),
        )
        assertEquals(5, invalid.practiceCount)
        assertEquals(Difficulty.CHALLENGE, invalid.difficulty)
    }

    @Test
    fun `targetCount handles review points fallback and learn probe`() {
        val reviewFallback = StudyConfig(
            kind = ReviewLimits.KIND_REVIEW,
            practiceCount = 4,
            points = listOf(StudyPoint("android:note:n1", "要点", 4, Difficulty.STANDARD)),
        )
        assertEquals(4, ReviewStudy.targetCount(reviewFallback))
        val reviewRef = StudyConfig(
            kind = ReviewLimits.KIND_REVIEW,
            practiceCount = 0,
            points = emptyList(),
            review = StudyReviewRef("android:note:n1", 3),
        )
        assertEquals(3, ReviewStudy.targetCount(reviewRef))
        val practiceNoPoints = StudyConfig(kind = ReviewLimits.KIND_PRACTICE, practiceCount = 8)
        assertEquals(8, ReviewStudy.targetCount(practiceNoPoints))
        val practicePoints = StudyConfig(
            kind = ReviewLimits.KIND_PRACTICE,
            practiceCount = 99,
            points = listOf(
                StudyPoint("a", "A", 2, Difficulty.BASIC),
                StudyPoint("b", "B", 3, Difficulty.CHALLENGE),
            ),
        )
        assertEquals(5, ReviewStudy.targetCount(practicePoints))
        assertNotNull(practicePoints.points[1])
    }
}
