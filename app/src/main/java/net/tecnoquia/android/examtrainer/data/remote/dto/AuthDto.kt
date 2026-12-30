package net.tecnoquia.android.examtrainer.data.remote.dto

import kotlinx.serialization.Serializable

/** Cuerpo de `register` y de `login`: `{"username":"ana","password":"..."}`. */
@Serializable
data class CredentialsDto(
    val username: String,
    val password: String,
)

/** Respuesta de `register` (`201`): `{"id":2,"username":"ana","role":"USER"}`. Sin token. */
@Serializable
data class RegisterResponseDto(
    val id: Int? = null,
    val username: String? = null,
    val role: String? = null,
)

/**
 * Respuesta de `login` (`200`). `expiresIn` son los segundos que dura el token.
 * Es un secreto: no debe escribirse en el log.
 */
@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val tokenType: String? = null,
    val expiresIn: Long,
    val username: String,
    val role: String? = null,
)

/** Cuerpo de error del backend: `{"Response":"ERROR","Message":"..."}`. */
@Serializable
data class ApiErrorDto(
    val Response: String? = null,
    val Message: String? = null,
)
