package com.ram.mealmate.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Facebook
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.ui.theme.MealMateTheme

/** Outlined social-login button (icon + label). Placeholder only: not wired to any provider yet. */
@Composable
fun SocialButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.Unspecified,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (iconTint == Color.Unspecified) MaterialTheme.colorScheme.onBackground else iconTint,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

private val FacebookBlue = Color(0xFF1877F2)

/** The "Facebook | Email" row shared by Login and Sign Up. */
@Composable
fun SocialButtonsRow(
    onFacebookClick: () -> Unit,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        SocialButton(
            text = stringResource(R.string.social_facebook),
            icon = Icons.Filled.Facebook,
            iconTint = FacebookBlue,
            onClick = onFacebookClick,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        SocialButton(
            text = stringResource(R.string.social_email),
            icon = Icons.Outlined.Email,
            onClick = onEmailClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SocialButtonsRowPreview() {
    MealMateTheme(darkTheme = false) {
        SocialButtonsRow(onFacebookClick = {}, onEmailClick = {}, modifier = Modifier.padding(16.dp))
    }
}
