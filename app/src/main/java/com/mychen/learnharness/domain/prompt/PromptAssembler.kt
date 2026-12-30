package com.mychen.learnharness.domain.prompt

import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.SessionAnalysis
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewStudy
import com.mychen.learnharness.review.StudyConfig

/** 发给模型的一条对话消息。 */
data class ChatTurn(
    val role: String,
    val content: String,
)

/**
 * 一次模型请求。
 *
 * [disableThinking] 为 true 时在请求体发送 `thinking: {"type":"disabled"}`；目前仅免费体验
 * （智谱 GLM-4.5-Flash）的 AI 发现卡生成使用。其他服务商不设置，保持其默认推理行为。
 */
data class PromptRequest(
    val systemPrompt: String,
    val messages: List<ChatTurn>,
    val disableThinking: Boolean = false,
)

/**
 * 组装一次模型请求：
 *  - system prompt = 模式提示词 + 会话上下文（目标/基础/计划快照/参考要点/题目状态）；
 *  - 历史 = 最近的 user/assistant 消息，按字符预算丢弃最旧历史；
 *  - 尚未作答的题卡所在消息、以及最新一条消息始终保留，避免“答非所问”；
 *  - 不调用任何摘要接口，不把 reasoning 回传给模型。
 */
object PromptAssembler {

    const val HISTORY_CHAR_BUDGET = 24_000

    private const val PLAN_SNAPSHOT_LIMIT = 30

    fun build(
        session: Session,
        notesLibrary: List<NotePoint>,
        maxHistoryChars: Int = HISTORY_CHAR_BUDGET,
    ): PromptRequest {
        val system = Prompts.system(session.mode) + "\n\n" + contextSection(session, notesLibrary)
        return PromptRequest(
            systemPrompt = system,
            messages = buildHistory(session, maxHistoryChars),
        )
    }

