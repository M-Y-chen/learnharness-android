package com.mychen.learnharness.domain.seed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * 1.9.5 云图改版：统一固定视角 2.5D 星图布局与相机/标签纯逻辑。
 *
 * 锁定：空输入、单区近原点、多区椭圆环、确定性与输入顺序无关、下标/位置对齐、
 * 缺失/乱序分组与零/负节点数、组内更近、区域间距离明显大于区内、学科最小间距、
 * 非种子区域并入且局部尺度 0.82×、n>9 的 sqrt(9/n) 缩放、大量区域/大区域、
 * 标签三层在代表 zoom 与过渡带的交叉淡化、双指缩放锚点/平移/限幅（固定 2.5D 视角，不旋转）。
 */
class UnifiedStarLayoutTest {

    private val origin = SeedStarLayout.Star3D(0f, 0f, 0f)

    // ---------------------------------------------------------------------
    // 测试数据与辅助
    // ---------------------------------------------------------------------

    private fun dist3(a: SeedStarLayout.Star3D, b: SeedStarLayout.Star3D): Float = sqrt(
        (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z),
    )

    private fun dist3(positions: List<SeedStarLayout.Star3D>, a: Int, b: Int): Float =
        dist3(positions[a], positions[b])

    /** 每 3 组依次为「一对 / 三点 / 孤立点」的混合分组（覆盖成对、三角与孤立点）。 */
    private fun mixedGroups(count: Int): List<List<Int>> {
        val groups = ArrayList<List<Int>>()
        var i = 0
        var step = 0
        while (i < count) {
            when (step % 3) {
                0 -> if (i + 1 < count) {
                    groups += listOf(i, i + 1)
                    i += 2
                } else {
                    groups += listOf(i)
                    i += 1
                }
                1 -> if (i + 2 < count) {
                    groups += listOf(i, i + 1, i + 2)
                    i += 3
                } else {
                    groups += listOf(i)
                    i += 1
                }
                else -> {
                    groups += listOf(i)
                    i += 1
                }
            }
            step++
        }
        return groups
    }

    private fun region(
        id: String,
        nodeCount: Int,
        seedRegion: Boolean = true,
        groups: List<List<Int>> = mixedGroups(nodeCount),
    ): UnifiedStarLayout.Region = UnifiedStarLayout.Region(
        id = id,
        nodeCount = nodeCount,
        groups = groups,
        seedRegion = seedRegion,
    )

    /** 8 个种子学科：节点数 6/8/10/5/7/9/4/6，包含成对、三角与孤立点。 */
    private fun subjectRegions(): List<UnifiedStarLayout.Region> =
        listOf(6, 8, 10, 5, 7, 9, 4, 6).mapIndexed { index, count -> region("subject-$index", count) }

    /** 8 个学科 + 1 个非种子区域「我的星团」。 */
    private fun realisticRegions(): List<UnifiedStarLayout.Region> =
        subjectRegions() + region("mine", 5, seedRegion = false)

    private fun assertAllFinite(positions: List<SeedStarLayout.Star3D>, label: String) {
        positions.forEachIndexed { index, p ->
            assertTrue("$label[$index].x 应为有限值（实际 ${p.x}）", p.x.isFinite())
            assertTrue("$label[$index].y 应为有限值（实际 ${p.y}）", p.y.isFinite())
            assertTrue("$label[$index].z 应为有限值（实际 ${p.z}）", p.z.isFinite())
        }
    }

    private fun positionsById(placement: UnifiedStarLayout.Placement): Map<String, List<SeedStarLayout.Star3D>> =
        placement.regionOrder.distinct().associateWith { id ->
            placement.regionNodeIndices.getValue(id).map { placement.positions[it] }
        }

    private fun minCenterDistance(placement: UnifiedStarLayout.Placement): Float {
        val centers = placement.regionCenters.values.toList()
        var min = Float.MAX_VALUE
        for (i in centers.indices) {
            for (j in i + 1 until centers.size) {
                val d = dist3(centers[i], centers[j])
                if (d < min) min = d
            }
        }
        return min
    }

    private fun regionRadius(placement: UnifiedStarLayout.Placement, id: String): Float {
        val center = placement.regionCenters.getValue(id)
        return placement.regionNodeIndices.getValue(id).maxOfOrNull { dist3(placement.positions[it], center) } ?: 0f
    }

    private fun maxIntraPairDistance(placement: UnifiedStarLayout.Placement, id: String): Float {
        val indices = placement.regionNodeIndices.getValue(id)
        var max = 0f
        for (a in indices.indices) {
            for (b in a + 1 until indices.size) {
                val d = dist3(placement.positions, indices[a], indices[b])
                if (d > max) max = d
            }
        }
        return max
    }

    // ---------------------------------------------------------------------
    // layout：空输入 / 单区 / 多区
    // ---------------------------------------------------------------------

    @Test
    fun `layout returns an empty placement for empty input`() {
        val placement = UnifiedStarLayout.layout(emptyList())
        assertTrue(placement.positions.isEmpty())
        assertTrue(placement.regionCenters.isEmpty())
        assertTrue(placement.regionNodeIndices.isEmpty())
        assertTrue(placement.regionOrder.isEmpty())
        // 与空 Placement 完全相等（UI 可直接按空场景渲染）。
        assertEquals(
            UnifiedStarLayout.Placement(emptyList(), emptyMap(), emptyMap(), emptyList()),
            placement,
        )
    }

    @Test
    fun `single region sits near the origin and places every node`() {
        // n=1：锚点精确在原点附近（实现为原点），单区时整张星图居中。
        assertEquals(0.98f, UnifiedStarLayout.REGION_RING_RX, 0f)
        assertEquals(1.34f, UnifiedStarLayout.REGION_RING_RY, 0f)
        assertEquals(0.18f, UnifiedStarLayout.REGION_Z_JITTER, 0f)
        assertEquals(0.25f, UnifiedStarLayout.REGION_LOCAL_SCALE, 0f)
        assertEquals(0.82f, UnifiedStarLayout.NON_SEED_REGION_SCALE, 0f)
        assertEquals(9, UnifiedStarLayout.REGION_COMFORT_COUNT)

        for (seedRegion in listOf(true, false)) {
            for (count in listOf(1, 6, 20)) {
                val label = "seedRegion=$seedRegion count=$count"
                val placement = UnifiedStarLayout.layout(listOf(region("only", count, seedRegion)))
                val center = placement.regionCenters.getValue("only")
                assertTrue("$label 单区中心应靠近原点（实际 $center）", dist3(center, origin) <= 1e-4f)
                assertEquals("$label regionOrder", listOf("only"), placement.regionOrder)
                assertEquals("$label 节点数", count, placement.positions.size)
                assertEquals("$label 下标", (0 until count).toList(), placement.regionNodeIndices.getValue("only"))
                assertAllFinite(placement.positions, label)
                val radius = regionRadius(placement, "only")
                assertTrue("$label 单区节点应围绕原点、受局部尺度约束（实际半径 $radius）", radius <= 0.35f)
            }
        }

        // 单节点区域：节点位置贴近原点，不会跑到环上。
        val singleNode = UnifiedStarLayout.layout(listOf(region("only-one-node", 1, seedRegion = true)))
        val node = singleNode.positions.single()
        assertTrue("单节点应贴近原点（实际 $node）", dist3(node, origin) <= 0.15f)
        assertEquals(1, singleNode.regionNodeIndices.getValue("only-one-node").size)
    }

