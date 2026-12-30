package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlinx.serialization.json.Json
import net.tecnoquia.android.examtrainer.data.remote.AuthApi
import net.tecnoquia.android.examtrainer.data.remote.dto.ApiErrorDto
import net.tecnoquia.android.examtrainer.data.remote.dto.CredentialsDto
import net.tecnoquia.android.examtrainer.domain.AuthException
import net.tecnoquia.android.examtrainer.domain.AuthRepository
import net.tecnoquia.android.examtrainer.domain.model.AuthSession
import retrofit2.HttpException

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val json: Json,
) : AuthRepository {

    override suspend fun register(username: String, password: String): Result<Unit> = safeCall {
        try {
            api.register(CredentialsDto(username.trim(), password))
            Unit
        } catch (e: HttpException) {
            throw e.toAuthException()
        }
    }

    override suspend fun login(username: String, password: String): Result<AuthSession> = safeCall {
        try {
            val response = api.login(CredentialsDto(username.trim(), password))
            AuthSession(
                username = response.username.lowercase(),
                accessToken = response.accessToken,
                expiresAtMillis = System.currentTimeMillis() + response.expiresIn.coerceAtLeast(0) * 1_000,
            )
        } catch (e: HttpException) {
            throw e.toAuthException()
        }
    }

    /**
     * Traduce el código HTTP a un error de dominio. Otros códigos se devuelven tal cual: la
     * pantalla ya sabe explicar un `HttpException` genérico.
     */
    private fun HttpException.toAuthException(): Exception = when (code()) {
        400 -> AuthException.InvalidInput(serverMessage())
        401 -> AuthException.InvalidCredentials()
        409 -> AuthException.UsernameTaken()
        503 -> AuthException.Unavailable()
        else -> this
    }

    /** Texto de `{"Response":"ERROR","Message":"..."}`, o `null` si el cuerpo no es ese. */
    private fun HttpException.serverMessage(): String? = try {
        response()?.errorBody()?.string()?.let { json.decodeFromString<ApiErrorDto>(it).Message }
    } catch (e: Exception) {
        null
    }
}
