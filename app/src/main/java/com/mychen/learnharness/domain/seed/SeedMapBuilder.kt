package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.knowledge.KnowledgeCluster
import com.mychen.learnharness.domain.knowledge.KnowledgeMapBuilder
import com.mychen.learnharness.domain.knowledge.KnowledgeMapData
import com.mychen.learnharness.domain.knowledge.KnowledgeMastery
import com.mychen.learnharness.domain.knowledge.KnowledgeNode
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewUiState

/**
 * 1.9.4 云图/框图合并：种子星系（灰点/领域色微亮/高亮+光晕）+ 用户自己的「我的星团」（中性白星）。
 *
 * 点亮规则（与用户确认）：
 *  - 显式关联：从种子卡或云图灰点开始的学习会话记录 `sessionId → seedPointId`；该会话产生的要点/复习归属该种子点。
 *  - 标题自动匹配：用户从对话自学的要点/复习条目，标题与种子点标题或别名一致/包含时归属该种子点。
 *  - 种子点状态：有关联要点或复习记录 → 学习中（领域色微亮）；任一关联复习条目达到既有掌握规则 → 已掌握（高亮+光晕）；
 *    无任何关联 → 未开始（灰点）。
 *  - 未被种子吸收的要点/复习条目交给原 [KnowledgeMapBuilder] 聚成「我的星团」，显示为中性白星（亮度按既有掌握度）。
 *
 * 只合并/匹配「当前所选学段 + 学习方向」内的种子点；其它种子不显示，用户笔记若不属于当前范围则落回「我的星团」。
 * 纯函数，不做 I/O。
 */
object SeedMapBuilder {

    private const val SEED_CLUSTER_PREFIX = "seed:"
    private const val SEED_SOURCE = "预置知识星系"

    fun seedClusterId(clusterId: String): String = "$SEED_CLUSTER_PREFIX$clusterId"

    fun seedNodeId(pointId: String): String = "$SEED_CLUSTER_PREFIX$pointId"

    fun build(
        catalog: SeedCatalog?,
        stageId: String?,
        directionIds: Set<String>?,
        notes: List<NotePoint>,
        review: ReviewUiState,
        sessionLinks: Map<String, String> = emptyMap(),
    ): KnowledgeMapData {
        val seedClusters: List<SeedCluster> = if (catalog == null || stageId == null) emptyList() else catalog.clustersFor(stageId, directionIds)
        val selectedPoints: List<SeedPoint> = catalog?.pointsForClusters(seedClusters.map { it.id }) ?: emptyList()

        if (catalog == null || selectedPoints.isEmpty()) {
            // 没有种子范围：完全沿用原有云图（普通聚类）。
            return KnowledgeMapBuilder.build(notes, review)
        }

        val pointIds = selectedPoints.map { it.id }.toSet()

        // ---- 1) 要点 → 种子点（显式会话映射优先，其次标题/别名） ----
        val itemsById = review.items.associateBy { it.id }
        val notePoint = HashMap<String, SeedPoint?>()
        for (note in notes) {
            val explicit = sessionLinks[note.sessionId]?.takeIf { it in pointIds }?.let { id -> selectedPoints.firstOrNull { it.id == id } }
            val byTitle = if (explicit == null) SeedTitleMatcher.match(note.title, selectedPoints) else null
            val byItemTitle = if (explicit == null && byTitle == null) {
                itemsById[ReviewSources.itemIdFor(note.id)]?.let { SeedTitleMatcher.match(it.title, selectedPoints) }
            } else {
                null
            }
            notePoint[note.id] = explicit ?: byTitle ?: byItemTitle
        }

        // ---- 2) 复习条目 → 种子点（归属其要点已命中的点；否则按条目标题匹配） ----
        val noteItemIds = notes.associate { ReviewSources.itemIdFor(it.id) to it.id }
        val itemPoint = HashMap<String, SeedPoint?>()
        for (item in review.items) {
            val linkedNoteId = noteItemIds[item.id]
            itemPoint[item.id] = if (linkedNoteId != null) {
                notePoint[linkedNoteId]
            } else {
                SeedTitleMatcher.match(item.title, selectedPoints)
            }
        }

        // ---- 3) 汇总每个种子点的关联（要点/复习） ----
        val notesByPoint = HashMap<String, MutableList<NotePoint>>()
        val itemsByPoint = HashMap<String, MutableList<ReviewItem>>()
        for (note in notes) {
            val p = notePoint[note.id] ?: continue
            notesByPoint.getOrPut(p.id) { ArrayList() }.add(note)
        }
        for (item in review.items) {
            val p = itemPoint[item.id] ?: continue
            itemsByPoint.getOrPut(p.id) { ArrayList() }.add(item)
        }

        // ---- 3b) 星图关联：内容标注的主题/先修关系（双向、限定在当前可见点内）
        //          + 同一学习会话产生的要点（运行时补充，限制合并后的簇不超过 3 个点）。 ----
        val relatedAdj = HashMap<String, MutableSet<String>>()
        for (p in selectedPoints) {
            for (rid in p.relatedPointIds) {
                if (rid == p.id || rid !in pointIds) continue
                relatedAdj.getOrPut(p.id) { LinkedHashSet() }.add(rid)
                relatedAdj.getOrPut(rid) { LinkedHashSet() }.add(p.id)
            }
        }
        fun componentOf(start: String): Set<String> {
            val seen = LinkedHashSet<String>()
            val queue = ArrayDeque<String>()
            queue.add(start)
            seen.add(start)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                for (n in relatedAdj[cur].orEmpty()) {
                    if (seen.add(n)) queue.add(n)
                }
            }
            return seen
        }
        val sessionsByPoint = HashMap<String, MutableSet<String>>()
        for ((pointId, ns) in notesByPoint) {
            for (n in ns) if (n.sessionId.isNotBlank()) sessionsByPoint.getOrPut(pointId) { LinkedHashSet() }.add(n.sessionId)
        }
        for ((pointId, its) in itemsByPoint) {
            for (it in its) {
                val sid = it.sourceSessionId
                if (!sid.isNullOrBlank()) sessionsByPoint.getOrPut(pointId) { LinkedHashSet() }.add(sid)
            }
        }
        val sessionPoints = HashMap<String, MutableSet<String>>()
        for ((pointId, sessions) in sessionsByPoint) {
            for (sid in sessions) sessionPoints.getOrPut(sid) { LinkedHashSet() }.add(pointId)
        }
        val catalogIndex = selectedPoints.withIndex().associate { (i, p) -> p.id to i }
        for (sid in sessionPoints.keys.sorted()) {
            val ids = sessionPoints[sid].orEmpty().filter { it in pointIds }
                .sortedBy { catalogIndex[it] ?: Int.MAX_VALUE }
            for (i in ids.indices) {
                for (j in i + 1 until ids.size) {
                    val a = ids[i]
                    val b = ids[j]
                    if (b in relatedAdj[a].orEmpty()) continue
                    val ca = componentOf(a)
                    val cb = componentOf(b)
                    if (ca == cb || ca.size + cb.size > 3) continue
                    relatedAdj.getOrPut(a) { LinkedHashSet() }.add(b)
                    relatedAdj.getOrPut(b) { LinkedHashSet() }.add(a)
                }
            }
        }

