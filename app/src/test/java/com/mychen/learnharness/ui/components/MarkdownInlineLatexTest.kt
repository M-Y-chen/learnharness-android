package com.mychen.learnharness.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Single-dollar AI Markdown is normalised to the $$...$$ inline form that
 * Markwon's JLaTeXMathPlugin understands, without touching code, display
 * math, escaped dollars or ordinary currency. LaTeX bracket delimiters
 * `\(...\)` and `\[...\]` (commonly emitted by models) are normalised too.
 */
class MarkdownInlineLatexTest {

    @Test
    fun convertsSingleDollarInlineMath() {
        assertEquals("频率为 \$\$f\$\$、\$\$3f\$\$…", normalizeInlineLatex("频率为 \$f\$、\$3f\$…"))
        assertEquals("sum \$\$a_k \\sin(2\\pi k t)\$\$ is periodic", normalizeInlineLatex("sum \$a_k \\sin(2\\pi k t)\$ is periodic"))
    }

    @Test
    fun keepsDisplayMathAndCurrency() {
        assertEquals("block \$\$E = mc^2\$\$ here", normalizeInlineLatex("block \$\$E = mc^2\$\$ here"))
        assertEquals("it costs \$5 and \$10 today", normalizeInlineLatex("it costs \$5 and \$10 today"))
        assertEquals("escaped \\\$x\\\$ and \$\$y\$\$", normalizeInlineLatex("escaped \\\$x\\\$ and \$y\$"))
    }

    @Test
    fun leavesInlineCodeAndFencedBlocks() {
        assertEquals("`\$x\$` and \$\$y\$\$", normalizeInlineLatex("`\$x\$` and \$y\$"))
        val fenced = "```python\nx = \"\$f\$\"\n```\nvalue \$\$f\$\$"
        assertEquals("```python\nx = \"\$f\$\"\n```\nvalue \$\$f\$\$", normalizeInlineLatex(fenced))
        val tilde = "~~~\n\$f\$\n~~~\n\$g\$"
        assertEquals("~~~\n\$f\$\n~~~\n\$\$g\$\$", normalizeInlineLatex(tilde))
    }

    @Test
    fun handlesUnclosedDollarAndMultipleFormulas() {
        assertEquals("a \$ b", normalizeInlineLatex("a \$ b"))
        assertEquals("\$\$x\$\$ + \$\$y\$\$ = \$\$z\$\$", normalizeInlineLatex("\$x\$ + \$y\$ = \$z\$"))
    }

    @Test
    fun convertsParenthesizedInlineLatex() {
        assertEquals(
            "密度公式 \$\$\\rho=\\frac{m}{V}\$\$ 与单位换算 \$\$1\\ \\text{kg}=1000\\ \\text{g}\$\$ 成立",
            normalizeInlineLatex("密度公式 \\(\\rho=\\frac{m}{V}\\) 与单位换算 \\(1\\ \\text{kg}=1000\\ \\text{g}\\) 成立"),
        )
        assertEquals(
            "\$\$a\$\$ 和 \$\$b\$\$ 和 \$\$c\$\$",
            normalizeInlineLatex("\$a\$ 和 \\(b\\) 和 \\(c\\)"),
        )
    }

    @Test
    fun convertsBracketedDisplayLatex() {
        assertEquals(
            "前文 \$\$E = mc^2\$\$ 后文",
            normalizeInlineLatex("前文 \\[E = mc^2\\] 后文"),
        )
        val multiLine = "推导：\n\\[\nP(A|B)=\\frac{P(B|A)P(A)}{P(B)}\n\\]\n结论"
        assertEquals(
            "推导：\n\$\$\nP(A|B)=\\frac{P(B|A)P(A)}{P(B)}\n\$\$\n结论",
            normalizeInlineLatex(multiLine),
        )
    }

    @Test
    fun leavesBracketDelimitersInCodeAndEscapedBackslashes() {
        assertEquals("`\\(x\\)` 与 \$\$y\$\$", normalizeInlineLatex("`\\(x\\)` 与 \\(y\\)"))
        val fenced = "```\n\\(x\\)\n```\n\\(y\\)"
        assertEquals("```\n\\(x\\)\n```\n\$\$y\$\$", normalizeInlineLatex(fenced))
        assertEquals("escaped \\\\(x\\\\) here", normalizeInlineLatex("escaped \\\\(x\\\\) here"))
    }

    @Test
    fun handlesUnclosedDelimitersAndLatexBackslashes() {
        assertEquals("未闭合 \\(x + 1", normalizeInlineLatex("未闭合 \\(x + 1"))
        assertEquals("未闭合 \\[x + 1", normalizeInlineLatex("未闭合 \\[x + 1"))
        assertEquals(
            "\$\$\\left(\\frac{a}{b}\\right)\$\$ 与 \$\$\\begin{matrix}a\\\\b\\end{matrix}\$\$",
            normalizeInlineLatex("\\(\\left(\\frac{a}{b}\\right)\\) 与 \\(\\begin{matrix}a\\\\b\\end{matrix}\\)"),
        )
    }

    @Test
    fun doesNotRewriteDelimitersInsideDollarMath() {
        assertEquals("\$\$a \\(b\\) c\$\$", normalizeInlineLatex("\$\$a \\(b\\) c\$\$"))
        assertEquals(
            "行内 \$\$x + \\(y\\)\$\$ 与 \$\$z\$\$",
            normalizeInlineLatex("行内 \$x + \\(y\\)\$ 与 \\(z\\)"),
        )
    }
}
