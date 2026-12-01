package com.ram.mealmate.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MealMateLogo
import com.ram.mealmate.ui.components.MealMateTextField
import com.ram.mealmate.ui.components.OrDivider
import com.ram.mealmate.ui.components.PrimaryOutlinedButton
import com.ram.mealmate.ui.components.SocialButtonsRow
import com.ram.mealmate.ui.theme.BrownAccent
import com.ram.mealmate.ui.theme.MealMateTheme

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

        Spacer(Modifier.height(32.dp))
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

        TextButton(
            onClick = onForgotPasswordClick,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(
                text = stringResource(R.string.forgot_password),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

@Composable
private fun SignUpPrompt(onSignUpClick: () -> Unit) {
    val prompt = stringResource(R.string.no_account_prompt)
    val link = stringResource(R.string.sign_up_link)
    val text = buildAnnotatedString {
        append(prompt)
        withLink(
            LinkAnnotation.Clickable(
                tag = "sign_up",
                styles = TextLinkStyles(SpanStyle(color = BrownAccent, fontWeight = FontWeight.Bold)),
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
            onLoginClick = {}, onForgotPasswordClick = {}, onFacebookClick = {},
            onEmailClick = {}, onSignUpClick = {},
        )
    }
}
