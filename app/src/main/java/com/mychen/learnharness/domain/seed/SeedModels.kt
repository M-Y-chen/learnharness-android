package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 1.9.4 种子内容库（预置内容）模型。
 *
 * 内容组织：学段（初中 / 高中 / 大学 / 职业教育）→ 学科大类（星系 cluster）→ 知识点（point）→ 卡片（card，1:1）。
 * 快照由 `assets/seed/seed_catalog.json` 内置；联网时按版本号从 Supabase 只读内容表拉取更新并缓存。
 */
@Serializable
data class SeedStage(
    val id: String,
    val title: String,
    val description: String = "",
    val sortOrder: Int = 0,
)

@Serializable
data class SeedCluster(
    val id: String,
    val stageId: String,
    val title: String,
    /** 兼容发现卡的 8 类基础枚举（用于 AI 卡分类映射/插图兜底）；界面显示用 [title]。 */
    val category: DiscoverCategory,
    /** 领域色（星云点亮色），如 "#E6B450"。 */
    val color: String,
    val sortOrder: Int = 0,
)

@Serializable
data class SeedPoint(
    val id: String,
    val clusterId: String,
    val cardId: String,
    val title: String,
    val summary: String,
    val aliases: List<String> = emptyList(),
    /**
     * 1.9.4 内容 v2：星图关联小簇。与本点有强关联（主题/先修/同一方法）的同星系其它点 id；
     * 双向对称、每点最多 2 个。星图据此把小簇画在一起，只连相关点；同一学习会话的关联由 App 运行时补充。
     */
    val relatedPointIds: List<String> = emptyList(),
    /**
     * 1.9.5 内容 v3：3D 星图里的星座主题名（2–6 个汉字）。
     * 同一内容关联簇的新点共用同一个非空主题名；孤立点与仅经典孤立点为空（不显示星座名）。
     */
    val constellationName: String = "",
    val level: DiscoverLevel = DiscoverLevel.BASIC,
    /** true = 种子推荐卡（首次进入「推荐」展示；每学科 2 张）。 */
    val recommended: Boolean = false,
    val sortOrder: Int = 0,
)

@Serializable
data class SeedCatalog(
    val version: Int = 0,
    val publishedAt: String = "",
    val stages: List<SeedStage> = emptyList(),
    val clusters: List<SeedCluster> = emptyList(),
    val points: List<SeedPoint> = emptyList(),
    val cards: List<DiscoverCard> = emptyList(),
) {
    val isEmpty: Boolean get() = points.isEmpty() || cards.isEmpty()

    fun stage(id: String?): SeedStage? = stages.firstOrNull { it.id == id }

    fun cluster(id: String?): SeedCluster? = clusters.firstOrNull { it.id == id }

    fun card(id: String?): DiscoverCard? = cards.firstOrNull { it.id == id }

    fun point(id: String?): SeedPoint? = points.firstOrNull { it.id == id }

    fun pointByCardId(cardId: String?): SeedPoint? = points.firstOrNull { it.cardId == cardId }

    /** 某学段的全部星系（按 sortOrder）；[directionIds] 为 null 时不按方向过滤。 */
    fun clustersFor(stageId: String, directionIds: Set<String>? = null): List<SeedCluster> =
        clusters.filter { it.stageId == stageId && (directionIds == null || it.id in directionIds) }
            .sortedBy { it.sortOrder }

    fun pointsForCluster(clusterId: String): List<SeedPoint> =
        points.filter { it.clusterId == clusterId }.sortedBy { it.sortOrder }

    fun cardsForCluster(clusterId: String): List<DiscoverCard> =
        pointsForCluster(clusterId).mapNotNull { card(it.cardId) }

    /** 按星系顺序 + 星系内 sortOrder 排列的点。 */
    fun pointsForClusters(clusterIds: List<String>): List<SeedPoint> =
        clusterIds.flatMap { pointsForCluster(it) }

    /**
     * 推荐卡片：所选学段 + 所选方向内 `recommended=true` 的种子卡；无方向过滤时返回全部。
     * 顺序：星系 sortOrder → 点 sortOrder。
     */
    fun recommendedCards(stageId: String, directionIds: Set<String>? = null): List<DiscoverCard> {
        val clusters = clustersFor(stageId, directionIds).map { it.id }
        return pointsForClusters(clusters).filter { it.recommended }.mapNotNull { card(it.cardId) }
    }

    /** 基础卡片：所选学段 + 方向内 `recommended=false` 的点（含 32 张经典卡按学段归入）。 */
    fun baseCards(stageId: String, directionIds: Set<String>? = null): List<DiscoverCard> {
        val clusters = clustersFor(stageId, directionIds).map { it.id }
        return pointsForClusters(clusters).filter { !it.recommended }.mapNotNull { card(it.cardId) }
    }

    /** 所选学段 + 方向内的全部种子点（云图/框图用）。 */
    fun pointsForStage(stageId: String, directionIds: Set<String>? = null): List<SeedPoint> =
        pointsForClusters(clustersFor(stageId, directionIds).map { it.id })

    /** 卡片显示用的学科名（种子卡用星系标题；非种子卡回退到 8 类旧标签）。 */
    fun subjectLabelFor(card: DiscoverCard): String =
        card.subjectLabel?.takeIf { it.isNotBlank() } ?: cluster(card.seedClusterId)?.title ?: card.category.label
}

/** 首次选择的学习档案：学段 + 学习方向（所选星系的 id 列表）。保存于本机 `qingxue_learning_profile`。 */
@Serializable
data class LearningProfile(
    val stageId: String,
    val directions: List<String>,
) {
    fun directionSet(): Set<String> = directions.toSet()
}

/** 种子目录 JSON 编解码（与 assets/seed/seed_catalog.json、Supabase 拉取装配后的缓存共用）。 */
object SeedCatalogCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun parse(text: String): SeedCatalog = json.decodeFromString<SeedCatalog>(text)

    fun encode(catalog: SeedCatalog): String = json.encodeToString(catalog)

    fun parseProfile(text: String): LearningProfile? = runCatching {
        json.decodeFromString<LearningProfile>(text)
    }.getOrNull()

    fun encodeProfile(profile: LearningProfile): String = json.encodeToString(profile)
}

/** 学段 id 常量（与内容库一致）。 */
object SeedStages {
    const val JUNIOR = "junior"
    const val SENIOR = "senior"
    const val UNIVERSITY = "university"
    const val VOCATIONAL = "vocational"
}
