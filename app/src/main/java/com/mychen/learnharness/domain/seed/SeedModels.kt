package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 种子内容库（预置内容）模型。
 *
 * 1.9.4 起：学段（初中 / 高中 / 大学 / 职业教育）→ 学科大类（星系 cluster）→ 知识点（point）→ 卡片（card，1:1）。
 * 2.0.0 内容 v4：知识点扩到题库全量，云图按三层组织：
 *   分类（cluster，题库学科/方向）→ 分组（[SeedPoint.groupId]/[SeedPoint.groupTitle]，
 *   锚点 / 模块 / 课程 / 岗位族）→ 知识点（point）。
 *   一个知识点可以没有旧发现卡（`cardId` 为空）；[SeedPointDetail] 承载题库已有的范围、要点、误区、公式、
 *   方法、课标要求、知识讲解、岗位画像等详情。云图连线只表示树形归属（[SeedLink]），不承载语义先修关系。
 * 快照由 `assets/seed/seed_catalog.json` 内置；联网时按版本号从 Supabase 只读内容表拉取更新并缓存
 * （远端仍是 v3 结构；v4 内置后远端 v3 不会覆盖内置快照）。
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
 * 1.9.5 内容 v3：2.5D 星图里的星座主题名（2–6 个汉字）。
     * 同一内容关联簇的新点共用同一个非空主题名；孤立点与仅经典孤立点为空（不显示星座名）。
     */
    val constellationName: String = "",
    val level: DiscoverLevel = DiscoverLevel.BASIC,
    /** true = 种子推荐卡（首次进入「推荐」展示；每学科 2 张）。 */
    val recommended: Boolean = false,
    val sortOrder: Int = 0,
    // ---- 2.0.0 内容 v4 字段（旧 v3 快照缺省时保持安全默认值） ----
    /**
     * 是否进入云图。旧大学 32 个经典点替换为 957 个重构知识点后仅保留为发现卡数据（false），
     * 不进入云图、不参与笔记匹配。旧 v3 快照缺省为 true（全部进入云图）。
     */
    val mapVisible: Boolean = true,
    /** 来源层：v1 / ext / jfine / gext / gks / restructure / v2 / job / legacy；仅用于详情展示与校验。 */
    val layer: String = "",
    /** 第 2 层分组的稳定 id（锚点 / 模块 / 课程 / 岗位族等）。旧 v3 快照为空。 */
    val groupId: String = "",
    /** 第 2 层分组的显示标题（取代旧 v3 的星座主题名作为云图第 2 层标签）。旧 v3 快照为空。 */
    val groupTitle: String = "",
    /** 题库已有详情；旧发现卡点可为空（由卡片正文提供）。 */
    val detail: SeedPointDetail = SeedPointDetail(),
)

/** 知识点详情（内容 v4）：尽量逐字取题库已有字段，不新增学科结论。 */
@Serializable
data class SeedPointDetail(
    /** 考查范围 / 学习范围。 */
    val scope: String = "",
    /** 知识要点 / 学习要点。 */
    val keyPoints: List<String> = emptyList(),
    /** 考试聚焦。 */
    val examFocus: String = "",
    /** 常见误区 / 易错点。 */
    val commonMistakes: List<String> = emptyList(),
    /** 公式。 */
    val formulas: List<String> = emptyList(),
    /** 方法。 */
    val methods: List<String> = emptyList(),
    /** 边界（gks）。 */
    val boundary: String = "",
    /** 不考 / 避免范围（ext / gext）。 */
    val avoid: String = "",
    /** 适用年级（jfine）。 */
    val grades: List<String> = emptyList(),
    /** 领域（jfine，如「积累与运用」）。 */
    val domain: String = "",
    /** 难度原文（jfine 等）。 */
    val difficulty: String = "",
    /** 课标索引（gks，如「学习任务群…；PDF 第…页」）。 */
    val curriculumRef: String = "",
    /** 课标内容要求（gks）。 */
    val contentRequirements: List<String> = emptyList(),
    /** 知识讲解（gks，按小标题分块）。 */
    val knowledge: List<SeedKnowledgeBlock> = emptyList(),
    /** 重构映射说明（大学重构点）。 */
    val mappingNote: String = "",
    /** 来源补充（如职教 v2 的配套章节题数、岗位的所属方向）。 */
    val sourceNote: String = "",
    /** 岗位关联课程（岗位点）。 */
    val mappedCourses: List<String> = emptyList(),
    /** 岗位画像条目（岗位点，按题库 md 的「**标签**：内容」解析）。 */
    val jobProfile: List<SeedProfileLine> = emptyList(),
    /** 岗位模拟卷标题（岗位点，可选）。 */
    val examPapers: List<String> = emptyList(),
) {
    /** 是否包含任何可展示的详情字段（旧发现卡点可能为空，由卡片正文承担）。 */
    fun hasContent(): Boolean =
        scope.isNotBlank() || keyPoints.isNotEmpty() || examFocus.isNotBlank() ||
            commonMistakes.isNotEmpty() || formulas.isNotEmpty() || methods.isNotEmpty() ||
            boundary.isNotBlank() || avoid.isNotBlank() || grades.isNotEmpty() || domain.isNotBlank() ||
            difficulty.isNotBlank() || curriculumRef.isNotBlank() || contentRequirements.isNotEmpty() ||
            knowledge.isNotEmpty() || mappingNote.isNotBlank() || sourceNote.isNotBlank() ||
            mappedCourses.isNotEmpty() || jobProfile.isNotEmpty() || examPapers.isNotEmpty()
}

