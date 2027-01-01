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

    /** 把快照拆成 Supabase 4 张表的 PostgREST 行格式（按 App 实际查询的列名）。 */
    private fun remoteResponses(catalog: SeedCatalog, version: Int = 2): Map<String, String> {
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
        assertEquals(2, catalog!!.version)
        assertEquals(4, catalog.stages.size)
        assertEquals(28, catalog.clusters.size)
        assertEquals(128, catalog.points.size)
        assertEquals(128, catalog.cards.size)
        assertNull("未配置 Supabase 时跳过远程刷新", store.refreshRemote(2))
        assertTrue("未配置时不应调用 fetch", hits.isEmpty())
        assertEquals(2, store.loadInitial()?.version)
    }

    @Test
    fun `remote refresh pulls newer version by content_meta and caches it`() {
        val local = bundled()
        val upstream = local.copy(version = 3, publishedAt = "2027-01-01")
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(upstream, version = 3), req)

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
        assertTrue("远程应带出非空关联", refreshed.points.any { it.relatedPointIds.isNotEmpty() })
        assertEquals(local.cards.map { it.id }, refreshed.cards.map { it.id })
        assertEquals(local.cards.map { it.body }, refreshed.cards.map { it.body })
        assertEquals(local.cards.map { it.subjectLabel }, refreshed.cards.map { it.subjectLabel })
        assertEquals(local.cards.map { it.seedClusterId }, refreshed.cards.map { it.seedClusterId })
        assertTrue("应请求 content_meta 与四张内容表", req.any { it.contains("content_meta") } && req.any { it.contains("seed_cards") })
        assertTrue("content_meta 查询应带 published_at", req.any { it.contains("content_meta") && it.contains("published_at") })
        assertTrue("点查询应带 related_point_ids", req.any { it.contains("seed_points") && it.contains("related_point_ids") })

        // 写入缓存，并在下次启动时优先于内置快照。
        val cache = store.loadCache()
        assertNotNull("应写入本机缓存", cache)
        assertEquals(3, cache!!.version)
        assertEquals(128, cache.cards.size)
        assertEquals(local.points.map { it.id }, cache.points.map { it.id })
        assertEquals(local.points.map { it.relatedPointIds }, cache.points.map { it.relatedPointIds })
        assertEquals(3, store.loadInitial()?.version)
    }

    @Test
    fun `same or older remote version skips content tables`() {
        val local = bundled()
        val req = mutableListOf<String>()
        val store = storeWith(remoteResponses(local.copy(version = 2), version = 2), req)

        assertNull("远程版本与当前相同时不更新", store.refreshRemote(2))
        assertTrue("只应请求 content_meta", req.all { it.contains("content_meta") })

        req.clear()
        val older = storeWith(remoteResponses(local.copy(version = 1), version = 1), req)
        assertNull("远程版本更旧时不更新", older.refreshRemote(2))
        assertTrue(req.all { it.contains("content_meta") })
        assertNull("不能读取到缓存时保持内置快照", older.loadCache())
    }

    @Test
    fun `incomplete or failing remote keeps existing snapshot and does not write cache`() {
        val local = bundled()
        val missingCards = remoteResponses(local.copy(version = 3), 3) - "seed_cards"
        val store = storeWith(missingCards)
        assertNull("内容表不完整应放弃本次更新", store.refreshRemote(2))
        assertNull("失败时不应写缓存", store.loadCache())
        assertEquals("内置快照仍可用", 2, store.loadInitial()?.version)

        val throwing = SeedCatalogStore(
            app,
            SupabaseConfig("https://example.supabase.co", "anon-test"),
        ) { throw IllegalStateException("offline") }
        assertNull("网络异常静默失败", throwing.refreshRemote(2))
        assertEquals(2, throwing.loadInitial()?.version)
    }

    @Test
    fun `initial load prefers whichever of bundled and cache has higher version`() {
        val local = bundled()
        // 缓存是旧版本（0）：仍用内置快照 v2。
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(SeedCatalogCodec.encode(local.copy(version = 0)), Charsets.UTF_8)
        val store = SeedCatalogStore(app)
        assertEquals(2, store.loadInitial()?.version)

        // 缓存版本更高（4）：优先缓存。
        cacheFile.writeText(SeedCatalogCodec.encode(local.copy(version = 4)), Charsets.UTF_8)
        assertEquals(4, store.loadInitial()?.version)
    }
}
