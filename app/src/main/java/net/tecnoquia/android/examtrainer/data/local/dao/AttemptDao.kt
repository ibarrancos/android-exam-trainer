package net.tecnoquia.android.examtrainer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.data.local.entity.Attempt
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswer
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswerTopic
import net.tecnoquia.android.examtrainer.data.local.entity.SyncStatus

/**
 * Respuesta de un intento junto con sus temas, lista para insertar. Los temas todavía no
 * conocen el id de su respuesta (lo genera Room al insertarla), así que `attemptAnswerId`
 * puede ir a 0: [AttemptDao.insertComplete] lo sustituye.
 */
class NewAttemptAnswer(
    val answer: AttemptAnswer,
    val topics: List<AttemptAnswerTopic>,
)

/** Es una clase abstracta porque `insertComplete` tiene cuerpo y Room lo envuelve en una transacción. */
@Dao
abstract class AttemptDao {

    @Insert
    protected abstract suspend fun insertAttempt(attempt: Attempt)

    /** Devuelve el id que Room asigna a la fila. */
    @Insert
    protected abstract suspend fun insertAnswer(answer: AttemptAnswer): Long

    @Insert
    protected abstract suspend fun insertTopics(topics: List<AttemptAnswerTopic>)

    /** Guarda el intento, sus respuestas y los temas de cada una; o todo, o nada. */
    @Transaction
    open suspend fun insertComplete(attempt: Attempt, answers: List<NewAttemptAnswer>) {
        insertAttempt(attempt)
        for (item in answers) {
            val answerId = insertAnswer(item.answer)
            insertTopics(item.topics.map { it.copy(attemptAnswerId = answerId) })
        }
    }

    @Query("SELECT * FROM attempt WHERE id = :id")
    abstract suspend fun getById(id: String): Attempt?

    /** Emite de nuevo cuando cambia el intento, por ejemplo al terminar su envío al servidor. */
    @Query("SELECT * FROM attempt WHERE id = :id")
    abstract fun observeById(id: String): Flow<Attempt?>

    /**
     * Intentos de un usuario en un estado, del más antiguo al más reciente. La igualdad con `=`
     * es la correcta aquí: `userId` nunca es nulo en lo que se envía, porque los intentos de
     * invitado no se sincronizan.
     */
    @Query("SELECT * FROM attempt WHERE userId = :userId AND syncStatus = :status ORDER BY finishedAt")
    abstract suspend fun getByUserAndStatus(userId: String, status: SyncStatus): List<Attempt>

    @Query("SELECT * FROM attempt_answer WHERE attemptId = :attemptId")
    abstract suspend fun getAnswers(attemptId: String): List<AttemptAnswer>

    @Query("UPDATE attempt SET syncStatus = :status WHERE id = :id")
    abstract suspend fun updateStatus(id: String, status: SyncStatus)
}
