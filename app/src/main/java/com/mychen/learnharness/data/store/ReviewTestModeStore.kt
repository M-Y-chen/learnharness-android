package com.mychen.learnharness.data.store

import android.content.Context

/**
 * 「复习测试模式」本机开关（默认关）。
 *
 * 打开后复习页显示「测试：全部立即到期」等测试加速入口；只改变复习任务的到期日并清除 snooze，
 * 不改变 FSRS 记忆参数/历史/掌握度。
 *
 * 仅保存在本机独立 SharedPreferences `qingxue_review_test`（MODE_PRIVATE），
 * 不参与账号同步、不进入 API Key 保险库，也不写入 `qingxue_settings`。
 */
interface ReviewTestModeStore {
    /** 是否开启复习测试模式；默认 false。 */
    fun enabled(): Boolean

    /** 保存开关；本机持久化，重启保留。 */
    fun setEnabled(enabled: Boolean)
}

/** 生产实现：本机私有存储，重启保留；不参与同步/备份。 */
class SharedPreferencesReviewTestModeStore(context: Context) : ReviewTestModeStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun enabled(): Boolean = prefs.getBoolean(KEY_ENABLED, false)

    override fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    companion object {
        // 内部 prefs 名沿用 qingxue_ 技术标识；不参与账号云同步。
        const val PREFS_NAME = "qingxue_review_test"
        const val KEY_ENABLED = "enabled"
    }
}

/** 测试/无 Android 依赖场景使用的内存实现。 */
class InMemoryReviewTestModeStore(initialEnabled: Boolean = false) : ReviewTestModeStore {
    @Volatile
    private var enabled: Boolean = initialEnabled

    override fun enabled(): Boolean = enabled

    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }
}
