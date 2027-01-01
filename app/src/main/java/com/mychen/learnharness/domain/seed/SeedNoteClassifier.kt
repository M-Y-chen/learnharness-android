package com.mychen.learnharness.domain.seed

import com.mychen.learnharness.domain.discover.DiscoverCard
import kotlin.math.ln

/**
 * 1.9.5 自学记录归类：把未被种子点直接吸收的要点/复习条目归入最相近的学科（分野）。
 *
 * 离线、确定性、纯函数：
 *  - 用标题 + 正文，与当前可见种子点的标题、别名、简介、卡片标签/正文、星座名、学科名做
 *    字符二元组（中文）与英文/数字词（ASCII）的加权覆盖率匹配；
 *  - 词项按在当前可见种子点中的稀有度（IDF）加权，避免「学习」「方法」等常见词主导；
 *  - 学科分数 = 学科内最高分点 + 0.25 × 次高分点 + 学科名命中奖励；
 *  - 先选学科，再在该学科内按分数排序，返回可作为连线的相近种子点（分数 ≥ [LINK_THRESHOLD]）。
 *
 * 归类的目标是「不再另设自学记录/我的星团分区」：每个自学要点都落入当前可见的一个学科。
 * 没有明显文本匹配时仍回退到首个学科（分数 0、不连线），由调用方决定显示方式。
 * 纯通用栏目标题（如「常见易错点」「易错点总结」）不生成独立云图星点，仅保留在知识要点库。
 */
internal object SeedNoteClassifier {

    /** 自学要点与种子点建立「相近」连线的最低覆盖率分数。 */
    const val LINK_THRESHOLD = 0.07f

    /** 自学要点与同一学科内最多连接几个相近种子点（调用方还会限制为同一星座连通簇）。 */
    const val MAX_LINKS = 2

    /** 笔记标题/正文中出现学科名时的学科归属奖励。 */
    private const val FIELD_TITLE_BONUS = 0.12f

    /** 学科分数的次高分权重：让同一学科有多个相关点时略占优势。 */
    private const val SECOND_POINT_WEIGHT = 0.25f

    /** 学习主题关键词：避免「错题整理」「自学方法」等学习策略记录被扩科后的劳动/其他学科抢走。 */
    private const val LEARNING_HINT_BONUS = 0.13f
    private val LEARNING_HINT_TOKENS = listOf(
        "错题", "自学", "学习方法", "学习策略", "复习方法", "记忆方法",
        "元认知", "成长型思维", "间隔重复", "反思",
    )

    /** 候选侧最高词权重（标题/别名 = 3），用于把覆盖率分数归一到 0..1。 */
    private const val MAX_CANDIDATE_WEIGHT = 3f

    private val TOKEN_RE = Regex("[\\u3400-\\u9fff]+|[a-z0-9]+")

    /**
     * 纯通用栏目标题：不含具体主题的「常见易错点 / 易错点 / 常见错误 / 错题整理 / 注意事项」等。
     * 这些记录只保留在知识要点库，不在云图上单独成为星点，避免被误归入某个学科。
     * 含具体主题或方法步骤的标题（如「错题整理的三步法」「我的自学方法总结」）不会命中。
     */
    private val GENERIC_META_TITLE = Regex(
        "^(?:常见|高频|重点|典型|易混)?(?:易错|易混|错误|错题)(?:点|知识点|题|集|题集|集锦)?(?:(?:与|及|和)?(?:易混点|常见错误|注意事项))?(?:(?:总结|归纳|整理|梳理|辨析|分析|汇总|清单)(?:与|及|和)?)*$",
    )

    /** 虚词：含这些字的中文二元组多为噪声（如「的学」「己的」），不参与匹配。 */
    private val PARTICLES: Set<Char> = "的了是在和与也就都而及着把被让给对从向于为以之其".toSet()

    /** 极常见且无辨识度的二元组/词。 */
    private val STOP_WORDS: Set<String> = setOf(
        "我的", "你的", "这个", "那个", "一个", "可以", "就是", "不是", "没有",
        "我们", "你们", "他们", "自己", "什么", "怎么", "以及", "或者", "但是",
        "因为", "所以", "如果", "然后", "已经", "还是", "进行", "通过", "之后",
        "时候", "内容", "主题", "独立", "这些", "那些", "如何", "一些",
    )

    data class ScoredPoint(val point: SeedPoint, val score: Float)

    data class Classification(
        val cluster: SeedCluster,
        /** 仅包含归入学科内的点，按分数降序；同分保持种子点原有顺序。 */
        val ranked: List<ScoredPoint>,
        val fieldScore: Float,
    ) {
        /** 达到连线阈值的前 [MAX_LINKS] 个种子点 id。 */
        val linkedPointIds: List<String>
            get() = ranked.filter { it.score >= LINK_THRESHOLD }.take(MAX_LINKS).map { it.point.id }
    }

