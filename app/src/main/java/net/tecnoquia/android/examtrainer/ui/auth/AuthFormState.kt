package net.tecnoquia.android.examtrainer.ui.auth

/**
 * Estado de un formulario de acceso. Los errores de validación son del cliente; `failure` es el
 * fallo que devolvió el servidor o la red.
 *
 * @property accountCreatedButLoginFailed solo en el registro: la cuenta se creó pero el inicio
 * de sesión posterior falló, así que el usuario puede entrar más tarde desde "Iniciar sesión".
 */
data class AuthFormState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: UsernameError? = null,
    val passwordError: PasswordError? = null,
    val passwordMismatch: Boolean = false,
    val isSubmitting: Boolean = false,
    val failure: Throwable? = null,
    val accountCreatedButLoginFailed: Boolean = false,
    val isDone: Boolean = false,
)
