package com.mychen.learnharness.ui.components

/**
 * 列表/摘要等“只能展示单行纯文本”的场景用轻量转换，避免把 `$...$`、`\frac` 等 LaTeX 源码直接露给用户。
 *
 * - [latexToReadableText]：把常见 LaTeX 命令换成 Unicode 符号或可读写法，保留段落换行；
 *   不做 Markdown 处理，适合仍需多行展示的正文预览。
 * - [markdownToReadableText]：在 LaTeX 转换后复用 [plainText] 去掉 Markdown 标记并压成一行，
 *   适合复习列表的单行摘要。
 *
 * 这里只做“可读预览”，不是完整 LaTeX 排版；真正的公式渲染仍由 [MarkdownText]
 * （Markwon + JLaTeXMath）负责。
 */
internal fun markdownToReadableText(markdown: String): String =
    plainText(latexToReadableText(markdown))

internal fun latexToReadableText(source: String): String {
    if (source.isEmpty()) return ""
    val normalized = source.replace("\r\n", "\n").replace('\r', '\n')
    return convertLatex(normalized).lineSequence()
        .joinToString("\n") { line -> line.replace(HORIZONTAL_SPACES, " ").trim() }
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
}

private val HORIZONTAL_SPACES = Regex("[ \\t\\u000B\\f]+")

private data class Group(val content: String, val next: Int)

private data class ScriptArg(val content: String, val next: Int, val braced: Boolean)

/** 读取以 [start] 处 `{` 开头的成对花括号（支持嵌套与 `\{`/`\}` 转义）；未闭合返回 null。 */
private fun readBracedGroup(source: String, start: Int): Group? {
    if (start !in source.indices || source[start] != '{') return null
    var depth = 0
    var i = start
    while (i < source.length) {
        val c = source[i]
        if (c == '\\') {
            // 跳过反斜杠及其后一个字符；命令名本身不含花括号，只有 \{ \} 会影响配对。
            i += 2
            continue
        }
        when (c) {
            '{' -> depth++
            '}' -> {
                depth--
                if (depth == 0) return Group(source.substring(start + 1, i), i + 1)
            }
        }
        i++
    }
    return null
}

/** 读取 [start] 处 `\command` 记号（字母命令名 + 可选 `*`），不是字母命令时返回 null。 */
private fun readCommand(source: String, start: Int): Pair<String, Int>? {
    if (start !in source.indices || source[start] != '\\') return null
    var end = start + 1
    if (end >= source.length || !source[end].isLetter()) return null
    while (end < source.length && source[end].isLetter()) end++
    if (end < source.length && source[end] == '*') end++
    return source.substring(start, end) to end
}

/** 读取命令参数：`{...}`、单个反斜杠记号或单字符；跳过参数前的空白。 */
private fun readArgument(source: String, start: Int): Group? {
    var i = start
    while (i < source.length && source[i].isWhitespace()) i++
    if (i >= source.length) return null
    return when (source[i]) {
        '{' -> readBracedGroup(source, i)
        '\\' -> {
            val command = readCommand(source, i)
            if (command != null) {
                Group(command.first, command.second)
            } else {
                val end = minOf(i + 2, source.length)
                Group(source.substring(i, end), end)
            }
        }
        else -> Group(source.substring(i, i + 1), i + 1)
    }
}

/** 读取上下标参数：`{...}`、命令记号或单字符（兼容 `x^-1` 这类带符号写法）。 */
private fun readScriptArgument(source: String, start: Int): ScriptArg? {
    var i = start
    while (i < source.length && source[i].isWhitespace()) i++
    if (i >= source.length) return null
    if (source[i] == '{') {
        val group = readBracedGroup(source, i) ?: return null
        return ScriptArg(group.content, group.next, braced = true)
    }
    if (source[i] == '\\') {
        val command = readCommand(source, i)
        if (command != null) return ScriptArg(command.first, command.second, braced = false)
        val end = minOf(i + 2, source.length)
        return ScriptArg(source.substring(i, end), end, braced = false)
    }
    if ((source[i] == '-' || source[i] == '+') && i + 1 < source.length && source[i + 1].isLetterOrDigit()) {
        return ScriptArg(source.substring(i, i + 2), i + 2, braced = false)
    }
    return ScriptArg(source.substring(i, i + 1), i + 1, braced = false)
}

