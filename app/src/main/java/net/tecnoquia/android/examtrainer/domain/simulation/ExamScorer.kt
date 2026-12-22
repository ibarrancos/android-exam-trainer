package net.tecnoquia.android.examtrainer.domain.simulation

/**
 * Calcula la nota de un simulacro con la misma fórmula que el frontend web de Quiz.
 *
 * - Cada acierto suma `10 / totalQuestions`.
 * - Cada fallo resta esa cantidad dividida entre `(answersPerQuestion - 1)`.
 *
 * Ejemplo: 100 preguntas de 3 respuestas → acierto 0,1 y fallo 0,05;
 * con 50 aciertos y 20 fallos la nota es 0,1·50 − 0,05·20 = 4,00.
 *
 * No cambiar la fórmula sin verificarla antes contra el frontend.
 */
class ExamScorer(totalQuestions: Int, answersPerQuestion: Int) {

    private val pointsPerCorrect: Double =
        if (totalQuestions > 0) 10.0 / totalQuestions else 0.0

    // Con una sola respuesta posible no hay a qué dividir: no se penaliza.
    private val pointsPerWrong: Double =
        if (answersPerQuestion > 1) pointsPerCorrect / (answersPerQuestion - 1) else 0.0

    fun score(correct: Int, wrong: Int): Double {
        val raw = pointsPerCorrect * correct - pointsPerWrong * wrong
        // Igual que `Math.round((nota + Number.EPSILON) * 100) / 100` de JavaScript.
        return Math.round((raw + Math.ulp(1.0)) * 100) / 100.0
    }
}
