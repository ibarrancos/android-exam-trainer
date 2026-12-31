package net.tecnoquia.android.examtrainer.domain.model

/** Dónde está un intento respecto al servidor, tal y como lo explica la pantalla de resultado. */
enum class SyncState {
    /** Hecho sin sesión: se queda solo en el dispositivo y no se envía nunca. */
    GUEST,

    /** Pendiente de enviar, o el envío falló por algo temporal y se reintentará. */
    PENDING,

    SYNCED,

    /** El servidor no lo aceptó y no se volverá a enviar. */
    REJECTED,
}

/**
 * Resultado de un simulacro terminado y guardado en el dispositivo.
 *
 * @property id identificador local estable (UUID) del intento.
 * @property finishedAt instante de fin, en milisegundos desde 1970 (UTC).
 * @property totalSeconds reloj total del simulacro, incluido el tiempo de feedback.
 * @property averageResponseSeconds tiempo medio de respuesta, sin contar el feedback.
 * @property sync estado del envío al servidor.
 */
data class AttemptResult(
    val id: String,
    val examId: Int,
    val title: String,
    val finishedAt: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val score: Double,
    val totalSeconds: Long,
    val averageResponseSeconds: Double,
    val sync: SyncState,
)
