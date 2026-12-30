package net.tecnoquia.android.examtrainer.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.ui.auth.SessionUiState
import net.tecnoquia.android.examtrainer.ui.auth.SessionViewModel

/** Estado de la sesión en Ajustes: iniciar sesión como invitado, o ver el usuario y cerrarla. */
@Composable
fun AccountSection(
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Mientras se lee de Room no se muestra nada: así no parpadea "invitado" para quien ya
    // tiene sesión.
    if (state == SessionUiState.Loading) return

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.account_title), style = MaterialTheme.typography.titleMedium)
        when (val current = state) {
            is SessionUiState.SignedIn -> {
                Text(stringResource(R.string.account_signed_in_as, current.username))
                OutlinedButton(onClick = viewModel::logout) {
                    Text(stringResource(R.string.account_logout))
                }
            }

            else -> {
                Text(stringResource(R.string.account_guest))
                Button(onClick = onLogin) { Text(stringResource(R.string.login_title)) }
            }
        }
    }
}
