package net.tecnoquia.android.examtrainer.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.SessionRepository

/** Qué muestran las pantallas sobre la sesión. `Loading` evita que el nombre "salte" al abrir. */
sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object Guest : SessionUiState
    data class SignedIn(val username: String) : SessionUiState
}

/**
 * Expone la sesión actual a las pantallas que la muestran (Home y Ajustes) y cierra la sesión.
 * El token nunca sale de aquí: la interfaz solo recibe el nombre de usuario.
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val sessions: SessionRepository,
) : ViewModel() {

    val state: StateFlow<SessionUiState> = sessions.session
        .map<_, SessionUiState> { session ->
            if (session == null) SessionUiState.Guest else SessionUiState.SignedIn(session.username)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionUiState.Loading)

    /** Cierra la sesión. Los datos del dispositivo no se tocan: siguen siendo del usuario. */
    fun logout() {
        viewModelScope.launch { sessions.end() }
    }
}
