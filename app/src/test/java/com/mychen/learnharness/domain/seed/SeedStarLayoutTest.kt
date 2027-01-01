package com.mychen.learnharness.domain.seed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * 1.9.5 v3 星图布局与投影：连通分量成簇、固定随机三维布局（同种子稳定）、
 * 簇内靠近/簇间远离、孤立点分散、3D 深度、yaw/pitch/zoom 投影与边界健壮性。
 */
class SeedStarLayoutTest {

    private fun dist3(a: SeedStarLayout.Star3D, b: SeedStarLayout.Star3D): Float =
        sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z))

    private fun dist3(positions: List<SeedStarLayout.Star3D>, a: Int, b: Int): Float =
        dist3(positions[a], positions[b])

    private fun dist2(a: SeedStarLayout.Projected, b: SeedStarLayout.Projected): Float =
        hypot(a.x - b.x, a.y - b.y)

    private fun assertFinite(positions: List<SeedStarLayout.Star3D>, label: String) {
        positions.forEachIndexed { i, p ->
            assertTrue("$label[$i].x 应为有限值（实际 ${p.x}）", p.x.isFinite())
            assertTrue("$label[$i].y 应为有限值（实际 ${p.y}）", p.y.isFinite())
            assertTrue("$label[$i].z 应为有限值（实际 ${p.z}）", p.z.isFinite())
        }
    }

    private fun assertInBounds(positions: List<SeedStarLayout.Star3D>, label: String) {
        positions.forEachIndexed { i, p ->
            assertTrue("$label[$i] x=${p.x} 应在 ±0.92 内", abs(p.x) <= 0.92f + 1e-4f)
            assertTrue("$label[$i] y=${p.y} 应在 ±0.92 内", abs(p.y) <= 0.92f + 1e-4f)
            assertTrue("$label[$i] z=${p.z} 应在 ±0.92 内", abs(p.z) <= 0.92f + 1e-4f)
        }
    }

    // ---------------------------------------------------------------------
    // groupsOf
    // ---------------------------------------------------------------------

    @Test
    fun `groupsOf keeps connected components and isolates while ignoring invalid edges`() {
        // 0-1 一对；2-3-4 三点簇；5 孤立；自环/越界/重复边忽略。
        val groups = SeedStarLayout.groupsOf(
            count = 6,
            edges = listOf(0 to 1, 2 to 3, 3 to 4, 5 to 5, 5 to 99, -1 to 2, 2 to 3),
        )
        assertEquals(listOf(listOf(0, 1), listOf(2, 3, 4), listOf(5)), groups)
    }

    @Test
    fun `groupsOf returns empty for non-positive counts and isolates without edges`() {
        assertEquals(emptyList<List<Int>>(), SeedStarLayout.groupsOf(0, listOf(0 to 1)))
        assertEquals(emptyList<List<Int>>(), SeedStarLayout.groupsOf(-3, listOf(0 to 1)))
        assertEquals(
            listOf(listOf(0), listOf(1), listOf(2)),
            SeedStarLayout.groupsOf(3, emptyList()),
        )
    }

    @Test
    fun `groupsOf follows chains and merges overlapping edges bidirectionally`() {
        // 0-1-2-3 连成链；4-5 一对；6 孤立；边可乱序给出。
        val groups = SeedStarLayout.groupsOf(
            count = 7,
            edges = listOf(2 to 3, 0 to 1, 4 to 5, 1 to 2),
        )
        assertEquals(listOf(listOf(0, 1, 2, 3), listOf(4, 5), listOf(6)), groups)
        // 每个下标恰好出现一次（不重不漏）。
        val flattened = groups.flatten()
        assertEquals((0 until 7).toList(), flattened)
    }

    // ---------------------------------------------------------------------
    // layout3D：确定性与随机性
    // ---------------------------------------------------------------------

    @Test
    fun `layout3D is deterministic for the same seed and groups`() {
        val groups = listOf(listOf(0, 1), listOf(2), listOf(3, 4), listOf(5))
        val first = SeedStarLayout.layout3D(6, groups, seed = 20261231)
        val second = SeedStarLayout.layout3D(6, groups, seed = 20261231)
        assertEquals(first, second)
        assertEquals(6, first.size)
    }

    @Test
    fun `layout3D differs across seeds and group partitions`() {
        val groups = listOf(listOf(0, 1), listOf(2), listOf(3, 4), listOf(5))
        val base = SeedStarLayout.layout3D(6, groups, seed = 20261231)
        val otherSeed = SeedStarLayout.layout3D(6, groups, seed = 20261232)
        assertNotEquals(base, otherSeed)

        val otherGroups = listOf(listOf(0, 1, 2), listOf(3), listOf(4, 5))
        val regrouped = SeedStarLayout.layout3D(6, otherGroups, seed = 20261231)
        assertNotEquals(base, regrouped)
    }

    // ---------------------------------------------------------------------
    // layout3D：边界与健壮性
    // ---------------------------------------------------------------------

    @Test
    fun `all star positions stay finite and inside the 3D bounds across seeds counts and shapes`() {
        val seeds = listOf(1, 7, 42, 101, -99, Int.MIN_VALUE, Int.MAX_VALUE)
        val counts = listOf(1, 2, 3, 4, 5, 6, 8, 12)
        for (seed in seeds) {
            for (count in counts) {
                // 每两个相邻点组成一对，覆盖多簇与孤立点。
                val groups = buildList {
                    var i = 0
                    while (i < count) {
                        if (i + 1 < count) add(listOf(i, i + 1)) else add(listOf(i))
                        i += 2
                    }
                }
                val positions = SeedStarLayout.layout3D(count, groups, seed)
                assertEquals("seed=$seed count=$count", count, positions.size)
                assertFinite(positions, "seed=$seed count=$count")
                assertInBounds(positions, "seed=$seed count=$count")
            }
        }
    }

    @Test
    fun `empty and single point inputs are handled`() {
        assertEquals(emptyList<SeedStarLayout.Star3D>(), SeedStarLayout.layout3D(0, emptyList(), seed = 1))
        assertEquals(emptyList<SeedStarLayout.Star3D>(), SeedStarLayout.layout3D(-2, emptyList(), seed = 1))

        val singleDefault = SeedStarLayout.layout3D(1, emptyList(), seed = 9)
        assertEquals(1, singleDefault.size)
        assertFinite(singleDefault, "single")
        assertInBounds(singleDefault, "single")

        val singleGroup = SeedStarLayout.layout3D(1, listOf(listOf(0)), seed = 9)
        assertEquals(singleDefault, singleGroup)
    }

    @Test
    fun `very large count still places every star once inside bounds`() {
        val count = 128
        val groups = SeedStarLayout.groupsOf(
            count = count,
            edges = (0 until count - 1 step 2).map { it to it + 1 },
        )
        val positions = SeedStarLayout.layout3D(count, groups, seed = 42)
        assertEquals(count, positions.size)
        assertFinite(positions, "large")
        assertInBounds(positions, "large")
    }

    @Test
    fun `missing or messy groups still place every star exactly once`() {
        val positions = SeedStarLayout.layout3D(
            count = 5,
            groups = listOf(listOf(0, 1), listOf(0, 2), listOf(9, 3), listOf(4)),
            seed = 5,
        )
        assertEquals(5, positions.size)
        assertFinite(positions, "messy")
        assertInBounds(positions, "messy")
        // 越界/重复下标被忽略：0 与 1 仍成对，且 0-1 比 0-2/0-3/0-4 更近。
        val pair = dist3(positions, 0, 1)
        assertTrue("0-1 应为同簇近邻（实际 $pair）", pair < 0.5f)
        assertTrue("0 的最近星应是关联点 1（0-2=${dist3(positions, 0, 2)}）", pair < dist3(positions, 0, 2))
        assertTrue("0 的最近星应是关联点 1（0-3=${dist3(positions, 0, 3)}）", pair < dist3(positions, 0, 3))
        assertTrue("0 的最近星应是关联点 1（0-4=${dist3(positions, 0, 4)}）", pair < dist3(positions, 0, 4))
    }

    // ---------------------------------------------------------------------
    // layout3D：簇内靠近 / 簇间远离 / 孤立点分布
    // ---------------------------------------------------------------------

    @Test
    fun `related pairs sit together and are each other nearest star`() {
        // 两对 + 两个孤立点：同簇应明显近于其它簇。
        val groups = listOf(listOf(0, 1), listOf(2), listOf(3, 4), listOf(5))
        val positions = SeedStarLayout.layout3D(6, groups, seed = 7)

        val d01 = dist3(positions, 0, 1)
        val d34 = dist3(positions, 3, 4)
        assertTrue("关联对 0-1 应靠近（实际 $d01）", d01 < 0.5f)
        assertTrue("关联对 3-4 应靠近（实际 $d34）", d34 < 0.5f)
        assertTrue("0 的最近星应是关联点 1", d01 < dist3(positions, 0, 2))
        assertTrue("1 的最近星应是关联点 0", d01 < dist3(positions, 1, 5))
        assertTrue("3 的最近星应是关联点 4", d34 < dist3(positions, 3, 2))
        assertTrue("4 的最近星应是关联点 3", d34 < dist3(positions, 4, 0))

        // 孤立点不应贴进关联对/其它簇：与所有非自身点都保持距离。
        for (other in listOf(0, 1, 3, 4, 5)) {
            if (other != 2) {
                val d = dist3(positions, 2, other)
                assertTrue("孤立点 2 与 $other 应分属不同簇（实际 $d）", d > d01 + 0.05f)
            }
        }
        for (other in listOf(0, 1, 2, 3, 4)) {
            if (other != 5) {
                val d = dist3(positions, 5, other)
                assertTrue("孤立点 5 与 $other 应分属不同簇（实际 $d）", d > d01 + 0.05f)
            }
        }
    }

    @Test
    fun `three point cluster keeps all members close and nearer than other clusters`() {
        val groups = listOf(listOf(0, 1, 2), listOf(3, 4), listOf(5))
        val positions = SeedStarLayout.layout3D(6, groups, seed = 11)
        for (a in 0..2) {
            for (b in a + 1..2) {
                val d = dist3(positions, a, b)
                assertTrue("三点簇内 $a-$b 距离 $d 应 <= 0.55", d <= 0.55f)
            }
        }
        // 三点簇内任意两点都比簇内点到簇外点更近。
        val maxInner = maxOf(
            dist3(positions, 0, 1),
            dist3(positions, 0, 2),
            dist3(positions, 1, 2),
        )
        for (a in 0..2) {
            for (b in 3..5) {
                val d = dist3(positions, a, b)
                assertTrue("簇内点 $a 到簇外点 $b 的距离 $d 应大于簇内最远 $maxInner", d > maxInner)
            }
        }
    }

    @Test
    fun `isolated stars are spread apart instead of overlapping`() {
        val groups = (0 until 7).map { listOf(it) }
        val positions = SeedStarLayout.layout3D(7, groups, seed = 42)
        assertEquals(7, positions.size)
        assertInBounds(positions, "isolated")
        // 任意两个孤立点都不重叠且保持最小间距。
        var minPair = Float.MAX_VALUE
        for (a in positions.indices) {
            for (b in a + 1 until positions.size) {
                val d = dist3(positions, a, b)
                if (d < minPair) minPair = d
                assertTrue("孤立点 $a 与 $b 不应重合（实际 $d）", d > 0.05f)
            }
        }
        assertTrue("孤立点之间应明显分散（最小间距 $minPair）", minPair > 0.25f)

        // 三维分布：三个轴都应有一定跨度，不能压成一条线或一个平面。
        val xs = positions.map { it.x }
        val ys = positions.map { it.y }
        val zs = positions.map { it.z }
        assertTrue("x 跨度应足够（实际 ${xs.max() - xs.min()}）", xs.max() - xs.min() > 0.5f)
        assertTrue("y 跨度应足够（实际 ${ys.max() - ys.min()}）", ys.max() - ys.min() > 0.5f)
        assertTrue("z 跨度应足够（实际 ${zs.max() - zs.min()}）", zs.max() - zs.min() > 0.4f)
    }

    @Test
    fun `layout is scattered in 3D instead of a flat grid`() {
        // 三对 + 两个孤立点：多个簇锚点应错落。
        val groups = listOf(listOf(0, 1), listOf(2, 3), listOf(4, 5), listOf(6), listOf(7))
        val positions = SeedStarLayout.layout3D(8, groups, seed = 42)
        assertEquals(8, positions.size)
        assertInBounds(positions, "scattered")

        // 固定随机：再次计算坐标完全一致。
        assertEquals(positions, SeedStarLayout.layout3D(8, groups, seed = 42))

        // 至少三个轴都不应压成少数几个平面值。
        val distinctX = positions.map { (it.x * 100).toInt() }.distinct().size
        val distinctY = positions.map { (it.y * 100).toInt() }.distinct().size
        val distinctZ = positions.map { (it.z * 100).toInt() }.distinct().size
        assertTrue("星点 x 不应整齐排成少数列（实际 $distinctX 个）", distinctX >= 5)
        assertTrue("星点 y 不应整齐排成少数行（实际 $distinctY 个）", distinctY >= 5)
        assertTrue("星点 z 不应全部同深度（实际 $distinctZ 个）", distinctZ >= 5)
    }

    @Test
    fun `farther clusters remain separated when many clusters are placed`() {
        // 4 对 + 4 孤立点：不同簇之间应保持间隔，不互相重叠。
        val groups = listOf(
            listOf(0, 1), listOf(2, 3), listOf(4, 5), listOf(6, 7),
            listOf(8), listOf(9), listOf(10), listOf(11),
        )
        val positions = SeedStarLayout.layout3D(12, groups, seed = 20261231)
        assertEquals(12, positions.size)
        assertInBounds(positions, "many")

        // 每个簇内的最近邻应在簇内（没有点被随机甩到别的簇的锚点旁）。
        for (group in groups) {
            if (group.size < 2) continue
            for (i in group) {
                val nearestOther = positions.indices
                    .filter { it != i && it !in group }
                    .minOf { dist3(positions, i, it) }
                val farthestInner = group.filter { it != i }.maxOf { dist3(positions, i, it) }
                assertTrue(
                    "点 $i 的簇内最远距离 $farthestInner 应小于到簇外最近点距离 $nearestOther",
                    farthestInner < nearestOther,
                )
            }
        }
    }

    // ---------------------------------------------------------------------
    // 3D 深度与深度视觉
    // ---------------------------------------------------------------------

    @Test
    fun `layout places stars at varying depth z`() {
        val groups = listOf(listOf(0, 1), listOf(2, 3), listOf(4), listOf(5, 6), listOf(7))
        val positions = SeedStarLayout.layout3D(8, groups, seed = 20261231)
        val zs = positions.map { it.z }
        assertTrue("三维布局应有非零深度", zs.any { abs(it) > 0.05f })
        assertTrue("不同星点应有不同深度（至少 4 档）", zs.map { (it * 100).toInt() }.distinct().size >= 4)
        assertTrue("深度应覆盖正负两侧", zs.any { it > 0.1f } && zs.any { it < -0.1f })
        assertTrue("z 范围应明显（实际 ${zs.max() - zs.min()}）", zs.max() - zs.min() > 0.3f)
    }

    @Test
    fun `depthScale and depthAlpha are bounded and monotonic`() {
        // 端点与中点。
        assertEquals(0.80f, SeedStarLayout.depthScale(-1f), 1e-4f)
        assertEquals(1.08f, SeedStarLayout.depthScale(1f), 1e-4f)
        assertEquals(0.94f, SeedStarLayout.depthScale(0f), 1e-4f)
        assertEquals(0.66f, SeedStarLayout.depthAlpha(-1f), 1e-4f)
        assertEquals(1.00f, SeedStarLayout.depthAlpha(1f), 1e-4f)
        assertEquals(0.83f, SeedStarLayout.depthAlpha(0f), 1e-4f)

        // 越界深度按 [-1, 1] 夹紧，不产生越界缩放/透明度。
        assertEquals(SeedStarLayout.depthScale(-1f), SeedStarLayout.depthScale(-5f), 1e-6f)
        assertEquals(SeedStarLayout.depthScale(1f), SeedStarLayout.depthScale(5f), 1e-6f)
        assertEquals(SeedStarLayout.depthAlpha(-1f), SeedStarLayout.depthAlpha(-5f), 1e-6f)
        assertEquals(SeedStarLayout.depthAlpha(1f), SeedStarLayout.depthAlpha(5f), 1e-6f)

        // 越靠前越大/越不透明，且范围 0.80..1.08 / 0.66..1.0。
        var prevScale = Float.NEGATIVE_INFINITY
        var prevAlpha = Float.NEGATIVE_INFINITY
        var z = -1f
        while (z <= 1f) {
            val scale = SeedStarLayout.depthScale(z)
            val alpha = SeedStarLayout.depthAlpha(z)
            assertTrue("z=$z scale=$scale 应在 [0.80, 1.08]", scale in 0.80f..1.08f)
            assertTrue("z=$z alpha=$alpha 应在 [0.66, 1.00]", alpha in 0.66f..1.00f)
            assertTrue("depthScale 应随 z 单调递增", scale >= prevScale)
            assertTrue("depthAlpha 应随 z 单调递增", alpha >= prevAlpha)
            prevScale = scale
            prevAlpha = alpha
            z += 0.25f
        }
    }

    // ---------------------------------------------------------------------
    // project：中心、透视、旋转、缩放、边界
    // ---------------------------------------------------------------------

    @Test
    fun `project returns empty for empty input and handles tiny canvases`() {
        assertEquals(
            emptyList<SeedStarLayout.Projected>(),
            SeedStarLayout.project(emptyList(), 0f, 0f, 1f, 400f, 300f),
        )
        val stars = listOf(SeedStarLayout.Star3D(0f, 0f, 0f), SeedStarLayout.Star3D(0.5f, -0.4f, 0.3f))
        val projected = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, 1f, 0f, 0f)
        assertEquals(2, projected.size)
        projected.forEach { p ->
            assertTrue(p.x.isFinite() && p.y.isFinite() && p.z.isFinite())
        }
    }

    @Test
    fun `project maps the origin to the canvas center and keeps points finite`() {
        val origin = listOf(SeedStarLayout.Star3D(0f, 0f, 0f))
        val projected = SeedStarLayout.project(
            origin,
            yaw = SeedStarLayout.DEFAULT_YAW_RAD,
            pitch = SeedStarLayout.DEFAULT_PITCH_RAD,
            zoom = 1f,
            widthPx = 380f,
            heightPx = 240f,
        )
        assertEquals(1, projected.size)
        assertEquals(190f, projected.single().x, 1e-3f)
        assertEquals(120f, projected.single().y, 1e-3f)
        assertEquals(0f, projected.single().z, 1e-4f)

        // 任意旋转下原点始终投影到中心。
        for (yaw in listOf(-2f, -0.5f, 0f, 0.42f, 1.3f)) {
            for (pitch in listOf(-1.0f, -0.26f, 0f, 0.8f)) {
                val p = SeedStarLayout.project(origin, yaw, pitch, 1f, 420f, 260f).single()
                assertEquals("yaw=$yaw pitch=$pitch", 210f, p.x, 1e-3f)
                assertEquals("yaw=$yaw pitch=$pitch", 130f, p.y, 1e-3f)
            }
        }
    }

    @Test
    fun `projection is symmetric around the canvas center with no rotation`() {
        val stars = listOf(
            SeedStarLayout.Star3D(0.6f, 0f, 0f),
            SeedStarLayout.Star3D(-0.6f, 0f, 0f),
            SeedStarLayout.Star3D(0f, 0.5f, 0f),
            SeedStarLayout.Star3D(0f, -0.5f, 0f),
        )
        val projected = SeedStarLayout.project(stars, yaw = 0f, pitch = 0f, zoom = 1f, widthPx = 400f, heightPx = 300f)
        val cx = 200f
        val cy = 150f
        // 场景半径按画布短边计算：min(400, 300) * 0.36 = 108px。
        val base = 300f * SeedStarLayout.SCENE_RADIUS_RATIO
        assertEquals(cx + 0.6f * base, projected[0].x, 1e-2f)
        assertEquals(cx - 0.6f * base, projected[1].x, 1e-2f)
        assertEquals(cy + 0.5f * base, projected[2].y, 1e-2f)
        assertEquals(cy - 0.5f * base, projected[3].y, 1e-2f)
        assertEquals(0f, projected[0].z, 1e-4f)
        assertEquals(0f, projected[1].z, 1e-4f)
        // 无旋转时 z 不参与透视放大：+x 与 -x 到中心距离相等。
        assertEquals(abs(projected[0].x - cx), abs(projected[1].x - cx), 1e-3f)
    }

    @Test
    fun `project applies perspective so nearer stars are magnified more`() {
        val stars = listOf(
            SeedStarLayout.Star3D(0.5f, 0f, 0.5f),
            SeedStarLayout.Star3D(0.5f, 0f, -0.5f),
            SeedStarLayout.Star3D(0.5f, 0f, 0f),
        )
        val projected = SeedStarLayout.project(stars, yaw = 0f, pitch = 0f, zoom = 1f, widthPx = 400f, heightPx = 300f)
        val cx = 200f
        val base = 300f * SeedStarLayout.SCENE_RADIUS_RATIO
        // z=+0.5 更靠前：persp = 3/(3-0.5) = 1.2；z=-0.5：3/3.5≈0.857；z=0：1。
        assertEquals(cx + 0.5f * base * (3f / 2.5f), projected[0].x, 1e-2f)
        assertEquals(cx + 0.5f * base * (3f / 3.5f), projected[1].x, 1e-2f)
        assertEquals(cx + 0.5f * base, projected[2].x, 1e-2f)
        assertTrue(projected[0].x > projected[2].x)
        assertTrue(projected[2].x > projected[1].x)
        // 输出的 z 保留旋转后的深度。
        assertEquals(0.5f, projected[0].z, 1e-4f)
        assertEquals(-0.5f, projected[1].z, 1e-4f)
    }

    @Test
    fun `yaw rotation changes projected positions and depth`() {
        val stars = listOf(
            SeedStarLayout.Star3D(0.8f, 0f, 0f),
            SeedStarLayout.Star3D(0f, 0.4f, 0.6f),
        )
        val widthPx = 400f
        val heightPx = 300f
        val base = 300f * SeedStarLayout.SCENE_RADIUS_RATIO
        val noYaw = SeedStarLayout.project(stars, yaw = 0f, pitch = 0f, zoom = 1f, widthPx = widthPx, heightPx = heightPx)
        val quarterYaw = SeedStarLayout.project(stars, yaw = (PI / 2).toFloat(), pitch = 0f, zoom = 1f, widthPx = widthPx, heightPx = heightPx)

        // (0.8,0,0) 绕 Y 转 90°：x→0，z→-0.8；所以从中心右侧移到画布中心，深度变负。
        assertEquals(200f + 0.8f * base, noYaw[0].x, 1e-2f)
        assertEquals(200f, quarterYaw[0].x, 1e-2f)
        assertEquals(0f, noYaw[0].z, 1e-4f)
        assertEquals(-0.8f, quarterYaw[0].z, 1e-3f)

        // 第二个点带 z 分量：yaw 变化会改变投影 x。
        assertTrue("yaw 旋转应改变投影位置", abs(noYaw[1].x - quarterYaw[1].x) > 5f)
        assertTrue("yaw 旋转应改变深度", abs(noYaw[1].z - quarterYaw[1].z) > 0.1f)
        // 星图布局本身不变，只是换视角：输入 point 未被修改且两次投影数量一致。
        assertEquals(2, noYaw.size)
        assertEquals(2, quarterYaw.size)
        assertEquals(0.8f, stars[0].x, 1e-6f)
    }

    @Test
    fun `pitch rotation changes projected positions and depth`() {
        val stars = listOf(SeedStarLayout.Star3D(0f, 0.8f, 0f))
        val flat = SeedStarLayout.project(stars, yaw = 0f, pitch = 0f, zoom = 1f, widthPx = 400f, heightPx = 300f)
        val tilted = SeedStarLayout.project(stars, yaw = 0f, pitch = 0.9f, zoom = 1f, widthPx = 400f, heightPx = 300f)
        val base = 300f * SeedStarLayout.SCENE_RADIUS_RATIO
        assertEquals(150f + 0.8f * base, flat[0].y, 1e-2f)
        // 倾斜后 y2 = y·cos(pitch)，z2 = y·sin(pitch)，透视因子 = 3/(3 - z2)。
        val tiltedZ = 0.8f * kotlin.math.sin(0.9f)
        val tiltedPersp = SeedStarLayout.CAMERA_DISTANCE / (SeedStarLayout.CAMERA_DISTANCE - tiltedZ)
        assertEquals(150f + 0.8f * base * kotlin.math.cos(0.9f) * tiltedPersp, tilted[0].y, 1e-2f)
        assertTrue("pitch 倾斜后 y 投影应变小", tilted[0].y < flat[0].y)
        assertTrue("pitch 倾斜后应产生正深度", tilted[0].z > 0.3f)
        assertEquals(0f, flat[0].z, 1e-4f)

        // 默认视角同时带 yaw 与 pitch；改变 pitch 会改变屏幕位置。
        val defaultView = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, 1f, 400f, 300f)
        val otherPitch = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD + 0.5f, 1f, 400f, 300f)
        assertTrue(abs(defaultView[0].y - otherPitch[0].y) > 1f)
    }

    @Test
    fun `zoom scales projected offsets around the canvas center without changing depth`() {
        val stars = listOf(
            SeedStarLayout.Star3D(0.5f, -0.3f, 0.2f),
            SeedStarLayout.Star3D(-0.6f, 0.4f, -0.4f),
            SeedStarLayout.Star3D(0f, 0f, 0f),
        )
        val cx = 380f / 2f
        val cy = 240f / 2f
        val one = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, 1f, 380f, 240f)
        val two = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, 2f, 380f, 240f)
        val maxZoom = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, SeedStarLayout.ZOOM_MAX, 380f, 240f)

        for (i in stars.indices) {
            assertEquals("点 $i 的 x 偏移应随 zoom 线性放大", (one[i].x - cx) * 2f, two[i].x - cx, 1e-2f)
            assertEquals("点 $i 的 y 偏移应随 zoom 线性放大", (one[i].y - cy) * 2f, two[i].y - cy, 1e-2f)
            assertEquals("zoom 不应改变深度", one[i].z, two[i].z, 1e-5f)
            assertEquals("zoom 不应改变深度", one[i].z, maxZoom[i].z, 1e-5f)
        }
        // 中心点始终在画布中心。
        assertEquals(cx, two[2].x, 1e-3f)
        assertEquals(cy, two[2].y, 1e-3f)
        // zoom 变大后离中心更远（非中心点）。
        assertTrue(abs(two[0].x - cx) > abs(one[0].x - cx))
    }

    @Test
    fun `projected stars remain finite and reasonably bounded for on-screen layouts`() {
        // 多个真实种子与视角下，投影坐标保持有限且不会无穷/NaN 爆炸；
        // 默认视角 + zoom=1 时全部星点落在画布外扩留白范围内。
        val groups = listOf(listOf(0, 1), listOf(2, 3), listOf(4), listOf(5, 6), listOf(7))
        val positions = SeedStarLayout.layout3D(8, groups, seed = 20261231)
        val width = 379f
        val height = 224f
        for (yaw in listOf(-2f, -0.9f, 0f, SeedStarLayout.DEFAULT_YAW_RAD, 0.9f, 2f)) {
            for (pitch in listOf(-SeedStarLayout.PITCH_LIMIT_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, 0f, SeedStarLayout.PITCH_LIMIT_RAD)) {
                for (zoom in listOf(SeedStarLayout.ZOOM_MIN, 1f, 1.6f)) {
                    val projected = SeedStarLayout.project(positions, yaw, pitch, zoom, width, height)
                    assertEquals(positions.size, projected.size)
                    projected.forEachIndexed { i, p ->
                        assertTrue("yaw=$yaw pitch=$pitch zoom=$zoom [$i] x=${p.x}", p.x.isFinite())
                        assertTrue("yaw=$yaw pitch=$pitch zoom=$zoom [$i] y=${p.y}", p.y.isFinite())
                        assertTrue("yaw=$yaw pitch=$pitch zoom=$zoom [$i] z=${p.z}", p.z.isFinite())
                        assertTrue("深度应在 ±1.5 内（实际 ${p.z}）", abs(p.z) < 1.5f)
                        // 3D 场景半径 0.36×短边，即使透视 + zoom=1.6 也不应飞出画面太远。
                        assertTrue("x=${p.x} 不应远离画布", p.x > -width && p.x < width * 2f)
                        assertTrue("y=${p.y} 不应远离画布", p.y > -height && p.y < height * 2f)
                    }
                }
            }
        }
    }

    @Test
    fun `default view and constants stay within designed ranges`() {
        assertTrue(SeedStarLayout.SCENE_RADIUS_RATIO > 0f && SeedStarLayout.SCENE_RADIUS_RATIO < 0.5f)
        assertTrue(SeedStarLayout.CAMERA_DISTANCE > 0.92f)
        assertTrue(SeedStarLayout.ZOOM_MIN < 1f && SeedStarLayout.ZOOM_MAX > 1f)
        assertTrue(SeedStarLayout.ZOOM_MIN > 0f)
        assertTrue(SeedStarLayout.PITCH_LIMIT_RAD > 0f && SeedStarLayout.PITCH_LIMIT_RAD < (PI / 2).toFloat())
        assertTrue(abs(SeedStarLayout.DEFAULT_YAW_RAD) < SeedStarLayout.PITCH_LIMIT_RAD + 1f)
        assertTrue(abs(SeedStarLayout.DEFAULT_PITCH_RAD) <= SeedStarLayout.PITCH_LIMIT_RAD)
        assertTrue(SeedStarLayout.DEFAULT_YAW_RAD != 0f)
        assertTrue(SeedStarLayout.DEFAULT_PITCH_RAD != 0f)
    }

    @Test
    fun `screenDistance matches projected euclidean distance`() {
        val a = SeedStarLayout.Projected(10f, 20f, 0.3f)
        val b = SeedStarLayout.Projected(13f, 24f, -0.4f)
        assertEquals(5f, SeedStarLayout.screenDistance(a, b), 1e-4f)
        assertEquals(0f, SeedStarLayout.screenDistance(a, a), 1e-6f)

        val stars = listOf(SeedStarLayout.Star3D(0.3f, 0.2f, 0.1f), SeedStarLayout.Star3D(-0.4f, 0.5f, -0.2f))
        val projected = SeedStarLayout.project(stars, SeedStarLayout.DEFAULT_YAW_RAD, SeedStarLayout.DEFAULT_PITCH_RAD, 1f, 380f, 240f)
        assertEquals(dist2(projected[0], projected[1]), SeedStarLayout.screenDistance(projected[0], projected[1]), 1e-4f)
        assertTrue(SeedStarLayout.screenDistance(projected[0], projected[1]) > 0f)
    }

    // ---------------------------------------------------------------------
    // project：统一星图新增参数（offsetX / offsetY / sceneRadiusRatio）
    // ---------------------------------------------------------------------

    @Test
    fun `project defaults keep the legacy formula and match explicit defaults`() {
        val stars = listOf(
            SeedStarLayout.Star3D(0.5f, -0.3f, 0.2f),
            SeedStarLayout.Star3D(-0.6f, 0.4f, -0.4f),
            SeedStarLayout.Star3D(0f, 0f, 0f),
        )
        val implicit = SeedStarLayout.project(
            stars,
            SeedStarLayout.DEFAULT_YAW_RAD,
            SeedStarLayout.DEFAULT_PITCH_RAD,
            1.3f,
            380f,
            240f,
        )
        val explicit = SeedStarLayout.project(
            stars,
            SeedStarLayout.DEFAULT_YAW_RAD,
            SeedStarLayout.DEFAULT_PITCH_RAD,
            1.3f,
            380f,
            240f,
            offsetX = 0f,
            offsetY = 0f,
            sceneRadiusRatio = SeedStarLayout.SCENE_RADIUS_RATIO,
        )
        assertEquals("默认参数应与显式传入默认值完全一致", implicit, explicit)

        // 1.9.5 既有公式保持：无旋转时 +x / +y 偏移 = 场景坐标 × min(宽, 高) × 0.36 × zoom。
        assertEquals(0.36f, SeedStarLayout.SCENE_RADIUS_RATIO, 0f)
        val axis = listOf(SeedStarLayout.Star3D(0.5f, 0f, 0f), SeedStarLayout.Star3D(0f, -0.4f, 0f))
        val flat = SeedStarLayout.project(axis, yaw = 0f, pitch = 0f, zoom = 1f, widthPx = 400f, heightPx = 300f)
        val base = 300f * 0.36f
        assertEquals(200f + 0.5f * base, flat[0].x, 1e-2f)
        assertEquals(150f, flat[0].y, 1e-2f)
        assertEquals(200f, flat[1].x, 1e-2f)
        assertEquals(150f - 0.4f * base, flat[1].y, 1e-2f)
        assertEquals(0f, flat[0].z, 1e-4f)
        assertEquals(0f, flat[1].z, 1e-4f)
    }

    @Test
    fun `project offsets shift every projected point without changing depth`() {
        val stars = listOf(
            SeedStarLayout.Star3D(0.5f, -0.3f, 0.2f),
            SeedStarLayout.Star3D(-0.6f, 0.4f, -0.4f),
            SeedStarLayout.Star3D(0f, 0f, 0f),
        )
        val yaw = SeedStarLayout.DEFAULT_YAW_RAD
        val pitch = SeedStarLayout.DEFAULT_PITCH_RAD
        val zoom = 1.4f
        val base = SeedStarLayout.project(stars, yaw, pitch, zoom, 400f, 300f)
        val offsetX = 25f
        val offsetY = -14f
        val shifted = SeedStarLayout.project(
            stars,
            yaw,
            pitch,
            zoom,
            400f,
            300f,
            offsetX = offsetX,
            offsetY = offsetY,
        )
        for (i in stars.indices) {
            assertEquals("点 $i 的 x 应平移 offsetX", base[i].x + offsetX, shifted[i].x, 1e-3f)
            assertEquals("点 $i 的 y 应平移 offsetY", base[i].y + offsetY, shifted[i].y, 1e-3f)
            assertEquals("平移不应改变深度", base[i].z, shifted[i].z, 0f)
        }
        // 原点 = 画布中心 + offset。
        assertEquals(200f + offsetX, shifted[2].x, 1e-3f)
        assertEquals(150f + offsetY, shifted[2].y, 1e-3f)

        // 反向 offset 同样精确（与默认布局关于中心对称）。
        val back = SeedStarLayout.project(
            stars,
            yaw,
            pitch,
            zoom,
            400f,
            300f,
            offsetX = -offsetX,
            offsetY = -offsetY,
        )
        for (i in stars.indices) {
            assertEquals(base[i].x - offsetX, back[i].x, 1e-3f)
            assertEquals(base[i].y - offsetY, back[i].y, 1e-3f)
            assertEquals(base[i].z, back[i].z, 0f)
        }
    }

    @Test
    fun `project uses a custom sceneRadiusRatio for scaling and offsets`() {
        val axis = listOf(
            SeedStarLayout.Star3D(0.5f, 0f, 0f),
            SeedStarLayout.Star3D(0f, 0.5f, 0f),
            SeedStarLayout.Star3D(0f, 0f, 0f),
        )
        val width = 400f
        val height = 300f
        val ratio = UnifiedStarLayout.SCENE_RADIUS_RATIO
        assertEquals(0.32f, ratio, 0f)
        val base = 300f * ratio
        val custom = SeedStarLayout.project(
            axis,
            yaw = 0f,
            pitch = 0f,
            zoom = 1f,
            widthPx = width,
            heightPx = height,
            offsetX = 10f,
            offsetY = -6f,
            sceneRadiusRatio = ratio,
        )
        // +x / +y 各自按 min(宽, 高) × ratio 投射，原点落在 中心 + offset。
        assertEquals(200f + 10f + 0.5f * base, custom[0].x, 1e-2f)
        assertEquals(150f - 6f, custom[0].y, 1e-2f)
        assertEquals(200f + 10f, custom[1].x, 1e-2f)
        assertEquals(150f - 6f + 0.5f * base, custom[1].y, 1e-2f)
        assertEquals(200f + 10f, custom[2].x, 1e-3f)
        assertEquals(150f - 6f, custom[2].y, 1e-3f)

        // 自定义比例比默认 0.36 小：统一星图的场景偏移更小、更紧凑。
        val default = SeedStarLayout.project(axis, yaw = 0f, pitch = 0f, zoom = 1f, widthPx = width, heightPx = height)
        val defaultOffset = default[0].x - 200f
        val customOffset = custom[0].x - (200f + 10f)
        assertTrue("自定义 ratio 应小于默认 0.36 的投影偏移（$customOffset vs $defaultOffset）", customOffset < defaultOffset)
        assertEquals(0.5f * 300f * 0.36f, defaultOffset, 1e-2f)
        assertEquals(0.5f * 300f * 0.32f, customOffset, 1e-2f)

        // 与 zoom 线性：zoom = 2 时场景偏移翻倍，offset 不被放大。
        val zoomed = SeedStarLayout.project(
            axis,
            yaw = 0f,
            pitch = 0f,
            zoom = 2f,
            widthPx = width,
            heightPx = height,
            offsetX = 10f,
            offsetY = -6f,
            sceneRadiusRatio = ratio,
        )
        assertEquals(200f + 10f + 0.5f * base * 2f, zoomed[0].x, 1e-2f)
        assertEquals(150f - 6f + 0.5f * base * 2f, zoomed[1].y, 1e-2f)
        // 自定义比例不改变深度。
        assertEquals(0f, zoomed[0].z, 1e-4f)
        assertEquals(0f, zoomed[2].z, 1e-4f)
    }

}
