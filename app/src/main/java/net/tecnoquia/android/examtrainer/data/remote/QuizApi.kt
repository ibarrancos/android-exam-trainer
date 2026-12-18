package net.tecnoquia.android.examtrainer.data.remote

import net.tecnoquia.android.examtrainer.data.remote.dto.ExamDto
import net.tecnoquia.android.examtrainer.data.remote.dto.TopicsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

/** Endpoints de solo lectura del backend Quiz (`/quiz/api/v1/repository`). */
interface QuizApi {

    @GET("topics")
    suspend fun getTopics(): TopicsResponseDto

    @GET("exam/{id}")
    suspend fun getExam(@Path("id") id: Int): ExamDto
}
