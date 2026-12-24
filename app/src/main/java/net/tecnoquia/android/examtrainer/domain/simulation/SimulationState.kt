package net.tecnoquia.android.examtrainer.domain.simulation

import net.tecnoquia.android.examtrainer.domain.model.Question

/** Respuesta dada a una pregunta, con el tiempo que se tardó en darla. */
data class AnsweredQuestion(
    val questionId: Int,
    val answerId: Int,
    val isCorrect: Boolean,
    val responseMillis: Long,
)

/**
 * Estado completo de un simulacro en marcha. Las métricas se derivan de `answered`, de modo
 * que no hay contadores que puedan quedar desincronizados.
 *
 * @property questions preguntas ya barajadas, con sus respuestas barajadas.
 * @property selectedAnswerId respuesta elegida mientras se muestra el feedback; `null` si la
 * pregunta actual aún no se ha respondido.
 * @property elapsedSeconds reloj total desde que empezó, incluido el tiempo de feedback.
 */
data class SimulationState(
    val examId: Int,
    val title: String,
    val questions: List<Question>,
    val scorer: ExamScorer,
    val currentIndex: Int = 0,
    val selectedAnswerId: Int? = null,
    val answered: List<AnsweredQuestion> = emptyList(),
    val elapsedSeconds: Long = 0,
    val isFinished: Boolean = false,
) {
    val currentQuestion: Question get() = questions[currentIndex]

    val totalQuestions: Int get() = questions.size
    val correctCount: Int get() = answered.count { it.isCorrect }
    val wrongCount: Int get() = answered.size - correctCount

    /** Porcentaje de preguntas respondidas, de 0 a 100. */
    val progressPercent: Int get() = if (totalQuestions == 0) 0 else answered.size * 100 / totalQuestions

    /** Tiempo medio de respuesta en segundos, sin contar el feedback. */
    val averageResponseSeconds: Double
        get() = if (answered.isEmpty()) 0.0 else answered.sumOf { it.responseMillis } / answered.size / 1000.0

    val score: Double get() = scorer.score(correctCount, wrongCount)
}
