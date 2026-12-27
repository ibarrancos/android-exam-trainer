package net.tecnoquia.android.examtrainer.domain.model

/**
 * Configuración del recordatorio diario. La hora se conserva aunque el recordatorio esté
 * desactivado, para que al volver a activarlo se mantenga la elegida.
 */
data class ReminderConfig(
    val enabled: Boolean = false,
    val hour: Int = DEFAULT_HOUR,
    val minute: Int = 0,
) {
    init {
        require(hour in 0..23) { "Hora fuera de rango: $hour" }
        require(minute in 0..59) { "Minuto fuera de rango: $minute" }
    }

    companion object {
        const val DEFAULT_HOUR = 20
    }
}
