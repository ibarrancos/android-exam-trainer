package net.tecnoquia.android.examtrainer.data.repository

import net.tecnoquia.android.examtrainer.data.local.dao.SummaryRow
import net.tecnoquia.android.examtrainer.data.local.dao.TopicRow
import net.tecnoquia.android.examtrainer.data.local.entity.Attempt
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
