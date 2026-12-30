package com.mychen.learnharness.domain.discover

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 「发现」内置知识卡的数据模型。
 *
 * 内容库由 App 内置（离线可用、无需请求模型）；每张卡是一幅原创插图 + 一段
 * 基础知识点文字。卡片可收藏/发布（本机状态）与系统分享；内置卡推荐只在本机完成。
 *
 * 插图由 `res/drawable-nodpi/discover_<art.key>.png` 提供（原创程序化矢量风格绘图），
 * 同一幅插图可在多张同主题卡片间复用。
 *
 * 1.9.0-preview 起还支持 **AI 生成卡**（[DiscoverCard.isAi] = true）：文字由当前老师
 * 根据知识云图生成，插图仍从同一套原创插图库中匹配；AI 卡只保存在本机，可收藏/发布/删除。
 */
@Serializable
enum class DiscoverCategory(val id: String, val label: String) {
    @SerialName("math")
    MATH("math", "数学"),

    @SerialName("physics")
    PHYSICS("physics", "物理"),

    @SerialName("biology")
    BIOLOGY("biology", "生物"),

    @SerialName("chemistry")
    CHEMISTRY("chemistry", "化学"),

    @SerialName("earth")
    EARTH("earth", "天文与地球"),

    @SerialName("economics")
    ECONOMICS("economics", "经济与决策"),

    @SerialName("learning")
    LEARNING("learning", "学习与心理"),

    @SerialName("tech")
    TECH("tech", "计算机与逻辑"),
    ;

    companion object {
        fun fromId(id: String?): DiscoverCategory? = entries.firstOrNull { it.id == id }
    }
}

/** 卡片深度：用于按当前出题难度做轻量偏好（基础/标准偏基础，挑战偏进阶）。 */
@Serializable
enum class DiscoverLevel(val label: String) {
    @SerialName("basic")
    BASIC("基础"),

    @SerialName("advanced")
    ADVANCED("进阶"),
}

/**
 * 原创插图键。UI 层把每个键映射到 `R.drawable.discover_<key>`；
 * 资源位于 `res/drawable-nodpi/`，由同一套视觉规范生成。
 */
@Serializable
enum class DiscoverArt(val key: String) {
    @SerialName("probability")
    PROBABILITY("probability"),

    @SerialName("triangle")
    TRIANGLE("triangle"),

    @SerialName("growth")
    GROWTH("growth"),

    @SerialName("force")
    FORCE("force"),

    @SerialName("wave")
    WAVE("wave"),

    @SerialName("leaf")
    LEAF("leaf"),

    @SerialName("cell")
    CELL("cell"),

    @SerialName("dna")
    DNA("dna"),

    @SerialName("atom")
    ATOM("atom"),

    @SerialName("flask")
    FLASK("flask"),

    @SerialName("periodic")
    PERIODIC("periodic"),

    @SerialName("moon")
    MOON("moon"),

    @SerialName("earth")
    EARTH("earth"),

    @SerialName("water")
    WATER("water"),

    @SerialName("balance")
    BALANCE("balance"),

    @SerialName("supply")
    SUPPLY("supply"),

    @SerialName("memory")
    MEMORY("memory"),

    @SerialName("focus")
    FOCUS("focus"),

    @SerialName("binary")
    BINARY("binary"),

    @SerialName("logic")
    LOGIC("logic"),
}

@Serializable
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
    /** true = AI 根据云图生成的发现卡（本机保存，带「AI」标记）；false = 内置基础卡。 */
    val isAi: Boolean = false,
)
