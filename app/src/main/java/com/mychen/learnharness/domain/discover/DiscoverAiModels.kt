package com.mychen.learnharness.domain.discover

import kotlinx.serialization.Serializable

/**
 * 「发现」AI 生成状态的本机快照（保存在 `qingxue_discover`，不参与账号同步）。
 *
 * - [cards]：已生成的 AI 知识卡，最新一批在前；同时用于「AI 推荐」与收藏/发布筛选。
 * - [generatedAtMs]：上次**成功**生成的时间；用于 24 小时自动刷新。
 * - [contextSignature]：上次成功生成时「云图 + 收藏/发布 + 最近学习 + 难度」的签名；
 *   上下文变化时进入发现会自动生成新一批。**不包含**临时方向，也不包含 AI 卡自身。
 * - [direction]：上次生成时用户填写的一次性方向（仅作记录，不参与自动触发）。
 * - [lastAttemptAtMs] / [lastAttemptSignature] / [lastAttemptFailed]：失败重试冷却用；
 *   同一上下文自动失败后 10 分钟内不重复自动请求（手动换一批不受限制）。
 */
@Serializable
data class DiscoverAiSnapshot(
    val cards: List<DiscoverCard> = emptyList(),
    val generatedAtMs: Long = 0L,
    val contextSignature: String = "",
    val direction: String? = null,
    val lastAttemptAtMs: Long = 0L,
    val lastAttemptSignature: String = "",
    val lastAttemptFailed: Boolean = false,
)
