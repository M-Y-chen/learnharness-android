package com.mychen.learnharness.domain.prompt

import com.mychen.learnharness.data.model.AnswerRecord
import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.PlanStep
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.ConversationStart
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.StudyConfig
import com.mychen.learnharness.review.StudyPoint
import com.mychen.learnharness.review.StudyReviewRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 出题配置注入（SPEC §5.2）：PromptAssembler 的配置块、难度语义、摸底/练习/复习进度与达标提示；
 * 旧会话无 study 保持旧默认文案（不注入新块）。
 */
class PromptStudyConfigTest {

    private fun note(id: String, title: String = "要点$id", content: String = "内容$id") = NotePoint(
        id = id,
        sessionId = "s",
        sessionTitle = "来源",
        sessionCreatedAt = 50,
        title = title,
        content = content,
        createdAt = 50,
        updatedAt = 100,
    )

    private fun user(id: String, content: String, createdAt: Long = 10) =
        ChatMessage(id, MessageRole.USER, content, createdAt = createdAt, status = MessageStatus.COMPLETE)

    private fun assistant(id: String, content: String, createdAt: Long = 20) =
        ChatMessage(id, MessageRole.ASSISTANT, content, createdAt = createdAt, status = MessageStatus.COMPLETE)

    private fun session(
        mode: SessionMode = SessionMode.LEARN,
        goal: String = "目标",
        referenceNoteIds: List<String> = emptyList(),
        messages: List<ChatMessage> = listOf(user("u1", "开始")),
        plan: LearningPlan? = null,
        answers: Map<String, AnswerRecord> = emptyMap(),
        questionIds: List<String> = emptyList(),
        study: StudyConfig? = null,
        reviewItemId: String? = null,
    ) = Session(
        id = "s1",
        mode = mode,
        title = "会话",
        goal = goal,
        createdAt = 1,
        updatedAt = 2,
        messages = messages,
        plan = plan,
        answers = answers,
        questionIds = questionIds,
        study = study,
        reviewItemId = reviewItemId,
    )

    private val learnStudy = StudyConfig(
        kind = "learn",
        difficulty = Difficulty.BASIC,
        probeCount = 4,
        checkCount = 2,
        practiceCount = 0,
        points = emptyList(),
        review = null,
    )

    private val practiceStudy = StudyConfig(
        kind = "practice",
        difficulty = Difficulty.STANDARD,
        probeCount = 0,
        checkCount = 0,
        practiceCount = 8,
        points = listOf(
            StudyPoint("android:note:n1", "贝叶斯", 5, Difficulty.CHALLENGE),
            StudyPoint("android:note:n2", "极限", 3, Difficulty.STANDARD),
        ),
    )

    private val reviewStudy = StudyConfig(
        kind = "review",
        difficulty = Difficulty.CHALLENGE,
        practiceCount = 2,
        points = listOf(StudyPoint("android:note:n1", "贝叶斯", 2, Difficulty.CHALLENGE)),
        review = StudyReviewRef("android:note:n1", 2),
    )

    // -----------------------------------------------------------------------
    // 学习
    // -----------------------------------------------------------------------

