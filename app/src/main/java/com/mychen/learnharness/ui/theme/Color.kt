package com.mychen.learnharness.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * 1.9.3 起 Android 端视觉对齐 Windows 桌面版：
 * - 深色 = 桌面版 Default：底 #141414、卡片 #1c1c1c、文字 #e6e6e6、次要 #8d8d8d、边框 #434343、白色主按钮。
 * - 浅色 = 桌面版 Ivory：底 #faf9f5、卡片 #f0eee6、文字 #3d3d3a、次要 #83827d、边框 #e0ddd2、深色主按钮；
 *   陶土色 #d97757 只作极小面积的点缀（输入聚焦/焦点）。
 * 全 App 只用黑白灰 + 语义状态色，不再使用靛蓝/紫/青主色。
 * 桌面版 token 来源：F:\Study\learnharness\src\core\themes.ts（Default / Ivory）。
 */
object LearnPalette {
    // 深色（桌面 Default）
    val DarkBackground = Color(0xFF141414)
    val DarkSurface = Color(0xFF1C1C1C)
    val DarkHover = Color(0xFF2A2A2A)
    val DarkBorder = Color(0xFF434343)
    val DarkHairline = Color(0xFF333333)
    val DarkText = Color(0xFFE6E6E6)
    val DarkMuted = Color(0xFF8D8D8D)
    val DarkInk = Color(0xFF141414)

    // 浅色（桌面 Ivory）
    val LightBackground = Color(0xFFFAF9F5)
    val LightSurface = Color(0xFFF0EEE6)
    val LightHover = Color(0xFFE9E6DC)
    val LightBorder = Color(0xFFE0DDD2)
    val LightStrongBorder = Color(0xFFC9C5B8)
    val LightText = Color(0xFF3D3D3A)
    val LightMuted = Color(0xFF6B6962)
    val LightInk = Color(0xFFFAF9F5)
    val Terracotta = Color(0xFFD97757)

    // 语义状态色（对错/掌握度/警告）；其余一律中性。
    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
}

val LightColors = lightColorScheme(
    primary = LearnPalette.LightText,
    onPrimary = LearnPalette.LightInk,
    primaryContainer = Color(0xFFE9E6DC),
    onPrimaryContainer = LearnPalette.LightText,
    secondary = LearnPalette.LightMuted,
    onSecondary = LearnPalette.LightInk,
    secondaryContainer = Color(0xFFE9E6DC),
    onSecondaryContainer = LearnPalette.LightText,
    tertiary = Color(0xFFA8583A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6E3DA),
    onTertiaryContainer = Color(0xFF6B2F1B),
    background = LearnPalette.LightBackground,
    onBackground = LearnPalette.LightText,
    surface = LearnPalette.LightBackground,
    onSurface = LearnPalette.LightText,
    surfaceVariant = LearnPalette.LightSurface,
    onSurfaceVariant = LearnPalette.LightMuted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = LearnPalette.LightSurface,
    surfaceContainer = Color(0xFFF4F2EB),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFE8E5DC),
    outline = Color(0xFFA5A194),
    outlineVariant = LearnPalette.LightBorder,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = LearnPalette.LightText,
    inverseOnSurface = LearnPalette.LightInk,
    inversePrimary = Color(0xFFE6E6E6),
    scrim = Color(0xFF000000),
)

