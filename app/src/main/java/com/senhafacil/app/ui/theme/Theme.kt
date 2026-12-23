package com.senhafacil.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class GeraSenhaExtendedColors(
    val ctaContainer: Color,
    val ctaContent: Color,
    val optionSelectedContainer: Color,
    val optionSelectedContent: Color,
    val success: Color,
    val isDark: Boolean
)

private val LocalExtendedColors = staticCompositionLocalOf {
    GeraSenhaExtendedColors(
        ctaContainer = AzimovCtaContainer,
        ctaContent = AzimovCtaContent,
        optionSelectedContainer = AzimovOptionSelectedContainer,
        optionSelectedContent = AzimovOptionSelectedContent,
        success = AzimovSuccess,
        isDark = false
    )
}

private val AzimovLightColorScheme = lightColorScheme(
    primary = AzimovAccent,
    onPrimary = Color.White,
    primaryContainer = AzimovAccent,
    onPrimaryContainer = Color.White,
    background = AzimovBackground,
    onBackground = AzimovTextPrimary,
    surface = AzimovSurface,
    onSurface = AzimovTextPrimary,
    surfaceVariant = AzimovOutline,
    onSurfaceVariant = AzimovTextSecondary,
    outline = AzimovOutline,
    outlineVariant = AzimovOutline
)

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = ObsidianAccent,
    onPrimary = Color.White,
    primaryContainer = ObsidianAccent,
    onPrimaryContainer = Color.White,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianOutline,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline
)

private val AzimovExtendedColors = GeraSenhaExtendedColors(
    ctaContainer = AzimovCtaContainer,
    ctaContent = AzimovCtaContent,
    optionSelectedContainer = AzimovOptionSelectedContainer,
    optionSelectedContent = AzimovOptionSelectedContent,
    success = AzimovSuccess,
    isDark = false
)

private val ObsidianExtendedColors = GeraSenhaExtendedColors(
    ctaContainer = ObsidianCtaContainer,
    ctaContent = ObsidianCtaContent,
    optionSelectedContainer = ObsidianOptionSelectedContainer,
    optionSelectedContent = ObsidianOptionSelectedContent,
    success = ObsidianSuccess,
    isDark = true
)

object GeraSenhaThemeTokens {
    val extendedColors: GeraSenhaExtendedColors
        @Composable get() = LocalExtendedColors.current
}

/**
 * Static, zero-allocation theme provider.
 *
 * Smooth transitions between Light (Azimov) and Dark (Obsidian) are handled at the
 * GPU layer by [ThemeTransitionContainer] so theme toggles never recompose the tree
 * frame-by-frame.
 */
@Composable
fun GeraSenhaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianDarkColorScheme else AzimovLightColorScheme
    val extendedColors = if (darkTheme) ObsidianExtendedColors else AzimovExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GeraSenhaTypography,
            shapes = GeraSenhaShapes,
            content = content
        )
    }
}
