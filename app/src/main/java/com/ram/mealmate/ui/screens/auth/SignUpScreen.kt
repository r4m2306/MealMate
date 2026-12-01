package com.ram.mealmate.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    viewModel: SignUpViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnSignUpSuccess by rememberUpdatedState(onSignUpSuccess)
    LaunchedEffect(state.signedUp) {
        if (state.signedUp) currentOnSignUpSuccess()
    }
    SignUpContent(
        state = state,
        onFullNameChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTermsCheckedChange = viewModel::onTermsCheckedChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onToggleConfirmPasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
        onSignUpClick = viewModel::submit,
        onFacebookClick = { /* TODO: Facebook sign-up */ },
        onEmailClick = { /* TODO: Email link sign-up */ },
    )
}

@Composable
fun SignUpContent(
    state: SignUpUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTermsCheckedChange: (Boolean) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSignUpClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onEmailClick: () -> Unit,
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
        MealMateLogo(size = 80.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.signup_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.signup_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(28.dp))
        MealMateTextField(
            value = state.fullName,
            onValueChange = onFullNameChange,
            label = stringResource(R.string.label_full_name),
            placeholder = stringResource(R.string.hint_full_name),
            errorText = state.fullNameError?.let { stringResource(it) },
        )
        Spacer(Modifier.height(14.dp))
        MealMateTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.label_email_short),
            placeholder = stringResource(R.string.hint_email),
            errorText = state.emailError?.let { stringResource(it) },
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(14.dp))
        MealMateTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.label_password),
            placeholder = stringResource(R.string.hint_password),
            errorText = state.passwordError?.let { stringResource(it) },
            isPassword = true,
            passwordVisible = state.passwordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
        )
        Spacer(Modifier.height(14.dp))
        MealMateTextField(
            value = state.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = stringResource(R.string.label_confirm_password),
            placeholder = stringResource(R.string.hint_confirm_password),
            errorText = state.confirmPasswordError?.let { stringResource(it) },
            isPassword = true,
            passwordVisible = state.confirmPasswordVisible,
            onTogglePasswordVisibility = onToggleConfirmPasswordVisibility,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        )

        Spacer(Modifier.height(12.dp))
        TermsCheckbox(
            checked = state.termsAccepted,
            onCheckedChange = onTermsCheckedChange,
            errorText = state.termsError?.let { stringResource(it) },
        )

        Spacer(Modifier.height(16.dp))
        state.errorMessage?.let {
            FormErrorBanner(message = stringResource(it))
            Spacer(Modifier.height(12.dp))
        }
        PrimaryOutlinedButton(
            text = stringResource(R.string.signup_button),
            onClick = onSignUpClick,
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
    }
}

@Composable
private fun TermsCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    errorText: String?,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Checkbox),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null, // handled by the row so the label is tappable too
                colors = CheckboxDefaults.colors(checkedColor = SageGreen),
            )
            Text(
                text = stringResource(R.string.terms_agreement),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignUpPreview() {
    MealMateTheme(darkTheme = false) {
        SignUpContent(
            state = SignUpUiState(),
            onFullNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onConfirmPasswordChange = {}, onTermsCheckedChange = {},
            onTogglePasswordVisibility = {}, onToggleConfirmPasswordVisibility = {},
            onSignUpClick = {}, onFacebookClick = {}, onEmailClick = {},
        )
    }
}

@Preview(name = "Sign up – errors", showBackground = true, showSystemUi = true)
@Composable
private fun SignUpErrorsPreview() {
    MealMateTheme(darkTheme = false) {
        SignUpContent(
            state = SignUpUiState(
                fullName = "", email = "ram@mail", password = "1234567",
                confirmPassword = "123", submitAttempted = true,
            ),
            onFullNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onConfirmPasswordChange = {}, onTermsCheckedChange = {},
            onTogglePasswordVisibility = {}, onToggleConfirmPasswordVisibility = {},
            onSignUpClick = {}, onFacebookClick = {}, onEmailClick = {},
        )
    }
}
