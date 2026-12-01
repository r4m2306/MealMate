package com.ram.mealmate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** True when the current MealMateTheme is the light one (not just when the system is). */
@Composable
fun isLightTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f

/** Background of cards and bars: white in light theme, the theme surface in dark. */
@Composable
fun cardSurfaceColor(): Color = if (isLightTheme()) White else MaterialTheme.colorScheme.surface

/** Light grey page behind cards; the theme's own background in dark. */
@Composable
fun pageBackgroundColor(): Color =
    if (isLightTheme()) HomeBackgroundLight else MaterialTheme.colorScheme.background

/** Green that stays readable as text on [cardSurfaceColor] in both themes. */
@Composable
fun accentTextColor(): Color = if (isLightTheme()) SageGreenDark else SageGreen
