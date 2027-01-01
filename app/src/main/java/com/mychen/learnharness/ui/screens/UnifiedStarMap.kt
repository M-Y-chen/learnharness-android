package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mychen.learnharness.R
import com.mychen.learnharness.domain.knowledge.KnowledgeCluster
import com.mychen.learnharness.domain.knowledge.KnowledgeMapData
import com.mychen.learnharness.domain.knowledge.KnowledgeMastery
import com.mychen.learnharness.domain.knowledge.KnowledgeNode
import com.mychen.learnharness.domain.seed.SeedStarLayout
import com.mychen.learnharness.domain.seed.UnifiedStarLayout
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.theme.LearnIcons
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

// ---- 1.9.5 统一星图画布配色（画布随浅/深主题切换浅色星云 / 深空星云） ----

private val MapSpaceBg = Color(0xFF05070F)
private val MapSpaceBorder = Color(0xFF263047)
private val MapSpaceText = Color(0xFFF0F3FA)
private val MapSpaceSecondary = Color(0xFFAAB3C7)
private val MapSpaceMuted = Color(0xFF8C9BB5)
private val MapLightBg = Color(0xFFF6F3EA)
private val MapLightBorder = Color(0xFFDCD7C8)
private val MapLightText = Color(0xFF3D3D3A)
private val MapLightSecondary = Color(0xFF6B6962)
private val MapLightMuted = Color(0xFF7B776C)
private val MapLightNodeTitle = Color(0xFF2F2F2C)

private data class MapNodeItem(
    val node: KnowledgeNode,
    val cluster: KnowledgeCluster,
    val domain: Color?,
    val seed: Boolean,
)

private data class MapRegionItem(
    val cluster: KnowledgeCluster,
    val domain: Color?,
    val flatIndices: List<Int>,
    val hasLit: Boolean,
    val hasMastered: Boolean,
)

private data class MapConstellationItem(
    val name: String,
    val flatIndices: List<Int>,
    val lit: Boolean,
    val domain: Color?,
)

private data class MapScene(
    val nodes: List<MapNodeItem>,
    val edges: List<Pair<Int, Int>>,
    val regions: List<MapRegionItem>,
    val constellations: List<MapConstellationItem>,
    val placement: UnifiedStarLayout.Placement,
)

/**
 * 1.9.5 云图的一整张 3D 星图：
 * - 当前学段/学习方向下所有学科画在同一张星图里：同学科成片、同星座更近，不同学科靠距离区分；
 *   自学记录按内容归入相近学科，与种子点同色同规则，并与相近种子点连线，不另设独立分区；
 * - 单指拖动旋转（yaw/pitch）、双指捏合缩放（朝捏合中心）、双指拖动平移、点按星点、右上角重置；
 * - 默认全图不显示文字；放大依次显示 学科名 → 星座主题名 → 知识点标题（只显示当前层级，下层淡出/淡入）；
 * - 浅色主题使用柔和浅色星云画布 + 深色星点/文字；深色主题使用深空星云画布 + 浅色星点/文字。
 */
