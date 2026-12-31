package net.tecnoquia.android.examtrainer.data.repository

import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.tecnoquia.android.examtrainer.data.local.dao.AttemptDao
import net.tecnoquia.android.examtrainer.data.local.dao.NewAttemptAnswer
import net.tecnoquia.android.examtrainer.data.local.entity.Attempt
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswer
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswerTopic
import net.tecnoquia.android.examtrainer.domain.AttemptRepository
import net.tecnoquia.android.examtrainer.domain.SessionRepository
import net.tecnoquia.android.examtrainer.domain.SyncScheduler
import net.tecnoquia.android.examtrainer.domain.model.AttemptResult
import net.tecnoquia.android.examtrainer.domain.simulation.SimulationState

class AttemptRepositoryImpl @Inject constructor(
    private val dao: AttemptDao,
    private val sessions: SessionRepository,
    private val syncScheduler: SyncScheduler,
) : AttemptRepository {

    override suspend fun saveAttempt(state: SimulationState): Result<String> {
        val attemptId = UUID.randomUUID().toString()
        val averageMillis = if (state.answered.isEmpty()) {
            0L
        } else {
            state.answered.sumOf { it.responseMillis } / state.answered.size
        }
        val userId = sessions.getSession()?.username
        val attempt = Attempt(
            id = attemptId,
            examId = state.examId,
            title = state.title,
            finishedAt = System.currentTimeMillis(),
            totalQuestions = state.totalQuestions,
            correctCount = state.correctCount,
            wrongCount = state.wrongCount,
            score = state.score,
            totalSeconds = state.elapsedSeconds,
            averageResponseMillis = averageMillis,
            // Usuario de la sesión en el momento de guardar; sin sesión, invitado.
            userId = userId,
        )
        val topicsByQuestion = state.questions.associate { it.id to it.topics }
        val answers = state.answered.map { given ->
            NewAttemptAnswer(
                answer = AttemptAnswer(
                    attemptId = attemptId,
                    questionId = given.questionId,
                    answerId = given.answerId,
                    isCorrect = given.isCorrect,
                    responseMillis = given.responseMillis,
                ),
                topics = topicsByQuestion[given.questionId].orEmpty().map {
                    // El id de la respuesta aún no existe: insertComplete lo rellena.
                    AttemptAnswerTopic(attemptAnswerId = 0, topicId = it.id, topicText = it.text)
                },
            )
        }
        return try {
            dao.insertComplete(attempt, answers)
            // Solo los intentos de un usuario se envían; los de invitado se quedan en el dispositivo.
            if (userId != null) syncScheduler.requestSync()
            Result.success(attemptId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeAttempt(id: String): Flow<AttemptResult?> = dao.observeById(id).map { it?.toDomain() }
}
