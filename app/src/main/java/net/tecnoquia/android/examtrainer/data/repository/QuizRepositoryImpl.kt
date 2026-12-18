package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import net.tecnoquia.android.examtrainer.data.remote.QuizApi
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.Topic

class QuizRepositoryImpl @Inject constructor(
    private val api: QuizApi,
) : QuizRepository {

    override suspend fun getTopics(): Result<List<Topic>> = safeCall {
        api.getTopics().topic.map { it.toDomain() }
    }

    override suspend fun getExam(id: Int): Result<Exam> = safeCall {
        api.getExam(id).toDomain()
    }

    /**
     * Como `runCatching`, pero sin tragarse la cancelación de corrutinas: si la pantalla
     * se cierra y se cancela la petición, esa excepción debe propagarse.
     */
    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