@Serializable
data class SeedKnowledgeBlock(
    val heading: String = "",
    val bullets: List<String> = emptyList(),
)

@Serializable
data class SeedProfileLine(
    val label: String = "",
    val value: String = "",
)

/**
 * 云图树形归属连线（内容 v4）：只表示层级/归属，不表示先修或语义关系。
 * - `anchor`：jfine 细点 → 对应 jext 锚点；
 * - `relatedGext`：gks 知识层 → 对应 gext 锚点。
 */
@Serializable
data class SeedLink(
    val from: String,
    val to: String,
    val type: String = "anchor",
)

@Serializable
data class SeedCatalog(
    val version: Int = 0,
    val publishedAt: String = "",
    val stages: List<SeedStage> = emptyList(),
    val clusters: List<SeedCluster> = emptyList(),
    val points: List<SeedPoint> = emptyList(),
    val cards: List<DiscoverCard> = emptyList(),
    /** 2.0.0 树形归属连线（仅云图展示用；语义关系图另行评审，不在此字段）。 */
    val links: List<SeedLink> = emptyList(),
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

    /** 某星系中进入云图的知识点（排除仅用于发现卡的旧大学经典点）。 */
    fun mapPointsForCluster(clusterId: String): List<SeedPoint> =
        pointsForCluster(clusterId).filter { it.mapVisible }

    fun cardsForCluster(clusterId: String): List<DiscoverCard> =
        pointsForCluster(clusterId).mapNotNull { card(it.cardId) }

    /** 按星系顺序 + 星系内 sortOrder 排列的点。 */
    fun pointsForClusters(clusterIds: List<String>): List<SeedPoint> =
        clusterIds.flatMap { pointsForCluster(it) }

    /** 云图用：所选星系的可见点（按星系顺序 + 星系内 sortOrder）。 */
    fun mapPointsForClusters(clusterIds: List<String>): List<SeedPoint> =
        clusterIds.flatMap { mapPointsForCluster(it) }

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

    /** 所选学段 + 方向内进入云图的种子点（云图用；不含仅发现卡的旧大学点）。 */
    fun pointsForStage(stageId: String, directionIds: Set<String>? = null): List<SeedPoint> =
        mapPointsForClusters(clustersFor(stageId, directionIds).map { it.id })

    /** 某个知识点发出的树形归属连线（仅返回当前目录内存在的目标）。 */
    fun linksFrom(pointId: String): List<SeedLink> = linksByFrom[pointId].orEmpty()

    private val linksByFrom: Map<String, List<SeedLink>> by lazy { links.groupBy { it.from } }

    /**
     * 旧学习档案方向迁移（内容 v4 分类重编）：
     * - 有效的新分类 id 原样保留；
     * - 旧分类按题库方向拆分（职教 6 个旧大类 → 16 个新方向；旧「物理与工程」→ 电子信息/机械工程/材料与化学；
     *   旧「经济与管理」同时保留经济学并展开金融/会计/管理）；
     * - 全部无效时回落到该学段全部分类；空输入同样视为全选。
     */
    fun resolveDirections(stageId: String, directionIds: Collection<String>?): List<String> {
        val clusters = clustersFor(stageId)
        if (clusters.isEmpty()) return directionIds?.toList().orEmpty()
        val valid = clusters.map { it.id }.toSet()
        if (directionIds.isNullOrEmpty()) return clusters.map { it.id }
        val resolved = LinkedHashSet<String>()
        for (id in directionIds) {
            if (id in valid) resolved += id
            legacyDirectionMap[id]?.forEach { mapped -> if (mapped in valid) resolved += mapped }
        }
        return if (resolved.isEmpty()) clusters.map { it.id } else resolved.toList()
    }

    /** 卡片显示用的学科名（种子卡用星系标题；非种子卡回退到 8 类旧标签）。 */
    fun subjectLabelFor(card: DiscoverCard): String =
        card.subjectLabel?.takeIf { it.isNotBlank() } ?: cluster(card.seedClusterId)?.title ?: card.category.label

    companion object {
        /** 旧方向 → 新方向。仅用于已有学习档案迁移；不用于新用户默认选择。 */
        private val legacyDirectionMap: Map<String, List<String>> = mapOf(
            "voc-it" to listOf("voc-soft", "voc-net", "voc-data"),
            "voc-electrical" to listOf("voc-elec"),
            "voc-mechanical" to listOf("voc-mech"),
            "voc-business" to listOf("voc-acct", "voc-ecom", "voc-log", "voc-mkt"),
            "voc-health" to listOf("voc-nurse", "voc-elder"),
            "voc-tourism" to listOf("voc-tour", "voc-hotel"),
            "uni-physics" to listOf("uni-ee", "uni-mechanical", "uni-materials"),
            "uni-economics" to listOf("uni-economics", "uni-finance", "uni-accounting", "uni-management"),
        )
    }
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
