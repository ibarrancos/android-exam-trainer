package net.tecnoquia.android.examtrainer.data.remote

import net.tecnoquia.android.examtrainer.data.remote.dto.ExamDto
import net.tecnoquia.android.examtrainer.data.remote.dto.ExamFacetsDto
import net.tecnoquia.android.examtrainer.data.remote.dto.ExamSummaryPageDto
import net.tecnoquia.android.examtrainer.data.remote.dto.TopicsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints de solo lectura del backend Quiz (`/quiz/api/v1/repository`). */
interface QuizApi {

    @GET("topics")
    suspend fun getTopics(): TopicsResponseDto

    @GET("exam/{id}")
    suspend fun getExam(@Path("id") id: Int): ExamDto

    @GET("exams/facets")
    suspend fun getExamFacets(): ExamFacetsDto

    /** Los filtros son opcionales y se comparan por igualdad exacta (sin distinguir mayúsculas). */
    @GET("exams")
    suspend fun getExams(
        @Query("year") year: Int? = null,
        @Query("organism") organism: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50,
    ): ExamSummaryPageDto
}
