package net.tecnoquia.android.examtrainer.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.SettingsRepository

data class SettingsUiState(
    val url: String = "",
    val isInvalid: Boolean = false,
    val isSaved: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(url = settings.getBackendUrl()) }
        }
    }

    fun onUrlChange(text: String) {
        _uiState.update { it.copy(url = text, isInvalid = false, isSaved = false) }
    }

    fun save() {
        viewModelScope.launch {
            val result = settings.setBackendUrl(_uiState.value.url)
            _uiState.update {
                if (result.isSuccess) {
                    // Se muestra la URL ya normalizada, tal y como quedó guardada.
                    it.copy(url = settings.getBackendUrl(), isInvalid = false, isSaved = true)
                } else {
                    it.copy(isInvalid = true, isSaved = false)
                }
            }
        }
    }

    fun reset() {
        viewModelScope.launch {
            settings.resetBackendUrl()
            _uiState.value = SettingsUiState(url = settings.getBackendUrl(), isSaved = true)
        }
    }
}
