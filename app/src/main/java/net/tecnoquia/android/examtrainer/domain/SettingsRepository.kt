package net.tecnoquia.android.examtrainer.domain

import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.domain.model.ThemeMode

/** Preferencias de la app guardadas en el dispositivo. */
interface SettingsRepository {

    /** URL base del backend; emite de nuevo cada vez que cambia. */
    val backendUrl: Flow<String>

    suspend fun getBackendUrl(): String

    /** Guarda la URL si es válida; si no, devuelve [InvalidBackendUrlException]. */
    suspend fun setBackendUrl(url: String): Result<Unit>

    /** Borra la URL guardada para volver al valor por defecto. */
    suspend fun resetBackendUrl()

    /** Tema elegido; emite de nuevo cada vez que cambia. Por defecto, el del sistema. */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    companion object {
        const val DEFAULT_BACKEND_URL = "https://quiz.casa.tecnoquia.com/quiz/api/v1/repository/"
    }
}

class InvalidBackendUrlException : Exception("La URL no es válida")
