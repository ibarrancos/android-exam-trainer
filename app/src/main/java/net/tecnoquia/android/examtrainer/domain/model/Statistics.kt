package net.tecnoquia.android.examtrainer.domain.model

/** Totales de todos los intentos. Con cero intentos todos los valores son 0. */
data class AttemptSummary(
    val attempts: Int,
    val averageScore: Double,
    val bestScore: Double,
    val averageResponseSeconds: Double,
)

/** Respuestas y fallos de un tema, sumando todos los intentos. */
data class TopicStats(
    val topicId: Int,
    val topic: String,
    val answered: Int,
    val wrongCount: Int,
    val averageResponseSeconds: Double,
)

/**
 * Estadísticas de todos los intentos guardados.
 *
 * @property attempts del intento más reciente al más antiguo.
 * @property topicsWithMostErrors de más a menos fallos; solo temas con algún fallo.
 */
data class Statistics(
    val summary: AttemptSummary,
    val attempts: List<AttemptResult>,
    val topicsWithMostErrors: List<TopicStats>,
) {
    val isEmpty: Boolean get() = attempts.isEmpty()
}
