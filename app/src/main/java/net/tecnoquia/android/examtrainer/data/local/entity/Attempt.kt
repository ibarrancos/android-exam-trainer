package net.tecnoquia.android.examtrainer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Estado de envío de un intento al backend. Room guarda el nombre del valor como texto, así que
 * añadir un valor nuevo no cambia el esquema.
 *
 * - `PENDIENTE_SINCRONIZAR`: aún no se ha enviado, o el envío falló por algo temporal.
 * - `SINCRONIZADO`: el servidor lo tiene.
 * - `RECHAZADO`: el servidor lo rechazó por algo que no cambiará al reintentar (datos
 *   inválidos, examen inexistente o conflicto). Se conserva en el dispositivo pero no se reenvía.
 */
enum class SyncStatus {
    PENDIENTE_SINCRONIZAR,
    SINCRONIZADO,
    RECHAZADO,
}

/**
 * Simulacro terminado. El `id` es un UUID generado en el dispositivo y no cambia nunca: será
 * la clave que permita al backend reconocer un intento ya recibido si el envío se repite.
 *
 * El título del examen se copia aquí para que el histórico no cambie si el examen cambia.
 *
 * @property finishedAt instante de fin, en milisegundos desde 1970 (UTC).
 * @property totalSeconds reloj total del simulacro, incluido el tiempo de feedback.
 * @property averageResponseMillis media del tiempo de respuesta, sin contar el feedback.
 * @property userId `username` del usuario con sesión al terminar el simulacro; `null` si se hizo
 * como invitado. Separa las estadísticas de cada usuario en el mismo dispositivo.
 */
@Entity(tableName = "attempt")
data class Attempt(
    @PrimaryKey val id: String,
    val examId: Int,
    val title: String,
    val finishedAt: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val score: Double,
    val totalSeconds: Long,
    val averageResponseMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDIENTE_SINCRONIZAR,
    val userId: String? = null,
)
