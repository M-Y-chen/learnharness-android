package com.mychen.learnharness.domain.knowledge

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.review.Fsrs
import com.mychen.learnharness.review.FsrsCard
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewSource
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewTime
import com.mychen.learnharness.review.ReviewUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 知识云图纯数据层单测（[KnowledgeMapBuilder]）。
 *
 * 覆盖：空输入、未入队 note、首评轻松(4)→已掌握（稳定度≈8.3）、首评记得(3)→学习中（稳定度≈2.3）、
 * 记得+稳定度>=7→已掌握、最近一次忘记→降级学习中、稳定度阈值与评级边界、桌面来源条目、
 * note↔item 去重、notes/items 内部重复、按会话/origin 聚类、簇内与簇间稳定排序、输入顺序无关、
 * 计数与 inReview 区分「已入队未复习」/「尚未入队」。
 */
class KnowledgeMapBuilderTest {

    private val day0 = ReviewTime.atLocalTime("2027-01-01", 9, 0)
    private val day2 = ReviewTime.atLocalTime("2027-01-03", 9, 0)

    // -----------------------------------------------------------------------
    // 测试数据工厂
    // -----------------------------------------------------------------------

    private fun note(
        id: String,
        title: String = "要点-$id",
        content: String = "正文-$id",
        sessionId: String = "s1",
        sessionTitle: String = "会话一",
        createdAt: Long = 0L,
        updatedAt: Long = 0L,
    ): NotePoint = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = day0,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun item(
        id: String,
        fsrs: FsrsCard = Fsrs.createCard("2027-01-01", day0),
        history: List<ReviewHistoryEntry> = emptyList(),
        origin: String = ReviewLimits.ORIGIN_ANDROID,
        title: String = "条目-$id",
        content: String = "条目正文-$id",
        sourceId: String = id,
        sourceSessionId: String? = null,
        sourceTitle: String? = null,
        suspended: Boolean = false,
    ): ReviewItem = ReviewItem(
        id = id,
        origin = origin,
        sourceId = sourceId,
        sourceSessionId = sourceSessionId,
        sourceTitle = sourceTitle,
        title = title,
        content = content,
        createdAt = ReviewTime.iso(day0),
        updatedAt = ReviewTime.iso(day0),
        fsrs = fsrs,
        suspended = suspended,
        history = history,
    )

    private fun entry(rating: Int, at: Long = day0): ReviewHistoryEntry = ReviewHistoryEntry(
        at = ReviewTime.iso(at),
        rating = rating,
        questionCount = 2,
        correctCount = 1,
    )

    /** 用真实 FSRS 按 `rating to at` 依次评级；返回最终卡与逐次自评历史（旧→新）。 */
    private fun rated(vararg steps: Pair<Int, Long>): Pair<FsrsCard, List<ReviewHistoryEntry>> {
        var card = Fsrs.createCard("2027-01-01", day0)
        val history = ArrayList<ReviewHistoryEntry>()
        for ((rating, at) in steps) {
            card = Fsrs.rate(card, rating, at)
            history.add(entry(rating, at))
        }
        return card to history
    }

    private fun noteItemId(noteId: String): String = ReviewSources.itemIdFor(noteId)

    // -----------------------------------------------------------------------
    // 空输入与来源派生数据
    // -----------------------------------------------------------------------

    @Test
    fun `empty input returns empty snapshot`() {
        val map = KnowledgeMapBuilder.build(emptyList(), ReviewUiState())

        assertTrue(map.isEmpty)
        assertTrue(map.clusters.isEmpty())
        assertTrue(map.nodes.isEmpty())
        assertEquals(0, map.totalCount)
        assertEquals(0, map.clusterCount)
        assertEquals(0, map.masteredCount)
        assertEquals(0, map.learningCount)
        assertEquals(0, map.notStartedCount)
        assertEquals(
            mapOf(
                KnowledgeMastery.MASTERED to 0,
                KnowledgeMastery.LEARNING to 0,
                KnowledgeMastery.NOT_STARTED to 0,
            ),
            map.counts,
        )
        // 空输入返回默认实例（与 KnowledgeMapData() 等值）。
        assertEquals(KnowledgeMapData(), map)
    }

    @Test
    fun `review sources are derived data and do not create nodes on their own`() {
        // sources 由 notes 派生；未入队 note 必须通过 notes 参数传入，sources 不参与节点生成。
        val review = ReviewUiState(
            sources = listOf(
                ReviewSource(id = "n1", title = "未入队要点", content = "正文", sessionTitle = "会话一", enrolled = false),
            ),
        )
        val map = KnowledgeMapBuilder.build(emptyList(), review)

        assertTrue(map.isEmpty)
        assertEquals(0, map.clusterCount)
        assertEquals(0, map.totalCount)
    }

    // -----------------------------------------------------------------------
    // notes 未入队 / 已入队未复习
    // -----------------------------------------------------------------------

