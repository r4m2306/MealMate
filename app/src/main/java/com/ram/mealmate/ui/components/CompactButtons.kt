package com.ram.mealmate.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.accentTextColor

private val CompactPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)

/** PrimaryOutlinedButton's look with tighter padding, so two fit side by side. */
@Composable
fun CompactOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, SageGreen.copy(alpha = if (enabled) 1f else 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = accentTextColor()),
        contentPadding = CompactPadding,
    ) {
        CompactLabel(text)
    }
}

/** Filled sage-green partner of [CompactOutlinedButton], for the main action. */
@Composable
fun CompactFilledButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = Charcoal),
        contentPadding = CompactPadding,
    ) {
        CompactLabel(text)
    }
}

@Composable
private fun CompactLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
}
