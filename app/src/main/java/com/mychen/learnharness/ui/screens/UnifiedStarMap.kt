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
import androidx.compose.runtime.MutableFloatState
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
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import androidx.compose.ui.unit.Density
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
    /** true = 内容 v4 显式分组（锚点/模块/课程/岗位族）；false = 旧 v3 关联星座（回落逻辑）。 */
    val explicitGroup: Boolean = false,
)

private data class MapScene(
    val nodes: List<MapNodeItem>,
    /** 旧 v3 关联边（关联簇 + 同一学习会话）；v4 显式分组模式下为空。 */
    val edges: List<Pair<Int, Int>>,
    /** 内容 v4 树形归属连线（jfine→锚点、gks→gext）；只表示归属，不表示先修/语义关系。 */
    val links: List<Pair<Int, Int>>,
    val regions: List<MapRegionItem>,
    val constellations: List<MapConstellationItem>,
    val placement: UnifiedStarLayout.Placement,
)

/**
 * 云图的一整张固定视角 2.5D 星图：
 * - 当前学段/学习方向下所有学科画在同一张星图里：同学科成片、同组更近，不同学科靠距离区分；
 *   内容 v4 的分组（锚点/模块/课程/岗位族）决定簇；旧 v3 数据回落到关联簇 + 星座主题名；
 *   自学记录按内容归入相近学科/分组，与种子点同色同规则，不另设独立分区；
 * - 固定 2.5D 斜视角（保留深度/透视，不再旋转）；单指拖动平移、双指捏合缩放（朝捏合中心）、
 *   双指拖动平移、单指点按星点、右上角重置缩放与位置；
 * - 默认全图不显示文字；放大依次显示 学科名 → 分组名（锚点/模块/课程/岗位族；旧数据为星座主题名）→
 *   知识点标题（只显示当前层级，下层淡出/淡入）；同层标签做重叠避让，空间不足时优先保留已点亮/靠近视野中心的标签；
 * - 连线只画树形归属（v4：jfine→锚点、gks→gext）；旧 v3 数据沿用关联边。不展示未复核的语义先修关系；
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

    // 放大/位置状态：zoom 参与布局与投影；offset 只在 graphicsLayer / 标签层 / 手势回调里读取，
    // 因此单指拖动不会触发 1,000+ 个星点语义节点的重组，只移动一个图层并重排少量标签（2.0.0 性能修复）。
    val zoomState = rememberSaveable { mutableFloatStateOf(1f) }
    val offsetXState = rememberSaveable { mutableFloatStateOf(0f) }
    val offsetYState = rememberSaveable { mutableFloatStateOf(0f) }
    val zoom = zoomState.floatValue

    val mapText = if (darkCanvas) MapSpaceText else MapLightText
    val mapMuted = if (darkCanvas) MapSpaceMuted else MapLightMuted
    val nodeTitleColor = if (darkCanvas) MapSpaceText else MapLightNodeTitle
    val resetTint = if (darkCanvas) MapSpaceText else MapLightText
    val starNeutral = colors.onSurface
    val starUnlit = if (darkCanvas) colors.outline.copy(alpha = 0.85f) else Color(0xFF8C887D)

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
                    onZoom = { centroid, pan, zoomChange ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w > 0f && h > 0f) {
                            val next = UnifiedStarLayout.zoomAround(
                                zoom = zoomState.floatValue,
                                offsetX = offsetXState.floatValue,
                                offsetY = offsetYState.floatValue,
                                centroidX = centroid.x,
                                centroidY = centroid.y,
                                panX = pan.x,
                                panY = pan.y,
                                zoomFactor = zoomChange,
                                widthPx = w,
                                heightPx = h,
                            )
                            zoomState.floatValue = next.zoom
                            offsetXState.floatValue = next.offsetX
                            offsetYState.floatValue = next.offsetY
                        }
                    },
                    onPan = { pan ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w > 0f && h > 0f) {
                            val next = UnifiedStarLayout.panBy(
                                zoom = zoomState.floatValue,
                                offsetX = offsetXState.floatValue,
                                offsetY = offsetYState.floatValue,
                                panX = pan.x,
                                panY = pan.y,
                                widthPx = w,
                                heightPx = h,
                            )
                            offsetXState.floatValue = next.offsetX
                            offsetYState.floatValue = next.offsetY
                        }
                    },
                    onTap = { tap ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w > 0f && h > 0f) {
                            val current = SeedStarLayout.project(
                                points = scene.placement.positions,
                                yaw = UnifiedStarLayout.DEFAULT_YAW_RAD,
                                pitch = UnifiedStarLayout.DEFAULT_PITCH_RAD,
                                zoom = zoom,
                                widthPx = w,
                                heightPx = h,
                                offsetX = 0f,
                                offsetY = 0f,
                                sceneRadiusRatio = UnifiedStarLayout.SCENE_RADIUS_RATIO,
                            )
                            val localTapX = tap.x - offsetXState.floatValue
                            val localTapY = tap.y - offsetYState.floatValue
                            var best = -1
                            var bestDistance = Float.MAX_VALUE
                            var bestZ = Float.NEGATIVE_INFINITY
                            current.forEachIndexed { index, p ->
                                val distance = hypot(localTapX - p.x, localTapY - p.y)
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
        // 投影坐标不含平移：平移由父图层 graphicsLayer 施加；标签层再按 offset 换算到屏幕坐标。
        val projected = remember(scene, zoom, widthPx, heightPx) {
            SeedStarLayout.project(
                points = scene.placement.positions,
                yaw = UnifiedStarLayout.DEFAULT_YAW_RAD,
                pitch = UnifiedStarLayout.DEFAULT_PITCH_RAD,
                zoom = zoom,
                widthPx = safeWidth,
                heightPx = safeHeight,
                offsetX = 0f,
                offsetY = 0f,
                sceneRadiusRatio = UnifiedStarLayout.SCENE_RADIUS_RATIO,
            )
        }
        val anchorProjected = remember(scene, zoom, widthPx, heightPx) {
            scene.placement.regionCenters.mapValues { (_, center) ->
                SeedStarLayout.project(
                    points = listOf(center),
                    yaw = UnifiedStarLayout.DEFAULT_YAW_RAD,
                    pitch = UnifiedStarLayout.DEFAULT_PITCH_RAD,
                    zoom = zoom,
                    widthPx = safeWidth,
                    heightPx = safeHeight,
                    offsetX = 0f,
                    offsetY = 0f,
                    sceneRadiusRatio = UnifiedStarLayout.SCENE_RADIUS_RATIO,
                ).firstOrNull()
            }
        }

        Image(
            painter = painterResource(if (darkCanvas) R.drawable.map_nebula_card else R.drawable.map_nebula_card_light),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (darkCanvas) 0.96f else 1f,
            modifier = Modifier
                .matchParentSize()
                .testTag(if (darkCanvas) "map_canvas_theme_dark" else "map_canvas_theme_light"),
        )

        // 平移图层：单指拖动只更新 graphicsLayer 的 translation，不重组 Canvas 与 1,000+ 个星点语义 Box。
        // 语义/测试 bounds 会随图层平移（已用 getUnclippedBoundsInRoot 验证），无障碍与点按仍由父级手势按投影+offset 判定。
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    translationX = offsetXState.floatValue
                    translationY = offsetYState.floatValue
                },
        ) {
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
            // 2.0.0：树形归属连线（jfine→锚点、gks→gext）；只表示层级归属，不表示先修/语义关系。
            // 旧 v3 数据没有 links，继续走下面的关联边逻辑。
            // 低倍总览下连线极细且被星点遮挡；放大到分组层级（≥1.8×）再绘制，减少 1,000+ 条线的总览重绘开销。
            if (scene.links.isNotEmpty() && zoom >= 1.8f) {
                val linkBaseAlpha = (if (darkCanvas) 0.13f else 0.17f) +
                    0.16f * ((zoom - 1f) / 2.5f).coerceIn(0f, 1f)
                scene.links.forEach { (a, b) ->
                    val from = projected.getOrNull(a) ?: return@forEach
                    val to = projected.getOrNull(b) ?: return@forEach
                    val aItem = scene.nodes.getOrNull(a) ?: return@forEach
                    val bItem = scene.nodes.getOrNull(b) ?: return@forEach
                    val domain = aItem.domain ?: bItem.domain
                    val linkColor = domain?.let { if (darkCanvas) it else darken(it, 0.82f) } ?: mapMuted
                    val aLit = aItem.node.mastery != KnowledgeMastery.NOT_STARTED
                    val bLit = bItem.node.mastery != KnowledgeMastery.NOT_STARTED
                    val depth = ((from.z + to.z) / 2f + 1f) / 2f
                    val lift = if (aLit || bLit) 0.14f else 0f
                    drawLine(
                        color = linkColor.copy(alpha = (linkBaseAlpha + lift).coerceAtMost(0.55f) * (0.72f + 0.28f * depth)),
                        start = Offset(from.x, from.y),
                        end = Offset(to.x, to.y),
                        strokeWidth = 0.85.dp.toPx(),
                    )
                }
            }
            // 旧 v3：只连接真实关联的点（主题/先修、同一学习会话、自学要点与相近种子点）。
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
            // 2.0.0：所有星点统一画在这一个 Canvas 里（替换 1,000+ 个逐点子 Canvas），
            // 拖动时只重绘一次画布；语义/点按节点仍由下方轻量 Box 提供。
            scene.nodes.forEachIndexed { index, item ->
                val p = projected.getOrNull(index) ?: return@forEachIndexed
                val depthScale = SeedStarLayout.depthScale(p.z)
                val depthAlpha = if (darkCanvas) {
                    SeedStarLayout.depthAlpha(p.z)
                } else {
                    0.80f + 0.20f * ((p.z.coerceIn(-1f, 1f) + 1f) / 2f)
                }
                drawUnifiedMapStar(
                    center = Offset(p.x, p.y),
                    mastery = item.node.mastery,
                    tint = item.domain ?: starNeutral,
                    seed = item.seed,
                    darkCanvas = darkCanvas,
                    neutral = starNeutral,
                    unlitColor = starUnlit,
                    scale = depthScale,
                    alpha = depthAlpha,
                )
            }
        }

        // 星点的语义/无障碍/测试节点：只保留 40dp 可点中区域（视觉统一画在上方 Canvas），
        // 避免 1,000+ 个子 Canvas 在单指拖动时造成掉帧；默认不渲染知识点标题。
        scene.nodes.forEachIndexed { index, item ->
            val p = projected.getOrNull(index) ?: return@forEachIndexed
            val left = with(density) { (p.x - 20.dp.toPx()).roundToInt() }
            val top = with(density) { (p.y - 20.dp.toPx()).roundToInt() }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .offset { IntOffset(left, top) }
                    .testTag("map_node_${item.node.id}")
                    .semantics {
                        role = Role.Button
                        contentDescription = "${item.node.title}，${item.node.mastery.label}"
                        onClick(label = null) {
                            onNodeClick(item.node)
                            true
                        }
                    },
            )
        }
        }

        UnifiedStarMapLabels(
            scene = scene,
            projected = projected,
            anchorProjected = anchorProjected,
            zoom = zoom,
            offsetXState = offsetXState,
            offsetYState = offsetYState,
            widthPx = widthPx,
            heightPx = heightPx,
            density = density,
            darkCanvas = darkCanvas,
            mapText = mapText,
            mapMuted = mapMuted,
            nodeTitleColor = nodeTitleColor,
        )

        UnifiedStarMapResetButton(
            zoomState = zoomState,
            offsetXState = offsetXState,
            offsetYState = offsetYState,
            tint = resetTint,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .zIndex(4f),
        )
    }
}

/**
 * 2.0.0 标签覆盖层（屏幕坐标）：
 * - 星点/连线/归属线在平移图层里，单指拖动只移动图层；
 * - 本层读取 offset 状态，按“投影坐标 + offset”在屏幕坐标里做三层标签的显示与避让；
 *   仅重排少量标签（最多几十个），不会重组 1,000+ 个星点语义节点。
 */
