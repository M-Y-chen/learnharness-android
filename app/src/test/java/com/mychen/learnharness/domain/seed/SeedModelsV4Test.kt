package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 2.0.0 内容 v4 纯逻辑：旧方向迁移、可见/隐藏点、即时学习卡与详情 Markdown。 */
class SeedModelsV4Test {

    private fun cluster(
        id: String,
        stageId: String,
        title: String = id,
        category: DiscoverCategory = DiscoverCategory.MATH,
        sortOrder: Int = 1,
    ) = SeedCluster(id = id, stageId = stageId, title = title, category = category, color = "#E6B450", sortOrder = sortOrder)

    private fun point(
        id: String,
        clusterId: String,
        cardId: String = "",
        title: String = id,
        summary: String = "$id 简介",
        recommended: Boolean = false,
        mapVisible: Boolean = true,
        sortOrder: Int = 1,
        detail: SeedPointDetail = SeedPointDetail(),
    ) = SeedPoint(
        id = id,
        clusterId = clusterId,
        cardId = cardId,
        title = title,
        summary = summary,
        recommended = recommended,
        mapVisible = mapVisible,
        sortOrder = sortOrder,
        detail = detail,
    )

    private fun card(id: String, clusterId: String, title: String = id) = DiscoverCard(
        id = id,
        title = title,
        summary = "$title 简介",
        body = "$title 正文",
        category = DiscoverCategory.MATH,
        level = DiscoverLevel.BASIC,
        tags = emptyList(),
        art = com.mychen.learnharness.domain.discover.DiscoverArt.TRIANGLE,
        readMinutes = 2,
        isAi = false,
        basis = null,
        subjectLabel = title,
        seedClusterId = clusterId,
    )

    // ---------------- 旧方向迁移 ----------------

    private val vocCatalog = SeedCatalog(
        version = 4,
        clusters = listOf(
            "voc-soft", "voc-net", "voc-data", "voc-elec", "voc-mech", "voc-acct", "voc-ecom",
            "voc-log", "voc-mkt", "voc-nurse", "voc-elder", "voc-tour", "voc-hotel",
        ).mapIndexed { i, id -> cluster(id, "vocational", id, DiscoverCategory.TECH, i + 1) },
    )

    private val uniCatalog = SeedCatalog(
        version = 4,
        clusters = listOf(
            "uni-ee", "uni-mechanical", "uni-materials", "uni-economics", "uni-finance",
            "uni-accounting", "uni-management", "uni-math",
        ).mapIndexed { i, id -> cluster(id, "university", id, DiscoverCategory.ECONOMICS, i + 1) },
    )

    @Test
    fun `resolveDirections migrates old vocational clusters to new directions`() {
        assertEquals(listOf("voc-soft", "voc-net", "voc-data"), vocCatalog.resolveDirections("vocational", listOf("voc-it")))
        assertEquals(listOf("voc-elec"), vocCatalog.resolveDirections("vocational", listOf("voc-electrical")))
        assertEquals(listOf("voc-mech"), vocCatalog.resolveDirections("vocational", listOf("voc-mechanical")))
        assertEquals(
            listOf("voc-acct", "voc-ecom", "voc-log", "voc-mkt"),
            vocCatalog.resolveDirections("vocational", listOf("voc-business")),
        )
        assertEquals(listOf("voc-nurse", "voc-elder"), vocCatalog.resolveDirections("vocational", listOf("voc-health")))
        assertEquals(listOf("voc-tour", "voc-hotel"), vocCatalog.resolveDirections("vocational", listOf("voc-tourism")))
        // 旧 + 新混合：有效的新方向保留，旧方向展开并去重。
        assertEquals(
            listOf("voc-soft", "voc-net", "voc-data", "voc-elec"),
            vocCatalog.resolveDirections("vocational", listOf("voc-it", "voc-elec", "voc-unknown")),
        )
        // 全部无效 → 回落到该学段全部分类。
        assertEquals(13, vocCatalog.resolveDirections("vocational", listOf("voc-unknown")).size)
        // 空 / null → 全选。
        assertEquals(13, vocCatalog.resolveDirections("vocational", emptyList()).size)
        assertEquals(13, vocCatalog.resolveDirections("vocational", null).size)
    }