    @Test
    fun `unenrolled note becomes a not started node in its session cluster`() {
        val n = note("n1", title = "光合作用", content = "叶绿体把光能转为化学能", sessionId = "s-bio", sessionTitle = "生物入门")

        val map = KnowledgeMapBuilder.build(listOf(n), ReviewUiState())

        val cluster = map.clusters.single()
        assertEquals("session:s-bio", cluster.id)
        assertEquals("生物入门", cluster.title)
        val node = cluster.nodes.single()
        assertEquals("android:note:n1", node.id)
        assertEquals("android:note:n1", node.reviewItemId)
        assertEquals("n1", node.noteId)
        assertEquals("光合作用", node.title)
        assertEquals("叶绿体把光能转为化学能", node.content)
        assertEquals(KnowledgeMastery.NOT_STARTED, node.mastery)
        assertEquals("未开始", node.mastery.label)
        assertEquals("安卓端知识", node.sourceLabel)
        assertEquals("session:s-bio", node.clusterId)
        assertEquals("生物入门", node.clusterTitle)
        // 尚未入队：没有真实复习条目，也没有任何复习字段。
        assertFalse(node.inReview)
        assertEquals(0.0, node.stability, 0.0)
        assertEquals(0, node.reps)
        assertNull(node.dueDay)
        assertNull(node.lastRating)
        assertFalse(map.isEmpty)
        assertEquals(1, map.totalCount)
        assertEquals(1, map.clusterCount)
        assertEquals(1, map.notStartedCount)
        assertEquals(0, map.masteredCount)
        assertEquals(0, map.learningCount)
    }

    @Test
    fun `inReview distinguishes an enrolled but unreviewed item from an unenrolled note`() {
        val enrolledNote = note("n-enrolled", title = "已入队未复习", sessionId = "s1", sessionTitle = "会话一")
        val unenrolledNote = note("n-unenrolled", title = "尚未入队", sessionId = "s1", sessionTitle = "会话一")
        val enrolledItem = item(
            noteItemId("n-enrolled"),
            fsrs = Fsrs.createCard("2027-01-05", day0), // 已入队、尚未自评：reps=0，history 为空
        )

        val map = KnowledgeMapBuilder.build(
            listOf(enrolledNote, unenrolledNote),
            ReviewUiState(items = listOf(enrolledItem)),
        )

        val enrolledNode = map.nodes.single { it.noteId == "n-enrolled" }
        val unenrolledNode = map.nodes.single { it.noteId == "n-unenrolled" }
        // 两者都还没复习（未开始），但只有已入队节点的 inReview=true、带到期日。
        assertEquals(KnowledgeMastery.NOT_STARTED, enrolledNode.mastery)
        assertEquals(KnowledgeMastery.NOT_STARTED, unenrolledNode.mastery)
        assertTrue(enrolledNode.inReview)
        assertFalse(unenrolledNode.inReview)
        assertEquals("2027-01-05", enrolledNode.dueDay)
        assertEquals(0, enrolledNode.reps)
        assertNull(enrolledNode.lastRating)
        assertNull(unenrolledNode.dueDay)
        assertEquals(0.0, unenrolledNode.stability, 0.0)
        // 同一会话簇，未开始节点按标题：尚未入队（尚 5C1A）< 已入队未复习（已 5DF2）。
        assertEquals(listOf("session:s1"), map.clusters.map { it.id })
        assertEquals(listOf("尚未入队", "已入队未复习"), map.clusters.single().nodes.map { it.title })
        assertEquals(2, map.notStartedCount)
    }

    // -----------------------------------------------------------------------
    // 掌握度：真实 FSRS 首评/后续复习
    // -----------------------------------------------------------------------

    @Test
    fun `first rating easy gives stability about 8_3 and is mastered`() {
        val (card, history) = rated(4 to day0)
        // 首评「轻松」4：初始稳定度 = FSRS 权重 W[3] = 8.2956，约 8.3。
        assertEquals(8.2956, card.stability, 1e-9)
        assertEquals(1, card.reps)

        val n = note("n-easy", title = "牛顿第一定律")
        val enrolled = item(
            noteItemId("n-easy"),
            fsrs = card,
            history = history,
            title = "条目标题（不应覆盖）",
            content = "条目正文（不应覆盖）",
        )

        val map = KnowledgeMapBuilder.build(listOf(n), ReviewUiState(items = listOf(enrolled)))

        val node = map.nodes.single()
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        assertEquals("已掌握", node.mastery.label)
        assertEquals(8.2956, node.stability, 1e-9)
        assertEquals(8.3, node.stability, 0.01) // 约 8.3
        assertEquals(1, node.reps)
        assertEquals(4, node.lastRating)
        assertEquals("2027-01-09", node.dueDay) // 轻松首评 → 8 天后到期
        assertEquals(card.dueDay, node.dueDay)
        // note 的标题/正文优先；掌握度/复习字段来自条目。
        assertEquals("牛顿第一定律", node.title)
        assertEquals("正文-n-easy", node.content)
        assertEquals("n-easy", node.noteId)
        assertTrue(node.inReview)
        assertEquals(1, map.masteredCount)
        assertEquals(0, map.learningCount)
        assertEquals(0, map.notStartedCount)
        assertEquals(1, map.clusters.single().nodes.size)
    }

    @Test
    fun `first rating good gives stability about 2_3 and stays learning`() {
        val (card, history) = rated(3 to day0)
        // 首评「记得」3：初始稳定度 = FSRS 权重 W[2] = 2.3065，约 2.3，未达 7.0。
        assertEquals(2.3065, card.stability, 1e-9)
        assertEquals(1, card.reps)

        val n = note("n-good")
        val enrolled = item(noteItemId("n-good"), fsrs = card, history = history)

        val map = KnowledgeMapBuilder.build(listOf(n), ReviewUiState(items = listOf(enrolled)))

        val node = map.nodes.single()
        assertEquals(KnowledgeMastery.LEARNING, node.mastery)
        assertEquals("学习中", node.mastery.label)
        assertEquals(2.3065, node.stability, 1e-9)
        assertEquals(2.3, node.stability, 0.01) // 约 2.3
        assertEquals(1, node.reps)
        assertEquals(3, node.lastRating)
        assertEquals("2027-01-03", node.dueDay) // 记得首评 → 2 天后到期
        assertTrue(node.inReview)
        assertEquals(0, map.masteredCount)
        assertEquals(1, map.learningCount)
        assertEquals(0, map.notStartedCount)
    }

