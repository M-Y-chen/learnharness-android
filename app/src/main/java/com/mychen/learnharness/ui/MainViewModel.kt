package com.mychen.learnharness.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mychen.learnharness.account.AccountDeps
import com.mychen.learnharness.account.AccountManager
import com.mychen.learnharness.account.AccountUiState
import com.mychen.learnharness.account.CloudConversation
import com.mychen.learnharness.account.ProApi
import com.mychen.learnharness.account.ProManager
import com.mychen.learnharness.account.ProUiState
import com.mychen.learnharness.account.SyncPhase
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
import com.mychen.learnharness.data.store.DiscoverStore
import com.mychen.learnharness.data.store.InMemoryDiscoverStore
import com.mychen.learnharness.data.store.InMemoryProStore
import com.mychen.learnharness.data.store.InMemoryReviewTestModeStore
import com.mychen.learnharness.data.store.ProStore
import com.mychen.learnharness.data.store.ReviewTestModeStore
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.data.seed.LearningProfileStore
import com.mychen.learnharness.data.seed.SeedCatalogStore
import com.mychen.learnharness.data.seed.SeedLinkStore
import com.mychen.learnharness.domain.AnswerMessageFormatter
import com.mychen.learnharness.domain.BaseUrl
import com.mychen.learnharness.domain.ConversationStart
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.QuestionGrader
import com.mychen.learnharness.domain.SettingsValidator
import com.mychen.learnharness.domain.Titles
import com.mychen.learnharness.domain.discover.DiscoverAi
import com.mychen.learnharness.domain.discover.DiscoverAiException
import com.mychen.learnharness.domain.discover.DiscoverAiSnapshot
import com.mychen.learnharness.domain.discover.DiscoverBasis
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCatalog
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.prompt.PromptAssembler
import com.mychen.learnharness.domain.prompt.ReferenceNotesBuilder
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.network.ApiError
import com.mychen.learnharness.network.ApiErrors
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.ReviewIcs
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewNotifier
import com.mychen.learnharness.review.ReviewRatingOutcome
import com.mychen.learnharness.review.ReviewReminderScheduling
import com.mychen.learnharness.review.ReviewSelfAssessment
import com.mychen.learnharness.review.ReviewSessionInfo
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewState
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.review.ReviewStudy
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.review.ReviewUiStates
import com.mychen.learnharness.review.StudyConfig
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.voice.AsrError
import com.mychen.learnharness.voice.AsrKeys
import com.mychen.learnharness.voice.AsrResult
import com.mychen.learnharness.voice.AsrService
import com.mychen.learnharness.voice.LocalAsrEngine
import com.mychen.learnharness.voice.LocalAsrModelManager
import com.mychen.learnharness.voice.LocalAsrState
import com.mychen.learnharness.voice.InMemoryVoiceSettingsStore
import com.mychen.learnharness.voice.NoOpAsrService
import com.mychen.learnharness.voice.NoOpLocalAsrEngine
import com.mychen.learnharness.voice.NoOpLocalAsrModelManager
import com.mychen.learnharness.voice.NoOpProAsrService
import com.mychen.learnharness.voice.NoOpVoiceRecorder
import com.mychen.learnharness.voice.ProAsrService
import com.mychen.learnharness.voice.RecordOutcome
import com.mychen.learnharness.voice.VoiceInputSource
import com.mychen.learnharness.voice.VoiceInputPreference
import com.mychen.learnharness.voice.VoiceRecorder
import com.mychen.learnharness.voice.VoiceRouting
import com.mychen.learnharness.voice.VoiceSettingsStore
import com.mychen.learnharness.voice.VoiceState
import com.mychen.learnharness.voice.VoiceText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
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
    /** 本地离线语音识别引擎（SenseVoiceSmall / sherpa-onnx；测试注入假实现）。 */
    private val localAsrEngine: LocalAsrEngine = NoOpLocalAsrEngine(),
    /** 本地语音模型管理器（下载/校验/安装/删除；AppContainer 传入应用级实例，测试注入假实现）。 */
    private val localAsrManager: LocalAsrModelManager = NoOpLocalAsrModelManager,
    /** 理阶 Pro 语音代理客户端（发布者服务端；测试注入假实现）。 */
    private val proAsrService: ProAsrService = NoOpProAsrService(),
    /** 本机「语音输入」总开关偏好；userSet=false 时默认跟随是否高级教师。 */
    private val voiceSettingsStore: VoiceSettingsStore = InMemoryVoiceSettingsStore(),
    /** 测试注入 Pro 是否有效（active）；null 时读取真实 ProManager 状态，并要求 ProStore 有本机凭证。 */
    private val proActiveOverride: StateFlow<Boolean>? = null,
    private val accountDeps: AccountDeps? = null,
    /** 复习数据存储（AppContainer 传入共享实例；为 null 时复习功能禁用，既有本地/账号功能不受影响）。 */
    private val reviewStore: ReviewStore? = null,
    /** 复习测试模式本机开关（默认关；仅本机、不参与云同步）。 */
    private val reviewTestModeStore: ReviewTestModeStore = InMemoryReviewTestModeStore(),
    /** 提醒调度（真实实现 = AlarmManager；测试可注入假实现）。 */
    private val reminderScheduling: ReviewReminderScheduling? = null,
    /** 通知发送（测试通知；真实实现 = AndroidReviewNotifier）。 */
    private val reviewNotifier: ReviewNotifier? = null,
    /** 发布者 Supabase 项目 URL；非空且首次启动未配置服务商时自动启用「免费体验」代理。 */
    private val freeTierSupabaseUrl: String = "",
    /** 理阶 Pro 本机凭证与回退快照存储（生产由 AppContainer 注入；测试默认内存实现）。 */
    private val proStore: ProStore = InMemoryProStore(),
    /** 「发现」收藏的本机存储（仅本机，不参与账号同步）。 */
    private val discoverStore: DiscoverStore = InMemoryDiscoverStore(),
    /** 1.9.4 种子内容库（内置快照 + Supabase 版本更新）；null 时保持旧行为（测试默认）。 */
    private val seedCatalogStore: SeedCatalogStore? = null,
    /** 会话 → 种子点显式关联；null 时仅内存保存。 */
    private val seedLinkStore: SeedLinkStore? = null,
    /** 首次选择的学习档案（学段 + 方向）；null 时不启用首次引导。 */
    private val learningProfileStore: LearningProfileStore? = null,
) : ViewModel() {

    val sessions: StateFlow<List<Session>> = repository.sessions
    val notes: StateFlow<List<NotePoint>> = repository.notes

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    /** 首次本地数据加载（会话/知识要点）是否成功完成；未完成前绝不用空 notes 做复习来源对账。 */
    private val repositoryLoaded = MutableStateFlow(false)

    private val _settings = MutableStateFlow(ModelSettings())
    val settings: StateFlow<ModelSettings> = _settings.asStateFlow()

    private val _generation = MutableStateFlow(GenerationState())
    val generation: StateFlow<GenerationState> = _generation.asStateFlow()

    private val _connectionTest = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionTest: StateFlow<ConnectionTestState> = _connectionTest.asStateFlow()

    private val _voiceState = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    /** 本地语音模型状态（未安装/下载中/校验中/已就绪/删除中/失败）；设置页与输入栏麦克风可见性共用。 */
    val localAsrState: StateFlow<LocalAsrState> = localAsrManager.state

    private val _voicePreference = MutableStateFlow(VoiceInputPreference())
    private val _voiceInputEnabled = MutableStateFlow(false)

    /**
     * 「语音输入」总开关是否生效：未手动设置过时默认跟随当前是否高级教师（ProTier.isPro(settings)）；
     * 手动切换后（userSet=true）以用户选择为准，本机持久化。
     */
    val voiceInputEnabled: StateFlow<Boolean> = _voiceInputEnabled.asStateFlow()

    /** 要点页勾选、准备用于“用所选要点练习”的要点 id（按勾选顺序）。 */
    private val _selectedNoteIds = MutableStateFlow<List<String>>(emptyList())
    val selectedNoteIds: StateFlow<List<String>> = _selectedNoteIds.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var generationJob: Job? = null
    private var discoverAiJob: Job? = null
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
                updateSettingsState(next)
            },
            clearLocalState = { clearLocalStateForAccountSwitch() },
            metaStore = deps.metaStore,
            tokenStore = deps.tokenStore,
            vaultStore = deps.vaultStore,
            scope = viewModelScope,
            ioDispatcher = deps.ioDispatcher,
            clock = clock,
            syncAllowed = { !_generation.value.isGenerating },
            reviewStore = reviewStore,
            onReviewApplied = { onReviewAppliedFromSync() },
            httpClient = deps.httpClient,
        )
    }

    private val _emptyAccount = MutableStateFlow(AccountUiState())
    val accountState: StateFlow<AccountUiState> = accountManager?.account ?: _emptyAccount.asStateFlow()

    /**
     * 理阶 Pro 状态机（账号配置与 AccountManager 均存在时启用）。
     * 账号登录后自动读取 Pro 状态；凭证与回退设置由 proStore 管理，不进入 ModelSettings/云同步/保险库。
     */
    private val proManager: ProManager? = accountManager?.let { manager ->
        val deps = accountDeps ?: return@let null
        ProManager(
            auth = manager,
            config = deps.config,
            service = ProApi(deps.config, deps.httpClient, deps.ioDispatcher),
            store = proStore,
            settingsProvider = { _settings.value },
            applySettings = { next -> applyManagedSettings(next) },
            scope = viewModelScope,
            ioDispatcher = deps.ioDispatcher,
            clock = clock,
        )
    }

    private val _emptyPro = MutableStateFlow(ProUiState(available = accountDeps?.config?.isConfigured == true))
    val proState: StateFlow<ProUiState> = proManager?.state ?: _emptyPro.asStateFlow()

    /**
     * Pro 语音是否可用：Pro 有效（真实 `proState.active` 或测试覆写）且本机 ProStore 有 Pro 凭证。
     * Pro 凭证不进入 ModelSettings；仅影响语音来源选择，不会改变模型服务配置。
     */
    private val proVoiceAvailable: StateFlow<Boolean> = run {
        val override = proActiveOverride
        val isActive: (Boolean) -> Boolean = { active -> active && !proStore.token().isNullOrBlank() }
        if (override != null) {
            combine(override, _settings) { active, _ -> isActive(active) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, isActive(override.value))
        } else {
            combine(proState, _settings) { pro, _ -> isActive(pro.active) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, isActive(proState.value.active))
        }
    }

    /**
     * 当前生效的语音输入来源（总开关关闭或无来源为 NONE）：
     * 自备 Key（DeepSeek 直连）→ 理阶 Pro 语音 → 本地 SenseVoice → NONE。
     */
    val voiceInputSource: StateFlow<VoiceInputSource> = combine(
        _settings,
        _voiceInputEnabled,
        proVoiceAvailable,
        localAsrManager.state,
    ) { settings, enabled, proAvailable, localState ->
        VoiceRouting.source(
            enabled = enabled,
            ownKeyAvailable = AsrKeys.resolve(settings) != null,
            proAvailable = proAvailable,
            localReady = localState is LocalAsrState.Ready,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        VoiceRouting.source(
            enabled = _voiceInputEnabled.value,
            ownKeyAvailable = AsrKeys.resolve(_settings.value) != null,
            proAvailable = proVoiceAvailable.value,
            localReady = localAsrManager.state.value is LocalAsrState.Ready,
        ),
    )

    private val _emptySync = MutableStateFlow(SyncUiState())
    val syncState: StateFlow<SyncUiState> = accountManager?.sync ?: _emptySync.asStateFlow()

    private val _emptyVault = MutableStateFlow(VaultUiState())
    val vaultState: StateFlow<VaultUiState> = accountManager?.vaultState ?: _emptyVault.asStateFlow()

    private val _emptyCloud = MutableStateFlow<List<CloudConversation>>(emptyList())
    val cloudConversations: StateFlow<List<CloudConversation>> = accountManager?.cloudConversations ?: _emptyCloud.asStateFlow()

    /** 复习 UI 状态（items/settings/sources/today/dueCount/overdueCount…）；reviewStore 为 null 时保持默认未加载。 */
    private val _review = MutableStateFlow(ReviewUiState())
    val review: StateFlow<ReviewUiState> = _review.asStateFlow()

    private val _reviewTestMode = MutableStateFlow(
        runCatching { reviewTestModeStore.enabled() }.getOrDefault(false),
    )

    /** 复习测试模式是否开启（本机开关，默认 false；仅用于测试加速入口，不参与云同步）。 */
    val reviewTestMode: StateFlow<Boolean> = _reviewTestMode.asStateFlow()

    /** 通知点击“打开复习页”事件（MainActivity 读 Intent extra 后调用 [requestOpenReview]；UI 处理后调用 [consumeOpenReview]）。 */
    private val _openReview = MutableStateFlow(false)
    val openReview: StateFlow<Boolean> = _openReview.asStateFlow()

    /** 「发现」AI 生成快照（本机持久化；用于自动触发判断与收藏解析）。 */
    private var discoverAiSnapshot: DiscoverAiSnapshot =
        runCatching { discoverStore.aiSnapshot() }.getOrDefault(DiscoverAiSnapshot())

    /** 「发现」本机收藏 / AI 生成卡状态。 */
    private val _discover = MutableStateFlow(
        DiscoverUiState(
            favorites = runCatching { discoverStore.favorites() }.getOrDefault(emptySet()),
            aiCards = discoverAiSnapshot.cards,
            aiGeneratedAtMs = discoverAiSnapshot.generatedAtMs,
        ),
    )
    val discover: StateFlow<DiscoverUiState> = _discover.asStateFlow()

    // -----------------------------------------------------------------------
    // 1.9.4 种子内容库：学段/方向档案、种子点显式关联、目录快照
    // -----------------------------------------------------------------------

    private val _seedCatalog = MutableStateFlow<SeedCatalog?>(null)
    val seedCatalog: StateFlow<SeedCatalog?> = _seedCatalog.asStateFlow()

    /** 内置快照/缓存是否已加载完成（决定首次引导页是否可显示；原生加载毫秒级）。 */
    private val _seedReady = MutableStateFlow(seedCatalogStore == null)
    val seedReady: StateFlow<Boolean> = _seedReady.asStateFlow()

    /** null = 尚未选择（老用户升级后首次也会补选）；选择后保存在本机。 */
    private val _learningProfile = MutableStateFlow<LearningProfile?>(null)
    val learningProfile: StateFlow<LearningProfile?> = _learningProfile.asStateFlow()

    /** 是否启用首次「学段 + 方向」引导（仅生产注入 LearningProfileStore 时为 true；直接构造 ViewModel 的测试为 false）。 */
    val onboardingEnabled: Boolean = learningProfileStore != null

    /** 会话 → 种子点 id（显式关联；云图据此点亮种子点）。 */
    private val _seedSessionLinks = MutableStateFlow<Map<String, String>>(emptyMap())
    val seedSessionLinks: StateFlow<Map<String, String>> = _seedSessionLinks.asStateFlow()

    init {
        viewModelScope.launch {
            _voicePreference.value = runCatching { voiceSettingsStore.load() }.getOrDefault(VoiceInputPreference())
            _learningProfile.value = runCatching { learningProfileStore?.load() }.getOrNull()
            _seedSessionLinks.value = runCatching { seedLinkStore?.load() }.getOrNull() ?: emptyMap()
            val catalogStore = seedCatalogStore
            if (catalogStore != null) {
                val initialCatalog = withContext(ioDispatcher) {
                    runCatching { catalogStore.loadInitial() }.getOrNull()
                }
                _seedCatalog.value = initialCatalog
                _seedReady.value = true
                // 2.0.0：旧学习档案方向迁移（内容 v4 分类重编）；迁移成功后写回本机档案。
                val currentProfile = _learningProfile.value
                if (initialCatalog != null && currentProfile != null && initialCatalog.stage(currentProfile.stageId) != null) {
                    val resolved = initialCatalog.resolveDirections(currentProfile.stageId, currentProfile.directions)
                    if (resolved != currentProfile.directions) {
                        val migrated = currentProfile.copy(directions = resolved)
                        _learningProfile.value = migrated
                        runCatching { learningProfileStore?.save(migrated) }
                    }
                }
                // 联网按版本更新：不阻塞首屏；失败/离线静默保留内置快照或缓存。
                launch(ioDispatcher) {
                    val refreshed = runCatching {
                        catalogStore.refreshRemote(initialCatalog?.version ?: 0)
                    }.getOrNull()
                    if (refreshed != null) _seedCatalog.value = refreshed
                }
            } else {
                _seedReady.value = true
            }
            val loadedSettings = runCatching { settingsStorage.load() }.getOrDefault(ModelSettings())
            // 默认免费体验（发布者代理）：仅新安装、从未保存过设置且构建含 Supabase 地址时启用。
            // 已有配置（包括用户自己的 Key 或其他服务商）永不被覆盖；测试注入空 URL 时不触发。
            val seededSettings = if (freeTierSupabaseUrl.isNotBlank()) {
                runCatching { FreeTier.provision(loadedSettings, freeTierSupabaseUrl, clock()) }.getOrNull()
            } else {
                null
            }
            if (seededSettings != null) {
                runCatching { settingsStorage.save(seededSettings) }
                updateSettingsState(seededSettings)
            } else {
                updateSettingsState(loadedSettings)
            }
            withContext(ioDispatcher) {
                val repoLoaded = runCatching { repository.load() }.isSuccess
                repositoryLoaded.value = repoLoaded
                reviewStore?.let { store ->
                    runCatching { store.load() }
                    consumeRecoveryIfLocalOnly(store)
                    // 首次/启动 reconcile（存量入队或新知识点入队）+ 清理已过期 snooze（不补发）。
                    // 只有本地知识要点确实加载成功才对账：否则空 notes 会把 Android 来源条目误判为“来源已删除”。
                    if (repoLoaded) {
                        runCatching { store.reconcileWithSources(repository.notes.value, clock()) }
                    }
                    runCatching { store.clearExpiredSnoozes(clock()) }
                }
            }
            publishReview()
            reviewStore?.let { store ->
                // review state 变化（本机操作/同步应用/提醒清除 snooze）→ 刷新 UI + 重排提醒。
                launch {
                    store.state.collect { state ->
                        publishReview(state)
                        withContext(ioDispatcher) { runCatching { reminderScheduling?.scheduleAll() } }
                    }
                }
                // 知识要点变化（生成、删除、同步应用）→ reconcile（自动收录/更新/删除）。
                //  - reconcile 执行时读取“当前最新 notes”（不是触发时的旧快照），避免换号清空/同步并发时用旧空 notes 误删；
                //  - 若正在拉取/推送同步（SYNCING）：等本轮同步结束后再 reconcile，避免在同步拉取 review 条目之前
                //    就为本机/远端新要点按 stock 新建条目，进而以更新的 updatedAt 覆盖远端已有 FSRS/历史。
                launch {
                    repository.notes.drop(1).collect { reconcileReviewFromNotes() }
                }
            }
            withContext(ioDispatcher) { runCatching { reminderScheduling?.scheduleAll() } }
            if (reviewStore != null) onLocalDataChanged()
            _loaded.value = true
        }
    }

    /** 由 review state + 当前 notes 构建并发布 [ReviewUiState]（UI 立即看到最新 items/dueCount）。 */
    private fun publishReview(state: ReviewState? = null) {
        val store = reviewStore ?: return
        val resolved = state ?: runCatching { store.currentState() }.getOrNull() ?: return
        _review.value = runCatching {
            ReviewUiStates.build(resolved, repository.notes.value, clock())
        }.getOrElse { _review.value.copy(items = resolved.items.values.toList(), settings = resolved.settings) }
    }

    /**
     * 按当前 notes 做一次 reconcile 并发布；有变化时触发同步去抖。
     * 若正在同步（SYNCING）：先等本轮同步结束（在 IO 线程执行前再检查一次，防止“检查后同步才启动”的竞态），
     * 避免在同步拉取 review 条目之前为本机/远端新要点按 stock 新建条目，以更新的 updatedAt 覆盖远端已有 FSRS/历史。
     */
    /**
     * 无账号/纯本地模式（accountManager == null）：不存在云端 review 数据可被 tombstone/覆盖，
     * 损坏恢复标记可直接消费，让 reconcile 重新为现有 sources 按 new 排期补建条目。
     * 有账号时必须由 SyncEngine 先“忘旧快照 + 重拉云端”后再消费，避免新条目以更新的 updatedAt 覆盖远端 FSRS。
     */
    private fun consumeRecoveryIfLocalOnly(store: ReviewStore) {
        if (accountManager != null) return
        if (runCatching { store.hasRecoveryPending() }.getOrDefault(false)) {
            runCatching { store.consumeRecoveryPending() }
        }
    }

    private suspend fun reconcileReviewFromNotes() {
        val store = reviewStore ?: return
        while (true) {
            if (syncState.value.phase == SyncPhase.SYNCING) {
                syncState.first { it.phase != SyncPhase.SYNCING }
            }
            var retry = false
            val changed = withContext(ioDispatcher) {
                if (syncState.value.phase == SyncPhase.SYNCING) {
                    retry = true
                    false
                } else {
                    runCatching { store.reconcileWithSources(repository.notes.value, clock()).changed }
                        .getOrDefault(false)
                }
            }
            if (retry) continue
            publishReview()
            if (changed) onLocalDataChanged()
            return
        }
    }

    /** 本机 review 数据变化后：重排提醒 + 触发账号同步去抖。 */
    private fun onReviewDataLocallyChanged() {
        viewModelScope.launch {
            withContext(ioDispatcher) { runCatching { reminderScheduling?.scheduleAll() } }
        }
        onLocalDataChanged()
    }

    /**
     * 同步采用/删除远端 review 数据后（AccountManager 的 IO 协程回调）：
     * 刷新 UI + reconcile（例如远端把 autoEnroll 从关改开 → 现有 sources 按 stock 入队）+ 重排提醒；
     * reconcile 若新增了本机条目则触发同步去抖把这些条目上传。
     */
    private fun onReviewAppliedFromSync() {
        publishReview()
        viewModelScope.launch {
            // 启动时同步与本地加载并行：若同步先完成（例如登录恢复后立即同步），必须等首次
            // 本地加载结束再 reconcile，否则空 notes 会被当作“Android 来源全部删除”，
            // 误删本机复习条目并把 tombstone 推上云端（2026-12-29 实测复现）。
            _loaded.first { it }
            if (!repositoryLoaded.value) return@launch
            val added = withContext(ioDispatcher) {
                val changed = runCatching {
                    reviewStore?.reconcileWithSources(repository.notes.value, clock())?.changed
                }.getOrDefault(false) == true
                runCatching { reminderScheduling?.scheduleAll() }
                changed
            }
            if (added) {
                publishReview()
                onLocalDataChanged()
            }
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
            updateSettingsState(saved)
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

    // -----------------------------------------------------------------------
    // 理阶 Pro
    // -----------------------------------------------------------------------

    fun refreshPro() {
        proManager?.refresh()
    }

    fun redeemPro(code: String) {
        proManager?.redeem(code)
    }

    fun useProModel() {
        proManager?.usePro()
    }

    fun stopProModel() {
        proManager?.stopPro()
    }

    // -----------------------------------------------------------------------
    // 发现：收藏（仅本机）
    // -----------------------------------------------------------------------

    /** 切换知识卡收藏；写入失败提示，界面保持乐观更新。 */
    fun toggleDiscoverFavorite(cardId: String) {
        if (cardId.isBlank()) return
        val current = _discover.value
        val next = if (cardId in current.favorites) current.favorites - cardId else current.favorites + cardId
        _discover.value = current.copy(favorites = next)
        runCatching { discoverStore.saveFavorites(next) }
            .onFailure { notifyUser("保存收藏失败，请重试") }
    }

    // -----------------------------------------------------------------------
    // 种子内容库：首次档案、卡片→种子点、会话→种子点显式关联
    // -----------------------------------------------------------------------

    /** 种子卡 id → 种子点 id（非种子卡/目录未加载返回 null）。 */
    fun seedPointIdForCard(cardId: String): String? = _seedCatalog.value?.pointByCardId(cardId)?.id

    /** 保存首次/修改后的「学段 + 学习方向」；写盘失败只记录，不阻塞界面。 */
    fun saveLearningProfile(profile: LearningProfile) {
        _learningProfile.value = profile
        runCatching { learningProfileStore?.save(profile) }
    }

    /** 显式关联：某学习会话来自某个种子点（种子卡/灰点「学习」入口）。 */
    fun linkSeedSession(sessionId: String, pointId: String) {
        if (sessionId.isBlank() || pointId.isBlank()) return
        val store = seedLinkStore
        _seedSessionLinks.value = runCatching { store?.link(sessionId, pointId) }.getOrNull()
            ?: (_seedSessionLinks.value + (sessionId to pointId))
    }

    /** 删除会话时同步移除其显式关联。 */
    private fun unlinkSeedSession(sessionId: String) {
        val store = seedLinkStore
        _seedSessionLinks.value = runCatching { store?.unlinkSession(sessionId) }.getOrNull()
            ?: (_seedSessionLinks.value - sessionId)
    }

    // -----------------------------------------------------------------------
    // 发现：AI 根据知识云图生成发现卡（本机保存；只生成卡，不改云图）
    // -----------------------------------------------------------------------

    /**
     * 进入「发现」时调用：满足条件才后台自动生成一批（4 张）。
     *
     * 条件：尚未配置老师 → 跳过；没有 AI 卡 / 上下文签名变化 / 距上次成功生成 ≥ 24 小时；
     * 同一上下文刚失败过则 10 分钟内不重复自动请求。真实模型请求消耗当前老师（Pro/初级/自定义）额度。
     * 自动生成失败只写入 [DiscoverUiState.aiError] 并保留旧卡，不弹提示打断浏览。
     */
    fun maybeAutoGenerateDiscoverAi() {
        if (!_loaded.value) return
        if (discoverAiJob?.isActive == true) return
        if (!_settings.value.isConfigured) return
        val now = clock()
        val signature = DiscoverAi.signature(buildDiscoverAiContext())
        if (!DiscoverAi.shouldAutoGenerate(discoverAiSnapshot, signature, now)) return
        startDiscoverAiGeneration(direction = null, autoSignature = signature, manual = false)
    }

    /**
     * 手动生成/换一批；[direction] 非空时作为本次「想探索的方向」（不写入设置，下次自动生成不沿用）。
     * 成功则把新一批（最多 4 张）并入本机 AI 卡；失败保留旧卡并设置错误文案。
     */
    fun generateDiscoverAi(direction: String? = null) {
        if (!_loaded.value) return
        if (discoverAiJob?.isActive == true) return
        if (!_settings.value.isConfigured) {
            val message = "请先到「设置」配置老师，才能生成推荐"
            _discover.value = _discover.value.copy(aiError = message)
            notifyUser(message)
            return
        }
        val cleanDirection = direction
            ?.trim()
            ?.take(DiscoverAi.MAX_DIRECTION_CHARS)
            ?.ifBlank { null }
        // 自动刷新签名只反映学习上下文（不含临时方向），否则手动方向生成后会被误判为“上下文变化”。
        val autoSignature = DiscoverAi.signature(buildDiscoverAiContext())
        startDiscoverAiGeneration(direction = cleanDirection, autoSignature = autoSignature, manual = true)
    }

    /** 显式移除一张 AI 生成卡（同时从收藏中清理）；内置卡不可通过此方法移除。 */
    fun deleteDiscoverAiCard(cardId: String) {
        if (cardId.isBlank()) return
        val snapshot = discoverAiSnapshot
        if (snapshot.cards.none { it.id == cardId }) return
        val nextCards = snapshot.cards.filterNot { it.id == cardId }
        val nextSnapshot = snapshot.copy(cards = nextCards)
        val current = _discover.value
        val nextFavorites = current.favorites - cardId
        discoverAiSnapshot = nextSnapshot
        _discover.value = current.copy(
            aiCards = nextCards,
            favorites = nextFavorites,
        )
        runCatching {
            discoverStore.saveAiSnapshot(nextSnapshot)
            if (nextFavorites != current.favorites) discoverStore.saveFavorites(nextFavorites)
        }.onFailure { notifyUser("移除卡片失败，请重试") }
    }

    private fun discoverCardPool(): List<DiscoverCard> =
        discoverAiSnapshot.cards + (_seedCatalog.value?.cards?.takeIf { it.isNotEmpty() } ?: DiscoverCatalog.cards)

    private fun buildDiscoverAiContext(direction: String = ""): DiscoverAi.Context {
        val current = _discover.value
        val pool = discoverCardPool()
        return DiscoverAi.contextFrom(
            notes = repository.notes.value,
            review = _review.value,
            favoriteCards = pool.filter { it.id in current.favorites },
            sessions = repository.sessions.value,
            difficulty = _review.value.settings.quiz.difficulty,
            direction = direction,
            stageLabel = _seedCatalog.value?.stage(_learningProfile.value?.stageId)?.title.orEmpty(),
            directionLabels = _learningProfile.value?.directions.orEmpty()
                .mapNotNull { _seedCatalog.value?.cluster(it)?.title },
        )
    }

    private fun persistDiscoverAiSnapshot(snapshot: DiscoverAiSnapshot) {
        discoverAiSnapshot = snapshot
        runCatching { discoverStore.saveAiSnapshot(snapshot) }
            .onFailure { notifyUser("保存推荐卡片失败，请重试") }
    }

    private fun startDiscoverAiGeneration(
        direction: String?,
        autoSignature: String,
        manual: Boolean,
    ) {
        val settings = _settings.value.normalized()
        if (!settings.isConfigured) return
        val now = clock()
        _discover.value = _discover.value.copy(aiLoading = true, aiError = null)
        discoverAiJob = viewModelScope.launch(ioDispatcher) {
            var failure: String? = null
            var generated: List<DiscoverCard> = emptyList()
            try {
                val context = buildDiscoverAiContext(direction.orEmpty())
                // 把本次生成使用的云图基础冻结进卡片：之后卡片详情显示“生成时记录”，
                // 从卡片开始学习时也原样带入会话（旧卡无 basis 时回退当前记录）。
                val basis = DiscoverAi.basisFrom(context, now)
                val existingTitles = (_seedCatalog.value?.cards?.takeIf { it.isNotEmpty() } ?: DiscoverCatalog.cards).map { it.title } +
                    discoverAiSnapshot.cards.map { it.title }
                val baseRequest = DiscoverAi.buildRequest(context, existingTitles)
                // 免费体验上游是智谱 GLM（默认开启思考模式）：发现卡生成显式关闭思考，
                // 避免长时间只有思考、没有正文，最终被代理/网关超时切断。
                val request = if (FreeTier.isFree(settings)) {
                    baseRequest.copy(disableThinking = true)
                } else {
                    baseRequest
                }
                val content = StringBuilder()
                var streamError: ApiError? = null
                chatService.streamChat(settings, request).collect { event ->
                    when (event) {
                        is StreamEvent.Content -> if (streamError == null) content.append(event.text)
                        is StreamEvent.Reasoning -> Unit
                        is StreamEvent.Finished -> Unit
                        is StreamEvent.Failed -> streamError = event.error
                    }
                }
                if (streamError != null) {
                    failure = streamError.message
                } else if (content.isBlank()) {
                    failure = "没有返回内容，请重试或换一位老师"
                } else {
                    val safeId = idGenerator().filter { it.isLetterOrDigit() }.take(8).ifBlank { "gen" }
                    val result = DiscoverAi.parseResponse(
                        raw = content.toString(),
                        idPrefix = "ai-$now-$safeId",
                        existingTitles = existingTitles,
                    )
                    generated = result.cards.map { it.copy(basis = basis) }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: DiscoverAiException) {
                failure = e.message ?: "返回的内容无法解析，请重试"
            } catch (e: Exception) {
                failure = e.message?.take(80)?.ifBlank { "未知错误" } ?: "未知错误"
            }

            val error = failure
            if (error != null) {
                persistDiscoverAiSnapshot(
                    discoverAiSnapshot.copy(
                        lastAttemptAtMs = now,
                        lastAttemptSignature = autoSignature,
                        lastAttemptFailed = true,
                    ),
                )
                _discover.value = _discover.value.copy(aiLoading = false, aiError = error)
                if (manual) notifyUser(error)
                return@launch
            }

            val current = _discover.value
            val merged = DiscoverAi.mergeBatch(
                existing = discoverAiSnapshot.cards,
                incoming = generated,
                favoriteIds = current.favorites,
            )
            persistDiscoverAiSnapshot(
                discoverAiSnapshot.copy(
                    cards = merged,
                    generatedAtMs = now,
                    contextSignature = autoSignature,
                    direction = direction,
                    lastAttemptAtMs = now,
                    lastAttemptSignature = autoSignature,
                    lastAttemptFailed = false,
                ),
            )
            _discover.value = current.copy(
                aiCards = merged,
                aiGeneratedAtMs = now,
                aiLoading = false,
                aiError = null,
            )
            if (manual) {
                val message = if (generated.size < DiscoverAi.MAX_BATCH) {
                    "已生成 ${generated.size} 张推荐卡片，不足部分用基础卡补位"
                } else {
                    "已生成 ${generated.size} 张推荐卡片"
                }
                notifyUser(message)
            }
        }
    }

    /**
     * 切换到初级教师（免费体验）：保留高级教师权益与凭证。
     * 有 ProManager 时复用其免费设置构造（保持账号态/回退快照一致）；
     * 没有 ProManager（未配置账号或纯本地）时直接应用免费体验设置。
     */
    fun useFreeModel() {
        if (FreeTier.isFree(_settings.value)) return
        val manager = proManager
        if (manager != null) {
            manager.useFree()
            return
        }
        if (freeTierSupabaseUrl.isBlank()) {
            notifyUser("当前构建未配置初级教师（免费体验）服务")
            return
        }
        val next = ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = FreeTier.baseUrl(freeTierSupabaseUrl, FreeTier.newInstallId()),
            model = FreeTier.MODEL,
            apiKey = "",
            deepseekAsrKey = _settings.value.deepseekAsrKey,
            savedAt = clock(),
        )
        applyManagedSettings(next)
        notifyUser("已切换到初级教师（免费体验）")
    }

    /** 应用 Pro 或回退设置：保存、更新状态、清测试结果，并触发账号设置同步（设置记录不含 API Key/Pro 凭证）。 */
    private fun applyManagedSettings(next: ModelSettings) {
        settingsStorage.save(next)
        updateSettingsState(next)
        testJob?.cancel()
        testJob = null
        _connectionTest.value = ConnectionTestState.Idle
        accountManager?.onLocalSettingsSaved()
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
        discoverAiJob?.cancel()
        discoverAiJob = null
        testJob?.cancel()
        testJob = null
        _connectionTest.value = ConnectionTestState.Idle
        _selectedNoteIds.value = emptyList()
        viewModelScope.launch {
            withContext(ioDispatcher) {
                repository.clearAll()
                runCatching { settingsStorage.clear() }
                // 账号清空/换号：复习计划（含设置、条目、suppressed、会话映射）一并清空；不触碰云端。
                runCatching { reviewStore?.clearAll() }
        // 发现页收藏同样属于本机数据。
                runCatching { discoverStore.clear() }
                // 1.9.4：种子点显式关联与学习档案也属于本机数据。
                runCatching { seedLinkStore?.clear() }
                runCatching { learningProfileStore?.clear() }
                runCatching { voiceSettingsStore.clear() }
                runCatching { reviewTestModeStore.setEnabled(false) }
            }
            _voicePreference.value = VoiceInputPreference()
            _reviewTestMode.value = false
            updateSettingsState(ModelSettings())
            _review.value = ReviewUiState()
            _discover.value = DiscoverUiState()
            discoverAiSnapshot = DiscoverAiSnapshot()
            _seedSessionLinks.value = emptyMap()
            _learningProfile.value = null
            proManager?.reset()
            withContext(ioDispatcher) { runCatching { reminderScheduling?.scheduleAll() } }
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
     * @param overrides 本次临时覆盖（难度/摸底题量/检查题量）；null = 全用全局默认。解析结果冻结进 [Session.study]。
     */
    fun startLearning(
        goal: String,
        background: String,
        useNotes: Boolean,
        overrides: StudyOverrides? = null,
        /**
         * 新入口（对话优先）：首条用户消息直接使用用户原话，并开启“首轮目标确认”阶段：
         * AI 先确认/澄清目标与基础，学习者回复后再开始摸底。默认 false 保持旧入口行为与文案。
         */
        goalSetup: Boolean = false,
        /** 自定义首条用户消息；null 时按 goalSetup/旧流程生成。用于从发现卡一键开始学习。 */
        initialMessage: String? = null,
    ): String? {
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
        // 全局默认 + 本次覆盖 → 冻结进会话（SPEC §1.1 / §5.1）。
        val reviewSettings = runCatching { reviewStore?.currentState()?.settings }.getOrNull() ?: ReviewSettings()
        val study = ReviewStudy.resolveLearning(reviewSettings, overrides)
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
                    content = initialMessage?.trim()?.takeIf { it.isNotEmpty() }
                        ?: if (goalSetup) {
                            goalText
                        } else {
                            ConversationStart.learningMessage(
                                goal = goalText,
                                background = background,
                                probeCount = study.probeCount,
                                checkCount = study.checkCount,
                            )
                        },
                    createdAt = now,
                    status = MessageStatus.COMPLETE,
                ),
            ),
            study = study,
            goalSetup = goalSetup,
        )
        if (!repository.addSession(session, persist = false)) {
            notifyUser("保存会话失败，请检查存储空间")
        }
        persistSessionsAsync()
        generateAssistant(session.id)
        return session.id
    }

    /**
     * 从发现卡直接开始学习：自动把卡片内容与系统记录的基础带入新学习会话，首轮由 AI 确认起点。
     * 不弹选项、不要求用户重新输入；卡片内容进入首条消息，基础进入会话 background。
     */
    /**
     * 从发现卡/知识点详情开始学习。2.0.0：新知识点（无旧发现卡）由题库详情即时生成学习起点，
     * 传入 [cardKind] = "知识点" 让首条用户消息不误称「发现卡」；默认仍为「发现卡」。
     */
    fun startLearningFromCard(card: DiscoverCard, cardKind: String = "发现卡"): String? {
        if (!_loaded.value) {
            notifyUser("正在加载本地数据，请稍候")
            return null
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return null
        }
        val basis = card.basis ?: currentDiscoverBasis()
        val basisLabel = when {
            card.basis != null -> "生成时记录"
            card.isAi -> "当前记录（生成时未记录）"
            else -> "当前记录"
        }
        val background = buildString {
            append("【系统记录的学习基础 · ").append(basisLabel).append("】\n")
            append(DiscoverAi.basisText(basis))
        }
        val initialMessage = buildString {
            append("我想学习").append(if (cardKind == "发现卡") "这张发现卡" else "这个$cardKind").append("，请从我的实际基础出发带我学：\n")
            append("《").append(card.title).append("》（")
                .append(card.category.label).append(" · ")
                .append(card.level.label).append(" · 约 ")
                .append(card.readMinutes).append(" 分钟）\n")
            append("导语：").append(card.summary).append('\n')
            append("正文：\n").append(card.body).append('\n')
            if (card.tags.isNotEmpty()) append("标签：").append(card.tags.joinToString("、")).append('\n')
            append("\n我的基础已按系统记录写在背景中（").append(basisLabel).append("）；")
            append("如果记录与现状有出入，请先用 1–2 个问题确认起点，再开始摸底与讲解。过程中我可以随时追问。")
        }
        return startLearning(
            goal = card.title,
            background = background,
            useNotes = false,
            overrides = null,
            goalSetup = true,
            initialMessage = initialMessage,
        )
    }

    private fun currentDiscoverBasis(): DiscoverBasis {
        val review = _review.value
        return DiscoverAi.currentBasis(
            notes = repository.notes.value,
            review = review,
            difficulty = review.settings.quiz.difficulty,
        )
    }

    /**
     * 创建练习会话。主题与所选要点至少提供一项；所选要点按传入顺序注入参考上下文。
     * 成功返回新会话 id；校验失败/未配置返回 null。
     * @param overrides 本次临时覆盖（统一每知识点题量 / 总题量 / 难度）；解析结果冻结进 [Session.study]。
     */
    fun startPractice(
        topic: String,
        noteIds: List<String>,
        overrides: StudyOverrides? = null,
    ): String? {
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
        // 全局默认 + 单点 overrides + 本次覆盖 → 冻结进会话（SPEC §1.1 / §5.1）。
        val reviewSettings = runCatching { reviewStore?.currentState()?.settings }.getOrNull() ?: ReviewSettings()
        val study = ReviewStudy.resolvePractice(reviewSettings, selected, overrides)
        val targetCount = ReviewStudy.targetCount(study)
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
                    content = ConversationStart.practiceMessage(
                        topic = topicText,
                        noteCount = selected.size,
                        targetCount = targetCount.takeIf { it > 0 },
                        difficulty = study.difficulty,
                    ),
                    createdAt = now,
                    status = MessageStatus.COMPLETE,
                ),
            ),
            study = study,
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
    // 应用内语音输入：总开关开启时按 自备 Key → Pro 代理 → 本地模型 选择；都不可用时输入栏隐藏麦克风
    // -----------------------------------------------------------------------

    /**
     * 手动切换「语音输入」总开关：userSet=true 后以用户选择为准，不再随老师/Pro 自动改变；仅本机持久化。
     * 关闭后输入栏隐藏麦克风、startVoiceRecording 不接受；系统输入法语音不受影响。
     */
    fun setVoiceInputEnabled(enabled: Boolean) {
        val preference = VoiceInputPreference(userSet = true, enabled = enabled)
        _voicePreference.value = preference
        runCatching { voiceSettingsStore.save(preference) }
            .onFailure { notifyUser("保存语音输入开关失败，请重试") }
        syncVoiceInputEnabled()
    }

    /** 设置状态唯一写入口：同步更新「语音输入」默认值（userSet=false 时跟随是否高级教师）。 */
    private fun updateSettingsState(next: ModelSettings) {
        _settings.value = next
        syncVoiceInputEnabled()
    }

    private fun syncVoiceInputEnabled() {
        val preference = _voicePreference.value
        val next = if (preference.userSet) preference.enabled else ProTier.isPro(_settings.value)
        if (_voiceInputEnabled.value != next) _voiceInputEnabled.value = next
    }

    /** 以当前最新状态计算来源（录音开始时固定），不依赖可能滞后一帧的 StateFlow。 */
    private fun resolveVoiceSourceNow(): VoiceInputSource = VoiceRouting.source(
        enabled = _voiceInputEnabled.value,
        ownKeyAvailable = AsrKeys.resolve(_settings.value) != null,
        proAvailable = proVoiceAvailable.value,
        localReady = localAsrManager.state.value is LocalAsrState.Ready,
    )

    /** 下载本地语音模型（仅用户主动触发；由设置页确认后调用）。 */
    fun downloadLocalAsrModel() {
        localAsrManager.download()
    }

    /** 取消本地模型下载/校验，丢弃已下载部分。 */
    fun cancelLocalAsrModelDownload() {
        localAsrManager.cancelDownload()
    }

    /** 删除本地语音模型（由设置页二次确认后调用）；删除后按 自备 Key → Pro 语音 回退，否则麦克风隐藏。 */
    fun deleteLocalAsrModel() {
        localAsrManager.delete()
    }

    /**
     * 开始录音。要求：已加载、当前空闲、会话存在、「语音输入」总开关开启且有可用来源
     * （自备 Key → 理阶 Pro 语音 → 本地模型）。Pro 来源最长 60 秒；自备 Key/本地最长 120 秒。
     * 录音在 IO 线程进行；约每 200ms 更新 [voiceState]；到时长 / 8MiB 上限由录音器自动停止并转入识别。
     * 麦克风权限由界面在调用本方法前请求；未授权时录音器也会返回中文错误。
     * 识别来源在开始录音时确定并固定：中途来源状态变化（Pro 生效、模型下载完成或被删除等）不会改用其它来源。
     */
    fun startVoiceRecording(sessionId: String) {
        if (!_loaded.value) return
        if (_voiceState.value != VoiceState.Idle) return
        if (repository.session(sessionId) == null) return
        val source = resolveVoiceSourceNow()
        if (source == VoiceInputSource.NONE) {
            notifyUser(
                if (!_voiceInputEnabled.value) {
                    "语音输入已关闭：请先在「设置」打开「语音输入」开关；也可以使用系统输入法语音。"
                } else {
                    "语音输入已开启，但当前没有可用的识别来源：请在「设置 → 高级设置」填写自己的 DeepSeek 语音识别 Key，或开通高级教师使用 Pro 语音，或下载本地语音模型后重试。"
                },
            )
            return
        }
        cancelVoice()
        val token = ++voiceToken
        voiceSessionId = sessionId
        val limitMs = VoiceRouting.recordingLimitMs(source)
        _voiceState.value = VoiceState.Recording(0L, source = source)
        voiceJob = viewModelScope.launch(ioDispatcher) {
            try {
                val outcome = try {
                    voiceRecorder.record(
                        onTick = { elapsedMs ->
                            if (voiceToken == token) {
                                _voiceState.value = VoiceState.Recording(elapsedMs, source = source)
                            }
                        },
                        maxDurationMs = limitMs,
                    )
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
                            notifyUser(
                                if (source == VoiceInputSource.PRO) {
                                    "录音已达到 60 秒上限，已自动停止并开始识别。"
                                } else {
                                    "录音已达到 120 秒 / 8MB 上限，已自动停止并开始识别。"
                                },
                            )
                        }
                        val result = when (source) {
                            VoiceInputSource.LOCAL -> {
                                _voiceState.value = VoiceState.LocalTranscribing
                                try {
                                    localAsrEngine.transcribe(outcome.wav)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    AsrResult.Failure(
                                        AsrError("本地语音识别失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}"),
                                    )
                                }
                            }

                            VoiceInputSource.PRO -> {
                                _voiceState.value = VoiceState.ProTranscribing
                                try {
                                    // Pro 凭证来自本机 ProStore；只发给发布者 Pro 语音代理，不发给 DeepSeek 直连。
                                    proAsrService.transcribe(proStore.token().orEmpty(), outcome.wav, "voice.wav")
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    AsrResult.Failure(
                                        AsrError("理阶 Pro 语音识别失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}"),
                                    )
                                }
                            }

                            VoiceInputSource.CLOUD -> {
                                _voiceState.value = VoiceState.Transcribing
                                val key = AsrKeys.resolve(_settings.value)
                                if (key == null) {
                                    notifyUser("请先在「设置 → 高级设置」配置 DeepSeek 语音识别 Key。")
                                    _voiceState.value = VoiceState.Idle
                                    return@launch
                                }
                                try {
                                    asrService.transcribe(key, outcome.wav, "voice.wav")
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    AsrResult.Failure(
                                        AsrError("语音识别失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}"),
                                    )
                                }
                            }

                            VoiceInputSource.NONE -> {
                                notifyUser("当前没有可用的语音识别来源，请检查「语音输入」开关与设置后重试。")
                                _voiceState.value = VoiceState.Idle
                                return@launch
                            }
                        }
                        if (voiceToken != token) return@launch
                        deliverVoiceResult(sessionId, result)
                        if (voiceToken == token) _voiceState.value = VoiceState.Idle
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

    /**
     * 识别结果统一落位：成功只写入当前会话草稿（不自动发送、不重试）；失败/空文本给中文提示。
     * 草稿追加沿用 [VoiceText.append]，持久化异步完成。
     */
    private fun deliverVoiceResult(sessionId: String, result: AsrResult) {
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
    }

    /** 停止录音并开始识别（保留已录内容；不自动重试）。 */
    fun stopVoiceRecording() {
        if (_voiceState.value is VoiceState.Recording) voiceRecorder.requestStop()
    }

    /** 取消录音（丢弃已录内容，不上传）。 */
    fun cancelVoiceRecording() {
        if (_voiceState.value is VoiceState.Recording) cancelVoice()
    }

    /** 取消正在进行的识别（自备 Key 云端上传、Pro 代理上传或本地解码；不自动重试）。 */
    fun cancelVoiceTranscription() {
        val state = _voiceState.value
        if (state == VoiceState.Transcribing ||
            state == VoiceState.ProTranscribing ||
            state == VoiceState.LocalTranscribing
        ) {
            cancelVoice()
        }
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
        runCatching { voiceSettingsStore.clear() }
        runCatching { reviewTestModeStore.setEnabled(false) }
        // 换号/清空：review 数据一并清空（不同账号不串复习计划）。
        runCatching { reviewStore?.clearAll() }
        runCatching { reminderScheduling?.scheduleAll() }
        _voicePreference.value = VoiceInputPreference()
        _reviewTestMode.value = false
        updateSettingsState(ModelSettings())
        proManager?.reset()
        _selectedNoteIds.value = emptyList()
    }

    // -----------------------------------------------------------------------
    // 复习（ReviewStore / 提醒调度 / 自评 / 同步去抖）
    // -----------------------------------------------------------------------

    /**
     * 重新读取 review state、reconcile notes、清理过期 snooze，刷新 UI 并重排提醒。
     * 进入复习页 / 通知点击 / 应用回到前台时可调用；notes 变更与同步应用也会自动触发。
     */
    fun refreshReview() {
        val store = reviewStore ?: return
        viewModelScope.launch {
            // 通知冷启动时 MainActivity 会在本地数据加载前调用 requestOpenReview() → refreshReview()。
            // 必须等首次加载完成再对账；否则此刻 repository.notes 还是空列表，会把 Android 来源条目
            // 全部当作“来源已删除”移除并推 tombstone（2026-12-29 实测复现）。
            _loaded.first { it }
            if (!repositoryLoaded.value) return@launch
            val changed = withContext(ioDispatcher) {
                runCatching {
                    store.load()
                    consumeRecoveryIfLocalOnly(store)
                    // 过期的 snooze 清空（不做补发）也属于本地变更，需要触发同步。
                    val snoozeCleared = store.clearExpiredSnoozes(clock())
                    val reconciled = store.reconcileWithSources(repository.notes.value, clock()).changed
                    snoozeCleared || reconciled
                }.getOrDefault(false)
            }
            publishReview()
            withContext(ioDispatcher) { runCatching { reminderScheduling?.scheduleAll() } }
            if (changed) onLocalDataChanged()
        }
    }

    /**
     * 切换「复习测试模式」本机开关（默认关；仅本机持久化，不参与账号同步）。
     * 关闭后复习页的「测试：全部立即到期」与条目菜单「立即到期（测试）」入口隐藏。
     */
    fun setReviewTestMode(enabled: Boolean) {
        runCatching { reviewTestModeStore.setEnabled(enabled) }
            .onFailure { notifyUser("保存复习测试模式失败，请重试") }
        if (_reviewTestMode.value != enabled) _reviewTestMode.value = enabled
    }

    /**
     * 复习测试加速：把所有未暂停条目设为今天到期并清除 snooze（只改到期日，不改 FSRS/历史）。
     * 返回实际修改条数；无变更、写入失败或复习不可用返回 0。有变更时刷新 UI 并触发提醒重排/同步去抖。
     */
    fun forceAllReviewsDue(): Int {
        val store = reviewStore ?: return 0
        val changed = runCatching { store.forceAllDue(clock()) }.getOrDefault(0)
        if (changed > 0) {
            publishReview()
            onReviewDataLocallyChanged()
        }
        return changed
    }

    /**
     * 复习测试加速：把单个未暂停条目设为今天到期并清除 snooze（只改到期日，不改 FSRS/历史）。
     * 条目不存在/已暂停/不可用返回 false；已到期且无 snooze 时保持幂等（返回 true，不做无谓刷新/同步）。
     */
    fun forceReviewDue(itemId: String): Boolean {
        val store = reviewStore ?: return false
        val before = runCatching { store.currentState().items[itemId] }.getOrNull() ?: return false
        val ok = runCatching { store.forceDue(itemId, clock()) }.getOrDefault(false)
        if (!ok) return false
        val after = runCatching { store.currentState().items[itemId] }.getOrNull() ?: return false
        if (after != before) {
            publishReview()
            onReviewDataLocallyChanged()
        }
        return true
    }

    /** 保存完整出题/复习设置（规范化、savedAt=now、autoEnroll 关→开重置 reconcile；保存后 reconcile + 重排 + 同步去抖）。 */
    fun updateReviewSettings(settings: ReviewSettings): Boolean {
        val store = reviewStore ?: return false
        val saved = runCatching { store.saveSettings(settings, clock()) }.getOrNull()
        if (saved == null) {
            notifyUser("保存复习设置失败，请重试")
            return false
        }
        runCatching { store.reconcileWithSources(repository.notes.value, clock()) }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /** 设置/清除单个知识点的出题覆盖（题量/难度）。null 或空覆盖 = 清除。 */
    fun setReviewOverride(itemId: String, override: Override?): Boolean {
        val store = reviewStore ?: return false
        val ok = runCatching { store.setOverride(itemId, override, clock()) }.getOrDefault(false)
        if (!ok) {
            notifyUser("设置该知识点的出题覆盖失败")
            return false
        }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /**
     * 手动加入一个 Android 知识要点来源（忽略 suppressed/autoEnroll；按 new 排期；清除 suppressed）。
     * @param sourceId 接受 note.id 或完整 `android:note:<noteId>`。
     */
    fun addReviewItem(sourceId: String): Boolean {
        val store = reviewStore ?: return false
        val noteId = ReviewSources.noteIdOf(sourceId)
        val note = repository.notes.value.firstOrNull { it.id == noteId }
        if (note == null) {
            notifyUser("未找到该知识要点，无法加入复习")
            return false
        }
        val item = runCatching { store.addManual(note, clock()) }.getOrNull()
        if (item == null) {
            notifyUser("加入复习失败，请重试")
            return false
        }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /** 手动移除复习条目（记入 suppressedIds，防止自动收录再次创建）。 */
    fun removeReviewItem(itemId: String): Boolean {
        val store = reviewStore ?: return false
        val ok = runCatching { store.removeItem(itemId) }.getOrDefault(false)
        if (!ok) {
            notifyUser("移除失败：未找到该复习条目")
            return false
        }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /** 暂停/恢复复习条目（保留状态与历史；暂停项不进入到期/提醒/统计）。 */
    fun setReviewSuspended(itemId: String, suspended: Boolean): Boolean {
        val store = reviewStore ?: return false
        val ok = runCatching { store.setSuspended(itemId, suspended, clock()) }.getOrDefault(false)
        if (!ok) {
            notifyUser("操作失败：未找到该复习条目")
            return false
        }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /** 稍后提醒（10 分钟 / 1 小时等；写 snoozeUntil=now+minutes 并重排一次性闹钟）。 */
    fun snoozeReviewItem(itemId: String, minutes: Int): Boolean {
        val store = reviewStore ?: return false
        if (minutes !in ReviewLimits.SNOOZE_MINUTES) {
            notifyUser("稍后提醒时间无效")
            return false
        }
        val ok = runCatching { store.snooze(itemId, minutes, clock()) }.getOrDefault(false)
        if (!ok) {
            notifyUser("设置稍后提醒失败：未找到该复习条目")
            return false
        }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /** 明天再提醒：把已到期条目的 dueDay 改到本地明天（清 snooze；不改 FSRS 记忆参数/历史；不产生一次性提醒）。 */
    fun remindReviewTomorrow(itemId: String): Boolean {
        val store = reviewStore ?: return false
        val ok = runCatching { store.remindTomorrow(itemId, clock()) }.getOrDefault(false)
        if (!ok) {
            notifyUser("明天再提醒设置失败（仅对已到期的未暂停知识点生效）")
            return false
        }
        publishReview()
        onReviewDataLocallyChanged()
        return true
    }

    /**
     * 开始一个复习会话：创建 practice 模式会话（首条用户消息含知识点标题+内容快照+目标题量/难度），
     * 写入 `Session.study`（kind=review）与 `Session.reviewItemId`，记录本地映射并自动生成第一题；返回 sessionId。
     * 每次开始新建会话；同一会话评分后才算完成（不可重复评分）。进行中生成时拒绝。
     */
    fun startReview(itemId: String, overrides: StudyOverrides? = null): String? {
        if (!_loaded.value) {
            notifyUser("正在加载本地数据，请稍候")
            return null
        }
        if (_generation.value.isGenerating) {
            notifyUser("正在生成回复，请稍候或先停止")
            return null
        }
        if (!_settings.value.isConfigured) {
            notifyUser("请先到「设置」配置模型服务")
            return null
        }
        val store = reviewStore ?: return null
        val state = runCatching { store.currentState() }.getOrNull() ?: return null
        val item = state.items[itemId] ?: run {
            notifyUser("未找到该复习条目")
            return null
        }
        val study = ReviewStudy.resolveReview(state.settings, item, overrides)
        val targetCount = ReviewStudy.targetCount(study)
        val difficulty = study.difficulty
        cancelGeneration()
        cancelVoice()
        val now = clock()
        val referenceNoteIds = if (item.origin == ReviewLimits.ORIGIN_ANDROID) {
            val noteId = item.sourceId
            if (repository.notes.value.any { it.id == noteId }) listOf(noteId) else emptyList()
        } else {
            emptyList()
        }
        val sessionId = idGenerator()
        val session = Session(
            id = sessionId,
            mode = SessionMode.PRACTICE,
            title = Titles.forReview(item.title),
            goal = item.title,
            referenceNoteIds = referenceNoteIds,
            createdAt = now,
            updatedAt = now,
            messages = listOf(
                ChatMessage(
                    id = idGenerator(),
                    role = MessageRole.USER,
                    content = ConversationStart.reviewMessage(
                        itemTitle = item.title,
                        content = item.content,
                        targetCount = targetCount,
                        difficulty = difficulty,
                    ),
                    createdAt = now,
                    status = MessageStatus.COMPLETE,
                ),
            ),
            study = study,
            reviewItemId = item.id,
        )
        if (!repository.addSession(session, persist = false)) {
            notifyUser("保存会话失败，请检查存储空间")
        }
        runCatching { store.recordSessionStart(sessionId, item.id, targetCount, difficulty, now) }
        publishReview()
        persistSessionsAsync()
        generateAssistant(session.id)
        return session.id
    }

    /**
     * 提交复习自评（SPEC §4）：由调用方传入实际作答题数/可判定答对数（`rateReviewSession` 会自动从 answers 计算）。
     * 校验：rating 1..4、至少答一题、同一会话不可重复评分；成功后清 snooze、更新 FSRS/history/updatedAt，
     * 立即刷新 [review]、重排提醒并触发同步去抖。失败返回 null 并提示用户。
     */
    fun rateReview(
        sessionId: String,
        rating: Int,
        questionCount: Int,
        correctCount: Int,
    ): ReviewRatingOutcome? {
        val store = reviewStore ?: return null
        val session = repository.session(sessionId) ?: run {
            notifyUser("未找到复习会话，无法评分")
            return null
        }
        val itemId = session.reviewItemId ?: run {
            notifyUser("该会话不是复习会话，无法评分")
            return null
        }
        val state = runCatching { store.currentState() }.getOrNull() ?: return null
        val item = state.items[itemId] ?: run {
            notifyUser("复习条目不存在，无法评分")
            return null
        }
        if (runCatching { store.isSessionRated(sessionId, item) }.getOrDefault(false)) {
            notifyUser("该复习会话已评分，无需重复提交")
            return null
        }
        if (rating !in ReviewSelfAssessment.RATING_RANGE) {
            notifyUser("请选择掌握程度后再提交")
            return null
        }
        val stats = ReviewSelfAssessment.stats(session)
        if (stats.answered <= 0) {
            notifyUser("请先完成至少一题再自评")
            return null
        }
        // history.questionCount = 本次已作答题数（不能超过 session.answers 实际记录）；
        // correctCount = 可判定答对数（不超过已答数与该会话可判定正确数）。
        val answered = if (questionCount in 1..stats.answered) questionCount else stats.answered
        val correct = correctCount.coerceIn(0, minOf(answered, stats.knownCorrect))
        val targetCount = session.study?.let { ReviewStudy.targetCount(it) }?.takeIf { it > 0 }
        val difficulty = session.study?.difficulty
        val result = runCatching {
            store.rate(
                itemId = itemId,
                rating = rating,
                questionCount = answered,
                correctCount = correct,
                sessionId = sessionId,
                targetCount = targetCount,
                difficulty = difficulty,
                nowMs = clock(),
            )
        }.getOrNull() ?: run {
            notifyUser("评分失败，请重试")
            return null
        }
        publishReview()
        onReviewDataLocallyChanged()
        return ReviewRatingOutcome(
            item = result.item,
            preview = result.preview,
            nextDueDay = result.nextDueDay,
        )
    }

    /** 自评（推荐 UI 使用）：由 session.answers 自动计算已作答题数/可判定答对数并校验至少答一题。 */
    fun rateReviewSession(sessionId: String, rating: Int): ReviewRatingOutcome? {
        val session = repository.session(sessionId) ?: run {
            notifyUser("未找到复习会话，无法评分")
            return null
        }
        val stats = ReviewSelfAssessment.stats(session)
        return rateReview(sessionId, rating, stats.answered, stats.knownCorrect)
    }

    /** 兼容别名（android-ui 提案命名）。 */
    fun submitReviewRating(sessionId: String, rating: Int): ReviewRatingOutcome? = rateReviewSession(sessionId, rating)

    /** 兼容重载：按 sessionId + itemId + rating 评分（校验 itemId 与会话一致）；返回是否成功。 */
    fun rateReview(sessionId: String, itemId: String, rating: Int): Boolean {
        val session = repository.session(sessionId) ?: return false
        if (session.reviewItemId != itemId) {
            notifyUser("复习条目与会话不一致，无法评分")
            return false
        }
        return rateReviewSession(sessionId, rating) != null
    }

    /** 复习会话条信息（标题/目标题量/已答/可判定正确/建议自评/是否已完成/下次到期日）；非复习会话返回 null。 */
    fun reviewSessionInfo(sessionId: String): ReviewSessionInfo? {
        val store = reviewStore ?: return null
        val session = repository.session(sessionId) ?: return null
        val itemId = session.reviewItemId ?: return null
        val item = runCatching { store.currentState().items[itemId] }.getOrNull() ?: return null
        val completed = runCatching { store.isSessionRated(sessionId, item) }.getOrDefault(false)
        return ReviewUiStates.sessionInfo(session, item, completed)
    }

    /** 自评预览：item 当前 FSRS 卡四档下次到期日（key 1..4 → "YYYY-MM-DD"）；用于自评对话框“下次：…”。 */
    fun reviewPreview(itemId: String): Map<Int, String> {
        val item = runCatching { reviewStore?.currentState()?.items?.get(itemId) }.getOrNull() ?: return emptyMap()
        return ReviewUiStates.preview(item, clock())
    }

    /** 发送一条测试通知（设置页）；无通知权限/失败返回 false（不影响 in-app 提醒状态）。 */
    fun sendTestReviewNotification(): Boolean =
        runCatching { reviewNotifier?.showTest() == true }.getOrDefault(false)

    /** 导出 .ics 文本（全部未暂停条目；无条目/失败返回 null；UI 负责写 cache 并 ACTION_SEND）。 */
    fun buildReviewIcs(): String? {
        val store = reviewStore ?: return null
        val state = runCatching { store.currentState() }.getOrNull() ?: return null
        val exportable = state.items.values.filter { !it.suspended }
        if (exportable.isEmpty()) return null
        return runCatching { ReviewIcs.build(exportable, state.settings, clock()) }.getOrNull()
    }

    /** 重排提醒（通知权限授予后/回到前台时由 UI 调用；数据变更内部会自动重排）。 */
    fun rescheduleReviewReminders() {
        if (reviewStore == null) return
        viewModelScope.launch {
            withContext(ioDispatcher) { runCatching { reminderScheduling?.scheduleAll() } }
        }
    }

    /** 通知点击/外部打开复习页：置位 [openReview] 并刷新 review state（MainActivity 读 `open_review` extra 后调用）。 */
    fun requestOpenReview() {
        _openReview.value = true
        refreshReview()
    }

    /** UI 消费 [openReview] 事件后调用。 */
    fun consumeOpenReview() {
        _openReview.value = false
    }

    // ---- 兼容别名（android-ui 提案命名；语义与上面一致） ----

    fun saveReviewSettings(settings: ReviewSettings): Boolean = updateReviewSettings(settings)

    fun saveReviewOverride(itemId: String, override: Override?): Boolean = setReviewOverride(itemId, override)

    fun enrollReviewSource(sourceId: String): Boolean = addReviewItem(sourceId)

    fun setReviewItemSuspended(itemId: String, suspended: Boolean): Boolean = setReviewSuspended(itemId, suspended)

    fun remindReviewItemTomorrow(itemId: String): Boolean = remindReviewTomorrow(itemId)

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
            unlinkSeedSession(sessionId)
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
        // 释放已加载的本地识别模型可能需等待正在进行的原生解码结束，放到后台线程避免阻塞主线程/ANR。
        runCatching {
            CoroutineScope(Dispatchers.IO).launch { runCatching { localAsrEngine.release() } }
        }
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
        private val localAsrEngine: LocalAsrEngine = NoOpLocalAsrEngine(),
        private val localAsrManager: LocalAsrModelManager = NoOpLocalAsrModelManager,
        private val proAsrService: ProAsrService = NoOpProAsrService(),
        private val voiceSettingsStore: VoiceSettingsStore = InMemoryVoiceSettingsStore(),
        private val proActiveOverride: StateFlow<Boolean>? = null,
        private val accountDeps: AccountDeps? = null,
        private val reviewStore: ReviewStore? = null,
        private val reviewTestModeStore: ReviewTestModeStore = InMemoryReviewTestModeStore(),
        private val reminderScheduling: ReviewReminderScheduling? = null,
        private val reviewNotifier: ReviewNotifier? = null,
        private val freeTierSupabaseUrl: String = "",
        private val proStore: ProStore = InMemoryProStore(),
        private val discoverStore: DiscoverStore = InMemoryDiscoverStore(),
        private val seedCatalogStore: SeedCatalogStore? = null,
        private val seedLinkStore: SeedLinkStore? = null,
        private val learningProfileStore: LearningProfileStore? = null,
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
                    localAsrEngine = localAsrEngine,
                    localAsrManager = localAsrManager,
                    proAsrService = proAsrService,
                    voiceSettingsStore = voiceSettingsStore,
                    proActiveOverride = proActiveOverride,
                    accountDeps = accountDeps,
                    reviewStore = reviewStore,
                    reviewTestModeStore = reviewTestModeStore,
                    reminderScheduling = reminderScheduling,
                    reviewNotifier = reviewNotifier,
                    freeTierSupabaseUrl = freeTierSupabaseUrl,
                    proStore = proStore,
                    discoverStore = discoverStore,
                    seedCatalogStore = seedCatalogStore,
                    seedLinkStore = seedLinkStore,
                    learningProfileStore = learningProfileStore,
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
