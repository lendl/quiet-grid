package com.quietgrid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.formatElapsed
import androidx.compose.runtime.getValue
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_continue_puzzle
import com.quietgrid.shared.resources.common_start_new_puzzle
import com.quietgrid.shared.resources.daily_replace_dialog_message
import com.quietgrid.shared.resources.replace_dialog_message
import com.quietgrid.shared.resources.replace_sheet_time_played
import com.quietgrid.shared.resources.replace_sheet_title
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReplacePuzzleSheet(
    onContinue: () -> Unit,
    onStartNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    val graph = LocalAppGraph.current
    val activeSession by graph.sessionRepository.activeSession.collectAsStateWithLifecycle(initialValue = null)
    val activeGameId = activeSession?.gameId?.let { key -> GameId.entries.firstOrNull { it.key == key } }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(Res.string.replace_sheet_title), style = MaterialTheme.typography.titleLarge)
            if (activeGameId != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GameIcon(activeGameId, size = 36.dp)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            stringResource(GameCatalog.get(activeGameId).titleRes),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            stringResource(Res.string.replace_sheet_time_played, formatElapsed((activeSession?.elapsedSeconds ?: 0.0).toInt())),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                stringResource(
                    if (activeSession?.dailyDate != null) Res.string.daily_replace_dialog_message else Res.string.replace_dialog_message,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.common_continue_puzzle))
                }
                TextButton(
                    onClick = onStartNew,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(Res.string.common_start_new_puzzle))
                }
            }
        }
    }
}
