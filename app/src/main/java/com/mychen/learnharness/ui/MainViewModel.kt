package com.mychen.learnharness.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mychen.learnharness.account.AccountDeps
import com.mychen.learnharness.account.AccountManager
import com.mychen.learnharness.account.AccountUiState
import com.mychen.learnharness.account.CloudConversation
import com.mychen.learnharness.account.SyncUiState
import com.mychen.learnharness.account.VaultUiState
import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.domain.AnswerMessageFormatter
import com.mychen.learnharness.domain.BaseUrl
import com.mychen.learnharness.domain.ConversationStart
import com.mychen.learnharness.domain.QuestionGrader
import com.mychen.learnharness.domain.SettingsValidator
import com.mychen.learnharness.domain.Titles
import com.mychen.learnharness.domain.prompt.PromptAssembler
import com.mychen.learnharness.domain.prompt.ReferenceNotesBuilder
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.network.ApiError
import com.mychen.learnharness.network.ApiErrors
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import com.mychen.learnharness.voice.AsrError
import com.mychen.learnharness.voice.AsrKeys
import com.mychen.learnharness.voice.AsrResult
import com.mychen.learnharness.voice.AsrService
import com.mychen.learnharness.voice.NoOpAsrService
import com.mychen.learnharness.voice.NoOpVoiceRecorder
import com.mychen.learnharness.voice.RecordOutcome
import com.mychen.learnharness.voice.VoiceRecorder
import com.mychen.learnharness.voice.VoiceState
import com.mychen.learnharness.voice.VoiceText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/** 当前唯一的生成任务（全局最多一个，切换/返回页面不会中断后台生成）。 */
data class GenerationState(
    val sessionId: String? = null,
    val isGenerating: Boolean = false,
)

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Loading : ConnectionTestState
    data class Success(val result: ConnectionTestResult) : ConnectionTestState
    data class Failure(val message: String, val httpStatus: Int? = null) : ConnectionTestState
}

/**
 * 应用唯一的 ViewModel：持有设置、会话/要点（来自仓库的 StateFlow）、生成状态与测试连接状态。
 *
 * 设计要点：
 *  - 生成任务在 viewModelScope 中运行于 IO 调度器；离开会话页不会取消，重新进入可继续看到流式内容。
 *  - 用户点击“停止”/删除会话/清空数据时取消生成，已生成内容以 STOPPED 状态保存。
 *  - 标题为自动生成；自由追问随时可用；题卡作答本地即时判分并转发给 AI。
 *  - 所有写盘均通过仓库的原子写完成；失败不崩溃。
 */
