package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.knowledge.KnowledgeCluster
import com.mychen.learnharness.domain.knowledge.KnowledgeMapBuilder
import com.mychen.learnharness.domain.knowledge.KnowledgeMastery
import com.mychen.learnharness.domain.knowledge.KnowledgeNode
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedMapBuilder
import com.mychen.learnharness.domain.seed.SeedStarLayout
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
import kotlin.math.cos
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private enum class KnowledgeViewMode { CLOUD, BLOCK }

/**
 * 知识云图（云图 / 框图 两种视图）+ 节点详情（1.9.4：预置知识星系 + 我的星团）。
 *
 * - 传入 [seedCatalog] + [learningProfile] 时经 [SeedMapBuilder] 合并：每星系一张卡（卡内双指缩放/拖动/重置）；
 *   未开始 = 灰点、学习中 = 领域色微亮、已掌握 = 领域色高亮 + 较大光晕；未被种子吸收的笔记/复习由
 *   [KnowledgeMapBuilder] 聚成「我的星团」，以中性星点显示（亮度随掌握度）。
 * - 点亮方式：从种子卡/灰点「学习」记录会话→种子点显式关联（[seedSessionLinks]）+ 笔记标题/别名自动匹配；
 *   对应笔记与复习被种子点吸收，不重复显示白星。
 * - 灰点详情：简介 + 关联卡片正文 +「学习这个知识点」；已点亮：掌握度/稳定度/复习次数/下次复习 + 要点正文
 *   + 去复习/查看知识要点。操作按钮固定在底部，不随正文滚走。
 * - 框图以每星系一棵树展示相同灰/亮规则，不缩放；连线只表示同一星系/来源，不假装 AI 推理链。
 * - 未传种子参数时完全回退原 [KnowledgeMapBuilder] 行为（兼容旧测试/缺资源兜底）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeMapScreen(
    notes: List<NotePoint>,
    review: ReviewUiState,
    onOpenMenu: () -> Unit,
    onStartReview: (String) -> Boolean = { false },
    onOpenNotes: () -> Unit = {},
    onStartLearning: () -> Unit = {},
    /** 1.9.4 种子内容库：预置知识星系（灰点/领域色微亮/高亮+光晕）+ 我的星团（中性星点）。 */
    seedCatalog: SeedCatalog? = null,
    learningProfile: LearningProfile? = null,
    /** 显式会话 → 种子点映射（从种子卡/灰点进入学习时记录）。 */
    seedSessionLinks: Map<String, String> = emptyMap(),
    /** 灰点详情里的「学习这个知识点」：复用发现卡学习流程（会自动记录会话↔种子点映射）。 */
    onLearnCard: (DiscoverCard) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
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
    val seedModeActive = data.clusters.any { it.seedCluster }
    var modeName by rememberSaveable { mutableStateOf(KnowledgeViewMode.CLOUD.name) }
    val mode = runCatching { KnowledgeViewMode.valueOf(modeName) }.getOrDefault(KnowledgeViewMode.CLOUD)
    var selectedNodeId by rememberSaveable { mutableStateOf<String?>(null) }
    var showInfo by rememberSaveable { mutableStateOf(false) }

    val masteredCount = data.nodes.count { it.mastery == KnowledgeMastery.MASTERED }
    val learningCount = data.nodes.count { it.mastery == KnowledgeMastery.LEARNING }
    val notStartedCount = data.nodes.count { it.mastery == KnowledgeMastery.NOT_STARTED }
    val selectedNode = selectedNodeId?.let { id -> data.nodes.firstOrNull { it.id == id } }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabHeader(
            onOpenMenu = onOpenMenu,
            menuTag = "map_open_menu",
            modifier = Modifier.statusBarsPadding(),
        ) {
            LearnIconButton(
                icon = LearnIcons.Info,
                contentDescription = "云图说明",
                onClick = { showInfo = true },
                tint = MaterialTheme.colorScheme.onSurface,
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
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 2.dp, bottom = 2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("map_summary"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val correct = LocalLearnColors.current.correct
                    // 有种子星系时图例用中性亮度（已掌握最亮），避免与领域色/白星混淆。
                    MasteryLegendDot(
                        color = if (seedModeActive) colors.onSurface else correct,
                        label = "已掌握",
                        count = masteredCount,
                    )
                    Spacer(Modifier.width(10.dp))
                    MasteryLegendDot(
                        color = if (seedModeActive) colors.onSurfaceVariant else LearnPalette.Warning,
                        label = "学习中",
                        count = learningCount,
                    )
                    Spacer(Modifier.width(10.dp))
                    MasteryLegendDot(color = colors.outline, label = "未开始", count = notStartedCount)
                    Spacer(Modifier.weight(1f))
                    KnowledgeModeToggle(
                        mode = mode,
                        onSelect = { modeName = it.name },
                    )
                }
            }

            if (mode == KnowledgeViewMode.CLOUD) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f).testTag("map_cloud_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(data.clusters, key = { it.id }) { cluster ->
                        if (seedModeActive) {
                            // 1.9.4 v2 星图：星系内按真实关联聚成小簇、固定随机、不显示标题。
                            ClusterStarFieldBand(
                                cluster = cluster,
                                onNodeClick = { selectedNodeId = it.id },
                            )
                        } else {
                            // 无种子范围的旧回退：沿用 1.9.3 带标题的云图。
                            ClusterCloudBand(
                                cluster = cluster,
                                onNodeClick = { selectedNodeId = it.id },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f).testTag("map_block_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(data.clusters, key = { it.id }) { cluster ->
                        ClusterBlockDiagram(
                            cluster = cluster,
                            onNodeClick = { selectedNodeId = it.id },
                        )
                    }
                }
            }
        }
    }

    if (selectedNode != null) {
        val selectedCluster = data.clusters.firstOrNull { it.id == selectedNode.clusterId }
        val selectedSeedCard = selectedNode.seedCardId?.let { seedCatalog?.card(it) }
        val selectedSeedColor = selectedCluster
            ?.takeIf { it.seedCluster }
            ?.let { parseSeedColor(it.color) }
        KnowledgeNodeDialog(
            node = selectedNode,
            seedCard = selectedSeedCard,
            seedColor = selectedSeedColor,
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
                        text = "云图按你选择的学段与学习方向展示预置知识星系。星图只画星点、不常驻标题，点按任意星点，在详情里查看标题、简介与内容。每个星系内部按真实关联（人工标注的主题/先修关系，以及同一学习会话产生的要点）聚成 2–3 点小簇：相关的点靠近、只连相关点。未开始是灰点，学习中亮起领域色微光，已掌握是领域色高亮并带较大光晕；不在种子库里的自学要点以中性星点显示在「我的星团」，亮度随掌握程度变化，我的星团不连线。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "点亮方式：从种子卡或灰点「学习」时记录对应关系；从对话自学时，要点标题与种子点标题或别名一致或包含时也会点亮；对应笔记与复习会归入种子点，不重复显示。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "星图采用固定随机布局：同一星系每次打开位置稳定、错落有致，不再排成网格。每个星系卡可双指缩放、拖动平移；点按星点查看知识点与掌握程度。框图保留知识点标题，以每星系一棵树展示相同的灰/亮规则，不缩放。连线只表示主题/先修或同一学习会话的关联，不表示推理链。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "掌握规则：最近一次自评「记得/轻松」且复习稳定度 ≥ 7 天为「已掌握」；有复习记录但未达到为「学习中」；未入队或尚未复习为「未开始」。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "云图只按知识要点与复习记录聚类，当前不包含自动推理链，也不会伪造推理链。",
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
private fun KnowledgeModeToggle(mode: KnowledgeViewMode, onSelect: (KnowledgeViewMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            listOf(
                KnowledgeViewMode.CLOUD to "云图",
                KnowledgeViewMode.BLOCK to "框图",
            ).forEach { (value, label) ->
                val selected = mode == value
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onSelect(value) },
                        )
                        .testTag(if (value == KnowledgeViewMode.CLOUD) "map_mode_cloud" else "map_mode_block"),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) colors.primary else Color.Transparent,
                    contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClusterCloudBand(
    cluster: KnowledgeCluster,
    onNodeClick: (KnowledgeNode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isSeed = cluster.seedCluster
    val domain = if (isSeed) parseSeedColor(cluster.color) else null
    val accent = domain ?: colors.onSurfaceVariant
    val headerColor = if (isSeed && cluster.nodes.none { it.mastery != KnowledgeMastery.NOT_STARTED }) {
        accent.copy(alpha = 0.55f)
    } else {
        accent
    }
    val nodes = cluster.nodes
    val gridRows = if (nodes.size > 8) (nodes.size + 2) / 3 else 0
    val bandHeight = when {
        isSeed && nodes.size <= 3 -> 204.dp
        isSeed -> 252.dp
        nodes.size <= 4 -> 206.dp
        nodes.size <= 8 -> 256.dp
        else -> maxOf(312.dp, (gridRows * 86 + 8).dp)
    }
    val shape = RoundedCornerShape(12.dp)
    // 1.9.3：每个聚类卡片内可双指缩放 / 拖动平移（0.7×–3.5×）；点按节点仍打开详情。
    var zoom by rememberSaveable(cluster.id) { mutableStateOf(1f) }
    var panX by rememberSaveable(cluster.id) { mutableStateOf(0f) }
    var panY by rememberSaveable(cluster.id) { mutableStateOf(0f) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(headerColor),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = cluster.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${nodes.size} 个知识点",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("map_cloud_canvas")
                    .semantics {
                        // 无障碍：读出当前缩放倍数（也便于自动化验证双指缩放）。
                        stateDescription = "缩放 ${(zoom * 10).roundToInt() / 10f} 倍"
                    }
                    .pointerInput(cluster.id) {
                        detectMapTapAndTransform(
                            onTransform = { centroid, pan, gestureZoom ->
                                val newZoom = (zoom * gestureZoom).coerceIn(0.7f, 3.5f)
                                val factor = newZoom / zoom
                                val center = Offset(size.width / 2f, size.height / 2f)
                                var next = (centroid - center) * (1f - factor) + Offset(panX, panY) * factor + pan
                                val maxX = size.width * newZoom * 0.6f
                                val maxY = size.height * newZoom * 0.6f
                                next = Offset(next.x.coerceIn(-maxX, maxX), next.y.coerceIn(-maxY, maxY))
                                zoom = newZoom
                                panX = next.x
                                panY = next.y
                            },
                            onTap = { tap ->
                                // 轻触命中检测：把屏幕坐标逆变换回节点布局坐标后判断落在哪个节点上。
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val original = (tap - center - Offset(panX, panY)) / zoom + center
                                val widthDp = size.width.toDp()
                                val heightDp = size.height.toDp()
                                val hitWidth = if (cluster.seedCluster) seedNodeWidth(cluster.nodes.size) else 108.dp
                                val hitHeight = 80.dp
                                val positions = if (cluster.seedCluster) {
                                    seedCloudPositions(
                                        count = cluster.nodes.size,
                                        width = widthDp,
                                        height = heightDp,
                                        nodeWidth = hitWidth,
                                        nodeHeight = hitHeight,
                                    )
                                } else {
                                    cloudPositions(
                                        count = cluster.nodes.size,
                                        seed = cluster.id.hashCode(),
                                        width = widthDp,
                                        height = heightDp,
                                        nodeWidth = hitWidth,
                                        nodeHeight = hitHeight,
                                    )
                                }
                                val hit = positions.indexOfFirst { (x, y) ->
                                    val left = x.toPx()
                                    val top = y.toPx()
                                    original.x >= left && original.x <= left + hitWidth.toPx() &&
                                        original.y >= top && original.y <= top + hitHeight.toPx()
                                }
                                if (hit >= 0) onNodeClick(cluster.nodes[hit])
                            },
                        )
                    },
            ) {
                // 种子星系：节点多（每星系 3–8 个点），用居中网格避免重叠；非种子星团沿用黄金角星云。
                // 108dp：7–8 个汉字的 14sp 标题可在一行内放下（如「条件概率的定义」），避免单字换行。
                val nodeWidth = if (isSeed) seedNodeWidth(nodes.size) else 108.dp
                val nodeHeight = 80.dp
                val positions = remember(nodes, cluster.id, isSeed, maxWidth, maxHeight, nodeWidth) {
                    if (isSeed) {
                        seedCloudPositions(
                            count = nodes.size,
                            width = maxWidth,
                            height = maxHeight,
                            nodeWidth = nodeWidth,
                            nodeHeight = nodeHeight,
                        )
                    } else {
                        cloudPositions(
                            count = nodes.size,
                            seed = cluster.id.hashCode(),
                            width = maxWidth,
                            height = maxHeight,
                            nodeWidth = nodeWidth,
                            nodeHeight = nodeHeight,
                        )
                    }
                }
                val centerX = maxWidth / 2
                val centerY = maxHeight / 2
                val starSeed = cluster.id.hashCode() and 0x7fffffff
                Box(
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = panX
                        translationY = panY
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    },
                ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    // 1.9.4 领域色星云：只有点亮的星系才有淡淡光晕（未开始仍是中性灰点）。
                    if (isSeed && domain != null) {
                        val lit = nodes.withIndex().filter { it.value.mastery != KnowledgeMastery.NOT_STARTED }
                        if (lit.isNotEmpty()) {
                            val mastered = nodes.any { it.mastery == KnowledgeMastery.MASTERED }
                            val nebulaCenter = Offset(size.width * 0.5f, size.height * 0.52f)
                            val nebulaRadius = size.maxDimension * 0.66f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        domain.copy(alpha = if (mastered) 0.13f else 0.08f),
                                        domain.copy(alpha = 0.03f),
                                        Color.Transparent,
                                    ),
                                    center = nebulaCenter,
                                    radius = nebulaRadius,
                                ),
                                radius = nebulaRadius,
                                center = nebulaCenter,
                            )
                            for ((index, node) in lit) {
                                val (x, y) = positions.getOrNull(index) ?: continue
                                val center = Offset(x.toPx() + nodeWidth.toPx() / 2, y.toPx() + 20.dp.toPx())
                                val radius = size.maxDimension * if (node.mastery == KnowledgeMastery.MASTERED) 0.42f else 0.30f
                                val alpha = if (node.mastery == KnowledgeMastery.MASTERED) 0.26f else 0.14f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            domain.copy(alpha = alpha),
                                            domain.copy(alpha = alpha * 0.35f),
                                            Color.Transparent,
                                        ),
                                        center = center,
                                        radius = radius,
                                    ),
                                    radius = radius,
                                    center = center,
                                )
                            }
                        }
                    }
                    // 极淡的星点（中性或领域色尘埃；对齐桌面版云图的星野气质）
                    for (i in 0 until 14) {
                        val angle = ((starSeed + i * 53) % 360) * Math.PI / 180.0
                        val r = size.minDimension * (0.22f + 0.24f * ((i * 7) % 5) / 5f)
                        drawCircle(
                            color = accent.copy(alpha = if (isSeed) 0.22f else 0.30f),
                            radius = (1.1f + (i % 3) * 0.35f).dp.toPx(),
                            center = Offset(
                                centerX.toPx() + (cos(angle) * r).toFloat(),
                                centerY.toPx() + (sin(angle) * r * 0.8f).toFloat(),
                            ),
                        )
                    }
                    // 星系/同源连线（只表示同一星系或同一来源，不声称推理关系）
                    if (nodes.size > 1) {
                        val centers = positions.map { (x, y) ->
                            Offset(x.toPx() + nodeWidth.toPx() / 2, y.toPx() + 20.dp.toPx())
                        }
                        for (i in centers.indices) {
                            val next = centers.getOrNull(i + 1)
                            if (next != null) {
                                drawLine(
                                    color = accent.copy(alpha = if (isSeed) 0.24f else 0.42f),
                                    start = centers[i],
                                    end = next,
                                    strokeWidth = 1.1.dp.toPx(),
                                )
                            }
                            if (i + 2 < centers.size) {
                                drawLine(
                                    color = accent.copy(alpha = if (isSeed) 0.11f else 0.20f),
                                    start = centers[i],
                                    end = centers[i + 2],
                                    strokeWidth = 0.9.dp.toPx(),
                                )
                            }
                        }
                    }
                }
                nodes.forEachIndexed { index, node ->
                    val (x, y) = positions[index]
                    val density = LocalDensity.current
                    val left = with(density) { x.roundToPx() }
                    val top = with(density) { y.roundToPx() }
                    Column(
                        modifier = Modifier
                            .width(nodeWidth)
                            .offset { IntOffset(left, top) }
                            .clip(RoundedCornerShape(12.dp))
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("map_node_${node.id}")
                            .semantics {
                                role = Role.Button
                                contentDescription = "${node.title}，${node.mastery.label}"
                                onClick(label = null) {
                                    onNodeClick(node)
                                    true
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MapStar(
                            mastery = node.mastery,
                            tint = domain ?: colors.onSurface,
                            seed = isSeed,
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = node.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (node.mastery == KnowledgeMastery.NOT_STARTED) colors.onSurfaceVariant else colors.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                }
                if (zoom != 1f || panX != 0f || panY != 0f) {
                    LearnIconButton(
                        icon = LearnIcons.Refresh,
                        contentDescription = "重置视图",
                        onClick = {
                            zoom = 1f
                            panX = 0f
                            panY = 0f
                        },
                        tint = colors.onSurfaceVariant,
                        iconSize = 18.dp,
                        buttonSize = 40.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("map_cloud_reset"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClusterStarFieldBand(
    cluster: KnowledgeCluster,
    onNodeClick: (KnowledgeNode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isSeed = cluster.seedCluster
    val domain = if (isSeed) parseSeedColor(cluster.color) else null
    val accent = domain ?: colors.onSurfaceVariant
    val headerColor = if (isSeed && cluster.nodes.none { it.mastery != KnowledgeMastery.NOT_STARTED }) {
        accent.copy(alpha = 0.55f)
    } else {
        accent
    }
    val nodes = cluster.nodes
    // 1.9.4 v2：星图不显示标题，星系卡高度收紧；种子星系按点数 196/224dp，我的星团按数量略增高。
    val bandHeight = when {
        isSeed && nodes.size <= 3 -> 196.dp
        isSeed -> 224.dp
        nodes.size <= 2 -> 176.dp
        nodes.size <= 4 -> 196.dp
        nodes.size <= 8 -> 224.dp
        else -> maxOf(240.dp, (224 + (nodes.size - 8) * 16).dp)
    }
    var zoom by rememberSaveable(cluster.id) { mutableStateOf(1f) }
    var panX by rememberSaveable(cluster.id) { mutableStateOf(0f) }
    var panY by rememberSaveable(cluster.id) { mutableStateOf(0f) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(headerColor))
                Spacer(Modifier.width(7.dp))
                Text(
                    text = cluster.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${nodes.size} 个知识点",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("map_cloud_canvas")
                    .semantics {
                        // 无障碍：读出当前缩放倍数（也便于自动化验证双指缩放）。
                        stateDescription = "缩放 ${(zoom * 10).roundToInt() / 10f} 倍"
                    }
                    .pointerInput(cluster.id, nodes) {
                        detectMapTapAndTransform(
                            onTransform = { centroid, pan, gestureZoom ->
                                val newZoom = (zoom * gestureZoom).coerceIn(0.7f, 3.5f)
                                val factor = newZoom / zoom
                                val center = Offset(size.width / 2f, size.height / 2f)
                                var next = (centroid - center) * (1f - factor) + Offset(panX, panY) * factor + pan
                                val maxX = size.width * newZoom * 0.6f
                                val maxY = size.height * newZoom * 0.6f
                                next = Offset(next.x.coerceIn(-maxX, maxX), next.y.coerceIn(-maxY, maxY))
                                zoom = newZoom
                                panX = next.x
                                panY = next.y
                            },
                            onTap = { tap ->
                                // 星图没有标题/矩形命中框：在逆变换后的坐标里找最近的星点中心（≤ 26dp）。
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val original = (tap - center - Offset(panX, panY)) / zoom + center
                                val plan = buildStarFieldPlan(cluster, size.width.toDp().value, size.height.toDp().value)
                                var best = -1
                                var bestDist = Float.MAX_VALUE
                                plan.positions.forEachIndexed { index, (x, y) ->
                                    val distance = hypot(original.x - x.dp.toPx(), original.y - y.dp.toPx())
                                    if (distance < bestDist) {
                                        bestDist = distance
                                        best = index
                                    }
                                }
                                if (best >= 0 && bestDist <= 26.dp.toPx()) {
                                    onNodeClick(cluster.nodes[best])
                                }
                            },
                        )
                    },
            ) {
                val plan = remember(nodes, cluster.id, maxWidth, maxHeight) {
                    buildStarFieldPlan(cluster, maxWidth.value, maxHeight.value)
                }
                val positions = plan.positions
                val centerX = maxWidth / 2
                val centerY = maxHeight / 2
                val starSeed = cluster.id.hashCode() and 0x7fffffff
                val density = LocalDensity.current
                Box(
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = panX
                        translationY = panY
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    },
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val centers = positions.map { (x, y) -> Offset(x.dp.toPx(), y.dp.toPx()) }
                        // 领域色星云：只有点亮的星系才有淡淡光晕（未开始仍是中性灰点）。
                        if (isSeed && domain != null) {
                            val lit = nodes.withIndex().filter { it.value.mastery != KnowledgeMastery.NOT_STARTED }
                            if (lit.isNotEmpty()) {
                                val mastered = nodes.any { it.mastery == KnowledgeMastery.MASTERED }
                                val nebulaCenter = Offset(size.width * 0.5f, size.height * 0.52f)
                                val nebulaRadius = size.maxDimension * 0.66f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            domain.copy(alpha = if (mastered) 0.13f else 0.08f),
                                            domain.copy(alpha = 0.03f),
                                            Color.Transparent,
                                        ),
                                        center = nebulaCenter,
                                        radius = nebulaRadius,
                                    ),
                                    radius = nebulaRadius,
                                    center = nebulaCenter,
                                )
                                for ((index, node) in lit) {
                                    val center = centers.getOrNull(index) ?: continue
                                    val radius = size.maxDimension * if (node.mastery == KnowledgeMastery.MASTERED) 0.42f else 0.30f
                                    val alpha = if (node.mastery == KnowledgeMastery.MASTERED) 0.26f else 0.14f
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                domain.copy(alpha = alpha),
                                                domain.copy(alpha = alpha * 0.35f),
                                                Color.Transparent,
                                            ),
                                            center = center,
                                            radius = radius,
                                        ),
                                        radius = radius,
                                        center = center,
                                    )
                                }
                            }
                        }
                        // 极淡的星点（领域色或中性尘埃；对齐桌面版云图的星野气质）
                        for (i in 0 until 14) {
                            val angle = ((starSeed + i * 53) % 360) * Math.PI / 180.0
                            val r = size.minDimension * (0.22f + 0.24f * ((i * 7) % 5) / 5f)
                            drawCircle(
                                color = accent.copy(alpha = if (isSeed) 0.22f else 0.30f),
                                radius = (1.1f + (i % 3) * 0.35f).dp.toPx(),
                                center = Offset(
                                    centerX.toPx() + (cos(angle) * r).toFloat(),
                                    centerY.toPx() + (sin(angle) * r * 0.8f).toFloat(),
                                ),
                            )
                        }
                        // 只连接真实关联的点（主题/先修 + 同一学习会话）；「我的星团」不连线。
                        for ((a, b) in plan.edges) {
                            val from = centers.getOrNull(a) ?: continue
                            val to = centers.getOrNull(b) ?: continue
                            val aLit = nodes[a].mastery != KnowledgeMastery.NOT_STARTED
                            val bLit = nodes[b].mastery != KnowledgeMastery.NOT_STARTED
                            val alpha = when {
                                aLit && bLit -> 0.52f
                                aLit || bLit -> 0.38f
                                else -> 0.20f
                            }
                            drawLine(
                                color = accent.copy(alpha = alpha),
                                start = from,
                                end = to,
                                strokeWidth = 1.1.dp.toPx(),
                            )
                        }
                    }
                    nodes.forEachIndexed { index, node ->
                        val (x, y) = positions.getOrNull(index) ?: return@forEachIndexed
                        // 只画星点（不常驻标题）；40dp 星点命中区以星点中心对齐；点按看详情。
                        val left = with(density) { (x.dp - 20.dp).roundToPx() }
                        val top = with(density) { (y.dp - 20.dp).roundToPx() }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .offset { IntOffset(left, top) }
                                .testTag("map_node_${node.id}")
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "${node.title}，${node.mastery.label}"
                                    onClick(label = null) {
                                        onNodeClick(node)
                                        true
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            MapStar(
                                mastery = node.mastery,
                                tint = domain ?: colors.onSurface,
                                seed = isSeed,
                            )
                        }
                    }
                }
                if (zoom != 1f || panX != 0f || panY != 0f) {
                    LearnIconButton(
                        icon = LearnIcons.Refresh,
                        contentDescription = "重置视图",
                        onClick = {
                            zoom = 1f
                            panX = 0f
                            panY = 0f
                        },
                        tint = colors.onSurfaceVariant,
                        iconSize = 18.dp,
                        buttonSize = 40.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("map_cloud_reset"),
                    )
                }
            }
        }
    }
}

