package com.mychen.learnharness.domain.seed

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 1.9.5 云图改版：**统一固定视角 2.5D 星图**的纯逻辑（不依赖 Android，可在 JVM 单测中直接运行）。
 *
 * 一张星图同时容纳多个「区域」（学科 = 种子区域，我的星团 = 非种子区域）：
 * - [layout] 把每个区域放到一个椭圆环上的锚点（[REGION_RING_RX] × [REGION_RING_RY]），
 *   区域内部复用 [SeedStarLayout.layout3D] 的固定随机 3D 小簇布局，再按局部尺度缩小并平移到锚点；
 * - 角度只由**排序后的区域 id** 决定（另加由全部 id 派生的固定相位），与输入 regions 顺序无关；
 *   每个区域的局部布局随机种子只取 `id.hashCode()`，z 抖动也只由 id 决定，因此同一组数据每次位置稳定；
 * - 区域数 > [REGION_COMFORT_COUNT] 时按 `sqrt(REGION_COMFORT_COUNT / n)` 缩小局部尺度，避免大量区域互相挤压；
 * - 非种子区域（我的星团）使用 [NON_SEED_REGION_SCALE]（0.82×）略小的局部尺度，与学科区域可区分；
 * - 空输入返回空 [Placement]；每个节点恰好一个位置，`regionNodeIndices` 与 `positions` 对齐。
 *
 * 相机与标签（无 Android 依赖，UI 只做状态持有与手势转发）：
 * - 固定 2.5D 斜视角：投影使用 [DEFAULT_YAW_RAD] / [DEFAULT_PITCH_RAD]，**不提供旋转**；
 * - [zoomAround] 双指缩放（朝捏合中心，zoom 限制在 [ZOOM_MIN]..[ZOOM_MAX]）+ 双指平移；
 *   [panBy] 单指拖动平移（保持当前 zoom）；两者偏移都限制在 ±max(宽, 高) × [OFFSET_LIMIT_FACTOR]，
 *   避免拖丢；
 * - [subjectLabelAlpha] / [constellationLabelAlpha] / [nodeLabelAlpha] 是随 zoom 变化的 smoothstep
 *   淡入/淡出：低倍只看学科名，放大依次看星座名、知识点名；相邻两层在过渡带交叉淡化且同一时刻至多一层接近 1。
 *
 * 由 [UnifiedStarLayoutTest] 锁定确定性、输入顺序无关、区域间距/组内更近、相机公式与标签分层；
 * 投影仍由 [SeedStarLayout.project] 完成（统一星图传入 offset 与 [SCENE_RADIUS_RATIO]）。
 */
object UnifiedStarLayout {

    // ---------------------------------------------------------------------
    // 相机与标签常量（与 UI 约定，勿改数值）
    // ---------------------------------------------------------------------

    const val DEFAULT_YAW_RAD = 0.42f
    const val DEFAULT_PITCH_RAD = -0.26f
    const val ZOOM_MIN = 0.70f
    const val ZOOM_MAX = 6.0f
    const val SCENE_RADIUS_RATIO = 0.32f

    /** 学科名淡入起止 zoom；[SUBJECT_LABEL_IN_START] 之前为 0，[SUBJECT_LABEL_IN_END] 之后为 1。 */
    const val SUBJECT_LABEL_IN_START = 1.22f
    const val SUBJECT_LABEL_IN_END = 1.38f
    /** 学科名淡出起止 zoom（与星座名淡入同区间，交叉淡化）。 */
    const val SUBJECT_LABEL_OUT_START = 1.82f
    const val SUBJECT_LABEL_OUT_END = 1.98f

    /** 星座名淡入起止 zoom。 */
    const val CONSTELLATION_LABEL_IN_START = 1.82f
    const val CONSTELLATION_LABEL_IN_END = 1.98f
    /** 星座名淡出起止 zoom（与知识点名淡入同区间，交叉淡化）。 */
    const val CONSTELLATION_LABEL_OUT_START = 2.95f
    const val CONSTELLATION_LABEL_OUT_END = 3.12f

    /** 知识点名淡入起止 zoom；[NODE_LABEL_IN_END] 之后保持 1。 */
    const val NODE_LABEL_IN_START = 2.95f
    const val NODE_LABEL_IN_END = 3.12f

