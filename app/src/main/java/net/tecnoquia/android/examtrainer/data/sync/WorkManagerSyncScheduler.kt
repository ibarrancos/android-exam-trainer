package net.tecnoquia.android.examtrainer.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import net.tecnoquia.android.examtrainer.domain.SyncScheduler

private const val WORK_NAME = "attempt_sync"

class WorkManagerSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : SyncScheduler {

    /**
     * Trabajo único con nombre fijo. `APPEND_OR_REPLACE` encola un envío nuevo detrás del que esté
     * en marcha, en lugar de descartarlo: si llegara un intento justo después de que el envío
     * actual leyera la lista de pendientes, no se enviaría hasta la siguiente petición.
     */
    override fun requestSync() {
        val request = OneTimeWorkRequestBuilder<AttemptSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
}
