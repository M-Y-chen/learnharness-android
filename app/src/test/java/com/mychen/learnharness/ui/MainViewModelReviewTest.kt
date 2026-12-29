package com.mychen.learnharness.ui

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.domain.FreeTier
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.ConnectionTestResult
import com.mychen.learnharness.network.StreamEvent
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.Fsrs
import com.mychen.learnharness.review.Override
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.ReviewDigest
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewNotifier
import com.mychen.learnharness.review.ReviewPrefs
import com.mychen.learnharness.review.ReviewReminderScheduling
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewSources
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.review.ReviewTime
import com.mychen.learnharness.review.StudyOverrides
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * MainViewModel × 复习：reconcile、startLearning/startPractice 出题配置、startReview、自评、snooze/明天、
 * 手动增删/暂停/override/settings、提醒重排、导出 ICS、清空数据、远程应用后刷新。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelReviewTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: LearnRepository
    private lateinit var reviewStore: ReviewStore
    private lateinit var storage: ReviewSettingsStorage
    private lateinit var chat: ReviewFakeChatService
    private lateinit var viewModel: MainViewModel
    private val reminder = FakeReminderScheduling()
    private val notifier = FakeReviewNotifier()
    private var now = ReviewTime.atLocalTime("2027-01-01", 10, 0)
    private var idCounter = 0

    private val today: String get() = Fsrs.studyDay(now)
    private val tomorrow: String get() = Fsrs.addDays(today, 1)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = LearnRepository(File(tempFolder.root, "data"), clock = { now })
        reviewStore = ReviewStore(File(tempFolder.root, "review"), clock = { now })
        storage = ReviewSettingsStorage(ModelSettings(apiKey = "sk-test"))
        chat = ReviewFakeChatService()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel(): MainViewModel {
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            reviewStore = reviewStore,
            reminderScheduling = reminder,
            reviewNotifier = notifier,
        )
        return viewModel
    }

    private fun TestScope.collectEvents(): MutableList<String> {
        val events = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events += it }
        }
        return events
    }

    private fun saveNotes(count: Int): List<String> {
        val titles = listOf("要点一", "要点二", "要点三", "要点四")
        val inputs = (1..count).map { i ->
            NotePointInput("n$i", titles[i - 1], "内容${titles[i - 1].removePrefix("要点")}")
        }
        return repository.saveNotesForSession("old", "旧课", 1, inputs).map { it.id }
    }

    private fun itemId(noteId: String): String = ReviewSources.itemIdFor(noteId)

    private fun singleQuestion(id: String = "q1", answer: String = "B") = """
        ```lh-question
        {"id":"$id","kind":"single","prompt":"1+1=?","options":[{"id":"A","text":"1"},{"id":"B","text":"2"}],"answer":["$answer"],"explanation":"因为 1+1=2"}
        ```
    """.trimIndent()

    private fun currentSession(id: String) = viewModel.sessions.value.first { it.id == id }

    /** 让 startReview 的首轮生成返回一道单选 q1；随后作答时返回点评。 */
    private fun answerFirstQuestionWith(correct: Boolean) {
        val sid = viewModel.sessions.value.first().id
        val question = MessageParser.parse(currentSession(sid).messages.last { it.role == com.mychen.learnharness.data.model.MessageRole.ASSISTANT }.content, ParseMode.COMPLETE).questions.first()
        val selected = if (correct) question.answer else question.options.map { it.id }.filter { it !in question.answer }
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("点评完成。"), StreamEvent.Finished("stop")) }
        viewModel.submitAnswer(sid, question, selected, "", "")
    }

    // -----------------------------------------------------------------------
    // 初始化 / reconcile
    // -----------------------------------------------------------------------

    @Test
    fun `init reconciles existing notes into review items and exposes state with sources`() = runTest(dispatcher) {
        saveNotes(2)
        newViewModel()
        advanceUntilIdle()

        val state = viewModel.review.value
        assertTrue(state.loaded)
        assertEquals(today, state.today)
        assertEquals(2, state.items.size)
        assertEquals(2, state.sources.size)
        assertTrue(state.sources.all { it.enrolled })
        assertEquals(ReviewSettings(), state.settings)
        assertEquals(0L, state.savedAt)
        // stock：2 张 → 明天 1 张、后天 1 张（targetDays=7, perDayCap=1）
        assertEquals(setOf(tomorrow, Fsrs.addDays(today, 2)), state.items.map { it.dueDay }.toSet())
        assertEquals(0, state.dueCount)
        assertEquals(0, state.overdueCount)
        assertEquals(ReviewTime.atLocalTime(today, 20, 0), state.nextReminderAt)
        assertTrue(reminder.calls >= 1)
        assertTrue(reviewStore.currentState().reconcileInitialized)
        assertEquals("android:note:old:n1", state.items.first().id)
    }

    @Test
    fun `notes changes auto enroll new sources delete removed ones and persist mapping`() = runTest(dispatcher) {
        newViewModel()
        val events = collectEvents()
        advanceUntilIdle()
        assertTrue(viewModel.review.value.items.isEmpty())

        // 新增 note（学习生成/仓库写入）→ 自动收录（明天）
        saveNotes(1)
        advanceUntilIdle()
        assertEquals(1, viewModel.review.value.items.size)
        val id = itemId("old:n1")
        assertEquals(tomorrow, viewModel.review.value.findItem(id)!!.dueDay)
        assertTrue(events.isEmpty())

        // 更新 note 标题/内容 → reconcile 更新条目（保留 FSRS）
        val before = viewModel.review.value.findItem(id)!!
        repository.saveNotesForSession("old", "旧课", 1, listOf(NotePointInput("n1", "新标题", "新内容")))
        advanceUntilIdle()
        val updated = viewModel.review.value.findItem(id)!!
        assertEquals("新标题", updated.title)
        assertEquals("新内容", updated.content)
        assertEquals(before.fsrs, updated.fsrs)
        // 来源更新：updatedAt 单调递增（同毫秒下 max(now, old+1)）
        assertEquals(ReviewTime.iso(now + 1), updated.updatedAt)
        assertTrue(updated.updatedAtMs > before.updatedAtMs)

        // 删除 note → 条目移除 + suppressed
        repository.deleteNote("old:n1")
        advanceUntilIdle()
        assertNull(viewModel.review.value.findItem(id))
        assertTrue(id in reviewStore.currentState().suppressedIds)
        assertTrue(viewModel.review.value.sources.isEmpty())
    }

    @Test
    fun `remote applied review data refreshes ui and reschedules reminders`() = runTest(dispatcher) {
        newViewModel()
        advanceUntilIdle()
        val before = reminder.calls
        val remote = ReviewItem(
            id = "desktop:graph:n_x",
            origin = ReviewLimits.ORIGIN_DESKTOP,
            sourceId = "n_x",
            title = "远端知识点",
            content = "远端内容",
            createdAt = ReviewTime.iso(now),
            updatedAt = ReviewTime.iso(now),
            fsrs = Fsrs.createCard(today, now),
        )
        assertTrue(reviewStore.applyRemoteItem(remote))
        advanceUntilIdle()
        val state = viewModel.review.value
        assertEquals(listOf(remote), state.items)
        assertEquals(1, state.dueCount)
        assertEquals("远端知识点", state.findItem("desktop:graph:n_x")!!.title)
        assertTrue("state 变化后应重排提醒", reminder.calls > before)
    }

    // -----------------------------------------------------------------------
    // startLearning / startPractice 出题配置
    // -----------------------------------------------------------------------

    @Test
    fun `startLearning freezes study config from global and session overrides and injects prompt`() = runTest(dispatcher) {
        newViewModel()
        advanceUntilIdle()
        assertTrue(
            viewModel.updateReviewSettings(
                ReviewSettings(
                    quiz = QuizPrefs(difficulty = Difficulty.STANDARD, probeCount = 4, checkCount = 2, perPointCount = 3, practiceCount = 6),
                ),
            ),
        )
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("好的，开始。"), StreamEvent.Finished("stop")) }

        // 本次覆盖：难度 basic、摸底 5、检查 3
        val id = viewModel.startLearning(
            "理解贝叶斯",
            "学过概率论",
            false,
            StudyOverrides(difficulty = Difficulty.BASIC, probeCount = 5, checkCount = 3),
        )!!
        advanceUntilIdle()
        val session = currentSession(id)
        val study = session.study!!
        assertEquals(ReviewLimits.KIND_LEARN, study.kind)
        assertEquals(Difficulty.BASIC, study.difficulty)
        assertEquals(5, study.probeCount)
        assertEquals(3, study.checkCount)
        assertNull(session.reviewItemId)
        assertEquals("id-1", id)
        val firstMessage = session.messages.first().content
        assertTrue(firstMessage.contains("【学习目标】理解贝叶斯"))
        assertTrue(firstMessage.contains("先用 5 道摸底题了解我的基础"))
        assertTrue(firstMessage.contains("每步讲解后用 3 道检查题"))
        val prompt = chat.requests.single().systemPrompt
        assertTrue(prompt.contains("## 本次出题配置（App 生成；优先级高于其它默认题量/难度规则）"))
        assertTrue(prompt.contains("- 难度：基础。基础：直接回忆与单步理解"))
        assertTrue(prompt.contains("- 摸底题量：5 题；完成 5 道有诊断价值的摸底题后再结束摸底。"))
        assertTrue(prompt.contains("- 每次讲解后的检查题量：3 题；每步讲解完成后围绕该步进行 3 道检查题"))
        assertTrue(prompt.contains("- 摸底进度：已出 0 题 / 目标 5 题。"))
        assertTrue(prompt.contains("完成 5 道有诊断价值的摸底题后再结束摸底。"))
        assertTrue(prompt.contains("当前学习计划：暂无。若尚未摸底，请先摸底 5 道有诊断价值的摸底题"))
        // 配置块在系统提示末尾（优先级最高）
        assertTrue(prompt.trimEnd().endsWith("除此之外仍遵守现有教学、出题、反馈与安全规则。"))

        // 无本次覆盖 → 全局默认（4 / 2 / standard），旧调用兼容
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("开始学习。"), StreamEvent.Finished("stop")) }
        val defaultId = viewModel.startLearning("新目标", "", false)!!
        advanceUntilIdle()
        val defaultStudy = currentSession(defaultId).study!!
        assertEquals(Difficulty.STANDARD, defaultStudy.difficulty)
        assertEquals(4, defaultStudy.probeCount)
        assertEquals(2, defaultStudy.checkCount)
        assertTrue(currentSession(defaultId).messages.first().content.contains("先用 4 道摸底题"))
        assertTrue(chat.requests.last().systemPrompt.contains("- 难度：标准。标准：理解与应用"))

        // 非法本次覆盖 → 回退全局
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("开始学习。"), StreamEvent.Finished("stop")) }
        val invalidId = viewModel.startLearning("新目标二", "", false, StudyOverrides(probeCount = 99, checkCount = 0))!!
        advanceUntilIdle()
        assertEquals(4, currentSession(invalidId).study!!.probeCount)
        assertEquals(2, currentSession(invalidId).study!!.checkCount)
    }

    @Test
    fun `startPractice resolves per point overrides and session overrides into study config and prompt`() = runTest(dispatcher) {
        saveNotes(2)
        newViewModel()
        advanceUntilIdle()
        assertTrue(
            viewModel.updateReviewSettings(
                ReviewSettings(
                    quiz = QuizPrefs(difficulty = Difficulty.STANDARD, perPointCount = 3, practiceCount = 6),
                    overrides = mapOf(itemId("old:n1") to Override(questionCount = 5, difficulty = Difficulty.CHALLENGE)),
                ),
            ),
        )
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("先来一题。"), StreamEvent.Finished("stop")) }

        val id = viewModel.startPractice("专项练习", listOf("old:n1", "old:n2"))!!
        advanceUntilIdle()
        val session = currentSession(id)
        val study = session.study!!
        assertEquals(ReviewLimits.KIND_PRACTICE, study.kind)
        assertEquals(Difficulty.STANDARD, study.difficulty)
        assertEquals(2, study.points.size)
        assertEquals("android:note:old:n1", study.points[0].id)
        assertEquals("要点一", study.points[0].title)
        assertEquals(5, study.points[0].count)
        assertEquals(Difficulty.CHALLENGE, study.points[0].difficulty)
        assertEquals(3, study.points[1].count)
        assertEquals(Difficulty.STANDARD, study.points[1].difficulty)
        assertEquals(8, study.practiceCount)
        assertEquals(8, com.mychen.learnharness.review.ReviewStudy.targetCount(study))
        assertTrue(session.messages.first().content.contains("本次共 8 题，难度：标准；"))
        val prompt = chat.requests.single().systemPrompt
        assertTrue(prompt.contains("- 练习/复习目标：共 8 题；要点一 需要 5 题、难度 挑战；要点二 需要 3 题、难度 标准。"))
        assertTrue(prompt.contains("- 练习进度：已出 0 题 / 目标 8 题。"))
        assertFalse(prompt.contains("- 本次为复习会话：只围绕上述复习知识点出题与点评"))

        // 本次统一覆盖：每点 2 题、难度基础 → 目标 4 题
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("开始。"), StreamEvent.Finished("stop")) }
        val overridden = viewModel.startPractice(
            "专项练习",
            listOf("old:n1", "old:n2"),
            StudyOverrides(perPointCount = 2, difficulty = Difficulty.BASIC),
        )!!
        advanceUntilIdle()
        val os = currentSession(overridden).study!!
        assertEquals(2, os.points[0].count)
        assertEquals(2, os.points[1].count)
        assertEquals(Difficulty.BASIC, os.points[0].difficulty)
        assertEquals(4, os.practiceCount)
        assertTrue(currentSession(overridden).messages.first().content.contains("本次共 4 题，难度：基础；"))
        assertTrue(chat.requests.last().systemPrompt.contains("- 练习/复习目标：共 4 题；"))

        // 自由练习（未选知识点）：total = 本次 practiceCount ?? 全局 practiceCount
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("开始。"), StreamEvent.Finished("stop")) }
        val free = viewModel.startPractice("自由练习", emptyList())!!
        advanceUntilIdle()
        val fs = currentSession(free).study!!
        assertTrue(fs.points.isEmpty())
        assertEquals(6, fs.practiceCount)
        assertTrue(currentSession(free).messages.first().content.contains("本次共 6 题，难度：标准；"))
        val freePrompt = chat.requests.last().systemPrompt
        assertTrue(freePrompt.contains("- 练习/复习目标：共 6 题；未限定具体知识点"))
        assertTrue(freePrompt.contains("- 练习进度：已出 0 题 / 目标 6 题。"))

        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("开始。"), StreamEvent.Finished("stop")) }
        val freeOverride = viewModel.startPractice("自由练习", emptyList(), StudyOverrides(practiceCount = 9, difficulty = Difficulty.CHALLENGE))!!
        advanceUntilIdle()
        val fos = currentSession(freeOverride).study!!
        assertEquals(9, fos.practiceCount)
        assertEquals(Difficulty.CHALLENGE, fos.difficulty)
    }

    // -----------------------------------------------------------------------
    // startReview / 评分
    // -----------------------------------------------------------------------

    @Test
    fun `startReview creates review practice session with snapshot message study config and mapping`() = runTest(dispatcher) {
        saveNotes(1)
        newViewModel()
        advanceUntilIdle()
        assertTrue(
            viewModel.updateReviewSettings(
                ReviewSettings(
                    quiz = QuizPrefs(difficulty = Difficulty.STANDARD, perPointCount = 3),
                    overrides = mapOf(itemId("old:n1") to Override(questionCount = 4, difficulty = Difficulty.CHALLENGE)),
                ),
            ),
        )
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("复习第一题：\n\n" + singleQuestion()), StreamEvent.Finished("stop")) }
        val itemId = itemId("old:n1")

        // 本次只覆盖题量 → 难度取单点 override（challenge）
        val sid = viewModel.startReview(itemId, StudyOverrides(perPointCount = 2))!!
        advanceUntilIdle()
        val session = currentSession(sid)
        assertEquals(SessionMode.PRACTICE, session.mode)
        assertEquals(itemId, session.reviewItemId)
        assertEquals("复习：要点一", session.title)
        assertEquals("要点一", session.goal)
        assertEquals(listOf("old:n1"), session.referenceNoteIds)
        val study = session.study!!
        assertEquals(ReviewLimits.KIND_REVIEW, study.kind)
        assertEquals(Difficulty.CHALLENGE, study.difficulty)
        assertEquals(2, study.practiceCount)
        assertEquals(2, study.review!!.targetCount)
        assertEquals(itemId, study.review!!.itemId)
        assertEquals(1, study.points.size)
        assertEquals(2, study.points.single().count)
        val firstMessage = session.messages.first().content
        assertTrue(firstMessage.contains("【复习知识点】要点一"))
        assertTrue(firstMessage.contains("【知识点内容】\n内容一"))
        assertTrue(firstMessage.contains("【本次复习要求】共 2 题，难度：挑战。"))
        assertTrue(firstMessage.contains("只围绕该复习知识点出题"))
        assertTrue(firstMessage.contains("不要输出 lh-plan"))

        // 首轮 AI 生成已触发；prompt 含复习配置与进度
        val prompt = chat.requests.single().systemPrompt
        assertTrue(prompt.contains("本次出题配置"))
        assertTrue(prompt.contains("- 难度：挑战。"))
        assertTrue(prompt.contains("- 练习/复习目标：共 2 题；要点一 需要 2 题、难度 挑战。"))
        assertTrue(prompt.contains("- 本次为复习会话：只围绕上述复习知识点出题与点评"))
        assertTrue(prompt.contains("- 复习进度：已出 0 题 / 目标 2 题。"))
        assertFalse(prompt.contains("本次为复习会话") && prompt.contains("当前学习计划（App 已保存的快照）"))

        // 本地会话映射
        val mapping = reviewStore.currentState().sessions[sid]!!
        assertEquals(itemId, mapping.itemId)
        assertEquals(2, mapping.targetCount)
        assertEquals(Difficulty.CHALLENGE, mapping.difficulty)
        assertNull(mapping.completedAt)
        // 条目本身未因开始会话而改动（无历史、评分前 dueDay 不变）
        val itemBefore = viewModel.review.value.findItem(itemId)!!
        assertTrue(itemBefore.history.isEmpty())
        assertEquals(itemId, itemBefore.id)
        assertEquals(tomorrow, itemBefore.dueDay)

        // 未找到条目 → null
        val events = collectEvents()
        assertNull(viewModel.startReview("desktop:graph:missing"))
        assertTrue(events.any { it.contains("未找到该复习条目") })
    }

    @Test
    fun `startReview is rejected while generating`() = runTest(dispatcher) {
        saveNotes(1)
        newViewModel()
        advanceUntilIdle()
        val events = collectEvents()
        // 让首轮生成挂起
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        chat.streamHandler = { _, _ ->
            kotlinx.coroutines.flow.flow {
                gate.await()
                emit(StreamEvent.Content("完成"))
                emit(StreamEvent.Finished("stop"))
            }
        }
        val first = viewModel.startReview(itemId("old:n1"))!!
        runCurrent()
        assertNull(viewModel.startReview(itemId("old:n1")))
        assertTrue(events.any { it.contains("正在生成回复") })
        gate.complete(Unit)
        advanceUntilIdle()
        assertNotNull(currentSession(first))
    }

    @Test
    fun `rateReviewSession uses session answers updates fsrs history and rejects duplicates and unanswered`() = runTest(dispatcher) {
        saveNotes(1)
        newViewModel()
        advanceUntilIdle()
        val events = collectEvents()
        val itemId = itemId("old:n1")
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("复习第一题：\n\n" + singleQuestion()), StreamEvent.Finished("stop")) }
        val sid = viewModel.startReview(itemId)!!
        advanceUntilIdle()

        // 尚未答题：不允许完成
        val infoBefore = viewModel.reviewSessionInfo(sid)!!
        assertEquals(0, infoBefore.answeredCount)
        assertNull(infoBefore.suggestedRating)
        assertFalse(infoBefore.completed)
        assertNull(infoBefore.nextDueDay)
        assertNull(viewModel.rateReviewSession(sid, 3))
        assertTrue(events.any { it.contains("请先完成至少一题再自评") })

        // 答题（正确）→ 建议记得（3）
        answerFirstQuestionWith(correct = true)
        advanceUntilIdle()
        val infoAfter = viewModel.reviewSessionInfo(sid)!!
        assertEquals(1, infoAfter.answeredCount)
        assertEquals(1, infoAfter.correctCount)
        assertEquals(0, infoAfter.unknownCount)
        assertEquals(3, infoAfter.suggestedRating)
        assertEquals(Difficulty.ADAPTIVE, infoAfter.difficulty)
        assertEquals(2, infoAfter.targetCount)

        // 预览：4 档日期
        val preview = viewModel.reviewPreview(itemId)
        assertEquals(setOf(1, 2, 3, 4), preview.keys)
        val beforeItem = reviewStore.currentState().items[itemId]!!
        val dueBefore = beforeItem.dueDay

        now += 60_000
        val outcome = viewModel.rateReviewSession(sid, 3)
        assertNotNull(outcome)
        val updated = outcome!!.item
        assertEquals(1, updated.history.size)
        val entry = updated.history.single()
        assertEquals(3, entry.rating)
        assertEquals(1, entry.questionCount)
        assertEquals(1, entry.correctCount)
        assertEquals(sid, entry.sessionId)
        assertEquals(dueBefore, entry.dueBefore)
        assertEquals(updated.dueDay, entry.dueAfter)
        assertEquals(updated.dueDay, outcome.nextDueDay)
        assertEquals(entry.dueAfter, updated.fsrs.dueDay)
        assertEquals(Fsrs.localMidnight(updated.dueDay), updated.fsrs.due)
        assertEquals(ReviewTime.iso(now), updated.updatedAt)
        assertNull(updated.snoozeUntil)
        assertEquals(setOf(1, 2, 3, 4), outcome.preview.keys)
        // UI 状态立即刷新 + 重排提醒
        assertEquals(updated, viewModel.review.value.findItem(itemId))
        assertTrue(reminder.calls > 0)
        assertNotNull(reviewStore.currentState().sessions[sid]!!.completedAt)

        // 会话条显示完成 + 下次日期
        val infoDone = viewModel.reviewSessionInfo(sid)!!
        assertTrue(infoDone.completed)
        assertEquals(updated.dueDay, infoDone.nextDueDay)
        assertEquals(1, infoDone.answeredCount)

        // 重复评分被拒绝（直接 rateReview 与别名重载都拒绝），FSRS/历史不再变化
        assertNull(viewModel.rateReviewSession(sid, 1))
        assertNull(viewModel.rateReview(sid, 1, 1, 1))
        assertFalse(viewModel.rateReview(sid, itemId, 1))
        assertTrue(events.count { it.contains("已评分") } >= 1)
        assertEquals(1, reviewStore.currentState().items[itemId]!!.history.size)

        // 未答题的新会话不能评分
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("复习第一题：\n\n" + singleQuestion("q2")), StreamEvent.Finished("stop")) }
        val secondSid = viewModel.startReview(itemId)!!
        advanceUntilIdle()
        assertNull(viewModel.rateReviewSession(secondSid, 4))

        // 直接 rateReview 的计数会被实际作答数/可判定正确数约束
        val question = MessageParser.parse(currentSession(secondSid).messages.last { it.role == com.mychen.learnharness.data.model.MessageRole.ASSISTANT }.content, ParseMode.COMPLETE).questions.single()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("点评。"), StreamEvent.Finished("stop")) }
        viewModel.submitAnswer(secondSid, question, listOf("A"), "", "") // 错误
        advanceUntilIdle()
        val secondOutcome = viewModel.rateReview(secondSid, 1, 99, 99)
        assertNotNull(secondOutcome)
        val secondEntry = secondOutcome!!.item.history.last()
        assertEquals(secondSid, secondEntry.sessionId)
        assertEquals("questionCount 不得超过实际作答数", 1, secondEntry.questionCount)
        assertEquals("correctCount 不得超过可判定正确数", 0, secondEntry.correctCount)
        // 同一条目已有一条历史（第一次复习会话），本次追加为第二条
        assertEquals(2, secondOutcome.item.history.size)
        assertEquals(1, secondEntry.rating)
    }

    // -----------------------------------------------------------------------
    // 手动操作 / 设置 / override / snooze / 明天
    // -----------------------------------------------------------------------

    @Test
    fun `manual enroll remove suspend snooze and remind tomorrow update state and reschedule`() = runTest(dispatcher) {
        saveNotes(1)
        newViewModel()
        val events = collectEvents()
        advanceUntilIdle()
        val id = itemId("old:n1")
        assertEquals(1, viewModel.review.value.items.size)

        // 自动收录关闭：新 note 不入队；手动加入可用（忽略 suppressed）
        assertTrue(viewModel.updateReviewSettings(ReviewSettings(review = ReviewPrefs(autoEnroll = false))))
        advanceUntilIdle()
        val callsBefore = reminder.calls
        repository.saveNotesForSession("old2", "第二课", 2, listOf(NotePointInput("n2", "要点二", "内容二")))
        advanceUntilIdle()
        val id2 = itemId("old2:n2")
        assertNull(viewModel.review.value.findItem(id2))
        assertFalse(viewModel.review.value.sources.first { it.id == "old2:n2" }.enrolled)

        assertTrue(viewModel.addReviewItem("old2:n2"))
        advanceUntilIdle()
        assertEquals(tomorrow, viewModel.review.value.findItem(id2)!!.dueDay)
        assertTrue(viewModel.review.value.sources.first { it.id == "old2:n2" }.enrolled)
        assertTrue("本机数据变更后应重排提醒", reminder.calls > callsBefore)
        // 重复加入（完整 itemId）→ 无操作但成功
        val before = viewModel.review.value.findItem(id2)!!
        assertTrue(viewModel.addReviewItem(id2))
        assertEquals(before, viewModel.review.value.findItem(id2))
        assertFalse(viewModel.addReviewItem("missing"))
        assertTrue(events.any { it.contains("未找到该知识要点") })

        // 暂停/恢复
        assertTrue(viewModel.setReviewSuspended(id, true))
        assertTrue(viewModel.review.value.findItem(id)!!.suspended)
        assertFalse(viewModel.review.value.todayItems().any { it.id == id })
        assertTrue(viewModel.setReviewSuspended(id, false))
        assertFalse(viewModel.review.value.findItem(id)!!.suspended)
        assertFalse(viewModel.setReviewSuspended("missing", true))

        // 稍后提醒
        assertTrue(viewModel.snoozeReviewItem(id, 10))
        assertEquals(ReviewTime.iso(now + 10 * 60_000), viewModel.review.value.findItem(id)!!.snoozeUntil)
        assertTrue(viewModel.review.value.findItem(id)!!.isSnoozed(now))
        assertFalse(viewModel.snoozeReviewItem(id, 0))
        assertFalse(viewModel.snoozeReviewItem("missing", 10))
        assertTrue(viewModel.snoozeReviewItem(id, 60))
        assertEquals(ReviewTime.iso(now + 60 * 60_000), viewModel.review.value.findItem(id)!!.snoozeUntil)

        // 明天再提醒：仅对已到期条目生效；清 snooze、dueDay=明天、保留 FSRS 记忆参数
        assertFalse(viewModel.remindReviewTomorrow(id)) // 明天才到期
        val dueToday = reviewStore.currentState().items[id]!!.copy(
            fsrs = reviewStore.currentState().items[id]!!.fsrs.copy(
                due = Fsrs.localMidnight(today),
                dueDay = today,
                reps = 2,
                state = 2,
                stability = 3.5,
                difficulty = 5.5,
            ),
            snoozeUntil = ReviewTime.iso(now + 60 * 60_000),
            updatedAt = ReviewTime.iso(now + 1),
        )
        assertTrue(reviewStore.applyRemoteItem(dueToday))
        advanceUntilIdle()
        assertTrue(viewModel.review.value.findItem(id)!!.isOverdue(today).not())
        assertTrue(viewModel.review.value.findItem(id)!!.isSnoozed(now))
        assertEquals(1, viewModel.review.value.dueCount)
        assertTrue(viewModel.remindReviewTomorrow(id))
        val moved = viewModel.review.value.findItem(id)!!
        assertEquals(tomorrow, moved.dueDay)
        assertEquals(Fsrs.localMidnight(tomorrow), moved.fsrs.due)
        assertEquals(tomorrow, moved.fsrs.dueDay)
        assertNull(moved.snoozeUntil)
        assertEquals(3.5, moved.fsrs.stability, 0.0)
        assertEquals(5.5, moved.fsrs.difficulty, 0.0)
        assertEquals(2, moved.fsrs.reps)
        assertFalse(viewModel.remindReviewTomorrow(id))

        // 移除：suppressed；来源仍在但不自动入队；手动重新加入清 suppressed 并新建
        assertTrue(viewModel.removeReviewItem(id))
        assertNull(viewModel.review.value.findItem(id))
        assertTrue(id in reviewStore.currentState().suppressedIds)
        assertFalse(viewModel.review.value.sources.first { it.id == "old:n1" }.enrolled)
        assertTrue(viewModel.review.value.sources.first { it.id == "old:n1" }.suppressed)
        assertFalse(viewModel.removeReviewItem("missing"))

        // 保存 override：写入 settings.overrides 与 savedAt=now
        now += 5_000
        assertTrue(viewModel.setReviewOverride(id, Override(questionCount = 4, difficulty = Difficulty.CHALLENGE)))
        assertEquals(Override(4, Difficulty.CHALLENGE), viewModel.review.value.settings.overrides[id])
        assertEquals(now, viewModel.review.value.savedAt)
        assertEquals(now, reviewStore.currentState().settingsSavedAt)
        assertTrue(viewModel.setReviewOverride(id, null))
        assertNull(viewModel.review.value.settings.overrides[id])
        assertFalse(viewModel.setReviewOverride("bad:key", Override(questionCount = 2)))

        // 设置保存：非法值回退默认 + savedAt=now + 重排
        now += 5_000
        val callsBeforeSettings = reminder.calls
        assertTrue(
            viewModel.updateReviewSettings(
                ReviewSettings(
                    quiz = QuizPrefs(probeCount = 99, practiceCount = 200),
                    review = ReviewPrefs(reminderTime = "99:99", dailyNewLimit = 0),
                ),
            ),
        )
        advanceUntilIdle()
        val saved = viewModel.review.value.settings
        assertEquals(3, saved.quiz.probeCount)
        assertEquals(5, saved.quiz.practiceCount)
        assertEquals("20:00", saved.review.reminderTime)
        assertEquals(20, saved.review.dailyNewLimit)
        assertEquals(now, viewModel.review.value.savedAt)
        assertTrue(reminder.calls > callsBeforeSettings)

        // 通知测试 & 导出 ICS & openReview 事件
        assertTrue(viewModel.sendTestReviewNotification())
        assertEquals(1, notifier.tests)
        notifier.enabled = false
        assertFalse(viewModel.sendTestReviewNotification())
        notifier.enabled = true

        val ics = viewModel.buildReviewIcs()
        assertNotNull(ics)
        assertTrue(ics!!.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("BEGIN:VEVENT"))
        assertTrue(ics.contains("SUMMARY:复习：要点二"))

        assertFalse(viewModel.openReview.value)
        viewModel.requestOpenReview()
        assertTrue(viewModel.openReview.value)
        viewModel.consumeOpenReview()
        assertFalse(viewModel.openReview.value)
    }

    @Test
    fun `buildReviewIcs returns null when there is nothing to export`() = runTest(dispatcher) {
        newViewModel()
        advanceUntilIdle()
        assertNull(viewModel.buildReviewIcs())
    }

    @Test
    fun `clearAllData clears review state settings and alarms`() = runTest(dispatcher) {
        saveNotes(2)
        newViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.updateReviewSettings(ReviewSettings(review = ReviewPrefs(reminderTime = "08:30"))))
        advanceUntilIdle()
        assertTrue(viewModel.review.value.items.isNotEmpty())
        assertEquals(2, viewModel.review.value.items.size)
        val callsBefore = reminder.calls

        viewModel.clearAllData()
        advanceUntilIdle()

        assertTrue(viewModel.review.value.items.isEmpty())
        assertTrue(viewModel.review.value.sources.isEmpty())
        assertEquals(ReviewSettings(), viewModel.review.value.settings)
        assertEquals(0L, viewModel.review.value.savedAt)
        assertTrue(reviewStore.currentState().items.isEmpty())
        assertTrue(reviewStore.currentState().suppressedIds.isEmpty())
        assertEquals(0L, reviewStore.currentState().settingsSavedAt)
        // 清空后空状态视为初始化完成：之后新学到的知识点按 new（次日）入队，而不是 stock 分摊
        assertTrue(reviewStore.currentState().reconcileInitialized)
        assertFalse("清空后不应因空 reconcile 重新生成 state 文件", File(tempFolder.root, "review/state.json").isFile)
        assertTrue(reminder.calls > callsBefore)
    }

    @Test
    fun `corrupt review state in local only mode is recovered and sources are re enrolled as new`() = runTest(dispatcher) {
        saveNotes(2)
        // 首次写后只有主文件（无 .bak）：主文件损坏 → 损坏恢复标记
        val reviewDir = File(tempFolder.root, "review").apply { mkdirs() }
        File(reviewDir, "state.json").writeText("{broken", Charsets.UTF_8)
        newViewModel() // 无 accountManager：没有云端 review 数据需要保护 → 直接消费标记并补建条目
        advanceUntilIdle()

        val state = viewModel.review.value
        assertEquals(2, state.items.size)
        // 清空/恢复后按 new 排期：全部次日首次复习（不是 stock 分摊）
        assertEquals(setOf(tomorrow), state.items.map { it.dueDay }.toSet())
        assertTrue(state.sources.all { it.enrolled })
        assertFalse(reviewStore.hasRecoveryPending())
        assertFalse(File(reviewDir, "state.recovery").isFile)
        // state.json 已重写为有效 JSON
        assertFalse(File(reviewDir, "state.json").readText(Charsets.UTF_8).startsWith("{broken"))
    }

    @Test
    fun `legacy 3 arg startLearning still works without review store`() = runTest(dispatcher) {
        // 不注入 reviewStore：复习功能禁用，但旧调用保持可用（默认全局设置 → 新会话仍带 study）。
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
        )
        advanceUntilIdle()
        chat.streamHandler = { _, _ -> flowOf(StreamEvent.Content("好的。"), StreamEvent.Finished("stop")) }
        val id = viewModel.startLearning("目标", "", false)!!
        advanceUntilIdle()
        val session = currentSession(id)
        assertEquals(3, session.study!!.probeCount)
        assertFalse(viewModel.review.value.loaded)
        assertFalse(viewModel.addReviewItem("old:n1"))
        assertNull(viewModel.startReview("android:note:old:n1"))
    }

    @Test
    fun `requestOpenReview during startup keeps android items and does not suppress them`() = runTest(dispatcher) {
        saveNotes(2)
        newViewModel()
        // 通知冷启动：MainActivity 在首次本地加载完成前调用 requestOpenReview → refreshReview。
        // refreshReview 必须等加载完成再以 notes 对账；否则空 notes 会误删 Android 来源条目。
        viewModel.requestOpenReview()
        advanceUntilIdle()

        assertTrue(viewModel.openReview.value)
        assertTrue(viewModel.loaded.value)
        assertEquals(2, viewModel.review.value.items.size)
        assertTrue(viewModel.review.value.items.all { it.id.startsWith("android:note:") })
        assertTrue(reviewStore.currentState().suppressedIds.isEmpty())
    }

    @Test
    fun `fresh install seeds the free tier when Supabase URL is available`() = runTest(dispatcher) {
        storage.settings = ModelSettings()
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            reviewStore = reviewStore,
            reminderScheduling = reminder,
            reviewNotifier = notifier,
            freeTierSupabaseUrl = "https://example.supabase.co",
        )
        advanceUntilIdle()

        val settings = viewModel.settings.value
        assertTrue(settings.isConfigured)
        assertEquals(ProviderPreset.CUSTOM, settings.provider)
        assertEquals(FreeTier.MODEL, settings.model)
        assertTrue(FreeTier.isFreeBaseUrl(settings.baseUrl))
        assertEquals(now, settings.savedAt)
        assertEquals(settings, storage.settings)
    }

    @Test
    fun `existing saved provider settings are not overwritten by free tier bootstrap`() = runTest(dispatcher) {
        storage.settings = ModelSettings(
            provider = ProviderPreset.DEEPSEEK,
            baseUrl = ProviderPreset.DEEPSEEK.defaultBaseUrl,
            model = "deepseek-chat",
            apiKey = "sk-user-key",
            savedAt = 123L,
        )
        viewModel = MainViewModel(
            repository = repository,
            settingsStorage = storage,
            chatService = chat,
            ioDispatcher = dispatcher,
            clock = { now },
            idGenerator = { "id-${++idCounter}" },
            streamPersistIntervalMs = 0L,
            reviewStore = reviewStore,
            reminderScheduling = reminder,
            reviewNotifier = notifier,
            freeTierSupabaseUrl = "https://example.supabase.co",
        )
        advanceUntilIdle()

        assertEquals(ProviderPreset.DEEPSEEK, viewModel.settings.value.provider)
        assertEquals("sk-user-key", viewModel.settings.value.apiKey)
        assertEquals(123L, viewModel.settings.value.savedAt)
        assertEquals("sk-user-key", storage.settings.apiKey)
    }
}

