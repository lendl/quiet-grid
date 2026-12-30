package com.quietgrid.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.data.AppSettings
import com.quietgrid.app.data.GameToggle
import com.quietgrid.app.platform.formatShortTime
import com.quietgrid.app.platform.is24HourClock
import com.quietgrid.app.platform.rememberReminderPermission
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.settings_daily_reminder
import com.quietgrid.shared.resources.settings_daily_reminder_detail
import com.quietgrid.shared.resources.settings_daily_reminder_ok
import com.quietgrid.shared.resources.settings_daily_reminder_time
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsDropdownRow(
    label: String,
    value: String,
    expanded: Boolean,
    onClick: () -> Unit,
    detail: String? = null,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    emoji: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            when {
                icon != null -> Icon(icon, contentDescription = null, tint = iconTint ?: MaterialTheme.colorScheme.onSurfaceVariant)
                emoji != null -> Text(emoji, style = MaterialTheme.typography.titleMedium)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

internal val MORE_PLAY_DEFAULT_TOGGLES = listOf(
    GameToggle.MISTAKES,
    GameToggle.REDUCE_MOTION,
    GameToggle.LEFT_HANDED,
    GameToggle.PINCH_ZOOM,
    GameToggle.CONFIRM_END,
)

@Composable
internal fun SettingsSectionHeading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
    )
}

@Composable
internal fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    detail: String? = null,
    enabled: Boolean = true,
) {
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
internal fun SettingsActionRow(label: String, detail: String, enabled: Boolean, onClick: () -> Unit) {
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha))
    }
}

private const val DISABLED_ALPHA = 0.38f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DailyReminderSettings(settings: AppSettings) {
    val graph = LocalAppGraph.current
    val scope = rememberCoroutineScope()
    val permission = rememberReminderPermission(
        permissionAskedBefore = settings.dailyReminderPermissionAsked,
        onAsked = { scope.launch { graph.settingsRepository.markDailyReminderPermissionAsked() } },
        onGranted = { scope.launch { graph.settingsRepository.setDailyReminderEnabled(true) } },
    )
    var showTimePicker by remember { mutableStateOf(false) }

    val active = settings.dailyReminderEnabled && permission.granted

    SettingsToggleRow(
        label = stringResource(Res.string.settings_daily_reminder),
        detail = stringResource(Res.string.settings_daily_reminder_detail),
        checked = active,
        onCheckedChange = { turnOn ->
            if (!turnOn) {
                scope.launch { graph.settingsRepository.setDailyReminderEnabled(false) }
            } else if (permission.granted) {
                scope.launch { graph.settingsRepository.setDailyReminderEnabled(true) }
            } else {
                scope.launch { graph.settingsRepository.setDailyReminderEnabled(true) }
                permission.request()
            }
        },
    )

    val timeText = formatShortTime(settings.dailyReminderTime)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = active) { showTimePicker = true }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val alpha = if (active) 1f else 0.38f
        Text(
            stringResource(Res.string.settings_daily_reminder_time),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
        )
        Text(
            timeText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
        )
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = settings.dailyReminderTime.hour,
            initialMinute = settings.dailyReminderTime.minute,
            is24Hour = is24HourClock(),
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    scope.launch { graph.settingsRepository.setDailyReminderTime(LocalTime(pickerState.hour, pickerState.minute)) }
                }) { Text(stringResource(Res.string.settings_daily_reminder_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(Res.string.common_cancel)) }
            },
            text = { TimePicker(state = pickerState) },
        )
    }
}
