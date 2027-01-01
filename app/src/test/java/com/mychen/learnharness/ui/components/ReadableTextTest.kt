package com.mychen.learnharness.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 单行纯文本预览的 LaTeX 可读化：不出现 `$...$` / `\frac` 等源码，常见符号变成可读文本。 */
class ReadableTextTest {

    private val formula =
        "条件概率 \$P(A|B)=\\frac{P(A \\cap B)}{P(B)}\$ 表示在事件 B 发生的条件下事件 A 发生的概率。"

    @Test
    fun `markdown preview turns inline fraction and set symbols into readable text`() {
        val readable = markdownToReadableText(formula)
        assertEquals(
            "条件概率 P(A|B)=P(A ∩ B)/P(B) 表示在事件 B 发生的条件下事件 A 发生的概率。",
            readable,
        )
        assertFalse(readable.contains("$"))
        assertFalse(readable.contains("\\"))
        assertFalse(readable.contains("frac"))
    }

    @Test
    fun `converts logic and relation commands`() {
        val readable = markdownToReadableText("\$\\neg P(A) \\mid P(A \\cup B)\$，且 \$P(A \\cap B) \\ne 0\$")
        assertEquals("¬ P(A) | P(A ∪ B)，且 P(A ∩ B) ≠ 0", readable)
    }

    @Test
    fun `converts powers subscripts and nested fractions`() {
        assertEquals("x² + xⁿ⁺¹ + aᵢ + bᵢⱼ", latexToReadableText("x^2 + x^{n+1} + a_i + b_{ij}"))
        assertEquals("(a/b)/c", latexToReadableText("\\frac{\\frac{a}{b}}{c}"))
        assertEquals("(a+b)/(c+d)", latexToReadableText("\\frac{a+b}{c+d}"))
        assertEquals("√(x²+y²)", latexToReadableText("\\sqrt{x^2+y^2}"))
    }

    @Test
    fun `strips unknown commands and keeps brace content readable`() {
        val readable = latexToReadableText("\\unknown{保留} 与 \\foo 以及 $$\\frac{1}{2}$$")
        assertEquals("保留 与 以及 1/2", readable)
        assertFalse(readable.contains("\\"))
        assertFalse(readable.contains("frac"))
    }

    @Test
    fun `keeps plain text and paragraph breaks`() {
        val text = "第一段。\n\n第二段，带 **普通纯文本**。"
        assertEquals(text, latexToReadableText(text))
        assertEquals("后验 ∝ 似然 × 先验", markdownToReadableText("后验 ∝ 似然 × 先验"))
    }

    @Test
    fun `removes markdown markers in single line preview`() {
        assertEquals(
            "条件概率：P(A|B)=P(A ∩ B)/P(B)",
            markdownToReadableText("**条件概率**：\$P(A|B)=\\frac{P(A \\cap B)}{P(B)}\$"),
        )
    }

    @Test
    fun `text and formatting commands keep their content`() {
        assertEquals("P(A) 且 P(B)", latexToReadableText("P(A) \\text{ 且 } P(B)"))
        assertEquals("x + y", latexToReadableText("\\mathbf{x} + \\mathrm{y}"))
        assertEquals("¬ P(A)", latexToReadableText("\\lnot P(A)"))
        assertTrue(latexToReadableText("\\color{red}{x}").contains("x"))
    }
}
