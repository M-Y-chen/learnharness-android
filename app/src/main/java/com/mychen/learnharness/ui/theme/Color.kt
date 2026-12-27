package com.mychen.learnharness.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val BrandIndigo = Color(0xFF4F46E5)
val BrandViolet = Color(0xFF7C3AED)
val BrandAmber = Color(0xFFFBBF24)

val LightColors = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E1FF),
    onPrimaryContainer = Color(0xFF1B1566),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF063B36),
    tertiary = Color(0xFF9A5B00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0D6),
    onTertiaryContainer = Color(0xFF4A2B00),
    background = Color(0xFFFEFBFF),
    onBackground = Color(0xFF1B1B21),
    surface = Color(0xFFFEFBFF),
    onSurface = Color(0xFF1B1B21),
    surfaceVariant = Color(0xFFE7E1EC),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F4FB),
    surfaceContainer = Color(0xFFF3EEF7),
    surfaceContainerHigh = Color(0xFFEDE8F2),
    surfaceContainerHighest = Color(0xFFE7E2EE),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Color(0xFF303036),
    inverseOnSurface = Color(0xFFF3EFF4),
    inversePrimary = Color(0xFFC0C1FF),
    scrim = Color(0xFF000000),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFC0C1FF),
    onPrimary = Color(0xFF1F1A78),
    primaryContainer = Color(0xFF3A34A0),
    onPrimaryContainer = Color(0xFFE3E0FF),
    secondary = Color(0xFF7DD3C7),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF0F4F49),
    onSecondaryContainer = Color(0xFFB2F0E8),
    tertiary = Color(0xFFF7BD6B),
    onTertiary = Color(0xFF4A2B00),
    tertiaryContainer = Color(0xFF5F3D00),
    onTertiaryContainer = Color(0xFFFFDFB5),
    background = Color(0xFF131218),
    onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF131218),
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF2B2930),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainerLowest = Color(0xFF0E0D12),
    surfaceContainerLow = Color(0xFF1B1A20),
    surfaceContainer = Color(0xFF1F1E24),
    surfaceContainerHigh = Color(0xFF2A2930),
    surfaceContainerHighest = Color(0xFF35333B),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    inverseSurface = Color(0xFFE6E1E9),
    inverseOnSurface = Color(0xFF303036),
    inversePrimary = BrandIndigo,
    scrim = Color(0xFF000000),
)

/** Markdown（Markwon）主题色，随深浅色切换。 */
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

/** 品牌扩展语义色：判题对错、渐变等。 */
@Immutable
data class LearnExtendedColors(
    val correct: Color,
    val correctContainer: Color,
    val onCorrectContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color,
    val brandGradient: List<Color>,
    val markdown: MarkdownPalette,
)

val LightExtendedColors = LearnExtendedColors(
    correct = Color(0xFF15803D),
    correctContainer = Color(0xFFDCFCE7),
    onCorrectContainer = Color(0xFF14532D),
    wrong = Color(0xFFB3261E),
    wrongContainer = Color(0xFFFCE8E6),
    onWrongContainer = Color(0xFF5F1510),
    brandGradient = listOf(BrandIndigo, BrandViolet),
    markdown = MarkdownPalette(
        text = Color(0xFF1B1B21),
        secondaryText = Color(0xFF5F5B6B),
        link = BrandIndigo,
        codeText = Color(0xFF1B1B21),
        codeBackground = Color(0xFFF0EDF7),
        blockQuote = BrandIndigo,
        divider = Color(0xFFCAC4D0),
        tableBorder = Color(0xFFCAC4D0),
        tableHeader = Color(0xFFEDE8F5),
    ),
)

val DarkExtendedColors = LearnExtendedColors(
    correct = Color(0xFF4ADE80),
    correctContainer = Color(0xFF14532D),
    onCorrectContainer = Color(0xFFBBF7D0),
    wrong = Color(0xFFF87171),
    wrongContainer = Color(0xFF4C1D1B),
    onWrongContainer = Color(0xFFFECACA),
    brandGradient = listOf(Color(0xFF818CF8), Color(0xFFA78BFA)),
    markdown = MarkdownPalette(
        text = Color(0xFFE6E1E9),
        secondaryText = Color(0xFFCAC4D0),
        link = Color(0xFFC0C1FF),
        codeText = Color(0xFFE6E1E9),
        codeBackground = Color(0xFF26242D),
        blockQuote = Color(0xFFC0C1FF),
        divider = Color(0xFF49454F),
        tableBorder = Color(0xFF49454F),
        tableHeader = Color(0xFF2B2930),
    ),
)
