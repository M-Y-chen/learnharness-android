package com.mychen.learnharness.data.seed

import android.content.Context
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalogCodec
import org.json.JSONObject

/**
 * 会话 → 种子点 的显式关联（本机 `qingxue_seed`）。
 *
 * 从种子卡「学习这张卡」或云图灰点「学习这个知识点」进入学习时，记录新会话与种子点的对应；
 * 云图据此把该会话产生的要点/复习归属到种子点（点亮）。仅本机保存，不改 NotePoint/ReviewItem/同步协议；
 * 换设备/重装后显式关联会丢，靠标题/别名匹配恢复部分点亮。
 */
class SeedLinkStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): Map<String, String> {
        val raw = prefs.getString(KEY_LINKS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optString(k, "")
                    if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    /** 记录会话 → 种子点；返回更新后的全量映射。 */
    fun link(sessionId: String, pointId: String): Map<String, String> {
        if (sessionId.isBlank() || pointId.isBlank()) return load()
        val next = LinkedHashMap(load()).apply { put(sessionId, pointId) }
        save(next)
        return next
    }

    /** 移除某会话的关联（删除会话时调用；不存在时无操作）。 */
    fun unlinkSession(sessionId: String): Map<String, String> {
        val current = load()
        if (sessionId !in current) return current
        val next = LinkedHashMap(current).apply { remove(sessionId) }
        save(next)
        return next
    }

    fun clear(): Map<String, String> {
        prefs.edit().remove(KEY_LINKS).apply()
        return emptyMap()
    }

    private fun save(links: Map<String, String>) {
        val obj = JSONObject()
        for ((k, v) in links) obj.put(k, v)
        prefs.edit().putString(KEY_LINKS, obj.toString()).apply()
    }

    companion object {
        const val PREFS = "qingxue_seed"
        private const val KEY_LINKS = "session_seed_links"
    }
}

/** 首次选择的学习档案（学段 + 学习方向）；本机 `qingxue_learning_profile`，设置里可修改。 */
class LearningProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): LearningProfile? =
        prefs.getString(KEY_PROFILE, null)?.let { SeedCatalogCodec.parseProfile(it) }
            ?.takeIf { it.stageId.isNotBlank() && it.directions.isNotEmpty() }

    fun save(profile: LearningProfile) {
        prefs.edit().putString(KEY_PROFILE, SeedCatalogCodec.encodeProfile(profile)).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_PROFILE).apply()
    }

    companion object {
        const val PREFS = "qingxue_learning_profile"
        private const val KEY_PROFILE = "profile"
    }
}