    // ---------------------------------------------------------------------
    // 布局常量
    // ---------------------------------------------------------------------

    /** 区域锚点所在椭圆环的半轴（场景单位，长轴在 y 方向以贴合竖屏）。 */
    const val REGION_RING_RX = 0.98f
    const val REGION_RING_RY = 1.34f

    /** 区域内部布局的基准局部尺度（种子学科区域）。 */
    const val REGION_LOCAL_SCALE = 0.25f

    /** 非种子区域（我的星团）相对种子区域的局部尺度倍率。 */
    const val NON_SEED_REGION_SCALE = 0.82f

    /** 区域数超过该值后开始按 sqrt(该值 / n) 缩小局部尺度。 */
    const val REGION_COMFORT_COUNT = 9

    /** 区域整体（锚点）的 z 小抖动幅度：|z| ≤ 该值；同一区域所有节点共享，保证组内相对距离不变。 */
    const val REGION_Z_JITTER = 0.18f

    /** 相机偏移（offsetX/offsetY）相对 max(宽, 高) 的限幅倍率：±max(宽, 高) × 该值。 */
    const val OFFSET_LIMIT_FACTOR = 2f

    private val TWO_PI = (2.0 * PI).toFloat()

    /** 椭圆弧长查表采样数：用等弧长分布代替等角度分布，让环上相邻区域间距更均匀（尤其是上下两端）。 */
    private const val RING_SAMPLES = 1024

    /** 生成区域 z 抖动随机数时混入的固定盐值（与局部布局种子 id.hashCode() 区分开）。 */
    private const val REGION_Z_SALT = 0x5A17

    // ---------------------------------------------------------------------
    // 数据模型
    // ---------------------------------------------------------------------

    /**
     * 一个待布局的区域。
     *
     * @param id 稳定且唯一的区域 id（学科 id 或我的星团 id）；排序后决定环上角度，并作为局部布局随机种子。
     * @param nodeCount 该区域的节点数；≤ 0 时不产生节点（但区域仍有锚点、`regionNodeIndices[id]` 为空）。
     * @param groups 区域内节点的分组（星座/孤立点），语义同 [SeedStarLayout.layout3D]；
     *   缺失、越界、重复下标由 `layout3D` 规范化，不会丢点或重复放点。
     * @param seedRegion 是否为种子区域（学科）；非种子区域（我的星团）局部尺度略小（[NON_SEED_REGION_SCALE]）。
     */
    data class Region(
        val id: String,
        val nodeCount: Int,
        val groups: List<List<Int>>,
        val seedRegion: Boolean,
    )

    /**
     * 统一星图的布局结果。
     *
     * @param positions 所有节点的 3D 坐标：按输入 regions 展开顺序对齐（第 1 个区域的节点在前，依此类推）。
     * @param regionCenters 每个区域的 3D 锚点（按区域 id 排序插入，便于稳定迭代）；包含区域 z 抖动。
     * @param regionNodeIndices 每个区域的节点在 [positions] 中的下标（按输入 regions 顺序拼接；
     *   无节点的区域为空列表）。正常输入下每个下标恰好属于一个区域。
     * @param regionOrder 区域 id 的输入顺序（与 [positions] 的展开顺序一致；重复 id 原样保留）。
     */
    data class Placement(
        val positions: List<SeedStarLayout.Star3D>,
        val regionCenters: Map<String, SeedStarLayout.Star3D>,
        val regionNodeIndices: Map<String, List<Int>>,
        val regionOrder: List<String>,
    )

    /** 相机状态：zoom 缩放、offsetX/offsetY 屏幕平移（px）；视角固定为 2.5D 斜视角。 */
    data class CameraState(
        val zoom: Float,
        val offsetX: Float,
        val offsetY: Float,
    )

    // ---------------------------------------------------------------------
    // 统一星图布局
    // ---------------------------------------------------------------------

