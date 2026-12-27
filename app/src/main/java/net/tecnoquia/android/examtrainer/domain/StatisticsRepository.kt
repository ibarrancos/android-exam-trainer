package net.tecnoquia.android.examtrainer.domain

import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.domain.model.Statistics

/** Estadísticas calculadas sobre los intentos guardados en el dispositivo. */
interface StatisticsRepository {

    /** Emite de nuevo cada vez que se guarda o cambia un intento. */
    fun observeStatistics(): Flow<Statistics>
}
