package net.tecnoquia.android.examtrainer.ui.exams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.model.ExamSummary
import net.tecnoquia.android.examtrainer.domain.model.YearFacet
import net.tecnoquia.android.examtrainer.ui.common.UiState

/**
 * Estado de la selección guiada. El paso actual se deduce de lo elegido:
 * sin año → paso 1; con año y sin organismo → paso 2; con ambos → paso 3.
 */
data class ExamSelectionUiState(
    val facets: UiState<List<YearFacet>> = UiState.Loading,
    val selectedYear: Int? = null,
    val selectedOrganism: String? = null,
    val exams: UiState<List<ExamSummary>> = UiState.Loading,
)

@HiltViewModel
class ExamSelectionViewModel @Inject constructor(
    private val repository: QuizRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExamSelectionUiState())
    val uiState: StateFlow<ExamSelectionUiState> = _uiState.asStateFlow()

    init {
        loadFacets()
    }

    fun loadFacets() {
        viewModelScope.launch {
            _uiState.update { it.copy(facets = UiState.Loading) }
            val result = repository.getExamFacets()
            _uiState.update {
                it.copy(
                    facets = result.fold(
                        onSuccess = { facets -> UiState.Success(facets) },
                        onFailure = { error -> UiState.Error(error) },
                    ),
                )
            }
        }
    }

    fun onYearSelected(year: Int) {
        _uiState.update { it.copy(selectedYear = year, selectedOrganism = null) }
    }

    fun onOrganismSelected(organism: String) {
        _uiState.update { it.copy(selectedOrganism = organism) }
        loadExams()
    }

    fun loadExams() {
        val state = _uiState.value
        val year = state.selectedYear ?: return
        val organism = state.selectedOrganism ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(exams = UiState.Loading) }
            val result = repository.getExamSummaries(year, organism)
            _uiState.update {
                // Si el usuario cambió de paso mientras cargaba, se descarta esta respuesta.
                if (it.selectedYear != year || it.selectedOrganism != organism) {
                    it
                } else {
                    it.copy(
                        exams = result.fold(
                            onSuccess = { list -> UiState.Success(list) },
                            onFailure = { error -> UiState.Error(error) },
                        ),
                    )
                }
            }
        }
    }

    /** Vuelve un paso atrás. Devuelve `false` si ya estaba en el primero. */
    fun onBack(): Boolean {
        val state = _uiState.value
        return when {
            state.selectedOrganism != null -> {
                _uiState.update { it.copy(selectedOrganism = null) }
                true
            }
            state.selectedYear != null -> {
                _uiState.update { it.copy(selectedYear = null) }
                true
            }
            else -> false
        }
    }
}
