package net.tecnoquia.android.examtrainer.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import net.tecnoquia.android.examtrainer.data.local.entity.AppSetting

@Dao
interface AppSettingDao {

    /** Emite el valor cada vez que cambia; `null` si el ajuste no existe. */
    @Query("SELECT value FROM app_setting WHERE key = :key")
    fun observe(key: String): Flow<String?>

    @Query("SELECT value FROM app_setting WHERE key = :key")
    suspend fun get(key: String): String?

    /** Inserta la fila o la actualiza si la clave ya existe. */
    @Upsert
    suspend fun put(setting: AppSetting)

    @Query("DELETE FROM app_setting WHERE key = :key")
    suspend fun delete(key: String)
}
