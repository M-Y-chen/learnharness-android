package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.knowledge.KnowledgeMastery
import com.mychen.learnharness.domain.knowledge.KnowledgeNode
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedKnowledgeBlock
import com.mychen.learnharness.domain.seed.SeedMapBuilder
import com.mychen.learnharness.domain.seed.SeedPoint
import com.mychen.learnharness.domain.seed.SeedPointDetail
import com.mychen.learnharness.domain.seed.SeedProfileLine
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.LearnAlertDialog
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnOutlinedButton
import com.mychen.learnharness.ui.components.MarkdownText
import com.mychen.learnharness.ui.components.PrimaryTabHeader
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LearnPalette
import com.mychen.learnharness.ui.theme.LocalLearnColors

/**
 * 知识云图（2.0.0：统一固定视角 2.5D 星图 + 三层知识结构）：
 * - 当前学段/方向内所有学科画在同一张固定视角 2.5D 星图画布里，学科之间靠距离区分；自学记录会按内容归入
 *   最相近的学科，作为该学科的学习星点与相近种子知识点连线，不再单独形成「我的星团 / 自学记录」分区；
 * - 页面与底部导航跟随浅/深主题，只有星图画布带星云肌理（浅色=柔和浅色星云，深色=深空星云）；
 * - 默认全图不显示文字；放大依次显示 学科名 → 分组名（锚点/模块/课程/岗位族）→ 知识点标题；
 * - 内容 v4 的 3,165 个知识点详情来自题库（范围、要点、聚焦、误区、公式、方法、知识讲解、岗位画像等）；
 *   旧发现卡点继续展示卡片正文；连线只表示树形归属（细点→锚点、知识层→扩展锚点）；
 * - 顶部只显示已掌握/学习中计数（都为 0 时隐藏），不显示未开始与知识点总数；
 * - 星点点击详情、学习计划与框图删除规则沿用。
 */