    @Test
    fun `resolveDirections migrates old university physics and economics and keeps valid ids`() {
        assertEquals(
            listOf("uni-ee", "uni-mechanical", "uni-materials"),
            uniCatalog.resolveDirections("university", listOf("uni-physics")),
        )
        assertEquals(
            listOf("uni-economics", "uni-finance", "uni-accounting", "uni-management"),
            uniCatalog.resolveDirections("university", listOf("uni-economics")),
        )
        assertEquals(listOf("uni-math"), uniCatalog.resolveDirections("university", listOf("uni-math")))
        // 其他学段没有迁移表：有效保留、无效回落全选。
        val junior = SeedCatalog(version = 4, clusters = listOf(cluster("junior-math", "junior")))
        assertEquals(listOf("junior-math"), junior.resolveDirections("junior", listOf("junior-math", "junior-gone")))
        assertEquals(listOf("junior-math"), junior.resolveDirections("junior", listOf("junior-gone")))
    }

    // ---------------- 可见 / 隐藏点与发现卡 ----------------

    @Test
    fun `hidden legacy points stay discoverable but are excluded from the map`() {
        val catalog = SeedCatalog(
            version = 4,
            stages = listOf(SeedStage("university", "大学", "desc", 1)),
            clusters = listOf(cluster("uni-math", "university", "数学与统计")),
            points = listOf(
                point("old-math", "uni-math", cardId = "old-math-card", recommended = true, mapVisible = false, sortOrder = 1),
                point("new-math", "uni-math", cardId = "", recommended = false, mapVisible = true, sortOrder = 2),
            ),
            cards = listOf(card("old-math-card", "uni-math", "数学与统计")),
        )
        assertEquals(2, catalog.pointsForCluster("uni-math").size)
        assertEquals(1, catalog.mapPointsForCluster("uni-math").size)
        assertEquals("new-math", catalog.mapPointsForCluster("uni-math").single().id)
        assertEquals(1, catalog.pointsForStage("university").size)
        // 发现卡 helper 继续包含仅发现卡的隐藏点。
        assertEquals(listOf("old-math-card"), catalog.recommendedCards("university").map { it.id })
        assertEquals(emptyList<String>(), catalog.baseCards("university").map { it.id })
        assertNotNull(catalog.pointByCardId("old-math-card"))
        assertTrue(catalog.pointsForCluster("uni-math").first { it.id == "new-math" }.mapVisible)
        assertFalse(catalog.pointsForCluster("uni-math").first { it.id == "old-math" }.mapVisible)
    }

    @Test
    fun `linksFrom only returns links declared for the point`() {
        val catalog = SeedCatalog(
            version = 4,
            clusters = listOf(cluster("junior-math", "junior")),
            points = listOf(
                point("a", "junior-math", sortOrder = 1),
                point("b", "junior-math", sortOrder = 2),
                point("c", "junior-math", sortOrder = 3),
            ),
            links = listOf(SeedLink("c", "a", "anchor"), SeedLink("c", "b", "anchor")),
        )
        assertEquals(listOf("a", "b"), catalog.linksFrom("c").map { it.to })
        assertTrue(catalog.linksFrom("a").isEmpty())
        assertTrue(catalog.linksFrom("missing").isEmpty())
    }

    // ---------------- 即时学习卡 / 详情 Markdown ----------------