    @Test
    fun `good rating with stability at or above 7 is mastered`() {
        // 首评「记得」→ 2.3065（学习中）；两天后再评「记得」→ 稳定度抬到 7 以上（已掌握）。
        val (card, history) = rated(3 to day0, 3 to day2)

        assertEquals(listOf(3, 3), history.map { it.rating })
        assertTrue("第二次自评后稳定度应 >= 7.0，实际 ${card.stability}", card.stability >= 7.0)
        assertEquals(2, card.reps)

        val n = note("n-good2")
        val enrolled = item(noteItemId("n-good2"), fsrs = card, history = history)

        val map = KnowledgeMapBuilder.build(listOf(n), ReviewUiState(items = listOf(enrolled)))

        val node = map.nodes.single()
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        assertEquals(3, node.lastRating)
        assertEquals(2, node.reps)
        assertEquals(card.stability, node.stability, 0.0)
        assertEquals(card.dueDay, node.dueDay)
        assertEquals(1, map.masteredCount)
        assertEquals(0, map.learningCount)
    }

    @Test
    fun `mastered requires both a pass rating as the latest rating and stability at least 7`() {
        fun nodeOf(rating: Int, stability: Double, reps: Int = 1): KnowledgeNode {
            val card = FsrsCard(
                due = Fsrs.localMidnight("2027-01-10"),
                stability = stability,
                difficulty = 5.0,
                reps = reps,
                state = if (reps > 0) 2 else 0,
                dueDay = "2027-01-10",
            )
            val reviewItem = item(
                id = "desktop:graph:case-$rating-$stability-$reps",
                fsrs = card,
                history = listOf(entry(rating)),
                origin = ReviewLimits.ORIGIN_DESKTOP,
            )
            return KnowledgeMapBuilder.build(emptyList(), ReviewUiState(items = listOf(reviewItem))).nodes.single()
        }

        // 记得(3) + 稳定度恰好 7.0 → 已掌握（阈值含等号）。
        assertEquals(KnowledgeMastery.MASTERED, nodeOf(3, 7.0).mastery)
        // 轻松(4) + 稳定度 7.0 → 已掌握。
        assertEquals(KnowledgeMastery.MASTERED, nodeOf(4, 7.0).mastery)
        // 稳定度略低于 7.0 → 即使最近一次是记得/轻松也只是学习中。
        assertEquals(KnowledgeMastery.LEARNING, nodeOf(3, 6.9999).mastery)
        assertEquals(KnowledgeMastery.LEARNING, nodeOf(4, 6.9999).mastery)
        // 稳定度 >= 7 但最近一次是困难(2) / 忘记(1) → 学习中。
        assertEquals(KnowledgeMastery.LEARNING, nodeOf(2, 8.2956).mastery)
        assertEquals(KnowledgeMastery.LEARNING, nodeOf(1, 8.2956).mastery)
        // 同一规则也可直接通过 masteryOf 验证。
        val highStabilityForgot = item(
            "desktop:graph:forgot",
            fsrs = FsrsCard(stability = 8.2956, reps = 2, state = 2, dueDay = "2027-01-10"),
            history = listOf(entry(4), entry(1, day2)),
            origin = ReviewLimits.ORIGIN_DESKTOP,
        )
        assertEquals(KnowledgeMastery.LEARNING, KnowledgeMapBuilder.masteryOf(highStabilityForgot))
    }

    @Test
    fun `most recent forget downgrades a mastered item to learning`() {
        // 首评「轻松」→ 已掌握（稳定度 8.2956）。
        val (easyCard, easyHistory) = rated(4 to day0)
        val beforeForget = item(
            noteItemId("n-forgot"),
            fsrs = easyCard,
            history = easyHistory,
            title = "条目标题",
            content = "条目正文",
        )
        assertEquals(KnowledgeMastery.MASTERED, KnowledgeMapBuilder.masteryOf(beforeForget))

        // 两天后自评「忘记」1 → 降级为学习中。
        val forgottenCard = Fsrs.rate(easyCard, 1, day2)
        val forgottenItem = beforeForget.copy(
            fsrs = forgottenCard,
            history = easyHistory + entry(1, day2),
        )
        assertTrue("忘记后稳定度应回落到 7.0 以下，实际 ${forgottenCard.stability}", forgottenCard.stability < 7.0)

        val map = KnowledgeMapBuilder.build(listOf(note("n-forgot")), ReviewUiState(items = listOf(forgottenItem)))

        val node = map.nodes.single()
        assertEquals(KnowledgeMastery.LEARNING, node.mastery)
        assertEquals(1, node.lastRating)
        assertEquals(2, node.reps)
        assertEquals(forgottenCard.stability, node.stability, 0.0)
        assertEquals(forgottenCard.dueDay, node.dueDay)
        assertEquals(0, map.masteredCount)
        assertEquals(1, map.learningCount)
        assertEquals(0, map.notStartedCount)
    }