    /**
     * 归类一条自学要点。返回 null 仅当没有可见种子点/学科可用（调用方应走原云图回退）。
     */
    fun classify(
        title: String,
        content: String,
        points: List<SeedPoint>,
        clusters: List<SeedCluster>,
        cards: List<DiscoverCard>,
    ): Classification? {
        if (points.isEmpty() || clusters.isEmpty()) return null
        val clusterById = clusters.associateBy { it.id }
        val cardById = cards.associateBy { it.id }
        val validPoints = points.filter { it.clusterId in clusterById }
        if (validPoints.isEmpty()) return null

        val profiles = validPoints.map { point ->
            val cluster = clusterById.getValue(point.clusterId)
            val card = cardById[point.cardId]
            HashMap<String, Float>().apply {
                addWeighted(this, point.title, 3f)
                addWeighted(this, point.aliases.joinToString(" "), 3f)
                addWeighted(this, point.summary, 2f)
                addWeighted(this, card?.tags?.joinToString(" ").orEmpty(), 2.5f)
                addWeighted(this, card?.body.orEmpty(), 1f)
                addWeighted(this, point.constellationName, 1.5f)
                addWeighted(this, cluster.title, 1.5f)
            }
        }

        val documentFrequency = HashMap<String, Int>()
        for (profile in profiles) {
            for (token in profile.keys) documentFrequency[token] = (documentFrequency[token] ?: 0) + 1
        }
        val pointCount = validPoints.size
        fun idf(token: String): Float {
            val df = documentFrequency[token] ?: 0
            return (ln((pointCount + 1.0) / (df + 1.0)) + 1.0).toFloat()
        }

        val query = HashMap<String, Float>().apply {
            addWeighted(this, title, 3f)
            addWeighted(this, content, 1f)
        }
        val queryMass = query.entries.sumOf { (token, weight) -> weight.toDouble() * idf(token) }
        val rawScores = FloatArray(validPoints.size) { index ->
            if (queryMass <= 0.0) {
                0f
            } else {
                var matched = 0.0
                for ((token, queryWeight) in query) {
                    val candidateWeight = profiles[index][token] ?: continue
                    matched += queryWeight.toDouble() * candidateWeight * idf(token)
                }
                (matched / (MAX_CANDIDATE_WEIGHT * queryMass)).toFloat()
            }
        }

        val normalizedNote = normalizeForField("$title $content")
        var bestCluster = clusters.first()
        var bestFieldScore = Float.NEGATIVE_INFINITY
        for (cluster in clusters) {
            val indices = validPoints.indices.filter { validPoints[it].clusterId == cluster.id }
            if (indices.isEmpty()) continue
            val sortedScores = indices.map { rawScores[it] }.sortedDescending()
            val label = normalizeForField(cluster.title)
            val bonus = if (label.length >= 2 && normalizedNote.contains(label)) FIELD_TITLE_BONUS else 0f
            // 内容 v4 扩到全科后，「错题/自学/反思」类记录与劳动、其他学科的字面重合变多；
            // 学习与心理学科额外识别学习策略关键词（只加学科分，不改点级排序/连线）。
            val learningHint = if (cluster.id.endsWith("-learning") && LEARNING_HINT_TOKENS.any { normalizedNote.contains(it) }) {
                LEARNING_HINT_BONUS
            } else {
                0f
            }
            val fieldScore = sortedScores[0] +
                SECOND_POINT_WEIGHT * (sortedScores.getOrNull(1) ?: 0f) +
                bonus + learningHint
            // 只有严格更高才替换：同分保持目录顺序，结果稳定。
            if (fieldScore > bestFieldScore) {
                bestFieldScore = fieldScore
                bestCluster = cluster
            }
        }

        val ranked = validPoints.indices
            .filter { validPoints[it].clusterId == bestCluster.id }
            .map { ScoredPoint(validPoints[it], rawScores[it]) }
            .sortedByDescending { it.score }
        return Classification(
            cluster = bestCluster,
            ranked = ranked,
            fieldScore = bestFieldScore,
        )
    }

    /** 是否为不应在云图单独出现的纯通用栏目标题（仍保留在原知识要点库中）。 */
    fun isGenericMetaTitle(title: String): Boolean = GENERIC_META_TITLE.matches(normalizeForField(title))

    /** 归一化文本：小写并只保留文字/数字，用于判断学科名是否出现在笔记中。 */
    internal fun normalizeForField(text: String): String =
        text.lowercase().filter { it.isLetterOrDigit() }

    /** 中文按字符二元组、英文/数字按整词切分；过滤虚词与停用词。 */
    internal fun tokenize(text: String): List<String> {
        val tokens = ArrayList<String>()
        for (match in TOKEN_RE.findAll(text.lowercase())) {
            val segment = match.value
            val first = segment.first()
            if (first in '\u3400'..'\u9fff') {
                if (segment.length == 1) {
                    if (segment !in STOP_WORDS) tokens += segment
                    continue
                }
                for (i in 0 until segment.length - 1) {
                    val token = segment.substring(i, i + 2)
                    if (token[0] in PARTICLES || token[1] in PARTICLES) continue
                    if (token !in STOP_WORDS) tokens += token
                }
            } else if (segment.length >= 2 && segment !in STOP_WORDS) {
                tokens += segment
            }
        }
        return tokens
    }

    private fun addWeighted(target: HashMap<String, Float>, text: String, weight: Float) {
        if (text.isBlank()) return
        for (token in tokenize(text)) {
            val current = target[token]
            if (current == null || weight > current) target[token] = weight
        }
    }
}
