package com.mychen.learnharness.ui

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.store.InMemoryProStore
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import com.mychen.learnharness.voice.AsrError
import com.mychen.learnharness.voice.AsrResult
import com.mychen.learnharness.voice.AsrService
import com.mychen.learnharness.voice.InMemoryVoiceSettingsStore
import com.mychen.learnharness.voice.LocalAsrEngine
import com.mychen.learnharness.voice.LocalAsrModelManager
import com.mychen.learnharness.voice.LocalAsrState
import com.mychen.learnharness.voice.ProAsrService
import com.mychen.learnharness.voice.RecordOutcome
import com.mychen.learnharness.voice.VoiceInputPreference
import com.mychen.learnharness.voice.VoiceInputSource
import com.mychen.learnharness.voice.VoiceRecorder
import com.mychen.learnharness.voice.VoiceState
import com.mychen.learnharness.voice.WavEncoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * 新语音来源优先级（总开关开启时）：自备 Key → Pro 语音 → 本地模型 → NONE；
 * 覆盖 ViewModel 三来源路由、Pro 60 秒上限与提示、Pro 失败不回退、开关关闭拒绝录音。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class VoiceSourceViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: LearnRepository
    private lateinit var storage: VoiceSourceSettingsStorage
    private lateinit var chat: VoiceSourceFakeChatService
    private lateinit var recorder: VoiceSourceFakeRecorder
    private lateinit var cloudAsr: VoiceSourceFakeCloudAsr
    private lateinit var localEngine: VoiceSourceFakeLocalEngine
    private lateinit var localManager: VoiceSourceFakeLocalManager
    private lateinit var proAsr: VoiceSourceFakeProAsr
    private lateinit var proStore: InMemoryProStore
    private lateinit var proActive: MutableStateFlow<Boolean>
    private lateinit var voiceStore: InMemoryVoiceSettingsStore
    private lateinit var viewModel: MainViewModel
    private var now = 1_000L
    private var idCounter = 0

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = LearnRepository(tempFolder.root, clock = { now })
        // 已配置模型服务，但无自备 DeepSeek 语音 Key（非 DeepSeek 服务商且未填独立 ASR Key）。
        storage = VoiceSourceSettingsStorage(baseSettings())
        chat = VoiceSourceFakeChatService()
        recorder = VoiceSourceFakeRecorder()
        cloudAsr = VoiceSourceFakeCloudAsr()
        localEngine = VoiceSourceFakeLocalEngine()
        localManager = VoiceSourceFakeLocalManager(LocalAsrState.NotInstalled)
        proAsr = VoiceSourceFakeProAsr()
        proStore = InMemoryProStore(initialToken = "ljpro_test")
        proActive = MutableStateFlow(false)
        voiceStore = InMemoryVoiceSettingsStore(VoiceInputPreference(userSet = true, enabled = true))
        viewModel = buildViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun baseSettings(): ModelSettings = ModelSettings(
        provider = ProviderPreset.OPENAI,
        baseUrl = "https://api.openai.com/v1",
        model = "gpt-4o-mini",
        apiKey = "sk-openai",
    )

    private fun buildViewModel(
        repo: LearnRepository = repository,
        settingsStorage: SettingsStorage = storage,
        voiceSettingsStore: InMemoryVoiceSettingsStore = voiceStore,
        proStoreOverride: InMemoryProStore = proStore,
        proActiveFlow: StateFlow<Boolean> = proActive,
    ): MainViewModel = MainViewModel(
        repository = repo,
        settingsStorage = settingsStorage,
        chatService = chat,
        ioDispatcher = dispatcher,
        clock = { now },
        idGenerator = { "id-${++idCounter}" },
        streamPersistIntervalMs = 0L,
        voiceRecorder = recorder,
        asrService = cloudAsr,
        localAsrEngine = localEngine,
        localAsrManager = localManager,
        proAsrService = proAsr,
        voiceSettingsStore = voiceSettingsStore,
        proActiveOverride = proActiveFlow,
        proStore = proStoreOverride,
    )

    private fun TestScope.collectEvents(): MutableList<String> {
        val events = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events += it }
        }
        return events
    }

    private fun TestScope.newSession(): String {
        advanceUntilIdle()
        val id = viewModel.startLearning("语音来源测试", "", false)!!
        advanceUntilIdle()
        return id
    }

    private fun currentSession(id: String) = viewModel.sessions.value.first { it.id == id }

    private fun wavBytes(): ByteArray = WavEncoder.encode(ByteArray(6400))

    private fun enableOwnKey(key: String = "sk-own-asr"): Unit {
        assertTrue(viewModel.saveSettings(baseSettings().copy(deepseekAsrKey = key)))
    }

    private fun TestScope.enablePro() {
        proActive.value = true
        advanceUntilIdle()
    }

    // -----------------------------------------------------------------------
    // 路由优先级
    // -----------------------------------------------------------------------

    @Test
    fun `source flow follows enabled own key then pro then local then none`() = runTest(dispatcher) {
        advanceUntilIdle()
        assertEquals("默认无来源", VoiceInputSource.NONE, viewModel.voiceInputSource.value)

        // 只有本地：无自备 Key、无 Pro → 本地。
        localManager.setState(LocalAsrState.Ready)
        advanceUntilIdle()
        assertEquals(VoiceInputSource.LOCAL, viewModel.voiceInputSource.value)

        // Pro 有效且有凭证：Pro 优先于本地。
        enablePro()
        assertEquals(VoiceInputSource.PRO, viewModel.voiceInputSource.value)

        // 自备 Key：优先于 Pro 与本地。
        enableOwnKey()
        advanceUntilIdle()
        assertEquals(VoiceInputSource.CLOUD, viewModel.voiceInputSource.value)

        // 关闭总开关：一律 NONE。
        viewModel.setVoiceInputEnabled(false)
        advanceUntilIdle()
        assertEquals(VoiceInputSource.NONE, viewModel.voiceInputSource.value)
        assertFalse(viewModel.voiceInputEnabled.value)

        // 重新打开：仍按优先级。
        viewModel.setVoiceInputEnabled(true)
        advanceUntilIdle()
        assertEquals(VoiceInputSource.CLOUD, viewModel.voiceInputSource.value)
    }

    @Test
    fun `own key wins over pro and local and calls deepseek directly`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        localManager.setState(LocalAsrState.Ready)
        enablePro()
        enableOwnKey("sk-own-asr")
        advanceUntilIdle()
        assertEquals(VoiceInputSource.CLOUD, viewModel.voiceInputSource.value)

        val wav = wavBytes()
        recorder.outcome = RecordOutcome.Success(wav, 200L)
        cloudAsr.result = AsrResult.Success("自备 Key 转写")
        proAsr.result = AsrResult.Success("Pro 不应被调用")
        localEngine.result = AsrResult.Success("本地不应被调用")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals("自备 Key 应走 DeepSeek 直连", 1, cloudAsr.calls.size)
        assertEquals("sk-own-asr", cloudAsr.calls.single().first)
        assertTrue("自备 Key 优先时不应调用 Pro 代理", proAsr.calls.isEmpty())
        assertTrue("自备 Key 优先时不应调用本地模型", localEngine.calls.isEmpty())
        assertEquals("自备 Key 转写", currentSession(id).draft)
        assertEquals(listOf(120_000L), recorder.limits)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `pro wins over ready local model when no own key and uses pro token with 60s limit`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        localManager.setState(LocalAsrState.Ready)
        enablePro()
        assertEquals(VoiceInputSource.PRO, viewModel.voiceInputSource.value)

        val wav = wavBytes()
        recorder.gate = CompletableDeferred()
        recorder.outcome = RecordOutcome.Success(wav, 5_000L)
        proAsr.result = AsrResult.Success("Pro 转写结果")
        proAsr.gate = CompletableDeferred()
        localEngine.result = AsrResult.Success("本地不应被调用")
        cloudAsr.result = AsrResult.Success("直连不应被调用")

        viewModel.startVoiceRecording(id)
        runCurrent()
        val recording = viewModel.voiceState.value
        assertTrue(recording is VoiceState.Recording)
        assertEquals(VoiceInputSource.PRO, (recording as VoiceState.Recording).source)
        assertEquals("Pro 来源最长 60 秒", listOf(60_000L), recorder.limits)
        assertTrue(cloudAsr.calls.isEmpty())
        assertTrue(proAsr.calls.isEmpty())

        // 停止录音：进入 Pro 转写态；把 Pro 凭证交给发布者代理，不使用用户 Key。
        recorder.requestStop()
        runCurrent()
        assertEquals(VoiceState.ProTranscribing, viewModel.voiceState.value)
        assertEquals(1, proAsr.calls.size)
        assertEquals("ljpro_test", proAsr.calls.single().first)
        assertTrue(wav.contentEquals(proAsr.calls.single().second))
        assertTrue("Pro 来源不应调用 DeepSeek 直连", cloudAsr.calls.isEmpty())
        assertTrue("Pro 优先于本地模型", localEngine.calls.isEmpty())

        proAsr.gate?.complete(Unit)
        advanceUntilIdle()
        assertEquals("Pro 转写结果", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `pro without local token falls through to local model`() = runTest(dispatcher) {
        advanceUntilIdle()
        proStore.clearAll()
        localManager.setState(LocalAsrState.Ready)
        enablePro() // 模拟 proState.active=true，但本机无 Pro 凭证
        assertEquals("Pro 无本机凭证时不可用", VoiceInputSource.LOCAL, viewModel.voiceInputSource.value)

        val id = newSession()
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.result = AsrResult.Success("本地结果")
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals(1, localEngine.calls.size)
        assertTrue(proAsr.calls.isEmpty())
        assertTrue(cloudAsr.calls.isEmpty())
        assertEquals("本地结果", currentSession(id).draft)
    }

    @Test
    fun `pro failure surfaces pro error and does not fall back to local or cloud`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        localManager.setState(LocalAsrState.Ready)
        enablePro()
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        proAsr.result = AsrResult.Failure(
            AsrError("理阶 Pro 语音额度已用完或请求过于频繁（HTTP 429），请稍后重试。", 429),
        )

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertTrue(events.any { it.contains("理阶 Pro 语音额度已用完") })
        assertTrue("Pro 失败不应改用本地", localEngine.calls.isEmpty())
        assertTrue("Pro 失败不应改用 DeepSeek 直连", cloudAsr.calls.isEmpty())
        assertEquals("", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
    }

    // -----------------------------------------------------------------------
    // Pro 60 秒上限 / 提示
    // -----------------------------------------------------------------------

    @Test
    fun `pro auto-stop reports 60 second limit and still appends draft`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        enablePro()
        recorder.outcome = RecordOutcome.Success(wavBytes(), 60_000L, autoStopped = true)
        proAsr.result = AsrResult.Success("Pro 长录音转写")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertTrue(events.any { it.contains("60 秒") && it.contains("自动停止") })
        assertFalse("Pro 不应提示 120 秒上限", events.any { it.contains("120 秒") })
        assertEquals("Pro 来源录音上限应为 60 秒", listOf(60_000L), recorder.limits)
        assertEquals("Pro 长录音转写", currentSession(id).draft)
        assertEquals(1, proAsr.calls.size)
    }

    @Test
    fun `local and own key paths still use 120 second limit`() = runTest(dispatcher) {
        val id = newSession()
        localManager.setState(LocalAsrState.Ready)
        advanceUntilIdle()
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.result = AsrResult.Success("本地")
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals(listOf(120_000L), recorder.limits)

        enableOwnKey()
        advanceUntilIdle()
        recorder.limits.clear()
        cloudAsr.result = AsrResult.Success("云端")
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals(listOf(120_000L), recorder.limits)
    }

    // -----------------------------------------------------------------------
    // 开关关闭 / 开关开但无来源
    // -----------------------------------------------------------------------

    @Test
    fun `switch off refuses recording even with every source available`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        localManager.setState(LocalAsrState.Ready)
        enablePro()
        enableOwnKey()
        advanceUntilIdle()
        assertEquals(VoiceInputSource.CLOUD, viewModel.voiceInputSource.value)

        viewModel.setVoiceInputEnabled(false)
        advanceUntilIdle()
        assertEquals(VoiceInputSource.NONE, viewModel.voiceInputSource.value)
        assertFalse(viewModel.voiceInputEnabled.value)

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals(0, recorder.startCalls)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(cloudAsr.calls.isEmpty())
        assertTrue(proAsr.calls.isEmpty())
        assertTrue(localEngine.calls.isEmpty())
        assertTrue(events.any { it.contains("语音输入已关闭") })
    }

    @Test
    fun `switch on without any source refuses recording and explains how to configure`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        proStore.clearAll()
        advanceUntilIdle()
        assertTrue(viewModel.voiceInputEnabled.value)
        assertEquals(VoiceInputSource.NONE, viewModel.voiceInputSource.value)

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals(0, recorder.startCalls)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(events.any { it.contains("没有可用的识别来源") })
        assertTrue(events.any { it.contains("DeepSeek 语音识别 Key") })
        assertTrue(events.any { it.contains("Pro 语音") })
        assertTrue(events.any { it.contains("本地语音模型") })
    }

    @Test
    fun `pro recording can be cancelled while transcribing without writing draft`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        enablePro()
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        proAsr.result = AsrResult.Success("不应写入")
        proAsr.gate = CompletableDeferred()

        viewModel.startVoiceRecording(id)
        runCurrent()
        assertEquals(VoiceState.ProTranscribing, viewModel.voiceState.value)
        assertEquals(1, proAsr.calls.size)

        viewModel.cancelVoiceTranscription()
        advanceUntilIdle()

        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("", currentSession(id).draft)
        assertTrue("Pro 请求应被取消", proAsr.cancelCalls >= 1)
        assertTrue(events.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 「语音输入」总开关默认/手动/持久化
    // -----------------------------------------------------------------------

    @Test
    fun `switch defaults to pro tier membership when never manually set`() = runTest(dispatcher) {
        val store = InMemoryVoiceSettingsStore() // userSet=false
        val settings = VoiceSourceSettingsStorage(baseSettings())
        val vm = buildViewModel(
            repo = LearnRepository(tempFolder.newFolder("switch-default"), clock = { now }),
            settingsStorage = settings,
            voiceSettingsStore = store,
        )
        advanceUntilIdle()
        assertFalse("非 Pro 默认关闭", vm.voiceInputEnabled.value)
        assertEquals(LocalAsrState.NotInstalled, localManager.state.value)

        // 选择高级教师 → 默认自动开启。
        assertTrue(vm.saveSettings(ProTier.settings("https://proj.supabase.co", now)))
        advanceUntilIdle()
        assertTrue("高级教师默认开启", vm.voiceInputEnabled.value)

        // 切回普通老师（自定义/初级）→ 未手动设置过，默认自动关闭。
        assertTrue(vm.saveSettings(baseSettings()))
        advanceUntilIdle()
        assertFalse("切回非 Pro 默认关闭", vm.voiceInputEnabled.value)
        assertFalse("未手动切换不写 userSet", store.preference.userSet)
    }

    @Test
    fun `pro settings on startup default switch on without manual preference`() = runTest(dispatcher) {
        val store = InMemoryVoiceSettingsStore()
        val proSettings = ProTier.settings("https://proj.supabase.co", now)
        val vm = buildViewModel(
            repo = LearnRepository(tempFolder.newFolder("switch-pro-start"), clock = { now }),
            settingsStorage = VoiceSourceSettingsStorage(proSettings),
            voiceSettingsStore = store,
        )
        advanceUntilIdle()
        assertTrue("Pro 设置默认开启", vm.voiceInputEnabled.value)
        assertFalse(store.preference.userSet)
    }

    @Test
    fun `manual switch persists and overrides automatic pro default`() = runTest(dispatcher) {
        val store = InMemoryVoiceSettingsStore() // userSet=false
        val settings = VoiceSourceSettingsStorage(baseSettings())
        val repo = LearnRepository(tempFolder.newFolder("switch-manual"), clock = { now })
        val vm = buildViewModel(repo = repo, settingsStorage = settings, voiceSettingsStore = store)
        advanceUntilIdle()
        assertFalse(vm.voiceInputEnabled.value)

        // 手动开启：persist userSet=true, enabled=true；之后切到 Pro 也保持手动值。
        vm.setVoiceInputEnabled(true)
        advanceUntilIdle()
        assertTrue(vm.voiceInputEnabled.value)
        assertEquals(VoiceInputPreference(userSet = true, enabled = true), store.preference)
        assertTrue(vm.saveSettings(ProTier.settings("https://proj.supabase.co", now)))
        advanceUntilIdle()
        assertTrue("手动开启后切到 Pro 仍为开", vm.voiceInputEnabled.value)
        assertTrue(vm.saveSettings(baseSettings()))
        advanceUntilIdle()
        assertTrue("手动开启后切回普通老师仍为开", vm.voiceInputEnabled.value)

        // 模拟重启：新 ViewModel 读取同一偏好，手动开启保留。
        val vm2 = buildViewModel(
            repo = LearnRepository(tempFolder.newFolder("switch-manual-restart"), clock = { now }),
            settingsStorage = VoiceSourceSettingsStorage(baseSettings()),
            voiceSettingsStore = store,
        )
        advanceUntilIdle()
        assertTrue("重启后恢复手动开启", vm2.voiceInputEnabled.value)

        // 手动关闭：即使 Pro 设置默认应为开，也以手动选择为准。
        vm2.setVoiceInputEnabled(false)
        assertTrue(vm2.saveSettings(ProTier.settings("https://proj.supabase.co", now)))
        advanceUntilIdle()
        assertFalse("手动关闭后切到 Pro 仍为关", vm2.voiceInputEnabled.value)
        assertEquals(VoiceInputPreference(userSet = true, enabled = false), store.preference)
        assertEquals(VoiceInputSource.NONE, vm2.voiceInputSource.value)

        val vm3 = buildViewModel(
            repo = LearnRepository(tempFolder.newFolder("switch-manual-off-restart"), clock = { now }),
            settingsStorage = VoiceSourceSettingsStorage(ProTier.settings("https://proj.supabase.co", now)),
            voiceSettingsStore = store,
        )
        advanceUntilIdle()
        assertFalse("重启后仍保持手动关闭（覆盖 Pro 默认）", vm3.voiceInputEnabled.value)
    }

    @Test
    fun `clear all data resets manual switch preference and settings`() = runTest(dispatcher) {
        val store = InMemoryVoiceSettingsStore(VoiceInputPreference(userSet = true, enabled = true))
        val settings = VoiceSourceSettingsStorage(baseSettings())
        val vm = buildViewModel(
            repo = LearnRepository(tempFolder.newFolder("switch-clear"), clock = { now }),
            settingsStorage = settings,
            voiceSettingsStore = store,
        )
        advanceUntilIdle()
        assertTrue(vm.voiceInputEnabled.value)

        vm.clearAllData()
        advanceUntilIdle()
        assertEquals(VoiceInputPreference(), store.preference)
        assertFalse("清空数据后回到未手动设置、非 Pro → 默认关闭", vm.voiceInputEnabled.value)
        assertEquals(LocalAsrState.NotInstalled, vm.localAsrState.value)
    }

    @Test
    fun `downloading local model never changes the voice input switch`() = runTest(dispatcher) {
        advanceUntilIdle()
        viewModel.setVoiceInputEnabled(false)
        assertFalse(viewModel.voiceInputEnabled.value)

        viewModel.downloadLocalAsrModel()
        advanceUntilIdle()
        assertFalse("下载本地模型不应自动打开语音输入", viewModel.voiceInputEnabled.value)
        assertFalse(voiceStore.preference.enabled)

        viewModel.setVoiceInputEnabled(true)
        viewModel.downloadLocalAsrModel()
        advanceUntilIdle()
        assertTrue("下载本地模型也不应关闭已开启的语音输入", viewModel.voiceInputEnabled.value)
        assertTrue(voiceStore.preference.enabled)
    }

    @Test
    fun `pro source check uses pro tier settings helper`() {
        val pro = ProTier.settings("https://proj.supabase.co", 5L, deepseekAsrKey = "sk-asr")
        assertTrue(ProTier.isPro(pro))
        assertEquals("sk-asr", pro.deepseekAsrKey)
        assertEquals("https://proj.supabase.co/functions/v1/pro-llm/v1/tools/asr", ProTier.asrUrl("https://proj.supabase.co"))
    }
}