    @Test
    fun `a recent forget stays learning even when stability is still high`() {
        // 手工构造：稳定度仍 >= 7.0，但最近一次自评是忘记(1) → 不得算已掌握。
        val card = FsrsCard(
            due = Fsrs.localMidnight("2027-01-10"),
            stability = 8.2956,
            difficulty = 5.0,
            reps = 2,
            state = 2,
            dueDay = "2027-01-10",
        )
        val forgotten = item(
            id = "desktop:graph:g1",
            fsrs = card,
            history = listOf(entry(4, day0), entry(1, day2)),
            origin = ReviewLimits.ORIGIN_DESKTOP,
            title = "高稳定度但刚忘记",
        )

        val node = KnowledgeMapBuilder.build(emptyList(), ReviewUiState(items = listOf(forgotten))).nodes.single()
        assertTrue(node.stability >= KnowledgeMapBuilder.MASTERED_STABILITY)
        assertEquals(1, node.lastRating)
        assertEquals(KnowledgeMastery.LEARNING, node.mastery)

        // 对照：相同稳定度、最近一次为「记得」3 → 已掌握。
        val recalled = forgotten.copy(history = listOf(entry(4, day0), entry(3, day2)))
        assertEquals(KnowledgeMastery.MASTERED, KnowledgeMapBuilder.masteryOf(recalled))
    }

    @Test
    fun `mastery helpers handle null unstarted reps-only and history-only items`() {
        // 枚举标签。
        assertEquals("已掌握", KnowledgeMastery.MASTERED.label)
        assertEquals("学习中", KnowledgeMastery.LEARNING.label)
        assertEquals("未开始", KnowledgeMastery.NOT_STARTED.label)

        // null：没有条目。
        assertEquals(KnowledgeMastery.NOT_STARTED, KnowledgeMapBuilder.masteryOf(null))
        assertNull(KnowledgeMapBuilder.lastRatingOf(null))

        // 入队但从未复习：reps=0 且 history 为空 → 未开始。
        val fresh = item("desktop:graph:fresh", origin = ReviewLimits.ORIGIN_DESKTOP)
        assertEquals(KnowledgeMastery.NOT_STARTED, KnowledgeMapBuilder.masteryOf(fresh))
        assertNull(KnowledgeMapBuilder.lastRatingOf(fresh))

        // reps>0 但没有自评历史：lastRating 为空 → 不满足已掌握条件 → 学习中。
        val (easyCard, _) = rated(4 to day0)
        assertTrue(easyCard.stability >= KnowledgeMapBuilder.MASTERED_STABILITY)
        val repsOnly = item("desktop:graph:reps-only", origin = ReviewLimits.ORIGIN_DESKTOP, fsrs = easyCard, history = emptyList())
        assertEquals(1, repsOnly.fsrs.reps)
        assertEquals(KnowledgeMastery.LEARNING, KnowledgeMapBuilder.masteryOf(repsOnly))
        assertNull(KnowledgeMapBuilder.lastRatingOf(repsOnly))

        // reps==0 但历史非空：规则 4 的「history 非空」分支 → 学习中。
        val zeroReps = Fsrs.createCard("2027-01-01", day0).copy(stability = 2.3065)
        val historyOnly = item(
            "desktop:graph:history-only",
            origin = ReviewLimits.ORIGIN_DESKTOP,
            fsrs = zeroReps,
            history = listOf(entry(3, day0)),
        )
        assertEquals(0, historyOnly.fsrs.reps)
        assertEquals(KnowledgeMastery.LEARNING, KnowledgeMapBuilder.masteryOf(historyOnly))

        // 暂停（suspended）不改变掌握度判断，条目照常参与云图。
        val suspended = item(
            "desktop:graph:suspended",
            origin = ReviewLimits.ORIGIN_DESKTOP,
            fsrs = easyCard,
            history = listOf(entry(4, day0)),
            suspended = true,
        )
        assertEquals(KnowledgeMastery.MASTERED, KnowledgeMapBuilder.masteryOf(suspended))
        val map = KnowledgeMapBuilder.build(emptyList(), ReviewUiState(items = listOf(suspended)))
        assertEquals(1, map.totalCount)
        assertEquals(1, map.masteredCount)
        assertTrue(map.nodes.single().inReview)
    }

    // -----------------------------------------------------------------------
    // 去重：note 与 review item
    // -----------------------------------------------------------------------

    @Test
    fun `enrolled note is not duplicated and uses note text with item mastery`() {
        val (card, history) = rated(4 to day0)
        val n = note("n1", title = "笔记标题", content = "笔记正文", sessionId = "s1", sessionTitle = "会话一")
        val enrolled = item(
            noteItemId("n1"),
            fsrs = card,
            history = history,
            title = "条目标题（不应覆盖）",
            content = "条目正文（不应覆盖）",
        )

        val map = KnowledgeMapBuilder.build(listOf(n), ReviewUiState(items = listOf(enrolled)))

        // 同一 itemId 只生成一个节点：note 节点优先，不出现第二个「条目节点」。
        assertEquals(1, map.totalCount)
        assertEquals(1, map.clusters.single().nodes.size)
        val node = map.nodes.single()
        assertEquals("android:note:n1", node.id)
        assertEquals("android:note:n1", node.reviewItemId)
        assertEquals("n1", node.noteId)
        assertTrue(node.inReview)
        // 标题/正文取 note；掌握度与复习字段取条目。
        assertEquals("笔记标题", node.title)
        assertEquals("笔记正文", node.content)
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        assertEquals(card.stability, node.stability, 0.0)
        assertEquals(1, node.reps)
        assertEquals(4, node.lastRating)
        assertEquals(card.dueDay, node.dueDay)
        assertEquals("session:s1", node.clusterId)
        assertEquals("安卓端知识", node.sourceLabel)
        assertEquals(1, map.masteredCount)
    }

