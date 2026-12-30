package com.mychen.learnharness.domain.discover

/** 个人发布/分享用的纯文本（不依赖 Android，便于单测）。 */
object DiscoverShare {
    fun text(card: DiscoverCard): String = buildString {
        append("【发现】").append(card.title.trim()).append("\n\n")
        append(card.summary.trim()).append("\n\n")
        append(card.body.trim()).append("\n\n")
        append("——来自理阶 App「发现」")
    }

    fun subject(card: DiscoverCard): String = "理阶 · 发现：${card.title.trim()}"
}
