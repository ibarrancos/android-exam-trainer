package net.tecnoquia.android.examtrainer.data.repository

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import net.tecnoquia.android.examtrainer.data.local.dao.SummaryRow
import net.tecnoquia.android.examtrainer.data.local.dao.TopicRow
import net.tecnoquia.android.examtrainer.data.local.entity.Attempt
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswer
import net.tecnoquia.android.examtrainer.data.local.entity.SyncStatus
import net.tecnoquia.android.examtrainer.data.remote.dto.AttemptAnswerDto
import net.tecnoquia.android.examtrainer.data.remote.dto.AttemptRequestDto
import net.tecnoquia.android.examtrainer.data.remote.dto.AnswerDto
import net.tecnoquia.android.examtrainer.data.remote.dto.ExamDto
import net.tecnoquia.android.examtrainer.data.remote.dto.ExamFacetsDto
import net.tecnoquia.android.examtrainer.data.remote.dto.ExamSummaryDto
import net.tecnoquia.android.examtrainer.data.remote.dto.QuestionDto
import net.tecnoquia.android.examtrainer.data.remote.dto.TopicDto
import net.tecnoquia.android.examtrainer.domain.model.Answer
import net.tecnoquia.android.examtrainer.domain.model.AttemptResult
import net.tecnoquia.android.examtrainer.domain.model.AttemptSummary
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.model.ExamSummary
import net.tecnoquia.android.examtrainer.domain.model.Question
import net.tecnoquia.android.examtrainer.domain.model.SyncState
import net.tecnoquia.android.examtrainer.domain.model.Topic
import net.tecnoquia.android.examtrainer.domain.model.TopicStats
import net.tecnoquia.android.examtrainer.domain.model.YearFacet

/** Error devuelto por el backend o respuesta con un formato inesperado. */
class QuizApiException(message: String) : Exception(message)

fun TopicDto.toDomain() = Topic(id = id, text = text)

fun AnswerDto.toDomain() = Answer(id = id, text = text, isCorrect = ok)

fun QuestionDto.toDomain() = Question(
    id = id,
    text = text,
    answers = answer.map { it.toDomain() },
    topics = topic.map { it.toDomain() },
)

/**
 * Convierte la respuesta de `/exam/{id}`. Si el backend contestó con
 * `{"Response":"ERROR",...}` o faltan campos obligatorios, lanza [QuizApiException].
 */
fun ExamDto.toDomain(): Exam {
    if (response.equals("ERROR", ignoreCase = true)) {
        throw QuizApiException(message ?: "El backend devolvió un error")
    }
    return Exam(
        id = id ?: throw QuizApiException("Examen sin identificador"),
        year = year ?: throw QuizApiException("Examen sin año"),
        scale = scale ?: throw QuizApiException("Examen sin escala"),
        organism = organism ?: throw QuizApiException("Examen sin organismo"),
        type = type,
        questions = question.map { it.toDomain() },
    )
}

/** Años de más reciente a más antiguo (el backend ya los ordena así) con sus organismos. */
fun ExamFacetsDto.toDomain(): List<YearFacet> = years.map { yearFacet ->
    YearFacet(
        year = yearFacet.year,
        organisms = yearFacet.organisms.map { it.organism }.distinct(),
    )
}

fun ExamSummaryDto.toDomain() = ExamSummary(
    id = id,
    year = year,
    scale = scale,
    organism = organism,
    type = type,
    questionCount = questionCount,
)

fun Attempt.toDomain() = AttemptResult(
    id = id,
    examId = examId,
    title = title,
    finishedAt = finishedAt,
    totalQuestions = totalQuestions,
    correctCount = correctCount,
    wrongCount = wrongCount,
    score = score,
    totalSeconds = totalSeconds,
    averageResponseSeconds = averageResponseMillis / 1000.0,
    sync = when {
        userId == null -> SyncState.GUEST
        syncStatus == SyncStatus.SINCRONIZADO -> SyncState.SYNCED
        syncStatus == SyncStatus.RECHAZADO -> SyncState.REJECTED
        else -> SyncState.PENDING
    },
)

/** Sin intentos, SQL devuelve `NULL` en las medias; se traducen a 0. */
fun SummaryRow.toDomain() = AttemptSummary(
    attempts = attempts,
    averageScore = averageScore ?: 0.0,
    bestScore = bestScore ?: 0.0,
    averageResponseSeconds = (averageResponseMillis ?: 0.0) / 1000.0,
)

fun TopicRow.toDomain() = TopicStats(
    topicId = topicId,
    topic = topicText,
    answered = answered,
    wrongCount = wrongCount,
    averageResponseSeconds = averageResponseMillis / 1000.0,
)

/**
 * Convierte un intento guardado al cuerpo que espera el backend.
 *
 * - `blank` es lo que queda sin responder; como un simulacro solo termina al contestarlo todo
 *   suele ser 0, pero se calcula para no enviar un intento incoherente.
 * - `startedAt` no se guarda: se obtiene restando la duración al instante de fin.
 */
fun Attempt.toRequest(answers: List<AttemptAnswer>): AttemptRequestDto = AttemptRequestDto(
    id = id,
    examId = examId,
    correct = correctCount,
    wrong = wrongCount,
    blank = (totalQuestions - correctCount - wrongCount).coerceAtLeast(0),
    clientScore = score,
    startedAt = formatUtc(finishedAt - totalSeconds * 1_000),
    durationSeconds = totalSeconds,
    answers = answers.map {
        AttemptAnswerDto(
            questionId = it.questionId,
            answerId = it.answerId,
            correct = it.isCorrect,
            responseMillis = it.responseMillis,
        )
    }.ifEmpty { null },
)

/**
 * Instante en formato `xs:dateTime` UTC (`2026-12-31T10:00:00Z`), que es el que parsea el
 * backend. `SimpleDateFormat` no es seguro entre hilos, por eso se crea uno en cada llamada.
 */
private fun formatUtc(epochMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(epochMillis))