val DarkColors = darkColorScheme(
    primary = LearnPalette.DarkText,
    onPrimary = LearnPalette.DarkInk,
    primaryContainer = LearnPalette.DarkHover,
    onPrimaryContainer = LearnPalette.DarkText,
    secondary = LearnPalette.DarkMuted,
    onSecondary = LearnPalette.DarkInk,
    secondaryContainer = LearnPalette.DarkHover,
    onSecondaryContainer = LearnPalette.DarkText,
    tertiary = Color(0xFFD0D0D0),
    onTertiary = LearnPalette.DarkInk,
    tertiaryContainer = Color(0xFF333333),
    onTertiaryContainer = LearnPalette.DarkText,
    background = LearnPalette.DarkBackground,
    onBackground = LearnPalette.DarkText,
    surface = LearnPalette.DarkBackground,
    onSurface = LearnPalette.DarkText,
    surfaceVariant = LearnPalette.DarkSurface,
    onSurfaceVariant = LearnPalette.DarkMuted,
    surfaceContainerLowest = Color(0xFF101010),
    surfaceContainerLow = LearnPalette.DarkSurface,
    surfaceContainer = Color(0xFF1F1F1F),
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = LearnPalette.DarkHover,
    outline = Color(0xFF5C5C5C),
    outlineVariant = Color(0xFF3A3A3A),
    error = Color(0xFFF87171),
    onError = Color(0xFF3B0A0A),
    errorContainer = Color(0xFF4C1D1B),
    onErrorContainer = Color(0xFFFECACA),
    inverseSurface = LearnPalette.DarkText,
    inverseOnSurface = LearnPalette.DarkSurface,
    inversePrimary = LearnPalette.LightText,
    scrim = Color(0xFF000000),
)

/** Markdown（Markwon）主题色，随深浅色切换；全部中性。 */
@Immutable
data class MarkdownPalette(
    val text: Color,
    val secondaryText: Color,
    val link: Color,
    val codeText: Color,
    val codeBackground: Color,
    val blockQuote: Color,
    val divider: Color,
    val tableBorder: Color,
    val tableHeader: Color,
)

/** 品牌扩展语义色：对错、焦点与 Markdown 配色。 */
@Immutable
data class LearnExtendedColors(
    val correct: Color,
    val correctContainer: Color,
    val onCorrectContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color,
    /** 旧版紫靛渐变字段保留给历史调用；1.9.3 起为中性色（不再有紫/靛渐变）。 */
    val brandGradient: List<Color>,
    /** 输入聚焦/焦点圈：浅色用 Ivory 的陶土色，深色用灰（桌面 --ring）。 */
    val focus: Color,
    val markdown: MarkdownPalette,
)

val LightExtendedColors = LearnExtendedColors(
    correct = Color(0xFF15803D),
    correctContainer = Color(0xFFDCFCE7),
    onCorrectContainer = Color(0xFF14532D),
    wrong = Color(0xFFB3261E),
    wrongContainer = Color(0xFFFCE8E6),
    onWrongContainer = Color(0xFF5F1510),
    brandGradient = listOf(LearnPalette.LightBackground, LearnPalette.LightBackground),
    focus = LearnPalette.Terracotta,
    markdown = MarkdownPalette(
        text = LearnPalette.LightText,
        secondaryText = LearnPalette.LightMuted,
        link = LearnPalette.LightText,
        codeText = LearnPalette.LightText,
        codeBackground = Color(0xFFEAE7DE),
        blockQuote = LearnPalette.LightMuted,
        divider = LearnPalette.LightBorder,
        tableBorder = LearnPalette.LightBorder,
        tableHeader = Color(0xFFEBE8DF),
    ),
)

val DarkExtendedColors = LearnExtendedColors(
    correct = Color(0xFF4ADE80),
    correctContainer = Color(0xFF14532D),
    onCorrectContainer = Color(0xFFBBF7D0),
    wrong = Color(0xFFF87171),
    wrongContainer = Color(0xFF4C1D1B),
    onWrongContainer = Color(0xFFFECACA),
    brandGradient = listOf(LearnPalette.DarkBackground, LearnPalette.DarkBackground),
    focus = LearnPalette.DarkMuted,
    markdown = MarkdownPalette(
        text = LearnPalette.DarkText,
        secondaryText = LearnPalette.DarkMuted,
        link = LearnPalette.DarkText,
        codeText = LearnPalette.DarkText,
        codeBackground = Color(0xFF242424),
        blockQuote = LearnPalette.DarkMuted,
        divider = Color(0xFF3A3A3A),
        tableBorder = Color(0xFF3A3A3A),
        tableHeader = Color(0xFF242424),
    ),
)
