package com.mychen.learnharness.domain.discover

/**
 * 「发现」内置知识卡的数据模型。
 *
 * 内容库由 App 内置（离线可用、无需请求模型）；每张卡是一幅原创插图 + 一段
 * 基础知识点文字。卡片可收藏/发布（本机状态）与系统分享；推荐只在本机完成。
 *
 * 插图由 `res/drawable-nodpi/discover_<art.key>.png` 提供（原创程序化矢量风格绘图），
 * 同一幅插图可在多张同主题卡片间复用。
 */
enum class DiscoverCategory(val id: String, val label: String) {
    MATH("math", "数学"),
    PHYSICS("physics", "物理"),
    BIOLOGY("biology", "生物"),
    CHEMISTRY("chemistry", "化学"),
    EARTH("earth", "天文与地球"),
    ECONOMICS("economics", "经济与决策"),
    LEARNING("learning", "学习与心理"),
    TECH("tech", "计算机与逻辑"),
    ;

    companion object {
        fun fromId(id: String?): DiscoverCategory? = entries.firstOrNull { it.id == id }
    }
}

/** 卡片深度：用于按当前出题难度做轻量偏好（基础/标准偏基础，挑战偏进阶）。 */
enum class DiscoverLevel(val label: String) {
    BASIC("基础"),
    ADVANCED("进阶"),
}

/**
 * 原创插图键。UI 层把每个键映射到 `R.drawable.discover_<key>`；
 * 资源位于 `res/drawable-nodpi/`，由同一套视觉规范生成。
 */
enum class DiscoverArt(val key: String) {
    PROBABILITY("probability"),
    TRIANGLE("triangle"),
    GROWTH("growth"),
    FORCE("force"),
    WAVE("wave"),
    LEAF("leaf"),
    CELL("cell"),
    DNA("dna"),
    ATOM("atom"),
    FLASK("flask"),
    PERIODIC("periodic"),
    MOON("moon"),
    EARTH("earth"),
    WATER("water"),
    BALANCE("balance"),
    SUPPLY("supply"),
    MEMORY("memory"),
    FOCUS("focus"),
    BINARY("binary"),
    LOGIC("logic"),
}

data class DiscoverCard(
    /** 稳定 id（kebab-case，如 math-bayes）；收藏/发布/推荐去重都用它。 */
    val id: String,
    val title: String,
    /** 卡片上的一行导语（约 18–32 个汉字）。 */
    val summary: String,
    /** 详情正文（2–4 段短文本，可用换行分段；纯文本，不用 Markdown 语法）。 */
    val body: String,
    val category: DiscoverCategory,
    val level: DiscoverLevel,
    /** 推荐匹配用的关键词（中文，2–6 字较佳）；也可用于展示。 */
    val tags: List<String>,
    val art: DiscoverArt,
    val readMinutes: Int = 1,
)
