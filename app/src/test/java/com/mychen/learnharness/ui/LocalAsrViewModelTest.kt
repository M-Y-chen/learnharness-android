package com.mychen.learnharness.ui

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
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
 * 本地语音（SenseVoice）在 ViewModel 中的路由与状态测试：
 * 本地优先、云端回退、两者皆无拒绝、仅本地可用（无 Key）、本地失败不静默回退云端、取消与模型管理委托。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LocalAsrViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: LearnRepository
    private lateinit var storage: InMemoryLocalVoiceSettingsStorage
    private lateinit var chat: LocalVoiceFakeChatService
    private lateinit var recorder: LocalFakeVoiceRecorder
    private lateinit var cloudAsr: LocalFakeAsrService
    private lateinit var localEngine: LocalFakeLocalAsrEngine
    private lateinit var manager: FakeLocalAsrModelManager
    private lateinit var viewModel: MainViewModel
    private var now = 1_000L
    private var idCounter = 0

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = LearnRepository(tempFolder.root, clock = { now })
        // 已配置模型服务（可创建会话），但使用非 DeepSeek 服务商且未填独立语音 Key → 云端 ASR 不可用。
        storage = InMemoryLocalVoiceSettingsStorage(
            ModelSettings(
                provider = ProviderPreset.OPENAI,
                baseUrl = "https://api.openai.com/v1",
                model = "gpt-4o-mini",
                apiKey = "sk-openai",
            ),
        )
        chat = LocalVoiceFakeChatService()
        recorder = LocalFakeVoiceRecorder()
        cloudAsr = LocalFakeAsrService()
        localEngine = LocalFakeLocalAsrEngine()
        manager = FakeLocalAsrModelManager(LocalAsrState.NotInstalled)
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            voiceRecorder = recorder,
            asrService = cloudAsr,
            localAsrEngine = localEngine,
            localAsrManager = manager,
            // 非 Pro 默认关闭：本地/云端路径测试显式开启「语音输入」总开关。
            voiceSettingsStore = InMemoryVoiceSettingsStore(VoiceInputPreference(userSet = true, enabled = true)),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.collectEvents(): MutableList<String> {
        val events = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events += it }
        }
        return events
    }

    private fun TestScope.newSession(): String {
        advanceUntilIdle()
        val id = viewModel.startLearning("语音测试", "", false)!!
        advanceUntilIdle()
        return id
    }

    private fun currentSession(id: String) = viewModel.sessions.value.first { it.id == id }

    private fun wavBytes(): ByteArray = WavEncoder.encode(ByteArray(6400))

    private fun TestScope.enableCloudKey(key: String = "sk-cloud"): Unit {
        assertTrue(
            viewModel.saveSettings(
                ModelSettings(
                    provider = ProviderPreset.DEEPSEEK,
                    baseUrl = "https://api.deepseek.com",
                    model = "deepseek-chat",
                    apiKey = key,
                ),
            ),
        )
        advanceUntilIdle()
    }

    // -----------------------------------------------------------------------
    // 本地优先
    // -----------------------------------------------------------------------

    @Test
    fun `local model ready without any cloud key uses local engine and shows local transcribing`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        viewModel.updateDraft(id, "请解释")
        manager.setState(LocalAsrState.Ready)
        val wav = wavBytes()
        recorder.outcome = RecordOutcome.Success(wav, 200L)
        localEngine.result = AsrResult.Success("贝叶斯定理")
        localEngine.gate = CompletableDeferred()
        val messagesBefore = currentSession(id).messages.size
        val requestsBefore = chat.requests.size

        viewModel.startVoiceRecording(id)
        runCurrent()

        // 本地识别进行中：使用 LocalTranscribing，不出现云端 Transcribing；云端服务完全不被调用。
        assertEquals(VoiceState.LocalTranscribing, viewModel.voiceState.value)
        assertTrue("无 Key 也不应调用云端", cloudAsr.calls.isEmpty())
        assertEquals(1, localEngine.calls.size)
        assertEquals("本地来源最长 120 秒", listOf(120_000L), recorder.limits)
        assertTrue("应把录音 WAV 交给本地引擎", wav.contentEquals(localEngine.calls.single()))

        localEngine.gate?.complete(Unit)
        advanceUntilIdle()

        assertEquals("请解释贝叶斯定理", currentSession(id).draft)
        assertEquals("不应自动发送消息", messagesBefore, currentSession(id).messages.size)
        assertEquals("不应触发模型请求", requestsBefore, chat.requests.size)
        assertFalse(viewModel.generation.value.isGenerating)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue("本地识别不应使用云端", cloudAsr.calls.isEmpty())
        assertTrue("本地成功不应提示错误", events.isEmpty())
    }

    @Test
    fun `own deepseek key wins over ready local model`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        enableCloudKey("sk-cloud")
        manager.setState(LocalAsrState.Ready)
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.result = AsrResult.Success("本地不应出现")
        cloudAsr.result = AsrResult.Success("云端结果")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        // 新优先级：自备 Key → Pro 语音 → 本地模型；自备 Key 生效时即使本地就绪也走云端直连。
        assertEquals(1, cloudAsr.calls.size)
        assertEquals("sk-cloud", cloudAsr.calls.single().first)
        assertTrue("自备 Key 优先于本地模型", localEngine.calls.isEmpty())
        assertEquals("云端结果", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `local auto-stop reports toast and still appends to draft`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        manager.setState(LocalAsrState.Ready)
        recorder.outcome = RecordOutcome.Success(wavBytes(), 120_000L, autoStopped = true)
        localEngine.result = AsrResult.Success("长录音转写")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals("长录音转写", currentSession(id).draft)
        assertTrue(events.any { it.contains("自动停止") })
        assertTrue(cloudAsr.calls.isEmpty())
    }

    @Test
    fun `recording source is pinned at start so a higher priority key added mid recording does not switch to cloud`() =
        runTest(dispatcher) {
            val events = collectEvents()
            val id = newSession()
            // 开始时：无自备 Key、无 Pro、本地已就绪 → 本地离线识别。
            manager.setState(LocalAsrState.Ready)
            recorder.gate = CompletableDeferred()
            recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
            cloudAsr.result = AsrResult.Success("云端不应出现")
            localEngine.result = AsrResult.Success("本地结果")

            viewModel.startVoiceRecording(id)
            runCurrent()
            val recording = viewModel.voiceState.value
            assertTrue(recording is VoiceState.Recording)
            assertEquals(VoiceInputSource.LOCAL, (recording as VoiceState.Recording).source)

            // 录音期间填入自备 DeepSeek Key（更高优先级）；本次录音仍固定为开始时确定的本地来源，不意外上传。
            assertTrue(
                viewModel.saveSettings(
                    ModelSettings(
                        provider = ProviderPreset.DEEPSEEK,
                        baseUrl = "https://api.deepseek.com",
                        model = "deepseek-chat",
                        apiKey = "sk-mid-recording",
                    ),
                ),
            )
            advanceUntilIdle()
            recorder.requestStop()
            advanceUntilIdle()

            assertEquals(1, localEngine.calls.size)
            assertTrue("录音期间新增自备 Key 不应改变本次来源", cloudAsr.calls.isEmpty())
            assertEquals("本地结果", currentSession(id).draft)
            assertEquals(VoiceState.Idle, viewModel.voiceState.value)
            assertTrue(events.isEmpty())
        }

    // -----------------------------------------------------------------------
    // 云端回退 / 隐藏
    // -----------------------------------------------------------------------

    @Test
    fun `local not installed falls back to cloud when deepseek key is available`() = runTest(dispatcher) {
        val id = newSession()
        enableCloudKey("sk-cloud")
        manager.setState(LocalAsrState.NotInstalled)
        val wav = wavBytes()
        recorder.outcome = RecordOutcome.Success(wav, 200L)
        cloudAsr.result = AsrResult.Success("云端转写")
        cloudAsr.gate = CompletableDeferred()

        viewModel.startVoiceRecording(id)
        runCurrent()

        assertEquals(VoiceState.Transcribing, viewModel.voiceState.value)
        assertTrue("本地未安装不应调用本地引擎", localEngine.calls.isEmpty())
        assertEquals(1, cloudAsr.calls.size)
        assertEquals("sk-cloud", cloudAsr.calls.single().first)
        assertTrue(wav.contentEquals(cloudAsr.calls.single().second))

        cloudAsr.gate?.complete(Unit)
        advanceUntilIdle()
        assertEquals("云端转写", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
    }

    @Test
    fun `no local model and no cloud key refuses recording with guidance`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        manager.setState(LocalAsrState.NotInstalled)

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals(0, recorder.startCalls)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(localEngine.calls.isEmpty())
        assertTrue(cloudAsr.calls.isEmpty())
        assertTrue(events.any { it.contains("本地语音模型") })
        assertTrue(events.any { it.contains("DeepSeek 语音识别 Key") })
    }

    @Test
    fun `downloading or failed model state does not count as local ready`() = runTest(dispatcher) {
        val id = newSession()
        manager.setState(LocalAsrState.Downloading(10L, 100L))
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals("下载中无 Key 不可录音", 0, recorder.startCalls)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)

        manager.setState(LocalAsrState.Failed("下载失败"))
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals("失败状态无 Key 不可录音", 0, recorder.startCalls)
        assertTrue(localEngine.calls.isEmpty())
        assertTrue(cloudAsr.calls.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 本地失败 / 取消
    // -----------------------------------------------------------------------

    @Test
    fun `local failure reports chinese error and never silently falls back to cloud`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        manager.setState(LocalAsrState.Ready)
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.result = AsrResult.Failure(AsrError("本地语音识别模型未安装或已被删除，请到设置重新下载。"))
        localEngine.gate = CompletableDeferred()

        viewModel.startVoiceRecording(id)
        runCurrent()
        assertEquals(VoiceState.LocalTranscribing, viewModel.voiceState.value)
        // 识别进行中才填入自备 Key：本次来源已固定为本地，失败后也不得静默改用云端上传。
        enableCloudKey("sk-cloud")
        localEngine.gate?.complete(Unit)
        advanceUntilIdle()

        assertTrue(events.any { it.contains("本地语音识别模型未安装") })
        assertEquals("本地失败不应改用云端上传", 0, cloudAsr.calls.size)
        assertEquals("", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
    }

    @Test
    fun `local engine throwing exception is mapped to failure without crash`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        manager.setState(LocalAsrState.Ready)
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.throwable = IllegalStateException("native boom")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertTrue(events.any { it.contains("本地语音识别失败") && it.contains("native boom") })
        assertEquals("", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
    }

    @Test
    fun `cancel local transcription discards result and resets state`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        manager.setState(LocalAsrState.Ready)
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.gate = CompletableDeferred()
        localEngine.result = AsrResult.Success("不应写入")

        viewModel.startVoiceRecording(id)
        runCurrent()
        assertEquals(VoiceState.LocalTranscribing, viewModel.voiceState.value)
        assertEquals(1, localEngine.calls.size)

        viewModel.cancelVoiceTranscription()
        advanceUntilIdle()

        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("", currentSession(id).draft)
        assertTrue("本地识别协程应被取消", localEngine.cancelCalls >= 1)
        assertTrue(cloudAsr.calls.isEmpty())
        assertTrue(events.isEmpty())
    }

    @Test
    fun `send and chat close while local transcribing are guarded and cancel local job`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        manager.setState(LocalAsrState.Ready)
        recorder.outcome = RecordOutcome.Success(wavBytes(), 200L)
        localEngine.gate = CompletableDeferred()
        localEngine.result = AsrResult.Success("不应写入")

        viewModel.startVoiceRecording(id)
        runCurrent()
        val messagesBefore = currentSession(id).messages.size

        viewModel.sendMessage(id, "插队消息")
        advanceUntilIdle()
        assertEquals(messagesBefore, currentSession(id).messages.size)
        assertTrue(events.any { it.contains("正在处理语音输入") })

        // 离开会话页：取消本地识别、复位状态、不写草稿。
        viewModel.onChatClosed()
        advanceUntilIdle()
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("", currentSession(id).draft)
        assertTrue(localEngine.cancelCalls >= 1)
        assertTrue(cloudAsr.calls.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 模型状态与管理操作委托
    // -----------------------------------------------------------------------

    @Test
    fun `view model exposes manager state and delegates download cancel delete`() = runTest(dispatcher) {
        advanceUntilIdle()
        assertEquals(LocalAsrState.NotInstalled, viewModel.localAsrState.value)

        val downloading = LocalAsrState.Downloading(123L, 456L)
        manager.setState(downloading)
        assertEquals(downloading, viewModel.localAsrState.value)

        viewModel.downloadLocalAsrModel()
        viewModel.cancelLocalAsrModelDownload()
        viewModel.deleteLocalAsrModel()

        assertEquals(1, manager.downloadCalls)
        assertEquals(1, manager.cancelCalls)
        assertEquals(1, manager.deleteCalls)

        manager.setState(LocalAsrState.Ready)
        assertEquals(LocalAsrState.Ready, viewModel.localAsrState.value)
        assertEquals(LocalAsrState.Ready, manager.state.value)
    }

    @Test
    fun `starting voice for missing session does nothing even when local ready`() = runTest(dispatcher) {
        manager.setState(LocalAsrState.Ready)
        advanceUntilIdle()
        viewModel.startVoiceRecording("missing-session")
        advanceUntilIdle()
        assertEquals(0, recorder.startCalls)
        assertTrue(localEngine.calls.isEmpty())
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
    }
}

