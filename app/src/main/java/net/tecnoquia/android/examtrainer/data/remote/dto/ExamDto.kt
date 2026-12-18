package net.tecnoquia.android.examtrainer.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnswerDto(
    val id: Int,
    val text: String,
    val ok: Boolean,
)

@Serializable
data class QuestionDto(
    val id: Int,
    val text: String,
    val answer: List<AnswerDto> = emptyList(),
    val topic: List<TopicDto> = emptyList(),
)

/**
 * Examen del backend. Un examen inexistente no devuelve 404 sino HTTP 200 con
 * `{"Response":"ERROR","Message":"..."}` (ver ADR-004). Por eso los campos propios del
 * examen son opcionales y se incluyen `response`/`message`: el Repository decide si la
 * respuesta es un examen válido o un error.
 */
@Serializable
data class ExamDto(
    val id: Int? = null,
    val year: Int? = null,
    val scale: String? = null,
    val organism: String? = null,
    val type: String? = null,
    val question: List<QuestionDto> = emptyList(),
    @SerialName("Response") val response: String? = null,
    @SerialName("Message") val message: String? = null,
)
