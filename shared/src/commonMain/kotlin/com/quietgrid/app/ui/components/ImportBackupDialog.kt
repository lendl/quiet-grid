package com.quietgrid.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quietgrid.app.data.backup.BackupSummary
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.backup_dialog_backup
import com.quietgrid.shared.resources.backup_dialog_badges
import com.quietgrid.shared.resources.backup_dialog_favorites
import com.quietgrid.shared.resources.backup_dialog_games_played
import com.quietgrid.shared.resources.backup_dialog_journey_levels
import com.quietgrid.shared.resources.backup_dialog_made_on
import com.quietgrid.shared.resources.backup_dialog_mixes
import com.quietgrid.shared.resources.backup_dialog_replace
import com.quietgrid.shared.resources.backup_dialog_settings
import com.quietgrid.shared.resources.backup_dialog_this_device
import com.quietgrid.shared.resources.backup_dialog_title
import com.quietgrid.shared.resources.backup_dialog_warning
import com.quietgrid.shared.resources.backup_working
import com.quietgrid.shared.resources.common_cancel
import org.jetbrains.compose.resources.stringResource

private const val LABEL_WEIGHT = 1.4f

@Composable
fun ImportBackupDialog(
    fileName: String,
    madeOn: String,
    phone: BackupSummary,
    incoming: BackupSummary,
    replacing: Boolean,
    onCancel: () -> Unit,
    onReplace: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.backup_dialog_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text(fileName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(stringResource(Res.string.backup_dialog_made_on, madeOn), style = MaterialTheme.typography.bodySmall)
                }
                SummaryTable(phone, incoming)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(
                        stringResource(Res.string.backup_dialog_warning),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (replacing) {
                    PuzzleLoadingIndicator(Modifier.align(Alignment.CenterHorizontally), text = stringResource(Res.string.backup_working))
                }
            }
        },
        confirmButton = {
            Button(onClick = onReplace, enabled = !replacing) { Text(stringResource(Res.string.backup_dialog_replace)) }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancel, enabled = !replacing) { Text(stringResource(Res.string.common_cancel)) }
        },
    )
}

@Composable
private fun SummaryTable(phone: BackupSummary, incoming: BackupSummary) {
    Column {
        SummaryRow("", stringResource(Res.string.backup_dialog_this_device), stringResource(Res.string.backup_dialog_backup))
        HorizontalDivider()
        listOf(
            Res.string.backup_dialog_games_played to BackupSummary::gamesPlayed,
            Res.string.backup_dialog_journey_levels to BackupSummary::journeyLevels,
            Res.string.backup_dialog_badges to BackupSummary::badges,
            Res.string.backup_dialog_favorites to BackupSummary::favorites,
            Res.string.backup_dialog_mixes to BackupSummary::mixes,
            Res.string.backup_dialog_settings to BackupSummary::settings,
        ).forEach { (label, count) ->
            SummaryRow(stringResource(label), count(phone).toString(), count(incoming).toString())
        }
    }
}

@Composable
private fun SummaryRow(label: String, phone: String, incoming: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(LABEL_WEIGHT), style = MaterialTheme.typography.bodyMedium)
        listOf(phone, incoming).forEach { value ->
            Text(
                value,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
            )
        }
    }
}