// ---------------------------------------------------------------------------
// 测试替身
// ---------------------------------------------------------------------------

private class ReviewSettingsStorage(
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

private class FakeReminderScheduling : ReviewReminderScheduling {
    var calls = 0
    override fun scheduleAll() {
        calls++
    }
}

private class FakeReviewNotifier : ReviewNotifier {
    var enabled = true
    var tests = 0
    val digests = mutableListOf<ReviewDigest>()

    override fun areNotificationsEnabled(): Boolean = enabled

    override fun showDigest(digest: ReviewDigest): Boolean {
        if (!enabled) return false
        digests += digest
        return true
    }

    override fun showSnooze(digest: ReviewDigest, itemId: String): Boolean = showDigest(digest)

    override fun showTest(): Boolean {
        if (!enabled) return false
        tests++
        return true
    }
}

private class ReviewFakeChatService : ChatService {
    val requests = mutableListOf<com.mychen.learnharness.domain.prompt.PromptRequest>()
    var streamHandler: (ModelSettings, com.mychen.learnharness.domain.prompt.PromptRequest) -> Flow<StreamEvent> =
        { _, _ -> flowOf(StreamEvent.Finished("stop")) }

    override fun streamChat(
        settings: ModelSettings,
        request: com.mychen.learnharness.domain.prompt.PromptRequest,
    ): Flow<StreamEvent> {
        requests += request
        return streamHandler(settings, request)
    }

    override suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
        ConnectionTestResult(success = true, httpStatus = 200, modelCount = 1, modelNames = listOf("m"), message = "ok")
}
