package net.tecnoquia.android.examtrainer.ui.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import net.tecnoquia.android.examtrainer.domain.AttemptRepository
import net.tecnoquia.android.examtrainer.domain.model.AttemptResult
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.navigation.ExamResultRoute

/**
 * Lee de Room el intento cuyo `id` llega como argumento de navegación y sigue sus cambios: así
 * el estado de sincronización se actualiza solo cuando el envío al servidor termina.
 */
@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: AttemptRepository,
) : ViewModel() {

    private val attemptId = savedStateHandle.toRoute<ExamResultRoute>().attemptId

    val result: StateFlow<UiState<AttemptResult>> = repository.observeAttempt(attemptId)
        .map<AttemptResult?, UiState<AttemptResult>> { attempt ->
            if (attempt != null) {
                UiState.Success(attempt)
            } else {
                UiState.Error(NoSuchElementException("Intento $attemptId no encontrado"))
            }
        }
        .catch { emit(UiState.Error(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
}
