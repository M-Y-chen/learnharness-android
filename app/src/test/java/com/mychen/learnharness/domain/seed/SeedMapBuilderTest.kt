package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 1.9.4 种子星图合并：灰色未点亮骨架、显式关联 + 标题/别名匹配、灰/学习中/已掌握、吸收与「我的星团」。
 * 纯 JVM 测试（不依赖 Android）。
 */
class SeedMapBuilderTest {

    // -----------------------------------------------------------------------
    // 夹具：2 学段 / 3 星系 / 8 个种子点（每点 1 卡）
    // -----------------------------------------------------------------------

    private fun stage(id: String, title: String, order: Int) = SeedStage(id, title, "描述", order)

    private fun cluster(id: String, stageId: String, title: String, category: DiscoverCategory, color: String, order: Int) =
        SeedCluster(id, stageId, title, category, color, order)

    private fun point(
        id: String,
        clusterId: String,
        title: String,
        recommended: Boolean,
        order: Int,
        vararg aliases: String,
    ) = SeedPoint(
        id = id,
        clusterId = clusterId,
        cardId = id,
        title = title,
        summary = "$title 的一句话简介。",
        aliases = aliases.toList(),
        level = if (recommended) DiscoverLevel.BASIC else DiscoverLevel.ADVANCED,
        recommended = recommended,
        sortOrder = order,
    )

    private fun card(id: String, title: String, category: DiscoverCategory, subject: String, clusterId: String) =
        DiscoverCard(
            id = id,
            title = title,
            summary = "$title 的一句话导语。",
            body = "卡片正文：$title 的第一段。\n\n$title 的第二段。",
            category = category,
            level = DiscoverLevel.BASIC,
            tags = listOf("测试"),
            art = DiscoverArt.TRIANGLE,
            readMinutes = 1,
            isAi = false,
            basis = null,
            subjectLabel = subject,
            seedClusterId = clusterId,
        )

    private val points = listOf(
        point("jm-1", "junior-math", "二元一次方程组", true, 1, "消元法").copy(relatedPointIds = listOf("jm-2")),
        point("jm-2", "junior-math", "反比例函数", true, 2, "反比例函数图象").copy(relatedPointIds = listOf("jm-1")),
        point("jm-3", "junior-math", "全等三角形", false, 3, "三角形全等"),
        point("jp-1", "junior-physics", "密度与物质鉴别", true, 1, "物质的密度").copy(relatedPointIds = listOf("jp-2")),
        point("jp-2", "junior-physics", "声音的产生与传播", true, 2, "声音的传播").copy(relatedPointIds = listOf("jp-1")),
        point("jp-3", "junior-physics", "串联与并联电路", false, 3, "串并联电路"),
        point("sm-1", "senior-math", "导数与优化", true, 1, "导数应用").copy(relatedPointIds = listOf("sm-2")),
        point("sm-2", "senior-math", "矩阵与线性变换", false, 2, "线性变换").copy(relatedPointIds = listOf("sm-1")),
    )

