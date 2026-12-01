package com.ram.mealmate.ui.recipe

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.ui.theme.LiveRed
import com.ram.mealmate.ui.theme.StarAmber
import com.ram.mealmate.ui.theme.cardSurfaceColor
import java.util.Locale

/** Round button that floats over a recipe image. */
@Composable
internal fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = cardSurfaceColor(),
        contentColor = tint,
        shadowElevation = 2.dp,
        modifier = modifier.size(size),
    ) {
        // Surface stretches its content, so the icon needs a layout that centers it.
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
internal fun HeartButton(saved: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    CircleIconButton(
        icon = if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
        contentDescription = stringResource(if (saved) R.string.cd_unsave_recipe else R.string.cd_save_recipe),
        onClick = onClick,
        modifier = modifier,
        size = size,
        tint = if (saved) LiveRed else MaterialTheme.colorScheme.onSurface,
    )
}

/** One star and the average, e.g. "★ 4.8". */
@Composable
internal fun RatingLabel(rating: Double, modifier: Modifier = Modifier) {
    val text = String.format(Locale.US, "%.1f", rating)
    val description = stringResource(R.string.cd_rating, text)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(2.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

/** Small icon + text, e.g. clock + "30 min". */
@Composable
internal fun IconLabel(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