@Composable
fun KnowledgeMapScreen(
    notes: List<NotePoint>,
    review: ReviewUiState,
    onOpenMenu: () -> Unit,
    onStartReview: (String) -> Boolean = { false },
    onOpenNotes: () -> Unit = {},
    onStartLearning: () -> Unit = {},
    /** 种子内容库（v4）：预置知识星系 + 三层分组；自学记录归入学科。 */
    seedCatalog: SeedCatalog? = null,
    learningProfile: LearningProfile? = null,
    /** 显式会话 → 种子点映射（从种子卡/灰点进入学习时记录）。 */
    seedSessionLinks: Map<String, String> = emptyMap(),
    /** 灰点详情里的「学习这个知识点」：复用发现卡学习流程（会自动记录会话↔种子点映射）。 */
    onLearnCard: (DiscoverCard) -> Unit = {},
    /** 新知识点（无旧发现卡）的「学习这个知识点」：按题库内容即时生成学习起点并记录会话↔知识点映射。 */
    onLearnSeedPoint: (SeedPoint) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val data = remember(notes, review, seedCatalog, learningProfile, seedSessionLinks) {
        SeedMapBuilder.build(
            catalog = seedCatalog,
            stageId = learningProfile?.stageId,
            directionIds = learningProfile?.directions?.takeIf { it.isNotEmpty() }?.toSet(),
            notes = notes,
            review = review,
            sessionLinks = seedSessionLinks,
        )
    }
    var selectedNodeId by rememberSaveable { mutableStateOf<String?>(null) }
    var showInfo by rememberSaveable { mutableStateOf(false) }

    val masteredCount = data.nodes.count { it.mastery == KnowledgeMastery.MASTERED }
    val learningCount = data.nodes.count { it.mastery == KnowledgeMastery.LEARNING }
    val showSummary = masteredCount + learningCount > 0
    val selectedNode = selectedNodeId?.let { id -> data.nodes.firstOrNull { it.id == id } }
    val colors = MaterialTheme.colorScheme

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrimaryTabHeader(
                onOpenMenu = onOpenMenu,
                menuTag = "map_open_menu",
                modifier = Modifier.statusBarsPadding(),
            ) {
                LearnIconButton(
                    icon = LearnIcons.Info,
                    contentDescription = "云图说明",
                    onClick = { showInfo = true },
                    modifier = Modifier.testTag("map_info"),
                )
            }

            if (data.nodes.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    EmptyState(
                        icon = LearnIcons.Map,
                        title = "知识云图还在等第一颗星",
                        message = "完成一次学习并生成知识要点后，会在这里按主题组成云图。",
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LearnButton(
                            onClick = onStartLearning,
                            modifier = Modifier.testTag("map_empty_start"),
                        ) {
                            Text("去对话学习")
                        }
                        LearnOutlinedButton(
                            onClick = onOpenNotes,
                            modifier = Modifier.testTag("map_empty_notes"),
                        ) {
                            Text("查看知识要点")
                        }
                    }
                }
            } else {
                if (showSummary) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 2.dp, bottom = 2.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("map_summary"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MasteryLegendDot(color = colors.onSurface, label = "已掌握", count = masteredCount)
                            Spacer(Modifier.width(10.dp))
                            MasteryLegendDot(color = colors.onSurfaceVariant, label = "学习中", count = learningCount)
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                UnifiedStarMap(
                    data = data,
                    onNodeClick = { selectedNodeId = it.id },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 12.dp),
                )
            }
        }
    }

    if (selectedNode != null) {
        val selectedCluster = data.clusters.firstOrNull { it.id == selectedNode.clusterId }
        val selectedSeedCard = selectedNode.seedCardId?.let { seedCatalog?.card(it) }
        val selectedSeedColor = selectedCluster
            ?.takeIf { it.seedCluster }
            ?.let { parseSeedColor(it.color) }
        val selectedLinkedSeedTitles = selectedNode.seedRelatedPointIds
            .mapNotNull { seedCatalog?.point(it)?.title }
            .distinct()
        val selectedAttributionTitles = selectedNode.seedAttributionIds
            .mapNotNull { seedCatalog?.point(it)?.title }
            .distinct()
        KnowledgeNodeDialog(
            node = selectedNode,
            seedCard = selectedSeedCard,
            seedColor = selectedSeedColor,
            linkedSeedTitles = selectedLinkedSeedTitles,
            attributionTitles = selectedAttributionTitles,
            onDismiss = { selectedNodeId = null },
            onStartReview = { itemId ->
                selectedNodeId = null
                onStartReview(itemId)
            },
            onOpenNotes = {
                selectedNodeId = null
                onOpenNotes()
            },
            onLearnCard = { card ->
                selectedNodeId = null
                onLearnCard(card)
            },
            onLearnSeedId = { pointId ->
                selectedNodeId = null
                seedCatalog?.point(pointId)?.let(onLearnSeedPoint)
            },
        )
    }

    if (showInfo) {
        LearnAlertDialog(
            onDismissRequest = { showInfo = false },
            modifier = Modifier.testTag("map_info_dialog"),
            title = { Text("云图说明", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "云图把当前学段与学习方向下的所有学科画在同一张固定视角的 2.5D 星图里：同一学科成片；学科内按分组（锚点 / 模块 / 课程 / 岗位族）聚成小簇；不同学科靠距离区分。当前 2.0.0 收录 3,173 个知识点（初中 1,173、高中 602、大学 957、职业教育 441），来自题库的扩展锚点、初中细点、高中知识层、大学重构知识点、职教章节与岗位。自学记录与复习要点会按内容归入最相近的学科与分组，与种子点同色同规则，不再另设独立的自学分区。只有星图画布带星云肌理：浅色主题使用柔和的浅色星云，深色主题使用深空星云；页面其余部分与底部导航跟随浅/深主题。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "操作：固定 2.5D 视角，不支持拖动旋转；单指拖动平移；双指捏合缩放（朝捏合中心放大）；双指拖动平移；右上角重置恢复默认缩放与位置；单指点按星点查看标题、简介与知识要点。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "标题按缩放层级出现：默认全图不显示文字；放大后先显示学科名，继续放大显示分组名（锚点 / 模块 / 课程 / 岗位族），放大到具体星球时才显示知识点标题；同一时刻只显示当前层级（相邻层级在切换时淡出/淡入）。同层标签会自动避让重叠，放不下的标签会暂时隐藏，平移或继续放大后再出现。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "连线只表示树形归属：初中细点 → 对应锚点、高中知识层 → 对应扩展锚点（岗位的关联课程在详情里展示）。连线和分组不表示先修关系、学习顺序或推理链；题库关系图仍在逐条复核，本版不把未复核的语义关系当作权威展示。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "知识点与详情取自题库已有内容：扩展锚点（考查范围 / 要点 / 不考范围）、初中细点（要点 / 考试聚焦 / 常见误区 / 适用年级）、高中知识层（课标要求 / 知识讲解 / 公式 / 方法 / 误区 / 边界）、大学重构点（范围 / 要点 / 映射说明）、职教章节（考查范围 / 配套题量）与岗位画像（职责 / 技能 / 证书 / 成长路径 / 关联课程）。发现卡暂保留原有 128 张，新知识点暂不生成发现卡。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "未开始是灰点，学习中亮起领域色微光，已掌握是领域色高亮并带较大光晕；自学要点归入分组后与种子点采用同一套领域色与掌握度样式，不再单独以中性星显示。点亮方式：从种子卡或灰点「学习」时记录对应关系；从对话自学时，要点标题与知识点标题或别名一致或包含时直接归入该知识点；其余自学记录与复习条目按标题和正文的本地文本相似度归入最相近的学科与分组（本机计算，不联网，结果确定）。纯通用栏目标题（如「常见易错点」「易错点」「常见错误」）不生成独立云图星点，只保留在知识要点库中。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "点亮与掌握：种子知识点学习后产生关联要点即显示「学习中」；关联复习至少一条达到「最近一次自评记得/轻松且稳定度 ≥ 7 天」后变为「已掌握」（首次自评「轻松」通常即可达标；只学习、未复习不会完全点亮；最近评忘记/模糊会降回学习中）。归入分组/学科的自学要点按对应的复习记录显示学习中/已掌握，未加入复习的保留为未开始。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "布局为固定随机：同一份数据每次打开星点位置稳定；分组由内容树的锚点 / 模块 / 课程 / 岗位族决定；固定 2.5D 视角下缩放与平移只改变观察距离与位置。顶部只显示已掌握/学习中数量，不显示未开始与总数。云图只按知识要点与复习记录归类，当前不包含自动推理链，也不会伪造推理链。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showInfo = false },
                    modifier = Modifier.testTag("map_info_close"),
                ) {
                    Text("知道了")
                }
            },
        )
    }
}

