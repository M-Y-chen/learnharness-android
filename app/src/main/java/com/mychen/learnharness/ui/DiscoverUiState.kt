package com.mychen.learnharness.ui

/** 「发现」页本机状态：收藏与个人发布（仅本机，不随账号同步）。 */
data class DiscoverUiState(
    val favorites: Set<String> = emptySet(),
    val published: Set<String> = emptySet(),
)