    @Test
    fun `learn study injects config block with difficulty probe and check targets at the end`() {
        val prompt = PromptAssembler.build(session(study = learnStudy), emptyList()).systemPrompt
        assertTrue(prompt.contains("## 本次出题配置（App 生成；优先级高于其它默认题量/难度规则）"))
        assertTrue(prompt.contains("- 难度：基础。基础：直接回忆与单步理解，干扰项明显但不荒谬。"))
        assertTrue(prompt.contains("固定难度下不因答对自动提升或答错自动降档"))
        assertTrue(prompt.contains("- 摸底题量：4 题；完成 4 道有诊断价值的摸底题后再结束摸底。"))
        assertTrue(prompt.contains("- 每次讲解后的检查题量：2 题；每步讲解完成后围绕该步进行 2 道检查题，全部完成并反馈后再进入下一步。"))
        assertTrue(prompt.contains("- 达到目标题量或学习者明确要求结束时：先点评最后一题并简短总结；不再出题。"))
        assertTrue(prompt.contains("摸底/检查/练习的目标题量由本配置覆盖静态提示里的默认数量"))
        assertFalse("学习模式不应出现练习/复习目标", prompt.contains("- 练习/复习目标"))
        // 动态配置块在系统提示末尾
        assertTrue(prompt.contains("当前学习计划：暂无。若尚未摸底，请先摸底 4 道有诊断价值的摸底题"))
        assertTrue(prompt.trimEnd().endsWith("除此之外仍遵守现有教学、出题、反馈与安全规则。"))
        // 静态提示仍保留教学流程与“一次只出一道题”
        assertTrue(prompt.contains("教学节奏（学习模式）"))
        assertTrue(prompt.contains("一次只问一道题"))
        assertTrue(prompt.contains("本次出题配置可覆盖"))
    }

    @Test
    fun `learn probe progress shows issued over target and reached prompt`() {
        val two = PromptAssembler.build(
            session(
                study = learnStudy,
                questionIds = listOf("q1", "q2"),
                answers = mapOf("q1" to AnswerRecord("q1", QuestionKind.SINGLE, listOf("A"), correct = true)),
            ),
            emptyList(),
        ).systemPrompt
        assertTrue(two.contains("- 摸底进度：已出 2 题 / 目标 4 题。"))
        assertTrue(two.contains("完成 4 道有诊断价值的摸底题后再结束摸底。"))
        assertFalse(two.contains("已达到目标题量，请点评并总结，不再出题"))

        val four = PromptAssembler.build(
            session(study = learnStudy, questionIds = listOf("q1", "q2", "q3", "q4")),
            emptyList(),
        ).systemPrompt
        assertTrue(four.contains("- 摸底进度：已出 4 题 / 目标 4 题。"))
        assertTrue(four.contains("已达到目标题量，请点评并总结，不再出题；随后用 lh-plan 制定完整学习计划。"))
    }

    @Test
    fun `learn with plan stops showing probe progress and keeps check target in config`() {
        val plan = LearningPlan(
            listOf(
                PlanStep("s1", "摸底", PlanStatus.DONE),
                PlanStep("s2", "核心", PlanStatus.ACTIVE),
            ),
        )
        val prompt = PromptAssembler.build(
            session(study = learnStudy, plan = plan, questionIds = listOf("q1", "q2", "q3", "q4", "q5")),
            emptyList(),
        ).systemPrompt
        assertFalse(prompt.contains("摸底进度："))
        assertTrue(prompt.contains("- 每次讲解后的检查题量：2 题"))
        assertTrue(prompt.contains("[active] s2：核心"))
        assertTrue(prompt.contains("当前学习计划（App 已保存的快照）"))
    }

    @Test
    fun `learn with adaptive difficulty uses existing adaptive semantics`() {
        val prompt = PromptAssembler.build(
            session(study = learnStudy.copy(difficulty = Difficulty.ADAPTIVE)),
            emptyList(),
        ).systemPrompt
        assertTrue(prompt.contains("- 难度：自适应。自适应：沿用现有自适应策略（摸底二分定位、检查按表现调节）。"))
    }

    // -----------------------------------------------------------------------
    // 练习 / 复习
    // -----------------------------------------------------------------------

