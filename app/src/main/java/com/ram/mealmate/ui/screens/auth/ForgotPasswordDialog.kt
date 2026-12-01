package com.ram.mealmate.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.ui.components.MealMateTextField

/** Asks for an email and sends a Firebase password-reset link to it. */
@Composable
fun ForgotPasswordDialog(
    state: ResetPasswordState,
    onEmailChange: (String) -> Unit,
    onSend: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!state.isSending) onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        title = { Text(stringResource(R.string.reset_title), fontWeight = FontWeight.Bold) },
        text = {
            if (state.emailSent) {
                Text(
                    text = stringResource(R.string.reset_sent, state.email.trim()),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Column {
                    Text(
                        text = stringResource(R.string.reset_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    MealMateTextField(
                        value = state.email,
                        onValueChange = onEmailChange,
                        label = stringResource(R.string.label_email),
                        placeholder = stringResource(R.string.hint_email),
                        errorText = state.errorMessage?.let { stringResource(it) },
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Send,
                        keyboardActions = KeyboardActions(onSend = { onSend() }),
                    )
                }
            }
        },
        confirmButton = {
            if (state.emailSent) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_ok), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onSend, enabled = !state.isSending) {
                    if (state.isSending) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.reset_send), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = if (state.emailSent) null else {
            {
                TextButton(onClick = onDismiss, enabled = !state.isSending) {
                    Text(stringResource(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
    )
}
