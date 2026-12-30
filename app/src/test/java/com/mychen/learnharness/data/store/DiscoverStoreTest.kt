package com.mychen.learnharness.data.store

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.domain.discover.DiscoverAiSnapshot
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverBasis
import com.mychen.learnharness.domain.discover.DiscoverBasisPoint
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.review.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DiscoverStoreTest {

    private fun aiCard(
        id: String = "ai-1",
        title: String = "AI 卡",
        basis: DiscoverBasis? = null,
    ) = DiscoverCard(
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
        basis = basis,
    )

    @Test
    fun `in memory store tracks favorites independently`() {
        val store = InMemoryDiscoverStore()
        store.saveFavorites(setOf("math-bayes", "bio-leaf"))
        assertEquals(setOf("math-bayes", "bio-leaf"), store.favorites())

        store.saveFavorites(emptySet())
        assertEquals(emptySet<String>(), store.favorites())

        store.clear()
        assertTrue(store.favorites().isEmpty())
        assertEquals(DiscoverAiSnapshot(), store.aiSnapshot())
    }

    @Test
    fun `shared preferences store persists sets across instances and clears`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SharedPreferencesDiscoverStore(context)
        store.clear()
        store.saveFavorites(setOf("math-bayes", "chem-flask"))

        // 新实例模拟应用重启
        val reopened = SharedPreferencesDiscoverStore(context)
        assertEquals(setOf("math-bayes", "chem-flask"), reopened.favorites())

        reopened.clear()
        val cleared = SharedPreferencesDiscoverStore(context)
        assertTrue(cleared.favorites().isEmpty())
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
        val basis = DiscoverBasis(
            mastered = listOf(DiscoverBasisPoint("贝叶斯公式", 8.3)),
            learning = listOf(DiscoverBasisPoint("条件概率的定义", 2.3)),
            notStarted = listOf(DiscoverBasisPoint("常见误区")),
            difficulty = Difficulty.CHALLENGE,
            direction = "学习心理",
            recordedAtMs = 987_654_321L,
        )
        val card = aiCard(id = "ai-roundtrip", title = "贝叶斯思维", basis = basis)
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
        assertEquals("生成时记录的基础应随卡片持久化", basis, reopened.aiSnapshot().cards.single().basis)
        assertEquals("学习心理", reopened.aiSnapshot().direction)

        // 损坏的 JSON 不应崩溃，回退为空快照（不会影响收藏）。
        context.getSharedPreferences("qingxue_discover", Context.MODE_PRIVATE)
            .edit().putString("ai_snapshot", "{not-json").apply()
        val recovered = SharedPreferencesDiscoverStore(context)
        assertEquals(DiscoverAiSnapshot(), recovered.aiSnapshot())

        recovered.clear()
        assertEquals(DiscoverAiSnapshot(), SharedPreferencesDiscoverStore(context).aiSnapshot())
    }

    @Test
    fun `legacy published marks are cleared without touching favorites or ai cards`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("qingxue_discover", Context.MODE_PRIVATE)
        prefs.edit()
            .putStringSet("favorites", setOf("math-bayes"))
            .putStringSet("published", setOf("math-bayes", "bio-leaf"))
            .apply()

        val store = SharedPreferencesDiscoverStore(context)
        assertFalse("旧的发布标记应被清理", prefs.contains("published"))
        assertEquals("收藏不受清理影响", setOf("math-bayes"), store.favorites())
        store.clear()
    }
}