    @Test
    fun `multiple regions sit on the ellipse ring with distinct centers`() {
        val regions = listOf(
            region("subject-0", 4),
            region("subject-1", 6),
            region("subject-2", 5),
            region("subject-3", 7),
            region("mine", 3, seedRegion = false),
        )
        val placement = UnifiedStarLayout.layout(regions)

        assertEquals("regionOrder 按输入顺序", regions.map { it.id }, placement.regionOrder)
        assertEquals("regionCenters 键按 id 排序（稳定迭代顺序）", regions.map { it.id }.sorted(), placement.regionCenters.keys.toList())
        assertEquals("regionNodeIndices 键按 id 排序", regions.map { it.id }.sorted(), placement.regionNodeIndices.keys.toList())
        assertEquals(5, placement.regionCenters.size)
        assertEquals(regions.sumOf { it.nodeCount }, placement.positions.size)

        for ((id, center) in placement.regionCenters) {
            val nx = center.x / UnifiedStarLayout.REGION_RING_RX
            val ny = center.y / UnifiedStarLayout.REGION_RING_RY
            assertEquals("$id 应位于 rx×ry 椭圆环上（$center）", 1f, nx * nx + ny * ny, 5e-3f)
            assertTrue(
                "$id 的 z 抖动应在 ±0.18 内（实际 ${center.z}）",
                abs(center.z) <= UnifiedStarLayout.REGION_Z_JITTER + 1e-4f,
            )
        }

        val centers = placement.regionCenters.values.toList()
        for (i in centers.indices) {
            for (j in i + 1 until centers.size) {
                assertTrue("区域 $i 与 $j 的锚点不应重合", dist3(centers[i], centers[j]) > 0.5f)
            }
        }
        val minCenter = minCenterDistance(placement)
        assertTrue("5 个区域应明显分散（最小中心距 $minCenter）", minCenter >= 1.2f)
    }

    // ---------------------------------------------------------------------
    // layout：确定性 / 输入顺序无关 / 对齐
    // ---------------------------------------------------------------------

    @Test
    fun `layout is deterministic and independent of input region order`() {
        val regions = realisticRegions()
        val first = UnifiedStarLayout.layout(regions)
        assertEquals("同一输入每次布局应完全一致", first, UnifiedStarLayout.layout(regions))

        // 倒序输入：区域锚点与各 id 的节点位置完全相同，positions 仅按输入顺序重排。
        val reversedRegions = regions.reversed()
        val reversed = UnifiedStarLayout.layout(reversedRegions)
        assertEquals("倒序后 regionCenters 应完全相同", first.regionCenters, reversed.regionCenters)
        assertEquals("倒序后每个区域的节点位置应一一对应", positionsById(first), positionsById(reversed))
        assertEquals("倒序后 regionOrder 跟随输入", reversedRegions.map { it.id }, reversed.regionOrder)
        assertNotEquals("positions 必须按输入顺序重排", first.positions, reversed.positions)
        val mineCount = 5
        assertEquals("倒序后 mine（原最后）应排在最前", (0 until mineCount).toList(), reversed.regionNodeIndices.getValue("mine"))
        assertEquals("倒序后前 5 个位置应是原布局末尾的 mine", first.positions.drop(first.positions.size - mineCount), reversed.positions.take(mineCount))

        // 第三种固定交错顺序：锚点/各 id 位置仍一致，下标块按该输入顺序拼接。
        val interleaved = listOf(
            regions[3], regions[8], regions[0], regions[5], regions[1],
            regions[7], regions[2], regions[6], regions[4],
        )
        val shuffled = UnifiedStarLayout.layout(interleaved)
        assertEquals("交错顺序下 regionCenters 应完全相同", first.regionCenters, shuffled.regionCenters)
        assertEquals("交错顺序下每个区域的节点位置应一一对应", positionsById(first), positionsById(shuffled))
        assertEquals(interleaved.map { it.id }, shuffled.regionOrder)
        var offset = 0
        for (r in interleaved) {
            val expected = (offset until offset + r.nodeCount).toList()
            assertEquals("${r.id} 的下标块应按输入顺序拼接", expected, shuffled.regionNodeIndices.getValue(r.id))
            offset += r.nodeCount
        }
        assertEquals("所有区域的节点总数应等于 positions 大小", offset, shuffled.positions.size)
    }

    @Test
    fun `region indices and positions stay aligned with input order`() {
        val regions = listOf(
            region("subject-0", 6),
            region("mine", 5, seedRegion = false),
            region("subject-1", 8),
        )
        val placement = UnifiedStarLayout.layout(regions)

        assertEquals(19, placement.positions.size)
        assertEquals(listOf("subject-0", "mine", "subject-1"), placement.regionOrder)
        assertEquals(listOf("mine", "subject-0", "subject-1"), placement.regionCenters.keys.toList())
        assertEquals((0..5).toList(), placement.regionNodeIndices.getValue("subject-0"))
        assertEquals((6..10).toList(), placement.regionNodeIndices.getValue("mine"))
        assertEquals((11..18).toList(), placement.regionNodeIndices.getValue("subject-1"))

        // 每个节点恰好出现一次（不重不漏）。
        val flat = placement.regionNodeIndices.values.flatten()
        assertEquals("下标总数应等于节点数", placement.positions.size, flat.size)
        assertEquals("下标不应重复", flat.size, flat.distinct().size)
        assertEquals("下标应覆盖 0 until positions.size", (0 until placement.positions.size).toList(), flat.sorted())

        // 按 regionOrder 展开下标 == 0 until positions.size（positions 按输入 regions 展开）。
        assertEquals(
            (0 until placement.positions.size).toList(),
            placement.regionOrder.flatMap { placement.regionNodeIndices.getValue(it) },
        )

        // 每个区域的节点确实围绕自己的中心，而不是别的区域。
        for ((id, indices) in placement.regionNodeIndices) {
            val center = placement.regionCenters.getValue(id)
            for (index in indices) {
                assertTrue("$id 的节点 $index 应靠近自己的中心", dist3(placement.positions[index], center) <= 0.35f)
            }
        }
        assertAllFinite(placement.positions, "alignment")
    }

