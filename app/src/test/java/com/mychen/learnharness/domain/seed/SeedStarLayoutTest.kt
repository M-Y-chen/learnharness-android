package com.mychen.learnharness.domain.seed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

/**
 * 1.9.4 v2 星图布局：连通分量成簇、固定随机（同种子稳定）、错落不网格、簇内靠近/簇间远离、边界留白。
 */
class SeedStarLayoutTest {

    private fun dist(
        positions: List<Pair<Float, Float>>,
        a: Int,
        b: Int,
    ): Float {
        val (ax, ay) = positions[a]
        val (bx, by) = positions[b]
        return hypot(ax - bx, ay - by)
    }

    @Test
    fun `groupsOf keeps connected components and isolates while ignoring invalid edges`() {
        // 0-1 一对；2-3-4 三点簇；5 孤立；越界与自环边忽略。
        val groups = SeedStarLayout.groupsOf(
            count = 6,
            edges = listOf(0 to 1, 2 to 3, 3 to 4, 5 to 5, 5 to 99, -1 to 2, 2 to 3),
        )
        assertEquals(listOf(listOf(0, 1), listOf(2, 3, 4), listOf(5)), groups)
        assertEquals(emptyList<List<Int>>(), SeedStarLayout.groupsOf(0, listOf(0 to 1)))
    }

    @Test
    fun `layout is deterministic for the same cluster seed`() {
        val groups = listOf(listOf(0, 1), listOf(2), listOf(3, 4), listOf(5))
        val first = SeedStarLayout.layout(6, 380f, 224f, groups, seed = 20261231)
        val second = SeedStarLayout.layout(6, 380f, 224f, groups, seed = 20261231)
        assertEquals(first, second)
        val other = SeedStarLayout.layout(6, 380f, 224f, groups, seed = 20261232)
        assertNotEquals(first, other)
    }

    @Test
    fun `all star centers stay inside the canvas margins`() {
        val seeds = listOf(1, 7, 42, 101, -99)
        val counts = listOf(1, 2, 3, 4, 5, 6, 8)
        val sizes = listOf(379f to 196f, 379f to 224f, 360f to 176f)
        for ((w, h) in sizes) {
            for (seed in seeds) {
                for (count in counts) {
                    // 每个点一个单点簇 + 每两个相邻点组成一对，覆盖多簇与孤立点。
                    val groups = buildList {
                        var i = 0
                        while (i < count) {
                            if (i + 1 < count) add(listOf(i, i + 1)) else add(listOf(i))
                            i += 2
                        }
                    }
                    val positions = SeedStarLayout.layout(count, w, h, groups, seed)
                    assertEquals(count, positions.size)
                    positions.forEachIndexed { index, (x, y) ->
                        assertTrue("seed=$seed count=$count index=$index x=$x", x >= 24f - 0.01f && x <= w - 24f + 0.01f)
                        assertTrue("seed=$seed count=$count index=$index y=$y", y >= 24f - 0.01f && y <= h - 24f + 0.01f)
                    }
                }
            }
        }
    }

    @Test
    fun `related pairs sit together and are each other nearest star`() {
        // 两对 + 两个孤立点：同簇应明显近于其它簇。
        val groups = listOf(listOf(0, 1), listOf(2), listOf(3, 4), listOf(5))
        val positions = SeedStarLayout.layout(6, 379f, 224f, groups, seed = 7)

        assertTrue("关联对 0-1 应靠近（实际 ${dist(positions, 0, 1)}dp）", dist(positions, 0, 1) < 55f)
        assertTrue("关联对 3-4 应靠近（实际 ${dist(positions, 3, 4)}dp）", dist(positions, 3, 4) < 55f)
        assertTrue("0 的最近星应是关联点 1", dist(positions, 0, 1) < dist(positions, 0, 2))
        assertTrue("1 的最近星应是关联点 0", dist(positions, 1, 0) < dist(positions, 1, 5))
        assertTrue("3 的最近星应是关联点 4", dist(positions, 3, 4) < dist(positions, 3, 2))
        assertTrue("4 的最近星应是关联点 3", dist(positions, 4, 3) < dist(positions, 4, 0))
        // 两个孤立点不应被并进某个关联对（它们彼此应比到关联点更近，或至少不贴在关联对 36dp 内）。
        assertTrue("孤立点 2 不应贴在关联对 3-4 上", dist(positions, 2, 3) > 55f)
        assertTrue("孤立点 5 不应贴在关联对 0-1 上", dist(positions, 5, 0) > 55f)
    }

    @Test
    fun `three point cluster keeps all members close and inside bounds`() {
        val positions = SeedStarLayout.layout(3, 379f, 196f, listOf(listOf(0, 1, 2)), seed = 11)
        for (a in 0..2) {
            for (b in a + 1..2) {
                val d = dist(positions, a, b)
                assertTrue("三点簇内 $a-$b 距离 $d 应 <= 55dp", d <= 55f)
            }
        }
        positions.forEach { (x, y) ->
            assertTrue(x in 24f..355f)
            assertTrue(y in 24f..172f)
        }
    }

    @Test
    fun `layout is scattered instead of row or column grid alignment`() {
        // 三对 + 两个孤立点：多簇位置应错落（坐标不整齐对齐，不是 2 行 / 3 列网格）。
        val groups = listOf(listOf(0, 1), listOf(2, 3), listOf(4, 5), listOf(6), listOf(7))
        val positions = SeedStarLayout.layout(8, 379f, 224f, groups, seed = 42)
        val distinctX = positions.map { (it.first * 10).toInt() }.distinct().size
        val distinctY = positions.map { (it.second * 10).toInt() }.distinct().size
        assertTrue("星点 x 不应整齐排成少数列（实际 $distinctX 个不同 x）", distinctX >= 5)
        assertTrue("星点 y 不应整齐排成少数行（实际 $distinctY 个不同 y）", distinctY >= 4)

        // 固定随机：再次计算坐标完全一致。
        assertEquals(positions, SeedStarLayout.layout(8, 379f, 224f, groups, seed = 42))
    }

    @Test
    fun `missing or messy groups still place every star exactly once`() {
        val positions = SeedStarLayout.layout(
            count = 5,
            widthDp = 360f,
            heightDp = 200f,
            groups = listOf(listOf(0, 1), listOf(0, 2), listOf(9, 3), listOf(4)),
            seed = 5,
        )
        assertEquals(5, positions.size)
        positions.forEach { (x, y) ->
            assertTrue(x in 24f..336f)
            assertTrue(y in 24f..176f)
        }
        // 越界/重复下标被忽略，0 与 1 仍成对、4 仍被放置。
        assertTrue(dist(positions, 0, 1) < dist(positions, 0, 3))
    }
}
