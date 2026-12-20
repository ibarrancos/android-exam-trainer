package net.tecnoquia.android.examtrainer.domain

import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.ExamSummary
import net.tecnoquia.android.examtrainer.domain.model.Topic
import net.tecnoquia.android.examtrainer.domain.model.YearFacet

/**
 * Acceso a los datos del catálogo. La UI y los ViewModel dependen de esta interfaz,
 * no de Retrofit: así la fuente de datos se puede cambiar sin tocar la presentación.
 */
interface QuizRepository {
    suspend fun getTopics(): Result<List<Topic>>
    suspend fun getExam(id: Int): Result<Exam>

    /** Años y organismos con exámenes disponibles. */
    suspend fun getExamFacets(): Result<List<YearFacet>>

    /** Exámenes de un año y organismo, sin preguntas. */
    suspend fun getExamSummaries(year: Int, organism: String): Result<List<ExamSummary>>
}
