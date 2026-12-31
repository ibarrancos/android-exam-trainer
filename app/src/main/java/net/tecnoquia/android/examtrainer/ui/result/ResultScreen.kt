package net.tecnoquia.android.examtrainer.ui.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.domain.model.AttemptResult
import net.tecnoquia.android.examtrainer.domain.model.SyncState
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.common.errorMessage
import net.tecnoquia.android.examtrainer.ui.simulation.formatClock

@Composable
fun ResultContainer(
    onOpenStatistics: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel(),
) {
    val result by viewModel.result.collectAsStateWithLifecycle()
    ResultScreen(result = result, onOpenStatistics = onOpenStatistics)
}

@Composable
fun ResultScreen(
    result: UiState<AttemptResult>,
    onOpenStatistics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (result) {
        UiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is UiState.Error -> Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val message = if (result.cause is NoSuchElementException) {
                stringResource(R.string.result_not_found)
            } else {
                errorMessage(result.cause)
            }
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        is UiState.Success -> ResultContent(result.data, onOpenStatistics, modifier)
    }
}

@Composable
private fun ResultContent(attempt: AttemptResult, onOpenStatistics: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.exam_result_title), style = MaterialTheme.typography.headlineSmall)
        Text(attempt.title, style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.simulation_score),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = String.format(Locale.getDefault(), "%.2f", attempt.score),
                    style = MaterialTheme.typography.displayMedium,
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoRow(stringResource(R.string.result_questions), attempt.totalQuestions.toString())
                InfoRow(stringResource(R.string.result_correct), attempt.correctCount.toString())
                InfoRow(stringResource(R.string.result_wrong), attempt.wrongCount.toString())
                InfoRow(stringResource(R.string.simulation_time), formatClock(attempt.totalSeconds))
                InfoRow(
                    stringResource(R.string.simulation_average),
                    stringResource(
                        R.string.simulation_seconds,
                        String.format(Locale.getDefault(), "%.1f", attempt.averageResponseSeconds),
                    ),
                )
                InfoRow(
                    stringResource(R.string.result_date),
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                        .format(Date(attempt.finishedAt)),
                )
            }
        }
        SyncStatusText(attempt.sync)
        Button(onClick = onOpenStatistics) { Text(stringResource(R.string.exam_open_statistics)) }
    }
}

/** Dónde está el resultado: solo en el dispositivo, pendiente de enviar, enviado o rechazado. */
@Composable
private fun SyncStatusText(sync: SyncState) {
    val (text, color) = when (sync) {
        SyncState.GUEST -> R.string.result_sync_guest to MaterialTheme.colorScheme.onSurfaceVariant
        SyncState.PENDING -> R.string.result_sync_pending to MaterialTheme.colorScheme.onSurfaceVariant
        SyncState.SYNCED -> R.string.result_sync_synced to MaterialTheme.colorScheme.primary
        SyncState.REJECTED -> R.string.result_sync_rejected to MaterialTheme.colorScheme.error
    }
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = color)
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
