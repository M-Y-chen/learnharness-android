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
import com.mychen.learnharness.domain.discover.DiscoverLevel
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
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put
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
 * 1.9.4/1.9.5 MainViewModel × 种子内容库：首启加载内置 v3 快照与学习档案、首次引导开关、
 * 学习档案/会话映射保存、删除会话解绑、清空数据、AI 生成上下文带学段+方向、
 * 版本更新（更高版本缓存/远程 v4）与回退（旧缓存/损坏缓存/离线保留内置 v3）。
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

    /** 把快照拆成 Supabase 4 张表的 PostgREST 行格式（含 v3 constellation_name）。 */
    private fun remoteResponses(catalog: SeedCatalog, version: Int): Map<String, String> {
        val meta = buildJsonArray {
            addJsonObject {
                put("version", version)
                put("published_at", "2027-03-01T00:00:00+08:00")
            }
        }.toString()
        val stages = buildJsonArray {
            catalog.stages.forEach { s ->
                addJsonObject {
                    put("id", s.id)
                    put("title", s.title)
                    put("description", s.description)
                    put("sort_order", s.sortOrder)
                }
            }
        }.toString()
        val clusters = buildJsonArray {
            catalog.clusters.sortedWith(compareBy({ it.sortOrder }, { it.stageId })).forEach { c ->
                addJsonObject {
                    put("id", c.id)
                    put("stage_id", c.stageId)
                    put("title", c.title)
                    put("category", c.category.id)
                    put("color", c.color)
                    put("sort_order", c.sortOrder)
                }
            }
        }.toString()
        val points = buildJsonArray {
            catalog.points.sortedWith(compareBy({ it.sortOrder }, { it.clusterId })).forEach { p ->
                addJsonObject {
                    put("id", p.id)
                    put("cluster_id", p.clusterId)
                    put("card_id", p.cardId)
                    put("title", p.title)
                    put("summary", p.summary)
                    put("aliases", buildJsonArray { p.aliases.forEach { add(it) } })
                    put("related_point_ids", buildJsonArray { p.relatedPointIds.forEach { add(it) } })
                    put("constellation_name", p.constellationName)
                    put("level", if (p.level == DiscoverLevel.ADVANCED) "advanced" else "basic")
                    put("recommended", p.recommended)
                    put("sort_order", p.sortOrder)
                }
            }
        }.toString()
        val cards = buildJsonArray {
            catalog.cards.forEach { c ->
                addJsonObject {
                    put("id", c.id)
                    put("title", c.title)
                    put("summary", c.summary)
                    put("body", c.body)
                    put("category", c.category.id)
                    put("level", if (c.level == DiscoverLevel.ADVANCED) "advanced" else "basic")
                    put("tags", buildJsonArray { c.tags.forEach { add(it) } })
                    put("art", c.art.key)
                    put("read_minutes", c.readMinutes)
                    put("subject_label", c.subjectLabel ?: "")
                    put("seed_cluster_id", c.seedClusterId ?: "")
                }
            }
        }.toString()
        return mapOf(
            "content_meta" to meta,
            "seed_stages" to stages,
            "seed_clusters" to clusters,
            "seed_points" to points,
            "seed_cards" to cards,
        )
    }

    private fun remoteStore(responses: Map<String, String>): SeedCatalogStore =
        SeedCatalogStore(app, SupabaseConfig("https://example.supabase.co", "anon-test")) { url ->
            responses.entries.firstOrNull { url.contains(it.key) }?.value
        }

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
        assertEquals(3, catalog!!.version)
        assertEquals("2027-01-01", catalog.publishedAt)
        assertEquals(4, catalog.stages.size)
        assertEquals(28, catalog.clusters.size)
        assertEquals(128, catalog.points.size)
        assertEquals(128, catalog.cards.size)
        assertEquals(
            listOf("math-pythagorean"),
            catalog.points.first { it.id == "junior-math-congruent-triangles" }.relatedPointIds,
        )
        // 1.9.5 v3：经典点与新点共享星座主题名；孤立点无星座名。
        assertEquals("几何证明", catalog.point("junior-math-congruent-triangles")?.constellationName)
        assertEquals("几何证明", catalog.point("math-pythagorean")?.constellationName)
        assertEquals("", catalog.point("junior-math-linear-system")?.constellationName)
        assertEquals(96, catalog.points.count { it.constellationName.isNotEmpty() })
        assertEquals(39, catalog.points.map { it.constellationName }.filter { it.isNotEmpty() }.toSet().size)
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
    fun `newer cached v4 overrides bundled v3 while stale or corrupt cache falls back`() = runTest(dispatcher) {
        val bundled = bundled()
        cacheFile.parentFile?.mkdirs()

        // 更高版本缓存（v4）：启动即以缓存为准，并带出 v3 星座名（此处改一个带名点验证确为缓存内容）。
        val cachedV4 = bundled.copy(
            version = 4,
            publishedAt = "2027-02-01",
            points = bundled.points.map {
                if (it.id == "junior-math-congruent-triangles") it.copy(constellationName = "缓存星座") else it
            },
        )
        cacheFile.writeText(SeedCatalogCodec.encode(cachedV4), Charsets.UTF_8)
        val vm = newViewModel()
        advanceUntilIdle()
        assertTrue(vm.seedReady.value)
        val fromCache = vm.seedCatalog.value
        assertNotNull(fromCache)
        assertEquals(4, fromCache!!.version)
        assertEquals("2027-02-01", fromCache.publishedAt)
        assertEquals("缓存星座", fromCache.point("junior-math-congruent-triangles")?.constellationName)
        assertEquals("几何证明", fromCache.point("math-pythagorean")?.constellationName)
        assertEquals(128, fromCache.points.size)

        // 旧版本缓存（v2，低于内置 v3）：回退到内置 v3。
        cacheFile.writeText(SeedCatalogCodec.encode(bundled.copy(version = 2)), Charsets.UTF_8)
        val staleVm = newViewModel()
        advanceUntilIdle()
        assertEquals(3, staleVm.seedCatalog.value?.version)
        assertEquals("几何证明", staleVm.seedCatalog.value?.point("junior-math-congruent-triangles")?.constellationName)

        // 损坏缓存：忽略并回退到内置 v3。
        cacheFile.writeText("{ not valid json", Charsets.UTF_8)
        val corruptVm = newViewModel()
        advanceUntilIdle()
        assertTrue(corruptVm.seedReady.value)
        assertEquals(3, corruptVm.seedCatalog.value?.version)
        assertEquals(128, corruptVm.seedCatalog.value?.points?.size)
    }

    @Test
    fun `remote v4 refresh replaces bundled v3 and offline fallback keeps v3`() = runTest(dispatcher) {
        val bundled = bundled()
        val remoteV4 = bundled.copy(
            version = 4,
            publishedAt = "2027-03-01",
            points = bundled.points.map {
                if (it.id == "junior-math-congruent-triangles") it.copy(constellationName = "远程星座") else it
            },
        )
        val store = remoteStore(remoteResponses(remoteV4, version = 4))
        val vm = newViewModel(catalogStore = store)
        advanceUntilIdle()

        assertTrue(vm.seedReady.value)
        val updated = vm.seedCatalog.value
        assertNotNull("远程 v4 应替换初始内置 v3", updated)
        assertEquals(4, updated!!.version)
        assertEquals("2027-03-01T00:00:00+08:00", updated.publishedAt)
        assertEquals("远程星座", updated.point("junior-math-congruent-triangles")?.constellationName)
        assertEquals("几何证明", updated.point("math-pythagorean")?.constellationName)
        assertEquals(128, updated.points.size)
        assertEquals(96, updated.points.count { it.constellationName.isNotEmpty() })
        // 更新后的目录写入缓存。
        val cache = store.loadCache()
        assertNotNull(cache)
        assertEquals(4, cache!!.version)
        assertEquals("远程星座", cache.point("junior-math-congruent-triangles")?.constellationName)

        // 离线/失败时：没有可用缓存则保留内置 v3（不被空数据覆盖）。
        cacheFile.delete()
        val offline = SeedCatalogStore(
            app,
            SupabaseConfig("https://example.supabase.co", "anon-test"),
        ) { throw IllegalStateException("offline") }
        val offlineVm = newViewModel(catalogStore = offline)
        advanceUntilIdle()
        assertTrue(offlineVm.seedReady.value)
        assertEquals(3, offlineVm.seedCatalog.value?.version)
        assertEquals("几何证明", offlineVm.seedCatalog.value?.point("junior-math-congruent-triangles")?.constellationName)
        assertNull(offline.loadCache())
    }

    @Test
    fun `remote v3 with same version as bundled is skipped and v3 stays loaded`() = runTest(dispatcher) {
        val bundled = bundled()
        val store = remoteStore(remoteResponses(bundled, version = 3))
        val vm = newViewModel(catalogStore = store)
        advanceUntilIdle()
        assertEquals(3, vm.seedCatalog.value?.version)
        assertEquals("几何证明", vm.seedCatalog.value?.point("junior-math-congruent-triangles")?.constellationName)
        assertNull("版本未提升不应写缓存", store.loadCache())
        assertTrue(vm.onboardingEnabled)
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