// ---------------------------------------------------------------------------
// 测试替身
// ---------------------------------------------------------------------------

private class FakeLocalAsrModelManager(initial: LocalAsrState) : LocalAsrModelManager {
    private val _state = MutableStateFlow(initial)
    override val state: StateFlow<LocalAsrState> = _state
    var downloadCalls = 0
    var cancelCalls = 0
    var deleteCalls = 0

    fun setState(state: LocalAsrState) {
        _state.value = state
    }

    override fun download() {
        downloadCalls++
    }

    override fun cancelDownload() {
        cancelCalls++
    }

    override fun delete() {
        deleteCalls++
    }
}

private class LocalFakeLocalAsrEngine : LocalAsrEngine {
    val calls = mutableListOf<ByteArray>()
    var result: AsrResult = AsrResult.Success("本地识别")
    var gate: CompletableDeferred<Unit>? = null
    var cancelCalls = 0
    var releaseCalls = 0
    var throwable: Throwable? = null

    override suspend fun transcribe(wav: ByteArray): AsrResult {
        calls += wav
        throwable?.let { throw it }
        try {
            gate?.await()
        } catch (e: CancellationException) {
            cancelCalls++
            throw e
        }
        return result
    }

    override fun release() {
        releaseCalls++
    }
}

private class LocalFakeVoiceRecorder : VoiceRecorder {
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

private class LocalFakeAsrService : AsrService {
    val calls = mutableListOf<Pair<String, ByteArray>>()
    var result: AsrResult = AsrResult.Success("云端识别")
    var gate: CompletableDeferred<Unit>? = null
    var cancelCalls = 0

    override suspend fun transcribe(apiKey: String, wav: ByteArray, fileName: String): AsrResult {
        calls += apiKey to wav
        try {
            gate?.await()
        } catch (e: CancellationException) {
            cancelCalls++
            throw e
        }
        return result
    }
}

private class LocalVoiceFakeChatService : ChatService {
    val requests = mutableListOf<com.mychen.learnharness.domain.prompt.PromptRequest>()
    var streamHandler: (ModelSettings, com.mychen.learnharness.domain.prompt.PromptRequest) -> Flow<StreamEvent> =
        { _, _ -> flowOf(StreamEvent.Content("好的。"), StreamEvent.Finished("stop")) }

    override fun streamChat(
        settings: ModelSettings,
        request: com.mychen.learnharness.domain.prompt.PromptRequest,
    ): Flow<StreamEvent> {
        requests += request
        return streamHandler(settings, request)
    }

    override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
        ConnectionTestResult(success = true, message = "ok")
}

private class InMemoryLocalVoiceSettingsStorage(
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
