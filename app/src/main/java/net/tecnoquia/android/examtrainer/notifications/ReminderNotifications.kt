package net.tecnoquia.android.examtrainer.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import net.tecnoquia.android.examtrainer.MainActivity
import net.tecnoquia.android.examtrainer.R

private const val CHANNEL_ID = "training_reminder"
private const val NOTIFICATION_ID = 1

/**
 * Canal y notificación del recordatorio. Un canal agrupa notificaciones del mismo tipo y es lo
 * que el usuario ve en los ajustes del sistema para silenciarlas; desde Android 8 es obligatorio.
 */
object ReminderNotifications {

    /** Crea el canal. Es seguro llamarlo varias veces: si ya existe, no cambia nada. */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.reminder_channel_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** En Android 13+ hace falta el permiso concedido; antes de eso siempre está permitido. */
    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Muestra el recordatorio; si no hay permiso, no hace nada. */
    fun show(context: Context) {
        if (!canNotify(context)) return
        // Al tocar la notificación se abre la app. El PendingIntent es un "permiso" que se
        // entrega al sistema para lanzar esta actividad en nuestro nombre.
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.reminder_notification_title))
            .setContentText(context.getString(R.string.reminder_notification_text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