private fun readBracketArgument(source: String, start: Int): Group? {
    if (start !in source.indices || source[start] != '[') return null
    val close = source.indexOf(']', start + 1)
    if (close < 0) return null
    return Group(source.substring(start + 1, close), close + 1)
}

private fun convertLatex(source: String): String {
    val out = StringBuilder(source.length)
    var i = 0
    while (i < source.length) {
        when (val c = source[i]) {
            '\\' -> i = appendCommand(source, i, out)
            // 数学定界符 $...$ / $$...$$（以及孤立的 $）：单行纯文本预览中统一去掉。
            '$' -> i++
            '^' -> i = appendScript(source, i, out, superscript = true)
            '_' -> i = appendScript(source, i, out, superscript = false)
            else -> {
                out.append(c)
                i++
            }
        }
    }
    return out.toString()
}

/** 处理 [start] 处的反斜杠，把结果写入 [out]，返回继续扫描的位置。 */
private fun appendCommand(source: String, start: Int, out: StringBuilder): Int {
    if (start + 1 >= source.length) return start + 1
    val next = source[start + 1]
    if (!next.isLetter()) {
        // 反斜杠 + 非字母：转义字符、间距命令或 \(...\) / \[...\] 定界符。
        when (next) {
            '\\', ',', ';', ':', '!', '>', ' ', '\n', '\t' -> out.append(' ')
            '{' -> out.append('{')
            '}' -> out.append('}')
            '%' -> out.append('%')
            '&' -> out.append('&')
            '#' -> out.append('#')
            '_' -> out.append('_')
            '|' -> out.append('‖')
            '~' -> out.append('~')
            '^' -> out.append('^')
            '(', ')', '[', ']', '$' -> Unit
            else -> out.append(next)
        }
        return start + 2
    }

    var end = start + 1
    while (end < source.length && source[end].isLetter()) end++
    val name = source.substring(start + 1, end)
    if (end < source.length && source[end] == '*') end++

    LATEX_SYMBOLS[name]?.let { symbol ->
        out.append(symbol)
        return end
    }
    if (name in LATEX_IGNORED_COMMANDS) return end

    return when (name) {
        "frac", "dfrac", "tfrac", "cfrac" -> appendFraction(source, end, out)
        "binom", "dbinom", "tbinom" -> appendBinomial(source, end, out)
        "sqrt" -> appendSqrt(source, end, out)
        "begin", "end" -> {
            val environment = readArgument(source, end)
            out.append(' ')
            environment?.next ?: end
        }
        "textcolor", "colorbox", "href" -> appendSkippedArgsWithBody(source, end, out, skip = 1)
        "fcolorbox" -> appendSkippedArgsWithBody(source, end, out, skip = 2)
        "color" -> appendColorDeclaration(source, end, out)
        "url", "nolinkurl" -> appendRenderedArgument(source, end, out)
        in LATEX_FORMAT_COMMANDS -> appendRenderedArgument(source, end, out)
        else -> appendUnknownCommand(source, end, out)
    }
}

private fun appendRenderedArgument(source: String, start: Int, out: StringBuilder): Int {
    val arg = readArgument(source, start) ?: return start
    out.append(convertLatex(arg.content))
    return arg.next
}

/** `\frac{a}{b}` → `a/b`；复杂分子/分母（顶层含运算符或空格）自动补括号，如 `(a+b)/(c+d)`。 */
private fun appendFraction(source: String, start: Int, out: StringBuilder): Int {
    val numerator = readArgument(source, start) ?: return start
    val denominator = readArgument(source, numerator.next) ?: return numerator.next
    val top = convertLatex(numerator.content).trim()
    val bottom = convertLatex(denominator.content).trim()
    out.append(wrapFractionPart(top)).append('/').append(wrapFractionPart(bottom))
    return denominator.next
}

