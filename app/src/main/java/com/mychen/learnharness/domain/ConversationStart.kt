package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.review.Difficulty

/**
 * 新会话的第一条用户消息。
 *
 * 旧调用（不带目标题量）保持原有文案（“先用 1–3 道题了解我的基础”）；
 * 新会话由 ViewModel 传入解析后的 StudyConfig 值（摸底题量/目标题量/难度），在首条消息中写明本次目标。
 */
object ConversationStart {

    /**
     * @param probeCount 本次摸底题量（SPEC §1.1 解析后的值）；null = 旧行为（“1–3 道题”）。
     * @param checkCount 每次讲解后的检查题量（可选；仅用于说明）。
     */
    fun learningMessage(
        goal: String,
        background: String,
        probeCount: Int? = null,
        checkCount: Int? = null,
    ): String {
        val backgroundText = background.trim().ifEmpty { "（未填写）" }
        return buildString {
            append("【学习目标】").append(goal.trim()).append('\n')
            append("【我的基础/补充说明】").append(backgroundText).append('\n')
            if (probeCount != null && probeCount > 0) {
                append("请开始：先用 ").append(probeCount).append(" 道摸底题了解我的基础")
                if (checkCount != null && checkCount > 0) {
                    append("（每步讲解后用 ").append(checkCount).append(" 道检查题确认我理解）")
                }
                append("，再制定学习计划并带我逐步学习。")
            } else {
                append("请开始：先用 1–3 道题了解我的基础，再制定学习计划并带我逐步学习。")
            }
        }
    }

    /**
     * @param targetCount 本次练习目标总题量（解析后的值）；null = 旧行为（不写题量，由提示词默认）。
     * @param difficulty 本次难度（可选）。
     */
    fun practiceMessage(
        topic: String,
        noteCount: Int,
        targetCount: Int? = null,
        difficulty: Difficulty? = null,
    ): String {
        val topicText = topic.trim()
        return buildString {
            if (topicText.isNotEmpty()) {
                append("【练习主题】").append(topicText).append('\n')
            }
            if (noteCount > 0) {
                append("请根据我选择的参考知识要点开始练习。")
            } else {
                append("请开始练习。")
            }
            if (targetCount != null && targetCount > 0) {
                append("本次共 ").append(targetCount).append(" 题")
                if (difficulty != null) append("，难度：").append(difficulty.label)
                append("；")
            }
            append("一次只出一道题，等我作答后再继续。")
        }
    }

    /** 复习会话首条消息：知识点标题 + 内容快照 + 目标题量/难度 + 复习要求。 */
    fun reviewMessage(
        itemTitle: String,
        content: String,
        targetCount: Int,
        difficulty: Difficulty,
    ): String = buildString {
        append("【复习知识点】").append(itemTitle.trim()).append('\n')
        val snapshot = content.trim()
        if (snapshot.isNotEmpty()) {
            append("【知识点内容】\n").append(snapshot).append('\n')
        }
        append("【本次复习要求】共 ").append(targetCount).append(" 题，难度：").append(difficulty.label).append("。")
        append("请只围绕该复习知识点出题：先直接出第一题（lh-question），一次只出一道题，等我作答后再点评并继续；")
        append("达到目标题量或我说结束时，先点评最后一题并简短总结，不再出题。不要输出 lh-plan。")
    }

    fun messageFor(
        mode: SessionMode,
        goal: String,
        background: String,
        noteCount: Int,
        probeCount: Int? = null,
        checkCount: Int? = null,
        targetCount: Int? = null,
        difficulty: Difficulty? = null,
    ): String = when (mode) {
        SessionMode.LEARN -> learningMessage(goal, background, probeCount, checkCount)
        SessionMode.PRACTICE -> practiceMessage(goal, noteCount, targetCount, difficulty)
    }
}