@Composable
internal fun UnifiedStarMap(
    data: KnowledgeMapData,
    onNodeClick: (KnowledgeNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scene = remember(data.clusters) { buildMapScene(data) }
    val colors = MaterialTheme.colorScheme
    val darkCanvas = colors.background.luminance() < 0.5f

    var yaw by rememberSaveable { mutableFloatStateOf(UnifiedStarLayout.DEFAULT_YAW_RAD) }
    var pitch by rememberSaveable { mutableFloatStateOf(UnifiedStarLayout.DEFAULT_PITCH_RAD) }
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var offsetX by rememberSaveable { mutableFloatStateOf(0f) }
    var offsetY by rememberSaveable { mutableFloatStateOf(0f) }
    val resetNeeded = abs(yaw - UnifiedStarLayout.DEFAULT_YAW_RAD) > 0.01f ||
        abs(pitch - UnifiedStarLayout.DEFAULT_PITCH_RAD) > 0.01f ||
        abs(zoom - 1f) > 0.005f || abs(offsetX) > 0.5f || abs(offsetY) > 0.5f

    val mapText = if (darkCanvas) MapSpaceText else MapLightText
    val mapMuted = if (darkCanvas) MapSpaceMuted else MapLightMuted
    val nodeTitleColor = if (darkCanvas) MapSpaceText else MapLightNodeTitle
    val resetTint = if (darkCanvas) MapSpaceText else MapLightText

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (darkCanvas) MapSpaceBg else MapLightBg)
            .border(1.dp, if (darkCanvas) MapSpaceBorder else MapLightBorder, RoundedCornerShape(18.dp))
            .testTag("map_cloud_canvas")
            .semantics { stateDescription = "缩放 ${(zoom * 10).roundToInt() / 10f} 倍" }
            .pointerInput(scene) {
                val tapRadiusPx = 26.dp.toPx()
                detectUnifiedMapGestures(
                    onRotate = { pan ->
                        val (newYaw, newPitch) = UnifiedStarLayout.rotateYawPitch(yaw, pitch, pan.x, pan.y)
                        yaw = newYaw
                        pitch = newPitch
                    },
                    onZoom = { centroid, pan, zoomChange ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w > 0f && h > 0f) {
                            val next = UnifiedStarLayout.zoomAround(
                                yaw = yaw,
                                pitch = pitch,
                                zoom = zoom,
                                offsetX = offsetX,
                                offsetY = offsetY,
                                centroidX = centroid.x,
                                centroidY = centroid.y,
                                panX = pan.x,
                                panY = pan.y,
                                zoomFactor = zoomChange,
                                widthPx = w,
                                heightPx = h,
                            )
                            yaw = next.yaw
                            pitch = next.pitch
                            zoom = next.zoom
                            offsetX = next.offsetX
                            offsetY = next.offsetY
                        }
                    },
                    onTap = { tap ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w > 0f && h > 0f) {
                            val current = SeedStarLayout.project(
                                points = scene.placement.positions,
                                yaw = yaw,
                                pitch = pitch,
                                zoom = zoom,
                                widthPx = w,
                                heightPx = h,
                                offsetX = offsetX,
                                offsetY = offsetY,
                                sceneRadiusRatio = UnifiedStarLayout.SCENE_RADIUS_RATIO,
                            )
                            var best = -1
                            var bestDistance = Float.MAX_VALUE
                            var bestZ = Float.NEGATIVE_INFINITY
                            current.forEachIndexed { index, p ->
                                val distance = hypot(tap.x - p.x, tap.y - p.y)
                                if (distance < bestDistance - 0.5f || (abs(distance - bestDistance) <= 0.5f && p.z > bestZ)) {
                                    bestDistance = distance
                                    best = index
                                    bestZ = p.z
                                }
                            }
                            if (best >= 0 && bestDistance <= tapRadiusPx) {
                                scene.nodes.getOrNull(best)?.let { onNodeClick(it.node) }
                            }
                        }
                    },
                )
            },
    ) {
        val density = LocalDensity.current
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val safeWidth = widthPx.coerceAtLeast(1f)
        val safeHeight = heightPx.coerceAtLeast(1f)
        val projected = remember(scene, yaw, pitch, zoom, offsetX, offsetY, widthPx, heightPx) {
            SeedStarLayout.project(
                points = scene.placement.positions,
                yaw = yaw,
                pitch = pitch,
                zoom = zoom,
                widthPx = safeWidth,
                heightPx = safeHeight,
                offsetX = offsetX,
                offsetY = offsetY,
                sceneRadiusRatio = UnifiedStarLayout.SCENE_RADIUS_RATIO,
            )
        }
        val anchorProjected = remember(scene, yaw, pitch, zoom, offsetX, offsetY, widthPx, heightPx) {
            scene.placement.regionCenters.mapValues { (_, center) ->
                SeedStarLayout.project(
                    points = listOf(center),
                    yaw = yaw,
                    pitch = pitch,
                    zoom = zoom,
                    widthPx = safeWidth,
                    heightPx = safeHeight,
                    offsetX = offsetX,
                    offsetY = offsetY,
                    sceneRadiusRatio = UnifiedStarLayout.SCENE_RADIUS_RATIO,
                ).firstOrNull()
            }
        }
        val subjectAlpha = UnifiedStarLayout.subjectLabelAlpha(zoom)
        val constellationAlpha = UnifiedStarLayout.constellationLabelAlpha(zoom)
        val nodeAlpha = UnifiedStarLayout.nodeLabelAlpha(zoom)

        Image(
            painter = painterResource(if (darkCanvas) R.drawable.map_nebula_card else R.drawable.map_nebula_card_light),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (darkCanvas) 0.96f else 1f,
            modifier = Modifier
                .matchParentSize()
                .testTag(if (darkCanvas) "map_canvas_theme_dark" else "map_canvas_theme_light"),
        )

        Canvas(modifier = Modifier.matchParentSize()) {
            // 暗角/柔光：让星点、连线与标签在星云肌理上保持清晰；浅色画布用暖白柔光。
            drawRect(
                brush = if (darkCanvas) {
                    Brush.verticalGradient(listOf(Color(0x5905070F), Color(0x3305070F), Color(0x8C05070F)))
                } else {
                    Brush.verticalGradient(listOf(Color(0x59FBF9F3), Color(0x1FFBF9F3), Color(0x80FBF9F3)))
                },
            )
            // 区域级领域色柔光：只有已点亮的种子学科才显示（未开始仍是灰点）。
            scene.regions.forEach { region ->
                val domain = region.domain
                if (region.cluster.seedCluster && domain != null && region.hasLit) {
                    val anchor = anchorProjected[region.cluster.id] ?: return@forEach
                    val radius = size.minDimension * if (region.hasMastered) 0.32f else 0.26f
                    val alpha = when {
                        darkCanvas && region.hasMastered -> 0.16f
                        darkCanvas -> 0.10f
                        region.hasMastered -> 0.15f
                        else -> 0.09f
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                domain.copy(alpha = alpha),
                                domain.copy(alpha = alpha * 0.4f),
                                Color.Transparent,
                            ),
                            center = Offset(anchor.x, anchor.y),
                            radius = radius,
                        ),
                        radius = radius,
                        center = Offset(anchor.x, anchor.y),
                    )
                }
            }
            // 星尘（固定随机；只做极淡点缀，不抢占真实星点）。
            val dustRng = Random(0x195C0DE)
            repeat(if (darkCanvas) 34 else 26) {
                val x = dustRng.nextFloat() * size.width
                val y = dustRng.nextFloat() * size.height
                val radius = (0.45f + dustRng.nextFloat() * 0.85f).dp.toPx()
                val alpha = if (darkCanvas) 0.10f + dustRng.nextFloat() * 0.20f else 0.07f + dustRng.nextFloat() * 0.13f
                drawCircle(
                    color = (if (darkCanvas) Color(0xFFDCE6FF) else Color(0xFF6F6A7A)).copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y),
                )
            }
            // 只连接真实关联的点（主题/先修、同一学习会话、自学要点与相近种子点）。
            scene.edges.forEach { (a, b) ->
                val from = projected.getOrNull(a) ?: return@forEach
                val to = projected.getOrNull(b) ?: return@forEach
                val aItem = scene.nodes.getOrNull(a) ?: return@forEach
                val bItem = scene.nodes.getOrNull(b) ?: return@forEach
                val domain = aItem.domain ?: bItem.domain
                val edgeColor = domain?.let { if (darkCanvas) it else darken(it, 0.82f) } ?: mapMuted
                val aLit = aItem.node.mastery != KnowledgeMastery.NOT_STARTED
                val bLit = bItem.node.mastery != KnowledgeMastery.NOT_STARTED
                val depth = ((from.z + to.z) / 2f + 1f) / 2f
                val baseAlpha = when {
                    aLit && bLit -> 0.58f
                    aLit || bLit -> 0.42f
                    else -> if (darkCanvas) 0.24f else 0.30f
                }
                drawLine(
                    color = edgeColor.copy(alpha = baseAlpha * (0.72f + 0.28f * depth)),
                    start = Offset(from.x, from.y),
                    end = Offset(to.x, to.y),
                    strokeWidth = 1.05.dp.toPx(),
                )
            }
        }

        // 星点：按投影中心定位；按深度缩放/调透明度与层叠顺序；默认不渲染知识点标题。
        scene.nodes.forEachIndexed { index, item ->
            val p = projected.getOrNull(index) ?: return@forEachIndexed
            val left = with(density) { (p.x - 20.dp.toPx()).roundToInt() }
            val top = with(density) { (p.y - 20.dp.toPx()).roundToInt() }
            val depthScale = SeedStarLayout.depthScale(p.z)
            val depthAlpha = if (darkCanvas) {
                SeedStarLayout.depthAlpha(p.z)
            } else {
                0.80f + 0.20f * ((p.z.coerceIn(-1f, 1f) + 1f) / 2f)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .offset { IntOffset(left, top) }
                    .zIndex(1f + p.z)
                    .graphicsLayer {
                        scaleX = depthScale
                        scaleY = depthScale
                        alpha = depthAlpha
                    }
                    .testTag("map_node_${item.node.id}")
                    .semantics {
                        role = Role.Button
                        contentDescription = "${item.node.title}，${item.node.mastery.label}"
                        onClick(label = null) {
                            onNodeClick(item.node)
                            true
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                UnifiedMapStar(
                    mastery = item.node.mastery,
                    tint = item.domain ?: colors.onSurface,
                    seed = item.seed,
                    darkCanvas = darkCanvas,
                )
            }
        }

        // 第 1 层：学科名 / 区域名（放大到约 1.22–1.98 倍显示，再放大淡出）。
        if (subjectAlpha > 0.01f) {
            val labelWidthPx = with(density) { 128.dp.toPx() }
            val marginX = with(density) { 18.dp.toPx() }
            val marginY = with(density) { 26.dp.toPx() }
            val offsetYPx = with(density) { 34.dp.toPx() }
            scene.regions.forEach { region ->
                val anchor = anchorProjected[region.cluster.id] ?: return@forEach
                if (anchor.x < marginX || anchor.x > widthPx - marginX || anchor.y < marginY || anchor.y > heightPx - marginY) {
                    return@forEach
                }
                val labelColor = if (region.hasLit) {
                    region.domain?.let { if (darkCanvas) it else darken(it, 0.68f) } ?: mapText
                } else {
                    mapMuted
                }
                val left = (anchor.x - labelWidthPx / 2f).coerceIn(
                    with(density) { 6.dp.toPx() },
                    (widthPx - labelWidthPx - with(density) { 6.dp.toPx() }).coerceAtLeast(with(density) { 6.dp.toPx() }),
                )
                val top = (anchor.y - offsetYPx).coerceIn(
                    with(density) { 4.dp.toPx() },
                    (heightPx - with(density) { 26.dp.toPx() }).coerceAtLeast(with(density) { 4.dp.toPx() }),
                )
                Box(
                    modifier = Modifier
                        .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                        .width(128.dp)
                        .zIndex(3f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = region.cluster.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = labelColor.copy(alpha = labelColor.alpha * subjectAlpha),
                            shadow = mapLabelShadow(darkCanvas),
                        ),
                        fontWeight = if (region.hasLit) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("map_subject_${region.cluster.title}"),
                    )
                }
            }
        }

        // 第 2 层：星座主题名（约 1.82–3.12 倍显示；孤立点与我的星团不显示）。
        if (constellationAlpha > 0.01f) {
            val labelWidthPx = with(density) { 136.dp.toPx() }
            val marginX = with(density) { 46.dp.toPx() }
            val marginY = with(density) { 18.dp.toPx() }
            val offsetYPx = with(density) { 30.dp.toPx() }
            scene.constellations.forEach { item ->
                val pts = item.flatIndices.mapNotNull { projected.getOrNull(it) }
                if (pts.isEmpty()) return@forEach
                val cx = pts.map { it.x }.average().toFloat()
                val cy = pts.map { it.y }.average().toFloat()
                if (cx < marginX || cx > widthPx - marginX || cy < marginY || cy > heightPx - marginY) {
                    return@forEach
                }
                val labelColor = if (item.lit) {
                    item.domain?.let { if (darkCanvas) it else darken(it, 0.68f) } ?: mapText
                } else {
                    mapMuted
                }
                val left = (cx - labelWidthPx / 2f).coerceIn(
                    with(density) { 6.dp.toPx() },
                    (widthPx - labelWidthPx - with(density) { 6.dp.toPx() }).coerceAtLeast(with(density) { 6.dp.toPx() }),
                )
                val top = (cy - offsetYPx).coerceIn(
                    with(density) { 4.dp.toPx() },
                    (heightPx - with(density) { 26.dp.toPx() }).coerceAtLeast(with(density) { 4.dp.toPx() }),
                )
                Box(
                    modifier = Modifier
                        .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                        .width(136.dp)
                        .zIndex(3f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = labelColor.copy(alpha = labelColor.alpha * constellationAlpha),
                            shadow = mapLabelShadow(darkCanvas),
                        ),
                        fontWeight = if (item.lit) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("map_constellation_${item.name}"),
                    )
                }
            }
        }

        // 第 3 层：知识点标题（放大到具体星球约 2.95 倍以上才显示；只显示当前画布内可见的星球）。
        if (nodeAlpha > 0.01f) {
            val labelWidthPx = with(density) { 120.dp.toPx() }
            val marginX = with(density) { 48.dp.toPx() }
            val marginTop = with(density) { 16.dp.toPx() }
            val marginBottom = with(density) { 30.dp.toPx() }
            val offsetYPx = with(density) { 13.dp.toPx() }
            scene.nodes.forEachIndexed { index, item ->
                val p = projected.getOrNull(index) ?: return@forEachIndexed
                if (p.x < marginX || p.x > widthPx - marginX || p.y < marginTop || p.y > heightPx - marginBottom) {
                    return@forEachIndexed
                }
                val left = (p.x - labelWidthPx / 2f).coerceIn(
                    with(density) { 4.dp.toPx() },
                    (widthPx - labelWidthPx - with(density) { 4.dp.toPx() }).coerceAtLeast(with(density) { 4.dp.toPx() }),
                )
                val top = (p.y + offsetYPx).coerceAtMost(
                    (heightPx - with(density) { 22.dp.toPx() }).coerceAtLeast(with(density) { 4.dp.toPx() }),
                )
                Box(
                    modifier = Modifier
                        .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                        .width(120.dp)
                        .zIndex(3f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.node.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = nodeTitleColor.copy(alpha = nodeAlpha),
                            shadow = mapLabelShadow(darkCanvas),
                        ),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("map_node_title_${item.node.id}"),
                    )
                }
            }
        }

        if (resetNeeded) {
            LearnIconButton(
                icon = LearnIcons.Refresh,
                contentDescription = "重置视角",
                onClick = {
                    yaw = UnifiedStarLayout.DEFAULT_YAW_RAD
                    pitch = UnifiedStarLayout.DEFAULT_PITCH_RAD
                    zoom = 1f
                    offsetX = 0f
                    offsetY = 0f
                },
                tint = resetTint,
                iconSize = 18.dp,
                buttonSize = 40.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .zIndex(4f)
                    .testTag("map_cloud_reset"),
            )
        }
    }
}

