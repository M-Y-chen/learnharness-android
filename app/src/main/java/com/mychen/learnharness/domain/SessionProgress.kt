package com.mychen.learnharness.domain

import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode

/** 学习计划进度（顶部进度条 + 首页列表展示）。 */
data class PlanProgress(
    /** 当前步骤序号（从 1 开始）。 */
    val currentStep: Int,
    val totalSteps: Int,
    /** 0f..1f。 */
    val progress: Float,
    /** 计划是否已经开始（存在 active 或 done 步骤）。 */
    val started: Boolean,
    val allDone: Boolean,
    val activeTitle: String?,
)

object SessionProgress {

    fun planProgress(plan: LearningPlan?): PlanProgress? {
        if (plan == null || plan.steps.isEmpty()) return null
        val total = plan.steps.size
        val activeIndex = plan.steps.indexOfFirst { it.status == PlanStatus.ACTIVE }
        val done = plan.steps.count { it.status == PlanStatus.DONE }
        val allDone = done == total
        val started = activeIndex >= 0 || done > 0
        val current = when {
            allDone -> total
            activeIndex >= 0 -> activeIndex + 1
            done > 0 -> (done + 1).coerceAtMost(total)
            else -> 1
        }
        val progress = when {
            allDone -> 1f
            started -> current.toFloat() / total
            else -> 0f
        }
        return PlanProgress(
            currentStep = current,
            totalSteps = total,
            progress = progress,
            started = started,
            allDone = allDone,
            activeTitle = plan.steps.getOrNull(activeIndex)?.title,
        )
    }

    fun modeLabel(mode: SessionMode): String = when (mode) {
        SessionMode.LEARN -> "学习"
        SessionMode.PRACTICE -> "练习"
    }

    /** 会话列表/会话页顶部的进度文案：学习为“进度 2/5”或“准备中”，练习为“已出 N 题”。 */
    fun subtitle(session: Session): String = when (session.mode) {
        SessionMode.LEARN -> {
            val progress = planProgress(session.plan)
            if (progress != null && progress.started) "进度 ${progress.currentStep}/${progress.totalSteps}" else "准备中"
        }

        SessionMode.PRACTICE -> "已出 ${session.questionIds.size} 题"
    }
}
