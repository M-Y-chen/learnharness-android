package com.mychen.learnharness.domain.knowledge

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.seed.SeedPointDetail
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewUiState

/**
 * 「知识云图 / 框图」的纯数据层：把 Android 知识要点（[NotePoint]）与复习条目（[ReviewItem]）
 * 合并成可视图（节点 + 聚类 + 掌握度）。无 I/O、不依赖 Android 框架，便于单测与复用。
 *
 * 数据来源（见 [KnowledgeMapBuilder.build]）：
 *  - 每个 [NotePoint] 都生成一个节点（未入队也显示为「未开始」）；若已存在对应复习条目
 *    （[ReviewSources.itemIdFor]），掌握度/稳定度/到期日等取该条目。
 *  - 没有被任何 note 覆盖的复习条目（桌面端知识、其他来源等）也生成节点，标题/正文取条目自身。
 *  - 同一复习条目 id 只生成一个节点：note 节点优先（标题/正文用 note 的，掌握度用条目的）。
 *
 * 掌握度规则（见 [KnowledgeMapBuilder.masteryOf]）：
 *  - 已掌握：最近一次自评 `rating ∈ 3..4` **且** FSRS 稳定度 `>= 7.0`
 *    （首评「轻松」4 的稳定度约 8.30，首次即达标；首评「记得」3 的稳定度约 2.31，仍属学习中，
 *    需要后续复习把稳定度抬到 7 以上。最近一次自评是「忘记」1/「困难」2 时一律不视为已掌握，
 *    即使稳定度仍 >= 7.0）。
 *  - 学习中：复习条目存在且（`reps > 0` 或存在自评历史）但未达已掌握。
 *  - 未开始：没有复习条目，或条目尚未复习（`reps == 0` 且无自评历史）。
 */
enum class KnowledgeMastery(val label: String) {
    /** 最近一次自评 3/4 且稳定度 >= 7.0。 */
    MASTERED("已掌握"),

    /** 已入队并复习过，但未达已掌握（含最近一次忘记/困难导致的降级）。 */
    LEARNING("学习中"),

    /** 未入队，或入队后尚未复习。 */
    NOT_STARTED("未开始"),
}

/**
 * 云图中的一个知识节点（一条知识要点或一个未被 note 覆盖的复习条目）。
 *
 * 字段约定：
 *  - [id] 与 [reviewItemId] 相同且全局唯一：note 节点用 `android:note:<noteId>`，仅来自复习条目的
 *    节点用条目 `id`（如 `desktop:graph:<sourceId>`）。同一复习条目在 notes 与 review.items 中
 *    同时出现时只保留一个节点。
 *  - [reviewItemId] 对未入队的 note 节点也会给出映射 id（`android:note:<noteId>`），便于 UI 直接
 *    发起「加入复习」；该节点是否已有真实复习条目看 [inReview]（「已入队但尚未复习」与
 *    「尚未入队」都可能是 [KnowledgeMastery.NOT_STARTED]，需靠 [inReview] 区分）。
 *  - [noteId] 仅当节点由 [NotePoint] 生成时非空；仅来自复习条目的节点为 null。
 *  - [inReview] 节点是否已有对应复习条目：note 节点当 `android:note:<noteId>` 在
 *    `review.items` 中时为 true，未入队为 false；仅来自复习条目的节点恒为 true。UI 可据此决定
 *    是否显示「去复习」以及「已入队但还没复习」/「尚未入队」的提示文案。
 *  - [stability] / [reps] / [dueDay] / [lastRating] 均来自对应复习条目；没有条目时为
 *    `0.0` / `0` / `null` / `null`。[lastRating] 取 `history` 最后一条的 `rating`
 *    （FSRS 卡本身不存评级）；无自评历史时为 null。
 *  - [clusterId] 稳定且不随标题变化：note 节点为 `session:<sessionId>`；仅来自条目的节点优先用
 *    `session:<sourceSessionId>`，否则按 origin 兜底为 `origin:desktop` / `origin:other`。
 *  - [sourceLabel] 是来源渠道标签，与聚类标题无关：note 节点为 `安卓端知识`；桌面端条目为
 *    `桌面端知识`；其他来源为 `其他知识`。
 *  - [clusterTitle] 是 [clusterId] 对应的展示标题（会话标题，或 origin 兜底标题）。
 */