private fun wrapFractionPart(text: String): String {
    if (text.length <= 1) return text
    var depth = 0
    for (ch in text) {
        when (ch) {
            '(' -> depth++
            ')' -> if (depth > 0) depth--
            '+', '-', '=', '/', ' ', '\n' -> if (depth == 0) return "($text)"
        }
    }
    return text
}

private fun appendBinomial(source: String, start: Int, out: StringBuilder): Int {
    val n = readArgument(source, start) ?: return start
    val k = readArgument(source, n.next) ?: return n.next
    out.append("C(")
        .append(convertLatex(n.content).trim())
        .append(", ")
        .append(convertLatex(k.content).trim())
        .append(')')
    return k.next
}

private fun appendSqrt(source: String, start: Int, out: StringBuilder): Int {
    var cursor = start
    while (cursor < source.length && source[cursor].isWhitespace()) cursor++
    var root: String? = null
    if (cursor < source.length && source[cursor] == '[') {
        val bracket = readBracketArgument(source, cursor)
        if (bracket != null) {
            root = convertLatex(bracket.content).trim()
            cursor = bracket.next
        }
    }
    val arg = readArgument(source, cursor) ?: return cursor
    val inner = convertLatex(arg.content).trim()
    if (!root.isNullOrEmpty()) out.append(root)
    out.append('√')
    if (inner.length == 1) out.append(inner) else out.append('(').append(inner).append(')')
    return arg.next
}

/** 跳过前面的 [skip] 个参数（例如颜色/链接地址），只渲染最后一个正文参数。 */
private fun appendSkippedArgsWithBody(source: String, start: Int, out: StringBuilder, skip: Int): Int {
    var cursor = start
    repeat(skip) {
        val skipped = readArgument(source, cursor) ?: return cursor
        cursor = skipped.next
    }
    val body = readArgument(source, cursor) ?: return cursor
    out.append(convertLatex(body.content))
    return body.next
}

/** `\color{red} ...` 是颜色声明；若紧跟 `{正文}` 形式则一并渲染正文。 */
private fun appendColorDeclaration(source: String, start: Int, out: StringBuilder): Int {
    val color = readArgument(source, start) ?: return start
    var cursor = color.next
    if (cursor < source.length && source[cursor] == '{') {
        val body = readBracedGroup(source, cursor)
        if (body != null) {
            out.append(convertLatex(body.content))
            cursor = body.next
        }
    }
    return cursor
}

/** 未知命令：去掉反斜杠命令名，尽量保留其后最多两个花括号参数中的可读内容。 */
private fun appendUnknownCommand(source: String, start: Int, out: StringBuilder): Int {
    var cursor = start
    var groups = 0
    while (groups < 2 && cursor < source.length && source[cursor] == '{') {
        val group = readBracedGroup(source, cursor) ?: break
        out.append(convertLatex(group.content))
        cursor = group.next
        groups++
    }
    return cursor
}

/**
 * 处理 `^` / `_`：常见上下标映射为 Unicode；映射不了且有花括号时退化为 `^(...)` / `_(...)`，
 * 未加花括号且映射不了的普通下划线（如 snake_case）保持原样，避免误伤正文。
 */
private fun appendScript(source: String, start: Int, out: StringBuilder, superscript: Boolean): Int {
    val arg = readScriptArgument(source, start + 1)
    if (arg == null) {
        out.append(if (superscript) '^' else '_')
        return start + 1
    }
    val content = convertLatex(arg.content).trim()
    val mapped = if (superscript) mapSuperscript(content) else mapSubscript(content)
    if (mapped != null) {
        out.append(mapped)
        return arg.next
    }
    if (arg.braced) {
        out.append(if (superscript) "^(" else "_(").append(content).append(')')
        return arg.next
    }
    out.append(if (superscript) '^' else '_')
    return start + 1
}