private fun buildMapScene(data: KnowledgeMapData): MapScene {
    val nodes = ArrayList<MapNodeItem>()
    val edges = ArrayList<Pair<Int, Int>>()
    val regions = ArrayList<MapRegionItem>()
    val constellations = ArrayList<MapConstellationItem>()
    val layoutRegions = ArrayList<UnifiedStarLayout.Region>()
    var base = 0
    for (cluster in data.clusters) {
        if (cluster.nodes.isEmpty()) continue
        val domain = if (cluster.seedCluster) parseSeedColor(cluster.color) else null
        val localEdges = if (cluster.seedCluster) relatedMapEdges(cluster.nodes) else emptyList()
        val groups = SeedStarLayout.groupsOf(cluster.nodes.size, localEdges)
        val start = base
        cluster.nodes.forEach { node ->
            nodes += MapNodeItem(node = node, cluster = cluster, domain = domain, seed = cluster.seedCluster)
        }
        localEdges.forEach { (a, b) -> edges += (start + a) to (start + b) }
        val flatIndices = (start until start + cluster.nodes.size).toList()
        val hasLit = cluster.nodes.any { it.mastery != KnowledgeMastery.NOT_STARTED }
        val hasMastered = cluster.nodes.any { it.mastery == KnowledgeMastery.MASTERED }
        regions += MapRegionItem(
            cluster = cluster,
            domain = domain,
            flatIndices = flatIndices,
            hasLit = hasLit,
            hasMastered = hasMastered,
        )
        layoutRegions += UnifiedStarLayout.Region(
            id = cluster.id,
            nodeCount = cluster.nodes.size,
            groups = groups,
            seedRegion = cluster.seedCluster,
        )
        if (cluster.seedCluster) {
            groups.forEach { group ->
                val names = group.mapNotNull { localIndex ->
                    cluster.nodes.getOrNull(localIndex)?.seedConstellationName
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                }.distinct()
                if (names.isNotEmpty()) {
                    constellations += MapConstellationItem(
                        name = names.joinToString(" · "),
                        flatIndices = group.map { start + it },
                        lit = group.any { cluster.nodes.getOrNull(it)?.mastery != KnowledgeMastery.NOT_STARTED },
                        domain = domain,
                    )
                }
            }
        }
        base += cluster.nodes.size
    }
    return MapScene(
        nodes = nodes,
        edges = edges,
        regions = regions,
        constellations = constellations,
        placement = UnifiedStarLayout.layout(layoutRegions),
    )
}