    /** 会话上下文区：目标、基础、当前计划快照、参考要点（≤30 条 / ≤4000 字）、题目状态。 */
    fun contextSection(session: Session, notesLibrary: List<NotePoint>): String = buildString {
        append("---\n")
        append("## 本次会话上下文（由 App 维护，请以此为准）\n\n")

        if (session.mode == SessionMode.LEARN) {
            append("- 模式：学习模式\n")
            append("- 学习目标：").append(oneLine(session.goal).ifEmpty { "（未填写）" }).append('\n')
            append("- 学习者的基础/补充说明：").append(session.background.trim().ifEmpty { "（未填写）" }).append('\n')
            if (isGoalSetupStage(session)) {
                append("- 学习阶段：首次目标确认（尚未开始摸底与授课）\n")
            }
            val plan = session.plan
            if (isGoalSetupStage(session)) {
                // 首轮目标确认：不注入“先摸底”进度/计划指令，避免与阶段规则冲突。
            } else if (plan == null) {
                val probe = session.study?.takeIf { it.isLearn }?.probeCount?.takeIf { it > 0 }
                if (probe != null) {
                    append("- 当前学习计划：暂无。若尚未摸底，请先摸底 ").append(probe)
                        .append(" 道有诊断价值的摸底题；摸底结束后用 lh-plan 制定完整计划。\n")
                } else {
                    append("- 当前学习计划：暂无。若尚未摸底，请先摸底 1–3 题；摸底结束后用 lh-plan 制定完整计划。\n")
                }
            } else {
                append("- 当前学习计划（App 已保存的快照）：\n")
                plan.steps.take(PLAN_SNAPSHOT_LIMIT).forEach { step ->
                    append("  - [").append(step.status.name.lowercase()).append("] ")
                        .append(step.id).append("：").append(oneLine(step.title)).append('\n')
                }
            }
            if (session.goalSetup && !isGoalSetupStage(session)) {
                append("- 目标确认：学习者已通过首轮对话确认/澄清学习目标与基础，请结合上方历史消息开始或继续教学；")
                    .append("若历史中仍有未回答的关键问题，可先简短确认再摸底。\n")
            }
        } else {
            append("- 模式：练习模式（不使用学习计划，不要输出 lh-plan）\n")
            append("- 练习主题：").append(oneLine(session.goal).ifEmpty { "（未指定，请根据参考知识要点自拟）" }).append('\n')
        }

        val referenceNotes = resolveReferenceNotes(session, notesLibrary)
        val notesText = ReferenceNotesBuilder.build(referenceNotes)
        append("\n### 参考知识要点\n")
        if (notesText.isEmpty()) {
            append("无。\n")
        } else {
            val source = if (session.mode == SessionMode.LEARN) "学习者已学内容" else "学习者选择用于本次练习"
            append("以下为").append(source).append("的知识要点（最多参考，不必全部使用；仅在与当前目标相关时引用）：\n\n")
            append(notesText).append('\n')
        }

        // 首次目标确认：在动态上下文末尾注入阶段规则后直接结束，不出题、不摸底、不注入本次出题配置。
        if (isGoalSetupStage(session)) {
            append("\n").append(goalSetupSection())
            return@buildString
        }

        val all = session.questionIds
        val answered = all.filter { it in session.answers }
        val unanswered = all.filter { it !in session.answers }
        append("\n### 题目状态\n")
        if (all.isEmpty()) {
            append("- 尚未出题。\n")
        } else {
            append("- 已出题：").append(all.joinToString("、")).append('\n')
            append("- 已收到作答：").append(answered.joinToString("、").ifEmpty { "无" }).append('\n')
            append("- 等待学习者作答：").append(unanswered.joinToString("、").ifEmpty { "无" }).append('\n')
        }
        if (unanswered.isNotEmpty()) {
            append("- 注意：题号 ").append(unanswered.joinToString("、"))
                .append(" 已发给学习者但尚未收到作答。在收到其【作答】前，不要重复出题，也不要替学习者作答；若学习者发送了其他消息，先回应并继续等待。\n")
        }
        val awaiting = SessionAnalysis.awaitingFeedbackShortAnswers(session)
        if (awaiting.isNotEmpty()) {
            append("- 学习者已提交简答题 ").append(awaiting.joinToString("、"))
                .append("，但尚未收到你的点评。请先针对该题作答给出点评（并结合参考答案），再继续。\n")
        }
        val study = session.study
        if (session.mode == SessionMode.PRACTICE) {
            if (study != null) {
                val target = ReviewStudy.targetCount(study)
                val label = if (study.isReview) "复习" else "练习"
                append("- ").append(label).append("进度：已出 ").append(all.size)
                    .append(" 题 / 目标 ").append(target).append(" 题。")
                if (target > 0 && all.size >= target) {
                    append("已达到目标题量，请点评并总结，不再出题。\n")
                } else {
                    append("达到目标题量或学习者说结束时，先点评最后一题并简短总结，不再出题。\n")
                }
            } else {
                append("- 练习进度：已出 ").append(all.size)
                    .append(" 题。默认共 5 题（可按学习者要求调整）；达到题量或学习者说结束时，点评并简短总结，不再出题。\n")
            }
        }
        // 学习模式（有本次配置）：摸底阶段（plan 尚未存在）注入摸底目标进度。
        if (session.mode == SessionMode.LEARN && study != null && study.isLearn && session.plan == null) {
            val probeTarget = study.probeCount
            if (probeTarget > 0) {
                append("- 摸底进度：已出 ").append(all.size).append(" 题 / 目标 ").append(probeTarget).append(" 题。")
                if (all.size >= probeTarget) {
                    append("已达到目标题量，请点评并总结，不再出题；随后用 lh-plan 制定完整学习计划。\n")
                } else {
                    append("完成 ").append(probeTarget).append(" 道有诊断价值的摸底题后再结束摸底。\n")
                }
            }
        }
        // 本次出题配置块放在动态上下文末尾（系统提示词末尾，优先级最高，不被静态默认值覆盖）。
        if (study != null) {
            append("\n").append(studyConfigSection(session, study))
        }
    }