data class KnowledgeNode(
    val id: String,
    val title: String,
    val content: String,
    val mastery: KnowledgeMastery,
    val clusterId: String,
    val clusterTitle: String,
    val sourceLabel: String,
    val reviewItemId: String? = null,
    val noteId: String? = null,
    /** 是否已有对应复习条目（note 节点看 `android:note:<noteId>` 是否在 `review.items`；条目节点恒为 true）。 */
    val inReview: Boolean,
    val stability: Double = 0.0,
    val reps: Int = 0,
    val dueDay: String? = null,
    val lastRating: Int? = null,
    // ---- 1.9.4 种子内容库字段（仅 seed:<id> 节点非空；普通节点保持默认） ----
    /** 对应的种子知识点 id；非种子节点为 null。 */
    val seedPointId: String? = null,
    /** 种子点的一句话简介（未点亮时详情展示）。 */
    val seedSummary: String? = null,
    /** 关联的种子卡片 id（未点亮时展示卡片正文并可「学习这个知识点」）。 */
    val seedCardId: String? = null,
    /** 该种子点是否推荐卡（推荐卡在推荐/基础卡中的归属）。 */
    val seedRecommended: Boolean = false,
    /** 已关联到该种子点的用户要点标题（可能多条；正文取最近一条）。 */
    val linkedNoteTitles: List<String> = emptyList(),
    /** 1.9.4 v2：与其它种子点的关联（内容标注的主题/先修关系 + 同一学习会话的关联）；旧 v3 星图用于小簇与连线。 */
    val seedRelatedPointIds: List<String> = emptyList(),
    /** 1.9.5 v3：2.5D 星图星座主题名（内容关联簇共享；孤立点为空）。 */
    val seedConstellationName: String = "",
    // ---- 2.0.0 内容 v4 字段（旧 v3 目录为空/默认，星图回落到上面的关联簇 + 星座名逻辑） ----
    /** 第 2 层分组稳定 id（锚点 / 模块 / 课程 / 岗位族）；非空时云图按它显式分组。 */
    val seedGroupId: String = "",
    /** 第 2 层分组显示标题（取代旧星座主题名作为云图第 2 层标签）。 */
    val seedGroupTitle: String = "",
    /** 来源层：v1 / ext / jfine / gext / gks / restructure / v2 / job / legacy；用于详情展示。 */
    val seedLayer: String = "",
    /** 题库已有的知识点详情（范围、要点、误区、公式、方法、知识讲解、岗位画像等）。 */
    val seedDetail: SeedPointDetail = SeedPointDetail(),
    /**
     * 2.0.0 树形归属连线目标（jfine→锚点、gks→gext 等）；只表示归属，不表示先修/语义关系。
     * 云图只绘制这些归属连线；[seedRelatedPointIds] 在显式分组模式下不再绘制。
     */
    val seedAttributionIds: List<String> = emptyList(),
)

/**
 * 一个知识聚类（同一来源会话，或 origin 兜底分组）。
 *
 * [id] 稳定：`session:<sessionId>` / `origin:desktop` / `origin:other`。
 * [nodes] 已按「已掌握 → 学习中 → 未开始」，再按标题、id 的稳定顺序排好。
 */
data class KnowledgeCluster(
    val id: String,
    val title: String,
    val nodes: List<KnowledgeNode> = emptyList(),
    // ---- 1.9.4 种子星系字段（普通聚类保持默认） ----
    /** 种子星系的领域色（#RRGGBB）；普通聚类为 null（用中性星色）。 */
    val color: String? = null,
    /** 种子星系所属学段 id；普通聚类为 null。 */
    val stageId: String? = null,
    /** 是否种子星系（云图/框图按领域色星云渲染）。 */
    val seedCluster: Boolean = false,
)

