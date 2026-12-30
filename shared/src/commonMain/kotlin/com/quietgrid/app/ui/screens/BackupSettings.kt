package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.platform.DateStyle
import com.quietgrid.app.platform.configurationLocaleTag
import com.quietgrid.app.platform.formatDate
import com.quietgrid.app.platform.rememberBackupFilePicker
import com.quietgrid.app.ui.components.ImportBackupDialog
import com.quietgrid.app.ui.components.PuzzleLoadingIndicator
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.backup_export_detail
import com.quietgrid.shared.resources.backup_export_failed
import com.quietgrid.shared.resources.backup_export_label
import com.quietgrid.shared.resources.backup_import_detail
import com.quietgrid.shared.resources.backup_import_failed
import com.quietgrid.shared.resources.backup_import_label
import com.quietgrid.shared.resources.backup_imported
import com.quietgrid.shared.resources.backup_not_a_backup
import com.quietgrid.shared.resources.backup_read_failed
import com.quietgrid.shared.resources.backup_saved
import com.quietgrid.shared.resources.backup_section
import com.quietgrid.shared.resources.backup_too_new
import com.quietgrid.shared.resources.backup_working
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
internal fun BackupSettings() {
    val viewModel = appViewModel { graph -> BackupViewModel(graph.backupService, graph::afterBackupRestored) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberBackupFilePicker(onSave = viewModel::export, onOpen = viewModel::open)
    val idle = state !is BackupState.Working && state !is BackupState.Confirm

    SettingsSectionHeading(stringResource(Res.string.backup_section))
    SettingsActionRow(
        label = stringResource(Res.string.backup_export_label),
        detail = stringResource(Res.string.backup_export_detail),
        enabled = idle,
        onClick = { picker.save(backupFileName()) },
    )
    SettingsActionRow(
        label = stringResource(Res.string.backup_import_label),
        detail = stringResource(Res.string.backup_import_detail),
        enabled = idle,
        onClick = picker::open,
    )
    when (val current = state) {
        BackupState.Idle -> Unit
        BackupState.Working -> PuzzleLoadingIndicator(Modifier.padding(vertical = 8.dp), text = stringResource(Res.string.backup_working))
        is BackupState.Done -> BackupStatusText(current.message.textRes)
        is BackupState.Failed -> BackupStatusText(current.reason.textRes)
        is BackupState.Confirm -> ImportBackupDialog(
            fileName = current.fileName,
            madeOn = rememberBackupDate(current.backup.createdAt),
            phone = current.phone,
            incoming = current.incoming,
            replacing = current.replacing,
            onCancel = viewModel::cancelImport,
            onReplace = viewModel::replace,
        )
    }
}

@Composable
private fun BackupStatusText(text: StringResource) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun rememberBackupDate(createdAt: Instant): String {
    val locale = configurationLocaleTag()
    return remember(createdAt, locale) {
        formatDate(createdAt.toLocalDateTime(TimeZone.currentSystemDefault()).date, DateStyle.MEDIUM, locale)
    }
}

private val BackupMessage.textRes: StringResource
    get() = when (this) {
        BackupMessage.SAVED -> Res.string.backup_saved
        BackupMessage.IMPORTED -> Res.string.backup_imported
    }

private val BackupFailure.textRes: StringResource
    get() = when (this) {
        BackupFailure.NOT_A_BACKUP -> Res.string.backup_not_a_backup
        BackupFailure.TOO_NEW -> Res.string.backup_too_new
        BackupFailure.EXPORT_FAILED -> Res.string.backup_export_failed
        BackupFailure.READ_FAILED -> Res.string.backup_read_failed
        BackupFailure.IMPORT_FAILED -> Res.string.backup_import_failed
    }
