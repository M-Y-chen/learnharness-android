package com.mychen.learnharness.ui.components

import android.content.Context
import android.graphics.Typeface
import android.os.SystemClock
import android.text.method.LinkMovementMethod
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mychen.learnharness.ui.theme.LocalMarkdownPalette
import com.mychen.learnharness.ui.theme.MarkdownPalette
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.core.MarkwonTheme
import io.noties.markwon.ext.latex.JLatexMathPlugin
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.inlineparser.MarkwonInlineParserPlugin
import io.noties.markwon.linkify.LinkifyPlugin
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * 中文 Markdown 渲染（Markwon + 内联解析器 + GFM 表格/自动链接 + JLaTeXMath LaTeX 公式）。
 *
 * - 使用 AndroidView 承载 TextView；链接可点击（LinkMovementMethod）；长代码行按可用宽度换行，
 *   不会撑破布局（Markwon 代码块是普通文本 span）。
 * - 流式更新时对文本做约 60ms 的节流，避免每个 token 都重新解析；非流式内容首帧立即渲染。
 * - 解析失败时自动降级为纯文本，不崩溃。
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = 16.sp,
    lineHeightMultiplier: Float = 1.35f,
    throttleMs: Long = 60L,
    linksClickable: Boolean = true,
) {
    val context = LocalContext.current
    val palette = LocalMarkdownPalette.current
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val textColorArgb = textColor.toArgb()
    val displayText = rememberThrottledText(markdown, throttleMs)
    val markwon = remember(palette, textColorArgb, fontSizePx, density.density) {
        MarkdownRendererFactory.obtain(context, palette, textColorArgb, fontSizePx, density.density)
    }
    AndroidView(
        factory = { ctx ->
            TextView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                includeFontPadding = false
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                setLineSpacing(0f, lineHeightMultiplier)
                highlightColor = android.graphics.Color.TRANSPARENT
                // 选项行等需要整行可点击的场景关闭链接点击：带 movementMethod 的 TextView 会吞掉触摸事件，
                // 导致 Compose 父级 toggleable/clickable 收不到点击。
                if (linksClickable) {
                    movementMethod = LinkMovementMethod.getInstance()
                }
            }
        },
        update = { textView ->
            textView.setTextColor(textColorArgb)
            textView.setLinkTextColor(palette.link.toArgb())
            textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizePx)
            val key = RenderKey(displayText, palette, textColorArgb, fontSizePx)
            if (textView.tag != key) {
                textView.tag = key
                // Markwon ext-latex only recognises $$...$$ for inline math, while
                // the shared teaching prompts (and the upstream LearnHarness desktop) use
                // single-dollar $...$ inline formulas. Normalise those here
                // without touching fenced blocks, inline code or currency.
                val rendered = normalizeInlineLatex(displayText)
                runCatching { markwon.setMarkdown(textView, rendered) }
                    .onFailure { textView.text = displayText }
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

private data class RenderKey(
    val text: String,
    val palette: MarkdownPalette,
    val textColor: Int,
    val fontSizePx: Float,
)

/**
 * Convert single-dollar inline LaTeX `$...$` to the `$$...$$` form that
 * Markwon's JLaTeXMathPlugin inline processor understands. Fenced code
 * blocks, inline code spans, display math (`$$...$$`) and escaped dollars
 * are copied verbatim. A pair only matches when its content starts and ends
 * with non-whitespace, and neither side is adjacent to another `$` (so
 * ordinary currency like "$5 and $10" is left alone).
 */
internal fun normalizeInlineLatex(markdown: String): String {
    val lines = markdown.split("\n")
    val out = StringBuilder(markdown.length + 16)
    var fenceChar: Char? = null
    var fenceLength = 0
    for ((index, line) in lines.withIndex()) {
        val trimmed = line.trimStart()
        val run = trimmed.takeWhile { it == '`' || it == '~' }
        val opensOrClosesFence = run.length >= 3
        if (fenceChar == null) {
            if (opensOrClosesFence) {
                fenceChar = run[0]
                fenceLength = run.length
                out.append(line)
            } else {
                out.append(transformInlineMathOutsideCode(line))
            }
        } else {
            out.append(line)
            if (opensOrClosesFence && run[0] == fenceChar && run.length >= fenceLength && trimmed.drop(run.length).isBlank()) {
                fenceChar = null
                fenceLength = 0
            }
        }
        if (index < lines.lastIndex) out.append('\n')
    }
    return out.toString()
}

private fun transformInlineMathOutsideCode(line: String): String {
    val out = StringBuilder(line.length + 8)
    var i = 0
    while (i < line.length) {
        val c = line[i]
        // Inline code span: copy through the matching backtick run unchanged.
        if (c == '`') {
            var end = i
            while (end < line.length && line[end] == '`') end++
            val fence = line.substring(i, end)
            val close = line.indexOf(fence, end)
            if (close >= 0) {
                out.append(line, i, close + fence.length)
                i = close + fence.length
            } else {
                out.append(line, i, end)
                i = end
            }
            continue
        }
        if (c == '\\' && i + 1 < line.length) {
            out.append(line, i, i + 2)
            i += 2
            continue
        }
        if (c == '$') {
            // Display math $$...$$: copy through its closing delimiter verbatim.
            if (i + 1 < line.length && line[i + 1] == '$') {
                val close = line.indexOf("$$", i + 2)
                if (close >= 0) {
                    out.append(line, i, close + 2)
                    i = close + 2
                } else {
                    out.append(line, i, line.length)
                    i = line.length
                }
                continue
            }
            // Single-dollar inline math with non-whitespace endpoints.
            var j = i + 1
            var close = -1
            while (j < line.length) {
                if (line[j] == '$' && line[j - 1] != '\\' && (j + 1 >= line.length || line[j + 1] != '$')) {
                    val content = line.substring(i + 1, j)
                    if (content.isNotEmpty() && !content.first().isWhitespace() && !content.last().isWhitespace()) {
                        close = j
                        break
                    }
                }
                j++
            }
            if (close > 0) {
                out.append("$$").append(line, i + 1, close).append("$$")
                i = close + 1
                continue
            }
        }
        out.append(c)
        i++
    }
    return out.toString()
}

/**
 * 把高频变化的文本限制为约每 [intervalMs] 最多更新一次：
 * 首次变化立即显示；之后的更新合并到间隔末尾；流结束后最后一次变化一定会显示。
 */
@Composable
private fun rememberThrottledText(text: String, intervalMs: Long): String {
    var shown by remember { mutableStateOf(text) }
    var lastShownAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(text, intervalMs) {
        if (shown == text) return@LaunchedEffect
        if (intervalMs <= 0L) {
            shown = text
            lastShownAt = SystemClock.uptimeMillis()
            return@LaunchedEffect
        }
        val now = SystemClock.uptimeMillis()
        val elapsed = now - lastShownAt
        if (elapsed >= intervalMs) {
            shown = text
            lastShownAt = now
        } else {
            delay(intervalMs - elapsed)
            shown = text
            lastShownAt = SystemClock.uptimeMillis()
        }
    }
    return shown
}

/** 共享的 Markwon 实例与 LaTeX 渲染线程池（按主题/字号缓存，避免每个消息气泡各建一套）。 */
private object MarkdownRendererFactory {

    private val latexExecutor = Executors.newFixedThreadPool(2) { runnable ->
        Thread(runnable, "learnharness-latex").apply { isDaemon = true }
    }

    private val cache = ConcurrentHashMap<String, Markwon>()

    fun obtain(
        context: Context,
        palette: MarkdownPalette,
        textColorArgb: Int,
        fontSizePx: Float,
        density: Float,
    ): Markwon {
        val key = "${palette.hashCode()}|$textColorArgb|${fontSizePx.toInt()}|${(density * 100).toInt()}"
        cache[key]?.let { return it }
        val built = build(context.applicationContext, palette, textColorArgb, fontSizePx, density)
        cache[key] = built
        return built
    }

    private fun build(
        context: Context,
        palette: MarkdownPalette,
        textColorArgb: Int,
        fontSizePx: Float,
        density: Float,
    ): Markwon {
        fun dp(value: Int): Int = (value * density).toInt().coerceAtLeast(1)

        val latexPlugin = JLatexMathPlugin.create(fontSizePx) { builder ->
            builder.inlinesEnabled(true)
            builder.blocksEnabled(true)
            builder.executorService(latexExecutor)
            builder.theme().textColor(textColorArgb)
        }
        val tablePlugin = TablePlugin.create { builder ->
            builder.tableBorderColor(palette.tableBorder.toArgb())
            builder.tableBorderWidth(dp(1))
            builder.tableCellPadding(dp(8))
            builder.tableHeaderRowBackgroundColor(palette.tableHeader.toArgb())
            builder.tableOddRowBackgroundColor(android.graphics.Color.TRANSPARENT)
            builder.tableEvenRowBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        return Markwon.builder(context)
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureTheme(builder: MarkwonTheme.Builder) {
                    builder
                        .linkColor(palette.link.toArgb())
                        .isLinkUnderlined(false)
                        .blockMargin(dp(10))
                        .blockQuoteColor(palette.blockQuote.toArgb())
                        .blockQuoteWidth(dp(3))
                        .codeTextColor(palette.codeText.toArgb())
                        .codeBackgroundColor(palette.codeBackground.toArgb())
                        .codeBlockTextColor(palette.codeText.toArgb())
                        .codeBlockBackgroundColor(palette.codeBackground.toArgb())
                        .codeBlockMargin(dp(6))
                        .codeTypeface(Typeface.MONOSPACE)
                        .codeBlockTypeface(Typeface.MONOSPACE)
                        .codeTextSize(fontSizePx.toInt())
                        .codeBlockTextSize(fontSizePx.toInt())
                        .headingBreakColor(palette.divider.toArgb())
                        .thematicBreakColor(palette.divider.toArgb())
                        .listItemColor(palette.link.toArgb())
                }
            })
            // JLatexMathPlugin 依赖 MarkwonInlineParserPlugin；必须显式注册（顺序在 LaTeX 插件之前）。
            .usePlugin(MarkwonInlineParserPlugin.create())
            .usePlugin(tablePlugin)
            .usePlugin(LinkifyPlugin.create())
            .usePlugin(latexPlugin)
            .build()
    }
}