/**
 * 云图/框图的完整只读快照。
 *
 * [clusters] 按标题、id 稳定排序；[nodes] 是 [clusters] 依序展平的结果（同一顺序、同一对象）。
 * 计数属性均基于 [nodes] 实时计算，不会与节点列表不一致。
 */
data class KnowledgeMapData(
    val clusters: List<KnowledgeCluster> = emptyList(),
    val nodes: List<KnowledgeNode> = emptyList(),
) {
    /** 各掌握度档位的节点数；始终包含三个档位（没有时为 0），顺序同枚举声明。 */
    val counts: Map<KnowledgeMastery, Int>
        get() = KnowledgeMastery.entries.associateWith { mastery -> nodes.count { it.mastery == mastery } }

    val masteredCount: Int get() = nodes.count { it.mastery == KnowledgeMastery.MASTERED }

    val learningCount: Int get() = nodes.count { it.mastery == KnowledgeMastery.LEARNING }

    val notStartedCount: Int get() = nodes.count { it.mastery == KnowledgeMastery.NOT_STARTED }

    /** 节点总数。 */
    val totalCount: Int get() = nodes.size

    /** 聚类数量。 */
    val clusterCount: Int get() = clusters.size

    /** 没有任何节点（空输入）。 */
    val isEmpty: Boolean get() = nodes.isEmpty()
}

/**
 * 由 notes + 复习 UI 状态构建 [KnowledgeMapData] 的纯函数构建器。
 *
 * 聚类规则：
 *  1. 由 note 生成的节点按 note 的来源会话聚类：`session:<note.sessionId>`，标题用
 *     `note.sessionTitle`（空白时回退「未命名会话」）；`sessionId` 为空白时该 note 无法归到稳定
 *     会话，并入 `origin:other`（「其他知识」）。
 *  2. 仅来自复习条目的节点优先按 `sourceSessionId` / `sourceTitle` 聚类（同一会话 id 与 note
 *     节点落在同一聚类）；`sourceSessionId` 为空时按 origin 兜底：`desktop` → `origin:desktop`
 *     （「桌面端知识」），其余 → `origin:other`（「其他知识」）。注意 origin 为 `android` 但
 *     没有对应 note、也没有来源会话的条目同样归入「其他知识」。
 *  3. 同一会话 id 的会话标题不一致（如会话改名后旧 note 仍保留旧标题）时，标题取最近更新的
 *     非空快照：note 按 `updatedAt`、`createdAt`、`id` 取最大者；有 note 的会话不使用条目的
 *     `sourceTitle`；仅有条目时按 `updatedAtMs`、`id` 取最大者；全部为空则「未命名会话」。
 *     这样聚类标题（以及聚类排序）不依赖 notes/items 的传入顺序。
 *
 * 排序规则：
 *  - 聚类按「标题 + id」升序（Unicode 字典序，不依赖 locale / 输入顺序）；
 *  - 聚类内节点按「已掌握 → 学习中 → 未开始」，再按标题、id 升序；
 *  - 相同数据的不同输入顺序得到完全相同的快照。
 *
 * 去重规则：
 *  - notes 内重复的 note.id：以先出现者为准；
 *  - review.items 内重复的条目 id：以先出现者为准；
 *  - note 与条目按 `ReviewSources.itemIdFor(note.id)` 去重：note 节点优先，条目只补充掌握度
 *    等复习字段；条目的标题/正文不覆盖 note 的标题/正文。
 *
 * 其他约定：
 *  - 空输入（notes 与 review.items 都为空）直接返回空快照；
 *  - `review.sources` 是 notes 的派生展示数据，不参与节点生成（未入队 note 已由 notes 参数覆盖）；
 *  - 暂停（suspended）的条目仍生成节点并按历史评级/稳定度展示；
 *  - 不修改入参，无副作用。
 */