// ---------------------------------------------------------------------------
// 测试替身
// ---------------------------------------------------------------------------

private class VoiceSourceFakeLocalManager(initial: LocalAsrState) : LocalAsrModelManager {
    private val _state = MutableStateFlow(initial)
    override val state: StateFlow<LocalAsrState> = _state
    override fun download() = Unit
    override fun cancelDownload() = Unit
    override fun delete() = Unit

    fun setState(state: LocalAsrState) {
        _state.value = state
    }
}

private class VoiceSourceFakeLocalEngine : LocalAsrEngine {
    val calls = mutableListOf<ByteArray>()
    var result: AsrResult = AsrResult.Success("本地识别")
    override suspend fun transcribe(wav: ByteArray): AsrResult {
        calls += wav
        return result
    }
}

private class VoiceSourceFakeProAsr : ProAsrService {
    val calls = mutableListOf<Pair<String, ByteArray>>()
    var result: AsrResult = AsrResult.Success("Pro 识别")
    var gate: CompletableDeferred<Unit>? = null
    var cancelCalls = 0

    override suspend fun transcribe(proToken: String, wav: ByteArray, fileName: String): AsrResult {
        calls += proToken to wav
        try {
            gate?.await()
        } catch (e: CancellationException) {
            cancelCalls++
            throw e
        }
        return result
    }
}

