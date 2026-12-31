package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transformLatest
import net.tecnoquia.android.examtrainer.data.local.TokenCipher
import net.tecnoquia.android.examtrainer.data.local.dao.AppSettingDao
import net.tecnoquia.android.examtrainer.data.local.entity.AppSetting
import net.tecnoquia.android.examtrainer.domain.SessionRepository
import net.tecnoquia.android.examtrainer.domain.SyncScheduler
import net.tecnoquia.android.examtrainer.domain.model.AuthSession

/**
 * La sesión va en una sola fila de `app_setting` con el formato `usuario|caducidad|token`, donde
 * el token está cifrado con [TokenCipher]. Una sola fila se guarda de forma atómica y `Flow` no
 * puede emitir una mezcla de sesión nueva y antigua. Ninguno de los tres campos contiene `|`:
 * el usuario solo admite letras, dígitos y `. _ @ -`, la caducidad son dígitos y el Base64 no
 * usa ese carácter.
 */
class SessionRepositoryImpl @Inject constructor(
    private val dao: AppSettingDao,
    private val cipher: TokenCipher,
    private val syncScheduler: SyncScheduler,
) : SessionRepository {

    override val session: Flow<AuthSession?> = dao.observe(KEY_SESSION).transformLatest { raw ->
        val current = resolve(raw)
        emit(current)
        if (current != null) {
            // Cuando llega la hora de caducar se borra la fila; Room vuelve a emitir (ya
            // sin sesión) y esta rama se reinicia. `transformLatest` cancela la espera si
            // mientras tanto la sesión cambia.
            delay((current.expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0))
            dao.delete(KEY_SESSION)
        }
    }

    override suspend fun getSession(): AuthSession? = resolve(dao.get(KEY_SESSION))

    override suspend fun start(session: AuthSession) {
        val value = listOf(session.username, session.expiresAtMillis.toString(), cipher.encrypt(session.accessToken))
            .joinToString(SEPARATOR)
        dao.put(AppSetting(KEY_SESSION, value))
        // Al iniciar sesión se envían los intentos que este usuario dejó pendientes.
        syncScheduler.requestSync()
    }

    override suspend fun end() = dao.delete(KEY_SESSION)

    /**
     * Interpreta la fila guardada. Si está corrupta, no se puede descifrar o ya caducó, se
     * borra y se devuelve `null` (modo invitado): no tiene sentido conservar un token inútil.
     */
    private suspend fun resolve(raw: String?): AuthSession? {
        if (raw == null) return null
        val session = parse(raw)
        if (session == null || session.expiresAtMillis <= System.currentTimeMillis()) {
            dao.delete(KEY_SESSION)
            return null
        }
        return session
    }

    private fun parse(raw: String): AuthSession? {
        val parts = raw.split(SEPARATOR)
        if (parts.size != 3) return null
        val expiresAt = parts[1].toLongOrNull() ?: return null
        val token = cipher.decrypt(parts[2]) ?: return null
        return AuthSession(username = parts[0], accessToken = token, expiresAtMillis = expiresAt)
    }

    private companion object {
        const val KEY_SESSION = "session"
        const val SEPARATOR = "|"
    }
}