object KnowledgeMapBuilder {

    /** 已掌握的稳定度阈值：`fsrs.stability >= 7.0`。 */
    const val MASTERED_STABILITY: Double = 7.0

    /** 判定已掌握时最近一次自评的合法档位（3 = 记得 / 4 = 轻松）。 */
    private val MASTERED_RATINGS: IntRange = 3..4

    private const val SESSION_CLUSTER_ID_PREFIX = "session:"
    private const val ORIGIN_DESKTOP_CLUSTER_ID = "origin:desktop"
    private const val ORIGIN_OTHER_CLUSTER_ID = "origin:other"
    private const val TITLE_DESKTOP = "桌面端知识"
    private const val TITLE_OTHER = "其他知识"
    private const val TITLE_UNTITLED_SESSION = "未命名会话"
    private const val SOURCE_ANDROID_NOTE = "安卓端知识"
    private const val SOURCE_DESKTOP = TITLE_DESKTOP
    private const val SOURCE_OTHER = TITLE_OTHER

    /** 聚类内节点顺序：已掌握优先，然后学习中、未开始；同档按标题、id 升序。 */
    private val NODE_ORDER: Comparator<KnowledgeNode> = compareBy(
        { masteryRank(it.mastery) },
        { it.title },
        { it.id },
    )

    /** 聚类顺序：标题、id 升序（Unicode 字典序，稳定且不依赖输入顺序）。 */
    private val CLUSTER_ORDER: Comparator<KnowledgeCluster> = compareBy({ it.title }, { it.id })

