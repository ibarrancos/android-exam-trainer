package net.tecnoquia.android.examtrainer.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tema de la pregunta respondida. Una pregunta puede tener varios, así que van en una tabla
 * aparte; así se puede agrupar por tema con un `GROUP BY`. El texto del tema se copia para
 * que el histórico no cambie si el tema cambia en el backend.
 */
@Entity(
    tableName = "attempt_answer_topic",
    foreignKeys = [
        ForeignKey(
            entity = AttemptAnswer::class,
            parentColumns = ["id"],
            childColumns = ["attemptAnswerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("attemptAnswerId")],
)
data class AttemptAnswerTopic(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attemptAnswerId: Long,
    val topicId: Int,
    val topicText: String,
)
