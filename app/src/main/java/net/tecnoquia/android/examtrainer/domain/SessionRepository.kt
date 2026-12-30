package net.tecnoquia.android.examtrainer.domain

import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.domain.model.AuthSession

/**
 * Sesión de usuario guardada en el dispositivo. `null` significa modo invitado: no hay sesión,
 * se cerró o caducó.
 */
interface SessionRepository {

    /** Emite la sesión actual y vuelve a emitir al iniciarla, cerrarla o cuando caduca. */
    val session: Flow<AuthSession?>

    /** La sesión vigente en este instante, o `null`. */
    suspend fun getSession(): AuthSession?

    suspend fun start(session: AuthSession)

    suspend fun end()
}
