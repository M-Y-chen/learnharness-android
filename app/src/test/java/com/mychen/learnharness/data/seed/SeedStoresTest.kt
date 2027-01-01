package com.mychen.learnharness.data.seed

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.domain.seed.LearningProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 本机种子点显式关联与首次学习档案的持久化。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SeedStoresTest {

    private val app: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun reset() {
        SeedLinkStore(app).clear()
        LearningProfileStore(app).clear()
    }

    @Test
    fun `session links persist link unlink and clear`() {
        val store = SeedLinkStore(app)
        assertTrue(store.load().isEmpty())

        val first = store.link("s1", "junior-math-linear-system")
        assertEquals(mapOf("s1" to "junior-math-linear-system"), first)
        assertEquals(mapOf("s1" to "junior-math-linear-system"), SeedLinkStore(app).load())

        store.link("s2", "junior-physics-density")
        store.link("s1", "junior-math-inverse-proportion") // 同一会话重新关联：覆盖
        assertEquals(
            mapOf("s1" to "junior-math-inverse-proportion", "s2" to "junior-physics-density"),
            SeedLinkStore(app).load(),
        )

        // 空 id 不写入。
        store.link("", "junior-math-linear-system")
        store.link("s3", " ")
        assertEquals(2, SeedLinkStore(app).load().size)

        // 移除单个会话；不存在时无变化。
        assertEquals(mapOf("s2" to "junior-physics-density"), store.unlinkSession("s1"))
        assertEquals(mapOf("s2" to "junior-physics-density"), store.unlinkSession("missing"))
        assertEquals(mapOf("s2" to "junior-physics-density"), SeedLinkStore(app).load())

        assertTrue(store.clear().isEmpty())
        assertTrue(SeedLinkStore(app).load().isEmpty())
    }

    @Test
    fun `learning profile persists stage and directions`() {
        val store = LearningProfileStore(app)
        assertNull("尚未选择", store.load())

        val profile = LearningProfile(stageId = "university", directions = listOf("uni-math", "uni-cs"))
        store.save(profile)
        assertEquals(profile, LearningProfileStore(app).load())

        val updated = LearningProfile(stageId = "junior", directions = listOf("junior-physics"))
        store.save(updated)
        assertEquals(updated, LearningProfileStore(app).load())

        store.clear()
        assertNull(LearningProfileStore(app).load())
    }

    @Test
    fun `invalid stored profile is ignored instead of crashing`() {
        val prefs = app.getSharedPreferences("qingxue_learning_profile", Context.MODE_PRIVATE)
        prefs.edit().putString("profile", "not-json").apply()
        assertNull(LearningProfileStore(app).load())
        // 空方向不算有效选择（会重新进入引导页）。
        prefs.edit().putString("profile", """{"stageId":"junior","directions":[]}""").apply()
        assertNull(LearningProfileStore(app).load())
        // 空 prefs key 同样视为未选择。
        prefs.edit().putString("profile", """{"stageId":"","directions":["junior-math"]}""").apply()
        assertNull(LearningProfileStore(app).load())
    }
}
