package net.tecnoquia.android.examtrainer.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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
import net.tecnoquia.android.examtrainer.domain.model.AttemptSummary
import net.tecnoquia.android.examtrainer.domain.model.Statistics
import net.tecnoquia.android.examtrainer.domain.model.TopicStats
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.common.errorMessage

@Composable
fun StatisticsContainer(
    isWide: Boolean,
    onOpenAttempt: (attemptId: String) -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StatisticsScreen(state = state, isWide = isWide, onOpenAttempt = onOpenAttempt)
}

@Composable
fun StatisticsScreen(
    state: UiState<Statistics>,
    isWide: Boolean,
    onOpenAttempt: (attemptId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        UiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is UiState.Error -> Text(
            text = errorMessage(state.cause),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier.padding(24.dp),
        )

        is UiState.Success -> if (state.data.isEmpty) {
            Text(
                text = stringResource(R.string.statistics_empty),
                modifier = modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        } else {
            StatisticsContent(state.data, isWide, onOpenAttempt, modifier)
        }
    }
}

@Composable
private fun StatisticsContent(
    data: Statistics,
    isWide: Boolean,
    onOpenAttempt: (attemptId: String) -> Unit,
    modifier: Modifier,
) {
    val spacing = Arrangement.spacedBy(16.dp)
    if (isWide) {
        // Ventana ancha: resumen y gráficos a la izquierda, histórico a la derecha. Cada
        // columna es una lista con su propio scroll.
        Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = spacing,
            ) { overviewItems(data) }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = spacing,
            ) { historyItems(data, onOpenAttempt) }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = spacing,
        ) {
            overviewItems(data)
            historyItems(data, onOpenAttempt)
        }
    }
}

/** Título, resumen y gráficos. */
private fun LazyListScope.overviewItems(data: Statistics) {
    item {
        Text(stringResource(R.string.statistics_title), style = MaterialTheme.typography.headlineSmall)
    }
    item { SummaryCard(data.summary) }
    item {
        SectionCard(stringResource(R.string.statistics_evolution)) {
            // La lista llega del más reciente al más antiguo; el gráfico va en orden cronológico.
            ScoreLineChart(scores = data.attempts.reversed().map { it.score })
        }
    }
    if (data.topicsWithMostErrors.isNotEmpty()) {
        item { TopicsCard(data.topicsWithMostErrors) }
    }
}

/** Histórico de intentos. */
private fun LazyListScope.historyItems(
    data: Statistics,
    onOpenAttempt: (attemptId: String) -> Unit,
) {
    item {
        Text(stringResource(R.string.statistics_history), style = MaterialTheme.typography.titleMedium)
    }
    items(data.attempts, key = { it.id }) { attempt ->
        AttemptRow(attempt, onClick = { onOpenAttempt(attempt.id) })
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun SummaryCard(summary: AttemptSummary) {
    SectionCard(stringResource(R.string.statistics_summary)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SummaryItem(stringResource(R.string.statistics_attempts), summary.attempts.toString())
            SummaryItem(stringResource(R.string.statistics_average_score), formatScore(summary.averageScore))
            SummaryItem(stringResource(R.string.statistics_best_score), formatScore(summary.bestScore))
            SummaryItem(
                stringResource(R.string.statistics_average_time),
                stringResource(R.string.simulation_seconds, formatSeconds(summary.averageResponseSeconds)),
            )
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TopicsCard(topics: List<TopicStats>) {
    SectionCard(stringResource(R.string.statistics_topics)) {
        HorizontalBarChart(
            items = topics.map {
                BarItem(
                    label = it.topic,
                    detail = stringResource(
                        R.string.statistics_topic_detail,
                        it.wrongCount,
                        it.answered,
                        formatSeconds(it.averageResponseSeconds),
                    ),
                    value = it.wrongCount,
                )
            },
        )
    }
}

@Composable
private fun AttemptRow(attempt: AttemptResult, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(attempt.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                        .format(Date(attempt.finishedAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.statistics_history_item,
                        attempt.correctCount,
                        attempt.wrongCount,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(formatScore(attempt.score), style = MaterialTheme.typography.headlineSmall)
        }
    }
}

private fun formatScore(value: Double): String = String.format(Locale.getDefault(), "%.2f", value)

private fun formatSeconds(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)
