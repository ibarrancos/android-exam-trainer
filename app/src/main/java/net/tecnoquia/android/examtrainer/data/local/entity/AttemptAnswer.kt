package net.tecnoquia.android.examtrainer.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Respuesta dada en un intento. Al borrar el intento se borran sus respuestas (`CASCADE`).
 * El índice sobre `attemptId` evita recorrer toda la tabla al buscar las de un intento.
 */
@Entity(
    tableName = "attempt_answer",
    foreignKeys = [
        ForeignKey(
            entity = Attempt::class,
            parentColumns = ["id"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("attemptId")],
)
data class AttemptAnswer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attemptId: String,
    val questionId: Int,
    val answerId: Int,
    val isCorrect: Boolean,
    val responseMillis: Long,
)
