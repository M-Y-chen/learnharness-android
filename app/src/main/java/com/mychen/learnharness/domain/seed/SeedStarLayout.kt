package com.mychen.learnharness.domain.seed

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 1.9.5 星图布局与投影：**每学科一张 3D 星图**（固定随机）。
 *
 * - [groupsOf] 由关联边求连通分量（星座 = 2–3 点小簇 + 孤立点）；
 * - [layout3D] 以星系固定种子在三维空间里散布星座：每个簇一个锚点（best-candidate 让簇间疏密错落），
 *   簇内点围绕锚点按三维对/三角/小环排布；同一数据每次打开位置稳定；
 * - [project] 把 3D 坐标按 yaw/pitch 旋转、透视投影到画布像素坐标，返回屏幕坐标与深度 z；
 * - 纯函数、不依赖 Android；由 [SeedStarLayoutTest] 锁定确定性、边界、簇内更近、三维深度与投影行为。
 */
object SeedStarLayout {

    /** 3D 场景半径占画布短边的比例（zoom=1 时）。 */
    const val SCENE_RADIUS_RATIO = 0.36f
    const val CAMERA_DISTANCE = 3.0f
    const val DEFAULT_YAW_RAD = 0.42f
    const val DEFAULT_PITCH_RAD = -0.26f
    const val ZOOM_MIN = 0.7f
    const val ZOOM_MAX = 3.0f
    const val PITCH_LIMIT_RAD = 1.15f

    private const val HALF_PAIR = 0.22f
    private const val TRIANGLE_RADIUS = 0.25f
    private const val RING_RADIUS = 0.27f
    private const val SINGLE_JITTER = 0.065f
    private const val CLUSTER_JITTER = 0.025f
    private const val COORD_LIMIT = 0.92f

    data class Star3D(val x: Float, val y: Float, val z: Float)

    /** 投影后的屏幕坐标（相对画布左上角，px）与旋转后的深度 z（约 -0.92..0.92，越大越靠前）。 */
    data class Projected(val x: Float, val y: Float, val z: Float)