private fun mapSuperscript(text: String): String? {
    if (text.isEmpty()) return ""
    val out = StringBuilder(text.length)
    for (ch in text) out.append(SUPERSCRIPTS[ch] ?: return null)
    return out.toString()
}

private fun mapSubscript(text: String): String? {
    if (text.isEmpty()) return ""
    val out = StringBuilder(text.length)
    for (ch in text) out.append(SUBSCRIPTS[ch] ?: return null)
    return out.toString()
}

private val SUPERSCRIPTS: Map<Char, Char> = mapOf(
    '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
    '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
    '+' to '⁺', '-' to '⁻', '=' to '⁼', '(' to '⁽', ')' to '⁾',
    'a' to 'ᵃ', 'b' to 'ᵇ', 'c' to 'ᶜ', 'd' to 'ᵈ', 'e' to 'ᵉ', 'f' to 'ᶠ', 'g' to 'ᵍ',
    'h' to 'ʰ', 'i' to 'ⁱ', 'j' to 'ʲ', 'k' to 'ᵏ', 'l' to 'ˡ', 'm' to 'ᵐ', 'n' to 'ⁿ',
    'o' to 'ᵒ', 'p' to 'ᵖ', 'r' to 'ʳ', 's' to 'ˢ', 't' to 'ᵗ', 'u' to 'ᵘ', 'v' to 'ᵛ',
    'w' to 'ʷ', 'x' to 'ˣ', 'y' to 'ʸ', 'z' to 'ᶻ', '°' to '°', '′' to '′',
)

private val SUBSCRIPTS: Map<Char, Char> = mapOf(
    '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
    '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
    '+' to '₊', '-' to '₋', '=' to '₌', '(' to '₍', ')' to '₎',
    'a' to 'ₐ', 'e' to 'ₑ', 'h' to 'ₕ', 'i' to 'ᵢ', 'j' to 'ⱼ', 'k' to 'ₖ', 'l' to 'ₗ',
    'm' to 'ₘ', 'n' to 'ₙ', 'o' to 'ₒ', 'p' to 'ₚ', 'r' to 'ᵣ', 's' to 'ₛ', 't' to 'ₜ',
    'u' to 'ᵤ', 'v' to 'ᵥ', 'x' to 'ₓ',
)