    private val catalog = SeedCatalog(
        version = 2,
        publishedAt = "2026-12-31",
        stages = listOf(stage("junior", "初中", 1), stage("senior", "高中", 2)),
        clusters = listOf(
            cluster("junior-math", "junior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
            cluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, "#5B9CF6", 2),
            cluster("senior-math", "senior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
        ),
        points = points,
        cards = listOf(
            card("jm-1", "二元一次方程组", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jm-2", "反比例函数", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jm-3", "全等三角形", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jp-1", "密度与物质鉴别", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("jp-2", "声音的产生与传播", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("jp-3", "串联与并联电路", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("sm-1", "导数与优化", DiscoverCategory.MATH, "数学", "senior-math"),
            card("sm-2", "矩阵与线性变换", DiscoverCategory.MATH, "数学", "senior-math"),
        ),
    )

    private fun note(
        id: String,
        title: String,
        sessionId: String = "s1",
        sessionTitle: String = "自学记录",
        content: String = "要点正文-$id",
        updatedAt: Long = 1L,
    ) = NotePoint(
        id = id,
        sessionId = sessionId,
        sessionTitle = sessionTitle,
        sessionCreatedAt = 1L,
        title = title,
        content = content,
        createdAt = 1L,
        updatedAt = updatedAt,
    )

    private fun item(
        noteId: String?,
        title: String,
        stability: Double,
        reps: Int,
        rating: Int,
        itemId: String? = null,
        updatedAt: String = "2026-12-30T00:00:00Z",
    ) = ReviewItem(
        id = itemId ?: ReviewSources.itemIdFor(noteId!!),
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = noteId ?: "src",
        sourceSessionId = "s1",
        sourceTitle = "自学记录",
        title = title,
        content = "复习正文-$title",
        createdAt = "2026-12-29T00:00:00Z",
        updatedAt = updatedAt,
        fsrs = FsrsCard(stability = stability, reps = reps, dueDay = "2027-01-01"),
        history = listOf(ReviewHistoryEntry(at = "2026-12-30T00:00:00Z", rating = rating)),
    )

    private fun review(vararg items: ReviewItem) = ReviewUiState(loaded = true, items = items.toList(), today = "2026-12-31")

    // -----------------------------------------------------------------------
    // 1) 骨架
    // -----------------------------------------------------------------------

    @Test
    fun `first use builds grey seed skeleton for stage and directions`() {
        val data = SeedMapBuilder.build(
            catalog = catalog,
            stageId = "junior",
            directionIds = setOf("junior-math"),
            notes = emptyList(),
            review = ReviewUiState(),
            sessionLinks = emptyMap(),
        )

        assertEquals(1, data.clusters.size)
        val cluster = data.clusters.single()
        assertEquals("seed:junior-math", cluster.id)
        assertEquals("数学", cluster.title)
        assertEquals("#E6B450", cluster.color)
        assertEquals("junior", cluster.stageId)
        assertTrue(cluster.seedCluster)

        assertEquals(listOf("二元一次方程组", "反比例函数", "全等三角形"), cluster.nodes.map { it.title })
        assertEquals(listOf("seed:jm-1", "seed:jm-2", "seed:jm-3"), cluster.nodes.map { it.id })
        assertTrue(cluster.nodes.all { it.mastery == KnowledgeMastery.NOT_STARTED })
        assertTrue(cluster.nodes.all { it.seedPointId != null && it.seedCardId != null && it.seedSummary != null })
        assertTrue(cluster.nodes.all { it.sourceLabel == "预置知识星系" })
        assertEquals(listOf(true, true, false), cluster.nodes.map { it.seedRecommended })
        assertEquals("二元一次方程组 的一句话简介。", cluster.nodes.first().seedSummary)
        assertEquals(3, data.nodes.size)
        assertEquals(0, data.nodes.count { it.mastery == KnowledgeMastery.MASTERED })
        assertEquals(0, data.nodes.count { it.mastery == KnowledgeMastery.LEARNING })
    }

    @Test
    fun `all directions includes every cluster in stage but never other stages`() {
        val junior = SeedMapBuilder.build(catalog, "junior", null, emptyList(), ReviewUiState())
        assertEquals(setOf("seed:junior-math", "seed:junior-physics"), junior.clusters.map { it.id }.toSet())
        assertEquals(6, junior.nodes.size)

        val senior = SeedMapBuilder.build(catalog, "senior", setOf("senior-math"), emptyList(), ReviewUiState())
        assertEquals(listOf("sm-1", "sm-2"), senior.nodes.map { it.seedPointId })
        assertTrue(senior.clusters.none { it.id.contains("junior") })
    }

    @Test
    fun `empty selection or null catalog falls back to the original user map`() {
        val n = note("n1", "我的笔记")
        // 不存在的学段 → 没有种子范围 → 回退旧构建器（我的笔记保留为普通节点）。
        val fallback = SeedMapBuilder.build(catalog, "unknown", setOf("junior-math"), listOf(n), ReviewUiState())
        assertTrue(fallback.clusters.none { it.seedCluster })
        assertEquals(listOf("android:note:n1"), fallback.nodes.map { it.id })
        assertNull(fallback.nodes.single().seedPointId)

        val noCatalog = SeedMapBuilder.build(null, "junior", null, listOf(n), ReviewUiState())
        assertEquals(listOf("android:note:n1"), noCatalog.nodes.map { it.id })
        assertTrue(noCatalog.clusters.none { it.seedCluster })
    }

    // -----------------------------------------------------------------------
    // 2) 标题/别名匹配 + 吸收
    // -----------------------------------------------------------------------

    @Test
    fun `title and alias matching lights seed points and absorbs matching notes`() {
        val notes = listOf(
            note("n1", "二元一次方程组的解法", content = "消元法笔记"),
            note("n2", "反比例函数图象", content = "图象笔记"),
            note("n3", "我的自由笔记", sessionTitle = "自学记录", content = "自由内容"),
        )
        val data = SeedMapBuilder.build(catalog, "junior", setOf("junior-math"), notes, ReviewUiState())

        val byPoint = data.nodes.filter { it.seedPointId != null }.associateBy { it.seedPointId }
        assertEquals(KnowledgeMastery.LEARNING, byPoint["jm-1"]?.mastery)
        assertEquals(KnowledgeMastery.LEARNING, byPoint["jm-2"]?.mastery)
        assertEquals(KnowledgeMastery.NOT_STARTED, byPoint["jm-3"]?.mastery)
        assertEquals(listOf("二元一次方程组的解法"), byPoint["jm-1"]?.linkedNoteTitles)
        assertEquals("消元法笔记", byPoint["jm-1"]?.content)
        assertEquals("n1", byPoint["jm-1"]?.noteId)

        // 未被吸收的笔记进入「我的星团」（非种子聚类），保留中性星点。
        val extras = data.clusters.filter { !it.seedCluster }
        assertEquals(1, extras.size)
        assertEquals("自学记录", extras.single().title)
        assertNull(extras.single().color)
        assertEquals(listOf("android:note:n3"), extras.single().nodes.map { it.id })
        assertEquals(KnowledgeMastery.NOT_STARTED, extras.single().nodes.single().mastery)
        assertEquals(4, data.nodes.size)
        assertEquals(3, data.nodes.count { it.seedPointId != null })
    }

    @Test
    fun `matching is conservative - unrelated notes stay as my stars`() {
        val data = SeedMapBuilder.build(
            catalog, "junior", setOf("junior-math"),
            listOf(note("n1", "惯性思维与日常决策"), note("n2", "概率论入门")),
            ReviewUiState(),
        )
        assertTrue(data.nodes.filter { it.seedPointId != null }.all { it.mastery == KnowledgeMastery.NOT_STARTED })
        assertEquals("同一会话的两条未命中笔记聚成一个「我的星团」", 1, data.clusters.count { !it.seedCluster })
        assertEquals(2, data.clusters.single { !it.seedCluster }.nodes.size)
        assertEquals(3 + 2, data.nodes.size)
    }

    // -----------------------------------------------------------------------
    // 3) 显式关联与掌握度
    // -----------------------------------------------------------------------

    @Test
    fun `explicit session link maps an unrelated title and mastered review lights it up`() {
        val n = note("n1", "随便起的标题", sessionId = "s-link", content = "我的声音笔记")
        val mastered = item("n1", "随便起的标题", stability = 12.0, reps = 3, rating = 4)
        val data = SeedMapBuilder.build(
            catalog = catalog,
            stageId = "junior",
            directionIds = setOf("junior-physics"),
            notes = listOf(n),
            review = review(mastered),
            sessionLinks = mapOf("s-link" to "jp-2"),
        )

        assertEquals(1, data.clusters.size) // 仅 1 个种子星系：笔记已被吸收，没有额外星团
        val seedCluster = data.clusters.single { it.seedCluster }
        val node = seedCluster.nodes.single { it.seedPointId == "jp-2" }
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        assertEquals("n1", node.noteId)
        assertEquals(mastered.id, node.reviewItemId)
        assertTrue(node.inReview)
        assertEquals(12.0, node.stability, 0.001)
        assertEquals(3, node.reps)
        assertEquals(4, node.lastRating)
        assertEquals("2027-01-01", node.dueDay)
        assertEquals(listOf("随便起的标题"), node.linkedNoteTitles)
        assertEquals("我的声音笔记", node.content)

        // 其余种子点仍未开始；没有额外星团（笔记已被吸收）。
        assertEquals(2, seedCluster.nodes.count { it.mastery == KnowledgeMastery.NOT_STARTED })
        assertTrue(data.clusters.none { !it.seedCluster })
        assertEquals(3, data.nodes.size)
    }

    @Test
    fun `session link to a point outside the selected direction is ignored`() {
        val n = note("n1", "与种子无关的标题", sessionId = "s-out", content = "内容")
        val data = SeedMapBuilder.build(
            catalog, "junior", setOf("junior-physics"),
            listOf(n), ReviewUiState(), sessionLinks = mapOf("s-out" to "jm-1"),
        )
        assertTrue(data.nodes.filter { it.seedPointId != null }.all { it.mastery == KnowledgeMastery.NOT_STARTED })
        val extra = data.clusters.single { !it.seedCluster }
        assertEquals(listOf("android:note:n1"), extra.nodes.map { it.id })
    }

    @Test
    fun `reviewed but not mastered stays learning`() {
        val n = note("n1", "二元一次方程组")
        val learning = item("n1", "二元一次方程组", stability = 2.31, reps = 1, rating = 3)
        val data = SeedMapBuilder.build(catalog, "junior", setOf("junior-math"), listOf(n), review(learning))
        val node = data.nodes.single { it.seedPointId == "jm-1" }
        assertEquals(KnowledgeMastery.LEARNING, node.mastery)
        assertTrue(node.inReview)
        assertEquals(2.31, node.stability, 0.001)
        assertEquals(1, node.reps)
        assertEquals(3, node.lastRating)
    }

    @Test
    fun `review item without note matches by title and is absorbed`() {
        val orphan = item(
            noteId = null,
            title = "声音的产生与传播",
            stability = 12.0,
            reps = 3,
            rating = 4,
            itemId = "desktop:graph:g1",
        )
        val data = SeedMapBuilder.build(catalog, "junior", setOf("junior-physics"), emptyList(), review(orphan))
        val node = data.nodes.single { it.seedPointId == "jp-2" }
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        assertEquals("desktop:graph:g1", node.reviewItemId)
        assertNull(node.noteId)
        assertTrue(data.clusters.none { !it.seedCluster })
        // 其余两个点未开始。
        assertEquals(2, data.nodes.count { it.mastery == KnowledgeMastery.NOT_STARTED })
    }

    @Test
    fun `unmatched review keeps its mastery in my clusters`() {
        val n = note("n3", "我的独立主题", sessionTitle = "独立探索")
        val mastered = item("n3", "我的独立主题", stability = 12.0, reps = 3, rating = 4)
        val data = SeedMapBuilder.build(catalog, "junior", setOf("junior-math"), listOf(n), review(mastered))
        val extra = data.clusters.single { !it.seedCluster }
        assertEquals("独立探索", extra.title)
        val node = extra.nodes.single()
        assertEquals("android:note:n3", node.id)
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        assertEquals(12.0, node.stability, 0.001)
        assertEquals(4, data.nodes.size)
    }

    @Test
    fun `multiple notes linked to one point prefer mastered item and list note titles`() {
        val old = note("n-old", "二元一次方程组（旧）", updatedAt = 10L, content = "旧笔记")
        val fresh = note("n-new", "二元一次方程组（新）", updatedAt = 20L, content = "新笔记")
        val masteredOld = item("n-old", "二元一次方程组（旧）", 12.0, 3, 4, updatedAt = "2026-12-20T00:00:00Z")
        val learningNew = item("n-new", "二元一次方程组（新）", 2.31, 1, 3, updatedAt = "2026-12-30T00:00:00Z")
        val data = SeedMapBuilder.build(
            catalog, "junior", setOf("junior-math"),
            listOf(old, fresh), review(learningNew, masteredOld),
        )
        val node = data.nodes.single { it.seedPointId == "jm-1" }
        assertEquals(KnowledgeMastery.MASTERED, node.mastery)
        // 主复习条目优先已掌握；主要点取最近更新；关联要点按更新时间倒序。
        assertEquals(masteredOld.id, node.reviewItemId)
        assertEquals(listOf("二元一次方程组（新）", "二元一次方程组（旧）"), node.linkedNoteTitles)
        assertEquals("新笔记", node.content)
        assertEquals(0, data.clusters.count { !it.seedCluster }) // 两条笔记与复习都已随种子点吸收
        assertEquals(3, data.nodes.size)
    }

    @Test
    fun `notes from another stage fall into my clusters when not in scope`() {
        val n = note("n1", "导数与优化", sessionTitle = "高中自学")
        val data = SeedMapBuilder.build(catalog, "junior", setOf("junior-math"), listOf(n), ReviewUiState())
        assertTrue(data.clusters.none { it.id == "seed:senior-math" })
        assertEquals(3, data.nodes.count { it.seedPointId != null })
        val extra = data.clusters.single { !it.seedCluster }
        assertEquals("高中自学", extra.title)
        assertEquals("android:note:n1", extra.nodes.single().id)
    }

    // -----------------------------------------------------------------------
    // 4) 1.9.4 v2 星图关联：内容标注 + 同一学习会话运行时补充
    // -----------------------------------------------------------------------

    @Test
    fun `content relations stay symmetric within visible stage and directions`() {
        val math = SeedMapBuilder.build(catalog, "junior", setOf("junior-math"), emptyList(), ReviewUiState())
        val byPoint = math.nodes.associateBy { it.seedPointId }
        assertEquals(setOf("jm-1", "jm-2", "jm-3"), byPoint.keys)
        assertEquals(listOf("jm-2"), byPoint.getValue("jm-1").seedRelatedPointIds)
        assertEquals(listOf("jm-1"), byPoint.getValue("jm-2").seedRelatedPointIds)
        assertTrue(byPoint.getValue("jm-3").seedRelatedPointIds.isEmpty())

        val all = SeedMapBuilder.build(catalog, "junior", null, emptyList(), ReviewUiState())
        val allByPoint = all.nodes.associateBy { it.seedPointId }
        assertEquals(listOf("jp-2"), allByPoint.getValue("jp-1").seedRelatedPointIds)
        assertEquals(listOf("jp-1"), allByPoint.getValue("jp-2").seedRelatedPointIds)
        assertTrue(allByPoint.getValue("jp-3").seedRelatedPointIds.isEmpty())
        assertTrue("高中点不在初中范围内", allByPoint.keys.none { it?.startsWith("sm-") == true })

        val senior = SeedMapBuilder.build(catalog, "senior", setOf("senior-math"), emptyList(), ReviewUiState())
        val seniorByPoint = senior.nodes.associateBy { it.seedPointId }
        assertEquals(listOf("sm-2"), seniorByPoint.getValue("sm-1").seedRelatedPointIds)
        assertEquals(listOf("sm-1"), seniorByPoint.getValue("sm-2").seedRelatedPointIds)
    }

    @Test
    fun `same session relations are added at runtime and merge stops at three point clusters`() {
        // 4 个同星系点：a1-a2 有内容标注；同一会话的四条要点应被限制在 ≤3 点的簇里（a4 保持孤立）。
        val points4 = listOf(
            point("a1", "c1", "甲概念", true, 1).copy(relatedPointIds = listOf("a2")),
            point("a2", "c1", "乙概念", true, 2).copy(relatedPointIds = listOf("a1")),
            point("a3", "c1", "丙概念", false, 3),
            point("a4", "c1", "丁概念", false, 4),
        )
        val cards4 = listOf("甲概念", "乙概念", "丙概念", "丁概念").mapIndexed { index, title ->
            card("a${index + 1}", title, DiscoverCategory.MATH, "综合", "c1")
        }
        val catalog4 = SeedCatalog(
            version = 2,
            publishedAt = "2026-12-31",
            stages = listOf(stage("junior", "初中", 1)),
            clusters = listOf(cluster("c1", "junior", "综合", DiscoverCategory.MATH, "#E6B450", 1)),
            points = points4,
            cards = cards4,
        )
        val notes = listOf(
            note("n1", "甲概念", sessionId = "s-shared"),
            note("n2", "乙概念", sessionId = "s-shared"),
            note("n3", "丙概念", sessionId = "s-shared"),
            note("n4", "丁概念", sessionId = "s-shared"),
        )
        val data = SeedMapBuilder.build(catalog4, "junior", setOf("c1"), notes, ReviewUiState())
        val byPoint = data.nodes.filter { it.seedPointId != null }.associateBy { it.seedPointId }
        assertEquals(listOf("a2", "a3"), byPoint.getValue("a1").seedRelatedPointIds)
        assertEquals(listOf("a1"), byPoint.getValue("a2").seedRelatedPointIds)
        assertEquals(listOf("a1"), byPoint.getValue("a3").seedRelatedPointIds)
        assertTrue("合并后不得超过 3 点：a4 应保持孤立", byPoint.getValue("a4").seedRelatedPointIds.isEmpty())
    }

    @Test
    fun `same session relations link notes and review items but not across sessions`() {
        val points4 = listOf(
            point("a1", "c1", "甲概念", true, 1),
            point("a2", "c1", "乙概念", true, 2),
            point("a3", "c1", "丙概念", false, 3),
            point("a4", "c1", "丁概念", false, 4),
        )
        val cards4 = listOf("甲概念", "乙概念", "丙概念", "丁概念").mapIndexed { index, title ->
            card("a${index + 1}", title, DiscoverCategory.MATH, "综合", "c1")
        }
        val isolated = SeedCatalog(
            version = 2,
            publishedAt = "2026-12-31",
            stages = listOf(stage("junior", "初中", 1)),
            clusters = listOf(cluster("c1", "junior", "综合", DiscoverCategory.MATH, "#E6B450", 1)),
            points = points4,
            cards = cards4,
        )
        // 两条同会话要点命中 a1、a2；两条同源会话（桌面端）复习条目命中 a3、a4。
        val notes = listOf(
            note("n1", "甲概念", sessionId = "s-notes"),
            note("n2", "乙概念", sessionId = "s-notes"),
        )
        val items = listOf(
            item(noteId = null, title = "丙概念", stability = 2.0, reps = 1, rating = 3, itemId = "desktop:graph:r1"),
            item(noteId = null, title = "丁概念", stability = 2.0, reps = 1, rating = 3, itemId = "desktop:graph:r2"),
        )
        val data = SeedMapBuilder.build(isolated, "junior", setOf("c1"), notes, review(*items.toTypedArray()))
        val byPoint = data.nodes.associateBy { it.seedPointId }
        assertEquals(listOf("a2"), byPoint.getValue("a1").seedRelatedPointIds)
        assertEquals(listOf("a1"), byPoint.getValue("a2").seedRelatedPointIds)
        assertEquals(listOf("a4"), byPoint.getValue("a3").seedRelatedPointIds)
        assertEquals(listOf("a3"), byPoint.getValue("a4").seedRelatedPointIds)
    }
}
