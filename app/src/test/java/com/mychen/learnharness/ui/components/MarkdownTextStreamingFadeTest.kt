package com.mychen.learnharness.ui.components

import android.text.Spanned
import android.text.TextUtils
import android.text.style.URLSpan
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

/**
 * MarkdownText 流式淡入的 Compose + Robolectric 集成测试：
 * - 静态内容（fadeNewContent 默认 false）不挂任何淡入 span，maxLines 等既有行为不变；
 * - 流式追加时新文本立即上屏（不等整段结束），只对新增后缀挂 alpha span，旧内容不整体淡入；
 * - 淡入结束或流结束（fadeNewContent=false）后 span 全部移除，文本保持完全不透明，链接仍保留。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class MarkdownTextStreamingFadeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private data class AppliedFade(val start: Int, val end: Int, val alpha: Float)

    private fun allTextViews(): List<TextView> {
        val found = ArrayList<TextView>()
        fun collect(view: View) {
            if (view is TextView) found.add(view)
            if (view is ViewGroup) {
                for (index in 0 until view.childCount) collect(view.getChildAt(index))
            }
        }
        collect(composeRule.activity.window.decorView)
        return found
    }

    private fun awaitMarkdownView(textFragment: String): TextView {
        composeRule.waitForIdle()
        return allTextViews().firstOrNull { it.text?.toString()?.contains(textFragment) == true }
            ?: error("未找到包含“$textFragment”的 Markdown TextView，当前=${allTextViews().map { it.text }}")
    }

    private fun fadeSpans(view: TextView): List<AppliedFade> {
        val spanned = view.text as? Spanned ?: return emptyList()
        return spanned.getSpans(0, spanned.length, StreamingFadeSpan::class.java)
            .map { AppliedFade(spanned.getSpanStart(it), spanned.getSpanEnd(it), it.alpha) }
            .sortedBy { it.start }
    }

    private fun urlSpans(view: TextView): List<URLSpan> {
        val spanned = view.text as? Spanned ?: return emptyList()
        return spanned.getSpans(0, spanned.length, URLSpan::class.java).toList()
    }

    /** 推进 Robolectric 主线程时钟与 Compose 帧，让 ValueAnimator 自然结束。 */
    private fun settleFade() {
        ShadowLooper.idleMainLooper(800L, TimeUnit.MILLISECONDS)
        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()
    }

    @Test
    fun `static markdown keeps maxLines and never fades`() {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                Column {
                    MarkdownText(
                        markdown = "静态内容\n\n第二段",
                        maxLines = 2,
                        fadeNewContent = false,
                    )
                    // 不传 fadeNewContent 时默认关闭：静态渲染与原先一致。
                    MarkdownText(markdown = "默认开关", maxLines = 1)
                }
            }
        }

        val view = awaitMarkdownView("静态内容")
        assertEquals(2, view.maxLines)
        assertEquals(TextUtils.TruncateAt.END, view.ellipsize)
        assertTrue("静态内容不应挂淡入 span", fadeSpans(view).isEmpty())
        assertTrue(view.text.toString().contains("第二段"))

        val defaultView = awaitMarkdownView("默认开关")
        assertEquals(1, defaultView.maxLines)
        assertTrue("默认关闭淡入时不应挂 span", fadeSpans(defaultView).isEmpty())
    }

    @Test
    fun `streaming append fades only new suffix and restores opaque`() {
        var markdown by mutableStateOf("第一行")
        var streaming by mutableStateOf(true)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                MarkdownText(
                    markdown = markdown,
                    fadeNewContent = streaming,
                    throttleMs = 0L,
                )
            }
        }

        // 首次挂载：已有内容作为基线直接显示，不整块淡入。
        val view = awaitMarkdownView("第一行")
        assertEquals("第一行", view.text.toString())
        assertTrue(fadeSpans(view).isEmpty())

        val appended = "第一行\n\n第二行 [链接](https://example.com) `code`"
        composeRule.runOnIdle { markdown = appended }
        composeRule.waitForIdle()
        val streamingView = awaitMarkdownView("第二行")
        val plain = streamingView.text.toString()
        assertTrue("流式新文本必须立即上屏，不等整段结束", plain.contains("第二行"))
        assertTrue("淡入不能改变渲染文本", plain.contains("链接") && plain.contains("code"))
        assertTrue("淡入不能移除链接", urlSpans(streamingView).isNotEmpty())

        // 若此刻淡入尚未结束：只允许覆盖新增后缀（旧纯文本 “第一行” 长度为 3），旧前缀不得被整体淡入。
        val inFlight = fadeSpans(streamingView)
        assertTrue(
            "淡入区间必须位于新增后缀内：$inFlight",
            inFlight.all { it.start >= 3 && it.end <= plain.length && it.alpha < 1f },
        )

        settleFade()
        assertTrue("自然淡入结束后必须移除 span，恢复完全不透明", fadeSpans(streamingView).isEmpty())
        assertTrue("淡入结束后链接 span 仍在", urlSpans(streamingView).isNotEmpty())

        // 流结束：fadeNewContent 由 true 切回 false，未完成的淡入也立即收尾。
        composeRule.runOnIdle { streaming = false }
        composeRule.waitForIdle()
        assertTrue("关闭淡入后必须没有残留 span", fadeSpans(streamingView).isEmpty())
        assertEquals(plain, streamingView.text.toString())
    }

    @Test
    fun `enabling fade on existing content keeps old text opaque`() {
        var markdown by mutableStateOf("已有内容")
        var streaming by mutableStateOf(false)
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                MarkdownText(
                    markdown = markdown,
                    fadeNewContent = streaming,
                    throttleMs = 0L,
                )
            }
        }

        val staticView = awaitMarkdownView("已有内容")
        assertTrue(fadeSpans(staticView).isEmpty())

        // 静态 → 流式：已有内容作为基线，只有本次追加的后缀允许淡入。
        composeRule.runOnIdle {
            markdown = "已有内容追加一段"
            streaming = true
        }
        composeRule.waitForIdle()
        val view = awaitMarkdownView("追加一段")
        val plain = view.text.toString()
        val inFlight = fadeSpans(view)
        assertTrue(
            "旧内容不应整体淡入：$inFlight",
            inFlight.all { it.start >= 4 && it.end <= plain.length && it.alpha < 1f },
        )

        // 无论动画是否已经自然完成，关闭 streaming 后都必须完全不透明。
        composeRule.runOnIdle { streaming = false }
        composeRule.waitForIdle()
        assertTrue(fadeSpans(view).isEmpty())
        assertTrue(view.text.toString().contains("追加一段"))
    }
}
