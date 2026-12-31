package net.tecnoquia.android.examtrainer.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlin.coroutines.cancellation.CancellationException
import net.tecnoquia.android.examtrainer.domain.AttemptSyncer
import net.tecnoquia.android.examtrainer.domain.SyncResult

/** Tras tantos intentos fallidos se abandona; un nuevo envío (al guardar o al iniciar sesión) lo retoma. */
private const val MAX_ATTEMPTS = 8

/**
 * Trabajo que WorkManager ejecuta cuando hay red. `@HiltWorker` y `@AssistedInject` permiten a
 * Hilt inyectar el sincronizador: `Context` y `WorkerParameters` los pone WorkManager (son los
 * parámetros "asistidos") y el resto lo pone Hilt.
 */
@HiltWorker
class AttemptSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val syncer: AttemptSyncer,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        when (syncer.syncPending()) {
            SyncResult.DONE -> Result.success()
            SyncResult.RETRY -> retryOrGiveUp()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Un fallo inesperado (por ejemplo de la base de datos) no debe perder el envío para
        // siempre, pero tampoco reintentarse sin fin.
        retryOrGiveUp()
    }

    /** `runAttemptCount` cuenta las ejecuciones anteriores; WorkManager espera más cada vez. */
    private fun retryOrGiveUp(): Result =
        if (runAttemptCount >= MAX_ATTEMPTS) Result.failure() else Result.retry()
}
