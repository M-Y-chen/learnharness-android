package com.mychen.learnharness.domain.prompt

import com.mychen.learnharness.data.model.ChatMessage
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.review.StudyConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 新入口首轮目标确认阶段：
 * - 首条消息是用户原话；
 * - 首个助手回复完成前，注入最高优先级“只确认目标与基础、不出题/不摸底/不计划”的规则；
 * - 首个助手回复完成后自动回到正常学习提示（摸底/本次出题配置）；
 * - 旧会话（goalSetup=false）完全不受影响。
 */
class PromptGoalSetupTest {

    private fun user(id: String, content: String, at: Long = 10) =
        ChatMessage(id = id, role = MessageRole.USER, content = content, createdAt = at, status = MessageStatus.COMPLETE)

    private fun assistant(
        id: String,
        content: String,
        status: MessageStatus = MessageStatus.COMPLETE,
        at: Long = 20,
    ) = ChatMessage(id = id, role = MessageRole.ASSISTANT, content = content, createdAt = at, status = status)

    private fun session(
        goalSetup: Boolean = true,
        messages: List<ChatMessage>,
        study: StudyConfig? = StudyConfig(probeCount = 3, checkCount = 1),
    ) = Session(
        id = "s1",
        mode = SessionMode.LEARN,
        title = "理解贝叶斯定理",
        goal = "我想理解贝叶斯定理，但基础不太好",
        createdAt = 1,
        updatedAt = 2,
        messages = messages,
        study = study,
        goalSetup = goalSetup,
    )

    @Test
    fun `first turn asks only to confirm goal and skips probe and study config injection`() {
        val s = session(
            messages = listOf(user("u1", "我想理解贝叶斯定理，但基础不太好")),
        )

        val request = PromptAssembler.build(s, emptyList())

        assertTrue(PromptAssembler.isGoalSetupStage(s))
        assertTrue(request.systemPrompt.contains("首次目标确认（App 阶段规则；最高优先级"))
        assertTrue(request.systemPrompt.contains("本轮唯一任务：确认学习目标与起点"))
        assertTrue(request.systemPrompt.contains("不要开始授课"))
        assertTrue(request.systemPrompt.contains("最多再问 1–2 个会显著影响教学的关键问题"))
        assertTrue(request.systemPrompt.contains("禁止：出题、输出 lh-question / lh-plan / lh-notes"))
        assertTrue(request.systemPrompt.contains("学习目标：我想理解贝叶斯定理，但基础不太好"))

        // 不注入任何“先摸底/本次出题配置/摸底进度”指令，避免与首轮确认冲突。
        assertFalse(request.systemPrompt.contains("当前学习计划：暂无"))
        assertFalse(request.systemPrompt.contains("摸底进度"))
        assertFalse(request.systemPrompt.contains("## 本次出题配置（App 生成"))
        assertFalse(request.systemPrompt.contains("请先摸底 3 道"))

        // 首条用户消息保持用户原话，不套模板。
        assertTrue(request.messages.single().content == "我想理解贝叶斯定理，但基础不太好")
    }

    @Test
    fun `after first assistant reply completes the normal teaching prompt resumes`() {
        val s = session(
            messages = listOf(
                user("u1", "我想理解贝叶斯定理，但基础不太好"),
                assistant("a1", "好的。你更想先应付考试，还是能读懂实际案例？"),
            ),
        )

        val request = PromptAssembler.build(s, emptyList())

        assertFalse(PromptAssembler.isGoalSetupStage(s))
        assertFalse(request.systemPrompt.contains("首次目标确认（App 阶段规则；最高优先级"))
        assertTrue(request.systemPrompt.contains("目标确认：学习者已通过首轮对话确认/澄清学习目标与基础"))
        assertTrue(request.systemPrompt.contains("当前学习计划：暂无"))
        assertTrue(request.systemPrompt.contains("摸底进度：已出 0 题 / 目标 3 题"))
        assertTrue(request.systemPrompt.contains("## 本次出题配置（App 生成"))
    }

    @Test
    fun `failed or streaming first assistant reply keeps the goal setup stage`() {
        val failed = session(
            messages = listOf(
                user("u1", "我想学线性代数"),
                assistant("a1", "", status = MessageStatus.ERROR),
            ),
        )
        assertTrue(PromptAssembler.isGoalSetupStage(failed))
        assertTrue(PromptAssembler.build(failed, emptyList()).systemPrompt.contains("首次目标确认（App 阶段规则"))

        val streaming = session(
            messages = listOf(
                user("u1", "我想学线性代数"),
                assistant("a1", "好的，你", status = MessageStatus.STREAMING),
            ),
        )
        assertTrue(PromptAssembler.isGoalSetupStage(streaming))
    }

    @Test
    fun `legacy sessions keep the old learning prompt even with a raw first message`() {
        val legacy = session(
            goalSetup = false,
            messages = listOf(user("u1", "开始学习")),
        )

        val request = PromptAssembler.build(legacy, emptyList())
        assertFalse(PromptAssembler.isGoalSetupStage(legacy))
        assertFalse(request.systemPrompt.contains("首次目标确认（App 阶段规则；最高优先级"))
        assertTrue(request.systemPrompt.contains("当前学习计划：暂无"))
        assertTrue(request.systemPrompt.contains("## 本次出题配置（App 生成"))
        assertTrue(request.systemPrompt.contains("摸底进度：已出 0 题 / 目标 3 题"))
    }
}
