package com.mychen.learnharness.account

import kotlinx.serialization.Serializable

/**
 * 已登录用户的认证信息。仅 [AuthSession] 会被安全存储（Keystore 包装）；密码从不保存。
 * user.displayName 来自 Supabase Auth 的 user_metadata.display_name；展示以 profiles.display_name 为准。
 */
@Serializable
data class AuthUser(
    val id: String,
    val email: String = "",
    val displayName: String? = null,
) {
    val displayLabel: String
        get() = displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: email.substringBefore('@').takeIf { it.isNotBlank() }
            ?: "用户"
}

@Serializable
data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMs: Long,
    val user: AuthUser,
)

/** public.profiles 的一行（RLS 只允许读本人）。 */
data class UserProfile(
    val id: String,
    val email: String = "",
    val displayName: String = "",
)

/** 本机现有数据的摘要，用于首次登录「合并本机数据并登录？」/ 切换账号确认。 */
data class LocalDataSummary(
    val sessions: Int = 0,
    val notes: Int = 0,
    val settingsSaved: Boolean = false,
    /** 本地复习队列条目数（review/state.json）。 */
    val reviewItems: Int = 0,
    /** 是否保存过复习/出题设置（review/state.json settingsSavedAt > 0）。 */
    val reviewSettingsSaved: Boolean = false,
) {
    val hasLocalData: Boolean
        get() = sessions > 0 || notes > 0 || settingsSaved || reviewItems > 0 || reviewSettingsSaved

    /** 例如「3 个会话、5 条知识要点、2 个复习知识点、已保存的模型设置」。 */
    val description: String
        get() = buildList {
            if (sessions > 0) add("$sessions 个会话")
            if (notes > 0) add("$notes 条知识要点")
            if (reviewItems > 0) add("$reviewItems 个复习知识点")
            if (settingsSaved) add("已保存的模型设置")
            if (reviewSettingsSaved) add("已保存的复习设置")
        }.joinToString("、").ifEmpty { "本机暂无学习数据" }
}

enum class PendingKind {
    /** metadata 未绑定账号且本机有数据：询问是否合并本机数据并登录（默认推荐合并）。 */
    MERGE_LOCAL,

    /** metadata 已绑定另一个账号：必须确认清理本机旧账号数据后才能切换。 */
    SWITCH_ACCOUNT,
}

/**
 * 待用户确认的登录结果。待确认期间**不持久化 token、不绑定账号、不同步**。
 * 取消则丢弃 pending 会话（尽力登出），保持未登录与本机旧数据/旧绑定不变。
 */
data class PendingConfirmation(
    val kind: PendingKind,
    val session: AuthSession,
    val profile: UserProfile?,
    val summary: LocalDataSummary,
)

data class AccountUiState(
    val configured: Boolean = false,
    val signedIn: Boolean = false,
    val user: AuthUser? = null,
    val profile: UserProfile? = null,
    val sessionExpired: Boolean = false,
    val pending: PendingConfirmation? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
) {
    val displayName: String
        get() = profile?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: user?.displayLabel
            ?: ""

    val email: String get() = user?.email.orEmpty()

    /** 设置页/首页入口的一行摘要。 */
    val shortLabel: String
        get() = when {
            !configured -> "账号服务未配置"
            pending != null -> "登录待确认"
            signedIn -> displayName.ifBlank { "已登录" }
            sessionExpired -> "登录已过期"
            else -> "未登录 · 本地模式"
        }
}

enum class SyncPhase { IDLE, SYNCING, SUCCESS, FAILED }

data class SyncSummary(
    val pushed: Int = 0,
    val pulled: Int = 0,
    val deleted: Int = 0,
    val cloudConversations: Int = 0,
    val recordErrors: List<String> = emptyList(),
) {
    val hasWarnings: Boolean get() = recordErrors.isNotEmpty()
}

data class SyncUiState(
    val phase: SyncPhase = SyncPhase.IDLE,
    val lastSyncedAt: Long? = null,
    val error: String? = null,
    val summary: SyncSummary? = null,
)

enum class VaultStatus {
    /** 没有同步口令 / 没有可用的云端保险库。 */
    NONE,

    /** 云端有保险库，但本机没有可用的派生密钥缓存（需要输入同步口令）。 */
    LOCKED,

    /** 本机持有当前 salt/iterations 对应的派生密钥（可读写保险库）。 */
    UNLOCKED,

    /** 云端信封版本/算法/KDF 不受支持：不覆盖、提示升级。 */
    UNSUPPORTED,
}

data class VaultUiState(
    val status: VaultStatus = VaultStatus.NONE,
    val keyCount: Int = 0,
    val busy: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
    /** 云端 salt/iterations 与本机缓存不一致（口令已被其他设备更改），提示输入新口令。 */
    val remotePassphraseChanged: Boolean = false,
)

data class CloudNotePoint(
    val title: String,
    val content: String,
)

data class CloudMessage(
    val id: String,
    val role: String,
    val createdAtMs: Long,
    val markdown: String,
)

/** 只读的跨端会话（shared.conversation canonical v1）。 */
data class CloudConversation(
    val id: String,
    val sourcePlatform: String,
    val sourceSessionId: String,
    val title: String,
    val mode: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val messages: List<CloudMessage>,
    val notePoints: List<CloudNotePoint> = emptyList(),
) {
    val sourceLabel: String
        get() = when (sourcePlatform) {
            "desktop" -> "电脑"
            "android" -> "手机"
            else -> "其他设备"
        }

    val modeLabel: String
        get() = when (mode) {
            "learn" -> "学习"
            "practice" -> "练习"
            else -> "会话"
        }
}
