package net.tecnoquia.android.examtrainer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import net.tecnoquia.android.examtrainer.data.local.dao.AppSettingDao
import net.tecnoquia.android.examtrainer.data.local.entity.AppSetting

/** Base de datos local de la app. Al cambiar el esquema hay que subir `version` y migrar. */
@Database(entities = [AppSetting::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appSettingDao(): AppSettingDao
}