    @Test
    fun `duplicate note ids and duplicate item ids are collapsed with first occurrence winning`() {
        val firstNote = note("dup", title = "第一次标题", sessionId = "s1")
        val secondNote = note("dup", title = "第二次标题", sessionId = "s2", sessionTitle = "会话二")
        val firstItem = item(
            "desktop:graph:g1",
            origin = ReviewLimits.ORIGIN_DESKTOP,
            title = "第一次条目",
            fsrs = Fsrs.createCard("2027-01-02", day0),
        )
        val secondItem = firstItem.copy(
            title = "第二次条目",
            fsrs = Fsrs.createCard("2027-01-03", day0),
            content = "第二次内容",
        )

        val map = KnowledgeMapBuilder.build(
            listOf(firstNote, secondNote),
            ReviewUiState(items = listOf(firstItem, secondItem)),
        )

        assertEquals(2, map.totalCount)
        val noteNode = map.nodes.single { it.noteId == "dup" }
        assertEquals("第一次标题", noteNode.title)
        assertEquals("session:s1", noteNode.clusterId) // 先出现的 note 完全优先
        val itemNode = map.nodes.single { it.id == "desktop:graph:g1" }
        assertEquals("第一次条目", itemNode.title)
        assertEquals("条目正文-desktop:graph:g1", itemNode.content)
        assertEquals("2027-01-02", itemNode.dueDay)
    }

    // -----------------------------------------------------------------------
    // 桌面来源 / 其他来源 / 聚类兜底
    // -----------------------------------------------------------------------

    @Test
    fun `desktop items not covered by notes become nodes and cluster by source session or origin`() {
        val (card, history) = rated(4 to day0)
        val inSession = item(
            id = "desktop:graph:g-session",
            fsrs = card,
            history = history,
            origin = ReviewLimits.ORIGIN_DESKTOP,
            title = "桌面会话知识",
            content = "来自桌面会话的正文",
            sourceId = "g-session",
            sourceSessionId = "desk-s1",
            sourceTitle = "桌面会话一",
        )
        val bare = item(
            id = "desktop:graph:g-bare",
            fsrs = Fsrs.createCard("2027-01-05", day0),
            origin = ReviewLimits.ORIGIN_DESKTOP,
            title = "桌面独立知识",
            content = "没有来源会话",
            sourceId = "g-bare",
        )

        val map = KnowledgeMapBuilder.build(emptyList(), ReviewUiState(items = listOf(bare, inSession)))

        assertEquals(2, map.clusterCount)
        // 有 sourceSessionId：按桌面的来源会话聚类。
        val sessionCluster = map.clusters.single { it.id == "session:desk-s1" }
        assertEquals("桌面会话一", sessionCluster.title)
        val sessionNode = sessionCluster.nodes.single()
        assertEquals("desktop:graph:g-session", sessionNode.id)
        assertEquals("desktop:graph:g-session", sessionNode.reviewItemId)
        assertNull(sessionNode.noteId)
        assertTrue(sessionNode.inReview) // 非 note 的 review item 恒为 true
        assertEquals("桌面会话知识", sessionNode.title)
        assertEquals("来自桌面会话的正文", sessionNode.content)
        assertEquals("桌面端知识", sessionNode.sourceLabel)
        assertEquals("session:desk-s1", sessionNode.clusterId)
        assertEquals("桌面会话一", sessionNode.clusterTitle)
        assertEquals(KnowledgeMastery.MASTERED, sessionNode.mastery)
        assertEquals(4, sessionNode.lastRating)
        assertEquals(card.stability, sessionNode.stability, 0.0)
        // 没有 sourceSessionId：按 origin 兜底到「桌面端知识」。
        val originCluster = map.clusters.single { it.id == "origin:desktop" }
        assertEquals("桌面端知识", originCluster.title)
        val bareNode = originCluster.nodes.single()
        assertEquals("desktop:graph:g-bare", bareNode.id)
        assertNull(bareNode.noteId)
        assertTrue(bareNode.inReview)
        assertEquals("桌面独立知识", bareNode.title)
        assertEquals("没有来源会话", bareNode.content)
        assertEquals("桌面端知识", bareNode.sourceLabel)
        assertEquals("origin:desktop", bareNode.clusterId)
        assertEquals("桌面端知识", bareNode.clusterTitle)
        // 已入队但尚未复习的桌面条目：未开始，但有到期日。
        assertEquals(KnowledgeMastery.NOT_STARTED, bareNode.mastery)
        assertEquals("2027-01-05", bareNode.dueDay)
        assertEquals(0, bareNode.reps)
        assertNull(bareNode.lastRating)
        // 聚类排序：桌面会话一（桌面会…）< 桌面端知识（桌面端…）。
        assertEquals(listOf("session:desk-s1", "origin:desktop"), map.clusters.map { it.id })
        assertEquals(map.clusters.flatMap { it.nodes }.map { it.id }, map.nodes.map { it.id })
        assertEquals(1, map.masteredCount)
        assertEquals(1, map.notStartedCount)
    }