        // ---- 4) 构建种子星系（保持目录顺序；节点按点 sortOrder） ----
        val clusters = ArrayList<KnowledgeCluster>(seedClusters.size + 4)
        for (cluster in seedClusters) {
            val points = catalog.pointsForCluster(cluster.id)
            val nodes = points.map { point ->
                seedNode(
                    point = point,
                    cluster = cluster,
                    notes = notesByPoint[point.id].orEmpty(),
                    items = itemsByPoint[point.id].orEmpty(),
                    relatedPointIds = relatedAdj[point.id].orEmpty().sorted(),
                )
            }
            clusters += KnowledgeCluster(
                id = seedClusterId(cluster.id),
                title = cluster.title,
                nodes = nodes,
                color = cluster.color,
                stageId = cluster.stageId,
                seedCluster = true,
            )
        }

        // ---- 5) 未被种子吸收的要点/复习 → 我的星团（沿用既有聚类/掌握度） ----
        val extraNotes = notes.filter { notePoint[it.id] == null }
        val absorbedItemIds = HashSet<String>()
        for (note in notes) {
            if (notePoint[note.id] != null) absorbedItemIds += ReviewSources.itemIdFor(note.id)
        }
        for (item in review.items) {
            if (itemPoint[item.id] != null) absorbedItemIds += item.id
        }
        val extraItems = review.items.filter { it.id !in absorbedItemIds }
        val extras = KnowledgeMapBuilder.build(extraNotes, review.copy(items = extraItems, sources = emptyList()))
        clusters += extras.clusters

        val allNodes = clusters.flatMap { it.nodes }
        return KnowledgeMapData(clusters = clusters, nodes = allNodes)
    }

    private fun seedNode(
        point: SeedPoint,
        cluster: SeedCluster,
        notes: List<NotePoint>,
        items: List<ReviewItem>,
        relatedPointIds: List<String> = emptyList(),
    ): KnowledgeNode {
        val mastered = items.any { KnowledgeMapBuilder.masteryOf(it) == KnowledgeMastery.MASTERED }
        val mastery = when {
            mastered -> KnowledgeMastery.MASTERED
            notes.isNotEmpty() || items.isNotEmpty() -> KnowledgeMastery.LEARNING
            else -> KnowledgeMastery.NOT_STARTED
        }
        // 主复习条目：优先已掌握（更稳定），否则取最近更新的一条。
        val primaryItem = items.sortedWith(
            compareByDescending<ReviewItem> { KnowledgeMapBuilder.masteryOf(it) == KnowledgeMastery.MASTERED }
                .thenByDescending { it.updatedAtMs },
        ).firstOrNull()
        // 主要点：最近更新的一条；正文展示用。
        val primaryNote = notes.maxByOrNull { it.updatedAt }
        val linkedTitles = notes.sortedByDescending { it.updatedAt }.map { it.title }.filter { it.isNotBlank() }.distinct()
        val stable = primaryItem?.fsrs?.stability ?: 0.0
        return KnowledgeNode(
            id = seedNodeId(point.id),
            title = point.title,
            content = primaryNote?.content.orEmpty(),
            mastery = mastery,
            clusterId = seedClusterId(cluster.id),
            clusterTitle = cluster.title,
            sourceLabel = SEED_SOURCE,
            reviewItemId = primaryItem?.id,
            noteId = primaryNote?.id,
            inReview = primaryItem != null,
            stability = stable,
            reps = primaryItem?.fsrs?.reps ?: 0,
            dueDay = primaryItem?.dueDay,
            lastRating = KnowledgeMapBuilder.lastRatingOf(primaryItem),
            seedPointId = point.id,
            seedSummary = point.summary,
            seedCardId = point.cardId,
            seedRecommended = point.recommended,
            linkedNoteTitles = linkedTitles,
            seedRelatedPointIds = relatedPointIds,
        )
    }
}
