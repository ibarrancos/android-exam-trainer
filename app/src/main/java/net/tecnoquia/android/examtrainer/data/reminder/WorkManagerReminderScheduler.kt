package net.tecnoquia.android.examtrainer.data.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import net.tecnoquia.android.examtrainer.domain.ReminderScheduler
import net.tecnoquia.android.examtrainer.notifications.ReminderWorker

/** Nombre único del trabajo: programar de nuevo con el mismo nombre sustituye al anterior. */
private const val WORK_NAME = "training_reminder"

class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReminderScheduler {

    override fun schedule(hour: Int, minute: Int) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(millisUntilNext(Calendar.getInstance(), hour, minute), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}

/**
 * Milisegundos desde `now` hasta la próxima ocurrencia de `hour:minute`: hoy si aún no ha
 * pasado y mañana si ya pasó (o es justo ahora). Usa `Calendar` porque `java.time` exige
 * API 26 y la app admite desde la 24.
 */
internal fun millisUntilNext(now: Calendar, hour: Int, minute: Int): Long {
    val target = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
    }
    return target.timeInMillis - now.timeInMillis
}