@Composable
private fun UnifiedStarMapLabels(
    scene: MapScene,
    projected: List<SeedStarLayout.Projected>,
    anchorProjected: Map<String, SeedStarLayout.Projected?>,
    zoom: Float,
    offsetXState: MutableFloatState,
    offsetYState: MutableFloatState,
    widthPx: Float,
    heightPx: Float,
    density: Density,
    darkCanvas: Boolean,
    mapText: Color,
    mapMuted: Color,
    nodeTitleColor: Color,
) {
    val offsetX = offsetXState.floatValue
    val offsetY = offsetYState.floatValue
    val subjectAlpha = UnifiedStarLayout.subjectLabelAlpha(zoom)
    val constellationAlpha = UnifiedStarLayout.constellationLabelAlpha(zoom)
    val nodeAlpha = UnifiedStarLayout.nodeLabelAlpha(zoom)
    val centerX = widthPx / 2f
    val centerY = heightPx / 2f

    // 第 1 层：学科名 / 区域名（放大到约 1.22–1.98 倍显示，再放大淡出）。
    // 2.0.0：17 个学科同屏时会拥挤，按“已点亮优先、靠近视野中心优先”做标签重叠避让，并尝试向外/上下/左右候选位置。
    if (subjectAlpha > 0.01f) {
        val labelWidthPx = with(density) { 128.dp.toPx() }
        val labelHeightPx = with(density) { 20.dp.toPx() }
        val marginX = with(density) { 18.dp.toPx() }
        val marginY = with(density) { 26.dp.toPx() }
        val offsetYPx = with(density) { 34.dp.toPx() }
        val outwardPx = with(density) { 54.dp.toPx() }
        val belowPx = with(density) { 26.dp.toPx() }
        val sidePx = with(density) { 22.dp.toPx() }
        val edgeMarginX = with(density) { 6.dp.toPx() }
        val edgeMarginTop = with(density) { 4.dp.toPx() }
        val edgeMarginBottom = with(density) { 26.dp.toPx() }
        val gapPx = with(density) { 4.dp.toPx() }
        val visibleRegions = scene.regions.mapIndexedNotNull { index, region ->
            val base = anchorProjected[region.cluster.id] ?: return@mapIndexedNotNull null
            val anchor = Offset(base.x + offsetX, base.y + offsetY)
            if (anchor.x < marginX || anchor.x > widthPx - marginX || anchor.y < marginY || anchor.y > heightPx - marginY) {
                return@mapIndexedNotNull null
            }
            Triple(index, region, anchor)
        }
        val slots = visibleRegions.map { (index, region, anchor) ->
            val dx = anchor.x - centerX
            val dy = anchor.y - centerY
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val outwardX = anchor.x + dx / len * outwardPx
            val outwardY = anchor.y + dy / len * outwardPx
            val raw = listOf(
                Offset(anchor.x - labelWidthPx / 2f, anchor.y - offsetYPx - labelHeightPx),
                Offset(outwardX - labelWidthPx / 2f, outwardY - labelHeightPx / 2f),
                Offset(anchor.x - labelWidthPx / 2f, anchor.y + belowPx),
                Offset(anchor.x + sidePx, anchor.y - labelHeightPx / 2f),
                Offset(anchor.x - sidePx - labelWidthPx, anchor.y - labelHeightPx / 2f),
            ).map {
                clampMapLabel(it.x, it.y, labelWidthPx, labelHeightPx, widthPx, heightPx, edgeMarginX, edgeMarginTop, edgeMarginBottom)
            }.distinct()
            val rank = if (region.hasMastered) 2f else if (region.hasLit) 1f else 0f
            val priority = rank * 1_000_000f - hypot(dx, dy)
            MapLabelSlot(key = index, priority = priority, width = labelWidthPx, height = labelHeightPx, positions = raw)
        }
        val placements = placeMapLabels(slots, gapPx)
        visibleRegions.forEach { (index, region, _) ->
            val pos = placements[index] ?: return@forEach
            val labelColor = if (region.hasLit) {
                region.domain?.let { if (darkCanvas) it else darken(it, 0.68f) } ?: mapText
            } else {
                mapMuted
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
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

    // 第 2 层：分组名（约 1.82–3.12 倍显示）。内容 v4 = 锚点/模块/课程/岗位族；
    // 旧 v3 数据回落到星座主题名（testTag 仍为 map_constellation_，v4 分组为 map_group_）。
    if (constellationAlpha > 0.01f) {
        val labelWidthPx = with(density) { 136.dp.toPx() }
        val labelHeightPx = with(density) { 20.dp.toPx() }
        val marginX = with(density) { 46.dp.toPx() }
        val marginY = with(density) { 18.dp.toPx() }
        val offsetYPx = with(density) { 30.dp.toPx() }
        val outwardPx = with(density) { 46.dp.toPx() }
        val belowPx = with(density) { 20.dp.toPx() }
        val edgeMarginX = with(density) { 6.dp.toPx() }
        val edgeMarginTop = with(density) { 4.dp.toPx() }
        val edgeMarginBottom = with(density) { 26.dp.toPx() }
        val gapPx = with(density) { 3.dp.toPx() }
        val visibleGroups = scene.constellations.mapIndexedNotNull { index, item ->
            val pts = item.flatIndices.mapNotNull { projected.getOrNull(it) }
            if (pts.isEmpty()) return@mapIndexedNotNull null
            val cx = pts.map { it.x }.average().toFloat() + offsetX
            val cy = pts.map { it.y }.average().toFloat() + offsetY
            if (cx < marginX || cx > widthPx - marginX || cy < marginY || cy > heightPx - marginY) {
                return@mapIndexedNotNull null
            }
            Triple(index, item, Offset(cx, cy))
        }
        val slots = visibleGroups.map { (index, item, center) ->
            val dx = center.x - centerX
            val dy = center.y - centerY
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val outwardX = center.x + dx / len * outwardPx
            val outwardY = center.y + dy / len * outwardPx
            val raw = listOf(
                Offset(center.x - labelWidthPx / 2f, center.y - offsetYPx - labelHeightPx),
                Offset(outwardX - labelWidthPx / 2f, outwardY - labelHeightPx / 2f),
                Offset(center.x - labelWidthPx / 2f, center.y + belowPx),
            ).map {
                clampMapLabel(it.x, it.y, labelWidthPx, labelHeightPx, widthPx, heightPx, edgeMarginX, edgeMarginTop, edgeMarginBottom)
            }.distinct()
            val rank = if (item.lit) 1f else 0f
            val priority = rank * 1_000_000f - hypot(dx, dy)
            MapLabelSlot(key = index, priority = priority, width = labelWidthPx, height = labelHeightPx, positions = raw)
        }
        val placements = placeMapLabels(slots, gapPx)
        visibleGroups.forEach { (index, item, _) ->
            val pos = placements[index] ?: return@forEach
            val labelColor = if (item.lit) {
                item.domain?.let { if (darkCanvas) it else darken(it, 0.68f) } ?: mapText
            } else {
                mapMuted
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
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
                    modifier = Modifier.testTag(
                        if (item.explicitGroup) "map_group_${item.name}" else "map_constellation_${item.name}",
                    ),
                )
            }
        }
    }

    // 第 3 层：知识点标题（放大到具体星球约 2.95 倍以上才显示；只显示当前画布内可见的星球）。
    // 2.0.0：节点数扩到 1,000+，同屏标签做重叠避让（已点亮优先、靠近视野中心优先）；放不下的标签暂隐，
    // 平移/继续放大后再出现；点按仍可查看任意星点详情。
    if (nodeAlpha > 0.01f) {
        val labelWidthPx = with(density) { 120.dp.toPx() }
        val labelHeightPx = with(density) { 16.dp.toPx() }
        val marginX = with(density) { 48.dp.toPx() }
        val marginTop = with(density) { 16.dp.toPx() }
        val marginBottom = with(density) { 30.dp.toPx() }
        val offsetYPx = with(density) { 13.dp.toPx() }
        val sidePx = with(density) { 8.dp.toPx() }
        val edgeMarginX = with(density) { 4.dp.toPx() }
        val edgeMarginTop = with(density) { 4.dp.toPx() }
        val edgeMarginBottom = with(density) { 22.dp.toPx() }
        val gapPx = with(density) { 3.dp.toPx() }
        val visibleNodes = scene.nodes.indices.mapNotNull { index ->
            val base = projected.getOrNull(index) ?: return@mapNotNull null
            val p = Offset(base.x + offsetX, base.y + offsetY)
            if (p.x < marginX || p.x > widthPx - marginX || p.y < marginTop || p.y > heightPx - marginBottom) {
                return@mapNotNull null
            }
            index to p
        }
        val slots = visibleNodes.map { (index, p) ->
            val raw = listOf(
                Offset(p.x - labelWidthPx / 2f, p.y + offsetYPx),
                Offset(p.x - labelWidthPx / 2f, p.y - offsetYPx - labelHeightPx),
                Offset(p.x + sidePx, p.y - labelHeightPx / 2f),
                Offset(p.x - sidePx - labelWidthPx, p.y - labelHeightPx / 2f),
            ).map {
                clampMapLabel(it.x, it.y, labelWidthPx, labelHeightPx, widthPx, heightPx, edgeMarginX, edgeMarginTop, edgeMarginBottom)
            }.distinct()
            val node = scene.nodes.getOrNull(index)?.node
            val rank = when (node?.mastery) {
                KnowledgeMastery.MASTERED -> 2f
                KnowledgeMastery.LEARNING -> 1f
                else -> 0f
            }
            val priority = rank * 1_000_000f - hypot(p.x - centerX, p.y - centerY)
            MapLabelSlot(key = index, priority = priority, width = labelWidthPx, height = labelHeightPx, positions = raw)
        }
        val placements = placeMapLabels(slots, gapPx)
        visibleNodes.forEach { (index, _) ->
            val pos = placements[index] ?: return@forEach
            val item = scene.nodes.getOrNull(index) ?: return@forEach
            Box(
                modifier = Modifier
                    .offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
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
}

/** 2.0.0 重置按钮：单独读取 zoom/offset 状态，避免移动地图时重组整张云图；只在视图偏离默认值时显示。 */
@Composable
private fun UnifiedStarMapResetButton(
    zoomState: MutableFloatState,
    offsetXState: MutableFloatState,
    offsetYState: MutableFloatState,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val zoom = zoomState.floatValue
    val offsetX = offsetXState.floatValue
    val offsetY = offsetYState.floatValue
    val resetNeeded = abs(zoom - 1f) > 0.005f || abs(offsetX) > 0.5f || abs(offsetY) > 0.5f
    if (resetNeeded) {
        LearnIconButton(
            icon = LearnIcons.Refresh,
            contentDescription = "重置视角",
            onClick = {
                zoomState.floatValue = 1f
                offsetXState.floatValue = 0f
                offsetYState.floatValue = 0f
            },
            tint = tint,
            iconSize = 18.dp,
            buttonSize = 40.dp,
            modifier = modifier.testTag("map_cloud_reset"),
        )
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
        // 2.0.0：内容 v4 用显式分组（锚点/模块/课程/岗位族）；旧 v3 数据回落到关联簇 + 星座主题名。
        val explicitGroups = cluster.nodes.any { it.seedGroupId.isNotBlank() }
        val start = base
        cluster.nodes.forEach { node ->
            nodes += MapNodeItem(node = node, cluster = cluster, domain = domain, seed = cluster.seedCluster)
        }
        val localGroups: List<List<Int>>
        val groupNames: List<String>
        if (explicitGroups) {
            val byGroup = LinkedHashMap<String, MutableList<Int>>()
            cluster.nodes.forEachIndexed { index, node ->
                val gid = node.seedGroupId.ifBlank { UNGROUPED_GROUP_ID }
                byGroup.getOrPut(gid) { ArrayList() }.add(index)
            }
            localGroups = byGroup.values.toList()
            groupNames = byGroup.entries.map { (gid, group) ->
                if (gid == UNGROUPED_GROUP_ID) {
                    "其他"
                } else {
                    group.firstNotNullOfOrNull { i ->
                        cluster.nodes.getOrNull(i)?.seedGroupTitle?.trim()?.takeIf { it.isNotEmpty() }
                    } ?: group.firstNotNullOfOrNull { i ->
                        cluster.nodes.getOrNull(i)?.seedConstellationName?.trim()?.takeIf { it.isNotEmpty() }
                    } ?: ""
                }
            }
        } else {
            val localEdges = if (cluster.seedCluster) relatedMapEdges(cluster.nodes) else emptyList()
            val groups = SeedStarLayout.groupsOf(cluster.nodes.size, localEdges)
            localEdges.forEach { (a, b) -> edges += (start + a) to (start + b) }
            localGroups = groups
            groupNames = groups.map { group ->
                group.mapNotNull { localIndex ->
                    cluster.nodes.getOrNull(localIndex)?.seedConstellationName?.trim()?.takeIf { it.isNotEmpty() }
                }.distinct().joinToString(" · ")
            }
        }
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
            groups = localGroups,
            seedRegion = cluster.seedCluster,
        )
        if (cluster.seedCluster) {
            localGroups.forEachIndexed { groupIndex, group ->
                val name = groupNames.getOrNull(groupIndex).orEmpty()
                if (name.isNotBlank()) {
                    constellations += MapConstellationItem(
                        name = name,
                        flatIndices = group.map { start + it },
                        lit = group.any { cluster.nodes.getOrNull(it)?.mastery != KnowledgeMastery.NOT_STARTED },
                        domain = domain,
                        explicitGroup = explicitGroups,
                    )
                }
            }
        }
        base += cluster.nodes.size
    }
    // 树形归属连线：跨分组/跨学科都按点 id 在整张星图里定位；不画语义关系边。
    val indexByPointId = HashMap<String, Int>(nodes.size)
    nodes.forEachIndexed { index, item -> item.node.seedPointId?.let { indexByPointId[it] = index } }
    val links = LinkedHashSet<Pair<Int, Int>>()
    nodes.forEachIndexed { index, item ->
        for (targetId in item.node.seedAttributionIds) {
            val other = indexByPointId[targetId] ?: continue
            if (other != index) links += minOf(index, other) to maxOf(index, other)
        }
    }
    return MapScene(
        nodes = nodes,
        edges = edges,
        links = links.toList(),
        regions = regions,
        constellations = constellations,
        placement = UnifiedStarLayout.layout(layoutRegions),
    )
}

private const val UNGROUPED_GROUP_ID = "__ungrouped__"

private data class MapLabelSlot(
    val key: Int,
    val priority: Float,
    val width: Float,
    val height: Float,
    val positions: List<Offset>,
)

private data class MapLabelBox(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)

/**
 * 2.0.0 标签避让：候选位置按优先级（已点亮/靠近视野中心优先、同分按稳定下标）依次尝试；
 * 与已放置标签（含 gap 间距）不重叠才采用；全部重叠则本次不显示该标签。
 */
private fun placeMapLabels(slots: List<MapLabelSlot>, gap: Float): Map<Int, Offset> {
    val chosen = HashMap<Int, Offset>()
    val boxes = ArrayList<MapLabelBox>()
    for (slot in slots.sortedWith(compareByDescending<MapLabelSlot> { it.priority }.thenBy { it.key })) {
        for (pos in slot.positions) {
            val box = MapLabelBox(pos.x, pos.y, slot.width, slot.height)
            val overlaps = boxes.any { other ->
                other.left < box.left + box.width + gap &&
                    box.left < other.left + other.width + gap &&
                    other.top < box.top + box.height + gap &&
                    box.top < other.top + other.height + gap
            }
            if (!overlaps) {
                chosen[slot.key] = pos
                boxes += box
                break
            }
        }
    }
    return chosen
}

private fun clampMapLabel(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    canvasWidth: Float,
    canvasHeight: Float,
    marginX: Float,
    marginTop: Float,
    marginBottom: Float,
): Offset {
    val maxLeft = (canvasWidth - width - marginX).coerceAtLeast(marginX)
    val maxTop = (canvasHeight - height - marginBottom).coerceAtLeast(marginTop)
    return Offset(
        x = left.coerceIn(marginX, maxLeft),
        y = top.coerceIn(marginTop, maxTop),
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

/**
 * 统一星图的星点绘制（2.0.0 起在父 Canvas 里统一调用，替代 1,000+ 个逐点子 Canvas）：
 * 种子学科与归入学科的自学要点都按领域色（未开始灰点/学习中微亮/已掌握高亮+光晕）；仅无种子范围的普通节点用中性色。
 * 原逐点 Box 的 depthScale / depthAlpha 由参数 [scale] / [alpha] 复现，视觉与 1.9.6 一致。
 */
private fun DrawScope.drawUnifiedMapStar(
    center: Offset,
    mastery: KnowledgeMastery,
    tint: Color,
    seed: Boolean,
    darkCanvas: Boolean,
    neutral: Color,
    unlitColor: Color,
    scale: Float,
    alpha: Float,
) {
    val base = if (seed) tint else neutral
    if (mastery != KnowledgeMastery.NOT_STARTED) {
        val haloRadius = (if (mastery == KnowledgeMastery.MASTERED) 19.dp.toPx() else 12.5.dp.toPx()) * scale
        val haloAlpha = when {
            mastery == KnowledgeMastery.MASTERED && seed -> 0.58f
            mastery == KnowledgeMastery.MASTERED -> 0.30f
            seed -> 0.30f
            else -> 0.16f
        } * alpha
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
    val rawCore = when {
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
    } * scale
    if (seed && mastery != KnowledgeMastery.NOT_STARTED && !darkCanvas) {
        // 浅色星云上给领域色星点加一圈很淡的深色底，避免金黄/浅绿等颜色发虚。
        drawCircle(
            color = Color(0x333D3D3A).copy(alpha = 0.2f * alpha),
            radius = coreRadius + 0.9.dp.toPx() * scale,
            center = center,
        )
    }
    drawCircle(color = rawCore.copy(alpha = rawCore.alpha * alpha), radius = coreRadius, center = center)
    if (mastery == KnowledgeMastery.MASTERED) {
        drawCircle(
            color = Color.White.copy(alpha = (if (seed) 0.85f else 0.5f) * alpha),
            radius = coreRadius * 0.42f,
            center = center,
        )
    }
}

/**
 * 统一星图手势：
 * - 固定 2.5D 视角，不使用单指旋转；
 * - 单指拖动（超过触摸阈值）→ 平移画面（保持缩放）；单指轻触 → 点按星点；
 * - 双指捏合 → 朝捏合中心缩放；双指同向拖动 → 平移；
 * - 轻触（未超过滑动阈值且未移动）→ 点按星点；拖动后松手不触发点按。
 * 与 Compose `detectTransformGestures` 的区别：不因按在节点上而中止；按压星点开始的双指缩放也能正常进行。
 */
private suspend fun PointerInputScope.detectUnifiedMapGestures(
    onZoom: (centroid: Offset, pan: Offset, zoom: Float) -> Unit,
    onPan: (pan: Offset) -> Unit,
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
                    if (panChange != Offset.Zero) {
                        onPan(panChange)
                    }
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