    /**
     * 把多个区域排布成一张统一的固定视角 2.5D 星图。
     *
     * 确定性与输入顺序无关：区域按 id 排序后等弧长分布在椭圆环上（n=1 时锚点在原点）；
     * 每个区域的局部布局只依赖自身 id / nodeCount / groups 与种子区域标记，不受 regions 顺序影响。
     * 同一组 regions 任意重排，[Placement.regionCenters] 完全相同，[Placement.positions] 仅按输入顺序重排。
     *
     * 空输入返回空 Placement；重复 id 时这些区域共享锚点，`regionNodeIndices[id]` 按输入顺序合并下标
     * （正常数据应保证 id 唯一）。
     */
    fun layout(regions: List<Region>): Placement {
        if (regions.isEmpty()) {
            return Placement(
                positions = emptyList(),
                regionCenters = emptyMap(),
                regionNodeIndices = emptyMap(),
                regionOrder = emptyList(),
            )
        }

        // 以排序后的唯一 id 决定环上角度与锚点：输入顺序只影响展开顺序，不影响任何区域的位置。
        val sortedIds = regions.map { it.id }.distinct().sorted()
        val uniqueCount = sortedIds.size
        val phase = ringPhaseFraction(sortedIds)

        // n > 9 时按 sqrt(9 / n) 缩小局部尺度，保证大量区域时仍留出间隔。
        val crowdScale = if (uniqueCount > REGION_COMFORT_COUNT) {
            sqrt(REGION_COMFORT_COUNT.toFloat() / uniqueCount.toFloat())
        } else {
            1f
        }

        val anchors = LinkedHashMap<String, SeedStarLayout.Star3D>(uniqueCount)
        val nodeIndices = LinkedHashMap<String, MutableList<Int>>(uniqueCount)
        for ((rank, id) in sortedIds.withIndex()) {
            anchors[id] = anchorFor(id, rank, uniqueCount, phase)
            nodeIndices[id] = ArrayList()
        }

        val positions = ArrayList<SeedStarLayout.Star3D>()
        for (region in regions) {
            val anchor = anchors.getValue(region.id)
            val scale = REGION_LOCAL_SCALE *
                (if (region.seedRegion) 1f else NON_SEED_REGION_SCALE) *
                crowdScale
            // 区域内部复用固定随机 3D 布局：种子只取 id，与输入顺序及其他区域无关。
            val local = SeedStarLayout.layout3D(region.nodeCount, region.groups, region.id.hashCode())
            val bucket = nodeIndices.getValue(region.id)
            for (localPoint in local) {
                bucket.add(positions.size)
                positions.add(
                    SeedStarLayout.Star3D(
                        x = anchor.x + localPoint.x * scale,
                        y = anchor.y + localPoint.y * scale,
                        z = anchor.z + localPoint.z * scale,
                    ),
                )
            }
        }

        // 区域中心与下标映射按 id 排序插入：与输入顺序无关的稳定迭代顺序。
        val centers = LinkedHashMap<String, SeedStarLayout.Star3D>(uniqueCount)
        val indices = LinkedHashMap<String, List<Int>>(uniqueCount)
        for (id in sortedIds) {
            centers[id] = anchors.getValue(id)
            indices[id] = nodeIndices.getValue(id).toList()
        }
        return Placement(
            positions = positions,
            regionCenters = centers,
            regionNodeIndices = indices,
            regionOrder = regions.map { it.id },
        )
    }

    /**
     * 计算一个区域的 3D 锚点。
     *
     * - 只有一个区域时靠近原点（精确为原点），让单区域星图居中；
     * - 多个区域时按排序后的名次等弧长落在椭圆环上，z 加 ±[REGION_Z_JITTER] 的小抖动（只由 id 决定）；
     * - 同一 id 的锚点与区域集合中的其他 id 无关（除环上的名次/总数外），重复输入顺序不会改变结果。
     */
    private fun anchorFor(id: String, rank: Int, count: Int, phaseFraction: Float): SeedStarLayout.Star3D {
        if (count <= 1) return SeedStarLayout.Star3D(0f, 0f, 0f)
        val fraction = phaseFraction + rank.toFloat() / count.toFloat()
        val ringPoint = ellipsePoint(fraction)
        return SeedStarLayout.Star3D(
            x = ringPoint.x,
            y = ringPoint.y,
            z = regionZShift(id),
        )
    }

    /**
     * 由全部排序后的区域 id 派生一个固定相位（0..1 的弧长比例），让不同区域集合的椭圆环朝向略有变化，
     * 避免所有星图都从同一角度开始；只用 `String.hashCode()`（JVM 规范稳定），同一集合每次结果一致。
     */
    private fun ringPhaseFraction(sortedIds: List<String>): Float {
        var hash = 0x1F123BB5
        for (id in sortedIds) hash = 31 * hash + id.hashCode()
        val bits = hash.toLong() and 0xFFFFFFL
        return bits / 16777216f
    }