/** 常见 LaTeX 符号/间距命令 → 可读 Unicode 或空格。未知命令走 [appendUnknownCommand]。 */
private val LATEX_SYMBOLS: Map<String, String> = mapOf(
    // 集合 / 逻辑
    "cap" to "∩", "cup" to "∪", "neg" to "¬", "lnot" to "¬",
    "land" to "∧", "wedge" to "∧", "lor" to "∨", "vee" to "∨",
    "forall" to "∀", "exists" to "∃", "nexists" to "∄",
    "emptyset" to "∅", "varnothing" to "∅",
    "in" to "∈", "notin" to "∉", "ni" to "∋",
    "subset" to "⊂", "subseteq" to "⊆", "supset" to "⊃", "supseteq" to "⊇",
    "mid" to "|", "parallel" to "∥", "perp" to "⊥", "vert" to "|", "Vert" to "‖",
    "lvert" to "|", "rvert" to "|", "lVert" to "‖", "rVert" to "‖",
    "not" to "¬",
    // 运算 / 关系
    "times" to "×", "cdot" to "·", "div" to "÷", "pm" to "±", "mp" to "∓",
    "le" to "≤", "leq" to "≤", "leqslant" to "≤",
    "ge" to "≥", "geq" to "≥", "geqslant" to "≥",
    "ne" to "≠", "neq" to "≠", "approx" to "≈", "equiv" to "≡",
    "sim" to "∼", "simeq" to "≃", "cong" to "≅",
    "propto" to "∝", "infty" to "∞", "partial" to "∂", "nabla" to "∇",
    "sum" to "Σ", "prod" to "∏", "int" to "∫", "iint" to "∬", "iiint" to "∭", "oint" to "∮",
    "lt" to "<", "gt" to ">",
    // 箭头
    "to" to "→", "rightarrow" to "→", "longrightarrow" to "→", "mapsto" to "↦",
    "leftarrow" to "←", "gets" to "←", "longleftarrow" to "←",
    "leftrightarrow" to "↔", "longleftrightarrow" to "↔",
    "Rightarrow" to "⇒", "implies" to "⇒", "Longrightarrow" to "⇒",
    "Leftarrow" to "⇐", "Longleftarrow" to "⇐",
    "Leftrightarrow" to "⇔", "iff" to "⇔", "Longleftrightarrow" to "⇔",
    "uparrow" to "↑", "downarrow" to "↓", "updownarrow" to "↕",
    // 几何 / 标点 / 特殊符号
    "angle" to "∠", "triangle" to "△", "square" to "□", "circ" to "°", "degree" to "°",
    "bullet" to "•", "star" to "⋆", "ast" to "∗",
    "dots" to "…", "ldots" to "…", "cdots" to "⋯", "vdots" to "⋮", "ddots" to "⋱",
    "therefore" to "∴", "because" to "∵",
    "langle" to "⟨", "rangle" to "⟩", "lceil" to "⌈", "rceil" to "⌉", "lfloor" to "⌊", "rfloor" to "⌋",
    "hbar" to "ℏ", "ell" to "ℓ", "Re" to "ℜ", "Im" to "ℑ", "aleph" to "ℵ", "wp" to "℘",
    // 间距
    "quad" to " ", "qquad" to " ", "enspace" to " ", "thinspace" to " ", "space" to " ",
    // 希腊字母
    "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ",
    "epsilon" to "ε", "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η",
    "theta" to "θ", "vartheta" to "ϑ", "iota" to "ι", "kappa" to "κ", "varkappa" to "ϰ",
    "lambda" to "λ", "mu" to "μ", "nu" to "ν", "xi" to "ξ", "omicron" to "ο",
    "pi" to "π", "varpi" to "ϖ", "rho" to "ρ", "varrho" to "ϱ",
    "sigma" to "σ", "varsigma" to "ς", "tau" to "τ", "upsilon" to "υ",
    "phi" to "φ", "varphi" to "ϕ", "chi" to "χ", "psi" to "ψ", "omega" to "ω",
    "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ", "Xi" to "Ξ",
    "Pi" to "Π", "Sigma" to "Σ", "Upsilon" to "Υ", "Phi" to "Φ", "Psi" to "Ψ", "Omega" to "Ω",
)

/** 只影响排版、不带可见内容的命令（`\left`/`\right` 后的括号由后续字符正常输出）。 */
private val LATEX_IGNORED_COMMANDS: Set<String> = setOf(
    "left", "right", "middle",
    "big", "Big", "bigg", "Bigg", "bigl", "bigr", "Bigl", "Bigr", "biggl", "biggr", "Biggl", "Biggr",
    "displaystyle", "textstyle", "scriptstyle", "scriptscriptstyle",
    "limits", "nolimits", "mathstrut", "strut",
    "nonumber", "notag", "allowbreak", "linebreak", "newline",
    "rm", "bf", "it", "tt", "sf", "cal", "mit",
)

/** 单参数格式命令：保留参数中的可读内容（如 `\text{且}` → `且`、`\mathbf{x}` → `x`）。 */
private val LATEX_FORMAT_COMMANDS: Set<String> = setOf(
    "text", "textrm", "textbf", "textit", "textsf", "texttt", "textnormal", "textup", "textsl", "textsc", "emph",
    "mathrm", "mathbf", "mathit", "mathsf", "mathtt", "mathcal", "mathbb", "mathfrak", "mathscr", "mathnormal",
    "operatorname", "overline", "underline", "bar", "hat", "widehat", "tilde", "widetilde", "vec",
    "dot", "ddot", "dddot", "overrightarrow", "overleftarrow", "overbrace", "underbrace", "boxed", "fbox",
    "mathop", "mathbin", "mathrel", "mathord", "mathopen", "mathclose", "mathpunct", "mathinner", "ensuremath",
    "phantom", "vphantom", "hphantom",
)
