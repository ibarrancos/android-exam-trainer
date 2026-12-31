package net.tecnoquia.android.examtrainer.data.repository

import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import net.tecnoquia.android.examtrainer.data.local.dao.AttemptDao
import net.tecnoquia.android.examtrainer.data.local.entity.SyncStatus
import net.tecnoquia.android.examtrainer.data.remote.AttemptApi
import net.tecnoquia.android.examtrainer.domain.AttemptSyncer
import net.tecnoquia.android.examtrainer.domain.SessionRepository
import net.tecnoquia.android.examtrainer.domain.SyncResult
import retrofit2.HttpException

class AttemptSyncerImpl @Inject constructor(
    private val dao: AttemptDao,
    private val api: AttemptApi,
    private val sessions: SessionRepository,
) : AttemptSyncer {

    /**
     * Envía de uno en uno los intentos pendientes del usuario de la sesión, del más antiguo al más
     * reciente. Los de invitado no se tocan: el servidor no admite el detalle de un intento
     * anónimo, y enviarlos sin detalle perdería información.
     *
     * Cómo se trata cada respuesta del servidor:
     * - Éxito (`201` nuevo, `200` ya existente con los mismos datos): `SINCRONIZADO`.
     * - `401`: el token ya no vale y el interceptor cerró la sesión. Se para sin marcar nada;
     *   se reanudará al iniciar sesión.
     * - `5xx`, `408`, `429` o sin red: fallo temporal. Se para y se pide reintentar.
     * - Cualquier otro `4xx` (`400`, `404`, `409`...): el servidor no lo aceptará nunca tal como
     *   está, así que se marca `RECHAZADO` y se sigue con el siguiente.
     */
    override suspend fun syncPending(): SyncResult {
        val session = sessions.getSession() ?: return SyncResult.DONE
        val pending = dao.getByUserAndStatus(session.username, SyncStatus.PENDIENTE_SINCRONIZAR)

        for (attempt in pending) {
            val body = attempt.toRequest(dao.getAnswers(attempt.id))
            try {
                api.sendAttempt(body)
                dao.updateStatus(attempt.id, SyncStatus.SINCRONIZADO)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                when {
                    e.code() == 401 -> return SyncResult.DONE
                    e.isTemporary() -> return SyncResult.RETRY
                    else -> dao.updateStatus(attempt.id, SyncStatus.RECHAZADO)
                }
            } catch (e: IOException) {
                return SyncResult.RETRY
            }
        }
        return SyncResult.DONE
    }

    private fun HttpException.isTemporary(): Boolean = code() in 500..599 || code() == 408 || code() == 429
}
