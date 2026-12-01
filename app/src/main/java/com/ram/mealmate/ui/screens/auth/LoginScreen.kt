package com.ram.mealmate.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.LabeledCheckbox
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.components.MealMateLogo
import com.ram.mealmate.ui.components.MealMateTextField
import com.ram.mealmate.ui.components.OrDivider
import com.ram.mealmate.ui.components.PrimaryOutlinedButton
import com.ram.mealmate.ui.components.SocialButtonsRow
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.accentTextColor

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUpClick: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnLoginSuccess by rememberUpdatedState(onLoginSuccess)
    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) currentOnLoginSuccess()
    }
    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onRememberMeChange = viewModel::onRememberMeChange,
        onContinueAsSaved = viewModel::onContinueAsSaved,
        onForgetSaved = viewModel::onForgetSaved,
        onLoginClick = viewModel::submit,
        onForgotPasswordClick = viewModel::onForgotPasswordClick,
        onFacebookClick = { /* TODO: Facebook sign-in */ },
        onEmailClick = { /* TODO: Email link sign-in */ },
        onSignUpClick = onSignUpClick,
    )
    state.resetPassword?.let { reset ->
        ForgotPasswordDialog(
            state = reset,
            onEmailChange = viewModel::onResetEmailChange,
            onSend = viewModel::sendPasswordReset,
            onDismiss = viewModel::onDismissResetDialog,
        )
    }
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onContinueAsSaved: () -> Unit,
    onForgetSaved: () -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onEmailClick: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))
        MealMateLogo(size = 96.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.login_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (state.savedEmail != null) {
            Spacer(Modifier.height(24.dp))
            SavedAccountCard(
                email = state.savedEmail,
                onContinue = onContinueAsSaved,
                onForget = onForgetSaved,
            )
        }

        Spacer(Modifier.height(if (state.savedEmail != null) 20.dp else 32.dp))
        MealMateTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.label_email),
            placeholder = stringResource(R.string.hint_email),
            errorText = state.emailError?.let { stringResource(it) },
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(16.dp))
        MealMateTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.label_password),
            placeholder = stringResource(R.string.hint_password),
            errorText = state.passwordError?.let { stringResource(it) },
            isPassword = true,
            passwordVisible = state.passwordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
                onLoginClick()
            }),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LabeledCheckbox(
                text = stringResource(R.string.remember_me),
                checked = state.rememberMe,
                onCheckedChange = onRememberMeChange,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onForgotPasswordClick) {
                Text(
                    text = stringResource(R.string.forgot_password),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        state.errorMessage?.let {
            FormErrorBanner(message = stringResource(it))
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
        PrimaryOutlinedButton(
            text = stringResource(R.string.login_button),
            onClick = onLoginClick,
            isLoading = state.isLoading,
        )

        Spacer(Modifier.height(28.dp))
        OrDivider(text = stringResource(R.string.or_continue_with))
        Spacer(Modifier.height(20.dp))
        SocialButtonsRow(
            onFacebookClick = onFacebookClick,
            onEmailClick = onEmailClick,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(32.dp))
        SignUpPrompt(onSignUpClick = onSignUpClick)
    }
}

/** Tap to log in with the remembered account; the X forgets it. */
@Composable
private fun SavedAccountCard(email: String, onContinue: () -> Unit, onForget: () -> Unit) {
    MealMateCard(modifier = Modifier.fillMaxWidth(), contentPadding = 0.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(role = Role.Button, onClick = onContinue)
                    .heightIn(min = 64.dp)
                    .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = accentTextColor())
                Column(Modifier.padding(start = 12.dp)) {
                    Text(
                        text = stringResource(R.string.login_continue_as),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onForget) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.cd_forget_account),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SignUpPrompt(onSignUpClick: () -> Unit) {
    val prompt = stringResource(R.string.no_account_prompt)
    val link = stringResource(R.string.sign_up_link)
    val text = buildAnnotatedString {
        append(prompt)
        withLink(
            LinkAnnotation.Clickable(
                tag = "sign_up",
                styles = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)),
                linkInteractionListener = { onSignUpClick() },
            )
        ) { append(link) }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginPreview() {
    MealMateTheme(darkTheme = false) {
        LoginContent(
            state = LoginUiState(),
            onEmailChange = {}, onPasswordChange = {}, onTogglePasswordVisibility = {},
            onRememberMeChange = {}, onContinueAsSaved = {}, onForgetSaved = {},
            onLoginClick = {}, onForgotPasswordClick = {}, onFacebookClick = {},
            onEmailClick = {}, onSignUpClick = {},
        )
    }
}

@Preview(name = "Login – errors", showBackground = true, showSystemUi = true)
@Composable
private fun LoginErrorsPreview() {
    MealMateTheme(darkTheme = false) {
        LoginContent(
            state = LoginUiState(email = "ram@", password = "123", submitAttempted = true),
            onEmailChange = {}, onPasswordChange = {}, onTogglePasswordVisibility = {},
            onRememberMeChange = {}, onContinueAsSaved = {}, onForgetSaved = {},
            onLoginClick = {}, onForgotPasswordClick = {}, onFacebookClick = {},
            onEmailClick = {}, onSignUpClick = {},
        )
    }
}

@Preview(name = "Login – remembered account", showBackground = true, showSystemUi = true)
@Composable
private fun LoginSavedPreview() {
    MealMateTheme(darkTheme = true) {
        LoginContent(
            state = LoginUiState(savedEmail = "foodie@example.com"),
            onEmailChange = {}, onPasswordChange = {}, onTogglePasswordVisibility = {},
            onRememberMeChange = {}, onContinueAsSaved = {}, onForgetSaved = {},
            onLoginClick = {}, onForgotPasswordClick = {}, onFacebookClick = {},
            onEmailClick = {}, onSignUpClick = {},
        )
    }
}
