package net.tecnoquia.android.examtrainer.domain

import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.domain.model.ReminderConfig

/** Configuración del recordatorio diario, guardada en el dispositivo. */
interface ReminderRepository {

    /** Emite de nuevo cada vez que cambia la configuración. */
    val config: Flow<ReminderConfig>

    /**
     * Guarda la configuración y deja el aviso programado o cancelado según `enabled`, de modo
     * que lo guardado y lo programado no pueden quedar desincronizados.
     */
    suspend fun setConfig(config: ReminderConfig)
}

/** Programa o cancela el aviso diario. La implementación decide con qué mecanismo. */
interface ReminderScheduler {

    /** Programa el aviso cada día a esa hora; si ya había uno, lo sustituye. */
    fun schedule(hour: Int, minute: Int)

    fun cancel()
}