class MainViewModel(
    private val repository: LearnRepository,
    private val settingsStorage: SettingsStorage,
    private val chatService: ChatService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = System::currentTimeMillis,
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
    private val streamPersistIntervalMs: Long = 800L,
    private val voiceRecorder: VoiceRecorder = NoOpVoiceRecorder(),
    private val asrService: AsrService = NoOpAsrService(),
    private val accountDeps: AccountDeps? = null,
) : ViewModel() {

    val sessions: StateFlow<List<Session>> = repository.sessions
    val notes: StateFlow<List<NotePoint>> = repository.notes

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _settings = MutableStateFlow(ModelSettings())
    val settings: StateFlow<ModelSettings> = _settings.asStateFlow()

    private val _generation = MutableStateFlow(GenerationState())
    val generation: StateFlow<GenerationState> = _generation.asStateFlow()

    private val _connectionTest = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionTest: StateFlow<ConnectionTestState> = _connectionTest.asStateFlow()

    private val _voiceState = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    /** 要点页勾选、准备用于“用所选要点练习”的要点 id（按勾选顺序）。 */
    private val _selectedNoteIds = MutableStateFlow<List<String>>(emptyList())
    val selectedNoteIds: StateFlow<List<String>> = _selectedNoteIds.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var generationJob: Job? = null
    private var generationToken = 0L
    private var testJob: Job? = null
    private var draftPersistJob: Job? = null
    private var voiceJob: Job? = null
    private var voiceToken = 0L
    private var voiceSessionId: String? = null

    /**
     * 账号与云同步（可选；[accountDeps] 为 null 时全部禁用，既有本地功能与测试完全不受影响）。
     * 真实 Keystore 存储由 AppContainer 懒加载注入；测试使用内存实现。
     */
    private val accountManager: AccountManager? = accountDeps?.let { deps ->
        AccountManager(
            config = deps.config,
            repository = repository,
            settingsProvider = { _settings.value },
            applySettings = { next ->
                settingsStorage.save(next)
                _settings.value = next
            },
            clearLocalState = { clearLocalStateForAccountSwitch() },
            metaStore = deps.metaStore,
            tokenStore = deps.tokenStore,
            vaultStore = deps.vaultStore,
            scope = viewModelScope,
            ioDispatcher = deps.ioDispatcher,
            clock = clock,
            syncAllowed = { !_generation.value.isGenerating },
            httpClient = deps.httpClient,
        )
    }

    private val _emptyAccount = MutableStateFlow(AccountUiState())
    val accountState: StateFlow<AccountUiState> = accountManager?.account ?: _emptyAccount.asStateFlow()

    private val _emptySync = MutableStateFlow(SyncUiState())
    val syncState: StateFlow<SyncUiState> = accountManager?.sync ?: _emptySync.asStateFlow()

    private val _emptyVault = MutableStateFlow(VaultUiState())
    val vaultState: StateFlow<VaultUiState> = accountManager?.vaultState ?: _emptyVault.asStateFlow()

    private val _emptyCloud = MutableStateFlow<List<CloudConversation>>(emptyList())
    val cloudConversations: StateFlow<List<CloudConversation>> = accountManager?.cloudConversations ?: _emptyCloud.asStateFlow()

    init {
        viewModelScope.launch {
            val loadedSettings = runCatching { settingsStorage.load() }.getOrDefault(ModelSettings())
            _settings.value = loadedSettings
            withContext(ioDispatcher) {
                runCatching { repository.load() }
            }
            _loaded.value = true
        }
    }

    // -----------------------------------------------------------------------
    // 设置
    // -----------------------------------------------------------------------

    fun notifyUser(message: String) {
        _events.tryEmit(message)
    }

    /** 校验并保存设置（规范化 Base URL / 模型名 / API Key）。成功返回 true。 */
    fun saveSettings(draft: ModelSettings): Boolean {
        val normalized = draft.normalized()
        val validation = SettingsValidator.validate(
            provider = normalized.provider,
            baseUrl = normalized.baseUrl,
            model = normalized.model,
            apiKey = normalized.apiKey,
        )
        if (!validation.isValid) {
            notifyUser(validation.baseUrlError ?: validation.modelError ?: validation.apiKeyError ?: "请检查设置")
            return false
        }
        return try {
            // savedAt 仅在此处（用户显式保存）更新；云同步据此判断是否上传 android.settings。
            val saved = normalized.copy(savedAt = clock())
            settingsStorage.save(saved)
            _settings.value = saved
            testJob?.cancel()
            testJob = null
            _connectionTest.value = ConnectionTestState.Idle
            // 已登录且保险库解锁时，先把本机非空 Key 合并进云端保险库（新 IV），再触发设置同步。
            accountManager?.onLocalSettingsSaved()
            true
        } catch (_: Exception) {
            notifyUser("保存设置失败，请重试")
            false
        }
    }

    /** 用当前草稿测试连接（GET {base}/models）；不保存、不记录 API Key。 */
    fun testConnection(baseUrl: String, apiKey: String) {
        testJob?.cancel()
        val rawBase = baseUrl.trim()
        val baseError = BaseUrl.validate(rawBase)
        if (baseError != null) {
            _connectionTest.value = ConnectionTestState.Failure(baseError, null)
            return
        }
        _connectionTest.value = ConnectionTestState.Loading
        testJob = viewModelScope.launch {
            val result: ConnectionTestResult = try {
                chatService.testConnection(rawBase, apiKey)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ConnectionTestResult(success = false, message = ApiErrors.fromThrowable(e).message)
            }
            _connectionTest.value = if (result.success) {
                ConnectionTestState.Success(result)
            } else {
                ConnectionTestState.Failure(result.message, result.httpStatus)
            }
        }
    }

    /** 用户在设置页修改了 Base URL / API Key 时清掉旧的测试结果（并取消进行中的测试）。 */
    fun clearConnectionTest() {
        testJob?.cancel()
        testJob = null
        if (_connectionTest.value != ConnectionTestState.Idle) {
            _connectionTest.value = ConnectionTestState.Idle
        }
    }

    /** 清空全部本地数据：会话、要点、设置与 API Key（需二次确认，由界面负责）。 */
    fun clearAllData() {
        cancelGeneration()
        cancelVoice()
        testJob?.cancel()
        testJob = null
        _connectionTest.value = ConnectionTestState.Idle
        _selectedNoteIds.value = emptyList()
        viewModelScope.launch {
            withContext(ioDispatcher) {
                repository.clearAll()
                runCatching { settingsStorage.clear() }
            }
            _settings.value = ModelSettings()
            // 清空本地数据同时解除本机账号绑定、token 与保险库本地信封；不删除云端数据（重新登录可恢复）。
            accountManager?.onLocalDataCleared()
            notifyUser("已清空本地数据")
        }
    }

    // -----------------------------------------------------------------------
    // 新建会话
    // -----------------------------------------------------------------------

    /**
     * 创建学习会话并立即开始第一轮生成。成功返回新会话 id；校验失败/未配置返回 null。
     * 参考要点：开关打开时记录当前要点库中最近的至多 30 条（按更新时间倒序）。
     */
    fun startLearning(goal: String, background: String, useNotes: Boolean): String? {
        if (!_loaded.value) {
            notifyUser("正在加载本地数据，请稍候")
            return null
        }
        val goalText = goal.trim()
        if (goalText.isEmpty()) {
            notifyUser("请输入学习目标")
            return null
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return null
        }
        cancelGeneration()
        cancelVoice()
        val now = clock()
        val referenceIds = if (useNotes) {
            notes.value.sortedByDescending { it.updatedAt }
                .take(ReferenceNotesBuilder.MAX_NOTES)
                .map { it.id }
        } else {
            emptyList()
        }
        val session = Session(
            id = idGenerator(),
            mode = SessionMode.LEARN,
            title = Titles.forLearning(goalText),
            goal = goalText,
            background = background.trim(),
            referenceNoteIds = referenceIds,
            createdAt = now,
            updatedAt = now,
            messages = listOf(
                ChatMessage(
                    id = idGenerator(),
                    role = MessageRole.USER,
                    content = ConversationStart.learningMessage(goalText, background),
                    createdAt = now,
                    status = MessageStatus.COMPLETE,
                ),
            ),
        )
        if (!repository.addSession(session, persist = false)) {
            notifyUser("保存会话失败，请检查存储空间")
        }
        persistSessionsAsync()
        generateAssistant(session.id)
        return session.id
    }

    /**
     * 创建练习会话。主题与所选要点至少提供一项；所选要点按传入顺序注入参考上下文。
     * 成功返回新会话 id；校验失败/未配置返回 null。
     */
    fun startPractice(topic: String, noteIds: List<String>): String? {
        if (!_loaded.value) {
            notifyUser("正在加载本地数据，请稍候")
            return null
        }
        val topicText = topic.trim()
        val byId = notes.value.associateBy { it.id }
        val selected = noteIds.mapNotNull { byId[it] }.distinctBy { it.id }.take(ReferenceNotesBuilder.MAX_NOTES)
        if (topicText.isEmpty() && selected.isEmpty()) {
            notifyUser("请输入练习主题，或至少选择一条知识要点")
            return null
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return null
        }
        cancelGeneration()
        cancelVoice()
        _selectedNoteIds.value = emptyList()
        val now = clock()
        val session = Session(
            id = idGenerator(),
            mode = SessionMode.PRACTICE,
            title = Titles.forPractice(topicText, selected),
            goal = topicText,
            referenceNoteIds = selected.map { it.id },
            createdAt = now,
            updatedAt = now,
            messages = listOf(
                ChatMessage(
                    id = idGenerator(),
                    role = MessageRole.USER,
                    content = ConversationStart.practiceMessage(topicText, selected.size),
                    createdAt = now,
                    status = MessageStatus.COMPLETE,
                ),
            ),
        )
        if (!repository.addSession(session, persist = false)) {
            notifyUser("保存会话失败，请检查存储空间")
        }
        persistSessionsAsync()
        generateAssistant(session.id)
        return session.id
    }

    // -----------------------------------------------------------------------
    // 对话
    // -----------------------------------------------------------------------

    /** 发送自由输入/追问。生成中或未配置时拒绝并提示。 */
    fun sendMessage(sessionId: String, text: String) {
        if (!_loaded.value) return
        if (_voiceState.value != VoiceState.Idle) {
            notifyUser("正在处理语音输入，请稍候")
            return
        }
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        if (_generation.value.isGenerating) {
            notifyUser("正在生成回复，请稍候或先停止")
            return
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return
        }
        if (repository.session(sessionId) == null) return
        val now = clock()
        val message = ChatMessage(
            id = idGenerator(),
            role = MessageRole.USER,
            content = trimmed,
            createdAt = now,
            status = MessageStatus.COMPLETE,
        )
        repository.updateSessionInMemory(sessionId) { session ->
            session.copy(
                messages = session.messages + message,
                draft = "",
                updatedAt = now,
            )
        }
        generateAssistant(sessionId)
    }

    /** 自动保存输入框草稿（内存即时更新；磁盘 500ms 防抖）。 */
    fun updateDraft(sessionId: String, draft: String) {
        // 草稿也是会话内容的一部分（云同步的 android.session 包含草稿），因此更新 updatedAt。
        repository.updateSessionInMemory(sessionId) { it.copy(draft = draft, updatedAt = clock()) }
        draftPersistJob?.cancel()
        draftPersistJob = viewModelScope.launch {
            delay(500)
            withContext(ioDispatcher) { repository.persistSessions() }
            onLocalDataChanged()
        }
    }

    /** 离开会话页时调用：尽快把草稿落盘。 */
    fun onChatClosed() {
        // 离开会话页：放弃未完成录音/识别，避免后台占用麦克风或继续上传；已保存的草稿立即落盘。
        cancelVoice()
        draftPersistJob?.cancel()
        draftPersistJob = null
        persistSessionsAsync()
    }

    /** 重试最后一条失败的 AI 回复（移除错误消息后重新请求；不会重复用户消息）。 */
    fun retry(sessionId: String) {
        if (!_loaded.value) return
        if (_voiceState.value != VoiceState.Idle) {
            notifyUser("正在处理语音输入，请稍候")
            return
        }
        if (_generation.value.isGenerating) {
            notifyUser("正在生成回复，请稍候")
            return
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return
        }
        val session = repository.session(sessionId) ?: return
        val last = session.messages.lastOrNull() ?: return
        if (last.role != MessageRole.ASSISTANT || last.status != MessageStatus.ERROR) return
        repository.updateSessionInMemory(sessionId) { it.copy(messages = it.messages.dropLast(1)) }
        generateAssistant(sessionId)
    }

    /** 停止当前生成：已生成的内容以 STOPPED 状态保留。 */
    fun stopGeneration() {
        cancelGeneration()
    }

    /**
     * 提交题卡作答：同一题只接受一次；本地即时判分（选择题），记录作答并转发生成给 AI。
     * 简答题记录答案后等待 AI 点评（参考要点由界面在收到 AI 回复后展示）。
     */
    fun submitAnswer(
        sessionId: String,
        question: LearningQuestion,
        selected: Collection<String>,
        text: String,
        reasoning: String,
    ) {
        if (!_loaded.value) return
        if (_voiceState.value != VoiceState.Idle) {
            notifyUser("正在处理语音输入，请稍候")
            return
        }
        if (_generation.value.isGenerating) {
            notifyUser("正在生成回复，请稍候再作答")
            return
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return
        }
        val session = repository.session(sessionId) ?: return
        if (session.answers.containsKey(question.id)) return

        val cleanText = text.trim()
        val cleanReasoning = reasoning.trim()
        val normalizedSelection = QuestionGrader.normalizeSelection(question, selected)
        if (!QuestionGrader.isSubmittable(question, normalizedSelection, cleanText)) {
            notifyUser(
                if (question.kind == QuestionKind.SHORT) "请先填写你的答案" else "请先选择答案",
            )
            return
        }

        val now = clock()
        val messageId = idGenerator()
        val correct = QuestionGrader.grade(question, normalizedSelection, cleanText)
        val record = AnswerRecord(
            questionId = question.id,
            kind = question.kind,
            selected = normalizedSelection,
            text = if (question.kind == QuestionKind.SHORT) cleanText else "",
            reasoning = cleanReasoning,
            submittedAt = now,
            correct = correct,
            answerMessageId = messageId,
        )
        val message = ChatMessage(
            id = messageId,
            role = MessageRole.USER,
            content = AnswerMessageFormatter.format(question, normalizedSelection, cleanText, cleanReasoning),
            createdAt = now,
            status = MessageStatus.COMPLETE,
        )
        repository.updateSessionInMemory(sessionId) { current ->
            if (current.answers.containsKey(question.id)) {
                current
            } else {
                current.copy(
                    messages = current.messages + message,
                    answers = current.answers + (question.id to record),
                    draft = "",
                    updatedAt = now,
                )
            }
        }
        // 防止并发/重复点击：只有本次写入生效才触发生成。
        val after = repository.session(sessionId)
        if (after?.answers?.get(question.id)?.answerMessageId != messageId) return
        generateAssistant(sessionId)
    }

    // -----------------------------------------------------------------------
    // 云端语音输入（DeepSeek ASR；安卓不做本地 SenseVoice）
    // -----------------------------------------------------------------------

    /**
     * 开始录音。要求：已加载、当前空闲、会话存在、ASR Key 可用（DeepSeek 模型 Key 或独立语音 Key）。
     * 录音在 IO 线程进行；约每 200ms 更新 [voiceState]；到 120s / 8MiB 由录音器自动停止并转入识别。
     * 麦克风权限由界面在调用本方法前请求；未授权时录音器也会返回中文错误。
     */
    fun startVoiceRecording(sessionId: String) {
        if (!_loaded.value) return
        if (_voiceState.value != VoiceState.Idle) return
        if (repository.session(sessionId) == null) return
        if (AsrKeys.resolve(_settings.value) == null) {
            notifyUser("请先在「设置」配置 DeepSeek 语音识别 Key（模型服务为 DeepSeek 时可直接复用模型 Key）")
            return
        }
        cancelVoice()
        val token = ++voiceToken
        voiceSessionId = sessionId
        _voiceState.value = VoiceState.Recording(0L)
        voiceJob = viewModelScope.launch(ioDispatcher) {
            try {
                val outcome = try {
                    voiceRecorder.record { elapsedMs ->
                        if (voiceToken == token) _voiceState.value = VoiceState.Recording(elapsedMs)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    RecordOutcome.Failure("录音失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}，请重试。")
                }
                if (voiceToken != token) return@launch
                when (outcome) {
                    is RecordOutcome.Cancelled -> {
                        _voiceState.value = VoiceState.Idle
                    }

                    is RecordOutcome.Failure -> {
                        notifyUser(outcome.message)
                        _voiceState.value = VoiceState.Idle
                    }

                    is RecordOutcome.Success -> {
                        if (outcome.autoStopped) {
                            notifyUser("录音已达到 120 秒 / 8MB 上限，已自动停止并开始识别。")
                        }
                        _voiceState.value = VoiceState.Transcribing
                        val key = AsrKeys.resolve(_settings.value)
                        if (key == null) {
                            notifyUser("请先在「设置」配置 DeepSeek 语音识别 Key。")
                            _voiceState.value = VoiceState.Idle
                            return@launch
                        }
                        val result = try {
                            asrService.transcribe(key, outcome.wav, "voice.wav")
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            AsrResult.Failure(
                                AsrError("语音识别失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}"),
                            )
                        }
                        if (voiceToken != token) return@launch
                        when (result) {
                            is AsrResult.Success -> {
                                val text = result.text.trim()
                                if (text.isEmpty()) {
                                    notifyUser("没有识别到语音内容，请靠近麦克风再试一次。")
                                } else {
                                    val updated = repository.updateSessionInMemory(sessionId) { current ->
                                        current.copy(
                                            draft = VoiceText.append(current.draft, text),
                                            updatedAt = clock(),
                                        )
                                    }
                                    if (updated != null) {
                                        // 只写入草稿/输入框，不自动发送；用户检查后可手动发送。失败不自动重试（避免重复计费）。
                                        persistSessionsAsync()
                                        onLocalDataChanged()
                                    }
                                }
                            }

                            is AsrResult.Failure -> notifyUser(result.error.message)
                        }
                        _voiceState.value = VoiceState.Idle
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                if (voiceToken == token) {
                    voiceJob = null
                    voiceSessionId = null
                    if (_voiceState.value != VoiceState.Idle) _voiceState.value = VoiceState.Idle
                }
            }
        }
    }

    /** 停止录音并开始识别（保留已录内容；不自动重试）。 */
    fun stopVoiceRecording() {
        if (_voiceState.value is VoiceState.Recording) voiceRecorder.requestStop()
    }

    /** 取消录音（丢弃已录内容，不上传）。 */
    fun cancelVoiceRecording() {
        if (_voiceState.value is VoiceState.Recording) cancelVoice()
    }

    /** 取消正在进行的云端识别（已发出的请求会被取消；不自动重试）。 */
    fun cancelVoiceTranscription() {
        if (_voiceState.value == VoiceState.Transcribing) cancelVoice()
    }

    /** 取消当前语音任务（停止录音器、取消协程、复位状态），防止切页/重复点击造成泄漏或并发上传。 */
    private fun cancelVoice() {
        val wasRecording = _voiceState.value is VoiceState.Recording
        voiceToken++
        voiceJob?.cancel()
        voiceJob = null
        voiceSessionId = null
        if (wasRecording) {
            // AudioRecord.read 是阻塞的：通知录音器取消，确保麦克风尽快释放且不会进入上传。
            runCatching { voiceRecorder.cancel() }
        }
        if (_voiceState.value != VoiceState.Idle) _voiceState.value = VoiceState.Idle
    }

    /** 本地数据变化后的云同步挂钩：未登录/未配置时无操作；去抖 1.5 秒。生成期间由完成/失败/停止路径再触发。 */
    private fun onLocalDataChanged() {
        if (_generation.value.isGenerating) return
        accountManager?.scheduleSync()
    }

    // -----------------------------------------------------------------------
    // 账号与云同步（可选）
    // -----------------------------------------------------------------------

    fun accountSignIn(email: String, password: String) {
        accountManager?.signIn(email, password)
    }

    fun accountSignUp(email: String, password: String, displayName: String) {
        accountManager?.signUp(email, password, displayName)
    }

    fun accountConfirmPending() {
        accountManager?.confirmPending()
    }

    fun accountCancelPending() {
        accountManager?.cancelPending()
    }

    fun accountLogout() {
        accountManager?.logout()
    }

    fun accountSyncNow() {
        if (_generation.value.isGenerating) {
            notifyUser("正在生成回复，请稍后再同步")
            return
        }
        accountManager?.syncNow()
    }

    fun accountUpdateDisplayName(displayName: String) {
        accountManager?.updateDisplayName(displayName)
    }

    fun accountDismissMessages() {
        accountManager?.dismissMessages()
    }

    fun vaultSetPassphrase(passphrase: String) {
        accountManager?.setVaultPassphrase(passphrase)
    }

    fun vaultUnlock(passphrase: String) {
        accountManager?.unlockVault(passphrase)
    }

    fun vaultLock() {
        accountManager?.lockVault()
    }

    fun vaultResetPassphrase(newPassphrase: String) {
        accountManager?.resetVaultPassphrase(newPassphrase)
    }

    /**
     * 切换账号确认后清理本机旧账号的全部学习数据/设置/Key/选择状态（在账号管理器的 IO 协程中同步调用）。
     * 云端旧账号数据不受影响；新绑定与保险库清理由 AccountManager 完成。
     */
    private fun clearLocalStateForAccountSwitch() {
        cancelGeneration()
        cancelVoice()
        testJob?.cancel()
        testJob = null
        _connectionTest.value = ConnectionTestState.Idle
        draftPersistJob?.cancel()
        draftPersistJob = null
        repository.clearAll()
        runCatching { settingsStorage.clear() }
        _settings.value = ModelSettings()
        _selectedNoteIds.value = emptyList()
    }

    // -----------------------------------------------------------------------
    // 要点与删除
    // -----------------------------------------------------------------------

    fun toggleNoteSelection(noteId: String) {
        _selectedNoteIds.update { current ->
            if (noteId in current) current - noteId else current + noteId
        }
    }

    fun clearNoteSelection() {
        _selectedNoteIds.value = emptyList()
    }

    /** 删除会话（同时删除其生成的知识要点）。若该会话正在生成则先取消。 */
    fun deleteSession(sessionId: String) {
        if (_generation.value.sessionId == sessionId) cancelGeneration()
        if (voiceSessionId == sessionId) cancelVoice()
        viewModelScope.launch(ioDispatcher) {
            val ok = repository.deleteSession(sessionId)
            pruneNoteSelection()
            if (!ok) notifyUser("删除会话失败，请重试")
            onLocalDataChanged()
        }
    }

    /** 删除单条知识要点（不影响来源会话）。 */
    fun deleteNote(noteId: String) {
        _selectedNoteIds.update { it - noteId }
        viewModelScope.launch(ioDispatcher) {
            val ok = repository.deleteNote(noteId)
            if (!ok) notifyUser("删除要点失败，请重试")
            onLocalDataChanged()
        }
    }

    // -----------------------------------------------------------------------
    // 生成
    // -----------------------------------------------------------------------

    private fun cancelGeneration() {
        generationToken++
        generationJob?.cancel()
        generationJob = null
        if (_generation.value.isGenerating || _generation.value.sessionId != null) {
            _generation.value = GenerationState()
        }
    }

    /** 追加一条 STREAMING 占位并启动生成（调用前需确保没有正在运行的生成）。 */
    private fun generateAssistant(sessionId: String) {
        val session = repository.session(sessionId) ?: return
        val settings = _settings.value.normalized()
        if (!settings.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return
        }
        val now = clock()
        val assistantId = idGenerator()
        repository.updateSessionInMemory(sessionId) { current ->
            current.copy(
                messages = current.messages + ChatMessage(
                    id = assistantId,
                    role = MessageRole.ASSISTANT,
                    content = "",
                    reasoning = "",
                    createdAt = now,
                    status = MessageStatus.STREAMING,
                ),
                updatedAt = now,
            )
        }
        persistSessionsAsync()

        val token = ++generationToken
        _generation.value = GenerationState(sessionId = sessionId, isGenerating = true)
        generationJob = viewModelScope.launch(ioDispatcher) {
            runGeneration(
                sessionId = sessionId,
                assistantMessageId = assistantId,
                settings = settings,
                token = token,
            )
        }
    }

    private suspend fun runGeneration(
        sessionId: String,
        assistantMessageId: String,
        settings: ModelSettings,
        token: Long,
    ) {
        val content = StringBuilder()
        val reasoning = StringBuilder()
        var failure: ApiError? = null
        var lastPersistNanos = System.nanoTime()
        val persistIntervalNanos = (streamPersistIntervalMs.coerceAtLeast(0L)) * 1_000_000L

        try {
            val session = repository.session(sessionId) ?: return
            val request = PromptAssembler.build(session, repository.notes.value)
            chatService.streamChat(settings, request).collect { event ->
                when (event) {
                    is StreamEvent.Content -> if (failure == null) content.append(event.text)
                    is StreamEvent.Reasoning -> if (failure == null) reasoning.append(event.text)
                    is StreamEvent.Finished -> Unit
                    is StreamEvent.Failed -> failure = event.error
                }
                if (failure == null) {
                    // 每个增量都更新内存状态（界面按 60ms 节流渲染 Markdown）；磁盘按间隔节流。
                    repository.updateSessionInMemory(sessionId) { s ->
                        s.copy(
                            messages = s.messages.map { m ->
                                if (m.id == assistantMessageId && m.status == MessageStatus.STREAMING) {
                                    m.copy(content = content.toString(), reasoning = reasoning.toString())
                                } else {
                                    m
                                }
                            },
                        )
                    }
                    val nowNanos = System.nanoTime()
                    if (persistIntervalNanos == 0L || nowNanos - lastPersistNanos >= persistIntervalNanos) {
                        repository.persistSessions()
                        lastPersistNanos = nowNanos
                    }
                }
            }

            val finalContent = content.toString()
            val finalReasoning = reasoning.toString()
            val error = failure
            if (error != null) {
                markFailed(
                    sessionId = sessionId,
                    messageId = assistantMessageId,
                    content = finalContent,
                    reasoning = finalReasoning,
                    errorMessage = error.message,
                )
                return
            }
            if (finalContent.isBlank()) {
                val message = if (finalReasoning.isNotBlank()) {
                    "模型只返回了思考过程，没有返回可显示的内容，请重试或换一个模型。"
                } else {
                    ApiErrors.emptyContent().message
                }
                markFailed(sessionId, assistantMessageId, finalContent, finalReasoning, message)
                return
            }

            // 消息完成后解析协议块：保存要点、更新计划（仅学习模式）与题号，再落盘。
            val parsed = MessageParser.parse(finalContent, ParseMode.COMPLETE)
            val latest = repository.session(sessionId)
            if (latest != null && parsed.notePoints != null) {
                repository.saveNotesForSession(
                    sessionId = sessionId,
                    sessionTitle = latest.title,
                    sessionCreatedAt = latest.createdAt,
                    inputs = parsed.notePoints,
                )
            }
            repository.updateSessionInMemory(sessionId) { s ->
                val newMessages = s.messages.map { m ->
                    if (m.id == assistantMessageId && m.status == MessageStatus.STREAMING) {
                        m.copy(
                            content = finalContent,
                            reasoning = finalReasoning,
                            status = MessageStatus.COMPLETE,
                            error = null,
                        )
                    } else {
                        m
                    }
                }
                val newPlan = if (s.mode == SessionMode.LEARN) parsed.plan ?: s.plan else s.plan
                s.copy(
                    messages = newMessages,
                    plan = newPlan,
                    questionIds = (s.questionIds + parsed.questions.map { it.id }).distinct(),
                    updatedAt = clock(),
                )
            }
            repository.persistSessions()
            onLocalDataChanged()
        } catch (e: CancellationException) {
            // 用户停止 / 删除会话 / 清空数据 / ViewModel 销毁：保存已生成的部分内容。
            val partialContent = content.toString()
            val partialReasoning = reasoning.toString()
            repository.updateSessionInMemory(sessionId) { s ->
                s.copy(
                    messages = s.messages.map { m ->
                        if (m.id == assistantMessageId && m.status == MessageStatus.STREAMING) {
                            m.copy(
                                content = partialContent,
                                reasoning = partialReasoning,
                                status = MessageStatus.STOPPED,
                                error = null,
                            )
                        } else {
                            m
                        }
                    },
                    updatedAt = clock(),
                )
            }
            repository.persistSessions()
            onLocalDataChanged()
            throw e
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            markFailed(
                sessionId = sessionId,
                messageId = assistantMessageId,
                content = content.toString(),
                reasoning = reasoning.toString(),
                errorMessage = ApiErrors.fromThrowable(e).message,
            )
        } finally {
            if (generationToken == token) {
                generationJob = null
                if (_generation.value.sessionId == sessionId) {
                    _generation.value = GenerationState()
                }
                // 生成结束/失败/停止后再触发一次云同步（生成期间不推送未完成的 STREAMING 内容）。
                accountManager?.scheduleSync()
            }
        }
    }

    private fun markFailed(
        sessionId: String,
        messageId: String,
        content: String,
        reasoning: String,
        errorMessage: String,
    ) {
        repository.updateSessionInMemory(sessionId) { s ->
            s.copy(
                messages = s.messages.map { m ->
                    if (m.id == messageId && m.status == MessageStatus.STREAMING) {
                        m.copy(
                            content = content,
                            reasoning = reasoning,
                            status = MessageStatus.ERROR,
                            error = errorMessage,
                        )
                    } else {
                        m
                    }
                },
                updatedAt = clock(),
            )
        }
        repository.persistSessions()
        onLocalDataChanged()
    }

    private fun persistSessionsAsync() {
        viewModelScope.launch(ioDispatcher) {
            val ok = repository.persistSessions()
            if (!ok) notifyUser("保存本地数据失败，请检查存储空间")
            onLocalDataChanged()
        }
    }

    private fun pruneNoteSelection() {
        val existing = repository.notes.value.map { it.id }.toSet()
        _selectedNoteIds.update { current -> current.filter { it in existing } }
    }

    override fun onCleared() {
        // ViewModel 销毁（Activity 真正结束等）：确保录音器停止并释放麦克风。
        runCatching { voiceRecorder.cancel() }
        super.onCleared()
    }

    // -----------------------------------------------------------------------
    // Factory
    // -----------------------------------------------------------------------

    class Factory(
        private val repository: LearnRepository,
        private val settingsStorage: SettingsStorage,
        private val chatService: ChatService,
        private val voiceRecorder: VoiceRecorder = NoOpVoiceRecorder(),
        private val asrService: AsrService = NoOpAsrService(),
        private val accountDeps: AccountDeps? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(
                    repository = repository,
                    settingsStorage = settingsStorage,
                    chatService = chatService,
                    voiceRecorder = voiceRecorder,
                    asrService = asrService,
                    accountDeps = accountDeps,
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
