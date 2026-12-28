package net.tecnoquia.android.examtrainer.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.SettingsRepository
import net.tecnoquia.android.examtrainer.domain.model.ThemeMode

/**
 * Expone el tema elegido y permite cambiarlo. Lo usan la raíz de la app (para aplicarlo) y
 * Ajustes (para elegirlo); ambos leen el mismo valor de Room, así que siempre coinciden.
 */
@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {

    /** `null` mientras se lee de Room, para no mostrar un tema que luego cambia. */
    val themeMode: StateFlow<ThemeMode?> = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }
}
