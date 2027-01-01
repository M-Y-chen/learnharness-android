package com.mychen.learnharness.ui.screens

import android.text.Spanned
import android.text.style.ReplacementSpan
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.QuizPrefs
import com.mychen.learnharness.review.StudyOverrides
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 从隐藏菜单进入的练习设置页：保留主题/要点/本次出题设置能力。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class PracticeSetupScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var started: Triple<String, List<String>, StudyOverrides?>? = null
    private var menuClicks = 0
    private var hostView: View? = null

    private fun note(id: String, title: String, content: String = "内容") = NotePoint(
        id = id,
        sessionId = "s0",
        sessionTitle = "旧课程",
        title = title,
        content = content,
        createdAt = 10,
        updatedAt = 10,
    )

    private fun setPractice(
        notes: List<NotePoint> = emptyList(),
        quiz: QuizPrefs = QuizPrefs(),
        startResult: Boolean = true,
    ) {
        hostView = null
        composeRule.setContent {
            val view = LocalView.current
            SideEffect { hostView = view }
            LearnHarnessTheme(darkTheme = false) {
                PracticeSetupScreen(
                    notes = notes,
                    configured = true,
                    quizDefaults = quiz,
                    overrides = emptyMap(),
                    onStartPractice = { topic, ids, overrides ->
                        started = Triple(topic, ids, overrides)
                        startResult
                    },
                    onOpenMenu = { menuClicks++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun allTextViews(): List<TextView> {
        val root = hostView?.rootView ?: return emptyList()
        val result = mutableListOf<TextView>()
        fun collect(view: View) {
            if (view is TextView) result += view
            if (view is ViewGroup) {
                for (index in 0 until view.childCount) collect(view.getChildAt(index))
            }
        }
        collect(root)
        return result
    }

    @Test
    fun `practice setup validates topic or note selection and passes selected notes`() {
        setPractice(notes = listOf(note("n1", "要点甲"), note("n2", "要点乙")))

        composeRule.onNodeWithTag("home_start_practice").assertExists()
        composeRule.onNodeWithTag("practice_open_menu").performClick()
        composeRule.runOnIdle { assertEquals(1, menuClicks) }

        // 既没有主题也没有勾选要点 → 提示错误
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.onNodeWithText("请输入练习主题，或至少选择一条知识要点").assertExists()
        composeRule.runOnIdle { assertNull(started) }

        // 勾选一条要点后即可开始
        composeRule.onNodeWithText("要点甲").performScrollTo().performClick()
        composeRule.onNodeWithText("已选 1 条").assertExists()
        composeRule.onNodeWithText("请输入练习主题，或至少选择一条知识要点").assertDoesNotExist()
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("", started?.first)
            assertEquals(listOf("n1"), started?.second)
            assertNull(started?.third)
        }

        // 成功后表单清空；只填主题也可以开始
        composeRule.onNodeWithText("已选 1 条").assertDoesNotExist()
        composeRule.onNodeWithTag("home_topic_input").performScrollTo().performTextInput("概率专项")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("概率专项", started?.first)
            assertEquals(emptyList<String>(), started?.second)
        }
    }

    @Test
    fun `invalid overrides block start and valid total count is passed`() {
        setPractice()

        composeRule.onNodeWithTag("home_topic_input").performScrollTo().performTextInput("概率专项")
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_practice").performScrollTo().performTextInput("21")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertNull("非法输入不应开始会话", started) }
        composeRule.onNodeWithTag("home_quiz_error").performScrollTo()
            .assertTextContains("请先修正出题设置中的输入", substring = true)

        composeRule.onNodeWithTag("home_quiz_practice").performScrollTo().performTextReplacement("9")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            val overrides = started?.third
            assertEquals(9, overrides?.practiceCount)
            assertNull(overrides?.perPointCount)
            assertNull(overrides?.probeCount)
        }
        composeRule.onNodeWithTag("home_quiz_error").assertDoesNotExist()
    }

    @Test
    fun `selected notes defaults to per point overrides and passes difficulty`() {
        setPractice(
            notes = listOf(note("n1", "要点甲"), note("n2", "要点乙")),
            quiz = QuizPrefs(difficulty = Difficulty.STANDARD, perPointCount = 2, practiceCount = 7),
        )

        composeRule.onNodeWithText("要点甲").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_per_point").performScrollTo().assertExists()
        composeRule.onNodeWithTag("home_quiz_practice").assertDoesNotExist()
        composeRule.onNodeWithTag("home_quiz_summary", useUnmergedTree = true)
            .assertTextContains("跟随默认 · 每知识点 2 题 · 难度 标准")

        composeRule.onNodeWithTag("home_quiz_per_point").performScrollTo().performTextInput("3")
        composeRule.onNodeWithTag("home_quiz_difficulty").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_quiz_difficulty_challenge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            assertEquals(listOf("n1"), started?.second)
            val overrides = started?.third
            assertEquals(3, overrides?.perPointCount)
            assertEquals(Difficulty.CHALLENGE, overrides?.difficulty)
            assertNull(overrides?.practiceCount)
        }
        composeRule.onNodeWithTag("home_quiz_reset").performScrollTo().assertIsNotEnabled()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `narrow 360dp practice setup can start with overrides`() {
        setPractice()
        composeRule.onNodeWithTag("home_topic_input").performScrollTo().performTextInput("窄屏练习")
        composeRule.onNodeWithTag("home_quiz_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quiz_practice").performScrollTo().performTextInput("4")
        composeRule.onNodeWithTag("home_start_practice").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("窄屏练习", started?.first)
            assertEquals(4, started?.third?.practiceCount)
        }
    }

    @Test
    fun `note preview renders latex formula through MarkdownText and row stays selectable`() {
        val formula = "条件概率 \$P(A|B)=\\frac{P(A \\cap B)}{P(B)}\$ 表示在事件 B 发生的条件下事件 A 发生的概率。"
        setPractice(notes = listOf(note("n1", "条件概率", formula)))

        // 标题与来源等原有信息仍在。
        composeRule.onNodeWithText("条件概率").assertExists()
        composeRule.onNodeWithText("来自：旧课程", substring = true).assertExists()
        // 原始 LaTeX 源码不能作为 Compose Text 出现。
        composeRule.onNodeWithText("\\frac", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("\$P(A|B)", substring = true).assertDoesNotExist()

        // MarkdownText 通过 AndroidView 渲染：找到承载正文的 TextView。
        // Markwon 的 LaTeX 占位文本会保留在 Spanned 中（由 ReplacementSpan 负责绘制公式），
        // 因此这里验证公式区间被 LaTeX 替换 span 完整覆盖、TextView 不含 $ 定界符，而不是要求底层文本无 \frac。
        composeRule.waitUntil(timeoutMillis = 5_000) {
            allTextViews().any { it.text.toString().contains("条件概率") }
        }
        val rendered = allTextViews().map { it.text.toString() }
        val previewView = allTextViews().firstOrNull { it.text.toString().contains("条件概率") }
        assertNotNull("简介应由 MarkdownText 的 AndroidView 渲染：$rendered", previewView)
        val previewText = previewView!!.text
        val text = previewText.toString()
        assertFalse("TextView 不应残留 \$ 公式定界符：$text", text.contains("$"))
        assertTrue("简介应保留公式外的正文：$text", text.contains("表示"))
        val spanned = previewText as? Spanned
        assertNotNull("MarkdownText 应产出 Spanned 文本：$text", spanned)
        val formulaText = "P(A|B)=\\frac{P(A \\cap B)}{P(B)}"
        val formulaStart = text.indexOf(formulaText)
        assertTrue("TextView 应包含公式占位文本：$text", formulaStart >= 0)
        val spans = spanned!!.getSpans(0, spanned.length, ReplacementSpan::class.java)
        val covering = spans.firstOrNull {
            spanned.getSpanStart(it) <= formulaStart && spanned.getSpanEnd(it) >= formulaStart + formulaText.length
        }
        val latexSpan = covering ?: throw AssertionError(
            "公式应被 LaTeX ReplacementSpan 完整覆盖绘制：$text spans=${spans.map { it.javaClass.name }}",
        )
        assertTrue("公式替换 span 应来自 LaTeX 插件：${latexSpan.javaClass.name}", latexSpan.javaClass.name.contains("Latex"))

        // 预览区可点（AndroidView 会拦截触摸，需由覆盖层保证整行切换）。
        composeRule.onNodeWithTag("practice_note_preview_n1", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("practice_note_preview_n1", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("已选 1 条").assertExists()

        // 再点预览区取消；点标题选中；点复选框取消。
        composeRule.onNodeWithTag("practice_note_preview_n1", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("已选 1 条").assertDoesNotExist()
        composeRule.onNodeWithText("条件概率").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("已选 1 条").assertExists()
        composeRule.onNodeWithTag("practice_note_check_n1", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("已选 1 条").assertDoesNotExist()
        composeRule.runOnIdle { assertNull(started) }
    }
}