    @Test
    fun `practice study injects points targets difficulty and progress`() {
        val notes = listOf(note("n1", "贝叶斯"), note("n2", "极限"))
        val prompt = PromptAssembler.build(
            session(
                mode = SessionMode.PRACTICE,
                goal = "专项",
                referenceNoteIds = listOf("n1", "n2"),
                study = practiceStudy,
                questionIds = listOf("q1"),
            ),
            notes,
        ).systemPrompt
        assertTrue(prompt.contains("- 难度：标准。标准：理解与应用，1–2 步推理。"))
        assertTrue(prompt.contains("- 练习/复习目标：共 8 题；贝叶斯 需要 5 题、难度 挑战；极限 需要 3 题、难度 标准。"))
        assertTrue(prompt.contains("- 知识点覆盖优先级：先覆盖 points 中的知识点；不得为了凑数重复已掌握或与这些知识点无关的题。"))
        assertTrue(prompt.contains("- 练习进度：已出 1 题 / 目标 8 题。"))
        assertTrue(prompt.contains("达到目标题量或学习者说结束时，先点评最后一题并简短总结，不再出题。"))
        // 练习提示词静态说明里提到“若本次为复习会话”，但练习会话不应注入复习专用要求行
        assertFalse(prompt.contains("- 本次为复习会话：只围绕上述复习知识点出题与点评"))
        // 动态进度用 study 目标，不再回落到旧的“默认共 5 题”（静态提示仍保留可覆盖的默认说明）
        assertFalse(prompt.contains("练习进度：已出 1 题。默认共 5 题"))
        // 原有方法学仍在
        assertTrue(prompt.contains("练习教练"))
        assertTrue(prompt.contains("先点评"))
    }

    @Test
    fun `practice reaches target shows stop message and free practice uses practiceCount with no points`() {
        val reached = PromptAssembler.build(
            session(
                mode = SessionMode.PRACTICE,
                study = practiceStudy,
                questionIds = listOf("q1", "q2", "q3", "q4", "q5", "q6", "q7", "q8"),
            ),
            emptyList(),
        ).systemPrompt
        assertTrue(reached.contains("- 练习进度：已出 8 题 / 目标 8 题。已达到目标题量，请点评并总结，不再出题。"))

        val free = PromptAssembler.build(
            session(
                mode = SessionMode.PRACTICE,
                study = StudyConfig(kind = "practice", difficulty = Difficulty.CHALLENGE, practiceCount = 7),
                questionIds = listOf("q1", "q2", "q3", "q4", "q5", "q6", "q7"),
            ),
            emptyList(),
        ).systemPrompt
        assertTrue(free.contains("- 练习/复习目标：共 7 题；未限定具体知识点，请围绕练习主题/参考知识要点出题。"))
        assertTrue(free.contains("- 难度：挑战。挑战：多步应用/迁移、易混概念辨别，干扰项更具迷惑性但仍公平可解。"))
        assertTrue(free.contains("已达到目标题量，请点评并总结，不再出题。"))
    }

    @Test
    fun `review study injects review-specific target wording progress and only-review instruction`() {
        val prompt = PromptAssembler.build(
            session(
                mode = SessionMode.PRACTICE,
                goal = "贝叶斯",
                referenceNoteIds = listOf("n1"),
                study = reviewStudy,
                reviewItemId = "android:note:n1",
                questionIds = listOf("q1"),
            ),
            listOf(note("n1", "贝叶斯")),
        ).systemPrompt
        assertTrue(prompt.contains("- 练习/复习目标：共 2 题；贝叶斯 需要 2 题、难度 挑战。"))
        assertTrue(prompt.contains("- 本次为复习会话：只围绕上述复习知识点出题与点评，覆盖该知识点的关键内容，不引入无关知识点。"))
        assertTrue(prompt.contains("- 复习进度：已出 1 题 / 目标 2 题。"))
        assertTrue(prompt.contains("- 难度：挑战。"))
        // 复习会话也复用练习模式（不用学习计划）
        assertTrue(prompt.contains("练习模式（不使用学习计划，不要输出 lh-plan）"))
    }

    // -----------------------------------------------------------------------
    // 旧会话兼容
    // -----------------------------------------------------------------------

