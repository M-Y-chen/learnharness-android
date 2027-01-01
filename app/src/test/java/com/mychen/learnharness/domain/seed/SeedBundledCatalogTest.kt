package com.mychen.learnharness.domain.seed

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.data.seed.SeedCatalogStore
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 内置种子快照校验（真实 assets/seed/seed_catalog.json）：4 学段 / 28 星系 / 128 点卡 / 推荐 56 / 基础 72。
 * 确保 1.9.4 内容与 Supabase 内容库同版（version=2，含星图关联）且字段完整。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SeedBundledCatalogTest {

    private val app: Context get() = ApplicationProvider.getApplicationContext()
    private val catalog: SeedCatalog by lazy { SeedCatalogStore(app).loadBundled()!! }

    private val classicIds = setOf(
        "math-pythagorean", "physics-newton-first", "physics-energy-conservation",
        "biology-photosynthesis", "biology-cellular-respiration",
        "chemistry-atomic-structure", "chemistry-acid-base",
        "earth-moon-phases", "earth-seasons", "earth-water-cycle", "earth-plate-tectonics",
        "math-law-of-large-numbers", "physics-electromagnetic-induction", "physics-wave-frequency",
        "biology-dna-gene", "biology-natural-selection",
        "chemistry-chemical-bond", "chemistry-periodic-law",
        "learning-forgetting-curve", "learning-spaced-repetition", "learning-deliberate-practice",
        "tech-syllogism", "tech-logical-fallacies",
        "math-bayes", "math-compound-interest",
        "economics-opportunity-cost", "economics-supply-demand", "economics-marginal-utility",
        "economics-inflation", "tech-algorithm-complexity", "learning-cognitive-load", "tech-binary",
    )

    @Test
    fun `bundled snapshot has 4 stages 28 clusters and 128 points-cards`() {
        val loaded = SeedCatalogStore(app).loadBundled()
        assertNotNull("应加载内置快照", loaded)
        assertEquals(2, catalog.version)
        assertEquals("2026-12-31", catalog.publishedAt)
        assertEquals(128, catalog.points.size)
        assertEquals(128, catalog.cards.size)

        assertEquals(listOf("junior", "senior", "university", "vocational"), catalog.stages.map { it.id })
        assertEquals(listOf("初中", "高中", "大学", "职业教育"), catalog.stages.map { it.title })
        assertEquals(listOf(1, 2, 3, 4), catalog.stages.map { it.sortOrder })
        assertTrue(catalog.stages.all { it.description.isNotBlank() })

        assertEquals(28, catalog.clusters.size)
        assertEquals(
            mapOf("junior" to 8, "senior" to 8, "university" to 6, "vocational" to 6),
            catalog.clusters.groupBy { it.stageId }.mapValues { it.value.size },
        )
        assertTrue(catalog.clusters.all { it.color.matches(Regex("#[0-9A-Fa-f]{6}")) })
    }

    @Test
    fun `classic 32 cards are placed into stage base cards and 96 new points cover every cluster`() {
        val classic = catalog.points.filter { it.id in classicIds }
        assertEquals(32, classic.size)
        assertTrue("32 张经典卡全部为 base（非推荐）", classic.none { it.recommended })
        val newPoints = catalog.points.filter { it.id !in classicIds }
        assertEquals(96, newPoints.size)
        for ((prefix, count) in mapOf("junior-" to 24, "senior-" to 24, "uni-" to 24, "voc-" to 24)) {
            assertEquals("$prefix 新点数量", count, newPoints.count { it.id.startsWith(prefix) })
        }

        // 每学段 推荐 + 基础（含经典卡）
        val expected = mapOf(
            "junior" to (35 to 16),
            "senior" to (36 to 16),
            "university" to (32 to 12),
            "vocational" to (25 to 12),
        )
        for ((stageId, pair) in expected) {
            val points = catalog.pointsForStage(stageId)
            assertEquals("$stageId 总点数", pair.first, points.size)
            assertEquals("$stageId 推荐数", pair.second, points.count { it.recommended })
            assertEquals("$stageId 推荐卡 helper", pair.second, catalog.recommendedCards(stageId).size)
            assertEquals("$stageId 基础卡 helper", pair.first - pair.second, catalog.baseCards(stageId).size)
        }
        assertEquals(56, catalog.points.count { it.recommended })
        assertEquals(72, catalog.points.count { !it.recommended })
        assertEquals(56, catalog.cards.count { c -> catalog.pointByCardId(c.id)?.recommended == true })

        // 每个星系 2 张推荐；初高中 3 个新点（+ 经典卡），大学/职教 4 个新点（+ 经典卡）。
        for (cluster in catalog.clusters) {
            val inCluster = catalog.pointsForCluster(cluster.id)
            assertEquals("${cluster.id} 每星系 2 张推荐", 2, inCluster.count { it.recommended })
            val newInCluster = inCluster.filter { it.id !in classicIds }
            assertEquals(
                "${cluster.id} 新点数",
                if (cluster.stageId == "junior" || cluster.stageId == "senior") 3 else 4,
                newInCluster.size,
            )
            assertEquals(listOf(1, 2), inCluster.filter { it.recommended }.map { it.sortOrder })
            assertEquals((1..inCluster.size).toList(), inCluster.map { it.sortOrder })
            assertEquals("${cluster.id} 推荐点排在最前", true, inCluster.filter { it.recommended }.all { it.sortOrder <= 2 })
        }
    }

    @Test
    fun `points and cards are consistent and fields are valid`() {
        val clusterById = catalog.clusters.associateBy { it.id }
        val cardById = catalog.cards.associateBy { it.id }
        val titles = catalog.points.map { it.title }
        assertEquals("点标题全库唯一", titles.size, titles.toSet().size)
        val cardIds = catalog.cards.map { it.id }
        assertEquals("卡片 id 唯一", cardIds.size, cardIds.toSet().size)

        for (p in catalog.points) {
            val cluster = clusterById[p.clusterId]
            assertNotNull("${p.id} 星系存在", cluster)
            assertEquals("${p.id} 点卡 id 一致", p.id, p.cardId)
            val c = cardById[p.cardId]
            assertNotNull("${p.id} 关联卡片存在", c)
            c!!
            assertEquals("${p.id} 卡标题与点标题一致", p.title, c.title)
            assertEquals("${p.id} 摘要一致", p.summary, c.summary)
            assertEquals("${p.id} 难度一致", p.level, c.level)
            assertEquals("${p.id} 分类一致", cluster!!.category, c.category)
            assertEquals("${p.id} subjectLabel", cluster.title, c.subjectLabel)
            assertEquals("${p.id} seedClusterId", cluster.id, c.seedClusterId)
            assertTrue("${p.id} 非 AI 卡", !c.isAi)
            assertTrue("${p.id} 标题长度", p.title.length in 2..12)
            assertTrue("${p.id} 摘要长度", p.summary.length in 16..40)
            assertTrue("${p.id} 简介非空", p.summary.isNotBlank())
            assertTrue("${p.id} 别名 1..5 个", p.aliases.size in 1..5)
            assertTrue("${p.id} 标签 2..5 个", c.tags.size in 2..5)
            assertTrue("${p.id} 阅读分钟 1..2", c.readMinutes in 1..2)
            assertTrue("${p.id} 插画合法", DiscoverArt.entries.any { it.key == c.art.key })
            assertTrue("${p.id} 分类合法", DiscoverCategory.entries.any { it.id == c.category.id })
            val bodyLen = c.body.filterNot { it.isWhitespace() }.length
            assertTrue("${p.id} 正文 140–280 字（实际 $bodyLen）", bodyLen in 140..280)
            assertEquals("${p.id} 正文 2–3 段", true, c.body.split("\n\n").size in 2..3)
            assertTrue("${p.id} 正文无 Markdown 链接", !c.body.contains("http://") && !c.body.contains("https://"))
            assertTrue("${p.id} 正文无 AI 字样", !c.body.contains("AI") && !c.body.contains("人工智能"))
            // 别名不能是另一个种子点的标题（避免自动匹配歧义）。
            for (alias in p.aliases) {
                assertTrue("${p.id} 别名过短：$alias", alias.length >= 2)
                assertTrue(
                    "${p.id} 别名「$alias」与其他点标题冲突",
                    alias == p.title || catalog.points.none { it.id != p.id && it.title == alias },
                )
            }
        }
    }

    @Test
    fun `catalog helpers filter by stage and direction`() {
        val mathOnly = catalog.recommendedCards("junior", setOf("junior-math"))
        assertEquals(2, mathOnly.size)
        assertTrue(mathOnly.all { it.seedClusterId == "junior-math" })

        // 基础卡 = 非推荐（含经典卡）；勾股定理归入初中数学基础卡。
        val baseMath = catalog.baseCards("junior", setOf("junior-math"))
        assertEquals(listOf("全等三角形", "勾股定理"), baseMath.map { it.title }.sorted())
        assertTrue(baseMath.any { it.id == "math-pythagorean" })

        // 方向过滤掉其它学科；未知方向得到空集。
        assertEquals(4, catalog.pointsForStage("junior", setOf("junior-math")).size)
        assertTrue(catalog.pointsForStage("junior", setOf("senior-math")).isEmpty())
        assertTrue(catalog.clustersFor("senior", setOf("senior-math")).all { it.id == "senior-math" })

        // 新学科标题与标签：大学 / 职教使用各自学科大类。
        assertEquals("数学与统计", catalog.cluster("uni-math")?.title)
        assertEquals("信息技术", catalog.cluster("voc-it")?.title)
        assertEquals("贝叶斯定理", catalog.card("math-bayes")?.title)
        assertEquals("university", catalog.point("math-bayes")?.clusterId?.let { catalog.cluster(it)?.stageId })
        val vocCard = catalog.cardsForCluster("voc-it").first()
        assertEquals("信息技术", catalog.subjectLabelFor(vocCard))
    }

    @Test
    fun `snapshot v2 relations form symmetric small clusters in every galaxy`() {
        // 1.9.4 v2：内容标注的主题/先修关联（经典点—经典点由构建脚本维护）——62 条边、96 点有边、32 孤立点。
        val byId = catalog.points.associateBy { it.id }
        var edges = 0
        var maxDegree = 0
        var withRelation = 0
        for (p in catalog.points) {
            val rel = p.relatedPointIds
            maxDegree = maxOf(maxDegree, rel.size)
            if (rel.isNotEmpty()) withRelation++
            assertEquals("${p.id} 关联不重复", rel.size, rel.toSet().size)
            for (rid in rel) {
                assertTrue("${p.id} 不能关联自己", rid != p.id)
                val q = byId[rid]
                assertNotNull("${p.id} 的关联点 $rid 存在", q)
                assertEquals("${p.id} 与 $rid 同星系", p.clusterId, q!!.clusterId)
                assertTrue("${p.id} ↔ $rid 应双向对称", rid in p.relatedPointIds && p.id in q.relatedPointIds)
                if (p.id < rid) edges++
            }
        }
        assertEquals(62, edges)
        assertEquals(96, withRelation)
        assertEquals(32, catalog.points.count { it.relatedPointIds.isEmpty() })
        assertEquals(2, maxDegree)

        val componentSizes = mutableListOf<Int>()
        for (cluster in catalog.clusters) {
            val nodes = catalog.pointsForCluster(cluster.id)
            val ids = nodes.map { it.id }.toSet()
            val seen = HashSet<String>()
            var hasEdge = false
            var components = 0
            for (p in nodes) {
                if (p.relatedPointIds.isNotEmpty()) hasEdge = true
                if (p.id in seen) continue
                components++
                val stack = ArrayDeque<String>()
                stack.add(p.id)
                seen.add(p.id)
                var size = 0
                while (stack.isNotEmpty()) {
                    val id = stack.removeLast()
                    size++
                    for (n in byId.getValue(id).relatedPointIds) {
                        if (n in ids && seen.add(n)) stack.add(n)
                    }
                }
                componentSizes += size
                assertTrue("${cluster.id} 簇不超过 3 点（实际 $size）", size <= 3)
            }
            assertTrue("${cluster.id} 至少 1 条关联边", hasEdge)
            if (nodes.size >= 5) {
                assertTrue("${cluster.id} 点数 ${nodes.size} 应至少 2 个簇", components >= 2)
            }
        }
        assertEquals(32, componentSizes.count { it == 1 })
        assertEquals(21, componentSizes.count { it == 2 })
        assertEquals(18, componentSizes.count { it == 3 })
        assertEquals(catalog.points.size, componentSizes.sum())
    }
}
