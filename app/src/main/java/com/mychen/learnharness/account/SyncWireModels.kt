package com.mychen.learnharness.account

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** 集合名（跨端契约；不随品牌变化）。 */
object SyncCollections {
    const val ANDROID_SESSION = "android.session"
    const val ANDROID_NOTE = "android.note"
    const val ANDROID_SETTINGS = "android.settings"
    const val SHARED_CONVERSATION = "shared.conversation"
    const val ACCOUNT_SECRETS = "account.secrets"
    const val SECRETS_RECORD_ID = "api_keys"
    const val SETTINGS_RECORD_ID = "settings"

    /** 复习条目（两端可写、可 tombstone；record_id = item.id）。跨端契约见 SPEC §2。 */
    const val SHARED_REVIEW_ITEM = "shared.review_item"

    /** 复习/出题设置（settings 类：record_id = settings；仅本地显式保存后推送；远端 tombstone 忽略）。 */
    const val SHARED_REVIEW_SETTINGS = "shared.review_settings"

    /** 安卓端处理的集合；desktop.chat / desktop.settings / desktop.graph 全部忽略。 */
    val ANDROID_COLLECTIONS = setOf(
        ANDROID_SESSION,
        ANDROID_NOTE,
        ANDROID_SETTINGS,
        SHARED_CONVERSATION,
        SHARED_REVIEW_ITEM,
        SHARED_REVIEW_SETTINGS,
        ACCOUNT_SECRETS,
    )

    /** 可删除（tombstone）集合。settings 类（android.settings / shared.review_settings）与 secrets 永不产生 tombstone。 */
    val DELETABLE = setOf(ANDROID_SESSION, ANDROID_NOTE, SHARED_CONVERSATION, SHARED_REVIEW_ITEM)

    fun label(collection: String): String = when (collection) {
        ANDROID_SESSION -> "会话"
        ANDROID_NOTE -> "知识要点"
        ANDROID_SETTINGS -> "设置"
        SHARED_CONVERSATION -> "云端会话"
        SHARED_REVIEW_ITEM -> "复习计划"
        SHARED_REVIEW_SETTINGS -> "复习设置"
        ACCOUNT_SECRETS -> "API Key 保险库"
        else -> collection
    }
}

/** 服务端返回的同步行（拉取或推送 RPC 的返回）。 */
data class RemoteRecord(
    val collection: String,
    val recordId: String,
    val payload: JsonElement?,
    val deleted: Boolean,
    val clientUpdatedAtMs: Long,
)

/** 待推送记录。tombstone 时 payload 为 null、deleted=true。 */
data class PushRecord(
    val collection: String,
    val recordId: String,
    val payload: JsonElement?,
    val deleted: Boolean,
    val clientUpdatedAtMs: Long,
)

/** 云同步/账号 REST 调用结果。 */
sealed interface ApiOutcome<out T> {
    data class Success<T>(val value: T) : ApiOutcome<T>

    data class Failure(
        val message: String,
        val httpStatus: Int? = null,
        /** 401：可用 refresh token 刷新一次后重试。 */
        val authExpired: Boolean = false,
        /** 网络/超时/429/5xx：可稍后重试。 */
        val retryable: Boolean = false,
        val code: String? = null,
    ) : ApiOutcome<Nothing>
}

/** 同步引擎依赖的最小 API（由 AccountManager 实现：自动带 token、401 刷新一次）。 */
interface SyncApi {
    suspend fun pullAll(): ApiOutcome<List<RemoteRecord>>
    suspend fun push(records: List<PushRecord>): ApiOutcome<List<RemoteRecord>>
}

/**
 * 本地同步元数据 = 「上次已同步快照」（不是待推状态；不上传、不随账号数据同步）。
 *  - 本地删除时保持旧的非删除快照，由「本地缺失 + 快照 deleted=false」判定为待推 tombstone；
 *  - tombstone 推送成功后才写 deleted=true 快照并保留（避免空设备误复活）。
 */
@Serializable
data class RecordSnapshot(
    /** 上次成功同步的 client_updated_at（epoch ms）。 */
    val clientUpdatedAt: Long,
    /** payload 规范化 JSON 的 SHA-256；tombstone 为 "deleted"。 */
    val hash: String,
    val deleted: Boolean = false,
)

@Serializable
data class VaultSnapshot(
    val clientUpdatedAt: Long? = null,
    val hash: String? = null,
    val configured: Boolean = false,
)

@Serializable
data class SyncMeta(
    val version: Int = 1,
    val userId: String? = null,
    val email: String? = null,
    val boundAt: Long? = null,
    val lastSyncedAt: Long? = null,
    val records: Map<String, Map<String, RecordSnapshot>> = emptyMap(),
    val vault: VaultSnapshot = VaultSnapshot(),
)

/** 同步元数据持久化。损坏/缺失时 load() 返回 null，由账号层按「首次登录」保守处理。 */
interface SyncMetaStore {
    fun load(): SyncMeta?
    fun save(meta: SyncMeta): Boolean
    fun clear()
}

class InMemorySyncMetaStore(
    var meta: SyncMeta? = null,
) : SyncMetaStore {
    override fun load(): SyncMeta? = meta
    override fun save(meta: SyncMeta): Boolean {
        this.meta = meta
        return true
    }

    override fun clear() {
        meta = null
    }
}
