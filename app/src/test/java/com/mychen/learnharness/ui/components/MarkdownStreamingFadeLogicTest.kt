package com.mychen.learnharness.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 流式淡入纯逻辑：公共前缀、新增区间、活动区间保留/合并/裁剪、关闭与重置。
 * 不依赖 Android，直接在 JVM 上验证。
 */
class MarkdownStreamingFadeLogicTest {

    @Test
    fun `common prefix finds append and divergence`() {
        assertEquals(6, commonPrefixLength("hello world", "hello there"))
        assertEquals(0, commonPrefixLength("abc", "xyz"))
        assertEquals(3, commonPrefixLength("abc", "abc"))
        assertEquals(0, commonPrefixLength("", "abc"))
        assertEquals(0, commonPrefixLength("abc", ""))
        // UTF-16 代码单元：emoji 是代理对，两段共享完整的代理对后才分叉。
        assertEquals(2, commonPrefixLength("😀a", "😀b"))
    }

    @Test
    fun `first render is baseline and never fades`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)

        assertNull(tracker.onRendered("第一行", nowMs = 1_000L, fadeNewContent = true))
        assertEquals("第一行", tracker.previousText)
        assertTrue(tracker.activeRanges.isEmpty())
        assertFalse(tracker.isAnimating)
    }

    @Test
    fun `only appended suffix fades while old prefix stays opaque`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("第一行", nowMs = 1_000L, fadeNewContent = true)

        val added = tracker.onRendered("第一行\n第二行", nowMs = 2_000L, fadeNewContent = true)

        // 公共前缀是 “第一行”（3 个 UTF-16 单元），只淡入新增的 “\n第二行”（[3, 7)）。
        assertEquals(StreamingFadeRange(start = 3, end = 7, startedAtMs = 2_000L, durationMs = 200L), added)
        assertEquals(listOf(added), tracker.activeRanges)
        assertEquals(0f, added!!.alphaAt(2_000L), 0.0001f)
        assertEquals(0.5f, added.alphaAt(2_100L), 0.0001f)
        assertEquals(1f, added.alphaAt(2_200L), 0.0001f)
        assertFalse("旧前缀不应被淡入区间覆盖", tracker.activeRanges.any { it.start < 3 })
    }

    @Test
    fun `overlapping chunks preserve existing fade progress and add a new range`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("A", nowMs = 1_000L, fadeNewContent = true)
        val first = tracker.onRendered("AB", nowMs = 2_000L, fadeNewContent = true)!!

        // 第一段还在淡入（半途）时第二段到达。
        val second = tracker.onRendered("ABC", nowMs = 2_100L, fadeNewContent = true)!!

        assertEquals(StreamingFadeRange(1, 2, 2_000L, 200L), first)
        assertEquals(StreamingFadeRange(2, 3, 2_100L, 200L), second)
        assertEquals(
            listOf(
                StreamingFadeRange(1, 2, 2_000L, 200L),
                StreamingFadeRange(2, 3, 2_100L, 200L),
            ),
            tracker.activeRanges,
        )
        // 旧区间保留原来的开始时间与当前 alpha（0.5），新区间从 0 开始，不会把旧内容重置或跳回不透明。
        assertEquals(0.5f, tracker.activeRanges[0].alphaAt(2_100L), 0.0001f)
        assertEquals(0f, tracker.activeRanges[1].alphaAt(2_100L), 0.0001f)

        // 旧区间按自己的节奏先结束；新区间继续到 2300 才结束。
        val at2200 = tracker.advanceTo(2_200L)
        assertEquals(listOf(StreamingFadeRange(2, 3, 2_100L, 200L)), at2200)
        assertEquals(0.5f, at2200.single().alphaAt(2_200L), 0.0001f)
        assertTrue(tracker.advanceTo(2_300L).isEmpty())
    }

    @Test
    fun `adjacent ranges with the same start time are merged`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("ab", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("abc", nowMs = 1_000L, fadeNewContent = true)

        val merged = tracker.onRendered("abcd", nowMs = 1_000L, fadeNewContent = true)

        assertEquals(StreamingFadeRange(2, 4, 1_000L, 200L), merged)
        assertEquals(listOf(StreamingFadeRange(2, 4, 1_000L, 200L)), tracker.activeRanges)
    }

    @Test
    fun `reflow clips active range at common prefix and fades the new suffix`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("abc", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("abcdef", nowMs = 2_000L, fadeNewContent = true)
        assertEquals(listOf(StreamingFadeRange(3, 6, 2_000L, 200L)), tracker.activeRanges)

        // 公共前缀 “abcde”（5）落在旧淡入区间 [3,6) 中间：前缀内 [3,5) 保留原开始时间，新后缀 [5,6) 重新淡入。
        val added = tracker.onRendered("abcdeX", nowMs = 2_050L, fadeNewContent = true)

        assertEquals(StreamingFadeRange(5, 6, 2_050L, 200L), added)
        assertEquals(
            listOf(
                StreamingFadeRange(3, 5, 2_000L, 200L),
                StreamingFadeRange(5, 6, 2_050L, 200L),
            ),
            tracker.activeRanges,
        )
        assertEquals(0.25f, tracker.activeRanges[0].alphaAt(2_050L), 0.0001f)
        assertEquals(0f, tracker.activeRanges[1].alphaAt(2_050L), 0.0001f)
        // 区间按 start 升序、互不重叠，且不超出当前文本长度。
        assertTrue(tracker.activeRanges.zipWithNext().all { (a, b) -> a.end <= b.start })
        assertTrue(tracker.activeRanges.all { it.end <= "abcdeX".length })
    }

    @Test
    fun `shrinking or clearing text drops out of bounds ranges`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("abcdef", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("abcdefgh", nowMs = 2_000L, fadeNewContent = true)
        assertEquals(listOf(StreamingFadeRange(6, 8, 2_000L, 200L)), tracker.activeRanges)

        // 缩短到公共前缀 “abc”：越界区间被丢弃，也没有新增后缀。
        assertNull(tracker.onRendered("abc", nowMs = 2_050L, fadeNewContent = true))
        assertTrue(tracker.activeRanges.isEmpty())
        assertEquals("abc", tracker.previousText)

        // 清空：旧区间全部丢弃，不产生非法/越界区间。
        tracker.onRendered("abcdef", nowMs = 2_100L, fadeNewContent = true)
        assertTrue(tracker.activeRanges.isNotEmpty())
        assertNull(tracker.onRendered("", nowMs = 2_150L, fadeNewContent = true))
        assertTrue(tracker.activeRanges.isEmpty())
        assertEquals("", tracker.previousText)
    }

    @Test
    fun `total replacement does not re-fade the whole block`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("旧内容", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("旧内容续写", nowMs = 2_000L, fadeNewContent = true)
        assertTrue(tracker.activeRanges.isNotEmpty())

        // 公共前缀为 0 且旧内容非空：按重排/视图复用处理，整块新内容直接不透明，旧范围丢弃。
        assertNull(tracker.onRendered("全新的一段", nowMs = 2_050L, fadeNewContent = true))
        assertTrue(tracker.activeRanges.isEmpty())
        assertEquals("全新的一段", tracker.previousText)

        // 之后继续追加时，正常从新基线淡入新增后缀。
        val added = tracker.onRendered("全新的一段，追加", nowMs = 2_100L, fadeNewContent = true)
        assertEquals(StreamingFadeRange(5, 8, 2_100L, 200L), added)
    }

    @Test
    fun `one shared leading character keeps append semantics`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("abc", nowMs = 1_000L, fadeNewContent = true)

        val added = tracker.onRendered("aXYZ", nowMs = 2_000L, fadeNewContent = true)

        assertEquals(StreamingFadeRange(1, 4, 2_000L, 200L), added)
    }

    @Test
    fun `empty baseline lets the first arriving content fade in`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        assertNull(tracker.onRendered("", nowMs = 1_000L, fadeNewContent = true))

        val added = tracker.onRendered("H", nowMs = 1_100L, fadeNewContent = true)

        assertEquals(StreamingFadeRange(0, 1, 1_100L, 200L), added)
    }

    @Test
    fun `disabling fade clears active ranges but keeps the baseline`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("ab", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("abcd", nowMs = 2_000L, fadeNewContent = true)
        assertTrue(tracker.activeRanges.isNotEmpty())

        assertNull(tracker.onRendered("abcd", nowMs = 2_050L, fadeNewContent = false))
        assertTrue(tracker.activeRanges.isEmpty())
        assertEquals("abcd", tracker.previousText)

        // 重新开启淡入：以关闭期间的内容为基线，只淡入之后新增的部分。
        val added = tracker.onRendered("abcdef", nowMs = 2_100L, fadeNewContent = true)
        assertEquals(StreamingFadeRange(4, 6, 2_100L, 200L), added)
    }

    @Test
    fun `unchanged text keeps active fades and finished ranges are pruned`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("ab", nowMs = 1_000L, fadeNewContent = true)
        val added = tracker.onRendered("abcd", nowMs = 2_000L, fadeNewContent = true)!!

        // 同样的纯文本（例如主题/字号/maxLines 变化导致重新解析）：不新增区间、不重置旧区间。
        assertNull(tracker.onRendered("abcd", nowMs = 2_020L, fadeNewContent = true))
        assertEquals(listOf(added), tracker.activeRanges)
        assertEquals(2_000L, tracker.activeRanges.single().startedAtMs)

        // 过了淡入时长后再收到同样文本：已结束的区间被清理。
        assertNull(tracker.onRendered("abcd", nowMs = 2_300L, fadeNewContent = true))
        assertTrue(tracker.activeRanges.isEmpty())
    }

    @Test
    fun `advanceTo orders ranges and keeps unfinished ones`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("ab", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("abc", nowMs = 1_050L, fadeNewContent = true)
        tracker.onRendered("abcd", nowMs = 1_100L, fadeNewContent = true)

        val active = tracker.advanceTo(1_200L)

        assertEquals(
            listOf(
                StreamingFadeRange(2, 3, 1_050L, 200L),
                StreamingFadeRange(3, 4, 1_100L, 200L),
            ),
            active,
        )
        assertEquals(0.75f, active[0].alphaAt(1_200L), 0.0001f)
        assertEquals(0.5f, active[1].alphaAt(1_200L), 0.0001f)
        val onlySecond = tracker.advanceTo(1_250L)
        assertEquals(listOf(StreamingFadeRange(3, 4, 1_100L, 200L)), onlySecond)
        assertEquals(0.75f, onlySecond.single().alphaAt(1_250L), 0.0001f)
        assertTrue(tracker.advanceTo(1_300L).isEmpty())
        assertFalse(tracker.isAnimating)
    }

    @Test
    fun `reset clears baseline so next render is treated as first render`() {
        val tracker = StreamingFadeTracker(durationMs = 200L)
        tracker.onRendered("ab", nowMs = 1_000L, fadeNewContent = true)
        tracker.onRendered("abcd", nowMs = 2_000L, fadeNewContent = true)

        tracker.reset()

        assertNull(tracker.previousText)
        assertTrue(tracker.activeRanges.isEmpty())
        assertNull(tracker.onRendered("abcdef", nowMs = 2_100L, fadeNewContent = true))
        assertEquals("abcdef", tracker.previousText)
    }

    @Test
    fun `alpha is clamped and zero duration means fully opaque`() {
        val range = StreamingFadeRange(0, 3, 1_000L, 200L)
        assertEquals(0f, range.alphaAt(900L), 0.0001f)
        assertEquals(1f, range.alphaAt(1_200L), 0.0001f)
        assertEquals(1f, range.alphaAt(9_999L), 0.0001f)
        assertTrue(range.isFinishedAt(1_200L))
        assertEquals(0L, range.remainingMs(1_300L))
        assertEquals(150L, range.remainingMs(1_050L))

        val instant = StreamingFadeRange(0, 3, 1_000L, 0L)
        assertEquals(1f, instant.alphaAt(1_000L), 0.0001f)
        assertTrue(instant.isFinishedAt(1_000L))
    }

    @Test
    fun `default fade duration is within 180 to 260 ms`() {
        assertTrue(STREAMING_FADE_DURATION_MS in 180L..260L)

        val tracker = StreamingFadeTracker()
        tracker.onRendered("ab", nowMs = 1_000L, fadeNewContent = true)
        val added = tracker.onRendered("abcd", nowMs = 2_000L, fadeNewContent = true)!!

        assertEquals(STREAMING_FADE_DURATION_MS, added.durationMs)
        assertEquals(0f, added.alphaAt(2_000L), 0.0001f)
        assertEquals(0.5f, added.alphaAt(2_110L), 0.0001f)
        assertEquals(1f, added.alphaAt(2_220L), 0.0001f)
    }
}