/** 当前学科内可见种子点之间的关联边（内容标注 + 同会话；返回节点下标对）。 */
private fun relatedMapEdges(nodes: List<KnowledgeNode>): List<Pair<Int, Int>> {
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

private fun darken(color: Color, factor: Float): Color =
    Color(red = color.red * factor, green = color.green * factor, blue = color.blue * factor, alpha = color.alpha)

private fun mapLabelShadow(dark: Boolean): Shadow = Shadow(
    color = if (dark) Color.Black.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.95f),
    offset = Offset(0f, 1.2f),
    blurRadius = if (dark) 6f else 4f,
)

/** 统一星图的星点：种子学科与归入学科的自学要点都按领域色（未开始灰点/学习中微亮/已掌握高亮+光晕）；仅无种子范围的普通节点用中性色。 */
@Composable
private fun UnifiedMapStar(
    mastery: KnowledgeMastery,
    tint: Color,
    seed: Boolean,
    darkCanvas: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val neutral = colors.onSurface
    val base = if (seed) tint else neutral
    val unlitColor = if (darkCanvas) colors.outline.copy(alpha = 0.85f) else Color(0xFF8C887D)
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
                KnowledgeMastery.NOT_STARTED -> unlitColor
                else -> tint
            }
            else -> when (mastery) {
                KnowledgeMastery.MASTERED -> neutral
                KnowledgeMastery.LEARNING -> neutral.copy(alpha = 0.72f)
                KnowledgeMastery.NOT_STARTED -> unlitColor.copy(alpha = 0.7f)
            }
        }
        val coreRadius = when (mastery) {
            KnowledgeMastery.MASTERED -> 6.dp.toPx()
            KnowledgeMastery.LEARNING -> 4.6.dp.toPx()
            KnowledgeMastery.NOT_STARTED -> 3.dp.toPx()
        }
        if (seed && mastery != KnowledgeMastery.NOT_STARTED && !darkCanvas) {
            // 浅色星云上给领域色星点加一圈很淡的深色底，避免金黄/浅绿等颜色发虚。
            drawCircle(color = Color(0x333D3D3A), radius = coreRadius + 0.9.dp.toPx(), center = center)
        }
        drawCircle(color = coreColor, radius = coreRadius, center = center)
        if (mastery == KnowledgeMastery.MASTERED) {
            drawCircle(
                color = Color.White.copy(alpha = if (seed) 0.85f else 0.5f),
                radius = coreRadius * 0.42f,
                center = center,
            )
        }
    }
}

