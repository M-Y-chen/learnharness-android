package com.mychen.learnharness.data.store

import android.content.Context
import com.mychen.learnharness.domain.discover.DiscoverAiSnapshot
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 「发现」本机状态（收藏 / 个人发布 / AI 生成卡与快照）。只保存在本机独立 SharedPreferences
 * `qingxue_discover`，不参与账号同步、不进入 API Key 保险库。
 */
interface DiscoverStore {
    fun favorites(): Set<String>

    fun saveFavorites(ids: Set<String>)

    fun published(): Set<String>

    fun savePublished(ids: Set<String>)

    /** AI 生成卡与生成元数据（上次生成时间、上下文签名、失败重试信息等）。 */
    fun aiSnapshot(): DiscoverAiSnapshot

    fun saveAiSnapshot(snapshot: DiscoverAiSnapshot)

    fun clear()
}

/** 生产实现：本机私有存储，重启保留；卸载/清空本地数据后清除。 */
class SharedPreferencesDiscoverStore(context: Context) : DiscoverStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun favorites(): Set<String> = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toSet()

    override fun saveFavorites(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids.toSet()).apply()
    }

    override fun published(): Set<String> = prefs.getStringSet(KEY_PUBLISHED, emptySet()).orEmpty().toSet()

    override fun savePublished(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_PUBLISHED, ids.toSet()).apply()
    }

    override fun aiSnapshot(): DiscoverAiSnapshot {
        val json = prefs.getString(KEY_AI_SNAPSHOT, null) ?: return DiscoverAiSnapshot()
        return runCatching { codec.decodeFromString<DiscoverAiSnapshot>(json) }
            .getOrDefault(DiscoverAiSnapshot())
    }

    override fun saveAiSnapshot(snapshot: DiscoverAiSnapshot) {
        prefs.edit().putString(KEY_AI_SNAPSHOT, codec.encodeToString(snapshot)).apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "qingxue_discover"
        const val KEY_FAVORITES = "favorites"
        const val KEY_PUBLISHED = "published"
        const val KEY_AI_SNAPSHOT = "ai_snapshot"
        val codec = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    }
}

/** 测试/预览用内存实现。 */
class InMemoryDiscoverStore(
    initialFavorites: Set<String> = emptySet(),
    initialPublished: Set<String> = emptySet(),
    initialAiSnapshot: DiscoverAiSnapshot = DiscoverAiSnapshot(),
) : DiscoverStore {
    private var favorites = initialFavorites.toSet()
    private var published = initialPublished.toSet()
    private var aiSnapshot = initialAiSnapshot

    override fun favorites(): Set<String> = favorites

    override fun saveFavorites(ids: Set<String>) {
        favorites = ids.toSet()
    }

    override fun published(): Set<String> = published

    override fun savePublished(ids: Set<String>) {
        published = ids.toSet()
    }

    override fun aiSnapshot(): DiscoverAiSnapshot = aiSnapshot

    override fun saveAiSnapshot(snapshot: DiscoverAiSnapshot) {
        aiSnapshot = snapshot
    }

    override fun clear() {
        favorites = emptySet()
        published = emptySet()
        aiSnapshot = DiscoverAiSnapshot()
    }

}
