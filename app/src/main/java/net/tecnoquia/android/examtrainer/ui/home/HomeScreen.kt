package net.tecnoquia.android.examtrainer.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.ui.auth.SessionUiState
import net.tecnoquia.android.examtrainer.ui.theme.ExamTrainerTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    session: SessionUiState = SessionUiState.Guest,
    onSelectExam: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.home_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onSelectExam) {
            Text(text = stringResource(R.string.home_select_exam))
        }
        when (session) {
            // Mientras se lee la sesión no se muestra nada, para que el botón no parpadee.
            SessionUiState.Loading -> Unit
            SessionUiState.Guest -> TextButton(onClick = onLogin) {
                Text(text = stringResource(R.string.home_login))
            }
            is SessionUiState.SignedIn -> Text(
                text = stringResource(R.string.home_greeting, session.username),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ExamTrainerTheme {
        HomeScreen()
    }
}
