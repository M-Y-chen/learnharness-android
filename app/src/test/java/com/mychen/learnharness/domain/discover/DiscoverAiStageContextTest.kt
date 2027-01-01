package com.mychen.learnharness.domain.discover

import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 1.9.4：AI 生成提示词与自动签名加入「学段 + 学习方向」，优先在所选方向内选题。
 * 纯 JVM 测试。
 */
class DiscoverAiStageContextTest {

    private fun context(stage: String = "", directions: List<String> = emptyList()): DiscoverAi.Context =
        DiscoverAi.contextFrom(
            notes = emptyList(),
            review = ReviewUiState(),
            favoriteCards = emptyList(),
            sessions = emptyList(),
            difficulty = Difficulty.ADAPTIVE,
            stageLabel = stage,
            directionLabels = directions,
        )

    @Test
    fun `contextFrom carries stage and direction labels`() {
        val ctx = context("高中", listOf("数学", "物理", "数学", " "))
        assertEquals("高中", ctx.stageLabel)
        assertEquals(listOf("数学", "物理"), ctx.directionLabels)
        val empty = context()
        assertEquals("", empty.stageLabel)
        assertTrue(empty.directionLabels.isEmpty())
    }

    @Test
    fun `prompt tells the model the stage and preferred directions`() {
        val request = DiscoverAi.buildRequest(context("大学", listOf("数学与统计", "计算机科学")), emptyList())
        val user = request.messages.single().content
        assertTrue(user.contains("【学习者学段】大学"))
        assertTrue(user.contains("【学习方向】数学与统计、计算机科学"))
        assertTrue(request.systemPrompt.contains("贴合该学段"))
        assertTrue(request.systemPrompt.contains("优先在所选学习方向的学科内选题（至少 3 张）"))

        val defaultRequest = DiscoverAi.buildRequest(context(), emptyList())
        val defaultUser = defaultRequest.messages.single().content
        assertTrue(defaultUser.contains("【学习者学段】（未指定）"))
        assertTrue(defaultUser.contains("【学习方向】（暂无）"))
    }

    @Test
    fun `signature changes with stage or directions and ignores order`() {
        val base = DiscoverAi.signature(context())
        val junior = DiscoverAi.signature(context("初中", listOf("数学", "物理")))
        val senior = DiscoverAi.signature(context("高中", listOf("数学", "物理")))
        val swapped = DiscoverAi.signature(context("初中", listOf("物理", "数学")))
        val fewer = DiscoverAi.signature(context("初中", listOf("数学")))

        assertEquals("方向顺序不影响签名", junior, swapped)
        assertNotEquals("学段变化应改变签名（触发按新学段重新生成）", junior, senior)
        assertNotEquals("方向变化应改变签名", junior, fewer)
        assertNotEquals("从无档案到有档案应改变签名", base, junior)
        assertEquals(32, junior.length)
    }
}
