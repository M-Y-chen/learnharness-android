package com.mychen.learnharness.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.seed.LearningProfileStore
import com.mychen.learnharness.data.seed.SeedCatalogStore
import com.mychen.learnharness.data.seed.SeedLinkStore
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.domain.prompt.PromptRequest
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * 1.9.4 MainViewModel × 种子内容库：首启加载内置快照与学习档案、首次引导开关、
 * 学习档案/会话映射保存、删除会话解绑、清空数据、AI 生成上下文带学段+方向。
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MainViewModelSeedTest {

    private val dispatcher = StandardTestDispatcher()
    private val app: Context get() = ApplicationProvider.getApplicationContext()
    private val profileStore: LearningProfileStore get() = LearningProfileStore(app)
    private val linkStore: SeedLinkStore get() = SeedLinkStore(app)
    private val cacheFile: File get() = File(File(app.filesDir, "seed"), "catalog-cache.json")
    private lateinit var repository: LearnRepository
    private lateinit var chat: CapturingChatService
    private var now = 1_000L

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        profileStore.clear()
        linkStore.clear()
        cacheFile.delete()
        repository = LearnRepository(File(app.filesDir, "learnharness-data-test"), clock = { now })
        chat = CapturingChatService()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        profileStore.clear()
        linkStore.clear()
        cacheFile.delete()
    }

    private fun newViewModel(withSeedStores: Boolean = true): MainViewModel = MainViewModel(
        repository = repository,
        settingsStorage = TestSettingsStorage(ModelSettings(apiKey = "sk-test")),
        chatService = chat,
        ioDispatcher = dispatcher,
        clock = { now },
        streamPersistIntervalMs = 0L,
        seedCatalogStore = if (withSeedStores) SeedCatalogStore(app, SupabaseConfig("", "")) else null,
        seedLinkStore = if (withSeedStores) linkStore else null,
        learningProfileStore = if (withSeedStores) profileStore else null,
    )

    @Test
    fun `init loads bundled catalog saved profile and session links`() = runTest(dispatcher) {
        val profile = LearningProfile("junior", listOf("junior-math", "junior-physics"))
        profileStore.save(profile)
        linkStore.link("ses-pre", "junior-math-linear-system")

        val vm = newViewModel()
        advanceUntilIdle()

        assertTrue("种子快照就绪", vm.seedReady.value)
        val catalog = vm.seedCatalog.value
        assertNotNull("应加载内置种子快照（无需联网）", catalog)
        assertEquals(2, catalog!!.version)
        assertEquals(4, catalog.stages.size)
        assertEquals(28, catalog.clusters.size)
        assertEquals(128, catalog.points.size)
        assertEquals(128, catalog.cards.size)
        assertEquals(
            listOf("math-pythagorean"),
            catalog.points.first { it.id == "junior-math-congruent-triangles" }.relatedPointIds,
        )
        assertEquals(profile, vm.learningProfile.value)
        assertEquals(mapOf("ses-pre" to "junior-math-linear-system"), vm.seedSessionLinks.value)
        assertTrue(vm.onboardingEnabled)
        assertEquals("junior-math-linear-system", vm.seedPointIdForCard("junior-math-linear-system"))
        assertEquals("math-bayes", vm.seedPointIdForCard("math-bayes"))
        assertNull("非种子卡没有种子点", vm.seedPointIdForCard("ai-unknown-card"))
    }

    @Test
    fun `fresh install without profile requires onboarding`() = runTest(dispatcher) {
        val vm = newViewModel()
        advanceUntilIdle()

        assertTrue(vm.seedReady.value)
        assertNotNull(vm.seedCatalog.value)
        assertNull("尚未选择过学段/方向", vm.learningProfile.value)
        assertTrue(vm.seedSessionLinks.value.isEmpty())
        assertTrue("应进入首次选择引导", vm.onboardingEnabled)
    }

    @Test
    fun `without seed stores onboarding stays disabled for backward compatibility`() = runTest(dispatcher) {
        val vm = newViewModel(withSeedStores = false)
        advanceUntilIdle()

        assertFalse(vm.onboardingEnabled)
        assertTrue(vm.seedReady.value)
        assertNull(vm.seedCatalog.value)
        assertNull(vm.learningProfile.value)
        assertTrue(vm.seedSessionLinks.value.isEmpty())
        assertNull(vm.seedPointIdForCard("junior-math-linear-system"))
    }

    @Test
    fun `saving profile and linking sessions persist and deleting session unlinks`() = runTest(dispatcher) {
        val vm = newViewModel()
        advanceUntilIdle()

        val profile = LearningProfile("university", listOf("uni-math", "uni-cs"))
        vm.saveLearningProfile(profile)
        assertEquals(profile, vm.learningProfile.value)
        assertEquals(profile, profileStore.load())

        vm.linkSeedSession("ses-1", "uni-math-derivative-optimization")
        vm.linkSeedSession("ses-1", "uni-math-limits-continuity") // 覆盖同一会话
        vm.linkSeedSession("ses-2", "uni-cs-data-structures")
        assertEquals(
            mapOf("ses-1" to "uni-math-limits-continuity", "ses-2" to "uni-cs-data-structures"),
            vm.seedSessionLinks.value,
        )
        assertEquals(vm.seedSessionLinks.value, linkStore.load())

        vm.deleteSession("ses-1")
        advanceUntilIdle()
        assertEquals(mapOf("ses-2" to "uni-cs-data-structures"), vm.seedSessionLinks.value)
        assertEquals(mapOf("ses-2" to "uni-cs-data-structures"), linkStore.load())
    }

    @Test
    fun `clear all data clears profile links and returns to onboarding`() = runTest(dispatcher) {
        val vm = newViewModel()
        advanceUntilIdle()
        vm.saveLearningProfile(LearningProfile("junior", listOf("junior-math")))
        vm.linkSeedSession("ses-1", "junior-math-linear-system")

        vm.clearAllData()
        advanceUntilIdle()

        assertNull(vm.learningProfile.value)
        assertTrue(vm.seedSessionLinks.value.isEmpty())
        assertNull(profileStore.load())
        assertTrue(linkStore.load().isEmpty())
        // 目录快照仍可用；因为档案被清空，下次进入重新引导。
        assertNotNull(vm.seedCatalog.value)
        assertTrue(vm.onboardingEnabled)
    }

    @Test
    fun `discover ai prompt uses saved stage and directions`() = runTest(dispatcher) {
        val vm = newViewModel()
        advanceUntilIdle()

        // 无档案：提示词为未指定。
        vm.generateDiscoverAi(null)
        advanceUntilIdle()
        val first = chat.requests.single().messages.single().content
        assertTrue(first.contains("【学习者学段】（未指定）"))
        assertTrue(first.contains("【学习方向】（暂无）"))

        // 保存档案后再生成：学段与方向进入提示词。
        vm.saveLearningProfile(LearningProfile("junior", listOf("junior-math", "junior-physics")))
        vm.generateDiscoverAi(null)
        advanceUntilIdle()
        assertEquals(2, chat.requests.size)
        val second = chat.requests[1].messages.single().content
        assertTrue(second.contains("【学习者学段】初中"))
        assertTrue(second.contains("【学习方向】数学、物理"))
    }

    private class TestSettingsStorage(var settings: ModelSettings) : SettingsStorage {
        override fun load(): ModelSettings = settings
        override fun save(settings: ModelSettings) {
            this.settings = settings
        }

        override fun clear() {
            settings = ModelSettings()
        }
    }

    private class CapturingChatService : ChatService {
        val requests = mutableListOf<PromptRequest>()
        override fun streamChat(settings: ModelSettings, request: PromptRequest): Flow<StreamEvent> {
            requests += request
            return flowOf(StreamEvent.Finished("stop"))
        }

        override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
            ConnectionTestResult(success = true, httpStatus = 200, modelCount = 1, modelNames = listOf("m"), message = "ok")
    }
}