    @Test
    fun `desktop item with the same source session id joins the note session cluster`() {
        val (card, history) = rated(4 to day0)
        val n = note("n1", title = "安卓笔记", sessionId = "s-shared", sessionTitle = "共享会话")
        val desktop = item(
            id = "desktop:graph:g1",
            fsrs = card,
            history = history,
            origin = ReviewLimits.ORIGIN_DESKTOP,
            title = "桌面条目",
            content = "桌面正文",
            sourceId = "g1",
            sourceSessionId = "s-shared",
            sourceTitle = "共享会话",
        )

        val map = KnowledgeMapBuilder.build(listOf(n), ReviewUiState(items = listOf(desktop)))

        val cluster = map.clusters.single()
        assertEquals("session:s-shared", cluster.id)
        assertEquals("共享会话", cluster.title)
        assertEquals(2, cluster.nodes.size)
        // 簇内顺序：已掌握（桌面条目）→ 未开始（安卓笔记）。
        assertEquals(listOf("桌面条目", "安卓笔记"), cluster.nodes.map { it.title })
        assertEquals(
            listOf(KnowledgeMastery.MASTERED, KnowledgeMastery.NOT_STARTED),
            cluster.nodes.map { it.mastery },
        )
        val desktopNode = cluster.nodes.first()
        assertNull(desktopNode.noteId)
        assertTrue(desktopNode.inReview)
        assertEquals("桌面端知识", desktopNode.sourceLabel)
        val noteNode = cluster.nodes.last()
        assertEquals("n1", noteNode.noteId)
        assertFalse(noteNode.inReview)
        assertEquals("安卓端知识", noteNode.sourceLabel)
        assertEquals("安卓笔记", noteNode.title) // note 节点标题不被条目覆盖
        assertEquals("正文-n1", noteNode.content)
        assertEquals("session:s-shared", noteNode.clusterId)
    }

    @Test
    fun `items without session or desktop origin fall back to other knowledge`() {
        val leftoverAndroid = item(
            id = "android:note:ghost",
            origin = ReviewLimits.ORIGIN_ANDROID,
            title = "遗留安卓条目",
            content = "note 已不存在",
            sourceId = "ghost",
            fsrs = Fsrs.createCard("2027-01-02", day0),
        )
        val webItem = item(
            id = "web:item:1",
            origin = "web",
            title = "网页条目",
            content = "未知来源",
            sourceId = "w1",
            fsrs = Fsrs.createCard("2027-01-03", day0),
        )

        val map = KnowledgeMapBuilder.build(emptyList(), ReviewUiState(items = listOf(leftoverAndroid, webItem)))

        val cluster = map.clusters.single()
        assertEquals("origin:other", cluster.id)
        assertEquals("其他知识", cluster.title)
        // 非 desktop 的 origin 一律兜底到「其他知识」；未开始节点按标题：网页条目（网）< 遗留安卓条目（遗）。
        assertEquals(listOf("网页条目", "遗留安卓条目"), cluster.nodes.map { it.title })
        assertTrue(cluster.nodes.all { it.mastery == KnowledgeMastery.NOT_STARTED })
        assertTrue(cluster.nodes.all { it.inReview })
        assertTrue(cluster.nodes.all { it.noteId == null })
        assertTrue(cluster.nodes.all { it.sourceLabel == "其他知识" })
        assertTrue(cluster.nodes.all { it.clusterId == "origin:other" })
        assertTrue(cluster.nodes.all { it.clusterTitle == "其他知识" })
        assertEquals(2, map.notStartedCount)
    }

    @Test
    fun `session cluster title falls back to untitled when the source title is blank`() {
        // note 的 sessionTitle 为空白 → 「未命名会话」。
        val noteMap = KnowledgeMapBuilder.build(
            listOf(note("n1", sessionId = "s1", sessionTitle = "   ", title = "要点")),
            ReviewUiState(),
        )
        val noteCluster = noteMap.clusters.single()
        assertEquals("session:s1", noteCluster.id)
        assertEquals("未命名会话", noteCluster.title)
        assertEquals("未命名会话", noteCluster.nodes.single().clusterTitle)

        // 条目有 sourceSessionId 但 sourceTitle 为空/仅空白 → 同样回退。
        val itemMap = KnowledgeMapBuilder.build(
            emptyList(),
            ReviewUiState(
                items = listOf(
                    item(
                        "desktop:graph:g1",
                        origin = ReviewLimits.ORIGIN_DESKTOP,
                        sourceId = "g1",
                        sourceSessionId = "s2",
                        sourceTitle = "  ",
                        title = "桌面条目",
                    ),
                ),
            ),
        )
        val itemCluster = itemMap.clusters.single()
        assertEquals("session:s2", itemCluster.id)
        assertEquals("未命名会话", itemCluster.title)
        assertEquals("未命名会话", itemCluster.nodes.single().clusterTitle)
        assertEquals("桌面端知识", itemCluster.nodes.single().sourceLabel)
    }

    // -----------------------------------------------------------------------
    // 聚类与排序
    // -----------------------------------------------------------------------

