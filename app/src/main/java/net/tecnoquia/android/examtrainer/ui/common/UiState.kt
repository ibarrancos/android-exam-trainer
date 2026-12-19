package net.tecnoquia.android.examtrainer.ui.common

/**
 * Estado explícito de una carga: la pantalla siempre está en exactamente uno de estos tres.
 * `out T` permite usar `UiState<Nothing>` en Loading y Error.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val cause: Throwable) : UiState<Nothing>
}
