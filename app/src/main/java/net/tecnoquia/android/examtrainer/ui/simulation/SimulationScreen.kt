package net.tecnoquia.android.examtrainer.ui.simulation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.domain.model.Answer
import net.tecnoquia.android.examtrainer.domain.simulation.SimulationState
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.common.errorMessage
import net.tecnoquia.android.examtrainer.ui.theme.AnswerCorrect
import net.tecnoquia.android.examtrainer.ui.theme.AnswerWrong

@Composable
fun SimulationContainer(
    isWide: Boolean,
    onShowResult: (attemptId: String) -> Unit,
    viewModel: SimulationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    SimulationScreen(
        state = state,
        saveState = saveState,
        isWide = isWide,
        onAnswer = viewModel::onAnswerSelected,
        onRetry = viewModel::load,
        onRetrySave = viewModel::saveAttempt,
        onShowResult = onShowResult,
    )
}

@Composable
fun SimulationScreen(
    state: UiState<SimulationState>,
    saveState: SaveState,
    isWide: Boolean,
    onAnswer: (Int) -> Unit,
    onRetry: () -> Unit,
    onRetrySave: () -> Unit,
    onShowResult: (attemptId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        UiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is UiState.Error -> Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(errorMessage(state.cause), color = MaterialTheme.colorScheme.error)
            Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }

        is UiState.Success -> {
            val data = state.data
            val main: @Composable () -> Unit = {
                if (data.isFinished) {
                    Finished(data, saveState, onRetrySave, onShowResult)
                } else {
                    QuestionBlock(data, onAnswer)
                }
            }
            if (isWide) {
                // Ventana ancha: métricas a la izquierda y pregunta a la derecha, para que
                // quepan sin scroll aunque la altura sea pequeña (móvil en horizontal).
                Row(
                    modifier = modifier.fillMaxSize().padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(0.35f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(data.title, style = MaterialTheme.typography.titleMedium)
                        Metrics(data, vertical = true)
                    }
                    Column(
                        modifier = Modifier.weight(0.65f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) { main() }
                }
            } else {
                Column(
                    modifier = modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(data.title, style = MaterialTheme.typography.titleMedium)
                    Metrics(data, vertical = false)
                    main()
                }
            }
        }
    }
}

@Composable
private fun Metrics(data: SimulationState, vertical: Boolean) {
    LinearProgressIndicator(
        progress = { data.progressPercent / 100f },
        modifier = Modifier.fillMaxWidth(),
    )
    val time: @Composable () -> Unit = {
        Metric(stringResource(R.string.simulation_time), formatClock(data.elapsedSeconds))
    }
    val average: @Composable () -> Unit = {
        Metric(
            stringResource(R.string.simulation_average),
            stringResource(R.string.simulation_seconds, String.format(Locale.getDefault(), "%.1f", data.averageResponseSeconds)),
        )
    }
    val completed: @Composable () -> Unit = {
        Metric(stringResource(R.string.simulation_completed), "${data.progressPercent} %")
    }
    val score: @Composable () -> Unit = {
        Metric(stringResource(R.string.simulation_score), String.format(Locale.getDefault(), "%.2f", data.score))
    }
    if (vertical) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            time(); average(); completed(); score()
        }
    } else {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            time(); average(); completed(); score()
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun QuestionBlock(data: SimulationState, onAnswer: (Int) -> Unit) {
    val question = data.currentQuestion
    Text(
        text = stringResource(R.string.simulation_question, data.currentIndex + 1, data.totalQuestions, question.text),
        style = MaterialTheme.typography.titleMedium,
    )
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(question.answers, key = { it.id }) { answer ->
            AnswerCard(
                answer = answer,
                selectedAnswerId = data.selectedAnswerId,
                onClick = { onAnswer(answer.id) },
            )
        }
    }
}

/**
 * Mientras hay feedback, la correcta se pinta en verde y la elegida errónea en rojo. Los
 * toques durante el feedback los ignora el ViewModel; no se usa `enabled = false` porque
 * Material lo pintaría con los colores de "desactivado" y taparía el feedback.
 */
@Composable
private fun AnswerCard(answer: Answer, selectedAnswerId: Int?, onClick: () -> Unit) {
    val showingFeedback = selectedAnswerId != null
    val background: Color? = when {
        !showingFeedback -> null
        answer.isCorrect -> AnswerCorrect
        answer.id == selectedAnswerId -> AnswerWrong
        else -> null
    }
    val colors = if (background != null) {
        CardDefaults.cardColors(containerColor = background, contentColor = Color.White)
    } else {
        CardDefaults.cardColors()
    }
    Card(
        onClick = onClick,
        colors = colors,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(answer.text, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Finished(
    data: SimulationState,
    saveState: SaveState,
    onRetrySave: () -> Unit,
    onShowResult: (attemptId: String) -> Unit,
) {
    Text(stringResource(R.string.simulation_finished), style = MaterialTheme.typography.headlineSmall)
    Text(stringResource(R.string.simulation_summary_correct, data.correctCount))
    Text(stringResource(R.string.simulation_summary_wrong, data.wrongCount))
    when (saveState) {
        SaveState.Idle, SaveState.Saving -> CircularProgressIndicator()
        is SaveState.Saved -> Button(onClick = { onShowResult(saveState.attemptId) }) {
            Text(stringResource(R.string.exam_show_result))
        }
        is SaveState.Failed -> {
            Text(stringResource(R.string.simulation_save_error), color = MaterialTheme.colorScheme.error)
            Button(onClick = onRetrySave) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

internal fun formatClock(totalSeconds: Long): String =
    String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
