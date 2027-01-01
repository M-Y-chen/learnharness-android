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
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCatalogCodec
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
 * 2.0.0 MainViewModel × 种子内容库 v4：首启加载内置 v4 快照与学习档案、旧方向迁移并写回、
 * 学习档案/会话映射保存、删除会话解绑、清空数据、AI 生成上下文带学段+方向、
 * 更高版本缓存优先、旧/损坏缓存回退内置 v4、远端旧 v3 结构不再覆盖内置 v4。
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

    private fun newViewModel(
        withSeedStores: Boolean = true,
        catalogStore: SeedCatalogStore? = null,
    ): MainViewModel = MainViewModel(
        repository = repository,
        settingsStorage = TestSettingsStorage(ModelSettings(apiKey = "sk-test")),
        chatService = chat,
        ioDispatcher = dispatcher,
        clock = { now },
        streamPersistIntervalMs = 0L,
        seedCatalogStore = if (withSeedStores) catalogStore ?: SeedCatalogStore(app, SupabaseConfig("", "")) else null,
        seedLinkStore = if (withSeedStores) linkStore else null,
        learningProfileStore = if (withSeedStores) profileStore else null,
    )

    private fun bundled(): SeedCatalog = SeedCatalogStore(app).loadBundled()!!

    @Test
    fun `init loads bundled v4 catalog saved profile and session links`() = runTest(dispatcher) {
        val profile = LearningProfile("junior", listOf("junior-math", "junior-physics"))
        profileStore.save(profile)
        linkStore.link("ses-pre", "junior-math-linear-system")

        val vm = newViewModel()
        advanceUntilIdle()

        assertTrue("种子快照就绪", vm.seedReady.value)
        val catalog = vm.seedCatalog.value
        assertNotNull("应加载内置种子快照（无需联网）", catalog)
        assertEquals(4, catalog!!.version)
        assertEquals("2027-01-01", catalog.publishedAt)
        assertEquals(4, catalog.stages.size)
        assertEquals(63, catalog.clusters.size)
        assertEquals(3_205, catalog.points.size)
        assertEquals(3_173, catalog.points.count { it.mapVisible })
        assertEquals(128, catalog.cards.size)
        assertEquals(1_425, catalog.links.size)

        // 旧 v1 点保留 ID/卡片/推荐/旧关联；云图第 2 层改用内容 v4 分组，旧星座名清空。
        val oldMath = catalog.point("junior-math-congruent-triangles")
        assertNotNull(oldMath)
        assertEquals("junior-math", oldMath!!.clusterId)
        assertEquals("v1", oldMath.layer)
        assertEquals("v1:junior-math", oldMath.groupId)
        assertEquals("基础锚点", oldMath.groupTitle)
        assertEquals("", oldMath.constellationName)
        assertEquals(listOf("math-pythagorean"), oldMath.relatedPointIds)
        assertEquals("junior-math-congruent-triangles", oldMath.cardId)
        assertTrue(oldMath.mapVisible)
        assertEquals("junior-math-linear-system", catalog.point("junior-math-linear-system")?.id)
        // 新知识点：三层分组 + 题库详情。
        val newPoint = catalog.point("jfine-chinese-pronunciation-01")
        assertNotNull(newPoint)
        assertEquals("junior-chinese", newPoint!!.clusterId)
        assertEquals("jext-chinese-pronunciation", newPoint.groupId)
        assertEquals("字音字形与书写规范", newPoint.groupTitle)
        assertEquals("jfine", newPoint.layer)
        assertTrue(newPoint.mapVisible)
        assertTrue(newPoint.detail.hasContent())
        assertTrue(catalog.points.all { it.constellationName.isEmpty() })

        assertEquals(profile, vm.learningProfile.value)
        assertEquals(mapOf("ses-pre" to "junior-math-linear-system"), vm.seedSessionLinks.value)
        assertTrue(vm.onboardingEnabled)
        assertEquals("junior-math-linear-system", vm.seedPointIdForCard("junior-math-linear-system"))
        assertEquals("math-bayes", vm.seedPointIdForCard("math-bayes"))
        assertNull("新知识点没有旧发现卡", vm.seedPointIdForCard("jext-chinese-pronunciation"))
        assertNull("非种子卡没有种子点", vm.seedPointIdForCard("ai-unknown-card"))
    }

    @Test
    fun `old learning profile directions migrate and persist on init`() = runTest(dispatcher) {
        profileStore.save(LearningProfile("vocational", listOf("voc-it", "voc-business")))
        val vocVm = newViewModel()
        advanceUntilIdle()
        val expectedVoc = listOf("voc-soft", "voc-net", "voc-data", "voc-acct", "voc-ecom", "voc-log", "voc-mkt")
        assertEquals(expectedVoc, vocVm.learningProfile.value?.directions)
        assertEquals("迁移结果应写回本机档案", expectedVoc, profileStore.load()?.directions)

        // 旧大学「物理与工程」→ 电子信息 / 机械工程 / 材料与化学。
        profileStore.save(LearningProfile("university", listOf("uni-physics")))
        val uniVm = newViewModel()
        advanceUntilIdle()
        assertEquals(listOf("uni-ee", "uni-mechanical", "uni-materials"), uniVm.learningProfile.value?.directions)
        assertEquals(listOf("uni-ee", "uni-mechanical", "uni-materials"), profileStore.load()?.directions)

        // 旧大学「经济与管理」保留经济学，并展开金融 / 会计 / 管理。
        profileStore.save(LearningProfile("university", listOf("uni-economics")))
        val econVm = newViewModel()
        advanceUntilIdle()
        assertEquals(
            listOf("uni-economics", "uni-finance", "uni-accounting", "uni-management"),
            econVm.learningProfile.value?.directions,
        )

        // 初中学段旧方向全部仍是有效新分类：原样保留，不写回。
        profileStore.save(LearningProfile("junior", listOf("junior-math", "junior-earth", "junior-tech")))
        val juniorVm = newViewModel()
        advanceUntilIdle()
        assertEquals(listOf("junior-math", "junior-earth", "junior-tech"), juniorVm.learningProfile.value?.directions)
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
    fun `newer cached v5 overrides bundled v4 while stale or corrupt cache falls back`() = runTest(dispatcher) {
        val bundled = bundled()
        cacheFile.parentFile?.mkdirs()

        // 更高版本缓存（v5）：启动即以缓存为准（验证新字段也可完整往返）。
        val cachedV5 = bundled.copy(
            version = 5,
            publishedAt = "2027-02-01",
            points = bundled.points.map {
                if (it.id == "junior-math-congruent-triangles") it.copy(groupTitle = "缓存分组") else it
            },
        )
        cacheFile.writeText(SeedCatalogCodec.encode(cachedV5), Charsets.UTF_8)
        val vm = newViewModel()
        advanceUntilIdle()
        assertTrue(vm.seedReady.value)
        val fromCache = vm.seedCatalog.value
        assertNotNull(fromCache)
        assertEquals(5, fromCache!!.version)
        assertEquals("2027-02-01", fromCache.publishedAt)
        assertEquals("缓存分组", fromCache.point("junior-math-congruent-triangles")?.groupTitle)
        assertEquals("基础锚点", fromCache.point("junior-math-linear-system")?.groupTitle)
        assertEquals(3_205, fromCache.points.size)
        assertEquals(1_425, fromCache.links.size)

        // 旧版本缓存（v2，低于内置 v4）：回退到内置 v4。
        cacheFile.writeText(SeedCatalogCodec.encode(bundled.copy(version = 2)), Charsets.UTF_8)
        val staleVm = newViewModel()
        advanceUntilIdle()
        assertEquals(4, staleVm.seedCatalog.value?.version)
        assertEquals("基础锚点", staleVm.seedCatalog.value?.point("junior-math-congruent-triangles")?.groupTitle)

        // 损坏缓存：忽略并回退到内置 v4。
        cacheFile.writeText("{ not valid json", Charsets.UTF_8)
        val corruptVm = newViewModel()
        advanceUntilIdle()
        assertTrue(corruptVm.seedReady.value)
        assertEquals(4, corruptVm.seedCatalog.value?.version)
        assertEquals(3_205, corruptVm.seedCatalog.value?.points?.size)
    }

    @Test
    fun `v4 bundled is never replaced by legacy remote schema and offline fallback keeps v4`() = runTest(dispatcher) {
        // 远端仍是 v3 结构：v4 内置后 refreshRemote 直接返回，不发起任何请求、不覆盖内置 v4。
        val hits = mutableListOf<String>()
        val guarded = SeedCatalogStore(app, SupabaseConfig("https://example.supabase.co", "anon-test")) { url ->
            hits += url
            null
        }
        val vm = newViewModel(catalogStore = guarded)
        advanceUntilIdle()
        assertTrue(vm.seedReady.value)
        assertEquals(4, vm.seedCatalog.value?.version)
        assertEquals(3_205, vm.seedCatalog.value?.points?.size)
        assertEquals(63, vm.seedCatalog.value?.clusters?.size)
        assertTrue("v4 内置后不应再拉取旧 v3 远端", hits.isEmpty())
        assertNull("不应写缓存", guarded.loadCache())

        // 离线/失败时保留内置 v4（不被空数据覆盖）。
        cacheFile.delete()
        val offline = SeedCatalogStore(
            app,
            SupabaseConfig("https://example.supabase.co", "anon-test"),
        ) { throw IllegalStateException("offline") }
        val offlineVm = newViewModel(catalogStore = offline)
        advanceUntilIdle()
        assertTrue(offlineVm.seedReady.value)
        assertEquals(4, offlineVm.seedCatalog.value?.version)
        assertEquals("基础锚点", offlineVm.seedCatalog.value?.point("junior-math-congruent-triangles")?.groupTitle)
        assertNull(offline.loadCache())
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
