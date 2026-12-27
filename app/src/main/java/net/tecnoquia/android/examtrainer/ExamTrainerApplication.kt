package net.tecnoquia.android.examtrainer

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import net.tecnoquia.android.examtrainer.notifications.ReminderNotifications

/**
 * Punto de entrada de Hilt: genera el contenedor de dependencias a nivel de aplicación.
 */
@HiltAndroidApp
class ExamTrainerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.createChannel(this)
    }
}
