package net.tecnoquia.android.examtrainer.ui.simulation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import net.tecnoquia.android.examtrainer.data.repository.QuizApiException
import net.tecnoquia.android.examtrainer.domain.AttemptRepository
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.model.Exam
import net.tecnoquia.android.examtrainer.domain.simulation.AnsweredQuestion
import net.tecnoquia.android.examtrainer.domain.simulation.ExamScorer
import net.tecnoquia.android.examtrainer.domain.simulation.SimulationState
import net.tecnoquia.android.examtrainer.ui.common.UiState
import net.tecnoquia.android.examtrainer.ui.navigation.ExamSimulationRoute

/** Segundos que se muestra si la respuesta fue correcta o no antes de pasar a la siguiente. */
private const val FEEDBACK_MILLIS = 5_000L

/** Estado del guardado del intento una vez terminado el simulacro. */
sealed interface SaveState {
    /** El simulacro aún no ha terminado. */
    data object Idle : SaveState
    data object Saving : SaveState
    data class Saved(val attemptId: String) : SaveState
    data class Failed(val cause: Throwable) : SaveState
}

/**
 * Lleva el simulacro: carga y baraja el examen, mide el tiempo, registra cada respuesta y
 * gestiona la pausa de feedback y guarda el intento al terminar. Todo el estado vive aquí, así que sobrevive a un giro de
 * pantalla; si el usuario sale del destino, el progreso se pierde.
 */
@HiltViewModel
class SimulationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: QuizRepository,
    private val attemptRepository: AttemptRepository,
) : ViewModel() {

    private val examId = savedStateHandle.toRoute<ExamSimulationRoute>().examId

    private val _state = MutableStateFlow<UiState<SimulationState>>(UiState.Loading)
    val state: StateFlow<UiState<SimulationState>> = _state.asStateFlow()

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    private var clockJob: Job? = null
    private var clockStart: TimeMark = TimeSource.Monotonic.markNow()
    private var questionStart: TimeMark = TimeSource.Monotonic.markNow()

    init {
        load()
    }

    fun load() {
        clockJob?.cancel()
        _saveState.value = SaveState.Idle
        viewModelScope.launch {
            _state.value = UiState.Loading
            repository.getExam(examId).fold(
                onSuccess = { exam -> start(exam) },
                onFailure = { _state.value = UiState.Error(it) },
            )
        }
    }

    private fun start(exam: Exam) {
        if (exam.questions.isEmpty()) {
            _state.value = UiState.Error(QuizApiException("El examen no tiene preguntas"))
            return
        }
        // La fórmula usa el nº de respuestas de la primera pregunta tal y como llega del
        // servidor, antes de barajar (así lo hace el frontend).
        val scorer = ExamScorer(exam.questions.size, exam.questions.first().answers.size)
        val shuffled = exam.questions.shuffled().map { it.copy(answers = it.answers.shuffled()) }
        _state.value = UiState.Success(
            SimulationState(
                examId = exam.id,
                title = "${exam.year} · ${exam.organism}",
                questions = shuffled,
                scorer = scorer,
            ),
        )
        questionStart = TimeSource.Monotonic.markNow()
        startClock()
    }

    /** Actualiza el reloj total cada segundo hasta que el simulacro termina. */
    private fun startClock() {
        clockStart = TimeSource.Monotonic.markNow()
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                val seconds = clockStart.elapsedNow().inWholeSeconds
                updateRunning { it.copy(elapsedSeconds = seconds) }
            }
        }
    }

    fun onAnswerSelected(answerId: Int) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        // Durante el feedback o tras terminar se ignoran los toques.
        if (current.selectedAnswerId != null || current.isFinished) return

        val question = current.currentQuestion
        val answer = question.answers.firstOrNull { it.id == answerId } ?: return
        val record = AnsweredQuestion(
            questionId = question.id,
            answerId = answerId,
            isCorrect = answer.isCorrect,
            responseMillis = questionStart.elapsedNow().inWholeMilliseconds,
        )
        updateRunning { it.copy(selectedAnswerId = answerId, answered = it.answered + record) }

        viewModelScope.launch {
            delay(FEEDBACK_MILLIS)
            advance()
        }
    }

    private fun advance() {
        updateRunning { state ->
            if (state.currentIndex + 1 >= state.totalQuestions) {
                // Tiempo exacto, sin esperar al siguiente tick del reloj.
                state.copy(
                    selectedAnswerId = null,
                    isFinished = true,
                    elapsedSeconds = clockStart.elapsedNow().inWholeSeconds,
                )
            } else {
                state.copy(currentIndex = state.currentIndex + 1, selectedAnswerId = null)
            }
        }
        val finished = (_state.value as? UiState.Success)?.data?.isFinished == true
        if (finished) {
            clockJob?.cancel()
            saveAttempt()
        } else {
            questionStart = TimeSource.Monotonic.markNow()
        }
    }

    /**
     * Guarda el intento del simulacro terminado. Se llama sola al terminar y de nuevo desde el
     * botón de reintentar si falló. Si ya se está guardando o ya se guardó, no hace nada, de
     * modo que nunca se crean dos intentos del mismo simulacro.
     */
    fun saveAttempt() {
        val finished = (_state.value as? UiState.Success)?.data?.takeIf { it.isFinished } ?: return
        if (_saveState.value is SaveState.Saving || _saveState.value is SaveState.Saved) return
        _saveState.value = SaveState.Saving
        viewModelScope.launch {
            _saveState.value = attemptRepository.saveAttempt(finished).fold(
                onSuccess = { SaveState.Saved(it) },
                onFailure = { SaveState.Failed(it) },
            )
        }
    }

    private fun updateRunning(transform: (SimulationState) -> SimulationState) {
        _state.update { ui ->
            if (ui is UiState.Success) UiState.Success(transform(ui.data)) else ui
        }
    }
}
