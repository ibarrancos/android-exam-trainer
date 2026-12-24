package net.tecnoquia.android.examtrainer.domain.model

/**
 * Resultado de un simulacro terminado y guardado en el dispositivo.
 *
 * @property id identificador local estable (UUID) del intento.
 * @property finishedAt instante de fin, en milisegundos desde 1970 (UTC).
 * @property totalSeconds reloj total del simulacro, incluido el tiempo de feedback.
 * @property averageResponseSeconds tiempo medio de respuesta, sin contar el feedback.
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
)
