package com.mychen.learnharness.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalLearnColors = staticCompositionLocalOf { LightExtendedColors }
val LocalMarkdownPalette = staticCompositionLocalOf { LightExtendedColors.markdown }

@Composable
fun LearnHarnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors
    CompositionLocalProvider(
        LocalLearnColors provides extended,
        LocalMarkdownPalette provides extended.markdown,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LearnTypography,
            content = content,
        )
    }
}
