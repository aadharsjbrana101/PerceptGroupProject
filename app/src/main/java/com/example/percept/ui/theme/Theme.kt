package com.example.percept.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.percept.model.DisplayThemeMode

private val OledDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = NavyDeep,
    primaryContainer = CyanSurface,
    onPrimaryContainer = CyanPrimary,
    secondary = PurplePrimary,
    onSecondary = TextPrimary,
    secondaryContainer = PurpleSurface,
    onSecondaryContainer = VioletGlow,
    tertiary = TealAccent,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardAlt,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderAccent,
    error = ErrorRed,
    onError = TextPrimary,
    errorContainer = ErrorSurface,
    onErrorContainer = ErrorRed
)

private val DeepNavyColorScheme = OledDarkColorScheme.copy(
    background = Color(0xFF0A162C),
    surface = Color(0xFF102240),
    surfaceVariant = Color(0xFF152C52),
    outline = Color(0xFF284775)
)

private val HighContrastColorScheme = OledDarkColorScheme.copy(
    primary = Color(0xFF67E8F9),
    onPrimary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0C1220),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF152036),
    onSurfaceVariant = Color(0xFFE2E8F0),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF94A3B8)
)

@Composable
fun PerceptTheme(
    displayMode: DisplayThemeMode = DisplayThemeMode.OLED_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (displayMode) {
        DisplayThemeMode.OLED_DARK -> OledDarkColorScheme
        DisplayThemeMode.DEEP_NAVY -> DeepNavyColorScheme
        DisplayThemeMode.HIGH_CONTRAST -> HighContrastColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PerceptTypography,
        content = content
    )
}
