package net.tecnoquia.android.examtrainer.ui.apitest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.Topic
import net.tecnoquia.android.examtrainer.ui.common.UiState

/**
 * Estado de la pantalla de prueba de la API. El ViewModel sobrevive a rotaciones y
 * expone el estado como `StateFlow` de solo lectura.
 */
@HiltViewModel
class ApiTestViewModel @Inject constructor(
    private val repository: QuizRepository,
) : ViewModel() {

    private val _topics = MutableStateFlow<UiState<List<Topic>>>(UiState.Loading)
    val topics: StateFlow<UiState<List<Topic>>> = _topics.asStateFlow()

    /** `null` mientras el usuario todavía no ha consultado ningún examen. */
    private val _exam = MutableStateFlow<UiState<Exam>?>(null)
    val exam: StateFlow<UiState<Exam>?> = _exam.asStateFlow()

    init {
        loadTopics()
    }

    fun loadTopics() {
        viewModelScope.launch {
            _topics.value = UiState.Loading
            _topics.value = repository.getTopics().fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it) },
            )
        }
    }

    fun loadExam(id: Int) {
        viewModelScope.launch {
            _exam.value = UiState.Loading
            _exam.value = repository.getExam(id).fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it) },
            )
        }
    }
}