/**
 * 统一星图手势：
 * - 单指拖动 → 旋转视角（yaw/pitch）；
 * - 双指捏合 → 朝捏合中心缩放；双指同向拖动 → 平移；
 * - 轻触（未超过滑动阈值且未移动）→ 点按星点。
 * 与 Compose `detectTransformGestures` 的区别：不因按在节点上而中止；按压星点开始的双指缩放也能正常进行。
 */
private suspend fun PointerInputScope.detectUnifiedMapGestures(
    onRotate: (pan: Offset) -> Unit,
    onZoom: (centroid: Offset, pan: Offset, zoom: Float) -> Unit,
    onTap: (Offset) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val touchSlop = viewConfiguration.touchSlop
        var pastTouchSlop = false
        var accumulatedPan = Offset.Zero
        var accumulatedZoom = 1f
        var lastEvent: PointerEvent
        do {
            lastEvent = awaitPointerEvent()
            val pressed = lastEvent.changes.count { it.pressed }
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
                if (pressed >= 2) {
                    if (zoomChange != 1f || panChange != Offset.Zero) {
                        onZoom(lastEvent.calculateCentroid(useCurrent = false), panChange, zoomChange)
                    }
                } else if (pressed == 1) {
                    if (panChange != Offset.Zero) onRotate(panChange)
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
