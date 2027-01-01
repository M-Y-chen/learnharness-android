package com.mychen.learnharness.data.seed

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCatalogCodec
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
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
 * 种子内容库加载：内置快照、缓存优先、按版本号拉取 Supabase 内容表并缓存、失败保留旧内容。
 * 用注入的假 fetch 模拟 PostgREST 响应，不访问网络。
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

    /**
     * 把快照拆成 Supabase 4 张表的 PostgREST 行格式（按 App 实际查询的列名）。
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
        // 模拟真实 PostgREST `order=sort_order.asc`：按全局 sort_order 返回，各学段的同序号星系交错，
        // 并不按「学段 → 星系」分组；App 必须自行重排成快照顺序（否则跨学段顺序错乱）。
        val clusters = buildJsonArray {
            catalog.clusters.sortedWith(compareBy({ it.sortOrder }, { it.stageId })).forEach { c ->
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
            catalog.points.sortedWith(compareBy({ it.sortOrder }, { it.clusterId })).forEach { p ->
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

    @Test
    fun `bundled snapshot loads without network and falls back when remote is unconfigured`() {
        val hits = mutableListOf<String>()
        val store = SeedCatalogStore(app, SupabaseConfig("", "")) { url ->
            hits += url
            error("不应发起网络请求")
        }
        val catalog = store.loadBundled()
        assertNotNull(catalog)
        assertEquals(3, catalog!!.version)
        assertEquals("2027-01-01", catalog.publishedAt)
        assertEquals(4, catalog.stages.size)
        assertEquals(28, catalog.clusters.size)
        assertEquals(128, catalog.points.size)
        assertEquals(128, catalog.cards.size)
        assertEquals(96, catalog.points.count { it.constellationName.isNotEmpty() })
        assertEquals(39, catalog.points.map { it.constellationName }.filter { it.isNotEmpty() }.toSet().size)
        assertNull("未配置 Supabase 时跳过远程刷新", store.refreshRemote(3))
        assertTrue("未配置时不应调用 fetch", hits.isEmpty())
        assertEquals(3, store.loadInitial()?.version)
    }

    @Test
    fun `remote refresh pulls v3 with constellation names and caches them`() {
        val local = bundled()
        // 模拟服务端发布了更新的 v3：改一个带名点的星座主题名，验证解析确实来自远程列而非本地兜底。
        val changedId = local.points.first { it.constellationName.isNotEmpty() }.id
        val remoteName = "远程星座名"
        val upstream = local.copy(
            version = 3,
            publishedAt = "2027-01-01",
            points = local.points.map { if (it.id == changedId) it.copy(constellationName = remoteName) else it },
        )
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(upstream, version = 3), req)

        // App 本地当前是 v2：远程 v3 应拉取。
        val refreshed = store.refreshRemote(2)
        assertNotNull("版本更高应拉取", refreshed)
        assertEquals(3, refreshed!!.version)
        assertEquals("2027-01-01T00:00:00+08:00", refreshed.publishedAt)
        assertEquals(4, refreshed.stages.size)
        assertEquals(28, refreshed.clusters.size)
        assertEquals(128, refreshed.points.size)
        assertEquals(128, refreshed.cards.size)
        // 学段/星系/点/卡顺序与字段必须还原成内置快照顺序（不被 PostgREST 的全局 sort_order 顺序带偏）。
        assertEquals(local.stages.map { it.id }, refreshed.stages.map { it.id })
        assertEquals(local.clusters.map { it.id }, refreshed.clusters.map { it.id })
        assertEquals(local.clusters.map { it.color }, refreshed.clusters.map { it.color })
        assertEquals(local.points.map { it.id }, refreshed.points.map { it.id })
        assertEquals(local.points.map { it.clusterId }, refreshed.points.map { it.clusterId })
        assertEquals(local.points.map { it.recommended }, refreshed.points.map { it.recommended })
        assertEquals(local.points.map { it.relatedPointIds }, refreshed.points.map { it.relatedPointIds })
        assertEquals(
            "远程 constellation_name 应映射到 SeedPoint.constellationName",
            upstream.points.map { it.constellationName },
            refreshed.points.map { it.constellationName },
        )
        assertEquals(remoteName, refreshed.points.first { it.id == changedId }.constellationName)
        assertEquals(96, refreshed.points.count { it.constellationName.isNotEmpty() })
        assertTrue("远程应带出非空关联", refreshed.points.any { it.relatedPointIds.isNotEmpty() })
        assertEquals(local.cards.map { it.id }, refreshed.cards.map { it.id })
        assertEquals(local.cards.map { it.body }, refreshed.cards.map { it.body })
        assertEquals(local.cards.map { it.subjectLabel }, refreshed.cards.map { it.subjectLabel })
        assertEquals(local.cards.map { it.seedClusterId }, refreshed.cards.map { it.seedClusterId })
        assertTrue("应请求 content_meta 与四张内容表", req.any { it.contains("content_meta") } && req.any { it.contains("seed_cards") })
        assertTrue("content_meta 查询应带 published_at", req.any { it.contains("content_meta") && it.contains("published_at") })
        assertTrue("点查询应带 related_point_ids", req.any { it.contains("seed_points") && it.contains("related_point_ids") })
        assertTrue("点查询应带 constellation_name", req.any { it.contains("seed_points") && it.contains("constellation_name") })

        // 写入缓存，并在下次启动时优先于内置快照。
        val cache = store.loadCache()
        assertNotNull("应写入本机缓存", cache)
        assertEquals(3, cache!!.version)
        assertEquals(128, cache.cards.size)
        assertEquals(local.points.map { it.id }, cache.points.map { it.id })
        assertEquals(local.points.map { it.relatedPointIds }, cache.points.map { it.relatedPointIds })
        assertEquals(upstream.points.map { it.constellationName }, cache.points.map { it.constellationName })
        assertEquals(remoteName, cache.points.first { it.id == changedId }.constellationName)
        assertEquals(3, store.loadInitial()?.version)
        assertEquals("同版本缓存优先于内置快照", remoteName, store.loadInitial()?.point(changedId)?.constellationName)
    }

    @Test
    fun `legacy server payload without constellation_name still loads with empty names`() {
        val local = bundled()
        // 旧版（v2 风格）服务端尚未提供 constellation_name 列：升级到 v4 也能按空名兼容读取。
        val upstream = local.copy(version = 4, publishedAt = "2027-02-01")
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(upstream, version = 4, includeConstellationName = false), req)

        val refreshed = store.refreshRemote(3)
        assertNotNull("旧结构的新版本仍应拉取成功", refreshed)
        assertEquals(4, refreshed!!.version)
        assertEquals(128, refreshed.points.size)
        assertTrue("缺少 constellation_name 时默认为空", refreshed.points.all { it.constellationName.isEmpty() })
        assertEquals(local.points.map { it.relatedPointIds }, refreshed.points.map { it.relatedPointIds })
        assertTrue("查询仍应请求 constellation_name（服务端可缺列）", req.any { it.contains("seed_points") && it.contains("constellation_name") })

        val cache = store.loadCache()
        assertNotNull("旧结构内容也应写入缓存", cache)
        assertTrue(cache!!.points.all { it.constellationName.isEmpty() })
        assertEquals(128, cache.points.size)
        assertEquals(4, store.loadInitial()?.version)
    }

    @Test
    fun `legacy cached json without constellation_name deserializes with empty names`() {
        val local = bundled()
        // 构造 1.9.4 旧缓存：JSON 里没有 constellationName 字段；解析应回退默认空串。
        fun legacyJson(version: Int): String {
            val encoded = SeedCatalogCodec.encode(
                local.copy(version = version, points = local.points.map { it.copy(constellationName = "") }),
            )
            return encoded.replace(Regex(",\\s*\"constellationName\"\\s*:\\s*\"(?:[^\"\\\\]|\\\\.)*\""), "")
        }
        assertTrue("旧缓存 JSON 不应含 constellationName 字段", !legacyJson(4).contains("constellationName"))

        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(legacyJson(2), Charsets.UTF_8)
        val store = SeedCatalogStore(app)
        val oldCache = store.loadCache()
        assertNotNull("旧版 v2 缓存应能解析", oldCache)
        assertEquals(2, oldCache!!.version)
        assertEquals(128, oldCache.points.size)
        assertTrue("旧缓存缺字段 → 星座名为空", oldCache.points.all { it.constellationName.isEmpty() })
        assertEquals(local.points.map { it.relatedPointIds }, oldCache.points.map { it.relatedPointIds })
        assertEquals("v2 旧缓存低于内置 v3：仍用内置快照", 3, store.loadInitial()?.version)

        // 旧结构但版本更高（v4）：仍优先旧缓存，空星座名安全兼容。
        cacheFile.writeText(legacyJson(4), Charsets.UTF_8)
        val newer = store.loadInitial()
        assertNotNull(newer)
        assertEquals(4, newer!!.version)
        assertTrue(newer.points.all { it.constellationName.isEmpty() })
    }

    @Test
    fun `same or older remote version skips content tables`() {
        val local = bundled()
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(local.copy(version = 3), version = 3), req)

        assertNull("远程版本与当前相同时不更新", store.refreshRemote(3))
        assertTrue("只应请求 content_meta", req.all { it.contains("content_meta") })

        req.clear()
        val older = storeWith(remoteResponses(local.copy(version = 2), version = 2), req)
        assertNull("远程版本更旧时不更新", older.refreshRemote(3))
        assertTrue(req.all { it.contains("content_meta") })
        assertNull("不能读取到缓存时保持内置快照", older.loadCache())
    }

    @Test
    fun `incomplete or failing remote keeps existing snapshot and does not write cache`() {
        val local = bundled()
        val missingCards = remoteResponses(local.copy(version = 4), 4) - "seed_cards"
        val store = storeWith(missingCards)
        assertNull("内容表不完整应放弃本次更新", store.refreshRemote(3))
        assertNull("失败时不应写缓存", store.loadCache())
        assertEquals("内置快照仍可用", 3, store.loadInitial()?.version)

        val throwing = SeedCatalogStore(
            app,
            SupabaseConfig("https://example.supabase.co", "anon-test"),
        ) { throw IllegalStateException("offline") }
        assertNull("网络异常静默失败", throwing.refreshRemote(3))
        assertEquals(3, throwing.loadInitial()?.version)
    }

    @Test
    fun `initial load prefers whichever of bundled and cache has higher version`() {
        val local = bundled()
        // 缓存是旧版本（0）：仍用内置快照 v3。
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(SeedCatalogCodec.encode(local.copy(version = 0)), Charsets.UTF_8)
        val store = SeedCatalogStore(app)
        assertEquals(3, store.loadInitial()?.version)

        // 缓存版本更高（4）：优先缓存。
        cacheFile.writeText(SeedCatalogCodec.encode(local.copy(version = 4)), Charsets.UTF_8)
        assertEquals(4, store.loadInitial()?.version)
    }
}
