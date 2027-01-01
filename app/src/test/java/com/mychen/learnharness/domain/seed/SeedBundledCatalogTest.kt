package com.mychen.learnharness.domain.seed

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.data.seed.SeedCatalogStore
import com.mychen.learnharness.domain.discover.DiscoverCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 2.0.0 内置种子快照（内容 v4）校验：
 * - 4 学段 / 63 分类 / 3,205 数据点（3,173 云图可见 + 32 个仅发现卡的旧大学经典点）/ 128 张旧发现卡 / 1,425 条树形归属连线；
 * - 三层结构：分类（学科/方向）→ 分组（锚点 / 模块 / 课程 / 岗位族）→ 知识点；组内点连续、分组标题一致；
 * - 旧 96 个 v1 点保留 ID / 旧卡 / 推荐 / 旧关联，旧大学 32 点 mapVisible=false 并映射到新方向；
 * - 内容 v4 详情来自题库（各层字段非空、样例逐项核对）；关系语义边不在内置目录内（仅归属 links）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SeedBundledCatalogTest {

    private val app: Context get() = ApplicationProvider.getApplicationContext()
    private val catalog: SeedCatalog by lazy { SeedCatalogStore(app).loadBundled()!! }

    private fun p(id: String): SeedPoint = catalog.point(id) ?: error("缺少知识点 $id")

    @Test
    fun `bundled v4 snapshot has 63 clusters 3205 points 128 cards and 1425 links`() {
        val loaded = SeedCatalogStore(app).loadBundled()
        assertNotNull("应加载内置快照", loaded)
        assertEquals(4, catalog.version)
        assertEquals("2027-01-01", catalog.publishedAt)
        assertEquals(4, catalog.stages.size)
        assertEquals(63, catalog.clusters.size)
        assertEquals(3_205, catalog.points.size)
        assertEquals(3_173, catalog.points.count { it.mapVisible })
        assertEquals(32, catalog.points.count { !it.mapVisible })
        assertEquals(128, catalog.cards.size)
        assertEquals(1_425, catalog.links.size)

        assertEquals(listOf("junior", "senior", "university", "vocational"), catalog.stages.map { it.id })
        assertEquals(listOf("初中", "高中", "大学", "职业教育"), catalog.stages.map { it.title })
        assertEquals(listOf(1, 2, 3, 4), catalog.stages.map { it.sortOrder })
        assertTrue(catalog.stages.all { it.description.isNotBlank() })

        assertEquals(
            mapOf("junior" to 17, "senior" to 13, "university" to 16, "vocational" to 17),
            catalog.clusters.groupBy { it.stageId }.mapValues { it.value.size },
        )
        assertEquals(
            mapOf("junior" to 1_173, "senior" to 602, "university" to 957, "vocational" to 441),
            catalog.clusters.groupBy { it.stageId }.mapValues { (stage, _) -> catalog.pointsForStage(stage).size },
        )
        // 分类顺序、颜色与兼容分类枚举。
        for ((stageId, clusters) in catalog.clusters.groupBy { it.stageId }) {
            assertEquals("$stageId 分类 sortOrder 应连续", (1..clusters.size).toList(), clusters.map { it.sortOrder })
            assertTrue("$stageId 分类颜色应合法", clusters.all { it.color.matches(Regex("#[0-9A-Fa-f]{6}")) })
            assertEquals("$stageId 分类颜色应互不相同", clusters.size, clusters.map { it.color.lowercase() }.toSet().size)
            assertTrue("$stageId 分类 id 唯一", clusters.map { it.id }.toSet().size == clusters.size)
            assertTrue("$stageId 标题非空", clusters.all { it.title.isNotBlank() })
            assertTrue("$stageId category 合法", clusters.all { c -> DiscoverCategory.entries.any { it.id == c.category.id } })
        }
        // 代表性分类标题（旧 id 保留或更名）。
        assertEquals("地理", catalog.cluster("junior-earth")?.title)
        assertEquals("信息科技", catalog.cluster("junior-tech")?.title)
        assertEquals("数学与统计", catalog.cluster("uni-math")?.title)
        assertEquals("生物学", catalog.cluster("uni-biology")?.title)
        assertEquals("软件技术", catalog.cluster("voc-soft")?.title)
        assertEquals("岗位", catalog.cluster("voc-jobs")?.title)
        assertEquals("地理", catalog.cluster("senior-geography")?.title)
        assertEquals("计算机与逻辑", catalog.cluster("senior-tech")?.title)
    }

    @Test
    fun `layer counts and hidden legacy university points match the v4 snapshot`() {
        val visible = catalog.points.filter { it.mapVisible }
        val visibleByLayer = visible.groupingBy { it.layer }.eachCount()
        assertEquals(
            mapOf(
                "v1" to 96,
                "ext" to 182,
                "jfine" to 1_004,
                "gext" to 162,
                "gks" to 404,
                "restructure" to 957,
                "v2" to 288,
                "job" to 80,
            ),
            visibleByLayer,
        )
        assertEquals(visible.size, visibleByLayer.values.sum())
        assertEquals(404, visible.count { it.layer == "gks" && catalog.cluster(it.clusterId)?.stageId == "senior" })
        assertEquals(8, visible.count { it.id.startsWith("gks-tech-") })
        val legacy = catalog.points.filter { !it.mapVisible }
        assertEquals(32, legacy.size)
        assertTrue("隐藏点只能是旧大学经典点", legacy.all { it.layer == "legacy" && catalog.cluster(it.clusterId)?.stageId == "university" })
        assertTrue("隐藏点不进入云图", legacy.none { it.clusterId !in catalog.clusters.map { c -> c.id } })
        assertEquals(32, catalog.points.count { it.layer == "legacy" })
        assertTrue("所有可见点均有分组与详情容器", visible.all { it.groupId.isNotBlank() && it.groupTitle.isNotBlank() })
        assertTrue("所有可见点标题/摘要非空", visible.all { it.title.isNotBlank() && it.summary.isNotBlank() && it.id.isNotBlank() })
        assertEquals("点 id 全库唯一", catalog.points.size, catalog.points.map { it.id }.toSet().size)
    }

    @Test
    fun `old 96 v1 points and 32 legacy university points keep cards while cluster mapping is updated`() {
        // 旧 v1 点：保留 ID / 旧卡 / 推荐 / 旧关联；初/高分入「基础锚点」组，职教按旧课程归组（v1 种子·课程名）。
        val v1 = catalog.points.filter { it.layer == "v1" }
        assertEquals(96, v1.size)
        assertTrue(v1.all { it.mapVisible && it.cardId.isNotBlank() && it.cardId == it.id })
        assertTrue(v1.all { it.groupId.isNotBlank() && it.groupTitle.isNotBlank() })
        assertTrue(
            "初/高 v1 点按学科归入基础锚点组",
            v1.filter { it.clusterId.startsWith("junior-") || it.clusterId.startsWith("senior-") }
                .all { it.groupId == "v1:${it.clusterId}" && it.groupTitle == "基础锚点" },
        )
        assertTrue(
            "职教 v1 点按旧课程归组（v1- 前缀 + v1 种子 标题）",
            v1.filter { it.clusterId.startsWith("voc-") }
                .all { it.groupId.startsWith("v1-") && it.groupTitle.startsWith("v1 种子") },
        )
        assertTrue(v1.all { it.constellationName.isEmpty() })

        val pLinear = p("junior-math-linear-system")
        assertEquals("junior-math", pLinear.clusterId)
        assertEquals("二元一次方程组", pLinear.title)
        assertTrue(pLinear.recommended)
        assertEquals(emptyList<String>(), pLinear.relatedPointIds)
        assertEquals("junior-math", p("junior-math-congruent-triangles").clusterId)
        assertEquals(listOf("math-pythagorean"), p("junior-math-congruent-triangles").relatedPointIds)
        assertEquals("数学", catalog.cluster("junior-math")?.title)

        // 旧 v1 方向重新归类（职教旧大类 → 新方向；初中天文与地球/计算机与逻辑 → 地理/信息科技）。
        assertEquals("junior-earth", p("junior-earth-day-night-time-zones").clusterId)
        assertEquals("地理", catalog.cluster(p("junior-earth-day-night-time-zones").clusterId)?.title)
        assertEquals("junior-tech", p("junior-tech-internet-ip").clusterId)
        assertEquals("信息科技", catalog.cluster("junior-tech")?.title)
        assertEquals("voc-elec", p("voc-electrical-safety").clusterId)
        assertEquals("voc-acct", p("voc-business-bookkeeping").clusterId)
        assertEquals("voc-data", p("voc-it-pivot-table").clusterId)
        assertEquals("voc-hotel", p("voc-tourism-check-in").clusterId)
        assertEquals("v1-data", p("voc-it-pivot-table").groupId)
        assertEquals("v1-acct", p("voc-business-bookkeeping").groupId)
        assertEquals("v1-elec", p("voc-electrical-safety").groupId)
        assertEquals("v1-hotel", p("voc-tourism-check-in").groupId)

        // 旧大学 32 点：全部隐藏、仅发现卡数据；按标题/继承映射到新方向。
        val hidden = catalog.points.filter { !it.mapVisible }
        assertEquals(32, hidden.size)
        assertTrue(hidden.all { it.layer == "legacy" && it.cardId.isNotBlank() && it.cardId == it.id })
        assertEquals("uni-mechanical", p("uni-physics-kinematics-dynamics").clusterId)
        assertEquals("uni-ee", p("uni-physics-circuit-analysis").clusterId)
        assertEquals("uni-mechanical", p("uni-physics-stress-strain").clusterId)
        assertEquals("uni-materials", p("uni-physics-thermodynamics-entropy").clusterId)
        assertEquals("uni-accounting", p("uni-economics-accounting-bookkeeping").clusterId)
        assertEquals("uni-finance", p("uni-economics-corporate-finance").clusterId)
        assertEquals("uni-economics", p("economics-opportunity-cost").clusterId)
        assertEquals("uni-math", p("math-bayes").clusterId)
        assertFalse(p("math-bayes").mapVisible)
        // 旧大学簇 id 沿用者（uni-math 等）不重复创建，分类数固定为 16。
        assertEquals(16, catalog.clustersFor("university").size)

        // 旧发现卡 128 张：全部能由点 cardId 解析；subjectLabel / seedClusterId 指向新分类。
        val cards = catalog.cards
        assertEquals(128, cards.size)
        assertEquals(128, cards.map { it.id }.toSet().size)
        for (card in cards) {
            val point = catalog.pointByCardId(card.id)
            assertNotNull("${card.id} 应能绑定旧点", point)
            val cluster = catalog.cluster(point!!.clusterId)
            assertNotNull("${card.id} 分类存在", cluster)
            assertEquals("${card.id} seedClusterId 应指向新分类", cluster!!.id, card.seedClusterId)
            assertEquals("${card.id} subjectLabel 应为新分类标题", cluster.title, card.subjectLabel)
            assertEquals("${card.id} 点标题与卡标题一致", point.title, card.title)
            assertEquals("${card.id} 卡分类兼容旧枚举", true, DiscoverCategory.entries.any { it.id == card.category.id })
            assertFalse("${card.id} 非 AI 卡", card.isAi)
        }
        // 旧卡示例：跨分类迁移后的标签。
        assertEquals("地理", catalog.card("earth-moon-phases")?.subjectLabel)
        assertEquals("电子信息", catalog.card("uni-physics-circuit-analysis")?.subjectLabel)
        assertEquals("会计与财务管理", catalog.card("uni-economics-accounting-bookkeeping")?.subjectLabel)
        assertEquals("大数据技术", catalog.card("voc-it-pivot-table")?.subjectLabel)
        assertEquals("voc-data", catalog.card("voc-it-pivot-table")?.seedClusterId)
        assertEquals(128, catalog.points.count { it.cardId.isNotBlank() })
    }

    @Test
    fun `recommended and base card helpers keep 56 and 72 and respect stage and direction scope`() {
        assertEquals(56, catalog.points.count { it.recommended })
        assertEquals(72, catalog.points.count { !it.recommended && it.cardId.isNotBlank() })
        val expected = mapOf(
            "junior" to (16 to 19),
            "senior" to (16 to 20),
            "university" to (12 to 20),
            "vocational" to (12 to 13),
        )
        for ((stage, pair) in expected) {
            val (rec, base) = pair
            assertEquals("$stage 推荐卡", rec, catalog.recommendedCards(stage).size)
            assertEquals("$stage 基础卡", base, catalog.baseCards(stage).size)
        }
        // 旧卡总数更直接的断言：全学段合计 = 128。
        val allCards = catalog.stages.flatMap { s -> catalog.recommendedCards(s.id) + catalog.baseCards(s.id) }
        assertEquals(128, allCards.size)
        assertEquals(128, allCards.map { it.id }.toSet().size)

        val mathRec = catalog.recommendedCards("junior", setOf("junior-math"))
        assertEquals(listOf("二元一次方程组", "反比例函数"), mathRec.map { it.title })
        assertTrue(mathRec.all { it.seedClusterId == "junior-math" })
        val mathBase = catalog.baseCards("junior", setOf("junior-math"))
        assertEquals(listOf("全等三角形", "勾股定理"), mathBase.map { it.title }.sorted())
        assertTrue(mathBase.any { it.id == "math-pythagorean" })

        // 旧大学隐藏点仍计入发现卡；新方向分类下旧卡按新分类归属。
        assertEquals(12, catalog.recommendedCards("university").size)
        assertEquals(20, catalog.baseCards("university").size)
        val accountingBase = catalog.baseCards("university", setOf("uni-accounting"))
        assertTrue(accountingBase.any { it.id == "uni-economics-accounting-bookkeeping" })
        assertTrue(accountingBase.all { it.seedClusterId == "uni-accounting" })
        // 只有新知识点、没有旧卡的分类：推荐/基础卡为空。
        assertTrue(catalog.recommendedCards("junior", setOf("junior-chinese")).isEmpty())
        assertTrue(catalog.baseCards("junior", setOf("junior-chinese")).isEmpty())
        assertTrue(catalog.cardsForCluster("voc-jobs").isEmpty())

        // 学段/方向辅助：新点计入云图，旧隐藏大学点不计入；跨学段方向过滤为空。
        assertEquals(1_173, catalog.pointsForStage("junior").size)
        assertEquals(602, catalog.pointsForStage("senior").size)
        assertEquals(957, catalog.pointsForStage("university").size)
        assertEquals(441, catalog.pointsForStage("vocational").size)
        assertEquals(122, catalog.pointsForStage("junior", setOf("junior-math")).size) // v1 4 + ext 16 + jfine 102
        assertTrue(catalog.pointsForStage("junior", setOf("senior-math")).isEmpty())
        assertTrue(catalog.clustersFor("senior", setOf("senior-math")).all { it.id == "senior-math" })
        assertEquals("2027-01-01", catalog.publishedAt)
    }

    @Test
    fun `three-level groups are contiguous titled and total 416 across stages`() {
        val expectedGroups = mapOf("junior" to 142, "senior" to 120, "university" to 67, "vocational" to 87)
        val actual = HashMap<String, Int>()
        for (cluster in catalog.clusters) {
            val allPoints = catalog.pointsForCluster(cluster.id)
            assertEquals("${cluster.id} 全量点 sortOrder 连续", (1..allPoints.size).toList(), allPoints.map { it.sortOrder })
            val points = allPoints.filter { it.mapVisible }
            if (points.isEmpty()) continue
            val groupIds = points.map { it.groupId }
            val runs = groupIds.fold(mutableListOf<String>()) { acc, gid -> if (acc.lastOrNull() != gid) acc += gid; acc }
            assertEquals("${cluster.id} 每个分组应只出现一个连续段", groupIds.distinct().size, runs.size)
            for (gid in runs) {
                val members = points.filter { it.groupId == gid }
                fun idx(id: String) = points.indexOfFirst { it.id == id }
                val indices = members.map { idx(it.id) }
                assertEquals("${cluster.id} 组 $gid 内点应连续", indices.max() - indices.min() + 1, members.size)
                assertEquals("${cluster.id} 组 $gid 标题一致", 1, members.map { it.groupTitle }.toSet().size)
                assertTrue("${cluster.id} 组 $gid 标题非空", members.first().groupTitle.isNotBlank())
            }
            actual[cluster.stageId] = (actual[cluster.stageId] ?: 0) + runs.size
        }
        assertEquals(expectedGroups, actual)
        assertEquals(416, actual.values.sum())

        // 初中：v1 基础锚点组 + jext 锚点组（含 jfine 细点）。
        assertEquals("v1:junior-math", p("junior-math-linear-system").groupId)
        assertEquals("jext-chinese-pronunciation", p("jext-chinese-pronunciation").groupId)
        assertEquals("jext-chinese-pronunciation", p("jfine-chinese-pronunciation-01").groupId)
        assertEquals("字音字形与书写规范", p("jfine-chinese-pronunciation-01").groupTitle)
        assertEquals("字音字形与书写规范", p("jext-chinese-pronunciation").groupTitle)
        assertEquals("junior-chinese", p("jfine-chinese-pronunciation-01").clusterId)

        // 高中：gext/gks 同模块合并；gks-tech 归入 senior-tech 的两个模块。
        assertEquals("senior-chinese", p("gks-chinese-info-concept-screening").clusterId)
        assertEquals("现代文阅读", p("gks-chinese-info-concept-screening").groupTitle)
        assertEquals("现代文阅读", p("gext-chinese-info-reading").groupTitle)
        assertEquals("senior-chinese::现代文阅读", p("gks-chinese-info-concept-screening").groupId)
        assertEquals("senior-chinese::现代文阅读", p("gext-chinese-info-reading").groupId)
        assertEquals("senior-geography", p("gext-geography-earth-motion").clusterId)
        assertEquals("自然地理", p("gext-geography-earth-motion").groupTitle)
        assertEquals("senior-tech", p("gks-tech-data-info").clusterId)
        assertEquals("数据、算法与程序", p("gks-tech-data-info").groupTitle)
        assertEquals("senior-tech::数据、算法与程序", p("gks-tech-data-info").groupId)
        assertEquals(1, catalog.clusters.filter { it.id == "senior-tech" }.size)

        // 大学：分组 = 课程（67 课 → 67 组）；职教：课程组 + 12 个岗位族；岗位独立在 voc-jobs。
        val uniGroups = catalog.mapPointsForClusters(catalog.clustersFor("university").map { it.id }).map { it.groupId }.distinct()
        assertEquals(67, uniGroups.size)
        val pMath = p("math-calculus-01")
        assertEquals("uni-math", pMath.clusterId)
        assertEquals("restructure", pMath.layer)
        assertTrue(pMath.groupId.isNotBlank())
        assertTrue(pMath.groupTitle.isNotBlank())
        val pV2 = p("v2-acct-basic-01")
        assertEquals("voc-acct", pV2.clusterId)
        assertEquals("acct-basic", pV2.groupId)
        assertEquals("基础会计", pV2.groupTitle)
        assertEquals("v2", pV2.layer)
        val pJob = p("job-soft-backend")
        assertEquals("voc-jobs", pJob.clusterId)
        assertEquals("fam-software", pJob.groupId)
        assertEquals("互联网与软件", pJob.groupTitle)
        assertEquals("job", pJob.layer)
        assertEquals("v1-elec", p("voc-electrical-safety").groupId)
        assertEquals("软件技术", catalog.cluster("voc-soft")?.title)
    }

    @Test
    fun `bank details are carried for every layer without fabricated fields`() {
        val visible = catalog.points.filter { it.mapVisible }
        val ext = visible.filter { it.layer == "ext" }
        val gext = visible.filter { it.layer == "gext" }
        val jfine = visible.filter { it.layer == "jfine" }
        val gks = visible.filter { it.layer == "gks" }
        val uni = visible.filter { it.layer == "restructure" }
        val v2 = visible.filter { it.layer == "v2" }
        val jobs = visible.filter { it.layer == "job" }
        val legacy = catalog.points.filter { it.layer == "legacy" }

        assertTrue("ext 应有考查范围/要点/不考范围", ext.all { it.detail.scope.isNotBlank() && it.detail.keyPoints.isNotEmpty() && it.detail.avoid.isNotBlank() })
        assertTrue("gext 应有范围/要点/考试聚焦/不考范围", gext.all { it.detail.scope.isNotBlank() && it.detail.keyPoints.isNotEmpty() && it.detail.examFocus.isNotBlank() && it.detail.avoid.isNotBlank() })
        assertTrue("jfine 应有要点/聚焦/误区/年级/领域", jfine.all { it.detail.keyPoints.isNotEmpty() && it.detail.examFocus.isNotBlank() && it.detail.commonMistakes.isNotEmpty() && it.detail.grades.isNotEmpty() && it.detail.domain.isNotBlank() })
        assertTrue("gks 应有课标要求/知识讲解/聚焦/边界", gks.all { it.detail.contentRequirements.isNotEmpty() && it.detail.knowledge.isNotEmpty() && it.detail.examFocus.isNotBlank() && it.detail.boundary.isNotBlank() })
        assertTrue("gks 应有课标索引", gks.all { it.detail.curriculumRef.isNotBlank() })
        assertTrue("大学重构点应有范围/要点", uni.all { it.detail.scope.isNotBlank() && it.detail.keyPoints.isNotEmpty() })
        assertTrue("大学重构点应有映射说明", uni.any { it.detail.mappingNote.isNotBlank() })
        assertTrue("职教 v2 应有考查范围/配套题数/派生摘要", v2.all { it.detail.scope.isNotBlank() && it.detail.sourceNote.contains("题") && it.summary.isNotBlank() })
        assertTrue("岗位应有画像/关联课程/摘要/来源补充", jobs.all { it.detail.jobProfile.isNotEmpty() && it.detail.mappedCourses.isNotEmpty() && it.summary.isNotBlank() && it.detail.sourceNote.isNotBlank() })
        assertTrue("旧大学隐藏点详情为空（正文由旧卡承担）", legacy.all { !it.detail.hasContent() })

        // 样例逐项核对。
        val jext = p("jext-chinese-pronunciation")
        assertEquals("ext", jext.layer)
        assertEquals("junior-chinese", jext.clusterId)
        assertTrue(jext.detail.scope.contains("现代汉语规范读音"))
        assertEquals(4, jext.detail.keyPoints.size)
        assertTrue(jext.detail.avoid.isNotBlank())

        val jf = p("jfine-chinese-pronunciation-01")
        assertEquals("jfine", jf.layer)
        assertEquals("多音字的语境辨读", jf.title)
        assertEquals("jext-chinese-pronunciation", jf.groupId)
        assertTrue(jf.summary.isNotBlank())
        assertTrue(jf.detail.keyPoints.isNotEmpty())
        assertTrue(jf.detail.examFocus.isNotBlank())
        assertTrue(jf.detail.commonMistakes.isNotEmpty())
        assertEquals(listOf("七年级", "八年级", "九年级"), jf.detail.grades)
        assertTrue("jfine 应保留源别名", jf.aliases.isNotEmpty())

        val gextPoint = p("gext-geography-earth-motion")
        assertEquals("gext", gextPoint.layer)
        assertEquals("senior-geography", gextPoint.clusterId)
        assertEquals("自然地理", gextPoint.groupTitle)
        assertTrue(gextPoint.detail.scope.isNotBlank())
        assertTrue(gextPoint.detail.keyPoints.isNotEmpty())
        assertTrue(gextPoint.detail.examFocus.isNotBlank())

        val gksPoint = p("gks-chinese-info-concept-screening")
        assertEquals("gks", gksPoint.layer)
        assertTrue(gksPoint.summary.isNotBlank())
        assertTrue(gksPoint.detail.contentRequirements.isNotEmpty())
        assertTrue(gksPoint.detail.knowledge.isNotEmpty())
        assertTrue(gksPoint.detail.knowledge.any { it.bullets.isNotEmpty() })
        assertTrue(gksPoint.detail.curriculumRef.contains("学习任务群"))
        assertTrue(gksPoint.detail.formulas.isNotEmpty() || gksPoint.detail.methods.isNotEmpty() || gksPoint.detail.boundary.isNotBlank())
        // gks-tech（新纳入的计算机与逻辑知识层）也有完整字段。
        val tech = p("gks-tech-data-info")
        assertEquals("senior-tech", tech.clusterId)
        assertEquals("gks", tech.layer)
        assertTrue(tech.detail.knowledge.isNotEmpty())

        val uniPoint = p("math-calculus-01")
        assertTrue(uniPoint.detail.scope.contains("极限"))
        assertTrue(uniPoint.detail.keyPoints.isNotEmpty())
        assertTrue(uniPoint.detail.mappingNote.isNotBlank())

        val vocPoint = p("v2-acct-basic-01")
        assertEquals("会计概念、职能与基本假设", vocPoint.title)
        assertEquals("《基础会计》第1章 · 大数据与会计", vocPoint.summary)
        assertTrue(vocPoint.detail.sourceNote.contains("4"))
        assertTrue(vocPoint.detail.scope.contains("考查范围") || vocPoint.detail.scope.contains("会计概念"))

        val job = p("job-soft-backend")
        assertEquals("后端开发工程师（Python）", job.title)
        assertEquals("job-soft-backend", job.id)
        assertEquals(listOf("程序设计基础（Python）", "数据库应用", "Web前端开发"), job.detail.mappedCourses)
        assertEquals("互联网与软件 · 软件技术方向", job.detail.sourceNote)
        assertTrue(job.detail.jobProfile.any { it.label == "岗位职责" && it.value.isNotBlank() })
        assertTrue(job.summary.isNotBlank())
    }

    @Test
    fun `tree attribution links connect only jfine to anchors and gks to gext within the same cluster`() {
        val links = catalog.links
        assertEquals(1_425, links.size)
        assertEquals(1_004, links.count { it.type == "anchor" })
        assertEquals(421, links.count { it.type == "relatedGext" })
        assertEquals("links 不允许重复", links.size, links.map { it.from to it.to }.toSet().size)
        assertTrue("links 不允许自环", links.none { it.from == it.to })
        val byId = catalog.points.associateBy { it.id }
        for (link in links) {
            val from = byId[link.from]
            val to = byId[link.to]
            assertNotNull("${link.from} 存在", from)
            assertNotNull("${link.to} 存在", to)
            assertEquals("归属连线两端应同属一个分类", from!!.clusterId, to!!.clusterId)
            assertTrue("两端都应进入云图", from.mapVisible && to.mapVisible)
            when (link.type) {
                "anchor" -> {
                    assertEquals("anchor 起点应为 jfine", "jfine", from.layer)
                    assertEquals("anchor 终点应为 ext 锚点", "ext", to.layer)
                    assertEquals("jfine 的 groupId 应指向锚点", to.id, from.groupId)
                    assertEquals("锚点自己成组", to.id, to.groupId)
                    assertEquals("细点组标题应为锚点标题", to.title, from.groupTitle)
                }
                "relatedGext" -> {
                    assertEquals("relatedGext 起点应为 gks", "gks", from.layer)
                    assertEquals("relatedGext 终点应为 gext", "gext", to.layer)
                }
                else -> error("未知归属连线类型 ${link.type}")
            }
        }
        // jfine：1,004 个细点每个恰好 1 条 → 锚点；gks：381 个知识层点有 1+ 条 → gext（共 421 条；gks-tech 8 点无对应 gext）。
        val jfine = catalog.points.filter { it.layer == "jfine" }
        assertEquals(1_004, jfine.size)
        assertTrue(jfine.all { catalog.linksFrom(it.id).size == 1 })
        val gks = catalog.points.filter { it.layer == "gks" }
        assertEquals(404, gks.size)
        val gksWithLinks = gks.filter { catalog.linksFrom(it.id).isNotEmpty() }
        assertEquals(381, gksWithLinks.size)
        assertEquals(421, gksWithLinks.sumOf { catalog.linksFrom(it.id).size })
        assertTrue(catalog.linksFrom("gks-tech-data-info").isEmpty())
        // 非 jfine / 非 gks 不发归属连线（语义关系图不进入内置目录）。
        val nonAttr = catalog.points.filter { it.layer != "jfine" && it.layer != "gks" }
        assertTrue(nonAttr.all { catalog.linksFrom(it.id).isEmpty() })
        // 旧 v1 点无归属连线；岗位也不通过 links 连课程（详情展示关联课程）。
        assertTrue(catalog.points.filter { it.layer == "v1" || it.layer == "job" }.all { catalog.linksFrom(it.id).isEmpty() })
        assertTrue("linksFrom 未知 id 返回空", catalog.linksFrom("not-exist").isEmpty())
    }
}
