package net.tecnoquia.android.examtrainer.data.remote.dto

import kotlinx.serialization.Serializable

/** Una respuesta del detalle de un intento. `correct` es lo que sabía la app al responder. */
@Serializable
data class AttemptAnswerDto(
    val questionId: Int,
    val answerId: Int,
    val correct: Boolean,
    val responseMillis: Long,
)

/**
 * Cuerpo de `POST /attempts`. `id` es el UUID local del intento y hace de clave de
 * idempotencia: reenviar el mismo cuerpo no crea un segundo intento. `answers` se omite si
 * está vacío (el servidor lo trata igual que un intento sin detalle).
 */
@Serializable
data class AttemptRequestDto(
    val id: String,
    val examId: Int,
    val correct: Int,
    val wrong: Int,
    val blank: Int,
    val clientScore: Double,
    val startedAt: String,
    val durationSeconds: Long,
    val answers: List<AttemptAnswerDto>? = null,
)
