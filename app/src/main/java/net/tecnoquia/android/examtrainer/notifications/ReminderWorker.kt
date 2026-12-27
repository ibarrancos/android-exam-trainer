package net.tecnoquia.android.examtrainer.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Trabajo que WorkManager ejecuta a la hora programada. Solo muestra la notificación, así que
 * no necesita inyección de dependencias.
 */
class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        ReminderNotifications.show(applicationContext)
        return Result.success()
    }
}
