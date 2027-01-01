package com.mychen.learnharness.data.store

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 「复习测试模式」本机开关：默认关、持久化、独立 prefs（不进入同步设置）。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReviewTestModeStoreTest {

    private val app: Context get() = ApplicationProvider.getApplicationContext()

    private val prefs
        get() = app.getSharedPreferences(SharedPreferencesReviewTestModeStore.PREFS_NAME, Context.MODE_PRIVATE)

    @Before
    fun reset() {
        prefs.edit().clear().apply()
    }

    @Test
    fun `in memory store defaults off and tracks writes`() {
        val store = InMemoryReviewTestModeStore()
        assertFalse(store.enabled())
        store.setEnabled(true)
        assertTrue(store.enabled())
        store.setEnabled(false)
        assertFalse(store.enabled())
        assertTrue(InMemoryReviewTestModeStore(initialEnabled = true).enabled())
    }

    @Test
    fun `shared preferences store defaults off and persists writes across instances`() {
        val store = SharedPreferencesReviewTestModeStore(app)
        assertFalse("首次使用默认关闭", store.enabled())

        store.setEnabled(true)
        assertTrue(store.enabled())
        // 新实例模拟应用重启：仍为开。
        assertTrue(SharedPreferencesReviewTestModeStore(app).enabled())
        // 写入独立的内部 prefs/key（不进入 qingxue_settings / 保险库等同步数据）。
        assertEquals("qingxue_review_test", SharedPreferencesReviewTestModeStore.PREFS_NAME)
        assertTrue(prefs.getBoolean(SharedPreferencesReviewTestModeStore.KEY_ENABLED, false))

        val reopened = SharedPreferencesReviewTestModeStore(app)
        reopened.setEnabled(false)
        assertFalse(reopened.enabled())
        assertFalse("关闭后重启仍为关", SharedPreferencesReviewTestModeStore(app).enabled())
        assertFalse(prefs.getBoolean(SharedPreferencesReviewTestModeStore.KEY_ENABLED, true))
    }

    @Test
    fun `store uses its own prefs independent of settings storage`() {
        val store = SharedPreferencesReviewTestModeStore(app)
        store.setEnabled(true)

        // 清空 qingxue_settings 不影响该开关（独立 prefs 文件）。
        app.getSharedPreferences("qingxue_settings", Context.MODE_PRIVATE).edit().clear().apply()
        assertTrue(SharedPreferencesReviewTestModeStore(app).enabled())

        // 清除自身 prefs 后回到默认关，不依赖其他存储。
        prefs.edit().clear().apply()
        assertFalse(SharedPreferencesReviewTestModeStore(app).enabled())
    }
}
