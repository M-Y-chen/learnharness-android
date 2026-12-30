package com.mychen.learnharness.ui

import com.mychen.learnharness.domain.discover.DiscoverCard

/**
 * 「发现」页本机状态：收藏、个人发布与 AI 生成卡（仅本机，不随账号同步）。
 *
 * [aiCards] 最新的批次在前；[aiLoading] / [aiError] 是当前运行期生成状态；
 * [aiGeneratedAtMs] 上次成功生成时间（仅用于展示/调试，不参与界面倒计时）。
 */
data class DiscoverUiState(
    val favorites: Set<String> = emptySet(),
    val published: Set<String> = emptySet(),
    val aiCards: List<DiscoverCard> = emptyList(),
    val aiLoading: Boolean = false,
    val aiError: String? = null,
    val aiGeneratedAtMs: Long = 0L,
)
