package net.tecnoquia.android.examtrainer.domain

import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.domain.model.AttemptResult
import net.tecnoquia.android.examtrainer.domain.simulation.SimulationState

/** Intentos de simulacro guardados en el dispositivo. */
interface AttemptRepository {

    /**
     * Guarda un simulacro terminado como intento pendiente de sincronizar y devuelve su id.
     * Cada llamada crea un intento nuevo, así que quien llama debe invocarla una sola vez.
     */
    suspend fun saveAttempt(state: SimulationState): Result<String>

    /** El intento con ese id, o `null` si no existe. Emite de nuevo si cambia (por ejemplo, su envío). */
    fun observeAttempt(id: String): Flow<AttemptResult?>
}
