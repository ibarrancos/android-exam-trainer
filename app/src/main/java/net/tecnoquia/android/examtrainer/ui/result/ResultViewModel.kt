package net.tecnoquia.android.examtrainer.ui.result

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
import net.tecnoquia.android.examtrainer.domain.AttemptRepository
import net.tecnoquia.android.examtrainer.domain.model.AttemptResult
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.navigation.ExamResultRoute

/** Lee de Room el intento cuyo `id` llega como argumento de navegación. */
@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AttemptRepository,
) : ViewModel() {

    private val attemptId = savedStateHandle.toRoute<ExamResultRoute>().attemptId

    private val _result = MutableStateFlow<UiState<AttemptResult>>(UiState.Loading)
    val result: StateFlow<UiState<AttemptResult>> = _result.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _result.value = UiState.Loading
            val attempt = repository.getAttempt(attemptId)
            _result.value = if (attempt != null) {
                UiState.Success(attempt)
            } else {
                UiState.Error(NoSuchElementException("Intento $attemptId no encontrado"))
            }
        }
    }
}
