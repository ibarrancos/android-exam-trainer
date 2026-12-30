package net.tecnoquia.android.examtrainer.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.domain.AuthRepository
import net.tecnoquia.android.examtrainer.domain.SessionRepository

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val sessions: SessionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthFormState())
    val state: StateFlow<AuthFormState> = _state.asStateFlow()

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value, usernameError = null, failure = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, failure = null) }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return
        val usernameError = AuthValidation.usernameError(current.username)
        val passwordError = AuthValidation.passwordError(current.password)
        if (usernameError != null || passwordError != null) {
            _state.update { it.copy(usernameError = usernameError, passwordError = passwordError) }
            return
        }

        _state.update { it.copy(isSubmitting = true, failure = null) }
        viewModelScope.launch {
            auth.login(current.username, current.password).fold(
                onSuccess = { session ->
                    sessions.start(session)
                    // La contraseña no debe seguir en memoria más de lo necesario.
                    _state.update { it.copy(password = "", isSubmitting = false, isDone = true) }
                },
                onFailure = { error ->
                    _state.update { it.copy(isSubmitting = false, failure = error) }
                },
            )
        }
    }
}