    @Test
    fun `clusters group notes by session id and sort by title then id`() {
        val notes = listOf(
            note("n-s1", sessionId = "s1", sessionTitle = "会话一", title = "要点-s1"),
            note("n-s2", sessionId = "s2", sessionTitle = "会话二", title = "要点-s2"),
            note("n-s3", sessionId = "s3", sessionTitle = "会话一", title = "要点-s3"), // 同名不同会话 → 两个簇
            note("n-blank", sessionId = "", sessionTitle = "无会话", title = "无会话要点"), // 无稳定会话 id → 其他知识
        )
        val items = listOf(
            item(
                "desktop:graph:g1",
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "g1",
                sourceSessionId = "s4",
                sourceTitle = "桌面会话",
                title = "桌面会话要点",
            ),
            item(
                "desktop:graph:g2",
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "g2",
                title = "桌面独立要点",
            ),
            item("web:item:1", origin = "web", sourceId = "w1", title = "网页要点"),
        )

        val map = KnowledgeMapBuilder.build(notes, ReviewUiState(items = items))

        // 聚类按标题 Unicode 升序；同名聚类按 id 升序；origin 兜底簇参与同一排序。
        assertEquals(
            listOf(
                "session:s1", // 会话一
                "session:s3", // 会话一（同名，按 id 排后）
                "session:s2", // 会话二
                "origin:other", // 其他知识（空白会话 note + 网页条目）
                "session:s4", // 桌面会话
                "origin:desktop", // 桌面端知识
            ),
            map.clusters.map { it.id },
        )
        assertEquals(
            listOf("会话一", "会话一", "会话二", "其他知识", "桌面会话", "桌面端知识"),
            map.clusters.map { it.title },
        )
        assertEquals(listOf(1, 1, 1, 2, 1, 1), map.clusters.map { it.nodes.size })
        assertEquals(7, map.totalCount)
        assertEquals(6, map.clusterCount)
        // 每个节点的 clusterId / clusterTitle 都与所在聚类一致。
        for (cluster in map.clusters) {
            for (node in cluster.nodes) {
                assertEquals(cluster.id, node.clusterId)
                assertEquals(cluster.title, node.clusterTitle)
            }
        }
        // 平铺 nodes 与 clusters 展平顺序一致（同一顺序、同一对象）。
        assertEquals(map.clusters.flatMap { it.nodes }, map.nodes)
        // 来源标签（与 clusterTitle 不同，是渠道徽标）。
        assertEquals("安卓端知识", map.nodes.single { it.id == "android:note:n-s1" }.sourceLabel)
        assertEquals("安卓端知识", map.nodes.single { it.id == "android:note:n-blank" }.sourceLabel)
        assertEquals("桌面端知识", map.nodes.single { it.id == "desktop:graph:g1" }.sourceLabel)
        assertEquals("桌面端知识", map.nodes.single { it.id == "desktop:graph:g2" }.sourceLabel)
        assertEquals("其他知识", map.nodes.single { it.id == "web:item:1" }.sourceLabel)
        // 空白 sessionId 的 note 并入「其他知识」，与网页条目同簇；都未开始，按标题：无(65E0) < 网(7F51)。
        val other = map.clusters.single { it.id == "origin:other" }
        assertEquals(listOf("无会话要点", "网页要点"), other.nodes.map { it.title })
        assertTrue(other.nodes.all { it.mastery == KnowledgeMastery.NOT_STARTED })
        assertTrue(other.nodes.single { it.id == "android:note:n-blank" }.inReview.not())
        assertTrue(other.nodes.single { it.id == "web:item:1" }.inReview)
        // 桌面独立条目（无 sourceSessionId）落 origin:desktop；桌面会话条目落 session:s4。
        assertEquals(listOf("桌面独立要点"), map.clusters.single { it.id == "origin:desktop" }.nodes.map { it.title })
        assertEquals(listOf("桌面会话要点"), map.clusters.single { it.id == "session:s4" }.nodes.map { it.title })
    }

    @Test
    fun `nodes within a cluster sort mastered first then by title and id`() {
        val (easyCard, easyHistory) = rated(4 to day0)
        val (goodCard, goodHistory) = rated(3 to day0)

        val notes = listOf(
            note("n-a", title = "B-未开始", sessionId = "s1", sessionTitle = "会话一"),
            note("n-b", title = "A-已掌握", sessionId = "s1", sessionTitle = "会话一"),
            note("n-c", title = "C-学习中", sessionId = "s1", sessionTitle = "会话一"),
            note("n-d", title = "A-学习中", sessionId = "s1", sessionTitle = "会话一"),
            note("n-e", title = "A-未开始", sessionId = "s1", sessionTitle = "会话一"),
            note("n-t1", title = "并列已掌握", sessionId = "s1", sessionTitle = "会话一"),
            note("n-t2", title = "并列已掌握", sessionId = "s1", sessionTitle = "会话一"),
        )
        val items = listOf(
            item(noteItemId("n-b"), fsrs = easyCard, history = easyHistory),
            item(noteItemId("n-c"), fsrs = goodCard, history = goodHistory),
            item(noteItemId("n-d"), fsrs = goodCard, history = goodHistory),
            // 故意先放 n-t2：同题同档仍按 id 升序（n-t1 在 n-t2 前），与输入顺序无关。
            item(noteItemId("n-t2"), fsrs = easyCard, history = easyHistory),
            item(noteItemId("n-t1"), fsrs = easyCard, history = easyHistory),
        )

        val cluster = KnowledgeMapBuilder.build(notes, ReviewUiState(items = items)).clusters.single()

        assertEquals("session:s1", cluster.id)
        assertEquals(
            listOf(
                "A-已掌握", "并列已掌握", "并列已掌握", // 已掌握：标题升序；同题按 id 升序
                "A-学习中", "C-学习中", // 学习中：标题升序
                "A-未开始", "B-未开始", // 未开始：标题升序
            ),
            cluster.nodes.map { it.title },
        )
        assertEquals(
            listOf(
                KnowledgeMastery.MASTERED,
                KnowledgeMastery.MASTERED,
                KnowledgeMastery.MASTERED,
                KnowledgeMastery.LEARNING,
                KnowledgeMastery.LEARNING,
                KnowledgeMastery.NOT_STARTED,
                KnowledgeMastery.NOT_STARTED,
            ),
            cluster.nodes.map { it.mastery },
        )
        val tied = cluster.nodes.filter { it.title == "并列已掌握" }
        assertEquals(listOf("android:note:n-t1", "android:note:n-t2"), tied.map { it.id })
    }

