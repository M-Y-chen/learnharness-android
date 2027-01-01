package com.mychen.learnharness.domain.seed

/**
 * 种子点「标题自动匹配」：把用户自己学出来的知识要点/复习条目标题，匹配到种子知识点。
 *
 * 规则（保守，避免误匹配）：
 *  1. 规范化（去空白、标点、统一大小写）后，与种子点的标题或别名**完全相同** → 命中；
 *  2. 否则，若某标题/别名长度 ≥ 3，且被笔记标题包含 → 命中（如「贝叶斯定理应用」包含「贝叶斯定理」）；
 *  3. 命中的候选多个时，取匹配键更长的；仍并列时按传入顺序（目录顺序）取先者。
 * 只做字符串匹配，不做语义推断；不匹配的要点保持为「我的星团」里的中性白星。
 */
object SeedTitleMatcher {

    private val STRIP = Regex("[\\s\\u3000·•,，。.、:：;；!！?？'\"“”‘’（）()【】\\[\\]《》<>〈〉—\\-_/\\\\|~～]+")

    internal fun normalize(text: String): String =
        text.trim().lowercase().replace(STRIP, "")

    private fun keysOf(point: SeedPoint): List<String> =
        (listOf(point.title) + point.aliases).map { normalize(it) }.filter { it.isNotEmpty() }.distinct()

    /** 在候选种子点中查找与 [title] 匹配的点；无命中返回 null。 */
    fun match(title: String, candidates: List<SeedPoint>): SeedPoint? {
        val note = normalize(title)
        if (note.isEmpty()) return null
        var best: SeedPoint? = null
        var bestLen = -1
        var bestExact = false
        for (point in candidates) {
            for (key in keysOf(point)) {
                val exact = note == key
                val contains = !exact && key.length >= 3 && note.contains(key)
                if (!exact && !contains) continue
                val len = key.length
                if (exact && !bestExact) {
                    best = point
                    bestLen = len
                    bestExact = true
                } else if (exact == bestExact && len > bestLen) {
                    best = point
                    bestLen = len
                    if (exact) bestExact = true
                }
            }
        }
        return best
    }
}
