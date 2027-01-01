package com.mychen.learnharness.ui.components

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.CharacterStyle
import android.text.style.URLSpan
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 控制器 + TextView 的 Robolectric 测试：只给新增后缀挂 alpha span、保留旧淡入进度、
 * 链接 span/点击方法不受影响、关闭与收尾后恢复完全不透明。
 *
 * 关闭自动帧动画（autoAnimate = false）并用显式时间推进，避免测试依赖 Robolectric 的动画帧调度。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StreamingTextFadeControllerTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private data class AppliedFade(val start: Int, val end: Int, val alpha: Float)

    private fun newView(): TextView = TextView(context)

    /** 用 200ms 的测试时长与手动推进时间，避免依赖 Robolectric 的动画帧调度。 */
    private fun newController(): StreamingFadeController =
        StreamingFadeController(durationMs = 200L, autoAnimate = false)

    /** 模拟 Markwon 每次刷新：生成新的 Spannable，并保留调用方指定的原有 span。 */
    private fun show(
        view: TextView,
        plainText: String,
        marks: List<Pair<IntRange, Any>> = emptyList(),
    ): Spannable {
        val spannable = SpannableString(plainText)
        for ((range, span) in marks) {
            spannable.setSpan(span, range.first, range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        view.setText(spannable, TextView.BufferType.SPANNABLE)
        return view.text as Spannable
    }

    private fun fades(view: TextView): List<AppliedFade> {
        val spanned = view.text as? Spanned ?: return emptyList()
        return spanned.getSpans(0, spanned.length, StreamingFadeSpan::class.java)
            .map { AppliedFade(spanned.getSpanStart(it), spanned.getSpanEnd(it), it.alpha) }
            .sortedBy { it.start }
    }

    @Test
    fun `first render does not fade and appended suffix fades alone`() {
        val view = newView()
        val controller = newController()
        val baseline = "第一行"
        show(view, baseline)

        controller.onRendered(
            view = view,
            previousPlainText = null,
            plainText = baseline,
            fadeNewContent = true,
            nowMs = 1_000L,
        )
        assertTrue("首次挂载的已有内容不应整块淡入", fades(view).isEmpty())
        assertTrue(controller.isTracking)

        val appended = "第一行\n第二行"
        show(view, appended)
        controller.onRendered(
            view = view,
            previousPlainText = baseline,
            plainText = appended,
            fadeNewContent = true,
            nowMs = 2_000L,
        )

        // 只给新增的 “\n第二行”（[3,7)）挂 alpha span；旧前缀 “第一行” 完全不透明。
        assertEquals(listOf(AppliedFade(3, 7, 0f)), fades(view))

        controller.advanceTo(2_100L)
        assertEquals(listOf(AppliedFade(3, 7, 0.5f)), fades(view))
        assertEquals("文本内容本身不变", appended, view.text.toString())

        controller.advanceTo(2_200L)
        assertTrue("淡入结束后必须移除 span，恢复完全不透明", fades(view).isEmpty())
        controller.release()
    }

    @Test
    fun `overlapping chunk keeps earlier fade progress instead of resetting it`() {
        val view = newView()
        val controller = newController()
        show(view, "A")
        controller.onRendered(view, null, "A", fadeNewContent = true, nowMs = 1_000L)

        show(view, "AB")
        controller.onRendered(view, "A", "AB", fadeNewContent = true, nowMs = 2_000L)
        assertEquals(listOf(AppliedFade(1, 2, 0f)), fades(view))

        // 第一段淡到一半时第二段到达：旧区间保留 start=2000 的节奏（当前 alpha 0.5），新区间从 0 开始。
        show(view, "ABC")
        controller.onRendered(view, "AB", "ABC", fadeNewContent = true, nowMs = 2_100L)
        assertEquals(
            listOf(
                AppliedFade(1, 2, 0.5f),
                AppliedFade(2, 3, 0f),
            ),
            fades(view),
        )

        controller.advanceTo(2_200L)
        assertEquals(listOf(AppliedFade(2, 3, 0.5f)), fades(view))
        controller.advanceTo(2_300L)
        assertTrue(fades(view).isEmpty())
        controller.release()
    }

    @Test
    fun `reflow after re-render reapplies active alpha and never fades old prefix`() {
        val view = newView()
        val controller = newController()
        show(view, "ab")
        controller.onRendered(view, null, "ab", fadeNewContent = true, nowMs = 1_000L)

        // 重排/重解析生成新的 Spannable（旧 span 已随旧对象丢弃）：控制器把仍在进行的旧区间重新挂上。
        show(view, "abcd")
        controller.onRendered(view, "ab", "abcd", fadeNewContent = true, nowMs = 2_000L)
        assertEquals(listOf(AppliedFade(2, 4, 0f)), fades(view))

        show(view, "abcd")
        controller.onRendered(view, "abcd", "abcd", fadeNewContent = true, nowMs = 2_100L)
        assertEquals("同文本重渲染保留原 alpha（0.5）而非重置", listOf(AppliedFade(2, 4, 0.5f)), fades(view))

        // 公共前缀落在活动区间中间：前缀内继续淡完，新后缀重新淡入，互不重叠。
        show(view, "abcdeX")
        controller.onRendered(view, "abcd", "abcdeX", fadeNewContent = true, nowMs = 2_150L)
        val reflowed = fades(view)
        assertEquals(
            listOf(
                AppliedFade(2, 4, 0.75f),
                AppliedFade(4, 6, 0f),
            ),
            reflowed,
        )
        assertTrue(reflowed.zipWithNext().all { (a, b) -> a.end <= b.start })
        assertTrue(view.text.toString() == "abcdeX")
        controller.release()
    }

    @Test
    fun `shrinking clearing and total replacement remove stale ranges`() {
        val view = newView()
        val controller = newController()
        show(view, "abcdef")
        controller.onRendered(view, null, "abcdef", fadeNewContent = true, nowMs = 1_000L)
        show(view, "abcdefghi")
        controller.onRendered(view, "abcdef", "abcdefghi", fadeNewContent = true, nowMs = 2_000L)
        assertEquals(listOf(AppliedFade(6, 9, 0f)), fades(view))

        // 内容缩短：越界区间被丢弃。
        show(view, "abc")
        controller.onRendered(view, "abcdefghi", "abc", fadeNewContent = true, nowMs = 2_100L)
        assertTrue(fades(view).isEmpty())

        // 重新增长：以当前短文本为基线，只淡入新增后缀。
        show(view, "abcdef")
        controller.onRendered(view, "abc", "abcdef", fadeNewContent = true, nowMs = 2_200L)
        assertEquals(listOf(AppliedFade(3, 6, 0f)), fades(view))

        // 清空：全部丢弃。
        show(view, "")
        controller.onRendered(view, "abcdef", "", fadeNewContent = true, nowMs = 2_250L)
        assertTrue(fades(view).isEmpty())

        // 从空文本开始的新内容：属于“空基线追加”，整段新内容淡入。
        show(view, "新内容")
        controller.onRendered(view, "", "新内容", fadeNewContent = true, nowMs = 2_300L)
        assertEquals(listOf(AppliedFade(0, 3, 0f)), fades(view))
        controller.release()
    }

    @Test
    fun `total replacement from non-empty text does not re-fade whole block`() {
        val view = newView()
        val controller = newController()
        show(view, "旧内容")
        controller.onRendered(view, null, "旧内容", fadeNewContent = true, nowMs = 1_000L)
        show(view, "旧内容续写")
        controller.onRendered(view, "旧内容", "旧内容续写", fadeNewContent = true, nowMs = 2_000L)
        assertTrue(fades(view).isNotEmpty())

        show(view, "完全不同的新一段")
        controller.onRendered(view, "旧内容续写", "完全不同的新一段", fadeNewContent = true, nowMs = 2_100L)
        assertTrue("整块替换不应把全部新文本再淡入一遍", fades(view).isEmpty())
        controller.release()
    }

    @Test
    fun `enabling fade after static rendering keeps existing text opaque`() {
        val view = newView()
        val controller = newController()
        // 视图此前按静态路径渲染（控制器尚未跟踪）。
        show(view, "已有内容")

        show(view, "已有内容新增")
        controller.onRendered(
            view = view,
            previousPlainText = "已有内容",
            plainText = "已有内容新增",
            fadeNewContent = true,
            nowMs = 1_000L,
        )

        assertEquals(listOf(AppliedFade(4, 6, 0f)), fades(view))
        controller.release()
    }

    @Test
    fun `disabling fade clears spans immediately and keeps baseline for next append`() {
        val view = newView()
        val controller = newController()
        show(view, "ab")
        controller.onRendered(view, null, "ab", fadeNewContent = true, nowMs = 1_000L)
        show(view, "abcd")
        controller.onRendered(view, "ab", "abcd", fadeNewContent = true, nowMs = 2_000L)
        assertTrue(fades(view).isNotEmpty())

        // 流结束：fadeNewContent 变 false，未完成的淡入必须立刻收尾，最终内容完全不透明。
        controller.onRendered(view, "abcd", "abcd", fadeNewContent = false, nowMs = 2_050L)
        assertTrue(fades(view).isEmpty())

        show(view, "abcdef")
        controller.onRendered(view, "abcd", "abcdef", fadeNewContent = true, nowMs = 2_100L)
        assertEquals(listOf(AppliedFade(4, 6, 0f)), fades(view))
        controller.release()
    }

    @Test
    fun `static rendering never adds fade spans`() {
        val view = newView()
        val controller = newController()
        show(view, "静态内容")
        controller.onRendered(view, null, "静态内容", fadeNewContent = false, nowMs = 1_000L)
        assertTrue(fades(view).isEmpty())

        show(view, "静态内容追加")
        controller.onRendered(view, "静态内容", "静态内容追加", fadeNewContent = false, nowMs = 2_000L)
        assertTrue(fades(view).isEmpty())
        controller.release()
    }

    @Test
    fun `link spans and movement method survive fade application`() {
        val view = newView()
        val controller = newController()
        val movement = LinkMovementMethod.getInstance()
        view.movementMethod = movement

        show(view, "查看", emptyList())
        controller.onRendered(view, null, "查看", fadeNewContent = true, nowMs = 1_000L)

        // “链接”作为新到达的内容，带有 URLSpan（Markwon 渲染链接的结果）。
        val urlSpan = URLSpan("https://example.com")
        show(view, "查看链接", listOf((2..3) to urlSpan))
        controller.onRendered(view, "查看", "查看链接", fadeNewContent = true, nowMs = 2_000L)

        val spanned = view.text as Spanned
        val urlSpans = spanned.getSpans(0, spanned.length, URLSpan::class.java)
        assertEquals(1, urlSpans.size)
        assertEquals("https://example.com", urlSpans.single().url)
        assertSame(movement, view.movementMethod)
        assertEquals(listOf(AppliedFade(2, 4, 0f)), fades(view))
        // 淡入 span 与 URLSpan 同时存在，文本内容与长度不变。
        assertEquals("查看链接", view.text.toString())
        controller.advanceTo(2_200L)
        val urlSpansAfter = (view.text as Spanned).getSpans(0, view.text.length, URLSpan::class.java)
        assertEquals("淡入结束后链接 span 仍在", 1, urlSpansAfter.size)
        controller.release()
    }

    @Test
    fun `finish and release clear fade spans without touching text`() {
        val view = newView()
        val controller = newController()
        show(view, "ab")
        controller.onRendered(view, null, "ab", fadeNewContent = true, nowMs = 1_000L)
        show(view, "abcd")
        controller.onRendered(view, "ab", "abcd", fadeNewContent = true, nowMs = 2_000L)
        assertEquals(listOf(AppliedFade(2, 4, 0f)), fades(view))

        controller.finishImmediately()
        assertTrue(fades(view).isEmpty())
        assertEquals("abcd", view.text.toString())

        // finish 只结束当前淡入，不清基线：下一次追加仍只淡入新后缀。
        show(view, "abcdef")
        controller.onRendered(view, "abcd", "abcdef", fadeNewContent = true, nowMs = 2_100L)
        assertEquals(listOf(AppliedFade(4, 6, 0f)), fades(view))

        controller.release()
        assertTrue(fades(view).isEmpty())
        assertFalse(controller.isTracking)
    }

    @Test
    fun `alpha span multiplies paint alpha and preserves colours and link colour`() {
        val paint = TextPaint().apply {
            color = 0xFF3366CC.toInt()
            linkColor = 0xFF990000.toInt()
            alpha = 255
        }
        StreamingFadeSpan(0.5f).updateDrawState(paint)
        assertEquals(128, paint.alpha)
        assertEquals(0x003366CC, paint.color and 0x00FFFFFF)
        assertEquals("不应覆盖链接色", 0xFF990000.toInt(), paint.linkColor)

        val fresh = TextPaint().apply { color = 0xFF000000.toInt(); alpha = 255 }
        StreamingFadeSpan(1f).updateDrawState(fresh)
        assertEquals(255, fresh.alpha)
        StreamingFadeSpan(2f).updateDrawState(fresh)
        assertEquals("alpha > 1 被钳制为不透明", 255, fresh.alpha)
        StreamingFadeSpan(0f).updateDrawState(fresh)
        assertEquals(0, fresh.alpha)
    }

    @Test
    fun `fade span is a CharacterStyle installed after original spans`() {
        val view = newView()
        val controller = newController()
        val urlSpan = URLSpan("https://example.com")
        show(view, "ab", listOf((0..1) to urlSpan))
        controller.onRendered(view, null, "ab", fadeNewContent = true, nowMs = 1_000L)
        show(view, "abcd", listOf((0..1) to urlSpan))
        controller.onRendered(view, "ab", "abcd", fadeNewContent = true, nowMs = 2_000L)

        val spanned = view.text as Spanned
        val styles = spanned.getSpans(0, spanned.length, CharacterStyle::class.java).toList()
        assertNotNull(styles.firstOrNull { it is StreamingFadeSpan })
        assertTrue("原有 URLSpan 必须保留", styles.any { it is URLSpan })
        controller.release()
    }
}
