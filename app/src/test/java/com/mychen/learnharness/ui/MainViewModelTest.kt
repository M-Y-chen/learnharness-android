package com.mychen.learnharness.ui

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.data.store.InMemoryDiscoverStore
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.SessionAnalysis
import com.mychen.learnharness.domain.SessionProgress
import com.mychen.learnharness.domain.discover.DiscoverAi
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverBasis
import com.mychen.learnharness.domain.discover.DiscoverBasisPoint
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.network.ApiError
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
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

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: LearnRepository
    private lateinit var storage: InMemorySettingsStorage
    private lateinit var chat: FakeChatService
    private lateinit var viewModel: MainViewModel
    private var now = 1_000L
    private var idCounter = 0

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = LearnRepository(tempFolder.root, clock = { now })
        storage = InMemorySettingsStorage(ModelSettings(apiKey = "sk-test"))
        chat = FakeChatService()
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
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

    private fun singleQuestion(
        id: String = "q1",
        prompt: String = "1+1=?",
        answer: String = "B",
        explanation: String = "因为 1+1=2",
    ) = """
        ```lh-question
        {"id":"$id","kind":"single","prompt":"$prompt","options":[{"id":"A","text":"1"},{"id":"B","text":"2"}],"answer":["$answer"],"explanation":"$explanation"}
        ```
    """.trimIndent()

    private val shortQuestion = """
        请简要解释：

        ```lh-question
        {"id":"q1","kind":"short","prompt":"解释一下","options":[],"answer":[],"reference":"参考要点 A","explanation":"补充说明"}
        ```
    """.trimIndent()

    private fun aiCardJson(title: String, category: String = "math"): String =
        """{"title":"$title","summary":"这是一句用于测试的 AI 卡片导语文字。","body":"第一段正文，足够长以便通过校验，并且与云图内容相关。第二段继续补充说明，让正文达到最小长度要求，同时不包含任何 Markdown 标记或链接。","category":"$category","level":"basic","tags":["云图","测试","学习"],"art":"probability","readMinutes":1}"""

    private fun aiResponse(vararg titles: String): String =
        """{"cards":[${titles.joinToString(",") { aiCardJson(it) }}]}"""

    private fun newDiscoverAiViewModel(
        store: InMemoryDiscoverStore,
        settingsStorage: InMemorySettingsStorage = storage,
    ) = MainViewModel(
        repository = repository,
        settingsStorage = settingsStorage,
        chatService = chat,
        ioDispatcher = dispatcher,
        clock = { now },
        idGenerator = { "gen-${++idCounter}" },
        streamPersistIntervalMs = 0L,
        discoverStore = store,
    )

    private fun currentSession(id: String) = viewModel.sessions.value.first { it.id == id }

    private fun reloadFromDisk(): LearnRepository = LearnRepository(tempFolder.root, clock = { now }).also { it.load() }

    // -----------------------------------------------------------------------
    // 初始化
    // -----------------------------------------------------------------------

    @Test
    fun `init loads settings and data`() = runTest(dispatcher) {
        advanceUntilIdle()
        assertTrue(viewModel.loaded.value)
        assertEquals("sk-test", viewModel.settings.value.apiKey)
        assertTrue(viewModel.sessions.value.isEmpty())
        assertTrue(viewModel.notes.value.isEmpty())
        assertFalse(viewModel.generation.value.isGenerating)
    }

    // -----------------------------------------------------------------------
    // 学习会话
    // -----------------------------------------------------------------------

    @Test
    fun `startLearning injects reference notes and saves plan question and notes on completion`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession("old", "旧课", 1, listOf(NotePointInput("n1", "旧要点", "旧内容")))

        val assistantContent = buildString {
            append("先做一道摸底题。\n\n")
            append("```lh-plan\n{\"steps\":[{\"id\":\"s1\",\"title\":\"摸底\",\"status\":\"active\"},{\"id\":\"s2\",\"title\":\"讲解\",\"status\":\"pending\"}]}\n```\n\n")
            append(singleQuestion()).append("\n\n")
            append("```lh-notes\n{\"points\":[{\"id\":\"n1\",\"title\":\"贝叶斯要点\",\"content\":\"要点内容\"}]}\n```")
        }
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Reasoning("先分析一下"),
                StreamEvent.Content(assistantContent),
                StreamEvent.Finished("stop"),
            )
        }

        val created = viewModel.startLearning("理解贝叶斯定理", "学过概率论", true)
        assertNotNull(created)
        advanceUntilIdle()
        val id = created!!

        val session = currentSession(id)
        assertEquals(com.mychen.learnharness.data.model.SessionMode.LEARN, session.mode)
        assertEquals("理解贝叶斯定理", session.goal)
        assertEquals("学过概率论", session.background)
        assertEquals("理解贝叶斯定理", session.title)
        assertEquals(listOf("old:n1"), session.referenceNoteIds)
        assertFalse(viewModel.generation.value.isGenerating)

        // 消息
        assertEquals(2, session.messages.size)
        val assistant = session.messages.last()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.COMPLETE, assistant.status)
        assertEquals(assistantContent, assistant.content)
        assertEquals("先分析一下", assistant.reasoning)
        assertEquals(com.mychen.learnharness.data.model.MessageRole.USER, session.messages.first().role)
        assertTrue(session.messages.first().content.contains("【学习目标】理解贝叶斯定理"))
        assertTrue(session.messages.first().content.contains("【我的基础/补充说明】学过概率论"))

        // 计划 / 题号 / 要点
        assertEquals(listOf("s1", "s2"), session.plan?.steps?.map { it.id })
        assertEquals("s1", session.plan?.activeStep?.id)
        assertEquals(listOf("q1"), session.questionIds)
        val savedNote = repository.notes.value.single { it.sessionId == id }
        assertEquals("贝叶斯要点", savedNote.title)
        assertEquals("要点内容", savedNote.content)
        assertEquals(session.title, savedNote.sessionTitle)
        assertEquals(id, savedNote.sessionId)

        // 发给模型的请求
        val request = chat.requests.single()
        assertTrue(request.systemPrompt.contains("学习教练"))
        assertTrue(request.systemPrompt.contains("学习目标：理解贝叶斯定理"))
        assertTrue(request.systemPrompt.contains("《旧要点》"))
        assertTrue(request.systemPrompt.contains("旧内容"))
        assertTrue(request.systemPrompt.contains("当前学习计划：暂无"))
        assertEquals(1, request.messages.size)
        assertEquals("user", request.messages.single().role)
        assertTrue(request.messages.single().content.contains("【学习目标】理解贝叶斯定理"))
        assertEquals("sk-test", chat.settingsUsed.single().apiKey)

        // 落盘
        val reloaded = reloadFromDisk()
        assertEquals(assistantContent, reloaded.sessions.value.single().messages.last().content)
        assertEquals("s1", reloaded.sessions.value.single().plan?.steps?.first()?.id)
        assertEquals(1, reloaded.notes.value.count { it.sessionId == id })
    }

    @Test
    fun `startLearning without notes and without configuration guidance`() = runTest(dispatcher) {
        val events = collectEvents()
        advanceUntilIdle()
        assertNull(viewModel.startLearning("   ", "基础", true))
        advanceUntilIdle()
        assertTrue(events.any { it.contains("请输入学习目标") })
        assertTrue(viewModel.sessions.value.isEmpty())
        assertEquals(0, chat.requests.size)

        // 清空数据后未配置 → 拒绝开始并提示去设置
        viewModel.clearAllData()
        advanceUntilIdle()
        assertNull(viewModel.startLearning("新的目标", "", false))
        advanceUntilIdle()
        assertTrue(events.any { it.contains("请先到「设置」配置模型服务") })
        assertTrue(viewModel.sessions.value.isEmpty())
        assertEquals(0, chat.requests.size)
    }

    @Test
    fun `goalSetup learning keeps raw first message and injects goal confirmation prompt`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content("好的。你更想先应付考试，还是能读懂实际案例？"),
                StreamEvent.Finished("stop"),
            )
        }
        val raw = "我想理解贝叶斯定理，但基础不太好"

        val created = viewModel.startLearning(raw, "", false, goalSetup = true)
        assertNotNull(created)
        advanceUntilIdle()
        val id = created!!

        val session = currentSession(id)
        assertTrue("新入口会话标记首轮目标确认", session.goalSetup)
        assertEquals(raw, session.goal)
        assertEquals(listOf(raw), session.messages.take(1).map { it.content })

        val request = chat.requests.single()
        assertTrue("首轮系统提示应要求确认目标", request.systemPrompt.contains("首次目标确认（App 阶段规则"))
        assertFalse("首轮不应注入摸底/出题配置", request.systemPrompt.contains("## 本次出题配置（App 生成"))
        assertFalse("首轮不应有摸底进度", request.systemPrompt.contains("摸底进度"))
        assertEquals("首条用户消息应为用户原话", raw, request.messages.single().content)
        assertFalse("旧模板不应出现在新入口", request.messages.single().content.contains("【学习目标】"))

        // 首轮标记随会话落盘，重启后仍能正确恢复教学阶段。
        val reloaded = reloadFromDisk().sessions.value.single()
        assertTrue(reloaded.goalSetup)
        assertEquals(raw, reloaded.messages.first().content)
    }

    @Test
    fun `goalSetup session exits confirmation stage after the first assistant reply`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content("好的。你更想先应付考试，还是能读懂实际案例？"),
                StreamEvent.Finished("stop"),
            )
        }
        val raw = "我想理解贝叶斯定理，但基础不太好"
        val created = viewModel.startLearning(raw, "", false, goalSetup = true)
        assertNotNull(created)
        advanceUntilIdle()
        val id = created!!

        // 学习者回复确认信息后，第二轮应回到正常教学（摸底 + 本次出题配置），历史保留原话与确认问答。
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content("先做一道摸底题。\n\n${singleQuestion()}"),
                StreamEvent.Finished("stop"),
            )
        }
        viewModel.sendMessage(id, "我学过概率论，想能读懂实际案例")
        advanceUntilIdle()

        val session = currentSession(id)
        assertEquals(4, session.messages.size)
        assertEquals(raw, session.messages.first().content)
        assertEquals("我学过概率论，想能读懂实际案例", session.messages[2].content)
        assertEquals("q1", session.questionIds.single())

        val second = chat.requests[1]
        assertFalse(second.systemPrompt.contains("首次目标确认（App 阶段规则"))
        assertTrue(second.systemPrompt.contains("目标确认：学习者已通过首轮对话确认/澄清学习目标与基础"))
        assertTrue(second.systemPrompt.contains("## 本次出题配置（App 生成"))
        assertTrue(second.systemPrompt.contains("摸底进度：已出 0 题 / 目标 3 题"))
        assertEquals(raw, second.messages.first().content)
        assertEquals("我学过概率论，想能读懂实际案例", second.messages.last().content)
    }

    @Test
    fun `useFreeModel switches to basic teacher when no account manager is available`() = runTest(dispatcher) {
        advanceUntilIdle()
        val freeVm = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "free-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            freeTierSupabaseUrl = "https://proj.supabase.co",
        )
        advanceUntilIdle()

        freeVm.useFreeModel()
        advanceUntilIdle()

        val next = freeVm.settings.value
        assertTrue("应切换到免费体验", FreeTier.isFree(next))
        assertEquals(FreeTier.MODEL, next.model)
        assertEquals("", next.apiKey)
        // 设置已持久化：重新读取存储仍是免费体验。
        assertTrue(FreeTier.isFree(storage.load()))
    }

    @Test
    fun `discover favorites persist locally and clear with all data`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        fun newVm() = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "discover-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            discoverStore = store,
        )
        val vm = newVm()
        advanceUntilIdle()

        vm.toggleDiscoverFavorite("math-bayes")
        advanceUntilIdle()
        assertTrue("math-bayes" in vm.discover.value.favorites)
        assertTrue("math-bayes" in store.favorites())

        // 新的 ViewModel（模拟重启）从同一个本机 store 恢复收藏。
        val vm2 = newVm()
        advanceUntilIdle()
        assertTrue("math-bayes" in vm2.discover.value.favorites)

        // 收藏可取消。
        vm2.toggleDiscoverFavorite("math-bayes")
        advanceUntilIdle()
        assertEquals(emptySet<String>(), vm2.discover.value.favorites)

        // 清空本地数据一并清除发现页本机状态。
        vm2.clearAllData()
        advanceUntilIdle()
        assertEquals(DiscoverUiState(), vm2.discover.value)
        assertTrue(store.favorites().isEmpty())
    }

    // -----------------------------------------------------------------------
    // 发现：AI 根据云图生成
    // -----------------------------------------------------------------------

    @Test
    fun `discover ai auto generation stores a batch and does not immediately regenerate`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store)
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("云图延伸一", "云图延伸二", "相近新知识", "兴趣方向")),
                StreamEvent.Finished("stop"),
            )
        }

        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()

        assertEquals(4, vm.discover.value.aiCards.size)
        assertTrue(vm.discover.value.aiCards.all { it.isAi })
        assertEquals(
            listOf("云图延伸一", "云图延伸二", "相近新知识", "兴趣方向"),
            vm.discover.value.aiCards.map { it.title },
        )
        assertNull(vm.discover.value.aiError)
        assertFalse(vm.discover.value.aiLoading)
        assertEquals("自动生成的 AI 卡应写入本机存储", 4, store.aiSnapshot().cards.size)
        assertEquals(1, chat.requests.size)
        assertTrue(chat.requests.single().systemPrompt.contains("只输出一个 JSON 对象"))
        assertTrue(chat.requests.single().messages.single().content.contains("（暂无）"))
        assertFalse("自定义老师保持默认思考设置", chat.requests.single().disableThinking)
        assertEquals("白名单/当前老师被用于生成", "sk-test", chat.settingsUsed.single().apiKey)

        // 同一上下文、刚生成成功 → 再进入发现不重复请求（不因新增 AI 卡而循环）。
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()
        assertEquals(1, chat.requests.size)

        // 超过 24 小时自动刷新一批；旧卡保留、新卡在前。
        now += DiscoverAi.AUTO_REFRESH_INTERVAL_MS
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("第二批次一", "第二批次二", "第二批次三", "第二批次四")),
                StreamEvent.Finished("stop"),
            )
        }
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()

        assertEquals(2, chat.requests.size)
        assertEquals(8, vm.discover.value.aiCards.size)
        assertEquals("第二批次一", vm.discover.value.aiCards.first().title)
        assertEquals("第二批次四", vm.discover.value.aiCards[3].title)
        assertEquals("云图延伸一", vm.discover.value.aiCards[4].title)
        assertEquals("旧批次也应保留", 8, store.aiSnapshot().cards.size)
    }

    @Test
    fun `discover ai disables glm thinking for free tier requests`() = runTest(dispatcher) {
        advanceUntilIdle()
        val freeSettings = ModelSettings(
            provider = ProviderPreset.CUSTOM,
            baseUrl = FreeTier.baseUrl("https://example.supabase.co", "a".repeat(32)),
            model = FreeTier.MODEL,
            apiKey = "",
        )
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store, InMemorySettingsStorage(freeSettings))
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("免费卡一", "免费卡二", "免费卡三", "免费卡四")),
                StreamEvent.Finished("stop"),
            )
        }

        vm.generateDiscoverAi(null)
        advanceUntilIdle()

        assertEquals(4, store.aiSnapshot().cards.size)
        val request = chat.requests.single()
        assertTrue("免费体验（GLM）的发现请求必须显式关闭思考", request.disableThinking)
        assertEquals("glm-4.5-flash", chat.settingsUsed.single().model)
        assertTrue("免费体验请求也应带 JSON 转义约束", request.systemPrompt.contains("不要出现英文双引号"))
    }

    @Test
    fun `discover ai stores generation basis on each generated card`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession(
            "s-basis",
            "贝叶斯学习",
            1,
            listOf(NotePointInput("n1", "贝叶斯公式", "用先验概率和似然更新后验概率")),
        )
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store)
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("带基础卡一", "带基础卡二", "带基础卡三", "带基础卡四")),
                StreamEvent.Finished("stop"),
            )
        }

        vm.generateDiscoverAi(null)
        advanceUntilIdle()

        val cards = store.aiSnapshot().cards
        assertEquals(4, cards.size)
        val basis = cards.first().basis
        assertNotNull("AI 卡应保存生成时基础", basis)
        assertTrue("生成时未开始的知识点应进入基础", basis!!.notStarted.any { it.title == "贝叶斯公式" })
        assertTrue("同一批卡共享同一份生成时基础", cards.all { it.basis == basis })
    }

    @Test
    fun `startLearningFromCard seeds card content and recorded basis without retyping`() = runTest(dispatcher) {
        advanceUntilIdle()
        val basis = DiscoverBasis(
            mastered = listOf(DiscoverBasisPoint("贝叶斯公式", 8.3)),
            learning = listOf(DiscoverBasisPoint("条件概率的定义", 2.3)),
            notStarted = listOf(DiscoverBasisPoint("常见误区")),
            difficulty = Difficulty.CHALLENGE,
            direction = "概率在医疗检测中的应用",
            recordedAtMs = 123_456L,
        )
        val card = DiscoverCard(
            id = "ai-card-1",
            title = "贝叶斯应用",
            summary = "用贝叶斯公式优化医学检测判断。",
            body = "贝叶斯公式在医学检测中有重要应用。\n\n先验概率与检测结果共同决定后验概率。",
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("贝叶斯", "医学检测"),
            art = DiscoverArt.PROBABILITY,
            readMinutes = 2,
            isAi = true,
            basis = basis,
        )

        val id = viewModel.startLearningFromCard(card)
        assertNotNull(id)
        advanceUntilIdle()

        val session = viewModel.sessions.value.first { it.id == id }
        assertEquals(SessionMode.LEARN, session.mode)
        assertEquals("贝叶斯应用", session.goal)
        assertTrue("首轮应由 AI 确认起点", session.goalSetup)
        val first = session.messages.first().content
        assertTrue("首条消息应自动带入卡片内容，无需重输", first.contains("学习这张发现卡") && first.contains("贝叶斯应用"))
        assertTrue("正文应进入会话", first.contains("先验概率与检测结果共同决定后验概率"))
        assertTrue("基础来源应说明为生成时记录", first.contains("生成时记录"))
        assertTrue("基础应进入会话 background", session.background.contains("系统记录的学习基础 · 生成时记录"))
        assertTrue(session.background.contains("已掌握（1）：贝叶斯公式"))
        assertTrue(session.background.contains("出题难度：挑战"))
        assertTrue(session.background.contains("概率在医疗检测中的应用"))
        assertEquals(1, chat.requests.size)
        assertFalse("卡内学习沿用当前老师设置，不强制关闭思考", chat.requests.single().disableThinking)
    }

    @Test
    fun `startLearningFromCard uses current system basis for built-in card`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession(
            "s-current",
            "贝叶斯学习",
            1,
            listOf(NotePointInput("n1", "贝叶斯公式", "用先验概率和似然更新后验概率")),
        )
        advanceUntilIdle()
        val card = DiscoverCard(
            id = "math-bayes-built-in",
            title = "贝叶斯思维",
            summary = "用概率的眼光看待不确定性。",
            body = "贝叶斯思维不是追求确定的答案，而是给不同的可能性分配权重。",
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.BASIC,
            tags = listOf("贝叶斯", "概率"),
            art = DiscoverArt.PROBABILITY,
            readMinutes = 2,
        )

        val id = viewModel.startLearningFromCard(card)
        assertNotNull(id)
        advanceUntilIdle()

        val session = viewModel.sessions.value.first { it.id == id }
        assertTrue(session.background.contains("系统记录的学习基础 · 当前记录"))
        assertTrue("当前知识云图应进入基础", session.background.contains("贝叶斯公式"))
        assertTrue("未复习要点应标为未开始", session.background.contains("未开始（1）"))
        assertTrue(session.messages.first().content.contains("当前记录"))
        assertEquals("贝叶斯思维", session.goal)
    }

    @Test
    fun `discover ai manual direction is sent and does not trigger auto again`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store)
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("方向卡一", "方向卡二", "方向卡三", "方向卡四")),
                StreamEvent.Finished("stop"),
            )
        }

        vm.generateDiscoverAi("概率在医疗检测中的应用")
        advanceUntilIdle()

        assertEquals(1, chat.requests.size)
        assertTrue(chat.requests.single().messages.single().content.contains("概率在医疗检测中的应用"))
        assertEquals("概率在医疗检测中的应用", store.aiSnapshot().direction)
        assertEquals(4, store.aiSnapshot().cards.size)
        assertTrue(store.aiSnapshot().contextSignature.isNotBlank())

        // 手动方向只用于本次；自动签名不含方向，不会因为方向字段变化而立刻再生成。
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()
        assertEquals(1, chat.requests.size)
        assertEquals("方向卡一", vm.discover.value.aiCards.first().title)
    }

    @Test
    fun `discover ai keeps favorites across refresh and delete cleans related state`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store)
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("首批一", "首批二", "首批三", "首批四")),
                StreamEvent.Finished("stop"),
            )
        }
        vm.generateDiscoverAi(null)
        advanceUntilIdle()
        val firstId = vm.discover.value.aiCards.first().id
        vm.toggleDiscoverFavorite(firstId)
        advanceUntilIdle()
        assertTrue(firstId in vm.discover.value.favorites)

        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("次批一", "次批二", "次批三", "次批四")),
                StreamEvent.Finished("stop"),
            )
        }
        vm.generateDiscoverAi(null)
        advanceUntilIdle()

        assertEquals(8, vm.discover.value.aiCards.size)
        assertTrue("收藏的旧 AI 卡换一批后仍保留", vm.discover.value.aiCards.any { it.id == firstId })
        assertTrue("新批次在前", vm.discover.value.aiCards.first().title == "次批一")

        vm.deleteDiscoverAiCard(firstId)
        advanceUntilIdle()
        assertFalse(vm.discover.value.aiCards.any { it.id == firstId })
        assertFalse("删除 AI 卡同时取消收藏", firstId in vm.discover.value.favorites)
        assertFalse(store.aiSnapshot().cards.any { it.id == firstId })
        assertTrue(store.favorites().isEmpty())
        // 未知/内置 id 不会被误删，也不应改变状态。
        vm.deleteDiscoverAiCard("math-bayes")
        advanceUntilIdle()
        assertEquals(7, vm.discover.value.aiCards.size)
    }

    @Test
    fun `discover ai failure keeps old cards and auto retries after cooldown`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store)
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("首批一", "首批二", "首批三", "首批四")),
                StreamEvent.Finished("stop"),
            )
        }
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()
        assertEquals(4, vm.discover.value.aiCards.size)

        // 收藏变化 → 上下文签名变化；模拟网络失败。
        vm.toggleDiscoverFavorite("math-bayes")
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Failed(ApiError("网络连接失败"))) }
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()

        assertEquals("失败时保留旧 AI 卡", 4, vm.discover.value.aiCards.size)
        assertEquals("网络连接失败", vm.discover.value.aiError)
        assertFalse(vm.discover.value.aiLoading)
        assertEquals(2, chat.requests.size)
        assertTrue("失败信息写入快照用于冷却", store.aiSnapshot().lastAttemptFailed)
        assertTrue(store.aiSnapshot().lastAttemptSignature.isNotBlank())

        // 同一上下文 5 分钟内不自动重试。
        now += 5 * 60 * 1000
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()
        assertEquals(2, chat.requests.size)

        // 超过 10 分钟冷却后自动重试；成功后清错误并保留/追加卡片。
        now += 6 * 60 * 1000
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("恢复卡一", "恢复卡二", "恢复卡三", "恢复卡四")),
                StreamEvent.Finished("stop"),
            )
        }
        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()
        assertEquals(3, chat.requests.size)
        assertEquals(8, vm.discover.value.aiCards.size)
        assertNull(vm.discover.value.aiError)
        assertFalse(store.aiSnapshot().lastAttemptFailed)
        assertTrue(vm.discover.value.aiCards.any { it.title == "恢复卡一" })
    }

    @Test
    fun `discover ai manual parse failure reports error and keeps previous cards`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store)
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flowOf(
                StreamEvent.Content(aiResponse("首批一", "首批二", "首批三", "首批四")),
                StreamEvent.Finished("stop"),
            )
        }
        vm.generateDiscoverAi(null)
        advanceUntilIdle()
        assertEquals(4, vm.discover.value.aiCards.size)

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("这不是 JSON"), StreamEvent.Finished("stop")) }
        vm.generateDiscoverAi(null)
        advanceUntilIdle()

        assertEquals("解析失败不应覆盖旧卡", 4, vm.discover.value.aiCards.size)
        assertNotNull(vm.discover.value.aiError)
        assertTrue(vm.discover.value.aiError.orEmpty().contains("无法解析"))
        assertFalse(vm.discover.value.aiLoading)
    }

    @Test
    fun `discover ai is skipped when no teacher is configured`() = runTest(dispatcher) {
        advanceUntilIdle()
        val store = InMemoryDiscoverStore()
        val vm = newDiscoverAiViewModel(store, InMemorySettingsStorage(ModelSettings()))
        advanceUntilIdle()

        vm.maybeAutoGenerateDiscoverAi()
        advanceUntilIdle()
        assertEquals("未配置时不发请求", 0, chat.requests.size)
        assertTrue(vm.discover.value.aiCards.isEmpty())

        vm.generateDiscoverAi(null)
        advanceUntilIdle()
        assertEquals(0, chat.requests.size)
        assertNotNull(vm.discover.value.aiError)
        assertTrue(vm.discover.value.aiError.orEmpty().contains("配置老师"))
    }

    // -----------------------------------------------------------------------
    // 练习会话
    // -----------------------------------------------------------------------

    @Test
    fun `practice session injects selected notes ignores plan blocks and tracks question count`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession("old", "旧课", 1, listOf(NotePointInput("n1", "要点甲", "内容甲")))

        val content = buildString {
            append("先来一题。\n\n")
            append("```lh-plan\n{\"steps\":[{\"id\":\"s1\",\"title\":\"不应生效\",\"status\":\"active\"}]}\n```\n\n")
            append("```lh-question\n{\"id\":\"q1\",\"kind\":\"single\",\"prompt\":\"甲？\",\"options\":[{\"id\":\"A\",\"text\":\"是\"},{\"id\":\"B\",\"text\":\"否\"}],\"answer\":[\"A\"]}\n```")
        }
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content(content), StreamEvent.Finished("stop")) }

        val id = viewModel.startPractice("专项练习", listOf("old:n1"))!!
        advanceUntilIdle()
        val session = currentSession(id)

        assertEquals(com.mychen.learnharness.data.model.SessionMode.PRACTICE, session.mode)
        assertEquals("专项练习", session.title)
        assertNull("练习模式不应用 lh-plan", session.plan)
        assertEquals(listOf("q1"), session.questionIds)
        assertEquals(listOf("old:n1"), session.referenceNoteIds)
        assertEquals("已出 1 题", SessionProgress.subtitle(session))

        val request = chat.requests.single()
        assertTrue(request.systemPrompt.contains("练习教练"))
        assertTrue(request.systemPrompt.contains("练习模式"))
        assertTrue(request.systemPrompt.contains("《要点甲》"))
        assertFalse(request.systemPrompt.contains("当前学习计划（App 已保存的快照）"))
        assertTrue(request.messages.single().content.contains("【练习主题】专项练习"))

        // 未配置的要点 id 被忽略
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("好的。"), StreamEvent.Finished("stop")) }
        val id2 = viewModel.startPractice("只靠主题", listOf("missing:id"))!!
        advanceUntilIdle()
        val second = currentSession(id2)
        assertTrue(second.referenceNoteIds.isEmpty())
        assertTrue(chat.requests.last().systemPrompt.contains("参考知识要点\n无。"))
    }

    @Test
    fun `practice session by notes only uses note title and clears note selection`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession("old", "旧课", 1, listOf(NotePointInput("n1", "贝叶斯公式", "内容")))
        viewModel.toggleNoteSelection("old:n1")
        assertEquals(listOf("old:n1"), viewModel.selectedNoteIds.value)

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("练习开始。"), StreamEvent.Finished("stop")) }
        val id = viewModel.startPractice("", listOf("old:n1"))!!
        advanceUntilIdle()

        val session = currentSession(id)
        assertEquals("要点练习：贝叶斯公式", session.title)
        assertEquals("", session.goal)
        assertTrue(viewModel.selectedNoteIds.value.isEmpty())
        assertTrue(chat.requests.single().messages.single().content.contains("参考知识要点"))
    }

    @Test
    fun `startPractice validates input`() = runTest(dispatcher) {
        val events = collectEvents()
        advanceUntilIdle()
        assertNull(viewModel.startPractice("   ", emptyList()))
        advanceUntilIdle()
        assertTrue(events.any { it.contains("至少选择一条知识要点") })
        assertTrue(viewModel.sessions.value.isEmpty())
        assertEquals(0, chat.requests.size)
    }

    // -----------------------------------------------------------------------
    // 流式 / 停止
    // -----------------------------------------------------------------------

    @Test
    fun `sendMessage streams increments and stop keeps partial content as stopped`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("你好，我是教练。"), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()

        chat.streamHandler = { _, _ ->
            flow {
                emit(StreamEvent.Content("第一段"))
                delay(100)
                emit(StreamEvent.Content("第二段"))
                emit(StreamEvent.Finished("stop"))
            }
        }
        viewModel.sendMessage(id, "继续讲")
        advanceTimeBy(50)
        runCurrent()

        var session = currentSession(id)
        assertEquals(4, session.messages.size)
        val streaming = session.messages.last()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.STREAMING, streaming.status)
        assertEquals("第一段", streaming.content)
        assertTrue(viewModel.generation.value.isGenerating)
        assertEquals(id, viewModel.generation.value.sessionId)

        // 生成中再发送被拒绝，不追加消息
        viewModel.sendMessage(id, "插队消息")
        runCurrent()
        assertEquals(4, currentSession(id).messages.size)

        viewModel.stopGeneration()
        advanceUntilIdle()

        session = currentSession(id)
        assertFalse(viewModel.generation.value.isGenerating)
        assertEquals(4, session.messages.size)
        val stopped = session.messages.last()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.STOPPED, stopped.status)
        assertEquals("第一段", stopped.content)
        assertNull(stopped.error)
        assertEquals("继续讲", session.messages[2].content)
        assertEquals(com.mychen.learnharness.data.model.MessageRole.USER, session.messages[2].role)

        val reloaded = reloadFromDisk()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.STOPPED, reloaded.sessions.value.single().messages.last().status)
        assertEquals("第一段", reloaded.sessions.value.single().messages.last().content)
    }

    @Test
    fun `failed generation shows error and retry reuses user message without leaking failed reply`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ ->
            flow {
                emit(StreamEvent.Content("已经写了一半"))
                emit(StreamEvent.Failed(com.mychen.learnharness.network.ApiError("网络错误：连接中断")))
            }
        }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()

        var session = currentSession(id)
        assertEquals(2, session.messages.size)
        val failed = session.messages.last()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.ERROR, failed.status)
        assertEquals("已经写了一半", failed.content)
        assertEquals("网络错误：连接中断", failed.error)
        assertFalse(viewModel.generation.value.isGenerating)

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("这次成功了"), StreamEvent.Finished("stop")) }
        viewModel.retry(id)
        advanceUntilIdle()

        session = currentSession(id)
        assertEquals("重试应替换失败消息而不是追加", 2, session.messages.size)
        val ok = session.messages.last()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.COMPLETE, ok.status)
        assertEquals("这次成功了", ok.content)
        assertNull(ok.error)
        assertEquals(2, chat.requests.size)
        // 重试请求的历史中不包含失败消息
        assertEquals(1, chat.requests[1].messages.size)
        assertEquals("user", chat.requests[1].messages.single().role)

        val reloaded = reloadFromDisk()
        assertEquals("这次成功了", reloaded.sessions.value.single().messages.last().content)
        assertEquals(2, reloaded.sessions.value.single().messages.size)
    }

    @Test
    fun `retry is ignored when last message is not an error`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("正常回复"), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        viewModel.retry(id)
        advanceUntilIdle()
        assertEquals(1, chat.requests.size)
        assertEquals(2, currentSession(id).messages.size)
    }

    @Test
    fun `empty or reasoning-only completion becomes retryable error`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Reasoning("只有思考"), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        val message = currentSession(id).messages.last()
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.ERROR, message.status)
        assertTrue(message.error!!.contains("思考过程"))
        assertEquals("只有思考", message.reasoning)
        assertFalse(viewModel.generation.value.isGenerating)
    }

    // -----------------------------------------------------------------------
    // 题卡作答
    // -----------------------------------------------------------------------

    @Test
    fun `choice answer is graded locally forwarded to AI and cannot be submitted twice`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("题目：\n\n" + singleQuestion()), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("算术", "", false)!!
        advanceUntilIdle()
        val question = MessageParser.parse(currentSession(id).messages.last().content, ParseMode.COMPLETE).questions.single()
        assertEquals(listOf("q1"), currentSession(id).questionIds)

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("回答正确，因为 1+1=2。"), StreamEvent.Finished("stop")) }
        viewModel.submitAnswer(id, question, listOf("B"), "", "先排除 A")

        // 本地判分立即可见，AI 反馈仍在生成
        assertTrue(viewModel.generation.value.isGenerating)
        var session = currentSession(id)
        assertEquals(4, session.messages.size)
        val record = session.answers["q1"]!!
        assertEquals(true, record.correct)
        assertEquals(listOf("B"), record.selected)
        assertEquals("先排除 A", record.reasoning)
        assertEquals(com.mychen.learnharness.data.model.QuestionKind.SINGLE, record.kind)
        val answerMessage = session.messages[2]
        assertEquals("【作答】题号 q1\n我的思路：先排除 A\n我的答案：B", answerMessage.content)
        assertEquals(com.mychen.learnharness.data.model.MessageRole.USER, answerMessage.role)

        // 生成中/已作答后再次提交被忽略
        viewModel.submitAnswer(id, question, listOf("A"), "", "")
        advanceUntilIdle()
        session = currentSession(id)
        viewModel.submitAnswer(id, question, listOf("A"), "", "")
        advanceUntilIdle()

        session = currentSession(id)
        assertEquals(1, session.answers.size)
        assertEquals(true, session.answers["q1"]!!.correct)
        assertEquals(listOf("B"), session.answers["q1"]!!.selected)
        assertEquals(4, session.messages.size)
        assertEquals(com.mychen.learnharness.data.model.MessageStatus.COMPLETE, session.messages.last().status)
        assertEquals("回答正确，因为 1+1=2。", session.messages.last().content)

        // 转发给 AI 的请求包含作答消息与题目状态
        assertEquals(2, chat.requests.size)
        val feedbackRequest = chat.requests[1]
        assertEquals(answerMessage.content, feedbackRequest.messages.last().content)
        assertEquals("user", feedbackRequest.messages.last().role)
        assertTrue(feedbackRequest.systemPrompt.contains("已收到作答：q1"))
        assertTrue(feedbackRequest.systemPrompt.contains("等待学习者作答：无"))

        // 持久化
        val reloaded = reloadFromDisk()
        val restored = reloaded.sessions.value.single()
        assertEquals(true, restored.answers["q1"]!!.correct)
        assertEquals("B", restored.answers["q1"]!!.selected.single())
        assertEquals("先排除 A", restored.answers["q1"]!!.reasoning)
    }

    @Test
    fun `wrong choice is graded false locally and forwarded with the chosen option`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content(singleQuestion()), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("算术", "", false)!!
        advanceUntilIdle()
        val question = MessageParser.parse(currentSession(id).messages.last().content, ParseMode.COMPLETE).questions.single()

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("再想想，正确答案是 B。"), StreamEvent.Finished("stop")) }
        viewModel.submitAnswer(id, question, listOf("A"), "", "")
        advanceUntilIdle()

        val session = currentSession(id)
        val record = session.answers["q1"]!!
        assertEquals(false, record.correct)
        assertEquals(listOf("A"), record.selected)
        assertEquals("【作答】题号 q1\n我的思路：（未填写）\n我的答案：A", session.messages[2].content)
        assertEquals("再想想，正确答案是 B。", session.messages.last().content)
    }

    @Test
    fun `short answer awaits feedback and is marked received after AI reply`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content(shortQuestion), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        val question = MessageParser.parse(currentSession(id).messages.last().content, ParseMode.COMPLETE).questions.single()

        // 用闸门让“等待点评”状态可被观察，再放行 AI 回复。
        val gate = CompletableDeferred<Unit>()
        chat.streamHandler = { _, _ ->
            flow {
                gate.await()
                emit(StreamEvent.Content("你的思路不错，补充两点。"))
                emit(StreamEvent.Finished("stop"))
            }
        }
        viewModel.submitAnswer(id, question, emptyList(), " 我认为是这样 ", " 先定义 ")
        runCurrent()

        // 提交后：已记录答案，但还没有点评
        var session = currentSession(id)
        val record = session.answers["q1"]!!
        assertNull(record.correct)
        assertEquals("我认为是这样", record.text)
        assertFalse(SessionAnalysis.isShortFeedbackReceived(session, record))
        assertEquals(listOf("q1"), SessionAnalysis.awaitingFeedbackShortAnswers(session))
        assertEquals("【作答】题号 q1\n我的思路：先定义\n我的答案：我认为是这样", session.messages[2].content)
        assertTrue(chat.requests.last().systemPrompt.contains("学习者已提交简答题 q1"))

        gate.complete(Unit)
        advanceUntilIdle()
        session = currentSession(id)
        assertTrue(SessionAnalysis.isShortFeedbackReceived(session, session.answers["q1"]!!))
        assertTrue(SessionAnalysis.awaitingFeedbackShortAnswers(session).isEmpty())
        assertEquals("你的思路不错，补充两点。", session.messages.last().content)

        val restored = reloadFromDisk().sessions.value.single()
        assertTrue(SessionAnalysis.isShortFeedbackReceived(restored, restored.answers["q1"]!!))
    }

    @Test
    fun `short answer with blank text is rejected without recording`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content(shortQuestion), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        val question = MessageParser.parse(currentSession(id).messages.last().content, ParseMode.COMPLETE).questions.single()
        val requestsBefore = chat.requests.size

        viewModel.submitAnswer(id, question, emptyList(), "   ", "思路")
        advanceUntilIdle()

        val session = currentSession(id)
        assertTrue(session.answers.isEmpty())
        assertEquals(2, session.messages.size)
        assertEquals(requestsBefore, chat.requests.size)
    }

    // -----------------------------------------------------------------------
    // 删除 / 清空
    // -----------------------------------------------------------------------

    @Test
    fun `deleting the generating session cancels generation and removes only its notes`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession("other", "另一课", 1, listOf(NotePointInput("n1", "保留要点", "保留内容")))

        val content = "总结：\n\n```lh-notes\n{\"points\":[{\"id\":\"n1\",\"title\":\"要点甲\",\"content\":\"甲\"}]}\n```"
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content(content), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        assertEquals(1, repository.notes.value.count { it.sessionId == id })
        assertEquals(1, repository.notes.value.count { it.sessionId == "other" })

        chat.streamHandler = { _, _ ->
            flow {
                emit(StreamEvent.Content("生成中"))
                delay(5_000)
                emit(StreamEvent.Finished("stop"))
            }
        }
        viewModel.sendMessage(id, "继续")
        advanceTimeBy(100)
        runCurrent()
        assertTrue(viewModel.generation.value.isGenerating)

        viewModel.deleteSession(id)
        advanceUntilIdle()

        assertFalse(viewModel.generation.value.isGenerating)
        assertTrue(viewModel.sessions.value.none { it.id == id })
        assertTrue(repository.notes.value.none { it.sessionId == id })
        assertEquals(1, repository.notes.value.count { it.sessionId == "other" })

        val reloaded = reloadFromDisk()
        assertTrue(reloaded.sessions.value.none { it.id == id })
        assertTrue(reloaded.notes.value.none { it.sessionId == id })
        assertEquals(1, reloaded.notes.value.count { it.sessionId == "other" })
    }

    @Test
    fun `clearAllData wipes sessions notes settings and api key`() = runTest(dispatcher) {
        val events = collectEvents()
        advanceUntilIdle()
        val content = "总结：\n\n```lh-notes\n{\"points\":[{\"id\":\"n1\",\"title\":\"要点\",\"content\":\"内容\"}]}\n```"
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content(content), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        assertEquals(1, viewModel.sessions.value.size)
        assertEquals(1, viewModel.notes.value.size)

        viewModel.clearAllData()
        advanceUntilIdle()

        assertTrue(viewModel.sessions.value.isEmpty())
        assertTrue(viewModel.notes.value.isEmpty())
        assertEquals("", viewModel.settings.value.apiKey)
        assertEquals(ProviderPreset.DEEPSEEK, viewModel.settings.value.provider)
        assertEquals("", storage.settings.apiKey)
        assertTrue(events.contains("已清空本地数据"))
        val reloaded = reloadFromDisk()
        assertTrue(reloaded.sessions.value.isEmpty())
        assertTrue(reloaded.notes.value.isEmpty())

        // 清空后未配置：不能开始，也不会调用模型
        val requestsBefore = chat.requests.size
        assertNull(viewModel.startLearning("新目标", "", false))
        advanceUntilIdle()
        assertTrue(events.any { it.contains("请先到「设置」配置模型服务") })
        assertEquals(requestsBefore, chat.requests.size)
        assertTrue(viewModel.sessions.value.isEmpty())
    }

    @Test
    fun `deleting a note removes it from memory and disk`() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.saveNotesForSession("s1", "会话", 1, listOf(NotePointInput("n1", "甲", "内容")))
        viewModel.toggleNoteSelection("s1:n1")
        viewModel.deleteNote("s1:n1")
        advanceUntilIdle()
        assertTrue(viewModel.notes.value.isEmpty())
        assertTrue(viewModel.selectedNoteIds.value.isEmpty())
        assertTrue(reloadFromDisk().notes.value.isEmpty())
    }

    // -----------------------------------------------------------------------
    // 设置 / 测试连接 / 草稿
    // -----------------------------------------------------------------------

    @Test
    fun `saveSettings validates normalizes and persists`() = runTest(dispatcher) {
        val events = collectEvents()
        advanceUntilIdle()

        val ok = viewModel.saveSettings(
            ModelSettings(
                provider = ProviderPreset.OPENAI,
                baseUrl = " https://api.openai.com/v1/chat/completions/ ",
                model = " gpt-4o-mini ",
                apiKey = " Bearer sk-abc ",
            ),
        )
        advanceUntilIdle()
        assertTrue(ok)
        val saved = viewModel.settings.value
        assertEquals(ProviderPreset.OPENAI, saved.provider)
        assertEquals("https://api.openai.com/v1", saved.baseUrl)
        assertEquals("gpt-4o-mini", saved.model)
        assertEquals("sk-abc", saved.apiKey)
        assertEquals(saved, storage.settings)
        assertTrue(saved.isConfigured)

        // 校验失败：不保存、不覆盖
        assertFalse(
            viewModel.saveSettings(
                ModelSettings(provider = ProviderPreset.OPENAI, baseUrl = "not a url", model = "", apiKey = ""),
            ),
        )
        advanceUntilIdle()
        assertEquals("sk-abc", viewModel.settings.value.apiKey)
        assertEquals("gpt-4o-mini", viewModel.settings.value.model)
        assertTrue(events.isNotEmpty())

        // 自定义服务允许无 Key，并自动补 http 协议
        assertTrue(
            viewModel.saveSettings(
                ModelSettings(provider = ProviderPreset.CUSTOM, baseUrl = "localhost:11434/v1", model = "qwen", apiKey = ""),
            ),
        )
        advanceUntilIdle()
        assertEquals("http://localhost:11434/v1", viewModel.settings.value.baseUrl)
        assertEquals("", viewModel.settings.value.apiKey)
        assertTrue(viewModel.settings.value.isConfigured)
    }

    @Test
    fun `testConnection uses draft values without saving and reports result`() = runTest(dispatcher) {
        advanceUntilIdle()
        val original = storage.settings
        chat.testHandler = {
            ConnectionTestResult(success = true, httpStatus = 200, modelCount = 2, modelNames = listOf("m1", "m2"), message = "连接成功")
        }

        viewModel.testConnection("  http://localhost:11434/v1/  ", "sk-draft-key")
        assertEquals(ConnectionTestState.Loading, viewModel.connectionTest.value)
        advanceUntilIdle()

        val success = viewModel.connectionTest.value
        assertTrue(success is ConnectionTestState.Success)
        assertEquals(2, (success as ConnectionTestState.Success).result.modelCount)
        assertEquals(listOf("m1", "m2"), success.result.modelNames)
        assertEquals("http://localhost:11434/v1/", chat.testBaseUrl)
        assertEquals("sk-draft-key", chat.testApiKey)
        assertEquals("测试连接不保存设置", original, storage.settings)
        assertEquals(original, viewModel.settings.value)

        chat.testHandler = {
            ConnectionTestResult(success = false, httpStatus = 429, message = "请求过于频繁或额度不足（HTTP 429）")
        }
        viewModel.testConnection("https://api.example.com/v1", "sk")
        advanceUntilIdle()
        val failure = viewModel.connectionTest.value
        assertTrue(failure is ConnectionTestState.Failure)
        assertEquals(429, (failure as ConnectionTestState.Failure).httpStatus)
        assertTrue(failure.message.contains("HTTP 429"))

        // 非法 Base URL 本地短路，不发请求
        val callsBefore = chat.testCalls
        viewModel.testConnection("ftp://bad", "sk")
        advanceUntilIdle()
        assertTrue(viewModel.connectionTest.value is ConnectionTestState.Failure)
        assertEquals(callsBefore, chat.testCalls)

        viewModel.clearConnectionTest()
        assertEquals(ConnectionTestState.Idle, viewModel.connectionTest.value)
    }

    @Test
    fun `draft is auto-saved after debounce and cleared when sending`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("你好。"), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()

        viewModel.updateDraft(id, "未发送的草稿")
        assertEquals("未发送的草稿", currentSession(id).draft)
        // 500ms 防抖期间尚未落盘
        var reloaded = reloadFromDisk()
        assertEquals("", reloaded.sessions.value.single().draft)

        advanceTimeBy(600)
        runCurrent()
        reloaded = reloadFromDisk()
        assertEquals("未发送的草稿", reloaded.sessions.value.single().draft)

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("收到。"), StreamEvent.Finished("stop")) }
        viewModel.sendMessage(id, "发送草稿内容")
        advanceUntilIdle()
        assertEquals("", currentSession(id).draft)
        assertEquals("收到。", currentSession(id).messages.last().content)
    }

    @Test
    fun `saving settings clears stale connection test result`() = runTest(dispatcher) {
        advanceUntilIdle()
        chat.testHandler = { ConnectionTestResult(success = false, message = "失败") }
        viewModel.testConnection("https://api.example.com/v1", "sk")
        advanceUntilIdle()
        assertTrue(viewModel.connectionTest.value is ConnectionTestState.Failure)
        assertTrue(viewModel.saveSettings(ModelSettings(apiKey = "sk-saved")))
        advanceUntilIdle()
        assertEquals(ConnectionTestState.Idle, viewModel.connectionTest.value)
    }
}

// ---------------------------------------------------------------------------
// 测试替身
// ---------------------------------------------------------------------------

private class InMemorySettingsStorage(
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

private class FakeChatService : ChatService {
    val requests = mutableListOf<com.mychen.learnharness.domain.prompt.PromptRequest>()
    val settingsUsed = mutableListOf<ModelSettings>()
    var streamHandler: (ModelSettings, com.mychen.learnharness.domain.prompt.PromptRequest) -> Flow<StreamEvent> =
        { _, _ -> flowOf(StreamEvent.Finished("stop")) }
    var testHandler: suspend () -> ConnectionTestResult =
        { ConnectionTestResult(success = true, httpStatus = 200, modelCount = 1, modelNames = listOf("m"), message = "连接成功") }
    var testBaseUrl: String? = null
    var testApiKey: String? = null
    var testCalls = 0

    override fun streamChat(
        settings: ModelSettings,
        request: com.mychen.learnharness.domain.prompt.PromptRequest,
    ): Flow<StreamEvent> {
        settingsUsed += settings
        requests += request
        return streamHandler(settings, request)
    }

    override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult {
        testCalls++
        testBaseUrl = baseUrl
        testApiKey = apiKey
        return testHandler()
    }
}
