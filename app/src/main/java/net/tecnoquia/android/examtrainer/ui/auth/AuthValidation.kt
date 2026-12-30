package net.tecnoquia.android.examtrainer.ui.auth

enum class UsernameError { LENGTH, CHARACTERS }

enum class PasswordError { LENGTH }

/**
 * Reglas del backend para el nombre de usuario y la contraseña. Se comprueban en el formulario
 * para avisar al momento y no gastar una petición, pero el servidor sigue siendo quien decide:
 * si discrepa, devuelve un `400` que la pantalla también muestra.
 */
object AuthValidation {

    const val USERNAME_MIN = 3
    const val USERNAME_MAX = 64
    const val PASSWORD_MIN = 8
    const val PASSWORD_MAX = 128

    private val USERNAME_ALLOWED = Regex("^[A-Za-z0-9._@-]+$")

    /** El nombre se recorta: los espacios de los extremos no cuentan. */
    fun usernameError(username: String): UsernameError? {
        val value = username.trim()
        return when {
            value.length !in USERNAME_MIN..USERNAME_MAX -> UsernameError.LENGTH
            !USERNAME_ALLOWED.matches(value) -> UsernameError.CHARACTERS
            else -> null
        }
    }

    /** La contraseña no se recorta: los espacios forman parte de ella. */
    fun passwordError(password: String): PasswordError? =
        if (password.length in PASSWORD_MIN..PASSWORD_MAX) null else PasswordError.LENGTH
}
