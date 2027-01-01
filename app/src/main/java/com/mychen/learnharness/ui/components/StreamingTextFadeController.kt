package com.mychen.learnharness.ui.components

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.os.SystemClock
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * 把 [StreamingFadeTracker] 的区间应用到 TextView 的 Spannable 上，并驱动淡入重绘。
 *
 * - 只通过 [StreamingFadeSpan] 修改文字绘制时的 alpha，不改变文本内容、长度、链接 span 或行高，
 *   因此淡入过程不需要重新解析 Markdown，也不会触发重新测量/布局；链接仍可点击，复制与无障碍读取到的文本不变。
 * - Markwon 每次 setMarkdown 都会生成新的 Spannable：文本刷新后必须重新调用 [onRendered]，
 *   控制器会把仍在进行的旧区间按“当前 alpha”重新挂到新文本上，避免旧内容瞬间跳回全不透明。
 * - 动画帧只更新 span alpha 并 invalidate；没有新文本时不会重新解析 Markdown。
 * - 已知限制：内联/块级 LaTeX 由 JLaTeXMath 以 Drawable 自绘，其颜色固定、不读取 TextPaint alpha，
 *   因此公式图像本身不做透明度淡入；同一区间内的普通文字、链接文字仍照常淡入。
 */
internal class StreamingFadeController(
    private val durationMs: Long = STREAMING_FADE_DURATION_MS,
    private val clock: () -> Long = { SystemClock.uptimeMillis() },
    /**
     * 是否由控制器启动帧动画；关闭时只立即应用当前 alpha，由调用方手动推进 [advanceTo]（测试用）。
     * 生产路径始终为 true。
     */
    private val autoAnimate: Boolean = true,
) {
    private val tracker = StreamingFadeTracker(durationMs)
    private var boundView: TextView? = null
    private var animator: ValueAnimator? = null
    private val detachListener = object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) = Unit

        override fun onViewDetachedFromWindow(v: View) {
            // 视图离开窗口（列表回收/页面退出）时立即收尾，避免回来时停在半透明状态。
            if (v === boundView) finishImmediately()
        }
    }

    /** 是否已跟踪某个视图的渲染文本（用于决定每次 update 是否继续维护基线）。 */
    val isTracking: Boolean get() = boundView != null && tracker.previousText != null

    /**
     * 文本写入 [view] 之后调用。
     *
     * @param previousPlainText 本次刷新前视图上已经显示的纯文本；null 表示视图首次挂载/首次渲染
     *                          （此时当前内容直接作为基线，不淡入，避免打开会话时整块闪白）。
     * @param plainText 本次刷新后的纯文本。
     * @param fadeNewContent 是否开启新内容淡入；false 时立即清除所有淡入 span。
     * @param nowMs 当前时间，默认取 uptimeMillis；测试可显式传入。
     */
    fun onRendered(
        view: TextView,
        previousPlainText: String?,
        plainText: String,
        fadeNewContent: Boolean,
        nowMs: Long = clock(),
    ) {
        if (boundView !== view) {
            detachBoundView(clearSpans = true)
            bind(view)
        }
        if (tracker.previousText == null) {
            if (previousPlainText == null) {
                // 首次渲染：已有内容作为基线，不整块淡入。
                tracker.onRendered(plainText, nowMs, fadeNewContent = false)
                stopAnimator()
                clearOwnedSpans(view)
                view.invalidate()
                return
            }
            // 之前未开启淡入，但视图上已有旧内容：旧内容作为基线，只有本次新增部分参与淡入。
            tracker.onRendered(previousPlainText, nowMs, fadeNewContent = false)
        }
        tracker.onRendered(plainText, nowMs, fadeNewContent)
        val active = tracker.advanceTo(nowMs)
        applySpans(view, active, nowMs)
        if (fadeNewContent && active.isNotEmpty()) {
            restartAnimator(nowMs)
        } else {
            stopAnimator()
        }
    }

    /**
     * 把当前淡入推进到 [nowMs]，刷新 span alpha 或移除已完成的 span。
     * 动画帧通过它更新；测试可配合 autoAnimate=false 手动推进时间。
     */
    internal fun advanceTo(nowMs: Long) {
        val view = boundView ?: return
        val active = tracker.advanceTo(nowMs)
        if (active.isEmpty()) {
            stopAnimator()
            clearOwnedSpans(view)
            view.invalidate()
            return
        }
        applySpans(view, active, nowMs)
    }

    /** 立刻结束所有淡入（所有文本恢复完全不透明），用于关闭淡入、离屏或释放。 */
    fun finishImmediately() {
        tracker.finishAll()
        stopAnimator()
        val view = boundView
        if (view != null) {
            clearOwnedSpans(view)
            view.invalidate()
        }
    }

    /** 释放视图与动画（Composable 离开组合时调用）。 */
    fun release() {
        detachBoundView(clearSpans = true)
        tracker.reset()
    }

    private fun bind(view: TextView) {
        boundView = view
        view.addOnAttachStateChangeListener(detachListener)
    }

    private fun detachBoundView(clearSpans: Boolean) {
        stopAnimator()
        val view = boundView
        boundView = null
        if (view != null) {
            view.removeOnAttachStateChangeListener(detachListener)
            if (clearSpans) {
                clearOwnedSpans(view)
                view.invalidate()
            }
        }
        tracker.reset()
    }

    private fun restartAnimator(nowMs: Long) {
        if (!autoAnimate) return
        stopAnimator()
        val active = tracker.activeRanges
        if (active.isEmpty()) return
        if (!ValueAnimator.areAnimatorsEnabled()) {
            // 系统关闭动画（无障碍/省电模式）：新内容直接完全不透明，不做透明度动画。
            finishImmediately()
            return
        }
        val remaining = active.maxOf { it.remainingMs(nowMs) }
        if (remaining <= 0L) {
            finishImmediately()
            return
        }
        val animation = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = remaining
            interpolator = LinearInterpolator()
            addUpdateListener { advanceTo(clock()) }
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false

                override fun onAnimationCancel(animation: Animator) {
                    cancelled = true
                }

                override fun onAnimationEnd(animation: Animator) {
                    if (cancelled || animator !== animation) return
                    animator = null
                    // 动画自然结束：即便时钟与帧时间有极小误差，也保证最终所有文本完全不透明。
                    tracker.finishAll()
                    val view = boundView
                    if (view != null) {
                        clearOwnedSpans(view)
                        view.invalidate()
                    }
                }
            })
        }
        animator = animation
        animation.start()
    }

    private fun stopAnimator() {
        val current = animator
        animator = null
        current?.cancel()
    }

    private fun applySpans(
        view: TextView,
        ranges: List<StreamingFadeRange>,
        nowMs: Long,
    ) {
        val spannable = spannableOf(view) ?: return
        removeOwnedSpans(spannable)
        val length = spannable.length
        for (range in ranges) {
            val start = range.start.coerceIn(0, length)
            val end = range.end.coerceIn(start, length)
            if (end <= start) continue
            spannable.setSpan(
                StreamingFadeSpan(range.alphaAt(nowMs)),
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
        view.invalidate()
    }

    /**
     * 正常情况下 Markwon 以 BufferType.SPANNABLE 写入文本，text 本身即可写 span；
     * 解析失败降级为纯文本等场景下若拿到不可变文本，则换成 SpannableString 副本（保留原有 span）。
     */
    private fun spannableOf(view: TextView): Spannable? {
        val current = view.text
        if (current is Spannable) return current
        return runCatching {
            val copy = SpannableString(current ?: "")
            view.setText(copy, TextView.BufferType.SPANNABLE)
            view.text as? Spannable
        }.getOrNull()
    }

    private fun removeOwnedSpans(spannable: Spannable) {
        if (spannable.length == 0) return
        for (span in spannable.getSpans(0, spannable.length, StreamingFadeSpan::class.java)) {
            spannable.removeSpan(span)
        }
    }

    private fun clearOwnedSpans(view: TextView) {
        val spannable = view.text as? Spannable ?: return
        removeOwnedSpans(spannable)
    }
}

/**
 * 给指定区间内的文字附加 alpha 乘数。
 *
 * 只做乘法（`ds.alpha * alpha`），不覆盖颜色：Markwon 的链接色/代码色等 span 设置的颜色不会被改动；
 * 本 span 在解析完成后追加，多数情况下在其后执行，因此链接文字也会随整体透明度淡入
 * （即使执行顺序不同，链接色与点击能力也不受影响）；淡入结束后移除恢复。
 */
internal class StreamingFadeSpan(var alpha: Float) : CharacterStyle() {
    override fun updateDrawState(tp: TextPaint) {
        val factor = alpha.coerceIn(0f, 1f)
        if (factor >= 1f) return
        tp.alpha = (tp.alpha * factor).roundToInt().coerceIn(0, 255)
    }
}