@Composable
private fun MasteryLegendDot(color: Color, label: String, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(
            text = "$label $count",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun KnowledgeNodeDialog(
    node: KnowledgeNode,
    seedCard: DiscoverCard? = null,
    seedColor: Color? = null,
    linkedSeedTitles: List<String> = emptyList(),
    attributionTitles: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onStartReview: (String) -> Unit,
    onOpenNotes: () -> Unit,
    onLearnCard: (DiscoverCard) -> Unit = {},
    onLearnSeedId: (String) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val correct = LocalLearnColors.current.correct
    val isSeedNode = node.seedPointId != null
    val seedDetail = node.seedDetail
    val hasSeedDetail = isSeedNode && seedDetail.hasContent()
    // 归入种子学科的自学要点与种子点一样使用领域色；仅无种子范围的普通节点沿用掌握度色。
    val fieldStyled = isSeedNode || seedColor != null
    val masteryColor = when {
        fieldStyled && node.mastery == KnowledgeMastery.NOT_STARTED -> colors.outline
        fieldStyled -> seedColor ?: colors.onSurface
        else -> masteryColor(node.mastery, correct, LearnPalette.Warning, colors.outline)
    }
    // 未开始：灰色状态签；学习中/已掌握用领域色；无种子范围的普通节点沿用掌握度色。
    val chipColor = if (fieldStyled && node.mastery == KnowledgeMastery.NOT_STARTED) colors.onSurfaceVariant else masteryColor
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(top = 44.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.78f).testTag("map_node_detail"),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                color = colors.background,
                tonalElevation = 0.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = chipColor.copy(alpha = 0.14f),
                            contentColor = chipColor,
                        ) {
                            Text(
                                text = node.mastery.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp).testTag("map_detail_mastery"),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        LearnIconButton(
                            icon = LearnIcons.Close,
                            contentDescription = "关闭",
                            onClick = onDismiss,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("map_detail_close"),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append("来源：").append(node.sourceLabel)
                            if (fieldStyled) {
                                append(" · ").append(node.clusterTitle)
                                node.seedGroupTitle.takeIf { it.isNotBlank() }?.let { append(" · ").append(it) }
                                seedLayerLabel(node.seedLayer).takeIf { it.isNotBlank() }?.let { append(" · ").append(it) }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("map_detail_source"),
                    )
                    if (!isSeedNode && linkedSeedTitles.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "关联相近知识点：" + linkedSeedTitles.joinToString("、"),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("map_detail_related_seed_points"),
                        )
                    }
                    if (isSeedNode && attributionTitles.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "关联锚点：" + attributionTitles.joinToString("、"),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("map_detail_attribution"),
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    if (isSeedNode) {
                        node.seedSummary?.takeIf { it.isNotBlank() }?.let { summary ->
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurface,
                                modifier = Modifier.testTag("map_detail_seed_summary"),
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    if (!isSeedNode || node.mastery != KnowledgeMastery.NOT_STARTED) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (node.inReview) {
                                Text(
                                    text = buildString {
                                        append("复习稳定度 ").append(formatStability(node.stability)).append(" 天")
                                        append(" · 已复习 ").append(node.reps).append(" 次")
                                        node.lastRating?.let { append(" · 最近自评：").append(ratingName(it)) }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurface,
                                )
                                node.dueDay?.takeIf { it.isNotBlank() }?.let { due ->
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "下次复习：$due" + if (node.mastery == KnowledgeMastery.MASTERED) " · 已掌握" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            } else {
                                Text(
                                    text = "尚未加入复习计划。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    }

                    Spacer(Modifier.height(14.dp))
                    if (isSeedNode && node.mastery == KnowledgeMastery.NOT_STARTED) {
                        // 灰点：该点简介（关联卡片正文）+「学习这个知识点」。
                        if (seedCard != null) {
                            Text(
                                text = "关联知识卡 · ${seedCard.level.label} · 约 ${seedCard.readMinutes} 分钟",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = seedCard.body,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurface,
                                modifier = Modifier.testTag("map_detail_seed_body"),
                            )
                            if (seedCard.tags.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "标签：" + seedCard.tags.joinToString("、"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        } else if (hasSeedDetail) {
                            Text(
                                text = "题库知识详情",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            SeedPointDetailSections(detail = seedDetail)
                        } else if (node.content.isNotBlank()) {
                            MarkdownText(
                                markdown = node.content,
                                modifier = Modifier.testTag("map_detail_content"),
                                fontSize = 15.sp,
                                throttleMs = 0L,
                            )
                        } else {
                            Text(
                                text = "这个知识点暂时没有更多简介。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        // 给固定底部操作区留出滚动空间（按钮在下方固定显示，不随正文滚走）。
                        Spacer(Modifier.height(76.dp))
                    } else {
                        if (isSeedNode && node.linkedNoteTitles.size > 1) {
                            Text(
                                text = "关联要点：" + node.linkedNoteTitles.joinToString("、"),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.testTag("map_detail_linked_notes"),
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (node.content.isNotBlank()) {
                            MarkdownText(
                                markdown = node.content,
                                modifier = Modifier.testTag("map_detail_content"),
                                fontSize = 15.sp,
                                throttleMs = 0L,
                            )
                        } else {
                            Text(
                                text = if (isSeedNode) "这个知识点还没有生成要点正文；可以先去复习，或从关联卡片继续学习。" else "这个知识点还没有详细内容。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        if (isSeedNode && seedCard == null && hasSeedDetail) {
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "知识要点参考",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            SeedPointDetailSections(detail = seedDetail)
                        }
                        Spacer(Modifier.height(18.dp))
                        Spacer(Modifier.height(76.dp))
                    }
                }
                // 固定底部操作区：不随正文滚动，灰点的「学习这个知识点」与已点亮点的「去复习」始终可见。
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.background,
                    tonalElevation = 0.dp,
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                        if (isSeedNode && node.mastery == KnowledgeMastery.NOT_STARTED) {
                            if (seedCard != null || hasSeedDetail) {
                                LearnButton(
                                    onClick = {
                                        if (seedCard != null) onLearnCard(seedCard)
                                        else node.seedPointId?.let(onLearnSeedId)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("map_detail_learn"),
                                ) {
                                    Icon(LearnIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("学习这个知识点", style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(Modifier.height(10.dp))
                            }
                            LearnOutlinedButton(
                                onClick = onOpenNotes,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("map_detail_notes"),
                            ) {
                                Text("查看知识要点")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (node.inReview && node.reviewItemId != null) {
                                    LearnButton(
                                        onClick = { onStartReview(node.reviewItemId) },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("map_detail_review"),
                                    ) {
                                        Text("去复习")
                                    }
                                }
                                LearnOutlinedButton(
                                    onClick = onOpenNotes,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("map_detail_notes"),
                                ) {
                                    Text("查看知识要点")
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

private fun masteryColor(
    mastery: KnowledgeMastery,
    correct: Color,
    tertiary: Color,
    outline: Color,
): Color = when (mastery) {
    KnowledgeMastery.MASTERED -> correct
    KnowledgeMastery.LEARNING -> tertiary
    KnowledgeMastery.NOT_STARTED -> outline
}

private fun formatStability(value: Double): String =
    if (value >= 10.0) String.format(java.util.Locale.CHINA, "%.0f", value)
    else String.format(java.util.Locale.CHINA, "%.1f", value)

private fun ratingName(rating: Int): String = when (rating) {
    1 -> "忘记"
    2 -> "模糊"
    3 -> "记得"
    4 -> "轻松"
    else -> "未评价"
}

/** 内容 v4 来源层 → 详情页展示标签。 */
private fun seedLayerLabel(layer: String): String = when (layer) {
    "v1" -> "基础锚点"
    "ext", "gext" -> "扩展锚点"
    "jfine" -> "细点"
    "gks" -> "知识层"
    "restructure" -> "重构知识点"
    "v2" -> "章节知识点"
    "job" -> "岗位"
    "legacy" -> "经典种子"
    else -> ""
}

/**
 * 2.0.0 题库知识详情：按题库已有字段有条件展示（范围 / 课标 / 知识讲解 / 要点 / 聚焦 / 公式 / 方法 /
 * 误区 / 边界 / 不考范围 / 映射说明 / 岗位画像 / 关联课程 / 来源补充）。不改写原文。
 */
@Composable
private fun SeedPointDetailSections(detail: SeedPointDetail) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().testTag("map_detail_sections"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (detail.scope.isNotBlank()) DetailTextSection("考查范围", detail.scope, "map_detail_scope")
        if (detail.contentRequirements.isNotEmpty()) {
            DetailBulletSection("课标要求", detail.contentRequirements, "map_detail_curriculum_requirements")
        }
        if (detail.curriculumRef.isNotBlank()) DetailTextSection("课标索引", detail.curriculumRef, "map_detail_curriculum_ref")
        if (detail.knowledge.isNotEmpty()) DetailKnowledgeSection(detail.knowledge)
        if (detail.keyPoints.isNotEmpty()) DetailBulletSection("知识要点", detail.keyPoints, "map_detail_key_points")
        if (detail.examFocus.isNotBlank()) DetailTextSection("考试聚焦", detail.examFocus, "map_detail_exam_focus")
        if (detail.formulas.isNotEmpty()) DetailBulletSection("公式", detail.formulas, "map_detail_formulas")
        if (detail.methods.isNotEmpty()) DetailBulletSection("方法", detail.methods, "map_detail_methods")
        if (detail.commonMistakes.isNotEmpty()) DetailBulletSection("常见误区", detail.commonMistakes, "map_detail_mistakes")
        if (detail.boundary.isNotBlank()) DetailTextSection("考查边界", detail.boundary, "map_detail_boundary")
        if (detail.avoid.isNotBlank()) DetailTextSection("不考范围", detail.avoid, "map_detail_avoid")
        val meta = buildList {
            if (detail.grades.isNotEmpty()) add("适用年级：" + detail.grades.joinToString("、"))
            if (detail.domain.isNotBlank()) add("领域：" + detail.domain)
            if (detail.difficulty.isNotBlank()) add("难度：" + detail.difficulty)
        }.joinToString(" · ")
        if (meta.isNotBlank()) {
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("map_detail_meta"),
            )
        }
        if (detail.mappingNote.isNotBlank()) DetailTextSection("重构说明", detail.mappingNote, "map_detail_mapping_note")
        if (detail.jobProfile.isNotEmpty()) DetailJobProfileSection(detail.jobProfile)
        if (detail.mappedCourses.isNotEmpty()) DetailBulletSection("关联课程", detail.mappedCourses, "map_detail_mapped_courses")
        if (detail.examPapers.isNotEmpty()) DetailBulletSection("岗位模拟卷", detail.examPapers, "map_detail_exam_papers")
        if (detail.sourceNote.isNotBlank()) DetailTextSection("来源补充", detail.sourceNote, "map_detail_source_note")
    }
}

@Composable
private fun DetailSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun DetailTextSection(title: String, body: String, tag: String) {
    Column(modifier = Modifier.fillMaxWidth().testTag(tag)) {
        DetailSectionTitle(title)
        Spacer(Modifier.height(3.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun DetailBulletSection(title: String, items: List<String>, tag: String) {
    Column(modifier = Modifier.fillMaxWidth().testTag(tag)) {
        DetailSectionTitle(title)
        Spacer(Modifier.height(3.dp))
        items.forEach { item ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DetailKnowledgeSection(blocks: List<SeedKnowledgeBlock>) {
    Column(modifier = Modifier.fillMaxWidth().testTag("map_detail_knowledge")) {
        DetailSectionTitle("知识讲解")
        Spacer(Modifier.height(3.dp))
        blocks.forEach { block ->
            if (block.heading.isNotBlank()) {
                Text(
                    text = block.heading,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                )
            }
            block.bullets.forEach { bullet ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailJobProfileSection(lines: List<SeedProfileLine>) {
    Column(modifier = Modifier.fillMaxWidth().testTag("map_detail_job_profile")) {
        DetailSectionTitle("岗位画像")
        Spacer(Modifier.height(3.dp))
        lines.forEach { line ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (line.label.isBlank()) line.value else "${line.label}：${line.value}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