    /**
     * 合并 notes 与复习条目，生成知识云图快照。纯函数：不修改入参、无副作用。
     *
     * 空输入（`notes.isEmpty() && review.items.isEmpty()`）返回 [KnowledgeMapData] 默认实例
     * （空的 clusters/nodes，所有计数为 0）。
     */
    fun build(notes: List<NotePoint>, review: ReviewUiState): KnowledgeMapData {
        if (notes.isEmpty() && review.items.isEmpty()) return KnowledgeMapData()

        // 条目按 id 去重（先出现者优先）；保留插入顺序仅用于构建，最终输出会稳定排序。
        val itemsById = LinkedHashMap<String, ReviewItem>()
        for (item in review.items) {
            if (item.id !in itemsById) itemsById[item.id] = item
        }

        // note 按对应 itemId 去重（先出现者优先），并记下被 note 覆盖的条目 id。
        val uniqueNotes = ArrayList<NotePoint>()
        val noteItemIds = HashSet<String>()
        for (note in notes) {
            if (noteItemIds.add(ReviewSources.itemIdFor(note.id))) uniqueNotes.add(note)
        }
        val uncoveredItems = itemsById.values.filter { it.id !in noteItemIds }

        // 解析会话聚类的展示标题：note 快照优先，其次条目（均取“最近更新”的非空标题）。
        val noteTitleCandidates = HashMap<String, NotePoint>()
        for (note in uniqueNotes) {
            val clusterId = clusterIdForNote(note)
            if (!clusterId.startsWith(SESSION_CLUSTER_ID_PREFIX)) continue
            val current = noteTitleCandidates[clusterId]
            if (current == null || isBetterNoteTitle(note, current)) noteTitleCandidates[clusterId] = note
        }
        val itemTitleCandidates = HashMap<String, ReviewItem>()
        for (item in uncoveredItems) {
            val clusterId = clusterIdForItem(item)
            if (!clusterId.startsWith(SESSION_CLUSTER_ID_PREFIX)) continue
            val current = itemTitleCandidates[clusterId]
            if (current == null || isBetterItemTitle(item, current)) itemTitleCandidates[clusterId] = item
        }
        fun resolvedClusterTitle(clusterId: String): String = when {
            clusterId == ORIGIN_DESKTOP_CLUSTER_ID -> TITLE_DESKTOP
            clusterId == ORIGIN_OTHER_CLUSTER_ID -> TITLE_OTHER
            else -> {
                val fromNote = noteTitleCandidates[clusterId]?.sessionTitle?.trim().orEmpty()
                if (fromNote.isNotEmpty()) {
                    fromNote
                } else {
                    itemTitleCandidates[clusterId]?.sourceTitle?.trim().orEmpty()
                        .ifEmpty { TITLE_UNTITLED_SESSION }
                }
            }
        }

        // 1) 每个 note 一个节点；note 节点优先占用对应的 itemId。
        val nodesById = LinkedHashMap<String, KnowledgeNode>()
        for (note in uniqueNotes) {
            val itemId = ReviewSources.itemIdFor(note.id)
            val clusterId = clusterIdForNote(note)
            nodesById[itemId] = nodeFor(
                id = itemId,
                title = note.title,
                content = note.content,
                item = itemsById[itemId],
                clusterId = clusterId,
                clusterTitle = resolvedClusterTitle(clusterId),
                sourceLabel = SOURCE_ANDROID_NOTE,
                noteId = note.id,
            )
        }

        // 2) 未被任何 note 覆盖的条目也生成节点（桌面端知识、其他来源、已删除 note 的遗留条目）。
        for (item in uncoveredItems) {
            val clusterId = clusterIdForItem(item)
            nodesById[item.id] = nodeFor(
                id = item.id,
                title = item.title,
                content = item.content,
                item = item,
                clusterId = clusterId,
                clusterTitle = resolvedClusterTitle(clusterId),
                sourceLabel = sourceLabelForItem(item),
                noteId = null,
            )
        }

        // 3) 按聚类分组并稳定排序；平铺节点与聚类内顺序保持一致。
        val grouped = LinkedHashMap<String, MutableList<KnowledgeNode>>()
        for (node in nodesById.values) {
            grouped.getOrPut(node.clusterId) { ArrayList() }.add(node)
        }
        val clusters = grouped.map { (clusterId, clusterNodes) ->
            KnowledgeCluster(
                id = clusterId,
                title = resolvedClusterTitle(clusterId),
                nodes = clusterNodes.sortedWith(NODE_ORDER),
            )
        }.sortedWith(CLUSTER_ORDER)

        return KnowledgeMapData(
            clusters = clusters,
            nodes = clusters.flatMap { it.nodes },
        )
    }

    /**
     * 计算单个复习条目的掌握度（纯函数；`null` 表示没有条目 → [KnowledgeMastery.NOT_STARTED]）。
     *
     *  - `lastRating` 取 `history` 最后一条的 `rating`；`stability` 取 `fsrs.stability`。
     *  - 已掌握：`lastRating in 3..4 && stability >= [MASTERED_STABILITY]`（有自评历史是隐含前提）。
     *  - 学习中：有条目且（`fsrs.reps > 0` 或 `history` 非空）但未达已掌握。
     *  - 未开始：无条目，或 `reps == 0` 且 `history` 为空。
     *
     * 不检查 `suspended`：暂停复习的条目仍按其历史评级/稳定度展示。
     */
    fun masteryOf(item: ReviewItem?): KnowledgeMastery {
        if (item == null) return KnowledgeMastery.NOT_STARTED
        val lastRating = lastRatingOf(item)
        val mastered = lastRating != null &&
            lastRating in MASTERED_RATINGS &&
            item.fsrs.stability >= MASTERED_STABILITY
        return when {
            mastered -> KnowledgeMastery.MASTERED
            item.fsrs.reps > 0 || item.history.isNotEmpty() -> KnowledgeMastery.LEARNING
            else -> KnowledgeMastery.NOT_STARTED
        }
    }

    /** 最近一次自评档位：`history` 最后一条的 `rating`；没有条目或没有自评历史时为 null。 */
    fun lastRatingOf(item: ReviewItem?): Int? = item?.history?.lastOrNull()?.rating

