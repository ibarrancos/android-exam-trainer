package net.tecnoquia.android.examtrainer.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.data.local.entity.Attempt

/**
 * Totales de todos los intentos. Las medias son `null` cuando no hay intentos, porque
 * `AVG` y `MAX` de cero filas devuelven `NULL` en SQL.
 */
data class SummaryRow(
    val attempts: Int,
    val averageScore: Double?,
    val bestScore: Double?,
    val averageResponseMillis: Double?,
)

/** Respuestas y fallos de un tema, sumando todos los intentos. */
data class TopicRow(
    val topicId: Int,
    val topicText: String,
    val answered: Int,
    val wrongCount: Int,
    val averageResponseMillis: Double,
)

/**
 * Consultas agregadas para la pantalla de estadísticas. Cada una recibe el usuario de la sesión
 * (`null` = invitado) y solo cuenta sus intentos. Se compara con `IS` y no con `=`, porque en
 * SQL `NULL = NULL` no es verdadero y los intentos de invitado nunca coincidirían.
 *
 * Devuelven `Flow`: Room vuelve a emitir cuando cambian las tablas consultadas, así que la
 * pantalla se actualiza sola al guardar un intento nuevo.
 */
@Dao
interface StatisticsDao {

    @Query(
        """
        SELECT COUNT(*) AS attempts,
               AVG(score) AS averageScore,
               MAX(score) AS bestScore,
               (SELECT AVG(r.responseMillis)
                  FROM attempt_answer r
                  JOIN attempt i ON i.id = r.attemptId
                 WHERE i.userId IS :userId) AS averageResponseMillis
        FROM attempt
        WHERE userId IS :userId
        """,
    )
    fun observeSummary(userId: String?): Flow<SummaryRow>

    /** Los intentos del usuario, del más reciente al más antiguo. */
    @Query("SELECT * FROM attempt WHERE userId IS :userId ORDER BY finishedAt DESC")
    fun observeAttempts(userId: String?): Flow<List<Attempt>>

    /**
     * Temas con al menos un fallo, de más a menos fallos. Una pregunta con varios temas cuenta
     * en cada uno. `MAX(topicText)` fija un texto concreto si el mismo tema se guardó con
     * textos distintos en intentos diferentes.
     */
    @Query(
        """
        SELECT t.topicId AS topicId,
               MAX(t.topicText) AS topicText,
               COUNT(*) AS answered,
               SUM(CASE WHEN a.isCorrect = 0 THEN 1 ELSE 0 END) AS wrongCount,
               AVG(a.responseMillis) AS averageResponseMillis
        FROM attempt_answer a
        JOIN attempt_answer_topic t ON t.attemptAnswerId = a.id
        JOIN attempt i ON i.id = a.attemptId
        WHERE i.userId IS :userId
        GROUP BY t.topicId
        HAVING wrongCount > 0
        ORDER BY wrongCount DESC, answered DESC
        LIMIT :limit
        """,
    )
    fun observeTopicsWithMostErrors(userId: String?, limit: Int): Flow<List<TopicRow>>
}
