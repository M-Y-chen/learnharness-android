package com.mychen.learnharness.data.seed

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCatalogCodec
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.domain.seed.SeedPoint
import com.mychen.learnharness.domain.seed.SeedStage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * 种子内容库加载（2.0.0 / 内容 v4）：
 *  - 内置快照 v4 直接可用（三层分组 + 详情 + 归属连线），离线零等待；
 *  - 远端仍是 v3 结构：低版本旧 App 仍可按旧列拉取；当前 v4 内置/缓存不会被远端旧结构覆盖；
 *  - 旧 v3 缓存/远端 JSON 缺新字段时按默认值安全解析（云图回落旧关联簇逻辑）；
 *  - 缓存与内置快照取版本更高者；失败/不完整保留旧快照且不写缓存。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SeedCatalogStoreTest {

    private val app: Context get() = ApplicationProvider.getApplicationContext()
    private val cacheFile: File get() = File(File(app.filesDir, SeedCatalogStore.CACHE_DIR), SeedCatalogStore.CACHE_FILE)

    @Before
    fun cleanCache() {
        cacheFile.delete()
        cacheFile.parentFile?.delete()
    }

    private fun bundled(): SeedCatalog = SeedCatalogStore(app).loadBundled()!!

    /** 旧 v3 时代的轻量目录夹具：只有两层旧字段，用来验证旧远端/旧缓存兼容与 v4 内建不被覆盖。 */
    private fun legacyCatalog(version: Int = 3, publishedAt: String = "2027-01-01"): SeedCatalog = SeedCatalog(
        version = version,
        publishedAt = publishedAt,
        stages = listOf(SeedStage("junior", "初中", "初中内容", 1)),
        clusters = listOf(
            SeedCluster("junior-math", "junior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
            SeedCluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, "#5B9CF6", 2),
        ),
        points = listOf(
            SeedPoint(
                id = "jm-1", clusterId = "junior-math", cardId = "jm-1", title = "二元一次方程组",
                summary = "通过消元把二元化为一元。", aliases = listOf("消元法", "代入消元"),
                relatedPointIds = listOf("jm-2"), constellationName = "几何证明",
                level = DiscoverLevel.BASIC, recommended = true, sortOrder = 1,
            ),
            SeedPoint(
                id = "jp-1", clusterId = "junior-physics", cardId = "jp-1", title = "密度与物质鉴别",
                summary = "密度是物质的一种特性。", aliases = listOf("密度"),
                relatedPointIds = listOf("jm-2"), constellationName = "质量与惯性",
                level = DiscoverLevel.ADVANCED, recommended = false, sortOrder = 1,
            ),
        ),
        cards = listOf(
            DiscoverCard(
                id = "jm-1", title = "二元一次方程组", summary = "导语", body = "卡片正文一",
                category = DiscoverCategory.MATH, level = DiscoverLevel.BASIC, tags = listOf("方程"),
                art = DiscoverArt.TRIANGLE, readMinutes = 2, isAi = false, basis = null,
                subjectLabel = "数学", seedClusterId = "junior-math",
            ),
            DiscoverCard(
                id = "jp-1", title = "密度与物质鉴别", summary = "导语2", body = "卡片正文二",
                category = DiscoverCategory.PHYSICS, level = DiscoverLevel.ADVANCED, tags = listOf("密度"),
                art = DiscoverArt.FORCE, readMinutes = 3, isAi = false, basis = null,
                subjectLabel = "物理", seedClusterId = "junior-physics",
            ),
        ),
    )

    /**
     * 把旧结构目录拆成 Supabase 4 张表的 PostgREST 行格式（按 App 实际查询的 v3 列名）。
     * [includeConstellationName] = false 模拟 v2 旧服务端：seed_points 尚无 constellation_name 列。
     */
    private fun remoteResponses(
        catalog: SeedCatalog,
        version: Int = 3,
        includeConstellationName: Boolean = true,
    ): Map<String, String> {
        val meta = buildJsonArray {
            addJsonObject {
                put("version", version)
                put("published_at", "2027-01-01T00:00:00+08:00")
            }
        }.toString()
        val stages = buildJsonArray {
            catalog.stages.forEach { s ->
                addJsonObject {
                    put("id", s.id)
                    put("title", s.title)
                    put("description", s.description)
                    put("sort_order", s.sortOrder)
                }
            }
        }.toString()
        // 模拟真实 PostgREST `order=sort_order.asc`：按全局 sort_order 返回，各学段/星系交错，
        // 并不按「学段 → 星系」分组；App 必须自行重排成快照顺序（否则跨学段/星系顺序错乱）。
        val clusters = buildJsonArray {
            catalog.clusters.sortedWith(compareBy({ it.sortOrder }, { it.stageId }, { it.id })).forEach { c ->
                addJsonObject {
                    put("id", c.id)
                    put("stage_id", c.stageId)
                    put("title", c.title)
                    put("category", c.category.id)
                    put("color", c.color)
                    put("sort_order", c.sortOrder)
                }
            }
        }.toString()
        val points = buildJsonArray {
            catalog.points.sortedWith(compareBy({ it.sortOrder }, { it.clusterId }, { it.id })).forEach { p ->
                addJsonObject {
                    put("id", p.id)
                    put("cluster_id", p.clusterId)
                    put("card_id", p.cardId)
                    put("title", p.title)
                    put("summary", p.summary)
                    put("aliases", buildJsonArray { p.aliases.forEach { add(it) } })
                    put("related_point_ids", buildJsonArray { p.relatedPointIds.forEach { add(it) } })
                    if (includeConstellationName) put("constellation_name", p.constellationName)
                    put("level", if (p.level == DiscoverLevel.ADVANCED) "advanced" else "basic")
                    put("recommended", p.recommended)
                    put("sort_order", p.sortOrder)
                }
            }
        }.toString()
        val cards = buildJsonArray {
            catalog.cards.forEach { c ->
                addJsonObject {
                    put("id", c.id)
                    put("title", c.title)
                    put("summary", c.summary)
                    put("body", c.body)
                    put("category", c.category.id)
                    put("level", if (c.level == DiscoverLevel.ADVANCED) "advanced" else "basic")
                    put("tags", buildJsonArray { c.tags.forEach { add(it) } })
                    put("art", c.art.key)
                    put("read_minutes", c.readMinutes)
                    put("subject_label", c.subjectLabel ?: "")
                    put("seed_cluster_id", c.seedClusterId ?: "")
                }
            }
        }.toString()
        return mapOf(
            "content_meta" to meta,
            "seed_stages" to stages,
            "seed_clusters" to clusters,
            "seed_points" to points,
            "seed_cards" to cards,
        )
    }

    private fun storeWith(
        responses: Map<String, String>,
        requested: MutableList<String> = mutableListOf(),
        config: SupabaseConfig = SupabaseConfig("https://example.supabase.co", "anon-test"),
    ) = SeedCatalogStore(app, config) { url ->
        requested += url
        responses.entries.firstOrNull { url.contains(it.key) }?.value
    }

    private fun legacyCacheJson(version: Int): String = """
        {
          "version": $version,
          "publishedAt": "2027-01-01",
          "stages": [{"id":"junior","title":"初中","description":"初中内容","sortOrder":1}],
          "clusters": [
            {"id":"junior-math","stageId":"junior","title":"数学","category":"math","color":"#E6B450","sortOrder":1}
          ],
          "points": [
            {"id":"jm-1","clusterId":"junior-math","cardId":"jm-1","title":"二元一次方程组","summary":"旧缓存简介",
             "aliases":["消元法"],"relatedPointIds":[],"constellationName":"几何证明","level":"basic","recommended":true,"sortOrder":1}
          ],
          "cards": [
            {"id":"jm-1","title":"二元一次方程组","summary":"导语","body":"旧缓存卡片正文","category":"math","level":"basic",
             "tags":["方程"],"art":"probability","readMinutes":2,"isAi":false,"subjectLabel":"数学","seedClusterId":"junior-math"}
          ]
        }
    """.trimIndent()

    @Test
    fun `bundled v4 snapshot loads without network and falls back when remote is unconfigured`() {
        val hits = mutableListOf<String>()
        val store = SeedCatalogStore(app, SupabaseConfig("", "")) { url ->
            hits += url
            error("不应发起网络请求")
        }
        val catalog = store.loadBundled()
        assertNotNull(catalog)
        assertEquals(4, catalog!!.version)
        assertEquals("2027-01-01", catalog.publishedAt)
        assertEquals(4, catalog.stages.size)
        assertEquals(63, catalog.clusters.size)
        assertEquals(3_205, catalog.points.size)
        assertEquals(3_173, catalog.points.count { it.mapVisible })
        assertEquals(128, catalog.cards.size)
        assertEquals(1_425, catalog.links.size)
        assertEquals(0, catalog.points.count { it.constellationName.isNotEmpty() })
        assertTrue("v4 新字段应可用（分组/详情）", catalog.points.any { it.groupTitle.isNotBlank() && it.detail.hasContent() })
        assertNull("未配置 Supabase 时跳过远程刷新", store.refreshRemote(4))
        assertNull("旧版本调用也不应联网（未配置）", store.refreshRemote(2))
        assertTrue("未配置时不应调用 fetch", hits.isEmpty())
        assertEquals(4, store.loadInitial()?.version)
    }

    @Test
    fun `remote v3 refresh still works for legacy app then v4 guard blocks downgrade`() {
        val local = legacyCatalog(version = 3)
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(local.copy(version = 3), version = 3), req)

        // 旧 App（当前 v2）：远端 v3 应拉取并按旧列解析。
        val refreshed = store.refreshRemote(2)
        assertNotNull("版本更高且远端为 v3 结构时应拉取", refreshed)
        assertEquals(3, refreshed!!.version)
        assertEquals("2027-01-01T00:00:00+08:00", refreshed.publishedAt)
        assertEquals(1, refreshed.stages.size)
        assertEquals(listOf("junior-math", "junior-physics"), refreshed.clusters.map { it.id })
        assertEquals(listOf("jm-1", "jp-1"), refreshed.points.map { it.id })
        assertEquals(listOf("jm-1", "jp-1"), refreshed.cards.map { it.id })
        assertEquals(listOf("几何证明", "质量与惯性"), refreshed.points.map { it.constellationName })
        assertEquals(listOf(listOf("jm-2"), listOf("jm-2")), refreshed.points.map { it.relatedPointIds })
        // 旧远端没有 v4 字段：按默认值解析（全部可见、分组/详情/连线为空），不会伪造 v4 内容。
        assertTrue(refreshed.points.all { it.mapVisible })
        assertTrue(refreshed.points.all { it.groupId.isEmpty() && it.groupTitle.isEmpty() })
        assertTrue(refreshed.points.all { !it.detail.hasContent() })
        assertTrue(refreshed.links.isEmpty())
        assertTrue("应请求 content_meta 与四张内容表", req.any { it.contains("content_meta") } && req.any { it.contains("seed_cards") })
        assertTrue("点查询应带 constellation_name", req.any { it.contains("seed_points") && it.contains("constellation_name") })

        // 写缓存；旧缓存 v3 低于内置 v4 → 启动仍用内置 v4。
        val cache = store.loadCache()
        assertNotNull("旧 App 应写入本机缓存", cache)
        assertEquals(3, cache!!.version)
        assertEquals(2, cache.points.size)
        assertEquals("几何证明", cache.points.first().constellationName)
        assertEquals("内置 v4 高于旧 v3 缓存：启动用内置", 4, store.loadInitial()?.version)

        // 2.0.0：当前 v4 即使远端未来发布更高版本号，也不会用旧 v3 结构覆盖（远端扩展 schema 前）。
        req.clear()
        val newerRemote = storeWith(remoteResponses(local.copy(version = 9), version = 9), req)
        assertNull("v4 当前版本不再拉取 v3 结构远端", newerRemote.refreshRemote(4))
        assertTrue("v4 guard 应直接返回，不发起请求", req.isEmpty())
    }

    @Test
    fun `legacy server payload without constellation_name still loads with empty names`() {
        val local = legacyCatalog(version = 3)
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(local, version = 3, includeConstellationName = false), req)

        val refreshed = store.refreshRemote(2)
        assertNotNull("旧结构（缺列）仍应拉取成功", refreshed)
        assertEquals(3, refreshed!!.version)
        assertEquals(2, refreshed.points.size)
        assertTrue("缺少 constellation_name 时默认为空", refreshed.points.all { it.constellationName.isEmpty() })
        assertEquals(listOf(listOf("jm-2"), listOf("jm-2")), refreshed.points.map { it.relatedPointIds })
        assertTrue("查询仍应请求 constellation_name（服务端可缺列）", req.any { it.contains("seed_points") && it.contains("constellation_name") })
        val cache = store.loadCache()
        assertNotNull("旧结构内容也应写入缓存", cache)
        assertEquals(3, cache!!.version)
        assertTrue(cache.points.all { it.constellationName.isEmpty() })
    }

    @Test
    fun `legacy cached json without v4 fields deserializes with safe defaults`() {
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(legacyCacheJson(version = 3), Charsets.UTF_8)
        val store = SeedCatalogStore(app)
        val oldCache = store.loadCache()
        assertNotNull("旧版 v3 缓存应能解析", oldCache)
        assertEquals(3, oldCache!!.version)
        assertEquals(1, oldCache.points.size)
        val oldPoint = oldCache.points.single()
        assertEquals("几何证明", oldPoint.constellationName)
        assertEquals("旧缓存简介", oldPoint.summary)
        // v4 字段缺省：全部可见、无分组、无详情、无归属连线。
        assertTrue(oldPoint.mapVisible)
        assertEquals("", oldPoint.layer)
        assertEquals("", oldPoint.groupId)
        assertEquals("", oldPoint.groupTitle)
        assertFalse(oldPoint.detail.hasContent())
        assertTrue(oldCache.links.isEmpty())
        assertEquals(listOf("jm-1"), oldCache.cards.map { it.id })
        assertEquals("旧 v3 缓存低于内置 v4：仍用内置", 4, store.loadInitial()?.version)

        // 带完整 v4 字段的更高版本缓存：优先使用缓存，字段完整往返。
        val upgraded = bundled().copy(version = 5)
        cacheFile.writeText(SeedCatalogCodec.encode(upgraded), Charsets.UTF_8)
        val newer = store.loadInitial()
        assertNotNull(newer)
        assertEquals(5, newer!!.version)
        assertEquals(3_205, newer.points.size)
        assertEquals(1_425, newer.links.size)
        assertTrue(newer.points.any { it.groupTitle.isNotBlank() && it.detail.hasContent() })
    }

    @Test
    fun `same or older remote version skips content tables`() {
        val local = legacyCatalog(version = 3)
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(local, version = 3), req)
        assertNull("远程版本与当前相同时不更新", store.refreshRemote(3))
        assertTrue("只应请求 content_meta", req.all { it.contains("content_meta") })

        req.clear()
        val older = storeWith(remoteResponses(local, version = 2), req)
        assertNull("远程版本更旧时不更新", older.refreshRemote(3))
        assertTrue(req.all { it.contains("content_meta") })
        assertNull("不能读取到缓存时保持内置快照", older.loadCache())
    }

    @Test
    fun `incomplete or failing remote keeps existing snapshot and does not write cache`() {
        val local = legacyCatalog(version = 3)
        val missingCards = remoteResponses(local, version = 3) - "seed_cards"
        val store = storeWith(missingCards)
        assertNull("内容表不完整应放弃本次更新", store.refreshRemote(2))
        assertNull("失败时不应写缓存", store.loadCache())
        assertEquals("内置 v4 仍可用", 4, store.loadInitial()?.version)

        val throwing = SeedCatalogStore(
            app,
            SupabaseConfig("https://example.supabase.co", "anon-test"),
        ) { throw IllegalStateException("offline") }
        assertNull("网络异常静默失败", throwing.refreshRemote(2))
        assertEquals(4, throwing.loadInitial()?.version)
    }

    @Test
    fun `initial load prefers whichever of bundled and cache has higher version`() {
        val local = bundled()
        // 低版本缓存（0）：仍用内置快照 v4。
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(SeedCatalogCodec.encode(local.copy(version = 0)), Charsets.UTF_8)
        val store = SeedCatalogStore(app)
        assertEquals(4, store.loadInitial()?.version)

        // 更高版本缓存（6）：优先缓存。
        cacheFile.writeText(SeedCatalogCodec.encode(local.copy(version = 6)), Charsets.UTF_8)
        assertEquals(6, store.loadInitial()?.version)
    }
}
