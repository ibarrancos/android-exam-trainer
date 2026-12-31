package net.tecnoquia.android.examtrainer

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import net.tecnoquia.android.examtrainer.notifications.ReminderNotifications

/**
 * Punto de entrada de Hilt: genera el contenedor de dependencias a nivel de aplicación.
 *
 * También da a WorkManager la fábrica de Hilt, para que los `Worker` marcados con `@HiltWorker`
 * reciban sus dependencias. El manifiesto desactiva el inicializador automático de WorkManager:
 * así se inicia solo, la primera vez que se usa y con esta configuración. Los `Worker` sin Hilt,
 * como el del recordatorio, siguen funcionando: la fábrica de Hilt solo crea los suyos.
 */
@HiltAndroidApp
class ExamTrainerApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.createChannel(this)
    }
}