    @Test
    fun `legacy sessions without study keep old defaults and get no config block`() {
        val learn = PromptAssembler.build(
            session(
                mode = SessionMode.LEARN,
                questionIds = listOf("q1"),
                answers = mapOf("q1" to AnswerRecord("q1", QuestionKind.SINGLE, listOf("A"), correct = true)),
            ),
            emptyList(),
        ).systemPrompt
        assertFalse("旧会话不注入新配置块", learn.contains("本次出题配置（App 生成"))
        assertTrue(learn.contains("当前学习计划：暂无。若尚未摸底，请先摸底 1–3 题"))
        assertFalse(learn.contains("摸底进度："))

        val practice = PromptAssembler.build(
            session(mode = SessionMode.PRACTICE, questionIds = listOf("q1")),
            emptyList(),
        ).systemPrompt
        assertFalse(practice.contains("本次出题配置（App 生成"))
        assertTrue(practice.contains("练习进度：已出 1 题。默认共 5 题（可按学习者要求调整）"))
        assertFalse(practice.contains("- 本次为复习会话：只围绕上述复习知识点出题与点评"))
        // 静态提示已经写明“默认值可被本次配置覆盖”
        assertTrue(practice.contains("默认共 5 题（默认题量；本次出题配置可覆盖，以配置的目标题量为准）"))
    }

    @Test
    fun `conversation start default messages remain compatible and study specific messages carry targets`() {
        // 默认参数（旧调用）保持旧文案
        assertTrue(ConversationStart.learningMessage("目标", "").contains("1–3 道题"))
        assertFalse(ConversationStart.learningMessage("目标", "").contains("摸底题了解"))
        assertFalse(ConversationStart.practiceMessage("主题", 0).contains("本次共"))
        assertTrue(ConversationStart.practiceMessage("主题", 0).contains("一次只出一道题"))
        assertTrue(ConversationStart.practiceMessage("", 2).contains("参考知识要点"))

        // 新目标题量
        val learning = ConversationStart.learningMessage("目标", "基础", probeCount = 5, checkCount = 2)
        assertTrue(learning.contains("先用 5 道摸底题了解我的基础"))
        assertTrue(learning.contains("每步讲解后用 2 道检查题"))
        val practice = ConversationStart.practiceMessage("专项", 2, targetCount = 6, difficulty = Difficulty.CHALLENGE)
        assertTrue(practice.contains("请根据我选择的参考知识要点开始练习。"))
        assertTrue(practice.contains("本次共 6 题，难度：挑战；一次只出一道题"))
        val freePractice = ConversationStart.practiceMessage("自由", 0, targetCount = 5, difficulty = Difficulty.ADAPTIVE)
        assertTrue(freePractice.contains("本次共 5 题，难度：自适应；"))
        val review = ConversationStart.reviewMessage("贝叶斯定理", "先验与后验\n第二行", 3, Difficulty.STANDARD)
        assertTrue(review.contains("【复习知识点】贝叶斯定理"))
        assertTrue(review.contains("【知识点内容】\n先验与后验\n第二行"))
        assertTrue(review.contains("【本次复习要求】共 3 题，难度：标准。"))
        assertTrue(review.contains("只围绕该复习知识点出题"))
        assertTrue(review.contains("不要输出 lh-plan"))
        // 空白内容不写内容块
        val noContent = ConversationStart.reviewMessage("标题", "   ", 2, Difficulty.BASIC)
        assertFalse(noContent.contains("【知识点内容】"))

        // messageFor 兼容旧调用并支持新参数
        val viaMode = ConversationStart.messageFor(SessionMode.LEARN, "目标", "基础", 0)
        assertTrue(viaMode.contains("1–3 道题"))
        val viaModeWithProbe = ConversationStart.messageFor(
            SessionMode.LEARN, "目标", "基础", 0, probeCount = 6, checkCount = 2,
        )
        assertTrue(viaModeWithProbe.contains("先用 6 道摸底题"))
    }
}
