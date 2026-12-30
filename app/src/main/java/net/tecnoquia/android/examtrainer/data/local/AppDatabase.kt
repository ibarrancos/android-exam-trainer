package net.tecnoquia.android.examtrainer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import net.tecnoquia.android.examtrainer.data.local.dao.AppSettingDao
import net.tecnoquia.android.examtrainer.data.local.dao.AttemptDao
import net.tecnoquia.android.examtrainer.data.local.dao.StatisticsDao
import net.tecnoquia.android.examtrainer.data.local.entity.AppSetting
import net.tecnoquia.android.examtrainer.data.local.entity.Attempt
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswer
import net.tecnoquia.android.examtrainer.data.local.entity.AttemptAnswerTopic

/** Base de datos local de la app. Al cambiar el esquema hay que subir `version` y migrar. */
@Database(
    entities = [AppSetting::class, Attempt::class, AttemptAnswer::class, AttemptAnswerTopic::class],
    version = 3,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appSettingDao(): AppSettingDao
    abstract fun attemptDao(): AttemptDao
    abstract fun statisticsDao(): StatisticsDao
}
