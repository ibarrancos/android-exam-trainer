package net.tecnoquia.android.examtrainer.ui.exams

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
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
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.domain.model.ExamSummary
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.common.errorMessage

/** Conecta la pantalla con su ViewModel y gestiona el botón atrás del sistema. */
@Composable
fun ExamSelectionContainer(
    onOpenExam: (Int) -> Unit,
    viewModel: ExamSelectionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Mientras haya algo elegido, "atrás" retrocede un paso en vez de salir de la pantalla.
    BackHandler(enabled = state.selectedYear != null) { viewModel.onBack() }

    ExamSelectionScreen(
        state = state,
        onYearSelected = viewModel::onYearSelected,
        onOrganismSelected = viewModel::onOrganismSelected,
        onExamSelected = onOpenExam,
        onRetryFacets = viewModel::loadFacets,
        onRetryExams = viewModel::loadExams,
    )
}

@Composable
fun ExamSelectionScreen(
    state: ExamSelectionUiState,
    onYearSelected: (Int) -> Unit,
    onOrganismSelected: (String) -> Unit,
    onExamSelected: (Int) -> Unit,
    onRetryFacets: () -> Unit,
    onRetryExams: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.exam_selection_title), style = MaterialTheme.typography.headlineSmall)
        Text(stepTitle(state), style = MaterialTheme.typography.titleMedium)

        when (val facets = state.facets) {
            UiState.Loading -> Loading()
            is UiState.Error -> ErrorWithRetry(facets.cause, onRetryFacets)
            is UiState.Success -> {
                val year = state.selectedYear
                val organism = state.selectedOrganism
                when {
                    year == null -> YearGrid(facets.data.map { it.year }, onYearSelected)
                    organism == null -> OrganismList(
                        organisms = facets.data.firstOrNull { it.year == year }?.organisms.orEmpty(),
                        onSelected = onOrganismSelected,
                    )
                    else -> ExamList(state.exams, onExamSelected, onRetryExams)
                }
            }
        }
    }
}

@Composable
private fun stepTitle(state: ExamSelectionUiState): String {
    val year = state.selectedYear
    val organism = state.selectedOrganism
    return when {
        year == null -> stringResource(R.string.exam_step_year)
        organism == null -> stringResource(R.string.exam_step_organism, year)
        else -> stringResource(R.string.exam_step_exam, year, organism)
    }
}

@Composable
private fun YearGrid(years: List<Int>, onSelected: (Int) -> Unit) {
    if (years.isEmpty()) {
        Text(stringResource(R.string.exam_empty_catalog))
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        gridItems(years, key = { it }) { year ->
            Card(onClick = { onSelected(year) }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = year.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun OrganismList(organisms: List<String>, onSelected: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(organisms, key = { it }) { organism ->
            Card(modifier = Modifier.fillMaxWidth().clickable { onSelected(organism) }) {
                Text(
                    text = organism,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ExamList(
    exams: UiState<List<ExamSummary>>,
    onSelected: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    when (exams) {
        UiState.Loading -> Loading()
        is UiState.Error -> ErrorWithRetry(exams.cause, onRetry)
        is UiState.Success -> if (exams.data.isEmpty()) {
            Text(stringResource(R.string.exam_empty_list))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(exams.data, key = { it.id }) { exam ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onSelected(exam.id) }) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.exam_item_title, exam.type, exam.scale),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(R.string.exam_item_questions, exam.questionCount),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Loading() {
    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorWithRetry(cause: Throwable, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(errorMessage(cause), color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text(stringResource(R.string.api_test_retry)) }
    }
}