    // ---------------------------------------------------------------------
    // layout：脏数据 / 大区域
    // ---------------------------------------------------------------------

    @Test
    fun `missing or messy groups still place every node exactly once`() {
        val regions = listOf(
            region("zero", 0, groups = listOf(listOf(0, 1))),
            region("negative", -3, groups = listOf(listOf(0))),
            region("messy", 5, groups = listOf(listOf(0, 1), listOf(0, 2), listOf(9, 3), listOf(4))),
            region("no-groups", 4, groups = emptyList()),
            region("single", 1, groups = emptyList()),
            region("reordered-groups", 3, seedRegion = false, groups = listOf(listOf(2), listOf(0, 1))),
        )
        val placement = UnifiedStarLayout.layout(regions)

        assertEquals(regions.map { it.id }, placement.regionOrder)
        assertEquals("零/负节点数区域不产生节点", 5 + 4 + 1 + 3, placement.positions.size)
        assertEquals(regions.map { it.id }.sorted(), placement.regionCenters.keys.toList())
        assertEquals(emptyList<Int>(), placement.regionNodeIndices.getValue("zero"))
        assertEquals(emptyList<Int>(), placement.regionNodeIndices.getValue("negative"))
        assertEquals((0..4).toList(), placement.regionNodeIndices.getValue("messy"))
        assertEquals((5..8).toList(), placement.regionNodeIndices.getValue("no-groups"))
        assertEquals(listOf(9), placement.regionNodeIndices.getValue("single"))
        assertEquals((10..12).toList(), placement.regionNodeIndices.getValue("reordered-groups"))

        val flat = placement.regionNodeIndices.values.flatten()
        assertEquals(placement.positions.size, flat.size)
        assertEquals(placement.positions.size, flat.distinct().size)
        assertEquals((0 until placement.positions.size).toList(), flat.sorted())
        assertAllFinite(placement.positions, "messy")

        // 零/负节点数区域仍有锚点并参与椭圆环（不是被吞掉或堆在原点）。
        for (id in listOf("zero", "negative", "no-groups", "single", "messy", "reordered-groups")) {
            val center = placement.regionCenters.getValue(id)
            val nx = center.x / UnifiedStarLayout.REGION_RING_RX
            val ny = center.y / UnifiedStarLayout.REGION_RING_RY
            assertEquals("$id 应位于椭圆环上", 1f, nx * nx + ny * ny, 5e-3f)
        }

        // 越界/重复下标被忽略：messy 的 0-1 仍成对，且比 0 到同区其他点更近。
        val messy = placement.regionNodeIndices.getValue("messy")
        val d01 = dist3(placement.positions, messy[0], messy[1])
        assertTrue("messy 的 0-1 应成对靠近（实际 $d01）", d01 < 0.2f)
        assertTrue("0-1 应比 0-2 近（0-2=${dist3(placement.positions, messy[0], messy[2])}）", d01 < dist3(placement.positions, messy[0], messy[2]))
        assertTrue("0-1 应比 0-3 近（0-3=${dist3(placement.positions, messy[0], messy[3])}）", d01 < dist3(placement.positions, messy[0], messy[3]))
        assertTrue("0-1 应比 0-4 近（0-4=${dist3(placement.positions, messy[0], messy[4])}）", d01 < dist3(placement.positions, messy[0], messy[4]))

        // 分组顺序乱序（先单点组再成对组）不影响成对关系。
        val shuffledGroupIndices = placement.regionNodeIndices.getValue("reordered-groups")
        val pair = dist3(placement.positions, shuffledGroupIndices[0], shuffledGroupIndices[1])
        assertTrue("reordered-groups 的 0-1 应成对靠近（实际 $pair）", pair < 0.2f)
        assertTrue(
            "0-1 应比 0-2 近（0-2=${dist3(placement.positions, shuffledGroupIndices[0], shuffledGroupIndices[2])}）",
            pair < dist3(placement.positions, shuffledGroupIndices[0], shuffledGroupIndices[2]),
        )
    }

    @Test
    fun `many regions and large regions stay finite aligned and separated`() {
        // 12 个区域（9 个种子 + 3 个非种子），每区 12..45 个节点：大量区域 + 中等大区域。
        val many = (0 until 12).map { index ->
            region("cluster-$index", 12 + index * 3, seedRegion = index % 3 != 0)
        }
        val placement = UnifiedStarLayout.layout(many)
        assertEquals(many.sumOf { it.nodeCount }, placement.positions.size)
        assertAllFinite(placement.positions, "many")
        val flat = placement.regionNodeIndices.values.flatten()
        assertEquals(placement.positions.size, flat.size)
        assertEquals((0 until placement.positions.size).toList(), flat.sorted())

        val ids = placement.regionCenters.keys.toList()
        var minCenter = Float.MAX_VALUE
        for (i in ids.indices) {
            for (j in i + 1 until ids.size) {
                val d = dist3(placement.regionCenters.getValue(ids[i]), placement.regionCenters.getValue(ids[j]))
                if (d < minCenter) minCenter = d
            }
        }
        val maxRadius = ids.maxOf { regionRadius(placement, it) }
        val maxPair = ids.maxOf { maxIntraPairDistance(placement, it) }
        var minCross = Float.MAX_VALUE
        for (i in ids.indices) {
            for (j in i + 1 until ids.size) {
                for (a in placement.regionNodeIndices.getValue(ids[i])) {
                    for (b in placement.regionNodeIndices.getValue(ids[j])) {
                        val d = dist3(placement.positions, a, b)
                        if (d < minCross) minCross = d
                    }
                }
            }
        }
        assertTrue("12 个区域的最小中心距应 ≥ 0.55（实际 $minCenter）", minCenter >= 0.55f)
        assertTrue("n>9 时中心距仍应大于两倍区内半径（中心距 $minCenter，半径 $maxRadius）", minCenter > 2f * maxRadius)
        assertTrue("中心距应大于区内最大点距（中心距 $minCenter，点距 $maxPair）", minCenter > maxPair)
        assertTrue("区域间最近节点距离应为正且不小于 0.20（实际 $minCross）", minCross >= 0.20f)
        assertTrue("局部尺度应受约束（实际最大半径 $maxRadius）", maxRadius <= 0.30f)

        // n>9 按 sqrt(9 / n) 缩小局部尺度：同一区域 n=9 时与单区同半径，n=20 时为单区的 sqrt(9/20)。
        val lone = UnifiedStarLayout.layout(listOf(region("cluster-0", 8)))
        val loneRadius = regionRadius(lone, "cluster-0")
        val nine = UnifiedStarLayout.layout((0 until 9).map { region("cluster-$it", 8) })
        assertEquals("n=9 不缩小局部尺度", loneRadius, regionRadius(nine, "cluster-0"), 1e-5f)
        val twenty = UnifiedStarLayout.layout((0 until 20).map { region("cluster-$it", 8) })
        assertEquals(
            "n=20 应按 sqrt(9/20) 缩小局部尺度",
            loneRadius * sqrt(9f / 20f),
            regionRadius(twenty, "cluster-0"),
            1e-4f,
        )
        assertEquals(20 * 8, twenty.positions.size)
        assertAllFinite(twenty.positions, "twenty")
        val minCenter20 = minCenterDistance(twenty)
        assertTrue("20 个区域仍有正的最小中心距（实际 $minCenter20）", minCenter20 >= 0.34f)
        assertEquals(twenty.regionCenters.keys.sorted(), twenty.regionCenters.keys.toList())

        // 128 个节点的大区域：每个节点恰好一次、有限、半径受局部尺度约束。
        val hugeCount = 128
        val hugeGroups = SeedStarLayout.groupsOf(
            count = hugeCount,
            edges = (0 until hugeCount - 1 step 2).map { it to it + 1 },
        )
        val hugeSet = listOf(region("huge", hugeCount, groups = hugeGroups)) + subjectRegions().take(4)
        val huge = UnifiedStarLayout.layout(hugeSet)
        assertEquals(hugeCount + subjectRegions().take(4).sumOf { it.nodeCount }, huge.positions.size)
        assertEquals((0 until hugeCount).toList(), huge.regionNodeIndices.getValue("huge"))
        assertAllFinite(huge.positions, "huge")
        val hugeRadius = regionRadius(huge, "huge")
        assertTrue("128 节点大区域半径应受约束（实际 $hugeRadius）", hugeRadius <= 0.35f)

        // 单独一个 128 节点区域仍靠近原点，且重复布局稳定。
        val hugeAlone = UnifiedStarLayout.layout(listOf(region("huge", hugeCount, groups = hugeGroups)))
        assertEquals(hugeCount, hugeAlone.positions.size)
        assertEquals(hugeAlone, UnifiedStarLayout.layout(listOf(region("huge", hugeCount, groups = hugeGroups))))
        assertTrue("单区大区域中心应靠近原点", dist3(hugeAlone.regionCenters.getValue("huge"), origin) <= 1e-4f)
    }

