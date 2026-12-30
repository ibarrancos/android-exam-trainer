package net.tecnoquia.android.examtrainer.ui.auth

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
fun LoginContainer(
    onLoggedIn: () -> Unit,
    onGoToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDone) {
        if (state.isDone) onLoggedIn()
    }
    LoginScreen(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submit,
        onGoToRegister = onGoToRegister,
    )
}

@Composable
fun LoginScreen(
    state: AuthFormState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onGoToRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFormLayout(title = stringResource(R.string.login_title), modifier = modifier) {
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
            hint = null,
            enabled = !state.isSubmitting,
            imeAction = ImeAction.Done,
            onValueChange = onPasswordChange,
            onDone = onSubmit,
        )
        state.failure?.let { AuthErrorText(it) }
        SubmitButton(
            text = stringResource(R.string.auth_login_submit),
            isSubmitting = state.isSubmitting,
            onClick = onSubmit,
        )
        TextButton(onClick = onGoToRegister, enabled = !state.isSubmitting) {
            Text(stringResource(R.string.login_register))
        }
    }
}
