package com.mychen.learnharness.ui

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.store.InMemoryReviewTestModeStore
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.ReviewTestModeStore
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import com.mychen.learnharness.review.Fsrs
import com.mychen.learnharness.review.ReviewReminderScheduling
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.review.ReviewTime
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
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 复习测试模式 ViewModel 接线：默认关、切换持久化、clearAllData 复位、
 * forceAllReviewsDue / forceReviewDue 调用 ReviewStore 并只在有变更时刷新/重排提醒。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReviewTestModeViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: LearnRepository
    private lateinit var reviewStore: ReviewStore
    private lateinit var storage: ReviewTestModeSettingsStorage
    private lateinit var chat: ReviewTestModeFakeChatService
    private lateinit var modeStore: InMemoryReviewTestModeStore
    private lateinit var viewModel: MainViewModel
    private var scheduleCalls = 0
    private var now = ReviewTime.atLocalTime("2027-01-01", 10, 0)
    private var idCounter = 0
    private val itemIds = mutableMapOf<String, String>()

    private val today: String get() = Fsrs.studyDay(now)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = LearnRepository(File(tempFolder.root, "data"), clock = { now })
        reviewStore = ReviewStore(File(tempFolder.root, "review"), clock = { now })
        storage = ReviewTestModeSettingsStorage(ModelSettings(apiKey = "sk-test"))
        chat = ReviewTestModeFakeChatService()
        modeStore = InMemoryReviewTestModeStore()
        scheduleCalls = 0
        itemIds.clear()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel(
        store: ReviewTestModeStore = modeStore,
        review: ReviewStore? = reviewStore,
    ): MainViewModel {
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            reviewStore = review,
            reviewTestModeStore = store,
            reminderScheduling = ReviewReminderScheduling { scheduleCalls++ },
        )
        return viewModel
    }

    private fun itemId(noteId: String): String = itemIds[noteId] ?: ReviewSources.itemIdFor(noteId)

    private fun currentItem(noteId: String) = reviewStore.currentState().items[itemId(noteId)]!!

    private fun addItems(vararg ids: String) {
        // 写入来源要点，避免 MainViewModel 启动 reconcile 时把无来源的复习条目当作“来源已删除”移除。
        val inputs = ids.map { NotePointInput(id = it, title = "要点 $it", content = "内容 $it") }
        val notes = repository.saveNotesForSession("s0", "旧课", 1, inputs)
        ids.zip(notes).forEach { (shortId, note) ->
            itemIds[shortId] = ReviewSources.itemIdFor(note.id)
            assertNotNull(reviewStore.addManual(note, now))
        }
    }

    private fun snooze(noteId: String, minutes: Int = 10) {
        assertTrue(reviewStore.snooze(itemId(noteId), minutes, now))
    }

    // -----------------------------------------------------------------------
    // 开关：默认 / 初值 / 切换持久化
    // -----------------------------------------------------------------------

    @Test
    fun `review test mode defaults off`() = runTest(dispatcher) {
        newViewModel()
        advanceUntilIdle()
        assertFalse(viewModel.reviewTestMode.value)
        assertFalse(modeStore.enabled())
    }

    @Test
    fun `review test mode initial value comes from store`() = runTest(dispatcher) {
        newViewModel(store = InMemoryReviewTestModeStore(initialEnabled = true))
        advanceUntilIdle()
        assertTrue(viewModel.reviewTestMode.value)
    }

    @Test
    fun `toggling review test mode updates state and persists across restart`() = runTest(dispatcher) {
        newViewModel()
        advanceUntilIdle()
        assertFalse(viewModel.reviewTestMode.value)

        viewModel.setReviewTestMode(true)
        assertTrue(viewModel.reviewTestMode.value)
        assertTrue("应写入本机存储", modeStore.enabled())

        // 模拟重启：新 ViewModel 读取同一 store；初值来自 store.enabled()。
        newViewModel(store = modeStore)
        assertTrue("重启后恢复开启", viewModel.reviewTestMode.value)
        advanceUntilIdle()

        viewModel.setReviewTestMode(false)
        assertFalse(viewModel.reviewTestMode.value)
        assertFalse(modeStore.enabled())
    }

    @Test
    fun `clear all data resets review test mode to off`() = runTest(dispatcher) {
        modeStore.setEnabled(true)
        newViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.reviewTestMode.value)

        viewModel.clearAllData()
        advanceUntilIdle()

        assertFalse(viewModel.reviewTestMode.value)
        assertFalse("清空数据后本机存储也应复位", modeStore.enabled())
    }

    // -----------------------------------------------------------------------
    // 全部立即到期
    // -----------------------------------------------------------------------

    @Test
    fun `force all reviews due changes active items clears snooze and triggers reminder reschedule`() = runTest(dispatcher) {
        addItems("n1", "n2", "n3")
        snooze("n1")
        snooze("n2")
        snooze("n3")
        assertTrue(reviewStore.setSuspended(itemId("n3"), true, now))
        val before1 = currentItem("n1")
        val before2 = currentItem("n2")
        val before3 = currentItem("n3")
        assertNotNull(before1.snoozeUntil)
        assertEquals(before1.fsrs.stability, before2.fsrs.stability, 0.0)

        newViewModel()
        advanceUntilIdle()
        val scheduledBefore = scheduleCalls

        val changed = viewModel.forceAllReviewsDue()
        advanceUntilIdle()

        assertEquals("仅未暂停的 n1/n2 被修改", 2, changed)
        val after1 = currentItem("n1")
        val after2 = currentItem("n2")
        val after3 = currentItem("n3")
        assertEquals(today, after1.dueDay)
        assertEquals(today, after2.dueDay)
        assertNull(after1.snoozeUntil)
        assertNull(after2.snoozeUntil)
        // 只改到期日/清 snooze：FSRS 其余字段保持原样。
        assertEquals(before1.fsrs.stability, after1.fsrs.stability, 0.0)
        assertEquals(before1.fsrs.difficulty, after1.fsrs.difficulty, 0.0)
        assertEquals(before1.fsrs.reps, after1.fsrs.reps)
        assertEquals(before1.history, after1.history)
        // 暂停项完全不动。
        assertTrue(after3.suspended)
        assertEquals(before3.dueDay, after3.dueDay)
        assertEquals(before3.snoozeUntil, after3.snoozeUntil)
        // UI 已刷新；提醒重排被触发。
        assertEquals(today, viewModel.review.value.items.first { it.id == itemId("n1") }.dueDay)
        assertTrue("有变更时应重排提醒", scheduleCalls > scheduledBefore)

        // 再次调用：已全部到期且无 snooze（暂停项仍跳过）→ 0，不重复重排。
        val scheduledAfterFirst = scheduleCalls
        assertEquals(0, viewModel.forceAllReviewsDue())
        advanceUntilIdle()
        assertEquals("无变更不应再次重排提醒", scheduledAfterFirst, scheduleCalls)
    }

    // -----------------------------------------------------------------------
    // 单个立即到期
    // -----------------------------------------------------------------------

    @Test
    fun `force review due changes only target clears snooze and triggers reminder reschedule`() = runTest(dispatcher) {
        addItems("n1", "n2", "n3")
        snooze("n1")
        snooze("n2")
        assertTrue(reviewStore.setSuspended(itemId("n3"), true, now))
        val before1 = currentItem("n1")
        val before2 = currentItem("n2")

        newViewModel()
        advanceUntilIdle()
        val scheduledBefore = scheduleCalls

        assertTrue(viewModel.forceReviewDue(itemId("n1")))
        advanceUntilIdle()

        val after1 = currentItem("n1")
        assertEquals(today, after1.dueDay)
        assertNull(after1.snoozeUntil)
        assertEquals(before1.fsrs.stability, after1.fsrs.stability, 0.0)
        assertEquals(before1.history, after1.history)
        // 其它条目不受影响。
        val after2 = currentItem("n2")
        assertEquals(before2.dueDay, after2.dueDay)
        assertEquals(before2.snoozeUntil, after2.snoozeUntil)
        assertEquals(today, viewModel.review.value.items.first { it.id == itemId("n1") }.dueDay)
        assertTrue("有变更时应重排提醒", scheduleCalls > scheduledBefore)
    }

    @Test
    fun `force review due fails for missing or paused items and does not reschedule`() = runTest(dispatcher) {
        addItems("n1")
        snooze("n1")
        assertTrue(reviewStore.setSuspended(itemId("n1"), true, now))
        newViewModel()
        advanceUntilIdle()
        val scheduledBefore = scheduleCalls

        assertFalse("不存在的条目", viewModel.forceReviewDue("missing-item"))
        assertFalse("暂停条目不可立即到期", viewModel.forceReviewDue(itemId("n1")))
        advanceUntilIdle()

        assertTrue(currentItem("n1").suspended)
        assertNotNull(currentItem("n1").snoozeUntil)
        assertEquals("失败操作不应重排提醒", scheduledBefore, scheduleCalls)
    }

    @Test
    fun `force review due on already due item is idempotent and skips reschedule`() = runTest(dispatcher) {
        addItems("n1")
        snooze("n1")
        newViewModel()
        advanceUntilIdle()
        // 先强制到期并清 snooze。
        assertTrue(viewModel.forceReviewDue(itemId("n1")))
        advanceUntilIdle()
        val scheduledBefore = scheduleCalls
        val before = currentItem("n1")

        // 再调用：已到期且无 snooze，不改数据/不重复重排，但仍视为有效操作（与 ReviewStore.forceDue 一致）。
        assertTrue(viewModel.forceReviewDue(itemId("n1")))
        advanceUntilIdle()
        assertEquals(before, currentItem("n1"))
        assertEquals(scheduledBefore, scheduleCalls)
    }

    @Test
    fun `force methods return zero or false when review store is unavailable`() = runTest(dispatcher) {
        newViewModel(review = null)
        advanceUntilIdle()
        assertEquals(0, viewModel.forceAllReviewsDue())
        assertFalse(viewModel.forceReviewDue("any"))
    }
}

// ---------------------------------------------------------------------------
// 测试替身
// ---------------------------------------------------------------------------

private class ReviewTestModeSettingsStorage(
    var settings: ModelSettings = ModelSettings(),
) : SettingsStorage {
    override fun load(): ModelSettings = settings
    override fun save(settings: ModelSettings) {
        this.settings = settings
    }

    override fun clear() {
        settings = ModelSettings()
    }
}

private class ReviewTestModeFakeChatService : ChatService {
    override fun streamChat(
        settings: ModelSettings,
        request: com.mychen.learnharness.domain.prompt.PromptRequest,
    ): Flow<StreamEvent> = flowOf(StreamEvent.Finished("stop"))

    override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
        ConnectionTestResult(success = true, message = "ok")
}
