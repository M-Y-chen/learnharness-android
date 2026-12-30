package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.mychen.learnharness.domain.knowledge.KnowledgeCluster
import com.mychen.learnharness.domain.knowledge.KnowledgeMapBuilder
import com.mychen.learnharness.domain.knowledge.KnowledgeMastery
import com.mychen.learnharness.domain.knowledge.KnowledgeNode
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.MarkdownText
import com.mychen.learnharness.ui.theme.LocalLearnColors
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private enum class KnowledgeViewMode { CLOUD, BLOCK }

private val ClusterAccents = listOf(
    Color(0xFF6C5CE7),
    Color(0xFF00897B),
    Color(0xFFD98B1F),
    Color(0xFFC2185B),
    Color(0xFF2D7FF9),
    Color(0xFF7B61FF),
)

/**
 * 知识云图（云图 / 框图 两种视图）+ 节点详情。
 *
 * 数据完全来自现有知识要点与复习记录：[KnowledgeMapBuilder] 把每个知识要点映射为一个
 * 节点，按来源会话/来源聚类；掌握度由复习自评与 FSRS 稳定度推导（见数据层）。
 * 云图只表达同源/同组关系，不假装 AI 推理链；后续接入 AI 抽取后再补语义关系。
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
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val data = remember(notes, review) { KnowledgeMapBuilder.build(notes, review) }
    var modeName by rememberSaveable { mutableStateOf(KnowledgeViewMode.CLOUD.name) }
    val mode = runCatching { KnowledgeViewMode.valueOf(modeName) }.getOrDefault(KnowledgeViewMode.CLOUD)
    var selectedNodeId by rememberSaveable { mutableStateOf<String?>(null) }

    val masteredCount = data.nodes.count { it.mastery == KnowledgeMastery.MASTERED }
    val learningCount = data.nodes.count { it.mastery == KnowledgeMastery.LEARNING }
    val notStartedCount = data.nodes.count { it.mastery == KnowledgeMastery.NOT_STARTED }
    val selectedNode = selectedNodeId?.let { id -> data.nodes.firstOrNull { it.id == id } }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("map_open_menu")) {
                    Icon(Icons.Default.Menu, contentDescription = "打开菜单", tint = colors.onSurface)
                }
            },
            title = {
                Column {
                    Text("知识云图", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = if (data.nodes.isEmpty()) {
                            "还没有知识要点"
                        } else {
                            "已掌握 $masteredCount · 学习中 $learningCount · 未开始 $notStartedCount"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("map_summary"),
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )

        if (data.nodes.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyState(
                    icon = Icons.Default.Star,
                    title = "知识云图还在等第一颗星",
                    message = "完成一次学习并生成知识要点后，它们会在这里按主题组成云图；已掌握、学习中和未开始会用颜色区分。",
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onStartLearning,
                        modifier = Modifier.testTag("map_empty_start"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("去对话学习")
                    }
                    OutlinedButton(
                        onClick = onOpenNotes,
                        modifier = Modifier.testTag("map_empty_notes"),
                        shape = RoundedCornerShape(14.dp),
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val correct = LocalLearnColors.current.correct
                    MasteryLegendDot(color = correct, label = "已掌握", count = masteredCount)
                    Spacer(Modifier.width(10.dp))
                    MasteryLegendDot(color = colors.tertiary, label = "学习中", count = learningCount)
                    Spacer(Modifier.width(10.dp))
                    MasteryLegendDot(color = colors.outline, label = "未开始", count = notStartedCount)
                    Spacer(Modifier.weight(1f))
                    KnowledgeModeToggle(
                        mode = mode,
                        onSelect = { modeName = it.name },
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "点开节点看知识点与掌握程度；连线表示同一来源/主题（AI 推理链抽取后续接入）。",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (mode == KnowledgeViewMode.CLOUD) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f).testTag("map_cloud_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(data.clusters, key = { it.id }) { cluster ->
                        ClusterCloudBand(
                            cluster = cluster,
                            onNodeClick = { selectedNodeId = it.id },
                        )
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
        KnowledgeNodeDialog(
            node = selectedNode,
            onDismiss = { selectedNodeId = null },
            onStartReview = { itemId ->
                selectedNodeId = null
                onStartReview(itemId)
            },
            onOpenNotes = {
                selectedNodeId = null
                onOpenNotes()
            },
        )
    }
}

@Composable
private fun MasteryLegendDot(color: Color, label: String, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$label $count",
            style = MaterialTheme.typography.labelSmall,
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
    val correct = LocalLearnColors.current.correct
    val accent = ClusterAccents[(cluster.id.hashCode() and 0x7fffffff) % ClusterAccents.size]
    val nodes = cluster.nodes
    val gridRows = if (nodes.size > 8) (nodes.size + 2) / 3 else 0
    val bandHeight = when {
        nodes.size <= 4 -> 188.dp
        nodes.size <= 8 -> 232.dp
        else -> maxOf(286.dp, (gridRows * 74 + 8).dp)
    }
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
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
                        .background(accent),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = cluster.title,
                    style = MaterialTheme.typography.labelLarge,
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
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(bandHeight)) {
                val nodeWidth = 88.dp
                val nodeHeight = 64.dp
                val positions = remember(nodes, cluster.id, maxWidth, maxHeight) {
                    cloudPositions(
                        count = nodes.size,
                        seed = cluster.id.hashCode(),
                        width = maxWidth,
                        height = maxHeight,
                        nodeWidth = nodeWidth,
                        nodeHeight = nodeHeight,
                    )
                }
                val centerX = maxWidth / 2
                val centerY = maxHeight / 2
                val starSeed = cluster.id.hashCode() and 0x7fffffff
                Canvas(modifier = Modifier.matchParentSize()) {
                    // 柔和星云光晕
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(centerX.toPx(), centerY.toPx()),
                            radius = size.minDimension * 0.62f,
                        ),
                        radius = size.minDimension * 0.62f,
                        center = Offset(centerX.toPx(), centerY.toPx()),
                    )
                    // 细环与散落星点
                    drawCircle(
                        color = accent.copy(alpha = 0.18f),
                        radius = size.minDimension * 0.38f,
                        center = Offset(centerX.toPx(), centerY.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    for (i in 0 until 14) {
                        val angle = ((starSeed + i * 53) % 360) * Math.PI / 180.0
                        val r = size.minDimension * (0.22f + 0.24f * ((i * 7) % 5) / 5f)
                        drawCircle(
                            color = accent.copy(alpha = 0.24f),
                            radius = (1.1f + (i % 3) * 0.35f).dp.toPx(),
                            center = Offset(
                                centerX.toPx() + (cos(angle) * r).toFloat(),
                                centerY.toPx() + (sin(angle) * r * 0.8f).toFloat(),
                            ),
                        )
                    }
                    // 同源连线（不超过 6 条；不声称语义关系）
                    if (nodes.size > 1) {
                        val centers = positions.map { (x, y) ->
                            Offset(x.toPx() + nodeWidth.toPx() / 2, y.toPx() + 12.dp.toPx())
                        }
                        for (i in centers.indices) {
                            val next = centers.getOrNull(i + 1)
                            if (next != null) {
                                drawLine(
                                    color = accent.copy(alpha = 0.34f),
                                    start = centers[i],
                                    end = next,
                                    strokeWidth = 1.1.dp.toPx(),
                                )
                            }
                            if (i + 2 < centers.size) {
                                drawLine(
                                    color = accent.copy(alpha = 0.14f),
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
                    val masteryColor = masteryColor(node.mastery, correct, colors.tertiary, colors.outline)
                    Column(
                        modifier = Modifier
                            .width(nodeWidth)
                            .offset { IntOffset(left, top) }
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { onNodeClick(node) }
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                            .testTag("map_node_${node.id}")
                            .semantics {
                                contentDescription = "${node.title}，${node.mastery.label}"
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                                .border(2.dp, masteryColor, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(masteryColor),
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = node.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 13.sp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClusterBlockDiagram(
    cluster: KnowledgeCluster,
    onNodeClick: (KnowledgeNode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val correct = LocalLearnColors.current.correct
    val accent = ClusterAccents[(cluster.id.hashCode() and 0x7fffffff) % ClusterAccents.size]
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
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
                    val masteryColor = masteryColor(node.mastery, correct, colors.tertiary, colors.outline)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) { onNodeClick(node) }
                            .testTag("block_node_${node.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, masteryColor.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(masteryColor),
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
                                    text = masteryDetail(node),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowRight,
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
    onDismiss: () -> Unit,
    onStartReview: (String) -> Unit,
    onOpenNotes: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val correct = LocalLearnColors.current.correct
    val masteryColor = masteryColor(node.mastery, correct, colors.tertiary, colors.outline)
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
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.surface,
                tonalElevation = 8.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = masteryColor.copy(alpha = 0.14f),
                            contentColor = masteryColor,
                        ) {
                            Text(
                                text = node.mastery.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp).testTag("map_detail_mastery"),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("map_detail_close")) {
                            Icon(Icons.Default.Close, contentDescription = "关闭", tint = colors.onSurfaceVariant)
                        }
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
                        text = "来源：${node.sourceLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))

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
                                    text = "还没有进入复习计划；完成学习并生成知识要点后会自动加入复习队列。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "掌握规则：最近一次自评「记得/轻松」且复习稳定度 ≥ 7 天；有复习记录但未达到为「学习中」。",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    if (node.content.isNotBlank()) {
                        MarkdownText(
                            markdown = node.content,
                            fontSize = 15.sp,
                            throttleMs = 0L,
                        )
                    } else {
                        Text(
                            text = "这个知识点还没有详细内容。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (node.inReview && node.reviewItemId != null) {
                            Button(
                                onClick = { onStartReview(node.reviewItemId) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("map_detail_review"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("去复习")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenNotes,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("map_detail_notes"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("查看知识要点")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "云图当前只按知识要点与复习记录聚类，连线表示同源/同组；不会伪造 AI 推理链。",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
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