    /**
     * 是否处于新学习入口的首轮目标确认阶段：显式 `goalSetup` 会话，且尚无任何已完成的助手回复。
     * 一旦首轮确认回复完成（或用户继续对话后收到回复），后续请求自动回到正常教学提示。
     */
    fun isGoalSetupStage(session: Session): Boolean =
        session.mode == SessionMode.LEARN && session.goalSetup &&
            session.messages.none { it.role == MessageRole.ASSISTANT && it.status == MessageStatus.COMPLETE }

    /** 首轮目标确认规则：放在系统提示词末尾，优先级高于静态教学节奏。 */
    fun goalSetupSection(): String = buildString {
        append("## 首次目标确认（App 阶段规则；最高优先级，覆盖其它立即教学/摸底/出题/计划指令）\n")
        append("- 现在是本次学习的第一次对话，学习者刚发来想学的内容。本轮唯一任务：确认学习目标与起点，**不要开始授课**。\n")
        append("- 先用一句话复述你理解的学习目标；若目标清晰，简要确认后最多再问 1–2 个会显著影响教学的关键问题（想学的具体范围/深度、目前基础、用途或期限等）；若目标含糊，先问清具体想学什么。\n")
        append("- 本轮禁止：出题、输出 lh-question / lh-plan / lh-notes、开始摸底、列出完整课程计划或长篇讲解。\n")
        append("- 用自然对话提问，问题不超过 2 个，问完立即停止并等待学习者回复。\n")
        append("- 学习者回复后，再结合其回答开始正常教学：先按本次配置摸底，再制定计划、分步讲解。\n")
        append("- 不要重复询问学习者已经给出的信息；不要使用表单式盘问。\n")
    }

    /**
     * SPEC §5.2 的“本次出题配置”块（App 生成；优先级高于静态提示词里的默认题量/难度）。
     * 旧会话 `session.study == null` 时不注入，保持旧行为。
     */
    fun studyConfigSection(session: Session, study: StudyConfig): String = buildString {
        append("## 本次出题配置（App 生成；优先级高于其它默认题量/难度规则）\n")
        append("- 难度：").append(study.difficulty.label).append("。")
            .append(difficultySemantics(study.difficulty)).append('\n')
        if (study.isLearn) {
            append("- 摸底题量：").append(study.probeCount).append(" 题；完成 ").append(study.probeCount)
                .append(" 道有诊断价值的摸底题后再结束摸底。\n")
            append("- 每次讲解后的检查题量：").append(study.checkCount).append(" 题；每步讲解完成后围绕该步进行 ")
                .append(study.checkCount).append(" 道检查题，全部完成并反馈后再进入下一步。\n")
        }
        if (study.isPractice || study.isReview) {
            val target = ReviewStudy.targetCount(study)
            append("- 练习/复习目标：共 ").append(target).append(" 题；")
            if (study.points.isNotEmpty()) {
                append(study.points.joinToString("；") { point ->
                    "${point.title} 需要 ${point.count} 题、难度 ${point.difficulty.label}"
                })
                append("。\n")
            } else {
                append("未限定具体知识点，请围绕练习主题/参考知识要点出题。\n")
            }
            if (study.isReview) {
                append("- 本次为复习会话：只围绕上述复习知识点出题与点评，覆盖该知识点的关键内容，不引入无关知识点。\n")
            }
            append("- 知识点覆盖优先级：先覆盖 points 中的知识点；不得为了凑数重复已掌握或与这些知识点无关的题。\n")
        }
        append("- 达到目标题量或学习者明确要求结束时：先点评最后一题并简短总结；不再出题。\n")
        append("- 摸底/检查/练习的目标题量由本配置覆盖静态提示里的默认数量；除此之外仍遵守现有教学、出题、反馈与安全规则。\n")
    }

