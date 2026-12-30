package com.mychen.learnharness.data.store

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.domain.discover.DiscoverAiSnapshot
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DiscoverStoreTest {

    private fun aiCard(id: String = "ai-1", title: String = "AI 卡") = DiscoverCard(
        id = id,
        title = title,
        summary = "这是 AI 卡的摘要。",
        body = "这是 AI 卡的正文。\n\n第二段正文。",
        category = DiscoverCategory.MATH,
        level = DiscoverLevel.ADVANCED,
        tags = listOf("概率", "AI"),
        art = DiscoverArt.PROBABILITY,
        readMinutes = 2,
        isAi = true,
    )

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
        assertEquals(DiscoverAiSnapshot(), store.aiSnapshot())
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
        assertEquals(DiscoverAiSnapshot(), cleared.aiSnapshot())
    }

    @Test
    fun `in memory store persists ai snapshot including cards and metadata`() {
        val store = InMemoryDiscoverStore()
        val card = aiCard()
        val snapshot = DiscoverAiSnapshot(
            cards = listOf(card),
            generatedAtMs = 123_456L,
            contextSignature = "sig-abc",
            direction = "概率在医疗检测中的应用",
            lastAttemptAtMs = 123_000L,
            lastAttemptSignature = "sig-old",
            lastAttemptFailed = true,
        )
        store.saveAiSnapshot(snapshot)
        assertEquals(snapshot, store.aiSnapshot())
        assertEquals(card, store.aiSnapshot().cards.single())
        assertTrue(store.aiSnapshot().cards.single().isAi)

        store.clear()
        assertEquals(DiscoverAiSnapshot(), store.aiSnapshot())
    }

    @Test
    fun `shared preferences store round trips ai cards and tolerates corrupt json`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SharedPreferencesDiscoverStore(context)
        store.clear()
        val card = aiCard(id = "ai-roundtrip", title = "贝叶斯思维")
        val snapshot = DiscoverAiSnapshot(
            cards = listOf(card),
            generatedAtMs = 987_654_321L,
            contextSignature = "sig-roundtrip",
            direction = "学习心理",
            lastAttemptAtMs = 987_000_000L,
            lastAttemptSignature = "sig-old",
            lastAttemptFailed = true,
        )
        store.saveAiSnapshot(snapshot)

        // 新实例模拟应用重启：卡片字段（含 isAi）与元数据完整恢复。
        val reopened = SharedPreferencesDiscoverStore(context)
        assertEquals(snapshot, reopened.aiSnapshot())
        assertEquals(card, reopened.aiSnapshot().cards.single())
        assertTrue(reopened.aiSnapshot().cards.single().isAi)
        assertEquals("学习心理", reopened.aiSnapshot().direction)

        // 损坏的 JSON 不应崩溃，回退为空快照（不会影响收藏/发布）。
        context.getSharedPreferences("qingxue_discover", Context.MODE_PRIVATE)
            .edit().putString("ai_snapshot", "{not-json").apply()
        val recovered = SharedPreferencesDiscoverStore(context)
        assertEquals(DiscoverAiSnapshot(), recovered.aiSnapshot())

        recovered.clear()
        assertEquals(DiscoverAiSnapshot(), SharedPreferencesDiscoverStore(context).aiSnapshot())
    }
}
