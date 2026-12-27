package com.mychen.learnharness.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Single-dollar AI Markdown is normalised to the $$...$$ inline form that
 * Markwon's JLaTeXMathPlugin understands, without touching code, display
 * math, escaped dollars or ordinary currency.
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
}