    private fun difficultySemantics(difficulty: Difficulty): String = when (difficulty) {
        Difficulty.ADAPTIVE ->
            "自适应：沿用现有自适应策略（摸底二分定位、检查按表现调节）。"

        Difficulty.BASIC ->
            "基础：直接回忆与单步理解，干扰项明显但不荒谬。固定难度下不因答对自动提升或答错自动降档；可对错因补讲，再用同档题检查。"

        Difficulty.STANDARD ->
            "标准：理解与应用，1–2 步推理。固定难度下不因答对自动提升或答错自动降档；可对错因补讲，再用同档题检查。"

        Difficulty.CHALLENGE ->
            "挑战：多步应用/迁移、易混概念辨别，干扰项更具迷惑性但仍公平可解。固定难度下不因答对自动提升或答错自动降档；可对错因补讲，再用同档题检查。"
    }

    /**
     * 按会话记录的 referenceNoteIds 顺序解析当前仍存在的要点（去重；上限 30 条）。
     * 已从要点库删除的要点自动跳过。
     */
    fun resolveReferenceNotes(session: Session, notesLibrary: List<NotePoint>): List<NotePoint> {
        if (session.referenceNoteIds.isEmpty()) return emptyList()
        val byId = notesLibrary.associateBy { it.id }
        return session.referenceNoteIds
            .mapNotNull { byId[it] }
            .distinctBy { it.id }
            .take(ReferenceNotesBuilder.MAX_NOTES)
    }

    /**
     * 历史裁剪（不调用摘要）：
     *  - 丢弃 ERROR / STREAMING 的 AI 消息；STOPPED 的 AI 消息保留已生成内容并去掉尾部未闭合协议块；
     *  - 从最新消息向前累计字符数，超过预算的旧消息丢弃；
     *  - 最新一条消息无条件保留；包含“尚未作答的题卡”的消息即使超预算也保留；
     *  - 保持原始时间顺序，不修改任何消息内容（除 STOPPED 的半截协议块清理）。
     */
    fun buildHistory(session: Session, maxHistoryChars: Int = HISTORY_CHAR_BUDGET): List<ChatTurn> {
        val pendingQuestionIds = session.questionIds.filter { it !in session.answers }.toSet()
        val protectedMessageIds: Set<String> = if (pendingQuestionIds.isEmpty()) {
            emptySet()
        } else {
            session.messages
                .filter { it.role == MessageRole.ASSISTANT && it.status == MessageStatus.COMPLETE }
                .filter { message ->
                    MessageParser.parse(message.content, ParseMode.COMPLETE)
                        .questions.any { it.id in pendingQuestionIds }
                }
                .map { it.id }
                .toSet()
        }

        data class Candidate(val id: String, val turn: ChatTurn)

        val candidates: List<Candidate> = session.messages.mapNotNull { message ->
            val turn: ChatTurn? = when {
                message.role == MessageRole.USER -> {
                    if (message.content.isBlank()) null else ChatTurn("user", message.content)
                }

                message.role == MessageRole.ASSISTANT -> when (message.status) {
                    MessageStatus.COMPLETE -> {
                        if (message.content.isBlank()) null else ChatTurn("assistant", message.content)
                    }

                    MessageStatus.STOPPED -> {
                        val sanitized = MessageParser.sanitizeForHistory(message.content)
                        if (sanitized.isBlank()) null else ChatTurn("assistant", sanitized)
                    }

                    MessageStatus.ERROR, MessageStatus.STREAMING -> null
                }

                else -> null
            }
            turn?.let { Candidate(message.id, it) }
        }
        if (candidates.isEmpty()) return emptyList()
        if (maxHistoryChars <= 0) return listOf(candidates.last().turn)

        val keptReversed = ArrayList<Candidate>()
        var totalChars = 0
        var newest = true
        for (candidate in candidates.asReversed()) {
            val length = candidate.turn.content.length
            val mustKeep = newest || candidate.id in protectedMessageIds
            if (mustKeep || totalChars + length <= maxHistoryChars) {
                keptReversed += candidate
                totalChars += length
            }
            newest = false
        }
        return keptReversed.asReversed().map { it.turn }
    }

    private fun oneLine(text: String): String = text.trim().replace(Regex("\\s+"), " ")
}
