package net.tecnoquia.android.examtrainer.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import net.tecnoquia.android.examtrainer.domain.StatisticsRepository
import net.tecnoquia.android.examtrainer.domain.model.Statistics
import net.tecnoquia.android.examtrainer.ui.common.UiState

/**
 * Convierte el `Flow` de estadísticas de Room en un `StateFlow` para la pantalla.
 * `WhileSubscribed(5_000)` mantiene la consulta viva 5 s tras salir de la pantalla, de modo
 * que un giro no la reinicia, y la detiene si la pantalla se queda en segundo plano.
 */
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    repository: StatisticsRepository,
) : ViewModel() {

    val state: StateFlow<UiState<Statistics>> = repository.observeStatistics()
        .map<Statistics, UiState<Statistics>> { UiState.Success(it) }
        .catch { emit(UiState.Error(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
}
