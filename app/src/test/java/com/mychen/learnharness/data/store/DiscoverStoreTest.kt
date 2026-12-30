package com.mychen.learnharness.data.store

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DiscoverStoreTest {

    @Test
    fun `in memory store tracks favorites and published independently`() {
        val store = InMemoryDiscoverStore()
        store.saveFavorites(setOf("math-bayes", "bio-leaf"))
        store.savePublished(setOf("bio-leaf"))
        assertEquals(setOf("math-bayes", "bio-leaf"), store.favorites())
        assertEquals(setOf("bio-leaf"), store.published())

        store.saveFavorites(emptySet())
        assertEquals(emptySet<String>(), store.favorites())
        assertEquals("清空收藏不影响发布", setOf("bio-leaf"), store.published())

        store.clear()
        assertTrue(store.favorites().isEmpty())
        assertTrue(store.published().isEmpty())
    }

    @Test
    fun `shared preferences store persists sets across instances and clears`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SharedPreferencesDiscoverStore(context)
        store.clear()
        store.saveFavorites(setOf("math-bayes", "chem-flask"))
        store.savePublished(setOf("chem-flask"))

        // 新实例模拟应用重启
        val reopened = SharedPreferencesDiscoverStore(context)
        assertEquals(setOf("math-bayes", "chem-flask"), reopened.favorites())
        assertEquals(setOf("chem-flask"), reopened.published())

        reopened.clear()
        val cleared = SharedPreferencesDiscoverStore(context)
        assertTrue(cleared.favorites().isEmpty())
        assertTrue(cleared.published().isEmpty())
    }
}
