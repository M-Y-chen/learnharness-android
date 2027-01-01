package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory

/**
 * 2.0.0：没有旧发现卡的知识点（题库扩展锚点 / 细点 / 知识层 / 重构点 / 职教章节 / 岗位）从云图灰点
 * 「学习这个知识点」时，把题库已有详情即时拼成一张内存中的学习卡片，复用现有对话学习入口。
 *
 * - 不写入发现卡库、不生成新的发现卡；卡片 id 以 `seed-point:` 开头，仅本次会话使用；
 * - 卡片正文逐字来自题库字段，不新增学科结论；学习会话会显式关联到该知识点 id（点亮/复习沿用既有规则）。
 */
fun seedPointLearnCard(point: SeedPoint, cluster: SeedCluster?): DiscoverCard {
    val body = seedPointDetailMarkdown(point.detail).ifBlank { point.summary }
    val category = cluster?.category ?: DiscoverCategory.LEARNING
    val minutes = (body.length / 260 + 1).coerceIn(2, 12)
    return DiscoverCard(
        id = "seed-point:${point.id}",
        title = point.title,
        summary = point.summary,
        body = body,
        category = category,
        level = point.level,
        tags = (point.aliases.take(6) + listOfNotNull(cluster?.title?.takeIf { it.isNotBlank() })).distinct(),
        art = learnCardArt(category),
        readMinutes = minutes,
        isAi = false,
        basis = null,
        subjectLabel = cluster?.title ?: "",
        seedClusterId = cluster?.id ?: point.clusterId,
    )
}

/**
 * 把题库详情拼成纯文本学习起点正文（按字段非空与否生成小节）。
 * 用【小节】与「· 」而非 Markdown 标题：正文同时进入对话首条用户消息，用户消息按纯文本显示，
 * 避免气泡里出现原始 `##`；AI 仍能按小节阅读。
 */
fun seedPointDetailMarkdown(detail: SeedPointDetail): String = buildString {
    fun section(title: String, body: String) {
        if (body.isBlank()) return
        append("【").append(title).append("】\n").append(body.trim()).append("\n\n")
    }
    fun bullets(title: String, items: List<String>) {
        val clean = items.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.isEmpty()) return
        append("【").append(title).append("】\n")
        clean.forEach { append("· ").append(it).append('\n') }
        append('\n')
    }
    section("考查范围", detail.scope)
    bullets("课标要求", detail.contentRequirements)
    section("课标索引", detail.curriculumRef)
    if (detail.knowledge.isNotEmpty()) {
        append("【知识讲解】\n")
        detail.knowledge.forEach { block ->
            if (block.heading.isNotBlank()) append("■ ").append(block.heading.trim()).append('\n')
            block.bullets.map { it.trim() }.filter { it.isNotEmpty() }.forEach { append("· ").append(it).append('\n') }
            append('\n')
        }
    }
    bullets("知识要点", detail.keyPoints)
    section("考试聚焦", detail.examFocus)
    bullets("公式", detail.formulas)
    bullets("方法", detail.methods)
    bullets("常见误区", detail.commonMistakes)
    section("考查边界", detail.boundary)
    section("不考范围", detail.avoid)
    if (detail.grades.isNotEmpty()) section("适用年级", detail.grades.joinToString("、"))
    section("领域", detail.domain)
    section("难度", detail.difficulty)
    section("重构说明", detail.mappingNote)
    if (detail.jobProfile.isNotEmpty()) {
        append("【岗位画像】\n")
        detail.jobProfile.forEach { line ->
            val label = line.label.trim()
            val value = line.value.trim()
            if (label.isNotEmpty() || value.isNotEmpty()) {
                append("· ").append(if (label.isEmpty()) value else "$label：$value").append('\n')
            }
        }
        append('\n')
    }
    bullets("关联课程", detail.mappedCourses)
    bullets("岗位模拟卷", detail.examPapers)
    section("来源补充", detail.sourceNote)
}.trim()

/** 即时学习卡片的插图兜底（与发现页 8 类旧分类保持一致）。 */
private fun learnCardArt(category: DiscoverCategory): DiscoverArt = when (category) {
    DiscoverCategory.MATH -> DiscoverArt.PROBABILITY
    DiscoverCategory.PHYSICS -> DiscoverArt.FORCE
    DiscoverCategory.BIOLOGY -> DiscoverArt.LEAF
    DiscoverCategory.CHEMISTRY -> DiscoverArt.ATOM
    DiscoverCategory.EARTH -> DiscoverArt.MOON
    DiscoverCategory.ECONOMICS -> DiscoverArt.BALANCE
    DiscoverCategory.LEARNING -> DiscoverArt.MEMORY
    DiscoverCategory.TECH -> DiscoverArt.LOGIC
}
