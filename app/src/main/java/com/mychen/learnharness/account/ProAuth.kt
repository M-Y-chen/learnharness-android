package com.mychen.learnharness.account

import kotlinx.coroutines.flow.StateFlow

/**
 * ProManager 需要的登录态与认证调用能力；AccountManager 实现之。
 * 抽成接口便于用假账号/假服务测试 Pro 状态机。
 */
interface ProAuth {
    val account: StateFlow<AccountUiState>

    /** 带登录态的请求：自动处理 token 刷新与 401 重试（AccountManager.authed 的公开薄封装）。 */
    suspend fun <T> withAccessToken(call: suspend (String) -> ApiOutcome<T>): ApiOutcome<T>
}
