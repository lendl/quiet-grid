package com.quietgrid.app.ui.crash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.crash_not_now
import com.quietgrid.shared.resources.crash_progress_kept
import com.quietgrid.shared.resources.crash_progress_lost
import com.quietgrid.shared.resources.crash_report_body
import com.quietgrid.shared.resources.crash_send_report
import com.quietgrid.shared.resources.crash_share_title
import com.quietgrid.shared.resources.crash_start_fresh
import com.quietgrid.shared.resources.crash_startup_body
import com.quietgrid.shared.resources.crash_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun CrashReportDialog(
    prompt: CrashPrompt,
    onSendReport: (chooserTitle: String) -> Unit,
    onStartFresh: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shareTitle = stringResource(Res.string.crash_share_title)
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(stringResource(Res.string.crash_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    prompt.startupLoop -> Text(stringResource(Res.string.crash_startup_body), style = MaterialTheme.typography.bodyMedium)
                    prompt.progress == CrashProgress.KEPT -> Text(stringResource(Res.string.crash_progress_kept), style = MaterialTheme.typography.bodyMedium)
                    prompt.progress == CrashProgress.LOST -> Text(stringResource(Res.string.crash_progress_lost), style = MaterialTheme.typography.bodyMedium)
                    else -> Unit
                }
                Text(
                    stringResource(Res.string.crash_report_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            if (prompt.startupLoop) {
                TextButton(onClick = onStartFresh) { Text(stringResource(Res.string.crash_start_fresh)) }
            } else {
                TextButton(onClick = { onSendReport(shareTitle) }) { Text(stringResource(Res.string.crash_send_report)) }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text(stringResource(Res.string.crash_not_now)) }
                if (prompt.startupLoop) {
                    TextButton(onClick = { onSendReport(shareTitle) }) { Text(stringResource(Res.string.crash_send_report)) }
                }
            }
        },
    )
}