/** 当前星系内可见种子点之间的关联边（内容标注 + 同会话；返回节点下标对，供布局与绘图共用）。 */
private fun relatedNodeEdges(nodes: List<KnowledgeNode>): List<Pair<Int, Int>> {
    val indexByPointId = HashMap<String, Int>()
    nodes.forEachIndexed { index, node -> node.seedPointId?.let { indexByPointId[it] = index } }
    val edges = LinkedHashSet<Pair<Int, Int>>()
    nodes.forEachIndexed { index, node ->
        for (rid in node.seedRelatedPointIds) {
            val other = indexByPointId[rid] ?: continue
            if (other == index) continue
            edges += minOf(index, other) to maxOf(index, other)
        }
    }
    return edges.toList()
}

/** 星图布局方案：星点中心（dp）与需要绘制的关联边。 */
private data class StarFieldPlan(
    val positions: List<Pair<Float, Float>>,
    val edges: List<Pair<Int, Int>>,
)

/**
 * 种子模式星图：种子星系按关联小簇聚拢并只连相关点；「我的星团」随机散布、不连线。
 * 位置由 cluster.id 的哈希固定，同一星系每次打开一致。
 */
private fun buildStarFieldPlan(cluster: KnowledgeCluster, widthDp: Float, heightDp: Float): StarFieldPlan {
    val count = cluster.nodes.size
    if (count <= 0) return StarFieldPlan(emptyList(), emptyList())
    val edges = if (cluster.seedCluster) relatedNodeEdges(cluster.nodes) else emptyList()
    val groups = SeedStarLayout.groupsOf(count, edges)
    val positions = SeedStarLayout.layout(count, widthDp, heightDp, groups, cluster.id.hashCode())
    return StarFieldPlan(positions = positions, edges = edges)
}

