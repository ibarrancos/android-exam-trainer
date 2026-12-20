package net.tecnoquia.android.examtrainer.ui.exams.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.common.errorMessage

@Composable
fun ExamDetailContainer(
    onStartExam: (Int) -> Unit,
    viewModel: ExamDetailViewModel = hiltViewModel(),
) {
    val exam by viewModel.exam.collectAsStateWithLifecycle()
    ExamDetailScreen(exam = exam, onStart = onStartExam, onRetry = viewModel::load)
}

@Composable
fun ExamDetailScreen(
    exam: UiState<Exam>,
    onStart: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.exam_detail_title), style = MaterialTheme.typography.headlineSmall)
        when (exam) {
            UiState.Loading -> Box(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is UiState.Error -> {
                Text(errorMessage(exam.cause), color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
            }

            is UiState.Success -> ExamInfo(exam.data, onStart)
        }
    }
}

@Composable
private fun ExamInfo(exam: Exam, onStart: (Int) -> Unit) {
    val hasQuestions = exam.questions.isNotEmpty()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InfoRow(stringResource(R.string.exam_detail_year), exam.year.toString())
            InfoRow(stringResource(R.string.exam_detail_organism), exam.organism)
            exam.type?.let { InfoRow(stringResource(R.string.exam_detail_type), it) }
            InfoRow(stringResource(R.string.exam_detail_scale), exam.scale)
            InfoRow(stringResource(R.string.exam_detail_questions), exam.questions.size.toString())
        }
    }
    if (!hasQuestions) {
        Text(stringResource(R.string.exam_detail_no_questions), color = MaterialTheme.colorScheme.error)
    }
    Button(onClick = { onStart(exam.id) }, enabled = hasQuestions) {
        Text(stringResource(R.string.exam_detail_start))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
