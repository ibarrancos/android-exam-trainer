package net.tecnoquia.android.examtrainer.domain

/** Resultado de un intento de envío de los intentos pendientes. */
enum class SyncResult {
    /** No queda nada que reintentar ahora: se envió todo, no había sesión o hubo un `401`. */
    DONE,

    /** Hubo un fallo temporal (red o servidor): conviene volver a intentarlo más tarde. */
    RETRY,
}

/** Envía al backend los intentos del usuario de la sesión que siguen pendientes. */
interface AttemptSyncer {
    suspend fun syncPending(): SyncResult
}

/** Pide que se envíen los intentos pendientes en cuanto sea posible, sin bloquear a quien llama. */
interface SyncScheduler {
    fun requestSync()
}
