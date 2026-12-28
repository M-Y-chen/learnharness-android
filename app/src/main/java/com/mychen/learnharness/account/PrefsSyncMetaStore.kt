package com.mychen.learnharness.account

import android.content.Context
import kotlinx.serialization.json.Json

/**
 * 同步元数据存应用私有 SharedPreferences（`qingxue_sync_meta`，MODE_PRIVATE），不参与系统备份。
 * 保存「上次已同步快照」：userId、每集合每记录的 {clientUpdatedAt, hash, deleted}、lastSyncedAt、vault 状态。
 * 损坏/缺失时 load() 返回 null，由账号层按「首次登录」保守处理（不把旧账号数据上传新账号）。
 */
class PrefsSyncMetaStore(context: Context) : SyncMetaStore {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override fun load(): SyncMeta? {
        val raw = prefs.getString(KEY_META, null) ?: return null
        return runCatching { json.decodeFromString(SyncMeta.serializer(), raw) }.getOrNull()
    }

    override fun save(meta: SyncMeta): Boolean = runCatching {
        prefs.edit().putString(KEY_META, json.encodeToString(SyncMeta.serializer(), meta)).commit()
    }.getOrDefault(false)

    override fun clear() {
        runCatching { prefs.edit().remove(KEY_META).apply() }
    }

    companion object {
        const val PREFS_NAME = "qingxue_sync_meta"
        const val KEY_META = "meta"
    }
}