    /**
     * 由无向关联边求连通分量（小簇）。返回每个簇内节点下标（升序），簇按最小下标排序；
     * 非法/越界/自环边忽略；未出现在任何边中的点为单点簇。
     */
    fun groupsOf(count: Int, edges: List<Pair<Int, Int>>): List<List<Int>> {
        if (count <= 0) return emptyList()
        val adj = Array(count) { ArrayList<Int>() }
        for ((a, b) in edges) {
            if (a !in 0 until count || b !in 0 until count || a == b) continue
            adj[a].add(b)
            adj[b].add(a)
        }
        val seen = BooleanArray(count)
        val result = ArrayList<List<Int>>()
        for (start in 0 until count) {
            if (seen[start]) continue
            val comp = ArrayList<Int>()
            val queue = ArrayDeque<Int>()
            queue.add(start)
            seen[start] = true
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                comp.add(cur)
                for (n in adj[cur]) if (!seen[n]) {
                    seen[n] = true
                    queue.add(n)
                }
            }
            result.add(comp.sorted())
        }
        return result.sortedBy { it.first() }
    }

    /**
     * 计算星点的三维归一化坐标（约在 [-0.92, 0.92] 内）。
     *
     * @param groups 节点下标的划分（每个下标恰好出现一次）；缺失时按单点处理。
     * @param seed 固定随机种子；同一星系同一数据每次布局一致。
     */
    fun layout3D(
        count: Int,
        groups: List<List<Int>>,
        seed: Int,
    ): List<Star3D> {
        if (count <= 0) return emptyList()
        val rng = Random(seed)

        // 规范化分组：保证 0 until count 每个下标出现且只出现一次。
        val assigned = BooleanArray(count)
        val cleanGroups = ArrayList<List<Int>>()
        for (g in groups) {
            val kept = g.filter { it in 0 until count && !assigned[it] }
            if (kept.isNotEmpty()) {
                kept.forEach { assigned[it] = true }
                cleanGroups.add(kept)
            }
        }
        for (i in 0 until count) if (!assigned[i]) cleanGroups.add(listOf(i))

        // 簇锚点：第一个在中心附近随机，其余用 best-candidate 选取离已有锚点最远的三维候选点。
        val anchors = ArrayList<Star3D>(cleanGroups.size)
        if (cleanGroups.size == 1) {
            anchors.add(
                Star3D(
                    x = jitter(rng, 0.10f),
                    y = jitter(rng, 0.10f),
                    z = jitter(rng, 0.14f),
                ),
            )
        } else {
            anchors.add(
                Star3D(
                    x = jitter(rng, 0.28f),
                    y = jitter(rng, 0.26f),
                    z = jitter(rng, 0.24f),
                ),
            )
            repeat(cleanGroups.size - 1) {
                var best = Star3D(0f, 0f, 0f)
                var bestScore = -1f
                repeat(96) {
                    val c = Star3D(
                        x = rng.nextFloat() * 1.32f - 0.66f,
                        y = rng.nextFloat() * 1.20f - 0.60f,
                        z = rng.nextFloat() * 1.10f - 0.55f,
                    )
                    var nearest = Float.MAX_VALUE
                    for (a in anchors) {
                        val d = distance(c, a)
                        if (d < nearest) nearest = d
                    }
                    if (nearest > bestScore) {
                        bestScore = nearest
                        best = c
                    }
                }
                anchors.add(best)
            }
        }

        // 打乱簇与锚点的对应关系，避免排在前面的簇总在固定方位。
        val order = (0 until cleanGroups.size).toMutableList()
        for (i in order.lastIndex downTo 1) {
            val j = rng.nextInt(i + 1)
            val t = order[i]
            order[i] = order[j]
            order[j] = t
        }
        val result = arrayOfNulls<Star3D>(count)
        for ((slot, groupIndex) in order.withIndex()) {
            val placed = placeCluster(cleanGroups[groupIndex], anchors[slot], rng)
            cleanGroups[groupIndex].forEachIndexed { i, nodeIndex -> result[nodeIndex] = placed[i] }
        }
        return result.map { it ?: Star3D(0f, 0f, 0f) }
    }

    /** 把一个簇的三维点围绕锚点排成小对/三角/小环，并做固定随机抖动与边界收拢。 */
    private fun placeCluster(group: List<Int>, anchor: Star3D, rng: Random): List<Star3D> {
        val k = group.size
        val rotation = rng.nextFloat() * (2f * PI.toFloat())
        val base: List<Star3D> = when (k) {
            1 -> listOf(Star3D(0f, 0f, 0f))
            2 -> {
                // 随机三维方向的一对；z 分量控制在 ±0.8 以内，避免透视过强。
                val z = (rng.nextFloat() * 2f - 1f) * 0.8f
                val r = sqrt((1f - z * z).coerceAtLeast(0f))
                val dx = r * cos(rotation)
                val dy = r * sin(rotation)
                listOf(
                    Star3D(-dx * HALF_PAIR, -dy * HALF_PAIR, -z * HALF_PAIR),
                    Star3D(dx * HALF_PAIR, dy * HALF_PAIR, z * HALF_PAIR),
                )
            }
            else -> {
                // 在随机法向的平面内排成三角/小环；法向随机使星座朝向各不相同。
                val nz = (rng.nextFloat() * 2f - 1f) * 0.85f
                val nr = sqrt((1f - nz * nz).coerceAtLeast(0f))
                val na = rng.nextFloat() * (2f * PI.toFloat())
                val n = Star3D(nr * cos(na), nr * sin(na), nz)
                val (u, v) = planeBasis(n)
                val radius = if (k == 3) TRIANGLE_RADIUS else RING_RADIUS
                List(k) { i ->
                    val a = rotation + i * (2f * PI.toFloat() / k)
                    val c = cos(a) * radius
                    val s = sin(a) * radius
                    Star3D(
                        x = u.x * c + v.x * s,
                        y = u.y * c + v.y * s,
                        z = u.z * c + v.z * s,
                    )
                }
            }
        }
        val jitterAmp = if (k == 1) SINGLE_JITTER else CLUSTER_JITTER
        return base.map { p ->
            Star3D(
                x = (anchor.x + p.x + jitter(rng, jitterAmp)).coerceIn(-COORD_LIMIT, COORD_LIMIT),
                y = (anchor.y + p.y + jitter(rng, jitterAmp)).coerceIn(-COORD_LIMIT, COORD_LIMIT),
                z = (anchor.z + p.z + jitter(rng, jitterAmp)).coerceIn(-COORD_LIMIT, COORD_LIMIT),
            )
        }
    }

    /** 给定法向 n，返回平面内一组正交基 (u, v)。 */
    private fun planeBasis(n: Star3D): Pair<Star3D, Star3D> {
        val ref = if (kotlin.math.abs(n.x) < 0.85f) Star3D(1f, 0f, 0f) else Star3D(0f, 1f, 0f)
        val ux = n.y * ref.z - n.z * ref.y
        val uy = n.z * ref.x - n.x * ref.z
        val uz = n.x * ref.y - n.y * ref.x
        val ul = sqrt(ux * ux + uy * uy + uz * uz).coerceAtLeast(1e-5f)
        val u = Star3D(ux / ul, uy / ul, uz / ul)
        val v = Star3D(
            n.y * u.z - n.z * u.y,
            n.z * u.x - n.x * u.z,
            n.x * u.y - n.y * u.x,
        )
        return u to v
    }

    /**
     * 三维旋转 + 透视投影：
     * 先绕 Y 轴 yaw、再绕 X 轴 pitch；相机距离 3，越靠前的点放大越多。
     * 返回屏幕像素坐标与深度 z；yaw/pitch/zoom 变化时布局本身不变（只换视角）。
     *
     * 默认参数（[offsetX]/[offsetY]/[sceneRadiusRatio]）保持 1.9.5 既有调用与单张星图行为不变；
     * 统一星图（[UnifiedStarLayout]）用它们叠加相机平移与更小的场景半径：
     * 屏幕坐标 = 画布中心 + offset + 旋转/透视后的场景坐标 × min(宽, 高) × [sceneRadiusRatio] × zoom。
     *
     * @param offsetX 相机平移的横向屏幕偏移（px，正数向右）。
     * @param offsetY 相机平移的纵向屏幕偏移（px，正数向下）。
     * @param sceneRadiusRatio 场景半径占画布短边的比例；默认 [SCENE_RADIUS_RATIO]。
     */
    fun project(
        points: List<Star3D>,
        yaw: Float,
        pitch: Float,
        zoom: Float,
        widthPx: Float,
        heightPx: Float,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
        sceneRadiusRatio: Float = SCENE_RADIUS_RATIO,
    ): List<Projected> {
        if (points.isEmpty()) return emptyList()
        val safeW = max(widthPx, 1f)
        val safeH = max(heightPx, 1f)
        val base = min(safeW, safeH) * sceneRadiusRatio * zoom
        val centerX = safeW / 2f + offsetX
        val centerY = safeH / 2f + offsetY
        val cy = cos(yaw)
        val sy = sin(yaw)
        val cp = cos(pitch)
        val sp = sin(pitch)
        return points.map { p ->
            val x1 = p.x * cy + p.z * sy
            val z1 = -p.x * sy + p.z * cy
            val y2 = p.y * cp - z1 * sp
            val z2 = p.y * sp + z1 * cp
            val persp = CAMERA_DISTANCE / (CAMERA_DISTANCE - z2).coerceAtLeast(0.8f)
            Projected(
                x = centerX + x1 * base * persp,
                y = centerY + y2 * base * persp,
                z = z2,
            )
        }
    }

    /** 深度缩放（0.80×–1.08×）：越靠前越大。 */
    fun depthScale(z: Float): Float = 0.80f + 0.28f * ((z.coerceIn(-1f, 1f) + 1f) / 2f)

    /** 深度透明度（0.66–1.0）：越远越暗。 */
    fun depthAlpha(z: Float): Float = 0.66f + 0.34f * ((z.coerceIn(-1f, 1f) + 1f) / 2f)

    /** 屏幕空间两个投影点的距离（便于命中检测/测试）。 */
    fun screenDistance(a: Projected, b: Projected): Float = hypot(a.x - b.x, a.y - b.y)

    private fun distance(a: Star3D, b: Star3D): Float =
        sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z))

    /** [-amp, amp] 的固定随机抖动。 */
    private fun jitter(rng: Random, amp: Float): Float = (rng.nextFloat() * 2f - 1f) * amp
}