    @Test
    fun `build is independent of notes and items input order and picks the latest session title`() {
        val notes = listOf(
            note("n-old", sessionId = "s1", sessionTitle = "旧会话名", title = "要点-旧", updatedAt = day0),
            note("n-new", sessionId = "s1", sessionTitle = "新会话名", title = "要点-新", updatedAt = day0 + 60_000),
            note("n-s2", sessionId = "s2", sessionTitle = "会话二", title = "要点-s2"),
            note("n-blank", sessionId = "", sessionTitle = "无会话", title = "无会话要点"),
            note("n-titled", sessionId = "s3", sessionTitle = "会话三", title = "要点-s3"),
        )
        val (card, history) = rated(4 to day0)
        val items = listOf(
            item(
                "desktop:graph:g1",
                origin = ReviewLimits.ORIGIN_DESKTOP,
                sourceId = "g1",
                sourceSessionId = "s1",
                sourceTitle = "条目里的旧名",
                title = "桌面条目",
                fsrs = card,
                history = history,
            ),
            item("desktop:graph:g2", origin = ReviewLimits.ORIGIN_DESKTOP, sourceId = "g2", title = "桌面独立"),
            // 与 note n-titled 同 itemId：应被 note 覆盖而不重复。
            item(noteItemId("n-titled"), fsrs = card, history = history, title = "覆盖条目标题", content = "覆盖条目正文"),
            item("custom:item:1", origin = "custom", sourceId = "c1", title = "其他条目"),
        )

        val forward = KnowledgeMapBuilder.build(notes, ReviewUiState(items = items))
        val reversed = KnowledgeMapBuilder.build(notes.reversed(), ReviewUiState(items = items.reversed()))

        // 完全相同的快照（节点、聚类、顺序均一致）。
        assertEquals(forward, reversed)
        assertEquals(forward.clusters, reversed.clusters)
        assertEquals(forward.nodes, reversed.nodes)
        // 会话 s1 的标题取最近更新的 note 快照，不被条目的 sourceTitle 覆盖。
        assertEquals("新会话名", forward.clusters.single { it.id == "session:s1" }.title)
        // 同时包含两条 note 与一个桌面条目。
        assertEquals(3, forward.clusters.single { it.id == "session:s1" }.nodes.size)
        // note 覆盖同名 itemId 的条目：不重复，标题/正文取 note，掌握度取条目。
        val covered = forward.nodes.single { it.id == "android:note:n-titled" }
        assertEquals("要点-s3", covered.title)
        assertEquals("正文-n-titled", covered.content)
        assertEquals(KnowledgeMastery.MASTERED, covered.mastery)
        assertTrue(covered.inReview)
        assertEquals(8, forward.totalCount) // 5 个 note + 3 个未被 note 覆盖的条目
        assertEquals(5, forward.clusterCount) // s1、s2、s3、origin:other、origin:desktop
    }

    // -----------------------------------------------------------------------
    // 计数
    // -----------------------------------------------------------------------

    @Test
    fun `counts aggregate mastery across clusters`() {
        val (easyCard, easyHistory) = rated(4 to day0)
        val (goodCard, goodHistory) = rated(3 to day0)

        val notes = listOf(
            // 会话一：1 已掌握 + 1 学习中 + 1 未开始（未入队）
            note("n1", title = "要点1", sessionId = "s1", sessionTitle = "会话一"),
            note("n2", title = "要点2", sessionId = "s1", sessionTitle = "会话一"),
            note("n3", title = "要点3", sessionId = "s1", sessionTitle = "会话一"),
            // 会话二：1 已掌握 + 1 学习中 + 1 未开始（已入队未复习）
            note("n4", title = "要点4", sessionId = "s2", sessionTitle = "会话二"),
            note("n5", title = "要点5", sessionId = "s2", sessionTitle = "会话二"),
            note("n6", title = "要点6", sessionId = "s2", sessionTitle = "会话二"),
        )
        val items = listOf(
            item(noteItemId("n1"), fsrs = easyCard, history = easyHistory),
            item(noteItemId("n2"), fsrs = goodCard, history = goodHistory),
            item(noteItemId("n4"), fsrs = easyCard, history = easyHistory),
            item(noteItemId("n5"), fsrs = goodCard, history = goodHistory),
            item(noteItemId("n6"), fsrs = Fsrs.createCard("2027-01-05", day0)),
            // 桌面端独立条目：已入队未复习 → 未开始
            item("desktop:graph:g1", origin = ReviewLimits.ORIGIN_DESKTOP, sourceId = "g1", title = "桌面独立要点"),
        )

        val map = KnowledgeMapBuilder.build(notes, ReviewUiState(items = items))

        assertEquals(7, map.totalCount)
        assertEquals(3, map.clusterCount)
        assertEquals(2, map.masteredCount)
        assertEquals(2, map.learningCount)
        assertEquals(3, map.notStartedCount)
        assertEquals(
            mapOf(
                KnowledgeMastery.MASTERED to 2,
                KnowledgeMastery.LEARNING to 2,
                KnowledgeMastery.NOT_STARTED to 3,
            ),
            map.counts,
        )
        // 计数之和等于节点总数；clusters 内节点总数也相等。
        assertEquals(map.totalCount, map.counts.values.sum())
        assertEquals(map.totalCount, map.clusters.sumOf { it.nodes.size })
        assertEquals(map.nodes.size, map.masteredCount + map.learningCount + map.notStartedCount)
        assertFalse(map.isEmpty)
        // 聚类顺序：会话一、会话二、桌面端知识。
        assertEquals(listOf("session:s1", "session:s2", "origin:desktop"), map.clusters.map { it.id })
        // 会话一内节点顺序：已掌握（要点1）→ 学习中（要点2）→ 未开始（要点3）。
        assertEquals(
            listOf("要点1", "要点2", "要点3"),
            map.clusters.first { it.id == "session:s1" }.nodes.map { it.title },
        )
        assertEquals(
            listOf("要点4", "要点5", "要点6"),
            map.clusters.first { it.id == "session:s2" }.nodes.map { it.title },
        )
    }
}