    /**
     * 椭圆环上按**弧长**均匀取点：fraction ∈ [0, 1) 表示从角度 0 起走过的周长比例（自动回绕）。
     * 等弧长而不是等角度，可避免椭圆上下两端（y 极值附近）相邻区域过密。
     */
    private fun ellipsePoint(fraction: Float): SeedStarLayout.Star3D {
        val arcs = ringArcLengths
        val total = arcs[RING_SAMPLES]
        val wrapped = ((fraction % 1f) + 1f) % 1f
        val target = wrapped * total
        var low = 0
        var high = RING_SAMPLES
        while (low < high) {
            val mid = (low + high) ushr 1
            if (arcs[mid] < target) low = mid + 1 else high = mid
        }
        val index = low.coerceAtLeast(1)
        val before = arcs[index - 1]
        val after = arcs[index]
        val between = if (after > before) {
            ((target - before) / (after - before)).coerceIn(0f, 1f)
        } else {
            0f
        }
        val angle = TWO_PI * (index - 1 + between) / RING_SAMPLES
        return SeedStarLayout.Star3D(
            x = REGION_RING_RX * cos(angle),
            y = REGION_RING_RY * sin(angle),
            z = 0f,
        )
    }

    /** 区域 z 抖动：只由区域 id 决定的固定随机值，|结果| ≤ [REGION_Z_JITTER]。 */
    private fun regionZShift(id: String): Float {
        val rng = Random(id.hashCode() * 31 + REGION_Z_SALT)
        return (rng.nextFloat() * 2f - 1f) * REGION_Z_JITTER
    }

    /** 椭圆环累计弧长表：[RING_SAMPLES] + 1 个采样点，`arcs[i]` = 从角度 0 到 `2π·i/RING_SAMPLES` 的弧长。 */
    private val ringArcLengths: FloatArray by lazy {
        val arcs = FloatArray(RING_SAMPLES + 1)
        var previousX = REGION_RING_RX
        var previousY = 0f
        var length = 0f
        for (i in 1..RING_SAMPLES) {
            val angle = TWO_PI * i.toFloat() / RING_SAMPLES
            val x = REGION_RING_RX * cos(angle)
            val y = REGION_RING_RY * sin(angle)
            length += hypot(x - previousX, y - previousY)
            arcs[i] = length
            previousX = x
            previousY = y
        }
        arcs
    }

    // ---------------------------------------------------------------------
    // 相机：固定 2.5D 视角、缩放 + 平移
    // ---------------------------------------------------------------------

    /**
     * 双指手势：朝捏合中心缩放 + 双指平移，返回新的相机状态（固定 2.5D 视角不变）。
     *
     * 记画布中心 (cx, cy)、`f = newZoom / zoom`、`newZoom = (zoom × zoomFactor).coerceIn(ZOOM_MIN, ZOOM_MAX)`：
     * - `newOffsetX = centroidX + panX - cx + f × (offsetX + cx - centroidX)`（y 同理）；
     * - 这样「捏合中心下的场景点」缩放后仍停在同一屏幕位置（`panX/panY` 再整体平移屏幕结果）；
     * - zoomFactor ≤ 0（或 NaN）视为 1；当前 zoom 非正/非有限时按 1 处理，避免除零；
     * - offset 最终限制在 ±max(宽, 高) × [OFFSET_LIMIT_FACTOR]，避免拖丢；非有限的 offset 归零。
     */
    fun zoomAround(
        zoom: Float,
        offsetX: Float,
        offsetY: Float,
        centroidX: Float,
        centroidY: Float,
        panX: Float,
        panY: Float,
        zoomFactor: Float,
        widthPx: Float,
        heightPx: Float,
    ): CameraState {
        val safeZoom = if (zoom.isFinite() && zoom > 0f) zoom else 1f
        val safeFactor = if (zoomFactor > 0f) zoomFactor else 1f
        val newZoom = (safeZoom * safeFactor).coerceIn(ZOOM_MIN, ZOOM_MAX)
        val factor = newZoom / safeZoom
        val centerX = widthPx / 2f
        val centerY = heightPx / 2f
        val span = maxOf(widthPx, heightPx, 0f)
        val limit = if (span.isFinite()) span * OFFSET_LIMIT_FACTOR else 0f
        val newOffsetX = clampOffset(
            centroidX + panX - centerX + factor * (offsetX + centerX - centroidX),
            limit,
        )
        val newOffsetY = clampOffset(
            centroidY + panY - centerY + factor * (offsetY + centerY - centroidY),
            limit,
        )
        return CameraState(
            zoom = newZoom,
            offsetX = newOffsetX,
            offsetY = newOffsetY,
        )
    }