    @Test
    fun `seed point learn card builds an in-memory card from bank details`() {
        val detail = SeedPointDetail(
            scope = "考查范围正文",
            keyPoints = listOf("要点一", "要点二"),
            examFocus = "考试聚焦正文",
            commonMistakes = listOf("误区一"),
            formulas = listOf("F=ma"),
            methods = listOf("方法一"),
            boundary = "边界正文",
            avoid = "不考范围正文",
            curriculumRef = "学习任务群6；PDF 第 26 页",
            contentRequirements = listOf("课标要求一"),
            knowledge = listOf(SeedKnowledgeBlock("知识标题", listOf("知识要点甲", "知识要点乙"))),
            mappingNote = "映射说明",
            sourceNote = "配套 4 道章节题",
            mappedCourses = listOf("程序设计基础"),
            jobProfile = listOf(SeedProfileLine("岗位职责", "负责接口开发")),
            examPapers = listOf("模拟卷 A"),
        )
        val seedCluster = cluster("junior-math", "junior", "数学", DiscoverCategory.MATH)
        val seedPoint = point(
            id = "jfine-chinese-pronunciation-01",
            clusterId = "junior-math",
            title = "多音字的语境辨读",
            summary = "根据词义、词性和语境确定多音字读音。",
            detail = detail,
        ).copy(aliases = listOf("多音字", "读音"), layer = "jfine", level = DiscoverLevel.ADVANCED)

        val card = seedPointLearnCard(seedPoint, seedCluster)
        assertEquals("seed-point:jfine-chinese-pronunciation-01", card.id)
        assertEquals("多音字的语境辨读", card.title)
        assertEquals(seedPoint.summary, card.summary)
        assertEquals(DiscoverCategory.MATH, card.category)
        assertEquals(DiscoverLevel.ADVANCED, card.level)
        assertEquals("数学", card.subjectLabel)
        assertEquals("junior-math", card.seedClusterId)
        assertFalse(card.isAi)
        assertNull(card.basis)
        assertTrue("标签应含别名与学科", card.tags.containsAll(listOf("多音字", "读音", "数学")))
        assertTrue("阅读时长应在合理范围", card.readMinutes in 2..12)
        // 正文逐字合并题库详情字段，并生成 Markdown 小节。
        listOf(
            "【考查范围】", "考查范围正文",
            "【知识要点】", "要点一", "要点二",
            "【考试聚焦】", "考试聚焦正文",
            "【常见误区】", "误区一",
            "【公式】", "F=ma",
            "【方法】", "方法一",
            "【考查边界】", "边界正文",
            "【不考范围】", "不考范围正文",
            "【知识讲解】", "■ 知识标题", "知识要点甲", "知识要点乙",
            "【课标要求】", "课标要求一",
            "【课标索引】", "学习任务群6；PDF 第 26 页",
            "【重构说明】", "映射说明",
            "【岗位画像】", "岗位职责：负责接口开发",
            "【关联课程】", "程序设计基础",
            "【岗位模拟卷】", "模拟卷 A",
            "【来源补充】", "配套 4 道章节题",
        ).forEach { expected -> assertTrue("正文应包含「$expected」", card.body.contains(expected)) }
        assertFalse("用户消息按纯文本显示，正文不应出现 Markdown 标题标记", card.body.contains("## "))
    }

    @Test
    fun `seed point with empty detail falls back to summary and minimal card`() {
        val seedCluster = cluster("voc-jobs", "vocational", "岗位", DiscoverCategory.LEARNING)
        val seedPoint = point(
            id = "job-soft-backend",
            clusterId = "voc-jobs",
            title = "后端开发工程师（Python）",
            summary = "负责后端接口与业务逻辑开发。",
        ).copy(aliases = emptyList(), layer = "job")

        val card = seedPointLearnCard(seedPoint, seedCluster)
        assertEquals("负责后端接口与业务逻辑开发。", card.body)
        assertEquals("岗位", card.subjectLabel)
        assertEquals("voc-jobs", card.seedClusterId)
        assertTrue(card.tags.contains("岗位"))
        assertEquals(2, card.readMinutes)
    }

    @Test
    fun `learn card tolerates missing cluster and empty detail markdown`() {
        val seedPoint = point(
            id = "x",
            clusterId = "missing-cluster",
            title = "无卡片知识点",
            summary = "只有一句简介。",
        )
        val card = seedPointLearnCard(seedPoint, null)
        assertEquals("只有一句简介。", card.body)
        assertEquals(DiscoverCategory.LEARNING, card.category)
        assertEquals("missing-cluster", card.seedClusterId)
        assertEquals("", card.subjectLabel)
        assertTrue(seedPointDetailMarkdown(SeedPointDetail()).isEmpty())
    }
}
