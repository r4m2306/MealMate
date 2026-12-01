package com.ram.mealmate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SageGreen,
    onPrimary = White,
    primaryContainer = SageGreenLight,
    onPrimaryContainer = Charcoal,
    secondary = BrownAccent,
    onSecondary = White,
    tertiary = BrownAccent,
    onTertiary = White,
    background = BackgroundLight,
    onBackground = Charcoal,
    surface = BackgroundLight,
    onSurface = Charcoal,
    surfaceVariant = InputFieldGrey,
    onSurfaceVariant = CharcoalMuted,
    outline = CharcoalMuted
)

private val DarkColorScheme = darkColorScheme(
    primary = SageGreen,
    onPrimary = Charcoal,
    primaryContainer = SageGreenDark,
    onPrimaryContainer = White,
    secondary = BrownAccentLight,
    onSecondary = Charcoal,
    tertiary = BrownAccentLight,
    onTertiary = Charcoal,
    background = BackgroundDark,
    onBackground = OnDark,
    surface = SurfaceDark,
    onSurface = OnDark,
    surfaceVariant = InputFieldDark,
    onSurfaceVariant = OnDark,
    outline = OnDark
)

@Composable
fun MealMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
