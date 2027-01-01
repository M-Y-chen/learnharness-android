package com.mychen.learnharness.ui

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.StreamEvent
import com.mychen.learnharness.voice.AsrResult
import com.mychen.learnharness.voice.AsrService
import com.mychen.learnharness.voice.InMemoryVoiceSettingsStore
import com.mychen.learnharness.voice.RecordOutcome
import com.mychen.learnharness.voice.VoiceRecorder
import com.mychen.learnharness.voice.VoiceInputPreference
import com.mychen.learnharness.voice.VoiceState
import com.mychen.learnharness.voice.WavEncoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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

@OptIn(ExperimentalCoroutinesApi::class)
class VoiceViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: LearnRepository
    private lateinit var storage: InMemoryVoiceSettingsStorage
    private lateinit var chat: VoiceFakeChatService
    private lateinit var recorder: FakeVoiceRecorder
    private lateinit var asr: FakeAsrService
    private lateinit var viewModel: MainViewModel
    private var now = 1_000L
    private var idCounter = 0

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = LearnRepository(tempFolder.root, clock = { now })
        storage = InMemoryVoiceSettingsStorage(ModelSettings(apiKey = "sk-deepseek"))
        chat = VoiceFakeChatService()
        recorder = FakeVoiceRecorder()
        asr = FakeAsrService()
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            voiceRecorder = recorder,
            asrService = asr,
            // 非 Pro 默认关闭：既有云端语音测试显式开启「语音输入」总开关。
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
        val id = viewModel.startLearning("测试目标", "", false)!!
        advanceUntilIdle()
        return id
    }

    private fun currentSession(id: String) = viewModel.sessions.value.first { it.id == id }

    private fun reloaded(): LearnRepository = LearnRepository(tempFolder.root, clock = { now }).also { it.load() }

    // -----------------------------------------------------------------------
    // 成功路径
    // -----------------------------------------------------------------------

    @Test
    fun `voice result is appended to draft only and persisted without sending`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        val requestsBefore = chat.requests.size
        val messagesBefore = currentSession(id).messages.size
        val wavBytes = WavEncoder.encode(ByteArray(6400))
        recorder.outcome = RecordOutcome.Success(wavBytes, 200L)
        asr.result = AsrResult.Success("你好，世界")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        val session = currentSession(id)
        assertEquals("你好，世界", session.draft)
        assertEquals("草稿更新不应自动发送消息", messagesBefore, session.messages.size)
        assertEquals("不应触发模型请求", requestsBefore, chat.requests.size)
        assertTrue("不应自动开始生成", !viewModel.generation.value.isGenerating)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals(1, recorder.startCalls)
        assertEquals("自备 Key 云端来源最长 120 秒", listOf(120_000L), recorder.limits)
        assertEquals(1, asr.calls.size)
        assertEquals("模型服务为 DeepSeek 时复用模型 Key", "sk-deepseek", asr.calls.single().first)
        assertTrue(wavBytes.contentEquals(asr.calls.single().second))
        assertTrue(events.isEmpty())

        // 草稿已落盘；音频未写入磁盘（目录里只有会话/要点 JSON）
        assertEquals("你好，世界", reloaded().sessions.value.single().draft)
        val files = tempFolder.root.listFiles()!!.map { it.name }.toSet()
        assertTrue("不应写入音频文件，实际文件：$files", files.all { it.startsWith("sessions.json") || it.startsWith("notes.json") })
    }

    @Test
    fun `voice text appends after existing draft and auto-stop is reported`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        viewModel.updateDraft(id, "请解释")
        recorder.outcome = RecordOutcome.Success(WavEncoder.encode(ByteArray(6400)), 200L, autoStopped = true)
        asr.result = AsrResult.Success("贝叶斯定理")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals("请解释贝叶斯定理", currentSession(id).draft)
        assertTrue(events.any { it.contains("自动停止") })
        assertEquals(2, currentSession(id).messages.size)
        assertEquals(1, chat.requests.size)
    }

    @Test
    fun `recording ticker updates elapsed state and stop requests recorder stop`() = runTest(dispatcher) {
        val id = newSession()
        recorder.gate = CompletableDeferred()
        recorder.ticksBeforeReturn = listOf(200L, 600L)
        asr.result = AsrResult.Success("继续")

        viewModel.startVoiceRecording(id)
        runCurrent()

        assertEquals(VoiceState.Recording(600L), viewModel.voiceState.value)
        // 重复点击开始不会并发录音
        viewModel.startVoiceRecording(id)
        runCurrent()
        assertEquals(1, recorder.startCalls)

        viewModel.stopVoiceRecording()
        runCurrent()
        assertEquals(1, recorder.stopRequests)
        // 录音器放行后进入识别并写入草稿
        advanceUntilIdle()
        assertEquals("继续", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals(1, asr.calls.size)
    }

    @Test
    fun `deepseek provider reuses model key and ignores separate asr key`() = runTest(dispatcher) {
        val id = newSession()
        assertTrue(
            viewModel.saveSettings(
                ModelSettings(
                    provider = ProviderPreset.DEEPSEEK,
                    baseUrl = "https://api.deepseek.com",
                    model = "deepseek-chat",
                    apiKey = "sk-model",
                    deepseekAsrKey = "sk-asr-ignored",
                ),
            ),
        )
        advanceUntilIdle()
        asr.result = AsrResult.Success("好的")
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals("sk-model", asr.calls.single().first)
    }

    @Test
    fun `other provider requires separate asr key and then uses it`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        val openAi = ModelSettings(
            provider = ProviderPreset.OPENAI,
            baseUrl = "https://api.openai.com/v1",
            model = "gpt-4o-mini",
            apiKey = "sk-openai",
        )
        assertTrue(viewModel.saveSettings(openAi))
        advanceUntilIdle()

        // 非 DeepSeek 且未填语音 Key：明确引导，不开始录音
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals(0, recorder.startCalls)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(events.any { it.contains("DeepSeek 语音识别 Key") })
        assertTrue(asr.calls.isEmpty())

        // 填写独立语音 Key 后可录音，并使用该 Key
        assertTrue(viewModel.saveSettings(openAi.copy(deepseekAsrKey = "sk-asr")))
        advanceUntilIdle()
        asr.result = AsrResult.Success("识别结果")
        viewModel.startVoiceRecording(id)
        advanceUntilIdle()
        assertEquals(1, recorder.startCalls)
        assertEquals("sk-asr", asr.calls.single().first)
        assertEquals("识别结果", currentSession(id).draft)
        // 模型 Key 不受影响
        assertEquals("sk-openai", viewModel.settings.value.apiKey)
    }

    // -----------------------------------------------------------------------
    // 失败 / 取消 / 并发防护
    // -----------------------------------------------------------------------

    @Test
    fun `asr failure leaves draft unchanged and reports chinese error without retry`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        asr.result = AsrResult.Failure(com.mychen.learnharness.voice.AsrError("DeepSeek 账户余额不足（HTTP 402），请充值后重试。", 402))

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertEquals("", currentSession(id).draft)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("不自动重试", 1, asr.calls.size)
        assertEquals(2, currentSession(id).messages.size)
        assertTrue(events.any { it.contains("余额不足") })
    }

    @Test
    fun `recorder failure is reported and nothing is uploaded`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        recorder.outcome = RecordOutcome.Failure("录音时间太短，请重试。")

        viewModel.startVoiceRecording(id)
        advanceUntilIdle()

        assertTrue(asr.calls.isEmpty())
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("", currentSession(id).draft)
        assertTrue(events.any { it.contains("录音时间太短") })
    }

    @Test
    fun `cancel recording discards audio and resets state`() = runTest(dispatcher) {
        val id = newSession()
        recorder.gate = CompletableDeferred()
        asr.result = AsrResult.Success("不应写入")

        viewModel.startVoiceRecording(id)
        runCurrent()
        assertTrue(viewModel.voiceState.value is VoiceState.Recording)

        viewModel.cancelVoiceRecording()
        advanceUntilIdle()

        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue("取消后不应上传", asr.calls.isEmpty())
        assertEquals("", currentSession(id).draft)
        assertTrue("应通知录音器释放麦克风", recorder.cancelCalls >= 1)
    }

    @Test
    fun `cancel transcription resets state and does not append text`() = runTest(dispatcher) {
        val id = newSession()
        asr.gate = CompletableDeferred()
        asr.result = AsrResult.Success("不应写入")

        viewModel.startVoiceRecording(id)
        runCurrent()
        assertEquals(VoiceState.Transcribing, viewModel.voiceState.value)
        assertEquals(1, asr.calls.size)

        viewModel.cancelVoiceTranscription()
        advanceUntilIdle()

        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("", currentSession(id).draft)
        assertEquals("取消后不自动重试", 1, asr.calls.size)
        assertTrue("识别请求应被取消", asr.cancelCalls >= 1)
    }

    @Test
    fun `sending and closing chat while recording are guarded and release the microphone`() = runTest(dispatcher) {
        val events = collectEvents()
        val id = newSession()
        recorder.gate = CompletableDeferred()
        asr.result = AsrResult.Success("不应写入")

        viewModel.startVoiceRecording(id)
        runCurrent()
        val messagesBefore = currentSession(id).messages.size

        // 录音中发送被拒绝
        viewModel.sendMessage(id, "插队消息")
        advanceUntilIdle()
        assertEquals(messagesBefore, currentSession(id).messages.size)
        assertTrue(events.any { it.contains("正在处理语音输入") })

        // 离开会话页：取消录音、释放麦克风、不上传
        viewModel.onChatClosed()
        advanceUntilIdle()
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(recorder.cancelCalls >= 1)
        assertTrue(asr.calls.isEmpty())

        // 删除正在录音的会话：取消并移除
        recorder.gate = CompletableDeferred()
        viewModel.startVoiceRecording(id)
        runCurrent()
        assertTrue(viewModel.voiceState.value is VoiceState.Recording)
        viewModel.deleteSession(id)
        advanceUntilIdle()
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertTrue(viewModel.sessions.value.none { it.id == id })
        assertTrue(asr.calls.isEmpty())
    }

    @Test
    fun `starting voice for a missing session does nothing`() = runTest(dispatcher) {
        advanceUntilIdle()
        viewModel.startVoiceRecording("missing-session")
        advanceUntilIdle()
        assertEquals(0, recorder.startCalls)
        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
    }

    @Test
    fun `chat close during transcription cancels upload`() = runTest(dispatcher) {
        val id = newSession()
        asr.gate = CompletableDeferred()
        asr.result = AsrResult.Success("不应写入")

        viewModel.startVoiceRecording(id)
        runCurrent()
        assertEquals(VoiceState.Transcribing, viewModel.voiceState.value)

        viewModel.onChatClosed()
        advanceUntilIdle()

        assertEquals(VoiceState.Idle, viewModel.voiceState.value)
        assertEquals("", currentSession(id).draft)
        assertTrue(asr.cancelCalls >= 1)
        assertFalse(viewModel.generation.value.isGenerating)
    }
}

// ---------------------------------------------------------------------------
// 测试替身
// ---------------------------------------------------------------------------

private class FakeVoiceRecorder : VoiceRecorder {
    var startCalls = 0
    var stopRequests = 0
    var cancelCalls = 0
    val limits = mutableListOf<Long>()
    var outcome: RecordOutcome = RecordOutcome.Success(WavEncoder.encode(ByteArray(6400)), 200L)
    var ticksBeforeReturn: List<Long> = listOf(200L)
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun record(onTick: (elapsedMs: Long) -> Unit, maxDurationMs: Long): RecordOutcome {
        startCalls++
        limits += maxDurationMs
        for (tick in ticksBeforeReturn) onTick(tick)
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

private class FakeAsrService : AsrService {
    val calls = mutableListOf<Pair<String, ByteArray>>()
    var result: AsrResult = AsrResult.Success("你好。")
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

private class VoiceFakeChatService : ChatService {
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

    override suspend fun testConnection(baseUrl: String, apiKey: String): com.mychen.learnharness.network.ConnectionTestResult =
        com.mychen.learnharness.network.ConnectionTestResult(success = true, message = "ok")
}

private class InMemoryVoiceSettingsStorage(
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
