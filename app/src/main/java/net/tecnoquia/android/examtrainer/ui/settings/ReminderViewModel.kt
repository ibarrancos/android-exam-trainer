package net.tecnoquia.android.examtrainer.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.ReminderRepository
import net.tecnoquia.android.examtrainer.domain.model.ReminderConfig

/**
 * Expone la configuración del recordatorio y la modifica. La petición del permiso no pasa por
 * aquí: depende de la `Activity`, así que la hace la pantalla y el ViewModel solo recibe el
 * resultado ya decidido (`setEnabled(true)` únicamente si hay permiso).
 */
@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val repository: ReminderRepository,
) : ViewModel() {

    /** `null` mientras se lee de Room, para no mostrar un interruptor apagado que luego cambia. */
    val config: StateFlow<ReminderConfig?> = repository.config
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }

    fun setTime(hour: Int, minute: Int) = update { it.copy(hour = hour, minute = minute) }

    private fun update(transform: (ReminderConfig) -> ReminderConfig) {
        viewModelScope.launch {
            repository.setConfig(transform(repository.config.first()))
        }
    }
}