private class VoiceSourceFakeCloudAsr : AsrService {
    val calls = mutableListOf<Pair<String, ByteArray>>()
    var result: AsrResult = AsrResult.Success("云端识别")
    override suspend fun transcribe(apiKey: String, wav: ByteArray, fileName: String): AsrResult {
        calls += apiKey to wav
        return result
    }
}

private class VoiceSourceFakeRecorder : VoiceRecorder {
    var startCalls = 0
    var stopRequests = 0
    var cancelCalls = 0
    val limits = mutableListOf<Long>()
    var outcome: RecordOutcome = RecordOutcome.Success(WavEncoder.encode(ByteArray(6400)), 200L)
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun record(onTick: (elapsedMs: Long) -> Unit, maxDurationMs: Long): RecordOutcome {
        startCalls++
        limits += maxDurationMs
        onTick(200L)
        gate?.await()
        return outcome
    }

    override fun requestStop() {
        stopRequests++
        gate?.complete(Unit)
    }

    override fun cancel() {
        cancelCalls++
        gate?.complete(Unit)
    }
}

private class VoiceSourceFakeChatService : ChatService {
    var streamHandler: (ModelSettings, com.mychen.learnharness.domain.prompt.PromptRequest) -> Flow<StreamEvent> =
        { _, _ -> flowOf(StreamEvent.Content("好的。"), StreamEvent.Finished("stop")) }

    override fun streamChat(
        settings: ModelSettings,
        request: com.mychen.learnharness.domain.prompt.PromptRequest,
    ): Flow<StreamEvent> = streamHandler(settings, request)

    override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
        ConnectionTestResult(success = true, message = "ok")
}

private class VoiceSourceSettingsStorage(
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