    // ---------------------------------------------------------------------
    // layout：组内更近 / 区域分离 / 学科分布 / 非种子区域
    // ---------------------------------------------------------------------

    @Test
    fun `same group nodes stay closer than nodes in other groups`() {
        val regions = realisticRegions()
        val placement = UnifiedStarLayout.layout(regions)
        var checkedGroups = 0
        var checkedMembers = 0
        for (region in regions) {
            val indices = placement.regionNodeIndices.getValue(region.id)
            assertEquals(region.nodeCount, indices.size)
            for (group in region.groups) {
                if (group.size < 2) continue
                checkedGroups++
                // 同组任意两点都应紧凑（受 0.25 局部尺度约束）。
                for (a in group.indices) {
                    for (b in a + 1 until group.size) {
                        val d = dist3(placement.positions, indices[group[a]], indices[group[b]])
                        assertTrue("区域 ${region.id} 的组 $group 应紧凑（$a-$b=$d）", d <= 0.30f)
                    }
                }
                // 对每个成员：同组最远点 < 同区组外最近点（组内明显更近）。
                for (local in group) {
                    checkedMembers++
                    val global = indices[local]
                    val farthestSame = group.filter { it != local }.maxOf { dist3(placement.positions, global, indices[it]) }
                    val nearestOther = indices.indices
                        .filter { it !in group }
                        .minOfOrNull { dist3(placement.positions, global, indices[it]) }
                    if (nearestOther != null) {
                        assertTrue(
                            "区域 ${region.id} 组 $group 成员 $local：同组最远 $farthestSame 应小于组外最近 $nearestOther",
                            farthestSame < nearestOther,
                        )
                    }
                }
            }
        }
        assertTrue("应实际检查到多组多成员（组数 $checkedGroups，成员 $checkedMembers）", checkedGroups >= 8 && checkedMembers >= 16)
    }

    @Test
    fun `region separation dominates intra region distances`() {
        val regions = realisticRegions()
        val placement = UnifiedStarLayout.layout(regions)
        val ids = placement.regionCenters.keys.toList()
        val minCenter = minCenterDistance(placement)
        val maxRadius = ids.maxOf { regionRadius(placement, it) }
        val maxPair = ids.maxOf { maxIntraPairDistance(placement, it) }
        var minCross = Float.MAX_VALUE
        for (i in ids.indices) {
            for (j in i + 1 until ids.size) {
                for (a in placement.regionNodeIndices.getValue(ids[i])) {
                    for (b in placement.regionNodeIndices.getValue(ids[j])) {
                        val d = dist3(placement.positions, a, b)
                        if (d < minCross) minCross = d
                    }
                }
            }
        }

        assertTrue("最小区域中心距 $minCenter 应大于区内最大半径 $maxRadius 的两倍", minCenter > 2f * maxRadius)
        assertTrue("最小区域中心距 $minCenter 应大于区内最大点距 $maxPair", minCenter > maxPair)
        assertTrue("区域间最近节点距离 $minCross 应 ≥ 0.30", minCross >= 0.30f)
        assertTrue("区内最大半径应受局部尺度约束（实际 $maxRadius）", maxRadius <= 0.32f)
        assertTrue("最小区域中心距应 ≥ 0.75（实际 $minCenter）", minCenter >= 0.75f)

        // 每个节点离自己的区域中心比离任何其它区域中心更近。
        for (id in ids) {
            val own = placement.regionCenters.getValue(id)
            for (index in placement.regionNodeIndices.getValue(id)) {
                for (other in ids) {
                    if (other == id) continue
                    val otherCenter = placement.regionCenters.getValue(other)
                    assertTrue(
                        "节点 $index 应更贴近所属区域 $id 的中心（${dist3(placement.positions[index], own)} vs ${dist3(placement.positions[index], otherCenter)}）",
                        dist3(placement.positions[index], own) < dist3(placement.positions[index], otherCenter),
                    )
                }
            }
        }
    }

