package net.tecnoquia.android.examtrainer.domain.model

/**
 * Sesión de un usuario con el backend.
 *
 * @property username nombre en minúsculas, único en el backend; identifica al usuario.
 * @property accessToken token JWT. Es un secreto: no debe escribirse en el log.
 * @property expiresAtMillis instante de caducidad, en milisegundos desde 1970 (UTC).
 */
data class AuthSession(
    val username: String,
    val accessToken: String,
    val expiresAtMillis: Long,
) {
    /** No muestra el token si la sesión se imprime por error. */
    override fun toString(): String = "AuthSession(username=$username, expiresAtMillis=$expiresAtMillis)"
}
