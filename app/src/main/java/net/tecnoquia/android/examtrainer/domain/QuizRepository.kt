package net.tecnoquia.android.examtrainer.domain

import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.Topic

/**
 * Acceso a los datos del catálogo. La UI y los ViewModel dependen de esta interfaz,
 * no de Retrofit: así la fuente de datos se puede cambiar sin tocar la presentación.
 */
interface QuizRepository {
    suspend fun getTopics(): Result<List<Topic>>
    suspend fun getExam(id: Int): Result<Exam>
}
