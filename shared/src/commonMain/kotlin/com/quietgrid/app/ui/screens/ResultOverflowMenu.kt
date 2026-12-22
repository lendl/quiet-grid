package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.configurationLocaleTag
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.FeedbackLinks
import com.quietgrid.app.core.buildPuzzleReport
import com.quietgrid.app.data.PlayRecord
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.mix_add_to_mix
import com.quietgrid.shared.resources.report_puzzle_problem
import com.quietgrid.shared.resources.result_game_page
import com.quietgrid.shared.resources.result_more_options
import org.jetbrains.compose.resources.stringResource

@Composable
fun ResultOverflowMenu(
    gameId: GameId,
    difficulty: Difficulty,
    onAddToMix: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenGamePage: (() -> Unit)? = null,
) {
    val language = configurationLocaleTag()
    val graph = LocalAppGraph.current
    val records by remember(graph, gameId) { graph.playHistoryRepository.recordsFor(gameId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var menuOpen by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<FeedbackLinks?>(null) }

    fun reportProblem() {
        val latest = records
            .filter { !it.isChallenger && it.difficulty == difficulty.key }
            .maxByOrNull { it.timestampMillis }
        feedback = buildPuzzleReport(
            gameKey = gameId.key,
            difficultyKey = difficulty.key,
            puzzleId = latest?.puzzleId,
            dailyDate = latest?.dailyDate,
            result = latest?.resultLabel() ?: "unknown",
            appVersion = graph.appInfo.versionName,
            appLanguage = language,
            system = graph.appInfo.system,
            device = graph.appInfo.device,
        ).links
    }

    Box(modifier) {
        IconButton(onClick = { menuOpen = true }) {
            Icon(
                Icons.Filled.MoreVert,
                contentDescription = stringResource(Res.string.result_more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            if (onOpenGamePage != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.result_game_page)) },
                    leadingIcon = { Icon(Icons.Outlined.GridView, contentDescription = null) },
                    onClick = {
                        menuOpen = false
                        onOpenGamePage()
                    },
                )
                HorizontalDivider()
            }
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.mix_add_to_mix)) },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null) },
                onClick = {
                    menuOpen = false
                    onAddToMix()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.report_puzzle_problem)) },
                leadingIcon = { Icon(Icons.Outlined.Flag, contentDescription = null) },
                onClick = {
                    menuOpen = false
                    reportProblem()
                },
            )
        }
    }
    FeedbackChannelSheet(links = feedback, onDismiss = { feedback = null })
}

private fun PlayRecord.resultLabel(): String = when {
    solved -> "solved"
    lossReason != null -> "lost ($lossReason)"
    else -> "lost"
}
