package net.tecnoquia.android.examtrainer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Preferencia clave-valor. Una fila por ajuste (`key` única), con el valor como texto.
 * Cada ajuste nuevo reutiliza esta tabla sin cambiar el esquema.
 */
@Entity(tableName = "app_setting")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String,
)
