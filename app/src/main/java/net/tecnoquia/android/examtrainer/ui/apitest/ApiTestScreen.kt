package net.tecnoquia.android.examtrainer.ui.apitest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.IOException
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.data.repository.QuizApiException
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.Topic
import net.tecnoquia.android.examtrainer.ui.common.UiState

/** Conecta la pantalla con su ViewModel (Hilt lo crea y lo asocia al destino de navegación). */
@Composable
fun ApiTestContainer(viewModel: ApiTestViewModel = hiltViewModel()) {
    val topics by viewModel.topics.collectAsStateWithLifecycle()
    val exam by viewModel.exam.collectAsStateWithLifecycle()
    ApiTestScreen(
        topics = topics,
        exam = exam,
        onRetryTopics = viewModel::loadTopics,
        onLoadExam = viewModel::loadExam,
    )
}

/** Pantalla sin estado propio de datos: recibe el estado y emite eventos (state hoisting). */
@Composable
fun ApiTestScreen(
    topics: UiState<List<Topic>>,
    exam: UiState<Exam>?,
    onRetryTopics: () -> Unit,
    onLoadExam: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var examIdText by rememberSaveable { mutableStateOf("") }
    val examId = examIdText.toIntOrNull()?.takeIf { it > 0 }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.api_test_title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.api_test_description), style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Text(stringResource(R.string.api_test_exam_section), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = examIdText,
                onValueChange = { value -> if (value.all(Char::isDigit)) examIdText = value },
                label = { Text(stringResource(R.string.exam_id_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = { examId?.let(onLoadExam) }, enabled = examId != null) {
                Text(stringResource(R.string.api_test_load_exam))
            }
        }
        item { ExamResult(exam) }
        item {
            Text(stringResource(R.string.api_test_topics_section), style = MaterialTheme.typography.titleMedium)
        }
        when (topics) {
            UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { ErrorBlock(topics.cause, onRetryTopics) }
            is UiState.Success -> items(topics.data, key = { it.id }) { topic ->
                Text("${topic.id} · ${topic.text}", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ExamResult(exam: UiState<Exam>?) {
    when (exam) {
        null -> Unit
        UiState.Loading -> CircularProgressIndicator()
        is UiState.Error -> ErrorBlock(exam.cause, onRetry = null)
        is UiState.Success -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val data = exam.data
            Text(
                stringResource(R.string.api_test_exam_summary, data.id, data.year, data.organism),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(stringResource(R.string.api_test_exam_questions, data.questions.size))
            data.questions.firstOrNull()?.let {
                Text(stringResource(R.string.api_test_exam_first_question, it.text))
            }
        }
    }
}

@Composable
private fun ErrorBlock(cause: Throwable, onRetry: (() -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(errorMessage(cause), color = MaterialTheme.colorScheme.error)
        if (onRetry != null) {
            Button(onClick = onRetry) { Text(stringResource(R.string.api_test_retry)) }
        }
    }
}

/** Traduce la excepción técnica a un texto comprensible para el usuario. */
@Composable
private fun errorMessage(cause: Throwable): String = when (cause) {
    is QuizApiException -> stringResource(R.string.api_error_server, cause.message.orEmpty())
    is IOException -> stringResource(R.string.api_error_network)
    else -> stringResource(R.string.api_error_unknown)
}
