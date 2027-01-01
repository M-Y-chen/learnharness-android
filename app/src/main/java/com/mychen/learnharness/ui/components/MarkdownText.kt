package com.mychen.learnharness.ui.components

import android.content.Context
import android.graphics.Typeface
import android.os.SystemClock
import android.text.Layout
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
 * - 流式更新时对文本做约 100ms 的节流，避免每个 token 都重新解析；非流式内容首帧立即渲染。
 * - 可选 [fadeNewContent] 为 true 时，只对每次刷新后新追加的可见文本做约 220ms 淡入，旧内容保持不透明；
 *   默认 false，静态内容渲染与原先一致。页面可在消息处于 streaming 状态时传入 true，流结束改回 false
 *   （会立即清除未完成的淡入，最终内容完全不透明）。
 * - 可选 [maxLines] 用于列表里的公式/ Markdown 简介预览（超出时以省略号截断），不改变正文渲染。
 * - 解析失败时自动降级为纯文本，不崩溃。
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = 16.sp,
    lineHeightMultiplier: Float = 1.35f,
    throttleMs: Long = 100L,
    linksClickable: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    fadeNewContent: Boolean = false,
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
    val fadeController = remember { StreamingFadeController() }
    DisposableEffect(fadeController) {
        onDispose { fadeController.release() }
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
                this.maxLines = maxLines
                ellipsize = if (maxLines != Int.MAX_VALUE) TextUtils.TruncateAt.END else null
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
            textView.maxLines = maxLines
            textView.ellipsize = if (maxLines != Int.MAX_VALUE) TextUtils.TruncateAt.END else null
            if (fadeNewContent) {
                // 流式追加时改用贪心换行：新分片不会让前面的行重新断行（高质量断行会为整段重新找最优断点），
                // 减少“每出现一行整段重排”的跳动。只在流式场景启用，静态内容保持系统默认断行；
                // 流结束后不切回，避免流结束那一刻再发生一次断行变化。
                if (textView.breakStrategy != Layout.BREAK_STRATEGY_SIMPLE) {
                    textView.breakStrategy = Layout.BREAK_STRATEGY_SIMPLE
                }
                if (textView.hyphenationFrequency != Layout.HYPHENATION_FREQUENCY_NONE) {
                    textView.hyphenationFrequency = Layout.HYPHENATION_FREQUENCY_NONE
                }
            }
            val wasRendered = textView.tag is RenderKey
            val fadeActive = fadeNewContent || fadeController.isTracking
            // setMarkdown 会替换整段 Spannable；在替换前记下旧纯文本，仅用于“静态 → 首次流式淡入”时建立基线。
            val previousPlain = if (fadeActive && wasRendered) textView.text?.toString().orEmpty() else null
            val key = RenderKey(displayText, palette, textColorArgb, fontSizePx, maxLines)
            if (textView.tag != key) {
                textView.tag = key
                // Markwon ext-latex only recognises $$...$$ for inline math, while
                // the shared teaching prompts (and the upstream LearnHarness desktop) use
                // single-dollar $...$ inline formulas. Normalise those here
                // without touching fenced blocks, inline code or currency.
                val rendered = normalizeInlineLatex(displayText)
                runCatching { markwon.setMarkdown(textView, rendered) }
                    .onFailure {
                        if (fadeActive) {
                            // 淡入需要可写 span 的 Spannable；降级纯文本时也保留 SPANNABLE 缓冲区。
                            textView.setText(displayText, TextView.BufferType.SPANNABLE)
                        } else {
                            textView.text = displayText
                        }
                    }
            }
            if (fadeActive) {
                val plainText = textView.text?.toString().orEmpty()
                fadeController.onRendered(
                    view = textView,
                    previousPlainText = if (wasRendered) previousPlain else null,
                    plainText = plainText,
                    fadeNewContent = fadeNewContent,
                )
                if (!fadeNewContent) {
                    // 流结束后释放基线纯文本（避免已完成消息长期多留一份渲染文本副本）；
                    // 若同一消息再次进入流式，下一次 update 会用替换前的旧文本重新建立基线。
                    fadeController.release()
                }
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
    val maxLines: Int,
)

/**
 * Convert LaTeX bracket delimiters that models commonly emit into the
 * `$$...$$` form understood by Markwon's JLaTeXMathPlugin:
 *
 * - inline `\(...\)` → `$$...$$` (only when closed on the same line, so an
 *   unclosed delimiter arriving mid-stream is left untouched);
 * - display `\[...\]` → `$$...$$` (may span lines; `$$` is then on its own
 *   lines just like the original display delimiters).
 *
 * Fenced code blocks, inline code spans, escaped backslashes and existing
 * `$...$` / `$$...$$` math are copied verbatim, so code samples and formulas
 * already written with dollar delimiters are not rewritten. A backslash
 * followed by other characters (`\rho`, `\frac`, `\\`, ...) is copied as-is.
 */
internal fun normalizeBracketLatex(markdown: String): String {
    if (!markdown.contains("\\(") && !markdown.contains("\\[")) return markdown
    val out = StringBuilder(markdown.length + 16)
    var i = 0
    var atLineStart = true
    var fenceChar: Char? = null
    var fenceLength = 0
    while (i < markdown.length) {
        if (atLineStart) {
            val lineEnd = markdown.indexOf('\n', i).let { if (it < 0) markdown.length else it }
            val line = markdown.substring(i, lineEnd)
            val trimmed = line.trimStart()
            val run = trimmed.takeWhile { it == '`' || it == '~' }
            if (fenceChar == null) {
                if (run.length >= 3) {
                    fenceChar = run[0]
                    fenceLength = run.length
                    out.append(line)
                    i = lineEnd
                    if (i < markdown.length) {
                        out.append('\n')
                        i++
                    }
                    atLineStart = true
                    continue
                }
            } else {
                out.append(line)
                if (run.length >= 3 && run[0] == fenceChar && run.length >= fenceLength && trimmed.drop(run.length).isBlank()) {
                    fenceChar = null
                    fenceLength = 0
                }
                i = lineEnd
                if (i < markdown.length) {
                    out.append('\n')
                    i++
                }
                atLineStart = true
                continue
            }
            atLineStart = false
        }
        val c = markdown[i]
        if (c == '\n') {
            out.append(c)
            i++
            atLineStart = true
            continue
        }
        if (c == '`') {
            // Inline code span: copy through the matching backtick run on this line unchanged.
            val lineEnd = markdown.indexOf('\n', i).let { if (it < 0) markdown.length else it }
            var end = i
            while (end < lineEnd && markdown[end] == '`') end++
            val fence = markdown.substring(i, end)
            val close = markdown.indexOf(fence, end)
            if (close in end until lineEnd) {
                out.append(markdown, i, close + fence.length)
                i = close + fence.length
            } else {
                out.append(markdown, i, end)
                i = end
            }
            continue
        }
        if (c == '$') {
            // Existing dollar math: copy verbatim so bracket delimiters inside it are not rewritten.
            if (i + 1 < markdown.length && markdown[i + 1] == '$') {
                val close = markdown.indexOf("$$", i + 2)
                if (close >= 0) {
                    out.append(markdown, i, close + 2)
                    i = close + 2
                } else {
                    out.append(markdown, i, markdown.length)
                    i = markdown.length
                }
                continue
            }
            val lineEnd = markdown.indexOf('\n', i).let { if (it < 0) markdown.length else it }
            var j = i + 1
            var close = -1
            while (j < lineEnd) {
                if (markdown[j] == '$' && markdown[j - 1] != '\\' && (j + 1 >= markdown.length || markdown[j + 1] != '$')) {
                    val content = markdown.substring(i + 1, j)
                    if (content.isNotEmpty() && !content.first().isWhitespace() && !content.last().isWhitespace()) {
                        close = j
                        break
                    }
                }
                j++
            }
            if (close > 0) {
                out.append(markdown, i, close + 1)
                i = close + 1
                continue
            }
            out.append(c)
            i++
            continue
        }
        if (c == '\\' && i + 1 < markdown.length) {
            when (markdown[i + 1]) {
                '(' -> {
                    val close = findInlineLatexClose(markdown, i + 2)
                    if (close >= 0) {
                        out.append("$$").append(markdown, i + 2, close).append("$$")
                        i = close + 2
                    } else {
                        out.append(markdown, i, i + 2)
                        i += 2
                    }
                    continue
                }
                '[' -> {
                    val close = findDisplayLatexClose(markdown, i + 2)
                    if (close >= 0) {
                        out.append("$$").append(markdown, i + 2, close).append("$$")
                        i = close + 2
                    } else {
                        out.append(markdown, i, i + 2)
                        i += 2
                    }
                    continue
                }
                else -> {
                    out.append(markdown, i, i + 2)
                    i += 2
                    continue
                }
            }
        }
        out.append(c)
        i++
    }
    return out.toString()
}

/** Closing `\)` for an inline `\(...\)`, restricted to the current line; `\\` is an escaped backslash. */
private fun findInlineLatexClose(text: String, from: Int): Int {
    var j = from
    while (j < text.length) {
        val c = text[j]
        if (c == '\n') return -1
        if (c == '\\') {
            if (j + 1 >= text.length) return -1
            val next = text[j + 1]
            if (next == ')') return j
            if (next == '\n') return -1
            j += 2
        } else {
            j++
        }
    }
    return -1
}

/** Closing `\]` for a display `\[...\]`; may span lines, and `\\` is an escaped backslash. */
private fun findDisplayLatexClose(text: String, from: Int): Int {
    var j = from
    while (j + 1 < text.length) {
        if (text[j] == '\\') {
            if (text[j + 1] == ']') return j
            j += 2
        } else {
            j++
        }
    }
    return -1
}

/**
 * Convert single-dollar inline LaTeX `$...$` to the `$$...$$` form that
 * Markwon's JLaTeXMathPlugin inline processor understands. Bracket delimiters
 * `\(...\)` / `\[...\]` are normalised first via [normalizeBracketLatex].
 * Fenced code blocks, inline code spans, display math (`$$...$$`) and escaped
 * dollars are copied verbatim. A pair only matches when its content starts and
 * ends with non-whitespace, and neither side is adjacent to another `$` (so
 * ordinary currency like "$5 and $10" is left alone).
 */
internal fun normalizeInlineLatex(markdown: String): String {
    val prepared = normalizeBracketLatex(markdown)
    val lines = prepared.split("\n")
    val out = StringBuilder(prepared.length + 16)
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
