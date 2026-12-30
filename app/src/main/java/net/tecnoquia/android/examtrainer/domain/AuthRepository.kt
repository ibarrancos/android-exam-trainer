package net.tecnoquia.android.examtrainer.domain

import net.tecnoquia.android.examtrainer.domain.model.AuthSession

/**
 * Registro e inicio de sesión contra el backend. No guarda nada: quien llama decide qué hacer
 * con la sesión devuelta. Los fallos llegan como [AuthException] o, si no hay red, como
 * `IOException`.
 */
interface AuthRepository {

    /** Crea la cuenta. El backend no devuelve token: hay que iniciar sesión después. */
    suspend fun register(username: String, password: String): Result<Unit>

    suspend fun login(username: String, password: String): Result<AuthSession>
}

/** Errores de la API de autenticación que la pantalla explica de forma distinta. */
sealed class AuthException(message: String) : Exception(message) {
    /** `401`: el usuario no existe o la contraseña no es correcta (el backend no distingue). */
    class InvalidCredentials : AuthException("Credenciales incorrectas")

    /** `409`: el nombre de usuario ya está en uso. */
    class UsernameTaken : AuthException("El nombre de usuario ya existe")

    /** `400`: el servidor rechaza los datos; `detail` es su explicación, si la da. */
    class InvalidInput(val detail: String?) : AuthException(detail ?: "Datos no válidos")

    /** `503`: el servidor no tiene la autenticación configurada. */
    class Unavailable : AuthException("La autenticación no está disponible en el servidor")
}