@Composable
private fun ClusterBlockDiagram(
    cluster: KnowledgeCluster,
    onNodeClick: (KnowledgeNode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isSeed = cluster.seedCluster
    val domain = if (isSeed) parseSeedColor(cluster.color) else null
    val accent = domain ?: colors.onSurfaceVariant
    val headerColor = if (isSeed && cluster.nodes.none { it.mastery != KnowledgeMastery.NOT_STARTED }) {
        accent.copy(alpha = 0.55f)
    } else {
        accent
    }
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(headerColor))
                Spacer(Modifier.width(7.dp))
                Text(
                    text = cluster.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${cluster.nodes.size} 个",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            cluster.nodes.forEachIndexed { index, node ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 树形连接线：一根竖脊 + 通向每个方框的横线
                    Canvas(modifier = Modifier.width(24.dp).height(58.dp)) {
                        val x = 8.dp.toPx()
                        val color = accent.copy(alpha = if (index == 0) 0.55f else 0.35f)
                        drawLine(
                            color = color,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 2.dp.toPx(),
                        )
                        drawLine(
                            color = color,
                            start = Offset(x, size.height / 2),
                            end = Offset(size.width, size.height / 2),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }
                    // 与云图相同的灰/亮规则：种子点未开始灰、学习中领域色、已掌握领域色高亮；自学的星点为中性色。
                    val nodeColor = mapNodeColor(node = node, isSeed = isSeed, domain = domain, colors = colors)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) { onNodeClick(node) }
                            .testTag("block_node_${node.id}"),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (node.mastery == KnowledgeMastery.NOT_STARTED) colors.outlineVariant
                            else nodeColor.copy(alpha = 0.55f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(nodeColor),
                            )
                            Spacer(Modifier.width(9.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = node.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (node.seedPointId != null && node.mastery == KnowledgeMastery.NOT_STARTED) {
                                        "未开始 · 点开看简介"
                                    } else {
                                        masteryDetail(node)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = LearnIcons.ChevronRight,
                                contentDescription = "查看 ${node.title}",
                                tint = colors.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeNodeDialog(
    node: KnowledgeNode,
    seedCard: DiscoverCard? = null,
    seedColor: Color? = null,
    onDismiss: () -> Unit,
    onStartReview: (String) -> Unit,
    onOpenNotes: () -> Unit,
    onLearnCard: (DiscoverCard) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val correct = LocalLearnColors.current.correct
    val isSeedNode = node.seedPointId != null
    val masteryColor = when {
        isSeedNode && node.mastery == KnowledgeMastery.NOT_STARTED -> colors.outline
        isSeedNode -> seedColor ?: colors.onSurface
        else -> masteryColor(node.mastery, correct, LearnPalette.Warning, colors.outline)
    }
    // 种子点未开始：灰色状态签；学习中/已掌握用领域色；普通节点沿用掌握度色。
    val chipColor = if (isSeedNode && node.mastery == KnowledgeMastery.NOT_STARTED) colors.onSurfaceVariant else masteryColor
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
                        text = if (isSeedNode) "来源：${node.sourceLabel} · ${node.clusterTitle}" else "来源：${node.sourceLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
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
                            if (seedCard != null) {
                                LearnButton(
                                    onClick = { onLearnCard(seedCard) },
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

/** 1.9.4 星点：种子星系按领域色（未开始灰点/学习中微亮/已掌握高亮+光晕）；自学星点为中性色、亮度按掌握度。 */
@Composable
private fun MapStar(
    mastery: KnowledgeMastery,
    tint: Color,
    seed: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val neutral = colors.onSurface
    val base = if (seed) tint else neutral
    Canvas(modifier = Modifier.size(40.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        if (mastery != KnowledgeMastery.NOT_STARTED) {
            val haloRadius = if (mastery == KnowledgeMastery.MASTERED) 19.dp.toPx() else 12.5.dp.toPx()
            val haloAlpha = when {
                mastery == KnowledgeMastery.MASTERED && seed -> 0.58f
                mastery == KnowledgeMastery.MASTERED -> 0.30f
                seed -> 0.30f
                else -> 0.16f
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        base.copy(alpha = haloAlpha),
                        base.copy(alpha = haloAlpha * 0.38f),
                        base.copy(alpha = 0f),
                    ),
                    center = center,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = center,
            )
        }
        val coreColor = when {
            seed -> when (mastery) {
                KnowledgeMastery.NOT_STARTED -> colors.outline.copy(alpha = 0.85f)
                else -> tint
            }
            else -> when (mastery) {
                KnowledgeMastery.MASTERED -> neutral
                KnowledgeMastery.LEARNING -> neutral.copy(alpha = 0.72f)
                KnowledgeMastery.NOT_STARTED -> colors.outline.copy(alpha = 0.7f)
            }
        }
        val coreRadius = when (mastery) {
            KnowledgeMastery.MASTERED -> 6.dp.toPx()
            KnowledgeMastery.LEARNING -> 4.6.dp.toPx()
            KnowledgeMastery.NOT_STARTED -> 3.dp.toPx()
        }
        drawCircle(color = coreColor, radius = coreRadius, center = center)
        if (mastery == KnowledgeMastery.MASTERED) {
            // 高亮核心：已掌握星点更亮、更实。
            drawCircle(
                color = Color.White.copy(alpha = if (seed) 0.85f else 0.5f),
                radius = coreRadius * 0.42f,
                center = center,
            )
        }
    }
}

/** 种子星系节点布局：按 1–4 列居中排布，最多两行（每星系 3–8 个点），避免重叠。 */
private fun seedNodeWidth(count: Int): Dp = when {
    count <= 4 -> 108.dp // 1–2 列：标题（最多 8 字）可单行显示
    count <= 6 -> 96.dp // 3 列
    else -> 84.dp // 4 列
}

private fun seedCloudPositions(
    count: Int,
    width: Dp,
    height: Dp,
    nodeWidth: Dp,
    nodeHeight: Dp,
): List<Pair<Dp, Dp>> {
    if (count <= 0) return emptyList()
    val columns = when {
        count <= 3 -> count
        count == 4 -> 2
        count <= 6 -> 3
        else -> 4
    }
    val rows = (count + columns - 1) / columns
    val maxX = (width - nodeWidth).coerceAtLeast(0.dp)
    val spanY = (height - nodeHeight).coerceAtLeast(0.dp)
    val slot = width / columns
    return List(count) { index ->
        val row = index / columns
        val col = index % columns
        val itemsInRow = minOf(columns, count - row * columns)
        val cx = slot * (col + 0.5f + (columns - itemsInRow) / 2f)
        val x = (cx - nodeWidth / 2).coerceIn(0.dp, maxX)
        val fy = if (rows <= 1) 0.5f else (row + 0.5f) / rows
        x to spanY * fy
    }
}

/** 框图与云图共用的节点颜色：种子点（灰/领域色）与自学星点（中性亮度）。 */
private fun mapNodeColor(
    node: KnowledgeNode,
    isSeed: Boolean,
    domain: Color?,
    colors: ColorScheme,
): Color = when {
    isSeed -> when (node.mastery) {
        KnowledgeMastery.MASTERED, KnowledgeMastery.LEARNING -> domain ?: colors.onSurface
        KnowledgeMastery.NOT_STARTED -> colors.outline
    }
    else -> when (node.mastery) {
        KnowledgeMastery.MASTERED -> colors.onSurface
        KnowledgeMastery.LEARNING -> colors.onSurface.copy(alpha = 0.72f)
        KnowledgeMastery.NOT_STARTED -> colors.outline
    }
}

/**
 * 云图星系卡手势：双指缩放/单指拖动/轻触节点。
 *
 * 与 Compose `detectTransformGestures` 的区别：不因「按在节点/按钮上」而中止（节点不再用 clickable，
 * 按在节点上开始的双指缩放也能正常进行）；轻触（未超过滑动阈值且按下未被其它按钮消费）才触发点按，
 * 拖动/缩放会消费移动事件，因此不会在抬手时误开节点详情。
 */
private suspend fun PointerInputScope.detectMapTapAndTransform(
    onTransform: (centroid: Offset, pan: Offset, zoom: Float) -> Unit,
    onTap: (Offset) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val touchSlop = viewConfiguration.touchSlop
        var pastTouchSlop = false
        var accumulatedPan = Offset.Zero
        var accumulatedZoom = 1f
        var lastEvent: androidx.compose.ui.input.pointer.PointerEvent
        do {
            lastEvent = awaitPointerEvent()
            val zoomChange = lastEvent.calculateZoom()
            val panChange = lastEvent.calculatePan()
            if (!pastTouchSlop) {
                accumulatedZoom *= zoomChange
                accumulatedPan += panChange
                if (accumulatedPan.getDistance() > touchSlop || abs(accumulatedZoom - 1f) > 0.04f) {
                    pastTouchSlop = true
                }
            }
            if (pastTouchSlop) {
                if (zoomChange != 1f || panChange != Offset.Zero) {
                    onTransform(lastEvent.calculateCentroid(useCurrent = false), panChange, zoomChange)
                }
                lastEvent.changes.forEach { change ->
                    if (change.position != change.previousPosition) change.consume()
                }
            }
        } while (lastEvent.changes.any { it.pressed })
        if (!pastTouchSlop && !down.isConsumed) {
            val upPosition = lastEvent.changes.firstOrNull()?.position ?: down.position
            onTap(upPosition)
        }
    }
}

/** 云图节点的确定性位置：少量节点用黄金角星云，多节点用 3 列网格避免重叠。 */
private fun cloudPositions(
    count: Int,
    seed: Int,
    width: Dp,
    height: Dp,
    nodeWidth: Dp,
    nodeHeight: Dp,
): List<Pair<Dp, Dp>> {
    if (count <= 0) return emptyList()
    val spanX = (width - nodeWidth).coerceAtLeast(0.dp)
    val spanY = (height - nodeHeight).coerceAtLeast(0.dp)
    if (count == 1) return listOf(spanX * 0.5f to spanY * 0.5f)
    if (count > 8) {
        val columns = 3
        val rows = (count + columns - 1) / columns
        return List(count) { index ->
            val col = index % columns
            val row = index / columns
            val fx = (col + 0.5f) / columns
            val fy = if (rows <= 1) 0.5f else (row + 0.5f) / rows
            spanX * fx to spanY * fy
        }
    }
    val baseAngle = ((seed and 0x7fffffff) % 360) * Math.PI / 180.0
    return List(count) { index ->
        val angle = baseAngle + index * 2.399963229728653
        val radius = 0.18 + 0.34 * sqrt((index + 0.5) / count)
        val fx = (0.5 + cos(angle) * radius * 1.05).toFloat().coerceIn(0f, 1f)
        val fy = (0.5 + sin(angle) * radius * 0.86).toFloat().coerceIn(0f, 1f)
        spanX * fx to spanY * fy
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

private fun masteryDetail(node: KnowledgeNode): String = when (node.mastery) {
    KnowledgeMastery.MASTERED ->
        "已掌握 · 稳定度 ${formatStability(node.stability)} 天" + (node.dueDay?.takeIf { it.isNotBlank() }?.let { " · 下次 $it" } ?: "")

    KnowledgeMastery.LEARNING ->
        "学习中 · 已复习 ${node.reps} 次" + (node.dueDay?.takeIf { it.isNotBlank() }?.let { " · 下次 $it" } ?: "")

    KnowledgeMastery.NOT_STARTED ->
        if (node.inReview) "未开始 · 已加入复习计划" else "未开始 · 还没有复习记录"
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
