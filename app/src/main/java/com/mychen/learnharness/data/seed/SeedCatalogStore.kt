package com.mychen.learnharness.data.seed

import android.content.Context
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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * 种子内容库加载：
 *  1. 内置快照 `assets/seed/seed_catalog.json`（离线/首次立即可用，零等待、零 AI）；
 *  2. 本机缓存 `filesDir/seed/catalog-cache.json`（版本更高时覆盖内置快照）；
 *  3. Supabase 只读内容表（`seed_stages/seed_clusters/seed_points/seed_cards/content_meta`）按 `content_meta.version`
 *     版本号拉取更新并写缓存；失败/未配置 Supabase 时静默保留内置快照或缓存。
 *
 * 2.0.0 说明：内置快照已升级到内容 v4（三层分组 + 详情 + 归属连线），但远端表仍是 v3 结构
 * （没有 group/detail/link 列）。因此 v4 内置/缓存快照不会再被远端 v3 覆盖；远端扩展 schema 前，
 * 保持 content_meta.version <= 4。旧 v3 缓存/远端仍可反序列化（新字段取默认值，云图回落旧逻辑）。
 *
 * 不涉及账号、不写云端、不需要登录；只读发布者的预置内容。
 */
class SeedCatalogStore(
    private val context: Context,
    private val config: SupabaseConfig = SupabaseConfig.fromBuildConfig(),
    /** 测试可注入的 GET 实现；默认用 HttpURLConnection + anon key。 */
    private val fetch: ((String) -> String?)? = null,
) {
    private val cacheFile = File(File(context.filesDir, CACHE_DIR), CACHE_FILE)
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** 内置快照（随 APK 打包）。 */
    fun loadBundled(): SeedCatalog? = runCatching {
        context.assets.open(BUNDLED_ASSET).bufferedReader(Charsets.UTF_8).use { SeedCatalogCodec.parse(it.readText()) }
    }.getOrNull()

    /** 上一次从 Supabase 拉取并缓存的目录。 */
    fun loadCache(): SeedCatalog? = runCatching {
        if (cacheFile.isFile) SeedCatalogCodec.parse(cacheFile.readText(Charsets.UTF_8)) else null
    }.getOrNull()

    /** 启动时使用：缓存与内置快照取版本更高者。 */
    fun loadInitial(): SeedCatalog? {
        val cache = loadCache()
        val bundled = loadBundled()
        return when {
            cache == null -> bundled
            bundled == null -> cache
            cache.version >= bundled.version -> cache
            else -> bundled
        }
    }

    /**
     * 联网检查并按版本拉取更新；返回新目录并写缓存，没有更新或失败返回 null。
     * 调用方应在 IO 线程调用。
     */
    fun refreshRemote(currentVersion: Int): SeedCatalog? = runCatching {
        if (!config.isConfigured) return null
        // 远端仍是 v3 schema：内容 v4 内置后不再拉取旧结构覆盖（否则会丢分组/详情/归属连线）。
        if (currentVersion >= 4) return null
        val base = config.normalizedUrl + "/rest/v1"
        val metaText = get("$base/content_meta?id=eq.1&select=version,published_at") ?: return null
        val meta = json.decodeFromString<List<RemoteMeta>>(metaText).firstOrNull() ?: return null
        if (meta.version <= currentVersion) return null
        val stagesText = get("$base/seed_stages?select=id,title,description,sort_order&order=sort_order.asc") ?: return null
        val clustersText = get("$base/seed_clusters?select=id,stage_id,title,category,color,sort_order&order=sort_order.asc") ?: return null
        val pointsText = get("$base/seed_points?select=id,cluster_id,card_id,title,summary,aliases,related_point_ids,constellation_name,level,recommended,sort_order&order=sort_order.asc") ?: return null
        val cardsText = get("$base/seed_cards?select=id,title,summary,body,category,level,tags,art,read_minutes,subject_label,seed_cluster_id") ?: return null
        val stages = json.decodeFromString<List<RemoteStage>>(stagesText)
            .map { SeedStage(it.id, it.title, it.description, it.sortOrder) }
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
        val stageOrder = stages.withIndex().associate { (index, stage) -> stage.id to index }
        // PostgREST `order=sort_order.asc` 按全局 sort_order 返回（各学段同序号的星系交错，行序不保证），
        // 必须先按「学段顺序 → 星系 sort_order → id」重排，再据此给点/卡排序；否则跨学段顺序会与快照不一致。
        val clusters = json.decodeFromString<List<RemoteCluster>>(clustersText).mapNotNull { row ->
            val category = DiscoverCategory.entries.firstOrNull { it.id == row.category } ?: return@mapNotNull null
            SeedCluster(row.id, row.stageId, row.title, category, row.color, row.sortOrder)
        }.sortedWith(compareBy({ stageOrder[it.stageId] ?: Int.MAX_VALUE }, { it.sortOrder }, { it.id }))
        val clusterOrder = clusters.withIndex().associate { (i, c) -> c.id to i }
        val allPoints = json.decodeFromString<List<RemotePoint>>(pointsText).map { row ->
            SeedPoint(
                id = row.id, clusterId = row.clusterId, cardId = row.cardId, title = row.title, summary = row.summary,
                aliases = row.aliases, relatedPointIds = row.relatedPointIds,
                constellationName = row.constellationName,
                level = parseLevel(row.level), recommended = row.recommended, sortOrder = row.sortOrder,
            )
        }
        val sortedPoints = allPoints.sortedWith(compareBy({ clusterOrder[it.clusterId] ?: Int.MAX_VALUE }, { it.sortOrder }, { it.id }))
        val rowCards = json.decodeFromString<List<RemoteCard>>(cardsText).associateBy { it.id }
        val cards = sortedPoints.mapNotNull { point -> rowCards[point.cardId]?.toCard() }
        if (stages.isEmpty() || clusters.isEmpty() || sortedPoints.isEmpty() || cards.isEmpty()) return null
        val catalog = SeedCatalog(
            version = meta.version,
            publishedAt = meta.publishedAt.orEmpty(),
            stages = stages,
            clusters = clusters,
            points = sortedPoints,
            cards = cards,
        )
        runCatching {
            cacheFile.parentFile?.mkdirs()
            cacheFile.writeText(SeedCatalogCodec.encode(catalog), Charsets.UTF_8)
        }
        catalog
    }.getOrNull()

    private fun get(url: String): String? {
        val injected = fetch
        if (injected != null) return injected(url)
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 12000
                setRequestProperty("apikey", config.anonKey)
                setRequestProperty("Authorization", "Bearer ${config.anonKey}")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseLevel(raw: String): DiscoverLevel = if (raw == "advanced") DiscoverLevel.ADVANCED else DiscoverLevel.BASIC

    @Serializable
    private data class RemoteMeta(
        val version: Int = 0,
        @SerialName("published_at") val publishedAt: String? = null,
    )

    @Serializable
    private data class RemoteStage(
        val id: String, val title: String, val description: String = "",
        @SerialName("sort_order") val sortOrder: Int = 0,
    )

    @Serializable
    private data class RemoteCluster(
        val id: String,
        @SerialName("stage_id") val stageId: String,
        val title: String,
        val category: String,
        val color: String,
        @SerialName("sort_order") val sortOrder: Int = 0,
    )

    @Serializable
    private data class RemotePoint(
        val id: String,
        @SerialName("cluster_id") val clusterId: String,
        @SerialName("card_id") val cardId: String,
        val title: String,
        val summary: String,
        val aliases: List<String> = emptyList(),
        @SerialName("related_point_ids") val relatedPointIds: List<String> = emptyList(),
        @SerialName("constellation_name") val constellationName: String = "",
        val level: String = "basic",
        val recommended: Boolean = false,
        @SerialName("sort_order") val sortOrder: Int = 0,
    )

    @Serializable
    private data class RemoteCard(
        val id: String,
        val title: String,
        val summary: String,
        val body: String,
        val category: String,
        val level: String,
        val tags: List<String> = emptyList(),
        val art: String,
        @SerialName("read_minutes") val readMinutes: Int = 1,
        @SerialName("subject_label") val subjectLabel: String = "",
        @SerialName("seed_cluster_id") val seedClusterId: String = "",
    ) {
        fun toCard(): DiscoverCard = DiscoverCard(
            id = id,
            title = title,
            summary = summary,
            body = body,
            category = DiscoverCategory.entries.firstOrNull { it.id == category } ?: DiscoverCategory.LEARNING,
            level = if (level == "advanced") DiscoverLevel.ADVANCED else DiscoverLevel.BASIC,
            tags = tags,
            art = DiscoverArt.entries.firstOrNull { it.key == art } ?: DiscoverArt.PROBABILITY,
            readMinutes = readMinutes,
            isAi = false,
            basis = null,
            subjectLabel = subjectLabel,
            seedClusterId = seedClusterId,
        )
    }

    companion object {
        const val BUNDLED_ASSET = "seed/seed_catalog.json"
        const val CACHE_DIR = "seed"
        const val CACHE_FILE = "catalog-cache.json"
    }
}
