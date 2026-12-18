package net.tecnoquia.android.examtrainer

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de Hilt: genera el contenedor de dependencias a nivel de aplicación.
 */
@HiltAndroidApp
class ExamTrainerApplication : Application()
