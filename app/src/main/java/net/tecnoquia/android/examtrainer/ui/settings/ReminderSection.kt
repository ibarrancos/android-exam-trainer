package net.tecnoquia.android.examtrainer.ui.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.domain.model.ReminderConfig
import net.tecnoquia.android.examtrainer.notifications.ReminderNotifications

/** Qué ha pasado con la última petición del permiso de notificaciones. */
private enum class PermissionResult { NONE, DENIED, BLOCKED }

@Composable
fun ReminderSection(
    modifier: Modifier = Modifier,
    viewModel: ReminderViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val current = config ?: return
    val context = LocalContext.current

    var hasPermission by remember { mutableStateOf(ReminderNotifications.canNotify(context)) }
    var permissionResult by rememberSaveable { mutableStateOf(PermissionResult.NONE) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    // El usuario puede cambiar el permiso en los ajustes del sistema y volver a la app.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = ReminderNotifications.canNotify(context)
        if (hasPermission) permissionResult = PermissionResult.NONE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted) {
            permissionResult = PermissionResult.NONE
            viewModel.setEnabled(true)
        } else {
            // Tras denegar, si Android ya no ofrece volver a preguntar, la denegación es
            // definitiva y solo se puede cambiar desde los ajustes del sistema.
            val activity = context.findActivity()
            val canAskAgain = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                android.Manifest.permission.POST_NOTIFICATIONS,
            )
            permissionResult = if (canAskAgain) PermissionResult.DENIED else PermissionResult.BLOCKED
        }
    }

    ReminderContent(
        config = current,
        permissionResult = permissionResult,
        showRevokedWarning = current.enabled && !hasPermission,
        onToggle = { enabled ->
            when {
                !enabled -> viewModel.setEnabled(false)
                hasPermission -> viewModel.setEnabled(true)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onChangeTime = { showTimePicker = true },
        onOpenSystemSettings = { context.openNotificationSettings() },
        modifier = modifier,
    )

    if (showTimePicker) {
        TimePickerDialog(
            initialHour = current.hour,
            initialMinute = current.minute,
            onConfirm = { hour, minute ->
                showTimePicker = false
                viewModel.setTime(hour, minute)
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun ReminderContent(
    config: ReminderConfig,
    permissionResult: PermissionResult,
    showRevokedWarning: Boolean,
    onToggle: (Boolean) -> Unit,
    onChangeTime: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.reminder_switch_label), modifier = Modifier.weight(1f))
            Switch(checked = config.enabled, onCheckedChange = onToggle)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.reminder_time_label))
            OutlinedButton(onClick = onChangeTime) {
                Text(String.format(Locale.getDefault(), "%02d:%02d", config.hour, config.minute))
            }
        }
        when {
            permissionResult == PermissionResult.DENIED ->
                Text(stringResource(R.string.reminder_permission_denied), color = MaterialTheme.colorScheme.error)

            permissionResult == PermissionResult.BLOCKED -> {
                Text(stringResource(R.string.reminder_permission_blocked), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onOpenSystemSettings) {
                    Text(stringResource(R.string.reminder_open_settings))
                }
            }

            showRevokedWarning -> {
                Text(stringResource(R.string.reminder_permission_revoked), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onOpenSystemSettings) {
                    Text(stringResource(R.string.reminder_open_settings))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(initialHour, initialMinute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text(stringResource(R.string.action_accept))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
        text = { TimePicker(state = state) },
    )
}

/** Un `Context` de Compose puede venir envuelto; se desenvuelve hasta encontrar la `Activity`. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Abre la pantalla de notificaciones de esta app en los ajustes del sistema. */
private fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}
