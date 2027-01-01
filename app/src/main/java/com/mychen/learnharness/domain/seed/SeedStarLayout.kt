package com.mychen.learnharness.domain.seed

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * 1.9.4 v2 星图布局：**按关联小簇聚集、固定随机、错落分布**（不再使用整齐网格或黄金角均匀链）。
 *
 * - [groups] 由内容标注的关联边（主题/先修）+ 同一学习会话关联得到连通分量；同簇点靠近成小簇。
 * - 每个星系的布局由固定种子（星系/点 id 哈希）决定：同一数据每次打开位置一致，但不再行列对齐，
 *   簇与簇之间随机散落、簇内随机朝向与抖动，呈星图感。
 * - 所有坐标都在 `[starMargin, width-starMargin] × [starMargin, height-starMargin]` 内（含光晕留白）。
 * - 纯函数，不依赖 Android；由 [SeedStarLayoutTest] 锁定确定性、边界与“簇内更近/簇间更远”。
 */
object SeedStarLayout {

    /** 星点视觉最大半径约 19dp（已掌握光晕）；四周至少留 24dp，避免光晕被裁切。 */
    const val STAR_MARGIN_DP = 24f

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
     * 计算星点中心坐标（单位 dp，相对星系画布左上角）。
     *
     * @param groups 节点下标的划分（每个下标恰好出现一次）；为空或缺失时按单点处理。
     * @param seed 固定随机种子；同一星系同一数据每次布局一致。
     */
    fun layout(
        count: Int,
        widthDp: Float,
        heightDp: Float,
        groups: List<List<Int>>,
        seed: Int,
    ): List<Pair<Float, Float>> {
        if (count <= 0) return emptyList()
        val w = max(widthDp, 1f)
        val h = max(heightDp, 1f)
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
        if (cleanGroups.size == 1) {
            // 单簇：在画布中央附近随机落点（固定随机），簇内仍可成组。
            val cx = w * (0.5f + jitter(rng, 0.07f))
            val cy = h * (0.5f + jitter(rng, 0.08f))
            return placeCluster(cleanGroups.single(), cx, cy, w, h, rng)
        }

        val marginStar = min(STAR_MARGIN_DP, min(w, h) / 2f)
        val anchorMarginX = max(marginStar + 26f, w * 0.145f).coerceAtMost(w / 2f)
        val anchorMarginY = max(marginStar + 22f, h * 0.21f).coerceAtMost(h / 2f)
        val left = anchorMarginX
        val right = max(left, w - anchorMarginX)
        val top = anchorMarginY
        val bottom = max(top, h - anchorMarginY)

        // 固定随机 + best-candidate：第一个簇落在中部区域，后续簇不断选“离已有簇最远”的候选点，
        // 得到疏密不一、错落有致的簇位置（不是行列网格，也不是均匀圆环）。
        val anchors = ArrayList<Pair<Float, Float>>(cleanGroups.size)
        val firstCx = w / 2f + jitter(rng, (right - left) * 0.18f)
        val firstCy = h / 2f + jitter(rng, (bottom - top) * 0.24f)
        anchors.add(firstCx.coerceIn(left, right) to firstCy.coerceIn(top, bottom))
        repeat(cleanGroups.size - 1) {
            var bestX = left
            var bestY = top
            var bestScore = -1f
            repeat(72) {
                val cx = left + rng.nextFloat() * (right - left)
                val cy = top + rng.nextFloat() * (bottom - top)
                var nearest = Float.MAX_VALUE
                for ((ax, ay) in anchors) {
                    val d = hypot(cx - ax, cy - ay)
                    if (d < nearest) nearest = d
                }
                if (nearest > bestScore) {
                    bestScore = nearest
                    bestX = cx
                    bestY = cy
                }
            }
            anchors.add(bestX to bestY)
        }

        // 打乱簇与锚点的对应关系，避免“排在前面的簇总在固定方位”。
        val order = (0 until cleanGroups.size).toMutableList()
        for (i in order.lastIndex downTo 1) {
            val j = rng.nextInt(i + 1)
            val t = order[i]
            order[i] = order[j]
            order[j] = t
        }
        val centers = arrayOfNulls<Pair<Float, Float>>(count)
        for ((slot, groupIndex) in order.withIndex()) {
            val (ax, ay) = anchors[slot]
            val placed = placeCluster(cleanGroups[groupIndex], ax, ay, w, h, rng)
            cleanGroups[groupIndex].forEachIndexed { i, nodeIndex -> centers[nodeIndex] = placed[i] }
        }
        return centers.map { it ?: (w / 2f to h / 2f) }
    }

    /** 把一个簇的点围绕锚点排成小三角/小对/小环，并做固定随机抖动与边界收拢。 */
    private fun placeCluster(
        group: List<Int>,
        anchorX: Float,
        anchorY: Float,
        widthDp: Float,
        heightDp: Float,
        rng: Random,
    ): List<Pair<Float, Float>> {
        val margin = min(STAR_MARGIN_DP, min(widthDp, heightDp) / 2f)
        val k = group.size
        val rotation = rng.nextFloat() * (2f * Math.PI.toFloat())
        val base = when (k) {
            1 -> listOf(0f to 0f)
            2 -> {
                val half = 18f
                val dx = cos(rotation) * half
                val dy = sin(rotation) * half
                listOf(-dx to -dy, dx to dy)
            }
            3 -> {
                val radius = 19.5f
                List(3) { i ->
                    val a = rotation + i * (2f * Math.PI.toFloat() / 3f)
                    cos(a) * radius to sin(a) * radius
                }
            }
            4 -> {
                val radius = 21f
                List(4) { i ->
                    val a = rotation + i * (Math.PI.toFloat() / 2f)
                    cos(a) * radius to sin(a) * radius
                }
            }
            else -> {
                val radius = 23f
                List(k) { i ->
                    val a = rotation + i * (2f * Math.PI.toFloat() / k)
                    cos(a) * radius to sin(a) * radius
                }
            }
        }
        // 单点簇加一点抖动，避免都精准落在锚点；其余也给 2.4dp 抖动，使星点更自然。
        val jitterAmp = if (k == 1) 6.5f else 2.4f
        return base.map { (dx, dy) ->
            val x = (anchorX + dx + jitter(rng, jitterAmp)).coerceIn(margin, max(margin, widthDp - margin))
            val y = (anchorY + dy + jitter(rng, jitterAmp)).coerceIn(margin, max(margin, heightDp - margin))
            x to y
        }
    }

    /** [-amp, amp] 的固定随机抖动。 */
    private fun jitter(rng: Random, amp: Float): Float = (rng.nextFloat() * 2f - 1f) * amp
}
