package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import net.tecnoquia.android.examtrainer.data.remote.QuizApi
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.ExamSummary
import net.tecnoquia.android.examtrainer.domain.model.Topic
import net.tecnoquia.android.examtrainer.domain.model.YearFacet

class QuizRepositoryImpl @Inject constructor(
    private val api: QuizApi,
) : QuizRepository {

    override suspend fun getTopics(): Result<List<Topic>> = safeCall {
        api.getTopics().topic.map { it.toDomain() }
    }

    override suspend fun getExam(id: Int): Result<Exam> = safeCall {
        api.getExam(id).toDomain()
    }

    override suspend fun getExamFacets(): Result<List<YearFacet>> = safeCall {
        api.getExamFacets().toDomain()
    }

    override suspend fun getExamSummaries(year: Int, organism: String): Result<List<ExamSummary>> =
        safeCall {
            api.getExams(year = year, organism = organism, pageSize = MAX_PAGE_SIZE)
                .exam.map { it.toDomain() }
        }

    private companion object {
        /** Máximo que admite el backend por página. */
        const val MAX_PAGE_SIZE = 200
    }
}
