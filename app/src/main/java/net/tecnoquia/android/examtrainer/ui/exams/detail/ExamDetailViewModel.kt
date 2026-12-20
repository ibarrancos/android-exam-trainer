package net.tecnoquia.android.examtrainer.ui.exams.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.navigation.ExamDetailRoute

/**
 * Carga la ficha del examen cuyo `id` llega como argumento de navegación.
 * `SavedStateHandle` contiene los argumentos del destino; `toRoute` los convierte
 * de nuevo en el objeto tipado `ExamDetailRoute`.
 */
@HiltViewModel
class ExamDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: QuizRepository,
) : ViewModel() {

    private val examId = savedStateHandle.toRoute<ExamDetailRoute>().examId

    private val _exam = MutableStateFlow<UiState<Exam>>(UiState.Loading)
    val exam: StateFlow<UiState<Exam>> = _exam.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _exam.value = UiState.Loading
            _exam.value = repository.getExam(examId).fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it) },
            )
        }
    }
}
