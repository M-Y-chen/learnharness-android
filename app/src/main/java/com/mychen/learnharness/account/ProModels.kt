package com.mychen.learnharness.account

import kotlinx.serialization.Serializable

/** Pro 计划限额（每月/每 30 天周期）。字段名与 pro-account / pro-llm 契约一致。 */
@Serializable
data class ProLimits(
    val inputTokens: Long = 0,
    val outputTokens: Long = 0,
    val requests: Int = 0,
)

@Serializable
data class ProUsage(
    val inputTokens: Long = 0,
    val outputTokens: Long = 0,
    val cachedTokens: Long = 0,
    val requests: Int = 0,
)

/** `pro-account` 的状态响应（兑换/签发凭证时额外带 `issuedToken`）。 */
@Serializable
data class ProStatus(
    val active: Boolean = false,
    val plan: String? = null,
    val planName: String? = null,
    val priceCny: Double? = null,
    val activeUntil: String? = null,
    val activeUntilMs: Long? = null,
    val periodStart: String? = null,
    val periodStartMs: Long? = null,
    val periodEnd: String? = null,
    val periodEndMs: Long? = null,
    val limits: ProLimits = ProLimits(),
    val usage: ProUsage = ProUsage(),
    val remaining: ProLimits = ProLimits(),
    val hasToken: Boolean = false,
    val issuedToken: String? = null,
    val message: String? = null,
)

/** 设置页「理阶 Pro」区域的 UI 状态。 */
data class ProUiState(
    val available: Boolean = false,
    val signedIn: Boolean = false,
    val busy: Boolean = false,
    val loaded: Boolean = false,
    val active: Boolean = false,
    val plan: String? = null,
    val planName: String = "理阶 Pro",
    val priceCny: Double? = null,
    val activeUntilMs: Long? = null,
    val limits: ProLimits = ProLimits(),
    val usage: ProUsage = ProUsage(),
    val remaining: ProLimits = ProLimits(),
    val hasToken: Boolean = false,
    /** 本机 ProStore 是否保存了 Pro 凭证（用于识别同步/旧数据带来的 Pro 设置但尚无本机凭证）。 */
    val hasLocalToken: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
)