    @Test
    fun `different subjects are spread around the ring with minimum separation`() {
        val subjects = subjectRegions()
        val placement = UnifiedStarLayout.layout(subjects)
        assertEquals(8, placement.regionCenters.size)
        val minCenter = minCenterDistance(placement)
        assertTrue("8 个学科的最小中心距应 ≥ 0.80（实际 $minCenter）", minCenter >= 0.80f)

        val centers = placement.regionCenters.values.toList()
        val xSpan = centers.maxOf { it.x } - centers.minOf { it.x }
        val ySpan = centers.maxOf { it.y } - centers.minOf { it.y }
        assertTrue("学科应在 x 方向铺开（实际跨度 $xSpan）", xSpan > 1.5f)
        assertTrue("学科应在 y 方向铺开（实际跨度 $ySpan）", ySpan > 1.8f)
        assertTrue("学科锚点应有深度差异（z ∈ ±0.18）", centers.any { abs(it.z) > 0.01f } && centers.all { abs(it.z) <= 0.18f + 1e-4f })
        // 任意两个学科中心都不重合。
        for (i in centers.indices) {
            for (j in i + 1 until centers.size) {
                assertTrue("学科 $i 与 $j 的锚点不应重合", dist3(centers[i], centers[j]) > 0.5f)
            }
        }

        // 学科更少时更疏：5 个学科最小中心距 ≥ 1.20。
        val five = UnifiedStarLayout.layout(subjects.take(5))
        val minCenter5 = minCenterDistance(five)
        assertTrue("5 个学科的最小中心距应 ≥ 1.20（实际 $minCenter5）", minCenter5 >= 1.20f)
        assertTrue("5 个学科时最小中心距应大于 8 个学科时（$minCenter5 vs $minCenter）", minCenter5 > minCenter)
    }

