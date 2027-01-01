package com.mychen.learnharness.ui.components

/**
 * 流式新增文本的淡入时长（毫秒）：落在 180–260ms 区间，只影响新到达内容的透明度，
 * 不延迟文本上屏（新内容立即参与布局，只是从透明渐变到不透明）。
 */
internal const val STREAMING_FADE_DURATION_MS = 220L

/**
 * 两段文本的公共前缀长度（按 UTF-16 代码单元比较）。
 *
 * 流式渲染时上一次的纯文本几乎总是本次纯文本的前缀；这里只返回长度，避免为每个分片再分配前缀字符串。
 */
internal fun commonPrefixLength(previous: String, current: String): Int {
    val limit = minOf(previous.length, current.length)
    var index = 0
    while (index < limit && previous[index] == current[index]) index++
    return index
}

/**
 * 一条正在淡入的可见文本区间：[start, end) 是当前渲染纯文本中的下标（UTF-16）。
 *
 * [startedAtMs] 只在区间第一次出现时确定；后续分片到达时保留原值，因此已经淡到一半的旧内容会从当前
 * alpha 继续淡完，而不会跳回全不透明，也不会重新从 0 开始。
 */
internal data class StreamingFadeRange(
    val start: Int,
    val end: Int,
    val startedAtMs: Long,
    val durationMs: Long = STREAMING_FADE_DURATION_MS,
) {
    val length: Int get() = end - start

    /** 在 [nowMs] 时的淡入进度：0 表示刚出现（全透明），1 表示已完全不透明。 */
    fun alphaAt(nowMs: Long): Float {
        if (end <= start || durationMs <= 0L) return 1f
        val elapsed = (nowMs - startedAtMs).coerceAtLeast(0L)
        return (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }

    fun isFinishedAt(nowMs: Long): Boolean = alphaAt(nowMs) >= 1f

    /** 距离淡入结束还剩多少毫秒（用于安排下一段动画只跑到最后一个区间结束）。 */
    fun remainingMs(nowMs: Long): Long = (startedAtMs + durationMs - nowMs).coerceAtLeast(0L)
}

/**
 * 流式淡入的纯逻辑状态机（不依赖 Android，便于 JVM 单测）。
 *
 * 约定：
 * - [onRendered] 在每次渲染后调用，传入上一次与本次渲染出的**纯文本**；
 * - 只把公共前缀之后的新增后缀作为新的淡入区间，旧内容保持不透明；
 * - 已经开始的淡入区间保留 startedAtMs 与当前 alpha：流式分片在上一段淡入未结束时到达，旧内容不会跳回全不透明；
 * - 文本缩短、重排（公共前缀之后的内容改变）或清空时，越界的旧区间会被裁剪/丢弃；
 * - 首次渲染或首次进入淡入模式时，视图上已经显示的内容作为基线，不整块淡入（避免打开会话/切换消息时闪白）；
 * - “整块替换”（旧内容非空且公共前缀为 0）按重排/复用处理，不把整段新内容重新淡入一遍。
 */
internal class StreamingFadeTracker(
    private val durationMs: Long = STREAMING_FADE_DURATION_MS,
) {
    private var lastRenderedText: String? = null
    private val active = ArrayList<StreamingFadeRange>()

    /** 上一次渲染的纯文本；null 表示尚未建立基线。 */
    val previousText: String? get() = lastRenderedText

    /** 当前仍在淡入的区间快照（按 start 升序、互不重叠、相邻且起点相同的区间已合并）。 */
    val activeRanges: List<StreamingFadeRange> get() = active.toList()

    val isAnimating: Boolean get() = active.isNotEmpty()

    /**
     * 用本次渲染出的纯文本推进状态。
     *
     * @param plainText 本次渲染后的纯文本（Markwon 解析后的可见文本）。
     * @param nowMs 当前时间（uptimeMillis；测试可显式注入）。
     * @param fadeNewContent false 时立即结束淡入（所有内容不透明），但仍更新基线。
     * @return 本次新增并参与淡入的区间（若与相邻同起点区间合并，返回合并后的区间）；没有新增则为 null。
     */
    fun onRendered(
        plainText: String,
        nowMs: Long,
        fadeNewContent: Boolean = true,
    ): StreamingFadeRange? {
        val previous = lastRenderedText
        lastRenderedText = plainText
        if (!fadeNewContent || previous == null) {
            active.clear()
            return null
        }
        if (previous == plainText) {
            // 文本没变（例如主题/字号/maxLines 变化导致重新解析）：保留正在进行的淡入。
            pruneFinished(nowMs)
            return null
        }

        val prefix = commonPrefixLength(previous, plainText)
        // 旧淡入区间只在公共前缀内继续有效；超出公共前缀的部分已被本次渲染替换或删除。
        // 公共前缀落在旧区间中间时裁剪 end，保留前缀内尚未淡完的部分继续从当前 alpha 淡完。
        val kept = ArrayList<StreamingFadeRange>(active.size + 1)
        for (range in active) {
            if (range.start >= prefix) continue
            val end = minOf(range.end, prefix)
            if (end > range.start) kept.add(range.copy(end = end))
        }
        active.clear()
        active.addAll(kept)
        pruneFinished(nowMs)

        // 整块内容被替换（旧内容非空且公共前缀为 0）通常意味着重排或视图复用：
        // 不把整段新内容重新淡入，否则已经显示过的整块内容会再次闪白。
        val looksLikeAppend = previous.isEmpty() || prefix > 0
        if (!looksLikeAppend || prefix >= plainText.length) {
            normalize()
            return null
        }

        val added = StreamingFadeRange(
            start = prefix,
            end = plainText.length,
            startedAtMs = nowMs,
            durationMs = durationMs,
        )
        active.add(added)
        normalize()
        return active.firstOrNull { it.start <= added.start && it.end >= added.end } ?: added
    }

    /**
     * 推进到 [nowMs]：移除已完成的区间，返回当前仍活动的区间（按 start 升序）。
     * 动画帧与测试都通过此方法读取当前进度。
     */
    fun advanceTo(nowMs: Long): List<StreamingFadeRange> {
        pruneFinished(nowMs)
        normalize()
        return active.toList()
    }

    /** 立刻结束所有淡入（关闭淡入、视图离屏等）；不清空基线，下一次追加仍可继续淡入。 */
    fun finishAll() {
        active.clear()
    }

    /** 重置基线与活动区间（视图重建、组件释放时调用）。 */
    fun reset() {
        active.clear()
        lastRenderedText = null
    }

    private fun pruneFinished(nowMs: Long) {
        active.removeAll { it.isFinishedAt(nowMs) }
    }

    /** 排序、去掉空区间、合并相邻且起始时间相同的区间，保持“按 start 升序且互不重叠”的不变量。 */
    private fun normalize() {
        active.sortBy { it.start }
        val merged = ArrayList<StreamingFadeRange>(active.size)
        for (range in active) {
            if (range.start < 0 || range.end <= range.start) continue
            val last = merged.lastOrNull()
            if (last != null && range.start < last.end) {
                // 正常流程不会重叠（旧区间已裁剪到公共前缀内）；若历史状态异常，保留先出现的旧区间并裁掉重叠部分。
                val start = last.end
                if (range.end <= start) continue
                val clipped = range.copy(start = start)
                if (
                    last.startedAtMs == clipped.startedAtMs &&
                    last.durationMs == clipped.durationMs
                ) {
                    merged[merged.lastIndex] = last.copy(end = clipped.end)
                } else {
                    merged.add(clipped)
                }
                continue
            }
            if (
                last != null &&
                last.end == range.start &&
                last.startedAtMs == range.startedAtMs &&
                last.durationMs == range.durationMs
            ) {
                merged[merged.lastIndex] = last.copy(end = range.end)
            } else {
                merged.add(range)
            }
        }
        active.clear()
        active.addAll(merged)
    }
}
