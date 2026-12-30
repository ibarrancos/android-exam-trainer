package net.tecnoquia.android.examtrainer.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.domain.AuthException
import net.tecnoquia.android.examtrainer.ui.common.errorMessage

/** Marco común de las pantallas de acceso: título y campos en una columna con scroll. */
@Composable
fun AuthFormLayout(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        content()
    }
}

@Composable
fun UsernameField(
    value: String,
    error: UsernameError?,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.auth_username)) },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        supportingText = {
            Text(
                when (error) {
                    UsernameError.LENGTH -> stringResource(R.string.auth_error_username_length)
                    UsernameError.CHARACTERS -> stringResource(R.string.auth_error_username_characters)
                    null -> stringResource(R.string.auth_username_hint)
                },
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun PasswordField(
    label: String,
    value: String,
    errorText: String?,
    hint: String?,
    enabled: Boolean,
    imeAction: ImeAction,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        isError = errorText != null,
        supportingText = (errorText ?: hint)?.let { text -> { Text(text) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Botón de envío: mientras se espera al servidor muestra un indicador y no se puede repetir. */
@Composable
fun SubmitButton(text: String, isSubmitting: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !isSubmitting, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        if (isSubmitting) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            Text(text)
        }
    }
}

@Composable
fun AuthErrorText(cause: Throwable) {
    Text(authErrorMessage(cause), color = MaterialTheme.colorScheme.error)
}

/** Cada error de la API de autenticación tiene su propio texto; el resto, el genérico de red. */
@Composable
private fun authErrorMessage(cause: Throwable): String = when (cause) {
    is AuthException.InvalidCredentials -> stringResource(R.string.auth_error_invalid_credentials)
    is AuthException.UsernameTaken -> stringResource(R.string.auth_error_username_taken)
    is AuthException.InvalidInput -> cause.detail ?: stringResource(R.string.auth_error_invalid_input)
    is AuthException.Unavailable -> stringResource(R.string.auth_error_unavailable)
    else -> errorMessage(cause)
}
