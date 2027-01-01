package com.mychen.learnharness.domain.seed

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.seed.SeedCatalogStore
import com.mychen.learnharness.domain.knowledge.KnowledgeMastery
import com.mychen.learnharness.review.FsrsCard
import com.mychen.learnharness.review.ReviewHistoryEntry
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 1.9.5 自学记录归类（真实内置种子内容 v3）：
 *  - 真实自学记录「我的自学方法总结」「错题整理的三步法」按本地文本相似度归入「学习与心理」，
 *    并与「元认知与自我检查」连线；
 *  - 学科名把「物理错题：浮力」归入物理，并连到内容 v4 的浮力/阿基米德原理知识点；
 *  - 未匹配要点直接并入种子学科节点列表，不生成「我的星团/自学记录」区域；保留复习掌握度；
 *  - 完全无匹配时回退首个学科、不连线；分词过滤虚词与停用词。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SeedNoteClassifierTest {

    private val app: Context get() = ApplicationProvider.getApplicationContext()
    private val catalog: SeedCatalog by lazy { SeedCatalogStore(app).loadBundled()!! }

    private val juniorClusters: List<SeedCluster> by lazy { catalog.clustersFor("junior", null) }
    private val juniorPoints: List<SeedPoint> by lazy { catalog.pointsForClusters(juniorClusters.map { it.id }) }

    private fun note(id: String, title: String, content: String) = NotePoint(
        id = id,
        sessionId = "s-study",
        sessionTitle = "我的自学记录",
        sessionCreatedAt = 1L,
        title = title,
        content = content,
        createdAt = 1L,
        updatedAt = 1L,
    )

    private fun item(noteId: String, title: String) = ReviewItem(
        id = ReviewSources.itemIdFor(noteId),
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = noteId,
        sourceSessionId = "s-study",
        sourceTitle = "我的自学记录",
        title = title,
        content = "复习正文-$title",
        createdAt = "2026-12-29T00:00:00Z",
        updatedAt = "2026-12-30T00:00:00Z",
        fsrs = FsrsCard(stability = 2.31, reps = 1, dueDay = "2027-01-01"),
        history = listOf(ReviewHistoryEntry(at = "2026-12-30T00:00:00Z", rating = 3)),
    )

    @Test
    fun `real self-study notes join learning psychology and link to metacognition`() {
        val method = SeedNoteClassifier.classify(
            title = "我的自学方法总结",
            content = "我自己的学习方法：先用自己的话复述概念，再隔天做一次提取练习。\n\n错题只记思路卡点，不抄整题。",
            points = juniorPoints,
            clusters = juniorClusters,
            cards = catalog.cards,
        )
        assertNotNull(method)
        assertEquals("junior-learning", method!!.cluster.id)
        assertEquals("学习与心理", method.cluster.title)
        assertEquals("junior-learning-metacognition", method.ranked.first().point.id)
        assertEquals(listOf("junior-learning-metacognition"), method.linkedPointIds)
        assertTrue("匹配分数应明显高于连线阈值", method.ranked.first().score >= SeedNoteClassifier.LINK_THRESHOLD)

        val mistakes = SeedNoteClassifier.classify(
            title = "错题整理的三步法",
            content = "整理错题时先标出卡住的那一步，再写下当时的错误想法，最后用一句话总结下次如何识别同类陷阱。",
            points = juniorPoints,
            clusters = juniorClusters,
            cards = catalog.cards,
        )
        assertNotNull(mistakes)
        assertEquals("junior-learning", mistakes!!.cluster.id)
        assertEquals("junior-learning-metacognition", mistakes.ranked.first().point.id)
        assertEquals(listOf("junior-learning-metacognition"), mistakes.linkedPointIds)
    }

    @Test
    fun `field name confirms physics and links to expanded buoyancy points`() {
        val result = SeedNoteClassifier.classify(
            title = "物理错题：浮力",
            content = "阿基米德原理：浮力等于排开液体的重力。错题原因是没看清物体是否完全浸没。",
            points = juniorPoints,
            clusters = juniorClusters,
            cards = catalog.cards,
        )
        assertNotNull(result)
        assertEquals("junior-physics", result!!.cluster.id)
        assertEquals("物理", result.cluster.title)
        // 内容 v4 体育/物理扩展后有真实的浮力与阿基米德原理细点和锚点：应连到最相近的这两个点。
        assertEquals(
            listOf("jfine-physics-pressure-buoyancy-06", "jext-physics-pressure-buoyancy"),
            result.linkedPointIds,
        )
        assertTrue("连线目标都应属于物理", result.linkedPointIds.all { id ->
            juniorPoints.first { it.id == id }.clusterId == "junior-physics"
        })
        assertTrue(
            "学科名奖励应让结果高于其他学科",
            result.fieldScore > 0.1f,
        )
    }

    @Test
    fun `classification is empty-safe and falls back to the first visible field`() {
        val result = SeedNoteClassifier.classify(
            title = "我的独立主题",
            content = "我的独立内容。",
            points = juniorPoints,
            clusters = juniorClusters,
            cards = catalog.cards,
        )
        assertNotNull(result)
        assertEquals(juniorClusters.first().id, result!!.cluster.id)
        assertEquals(0f, result.fieldScore, 0.0001f)
        assertTrue(result.linkedPointIds.isEmpty())
        assertTrue(result.ranked.all { it.score == 0f })
    }

    @Test
    fun `tokenization drops particles and generic stop words`() {
        val tokens = SeedNoteClassifier.tokenize("我的自学方法：用自己的话复述")
        assertTrue("应保留有辨识度的词", "自学" in tokens && "方法" in tokens && "复述" in tokens)
        assertFalse("虚词二元组应被过滤", "我的" in tokens || "的自" in tokens || "己的" in tokens)
    }

    @Test
    fun `unmatched notes join seed clusters without a self-study region and keep mastery`() {
        val notes = listOf(
            note(
                "n1",
                "我的自学方法总结",
                "我自己的学习方法：先用自己的话复述概念，再隔天做一次提取练习。\n\n错题只记思路卡点，不抄整题。",
            ),
            note(
                "n2",
                "错题整理的三步法",
                "整理错题时先标出卡住的那一步，再写下当时的错误想法，最后用一句话总结下次如何识别同类陷阱。",
            ),
        )
        val review = ReviewUiState(
            loaded = true,
            items = listOf(item("n1", "我的自学方法总结")),
            today = "2027-01-01",
        )
        val data = SeedMapBuilder.build(
            catalog = catalog,
            stageId = "junior",
            directionIds = null,
            notes = notes,
            review = review,
        )

        // 只有种子学科分区，没有「我的星团/自学记录」区域或标题。
        assertEquals(juniorClusters.map { "seed:${it.id}" }.toSet(), data.clusters.map { it.id }.toSet())
        assertTrue(data.clusters.all { it.seedCluster })
        assertTrue(data.clusters.none { it.title in setOf("我的自学记录", "自学记录", "我的星团") })
        assertEquals(juniorPoints.size + notes.size, data.nodes.size)

        val byNote = data.nodes.filter { it.seedPointId == null }.associateBy { it.noteId }
        val method = byNote.getValue("n1")
        assertEquals("seed:junior-learning", method.clusterId)
        assertEquals("学习与心理", method.clusterTitle)
        assertEquals(listOf("junior-learning-metacognition"), method.seedRelatedPointIds)
        assertEquals(KnowledgeMastery.LEARNING, method.mastery)
        assertTrue("归入学科的自学要点仍保留自己的来源", method.sourceLabel == "安卓端知识")
        assertTrue("自学要点不与种子点身份混淆", method.seedPointId == null)

        val mistakes = byNote.getValue("n2")
        assertEquals("seed:junior-learning", mistakes.clusterId)
        assertEquals(listOf("junior-learning-metacognition"), mistakes.seedRelatedPointIds)
        assertEquals(KnowledgeMastery.NOT_STARTED, mistakes.mastery)

        // 自学要点被计入所属学科节点列表，而不是单独成区。
        val learningCluster = data.clusters.single { it.id == "seed:junior-learning" }
        assertEquals(3 + 2, learningCluster.nodes.size)
        assertEquals(2, learningCluster.nodes.count { it.seedPointId == null })
        // 种子点本身没有被误当成笔记吸收。
        assertEquals(3, learningCluster.nodes.count { it.seedPointId != null && it.mastery == KnowledgeMastery.NOT_STARTED })
    }

    @Test
    fun `generic meta titles are excluded from the cloud map while specific notes remain`() {
        val genericTitles = listOf(
            "常见易错点", "易错点", "常见错误", "错题整理", "易错点总结",
            "常见易错点与注意事项", "高频易错点", "易错题集",
        )
        val specificTitles = listOf(
            "错题整理的三步法", "我的自学方法总结", "常见易错点（数学）", "二分法求根", "矩阵的列就是基向量",
        )
        for (title in genericTitles) assertTrue("应识别为通用栏目标题：$title", SeedNoteClassifier.isGenericMetaTitle(title))
        for (title in specificTitles) assertFalse("不应误伤具体记录：$title", SeedNoteClassifier.isGenericMetaTitle(title))

        val notes = listOf(
            note("g1", "常见易错点", "函数极限与连续、矩阵变换里的常见错误。"),
            note("g2", "易错点总结", "先审题再计算，注意分类讨论。"),
            note("n1", "错题整理的三步法", "先标出卡住的一步，再写错误想法，最后总结同类陷阱。"),
            note("n2", "我的自学方法总结", "先用自己的话复述概念，再隔天做一次提取练习。"),
        )
        val review = ReviewUiState(
            loaded = true,
            items = listOf(item("g1", "常见易错点"), item("g2", "易错点总结")),
            today = "2027-01-01",
        )
        val data = SeedMapBuilder.build(catalog, "junior", null, notes, review)

        // 通用栏目标题不生成云图星点，也不计入掌握度；具体记录仍正常归入学习与心理。
        assertTrue(data.nodes.none { it.noteId == "g1" || it.noteId == "g2" || it.title in setOf("常见易错点", "易错点总结") })
        assertTrue(data.nodes.any { it.noteId == "n1" } && data.nodes.any { it.noteId == "n2" })
        assertEquals(juniorPoints.size + 2, data.nodes.size)
        assertEquals(0, data.masteredCount + data.learningCount)
        assertTrue(data.clusters.all { it.seedCluster })
    }
}