    // -----------------------------------------------------------------------
    // 内部辅助
    // -----------------------------------------------------------------------

    private fun nodeFor(
        id: String,
        title: String,
        content: String,
        item: ReviewItem?,
        clusterId: String,
        clusterTitle: String,
        sourceLabel: String,
        noteId: String?,
    ): KnowledgeNode = KnowledgeNode(
        id = id,
        title = title,
        content = content,
        mastery = masteryOf(item),
        clusterId = clusterId,
        clusterTitle = clusterTitle,
        sourceLabel = sourceLabel,
        reviewItemId = id,
        noteId = noteId,
        inReview = item != null,
        stability = item?.fsrs?.stability ?: 0.0,
        reps = item?.fsrs?.reps ?: 0,
        dueDay = item?.dueDay?.takeIf { it.isNotBlank() },
        lastRating = lastRatingOf(item),
    )

    /** note 的稳定聚类 id：有 sessionId → `session:<id>`；否则并入「其他知识」。 */
    private fun clusterIdForNote(note: NotePoint): String =
        if (note.sessionId.isNotBlank()) {
            SESSION_CLUSTER_ID_PREFIX + note.sessionId
        } else {
            ORIGIN_OTHER_CLUSTER_ID
        }

    /** 条目的稳定聚类 id：有 sourceSessionId → `session:<id>`；否则按 origin 兜底。 */
    private fun clusterIdForItem(item: ReviewItem): String {
        val sessionId = item.sourceSessionId?.takeIf { it.isNotBlank() }
        return when {
            sessionId != null -> SESSION_CLUSTER_ID_PREFIX + sessionId
            item.origin == ReviewLimits.ORIGIN_DESKTOP -> ORIGIN_DESKTOP_CLUSTER_ID
            else -> ORIGIN_OTHER_CLUSTER_ID
        }
    }

    private fun sourceLabelForItem(item: ReviewItem): String =
        if (item.origin == ReviewLimits.ORIGIN_DESKTOP) SOURCE_DESKTOP else SOURCE_OTHER

    /** 同一会话的多个 note 快照：非空标题优先，其次 updatedAt、createdAt、id 较大者（最近更新）。 */
    private fun isBetterNoteTitle(candidate: NotePoint, current: NotePoint): Boolean {
        val candidateTitle = candidate.sessionTitle.trim()
        val currentTitle = current.sessionTitle.trim()
        if (candidateTitle.isEmpty() != currentTitle.isEmpty()) return candidateTitle.isNotEmpty()
        if (candidateTitle.isEmpty()) return false
        if (candidate.updatedAt != current.updatedAt) return candidate.updatedAt > current.updatedAt
        if (candidate.createdAt != current.createdAt) return candidate.createdAt > current.createdAt
        return candidate.id > current.id
    }

    /** 同一会话的多个条目：非空 sourceTitle 优先，其次 updatedAtMs、id 较大者（最近更新）。 */
    private fun isBetterItemTitle(candidate: ReviewItem, current: ReviewItem): Boolean {
        val candidateTitle = candidate.sourceTitle?.trim().orEmpty()
        val currentTitle = current.sourceTitle?.trim().orEmpty()
        if (candidateTitle.isEmpty() != currentTitle.isEmpty()) return candidateTitle.isNotEmpty()
        if (candidateTitle.isEmpty()) return false
        val candidateUpdated = candidate.updatedAtMs
        val currentUpdated = current.updatedAtMs
        if (candidateUpdated != currentUpdated) return candidateUpdated > currentUpdated
        return candidate.id > current.id
    }

    /** 聚类内排序权重：已掌握 0、学习中 1、未开始 2。 */
    private fun masteryRank(mastery: KnowledgeMastery): Int = when (mastery) {
        KnowledgeMastery.MASTERED -> 0
        KnowledgeMastery.LEARNING -> 1
        KnowledgeMastery.NOT_STARTED -> 2
    }
}
