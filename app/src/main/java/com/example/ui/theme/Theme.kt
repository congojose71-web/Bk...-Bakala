package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ============================================================================
// BAKALA Modern & Premium Mobility Color Schemes
// Tech-driven blues, deep slate neutrals, amber mobility accents & crisp contrast
// ============================================================================

val BakalaDarkColorScheme = darkColorScheme(
    primary = BakalaTechBlue,
    onPrimary = Color.White,
    primaryContainer = BakalaCobalt,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = BakalaAmber,
    onSecondary = BakalaObsidian,
    secondaryContainer = BakalaAmberDark,
    onSecondaryContainer = Color.White,
    tertiary = BakalaCyan,
    onTertiary = BakalaObsidian,
    tertiaryContainer = Color(0xFF155E75),
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = BakalaObsidian,
    onBackground = BakalaTextPrimaryDark,
    surface = BakalaSurfaceDark,
    onSurface = BakalaTextPrimaryDark,
    surfaceVariant = BakalaCardDark,
    onSurfaceVariant = BakalaTextMutedDark,
    surfaceTint = BakalaTechBlueLight,
    outline = BakalaCardBorderDark,
    outlineVariant = Color(0xFF1E293B),
    error = BakalaCrimson,
    onError = Color.White,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val BakalaLightColorScheme = lightColorScheme(
    primary = BakalaTechBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = BakalaTechBlueDark,
    secondary = BakalaAmberDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = BakalaAzure,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0369A1),
    background = BakalaBackgroundLight,
    onBackground = BakalaTextPrimaryLight,
    surface = BakalaSurfaceLight,
    onSurface = BakalaTextPrimaryLight,
    surfaceVariant = BakalaCardLight,
    onSurfaceVariant = BakalaTextSecondaryLight,
    surfaceTint = BakalaTechBlue,
    outline = BakalaCardBorderLight,
    outlineVariant = Color(0xFFCBD5E1),
    error = BakalaCrimson,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = BakalaCrimsonDark
)

/**
 * BAKALA Theme Composable
 * @param darkTheme whether to render the sleek tech dark mode (default) or the clean light mode
 */
@Composable
fun BakalaTheme(
    darkTheme: Boolean = true, // Default to modern sleek tech dark palette for startup presentation
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BakalaDarkColorScheme else BakalaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * Backward compatibility alias for MyApplicationTheme
 */
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    BakalaTheme(
        darkTheme = darkTheme,
        content = content
    )
}

