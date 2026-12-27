package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.tecnoquia.android.examtrainer.data.local.dao.AppSettingDao
import net.tecnoquia.android.examtrainer.data.local.entity.AppSetting
import net.tecnoquia.android.examtrainer.domain.ReminderRepository
import net.tecnoquia.android.examtrainer.domain.ReminderScheduler
import net.tecnoquia.android.examtrainer.domain.model.ReminderConfig

/**
 * La configuración va en una sola fila de `app_setting` con el formato `activo,hora,minuto`
 * (por ejemplo `1,20,30`). Con una sola fila se guarda de forma atómica y `Flow` nunca emite
 * una mezcla de valores nuevos y antiguos.
 */
class ReminderRepositoryImpl @Inject constructor(
    private val dao: AppSettingDao,
    private val scheduler: ReminderScheduler,
) : ReminderRepository {

    override val config: Flow<ReminderConfig> = dao.observe(KEY_REMINDER).map(::parse)

    override suspend fun setConfig(config: ReminderConfig) {
        dao.put(AppSetting(KEY_REMINDER, format(config)))
        if (config.enabled) scheduler.schedule(config.hour, config.minute) else scheduler.cancel()
    }

    private fun format(config: ReminderConfig): String =
        "${if (config.enabled) 1 else 0},${config.hour},${config.minute}"

    /** Si falta o está corrupto, se usa la configuración por defecto (desactivado). */
    private fun parse(value: String?): ReminderConfig {
        val parts = value?.split(",") ?: return ReminderConfig()
        if (parts.size != 3) return ReminderConfig()
        val hour = parts[1].toIntOrNull()
        val minute = parts[2].toIntOrNull()
        if (hour == null || minute == null || hour !in 0..23 || minute !in 0..59) {
            return ReminderConfig()
        }
        return ReminderConfig(enabled = parts[0] == "1", hour = hour, minute = minute)
    }

    private companion object {
        const val KEY_REMINDER = "reminder"
    }
}
