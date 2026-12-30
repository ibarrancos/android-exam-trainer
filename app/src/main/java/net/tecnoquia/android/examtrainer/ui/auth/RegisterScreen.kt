package net.tecnoquia.android.examtrainer.ui.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.tecnoquia.android.examtrainer.R

@Composable
fun RegisterContainer(
    onRegistered: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDone) {
        if (state.isDone) onRegistered()
    }
    RegisterScreen(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSubmit = viewModel::submit,
        onBackToLogin = onBackToLogin,
    )
}

@Composable
fun RegisterScreen(
    state: AuthFormState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFormLayout(title = stringResource(R.string.register_title), modifier = modifier) {
        UsernameField(
            value = state.username,
            error = state.usernameError,
            enabled = !state.isSubmitting,
            onValueChange = onUsernameChange,
        )
        PasswordField(
            label = stringResource(R.string.auth_password),
            value = state.password,
            errorText = state.passwordError?.let { stringResource(R.string.auth_error_password_length) },
            hint = stringResource(R.string.auth_password_hint),
            enabled = !state.isSubmitting,
            imeAction = ImeAction.Next,
            onValueChange = onPasswordChange,
        )
        PasswordField(
            label = stringResource(R.string.auth_confirm_password),
            value = state.confirmPassword,
            errorText = if (state.passwordMismatch) stringResource(R.string.auth_error_password_mismatch) else null,
            hint = null,
            enabled = !state.isSubmitting,
            imeAction = ImeAction.Done,
            onValueChange = onConfirmPasswordChange,
            onDone = onSubmit,
        )
        if (state.accountCreatedButLoginFailed) {
            Text(
                text = stringResource(R.string.register_created_login_failed),
                color = MaterialTheme.colorScheme.error,
            )
        }
        state.failure?.let { AuthErrorText(it) }
        SubmitButton(
            text = stringResource(R.string.auth_register_submit),
            isSubmitting = state.isSubmitting,
            onClick = onSubmit,
        )
        TextButton(onClick = onBackToLogin, enabled = !state.isSubmitting) {
            Text(stringResource(R.string.register_back_to_login))
        }
    }
}
