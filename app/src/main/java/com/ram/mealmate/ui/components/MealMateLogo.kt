package com.ram.mealmate.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R

/** The MealMate logo, cut to a circle because its image has an opaque white background. */
@Composable
fun MealMateLogo(modifier: Modifier = Modifier, size: Dp = 96.dp) {
    Image(
        painter = painterResource(R.drawable.logo_mealmate),
        contentDescription = stringResource(R.string.cd_logo),
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size).clip(CircleShape),
    )
}
