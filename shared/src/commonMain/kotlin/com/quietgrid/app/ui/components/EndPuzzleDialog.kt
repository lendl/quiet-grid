package com.quietgrid.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.puzzle_play_end_dialog_confirm
import com.quietgrid.shared.resources.puzzle_play_end_dialog_message
import com.quietgrid.shared.resources.puzzle_play_end_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun EndPuzzleDialog(visible: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    if (!visible) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.puzzle_play_end_dialog_title)) },
        text = { Text(stringResource(Res.string.puzzle_play_end_dialog_message)) },
        confirmButton = {
            Button(onClick = onConfirm) { Text(stringResource(Res.string.puzzle_play_end_dialog_confirm)) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
        },
    )
}
