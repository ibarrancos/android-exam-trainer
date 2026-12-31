package net.tecnoquia.android.examtrainer.data.remote

import net.tecnoquia.android.examtrainer.data.remote.dto.AttemptRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

/** Registro de intentos del backend Quiz (`/quiz/api/v1/repository/attempts`). */
interface AttemptApi {

    /**
     * Guarda un intento. `201` si es nuevo y `200` si ya estaba con los mismos datos; ambos se
     * consideran éxito. La respuesta no se usa, así que se descarta.
     */
    @POST("attempts")
    suspend fun sendAttempt(@Body attempt: AttemptRequestDto)
}