    private fun clampOffset(value: Float, limit: Float): Float = when {
        !value.isFinite() -> 0f
        value < -limit -> -limit
        value > limit -> limit
        else -> value
    }

    /**
     * 单指拖动平移：zoom 不变，仅把屏幕偏移累加 `(panX, panY)` 并按与 [zoomAround] 相同的限幅收敛。
     *
     * - 当前 zoom 非法/非正时按 1 处理，并夹在 [ZOOM_MIN]..[ZOOM_MAX]；
     * - offset / pan 非有限时按 0 处理；结果限制在 ±max(宽, 高) × [OFFSET_LIMIT_FACTOR]。
     * - 手势层保证单指拖动超过触摸阈值后才调用；未超过阈值仍按点按处理。
     */
    fun panBy(
        zoom: Float,
        offsetX: Float,
        offsetY: Float,
        panX: Float,
        panY: Float,
        widthPx: Float,
        heightPx: Float,
    ): CameraState {
        val safeZoom = if (zoom.isFinite() && zoom > 0f) zoom.coerceIn(ZOOM_MIN, ZOOM_MAX) else 1f
        val span = maxOf(widthPx, heightPx, 0f)
        val limit = if (span.isFinite()) span * OFFSET_LIMIT_FACTOR else 0f
        return CameraState(
            zoom = safeZoom,
            offsetX = clampOffset(offsetX + panX, limit),
            offsetY = clampOffset(offsetY + panY, limit),
        )
    }

    // ---------------------------------------------------------------------
    // 标签分层（随 zoom 的 smoothstep 淡入/淡出）
    // ---------------------------------------------------------------------

    /**
     * 学科名透明度：zoom 1.22→1.38 淡入，1.82→1.98 淡出（与星座名交叉淡化）。
     * zoom = 1 时为 0；1.38..1.82 为 1；之后保持 0。
     */
    fun subjectLabelAlpha(zoom: Float): Float {
        val fadeIn = smoothstep(SUBJECT_LABEL_IN_START, SUBJECT_LABEL_IN_END, zoom)
        val fadeOut = 1f - smoothstep(SUBJECT_LABEL_OUT_START, SUBJECT_LABEL_OUT_END, zoom)
        return fadeIn * fadeOut
    }

    /**
     * 星座名透明度：zoom 1.82→1.98 淡入，2.95→3.12 淡出（与知识点名交叉淡化）。
     * zoom = 1 时为 0；1.98..2.95 为 1。
     */
    fun constellationLabelAlpha(zoom: Float): Float {
        val fadeIn = smoothstep(CONSTELLATION_LABEL_IN_START, CONSTELLATION_LABEL_IN_END, zoom)
        val fadeOut = 1f - smoothstep(CONSTELLATION_LABEL_OUT_START, CONSTELLATION_LABEL_OUT_END, zoom)
        return fadeIn * fadeOut
    }

    /**
     * 知识点名透明度：zoom 2.95→3.12 淡入，之后保持 1；zoom = 1 时为 0。
     */
    fun nodeLabelAlpha(zoom: Float): Float = smoothstep(NODE_LABEL_IN_START, NODE_LABEL_IN_END, zoom)

    /** 标准 smoothstep：value ≤ start 返回 0，value ≥ end 返回 1，中间为 3t² − 2t³（端点导数为 0，过渡平滑）。 */
    private fun smoothstep(start: Float, end: Float, value: Float): Float {
        if (value.isNaN()) return 0f
        val span = end - start
        if (span <= 0f) return if (value >= end) 1f else 0f
        val t = ((value - start) / span).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }
}