    @Test
    fun `non seed regions join the map with a smaller local scale`() {
        // "Aa" 与 "BB" 的 String.hashCode 相同（2112）：局部布局随机种子相同、局部坐标完全一致，
        // 因此可直接比较局部尺度（种子区域 0.25 vs 非种子区域 0.25 × 0.82）。
        assertEquals("测试前提：Aa 与 BB 的 hashCode 相同", "Aa".hashCode(), "BB".hashCode())
        val seed = region("Aa", 8, seedRegion = true)
        val mine = region("BB", 8, seedRegion = false)
        val placement = UnifiedStarLayout.layout(
            listOf(seed, mine, region("subject-0", 6), region("subject-1", 6)),
        )

        assertEquals("非种子区域也必须并入 positions", 8 + 8 + 6 + 6, placement.positions.size)
        assertEquals(4, placement.regionCenters.size)
        assertTrue(placement.regionCenters.containsKey("Aa"))
        assertTrue(placement.regionCenters.containsKey("BB"))
        assertEquals((0..7).toList(), placement.regionNodeIndices.getValue("Aa"))
        assertEquals((8..15).toList(), placement.regionNodeIndices.getValue("BB"))
        assertAllFinite(placement.positions, "non-seed")

        val seedCenter = placement.regionCenters.getValue("Aa")
        val mineCenter = placement.regionCenters.getValue("BB")
        val centerGap = dist3(seedCenter, mineCenter)
        assertTrue("种子与非种子区域应有不同锚点且相距较远（实际 $centerGap）", centerGap > 1f)
        for ((label, center) in listOf("Aa" to seedCenter, "BB" to mineCenter)) {
            val nx = center.x / UnifiedStarLayout.REGION_RING_RX
            val ny = center.y / UnifiedStarLayout.REGION_RING_RY
            assertEquals("$label 应位于椭圆环上", 1f, nx * nx + ny * ny, 5e-3f)
        }

        val seedRadius = regionRadius(placement, "Aa")
        val mineRadius = regionRadius(placement, "BB")
        assertTrue("非种子区域仍应有节点（半径 $mineRadius）", mineRadius > 0.05f)
        assertEquals("非种子区域局部尺度应约为种子区域的 0.82 倍", 0.82f, mineRadius / seedRadius, 1e-3f)

        // 非种子区域内部同样保持组内更近（局部布局与种子区域同构，仅整体缩小 0.82 倍）。
        val bb = placement.regionNodeIndices.getValue("BB")
        val bbGroups = mine.groups
        for (group in bbGroups) {
            if (group.size < 2) continue
            for (local in group) {
                val farthestSame = group.filter { it != local }.maxOf { dist3(placement.positions, bb[local], bb[it]) }
                val nearestOther = bb.indices.filter { it !in group }.minOfOrNull { dist3(placement.positions, bb[local], bb[it]) }
                if (nearestOther != null) {
                    assertTrue("非种子区域组 $group 成员 $local 应组内更近（$farthestSame vs $nearestOther）", farthestSame < nearestOther)
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // 标签三层
    // ---------------------------------------------------------------------

    @Test
    fun `label alphas show one layer at representative zoom levels`() {
        // 相机/标签常量契约（UI 按这些数值调用）。
        assertEquals(0.42f, UnifiedStarLayout.DEFAULT_YAW_RAD, 0f)
        assertEquals(-0.26f, UnifiedStarLayout.DEFAULT_PITCH_RAD, 0f)
        assertEquals(0.70f, UnifiedStarLayout.ZOOM_MIN, 0f)
        assertEquals(6.0f, UnifiedStarLayout.ZOOM_MAX, 0f)
        assertEquals(0.32f, UnifiedStarLayout.SCENE_RADIUS_RATIO, 0f)
        assertEquals(1.22f, UnifiedStarLayout.SUBJECT_LABEL_IN_START, 0f)
        assertEquals(1.38f, UnifiedStarLayout.SUBJECT_LABEL_IN_END, 0f)
        assertEquals(1.82f, UnifiedStarLayout.SUBJECT_LABEL_OUT_START, 0f)
        assertEquals(1.98f, UnifiedStarLayout.SUBJECT_LABEL_OUT_END, 0f)
        assertEquals(1.82f, UnifiedStarLayout.CONSTELLATION_LABEL_IN_START, 0f)
        assertEquals(1.98f, UnifiedStarLayout.CONSTELLATION_LABEL_IN_END, 0f)
        assertEquals(2.95f, UnifiedStarLayout.CONSTELLATION_LABEL_OUT_START, 0f)
        assertEquals(3.12f, UnifiedStarLayout.CONSTELLATION_LABEL_OUT_END, 0f)
        assertEquals(2.95f, UnifiedStarLayout.NODE_LABEL_IN_START, 0f)
        assertEquals(3.12f, UnifiedStarLayout.NODE_LABEL_IN_END, 0f)

        // zoom = 1.0：全图不显示文字。
        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(1f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(1f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.nodeLabelAlpha(1f), 1e-6f)

        // 1.5：只看学科名。
        assertEquals(1f, UnifiedStarLayout.subjectLabelAlpha(1.5f), 1e-5f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(1.5f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.nodeLabelAlpha(1.5f), 1e-6f)

        // 2.4：只看星座名。
        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(2.4f), 1e-6f)
        assertEquals(1f, UnifiedStarLayout.constellationLabelAlpha(2.4f), 1e-5f)
        assertEquals(0f, UnifiedStarLayout.nodeLabelAlpha(2.4f), 1e-6f)

        // 4.0：只看知识点名。
        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(4f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(4f), 1e-6f)
        assertEquals(1f, UnifiedStarLayout.nodeLabelAlpha(4f), 1e-5f)

        // 缩到最小/放到最大时也只保留一层；边界点精确为 0 或 1。
        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(0.7f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(0.7f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.nodeLabelAlpha(0.7f), 1e-6f)
        assertEquals(1f, UnifiedStarLayout.nodeLabelAlpha(6f), 1e-5f)
        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(6f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(6f), 1e-6f)

        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(1.22f), 1e-6f)
        assertEquals(1f, UnifiedStarLayout.subjectLabelAlpha(1.38f), 1e-5f)
        assertEquals(1f, UnifiedStarLayout.subjectLabelAlpha(1.82f), 1e-5f)
        assertEquals(0f, UnifiedStarLayout.subjectLabelAlpha(1.98f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(1.82f), 1e-6f)
        assertEquals(1f, UnifiedStarLayout.constellationLabelAlpha(1.98f), 1e-5f)
        assertEquals(1f, UnifiedStarLayout.constellationLabelAlpha(2.95f), 1e-5f)
        assertEquals(0f, UnifiedStarLayout.constellationLabelAlpha(3.12f), 1e-6f)
        assertEquals(0f, UnifiedStarLayout.nodeLabelAlpha(2.95f), 1e-6f)
        assertEquals(1f, UnifiedStarLayout.nodeLabelAlpha(3.12f), 1e-5f)
    }

    @Test
    fun `label layers cross fade through the transition bands`() {
        // smoothstep 中点 = 0.5：学科淡入 1.30、学科/星座交叉 1.90、星座淡出/知识点淡入 3.035。
        assertEquals(0.5f, UnifiedStarLayout.subjectLabelAlpha(1.30f), 1e-3f)
        assertEquals(0.5f, UnifiedStarLayout.subjectLabelAlpha(1.90f), 1e-3f)
        assertEquals(0.5f, UnifiedStarLayout.constellationLabelAlpha(1.90f), 1e-3f)
        assertEquals(0.5f, UnifiedStarLayout.constellationLabelAlpha(3.035f), 1e-3f)
        assertEquals(0.5f, UnifiedStarLayout.nodeLabelAlpha(3.035f), 1e-3f)

        // 相邻两层在过渡带交叉淡化：一个淡出、一个淡入，和为 1。
        for (i in 0..16) {
            val zoom = 1.82f + i * 0.01f
            assertEquals(
                "zoom=$zoom 学科/星座交叉淡化之和应为 1",
                1f,
                UnifiedStarLayout.subjectLabelAlpha(zoom) + UnifiedStarLayout.constellationLabelAlpha(zoom),
                1e-4f,
            )
        }
        for (i in 0..17) {
            val zoom = 2.95f + i * 0.01f
            assertEquals(
                "zoom=$zoom 星座/知识点交叉淡化之和应为 1",
                1f,
                UnifiedStarLayout.constellationLabelAlpha(zoom) + UnifiedStarLayout.nodeLabelAlpha(zoom),
                1e-4f,
            )
        }

        // 淡入单调升、淡出单调降（smoothstep 的平滑性）。
        var previous = 0f
        for (i in 0..16) {
            val alpha = UnifiedStarLayout.subjectLabelAlpha(1.22f + i * 0.01f)
            assertTrue("学科淡入应单调不减", alpha >= previous)
            previous = alpha
        }
        previous = 1f
        for (i in 0..16) {
            val alpha = UnifiedStarLayout.subjectLabelAlpha(1.82f + i * 0.01f)
            assertTrue("学科淡出应单调不增", alpha <= previous)
            previous = alpha
        }

        // 扫描整个可缩放区间：值在 [0,1]、三层之和不超过 1、同一时刻至多一层接近 1。
        for (i in 0..265) {
            val zoom = UnifiedStarLayout.ZOOM_MIN + i * 0.02f
            val subject = UnifiedStarLayout.subjectLabelAlpha(zoom)
            val constellation = UnifiedStarLayout.constellationLabelAlpha(zoom)
            val node = UnifiedStarLayout.nodeLabelAlpha(zoom)
            for ((name, alpha) in listOf("subject" to subject, "constellation" to constellation, "node" to node)) {
                assertTrue("zoom=$zoom $name=$alpha 应在 [0,1] 内", alpha in 0f..1f)
            }
            val sum = subject + constellation + node
            assertTrue("zoom=$zoom 三层之和 $sum 不应超过 1", sum <= 1f + 1e-4f)
            val nearFull = listOf(subject, constellation, node).count { it > 0.95f }
            assertTrue(
                "zoom=$zoom 不应同时有两层接近 1（subject=$subject constellation=$constellation node=$node）",
                nearFull <= 1,
            )
            assertTrue(
                "zoom=$zoom 学科名与知识点名不应同时出现（subject=$subject node=$node）",
                subject == 0f || node == 0f,
            )
        }

        // 过渡带之外恒有一层为 1。
        assertEquals(1f, UnifiedStarLayout.subjectLabelAlpha(1.4f), 1e-5f)
        assertEquals(1f, UnifiedStarLayout.constellationLabelAlpha(2.2f), 1e-5f)
        assertEquals(1f, UnifiedStarLayout.nodeLabelAlpha(4.0f), 1e-5f)
    }

    // ---------------------------------------------------------------------
    // 相机：固定 2.5D 视角，双指缩放与平移
    // ---------------------------------------------------------------------

    @Test
    fun `zoomAround about the canvas center keeps zero offset and scales around center`() {
        val width = 400f
        val height = 320f
        val centerX = width / 2f
        val centerY = height / 2f
        val yaw = UnifiedStarLayout.DEFAULT_YAW_RAD
        val pitch = UnifiedStarLayout.DEFAULT_PITCH_RAD

        // 从零 offset 开始朝画布中心缩放：offset 保持 0，不产生漂移。
        for (factor in listOf(0.8f, 1.5f, 2.0f, 3.0f)) {
            val camera = UnifiedStarLayout.zoomAround(
                zoom = 1f,
                offsetX = 0f,
                offsetY = 0f,
                centroidX = centerX,
                centroidY = centerY,
                panX = 0f,
                panY = 0f,
                zoomFactor = factor,
                widthPx = width,
                heightPx = height,
            )
            assertEquals("factor=$factor zoom 应按倍率变化", factor, camera.zoom, 1e-5f)
            assertEquals("factor=$factor 中心缩放不应产生 offsetX", 0f, camera.offsetX, 1e-4f)
            assertEquals("factor=$factor 中心缩放不应产生 offsetY", 0f, camera.offsetY, 1e-4f)
        }

        // 已有 offset 时朝画布中心缩放：offset 按 f = newZoom / zoom 缩放，
        // 等价于屏幕上的场景点以画布中心为不动点放大（公式直接推论）。
        val zoom = 1.25f
        val offsetX = 24f
        val offsetY = -16f
        val factor = 1.6f
        val camera = UnifiedStarLayout.zoomAround(
            zoom = zoom,
            offsetX = offsetX,
            offsetY = offsetY,
            centroidX = centerX,
            centroidY = centerY,
            panX = 0f,
            panY = 0f,
            zoomFactor = factor,
            widthPx = width,
            heightPx = height,
        )
        val f = camera.zoom / zoom
        assertEquals(2.0f, camera.zoom, 1e-4f)
        assertEquals(1.6f, f, 1e-4f)
        assertEquals(offsetX * f, camera.offsetX, 1e-2f)
        assertEquals(offsetY * f, camera.offsetY, 1e-2f)

        val stars = listOf(
            SeedStarLayout.Star3D(0.5f, -0.3f, 0.2f),
            SeedStarLayout.Star3D(-0.6f, 0.4f, -0.4f),
            SeedStarLayout.Star3D(0f, 0f, 0f),
        )
        val ratio = UnifiedStarLayout.SCENE_RADIUS_RATIO
        val before = SeedStarLayout.project(stars, yaw, pitch, zoom, width, height, offsetX, offsetY, ratio)
        val after = SeedStarLayout.project(stars, UnifiedStarLayout.DEFAULT_YAW_RAD, UnifiedStarLayout.DEFAULT_PITCH_RAD, camera.zoom, width, height, camera.offsetX, camera.offsetY, ratio)
        for (i in stars.indices) {
            assertEquals("点 $i 应围绕画布中心按 f 放大", centerX + (before[i].x - centerX) * f, after[i].x, 2e-2f)
            assertEquals("点 $i 应围绕画布中心按 f 放大", centerY + (before[i].y - centerY) * f, after[i].y, 2e-2f)
            assertEquals("缩放不应改变深度", before[i].z, after[i].z, 1e-5f)
        }
    }

    @Test
    fun `zoomAround keeps the world point under the pinch centroid fixed on screen`() {
        val width = 420f
        val height = 340f
        val yaw = 0.42f
        val pitch = -0.26f
        val zoom = 1.1f
        val offsetX = 18f
        val offsetY = -12f
        val ratio = UnifiedStarLayout.SCENE_RADIUS_RATIO
        assertEquals(0.32f, ratio, 0f)

        val stars = listOf(
            SeedStarLayout.Star3D(0.4f, -0.3f, 0.2f),
            SeedStarLayout.Star3D(-0.5f, 0.2f, -0.1f),
            SeedStarLayout.Star3D(0.1f, 0.5f, 0.3f),
        )
        val before = SeedStarLayout.project(stars, yaw, pitch, zoom, width, height, offsetX, offsetY, ratio)
        // 捏合中心放在 0 号星点的屏幕位置（偏离画布中心）。
        val centroidX = before[0].x
        val centroidY = before[0].y
        val factor = 1.6f
        val camera = UnifiedStarLayout.zoomAround(
            zoom = zoom,
            offsetX = offsetX,
            offsetY = offsetY,
            centroidX = centroidX,
            centroidY = centroidY,
            panX = 0f,
            panY = 0f,
            zoomFactor = factor,
            widthPx = width,
            heightPx = height,
        )
        val f = camera.zoom / zoom
        assertEquals(1.76f, camera.zoom, 1e-4f)
        assertEquals(1.6f, f, 1e-4f)

        val after = SeedStarLayout.project(stars, UnifiedStarLayout.DEFAULT_YAW_RAD, UnifiedStarLayout.DEFAULT_PITCH_RAD, camera.zoom, width, height, camera.offsetX, camera.offsetY, ratio)
        // 捏合中心下的场景点缩放后仍停在同一屏幕位置，深度不变。
        assertEquals("锚点屏幕 x 应保持", centroidX, after[0].x, 5e-2f)
        assertEquals("锚点屏幕 y 应保持", centroidY, after[0].y, 5e-2f)
        assertEquals("锚点深度不应改变", before[0].z, after[0].z, 1e-5f)
        // 其余点以捏合中心为不动点按 f 放大（屏幕空间）。
        for (i in 1 until stars.size) {
            assertEquals("点 $i 的 x 应以捏合中心按 f 放大", centroidX + f * (before[i].x - centroidX), after[i].x, 5e-2f)
            assertEquals("点 $i 的 y 应以捏合中心按 f 放大", centroidY + f * (before[i].y - centroidY), after[i].y, 5e-2f)
            assertEquals("点 $i 的深度不应改变", before[i].z, after[i].z, 1e-5f)
        }
        // 普通缩放下 offset 不应被限幅（限幅范围 ±max(宽, 高)×2）。
        val limit = maxOf(width, height) * UnifiedStarLayout.OFFSET_LIMIT_FACTOR
        assertTrue("offsetX 应在限幅内（${camera.offsetX}）", abs(camera.offsetX) < limit)
        assertTrue("offsetY 应在限幅内（${camera.offsetY}）", abs(camera.offsetY) < limit)
    }

    @Test
    fun `zoomAround pans by two finger translation and clamps zoom and offsets`() {
        val width = 400f
        val height = 300f
        val limit = 800f
        assertEquals(2f, UnifiedStarLayout.OFFSET_LIMIT_FACTOR, 0f)
        assertEquals(limit, maxOf(width, height) * UnifiedStarLayout.OFFSET_LIMIT_FACTOR, 0f)

        // factor = 1 时，双指平移只把 offset 平移 pan（centroid 项相互抵消）。
        val panned = UnifiedStarLayout.zoomAround(
            zoom = 1.4f,
            offsetX = 12f,
            offsetY = -7f,
            centroidX = 180f,
            centroidY = 90f,
            panX = 30f,
            panY = -20f,
            zoomFactor = 1f,
            widthPx = width,
            heightPx = height,
        )
        assertEquals(1.4f, panned.zoom, 1e-5f)
        assertEquals(42f, panned.offsetX, 1e-3f)
        assertEquals(-27f, panned.offsetY, 1e-3f)

        // zoom 上限 6.0、下限 0.70。
        val maxed = UnifiedStarLayout.zoomAround(5f, 0f, 0f, 200f, 150f, 0f, 0f, 3f, width, height)
        assertEquals(6.0f, maxed.zoom, 1e-4f)
        val minned = UnifiedStarLayout.zoomAround(0.8f, 0f, 0f, 200f, 150f, 0f, 0f, 0.1f, width, height)
        assertEquals(0.70f, minned.zoom, 1e-4f)

        // 触发 zoom 限幅时，offset 仍按实际 f = newZoom / zoom 缩放（不是按原始 zoomFactor）。
        val clampedZoom = UnifiedStarLayout.zoomAround(5f, 10f, -6f, 250f, 100f, 4f, 8f, 3f, width, height)
        val fHigh = 6.0f / 5.0f
        val expectedX = (250f + 4f - 200f + fHigh * (10f + 200f - 250f)).coerceIn(-limit, limit)
        val expectedY = (100f + 8f - 150f + fHigh * (-6f + 150f - 100f)).coerceIn(-limit, limit)
        assertEquals(expectedX, clampedZoom.offsetX, 1e-3f)
        assertEquals(expectedY, clampedZoom.offsetY, 1e-3f)

        // zoomFactor <= 0（以及 NaN）视为 1：zoom 不变、offset 只受 pan 平移。
        for (badFactor in listOf(0f, -1f, -0.5f, Float.NaN)) {
            val camera = UnifiedStarLayout.zoomAround(1.2f, 5f, 6f, 200f, 150f, 0f, 0f, badFactor, width, height)
            assertEquals("factor=$badFactor 应视为 1", 1.2f, camera.zoom, 1e-6f)
            assertEquals("factor=$badFactor 时 offsetX 应不变", 5f, camera.offsetX, 1e-4f)
            assertEquals("factor=$badFactor 时 offsetY 应不变", 6f, camera.offsetY, 1e-4f)
        }

        // 超大平移被限幅到 ±max(宽, 高)×2，避免拖丢。
        val dragged = UnifiedStarLayout.zoomAround(1f, 0f, 0f, 200f, 150f, 100_000f, -100_000f, 1f, width, height)
        assertEquals(limit, dragged.offsetX, 0f)
        assertEquals(-limit, dragged.offsetY, 0f)

        // 放大后原本接近限幅的 offset 会被放大并重新限幅。
        val scaledClamp = UnifiedStarLayout.zoomAround(1f, 700f, -700f, 200f, 150f, 0f, 0f, 2f, width, height)
        assertEquals(limit, scaledClamp.offsetX, 0f)
        assertEquals(-limit, scaledClamp.offsetY, 0f)

        // 限幅基准是 max(宽, 高)：宽 > 高时两轴都按宽计算（900×2 = 1800）。
        val wide = UnifiedStarLayout.zoomAround(1f, 0f, 0f, 450f, 250f, 100_000f, 100_000f, 1f, 900f, 500f)
        assertEquals(1800f, wide.offsetX, 0f)
        assertEquals(1800f, wide.offsetY, 0f)

        // 极小的画布（0×0）不抛异常，offset 限幅为 0。
        val zeroCanvas = UnifiedStarLayout.zoomAround(1f, 50f, -50f, 0f, 0f, 0f, 0f, 1f, 0f, 0f)
        assertEquals(0f, zeroCanvas.offsetX, 0f)
        assertEquals(0f, zeroCanvas.offsetY, 0f)
        assertEquals(1f, zeroCanvas.zoom, 1e-6f)
    }

    @Test
    fun `panBy translates screen offset keeps zoom and clamps offsets`() {
        val width = 400f
        val height = 300f
        val limit = 800f

        // 单指平移：zoom 不变，offset 按手势累加。
        val panned = UnifiedStarLayout.panBy(
            zoom = 2.5f,
            offsetX = 10f,
            offsetY = -5f,
            panX = 30f,
            panY = -20f,
            widthPx = width,
            heightPx = height,
        )
        assertEquals(2.5f, panned.zoom, 1e-6f)
        assertEquals(40f, panned.offsetX, 1e-4f)
        assertEquals(-25f, panned.offsetY, 1e-4f)

        // 投影层：所有星点整体平移相同的屏幕像素，深度与相对距离不变。
        val stars = listOf(
            SeedStarLayout.Star3D(-0.6f, 0.3f, 0.1f),
            SeedStarLayout.Star3D(0.2f, -0.4f, -0.2f),
            SeedStarLayout.Star3D(0.5f, 0.2f, -0.1f),
        )
        val before = SeedStarLayout.project(stars, UnifiedStarLayout.DEFAULT_YAW_RAD, UnifiedStarLayout.DEFAULT_PITCH_RAD, 2.5f, width, height)
        val camera = UnifiedStarLayout.panBy(2.5f, 0f, 0f, 25f, -15f, width, height)
        val after = SeedStarLayout.project(
            stars, UnifiedStarLayout.DEFAULT_YAW_RAD, UnifiedStarLayout.DEFAULT_PITCH_RAD,
            camera.zoom, width, height, offsetX = camera.offsetX, offsetY = camera.offsetY,
        )
        for (i in stars.indices) {
            assertEquals("点 $i 的 x 应整体平移 25px", before[i].x + 25f, after[i].x, 1e-2f)
            assertEquals("点 $i 的 y 应整体平移 -15px", before[i].y - 15f, after[i].y, 1e-2f)
            assertEquals("点 $i 的深度不应改变", before[i].z, after[i].z, 1e-5f)
        }

        // 超大平移被限幅到 ±max(宽, 高)×2；限幅基准是 max(宽, 高)。
        val clamped = UnifiedStarLayout.panBy(1f, 0f, 0f, 100_000f, -100_000f, width, height)
        assertEquals(limit, clamped.offsetX, 0f)
        assertEquals(-limit, clamped.offsetY, 0f)
        val wide = UnifiedStarLayout.panBy(1f, 0f, 0f, 100_000f, 100_000f, 900f, 500f)
        assertEquals(1800f, wide.offsetX, 0f)
        assertEquals(1800f, wide.offsetY, 0f)

        // 非法 zoom 视为 1 并夹在 0.70..6.0；NaN 平移归零；极小画布限幅为 0。
        assertEquals(1f, UnifiedStarLayout.panBy(Float.NaN, 0f, 0f, 1f, 2f, width, height).zoom, 1e-6f)
        assertEquals(6f, UnifiedStarLayout.panBy(7f, 0f, 0f, 1f, 2f, width, height).zoom, 1e-5f)
        assertEquals(0.7f, UnifiedStarLayout.panBy(0.1f, 0f, 0f, 1f, 2f, width, height).zoom, 1e-5f)
        val nanPan = UnifiedStarLayout.panBy(2f, 10f, 20f, Float.NaN, Float.NaN, width, height)
        assertEquals(0f, nanPan.offsetX, 0f)
        assertEquals(0f, nanPan.offsetY, 0f)
        val zeroCanvas = UnifiedStarLayout.panBy(1f, 50f, -50f, 10f, 10f, 0f, 0f)
        assertEquals(0f, zeroCanvas.offsetX, 0f)
        assertEquals(0f, zeroCanvas.offsetY, 0f)
        assertEquals(1f, zeroCanvas.zoom, 1e-6f)
    }
}
