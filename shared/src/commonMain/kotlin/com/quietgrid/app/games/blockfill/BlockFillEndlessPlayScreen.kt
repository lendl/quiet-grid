package com.quietgrid.app.games.blockfill

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.CrownIcon
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_endless_best_value
import com.quietgrid.shared.resources.blockfill_endless_crown_description
import org.jetbrains.compose.resources.stringResource

private val CROWN_SIZE = 16.dp

fun endlessHeaderShowsCrown(score: Int, bestAtStart: Int): Boolean = bestAtStart == 0 || score > bestAtStart

@Composable
fun BlockFillEndlessPlayScreen(
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (BlockFillEndlessResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        BlockFillEndlessViewModel(graph.sessionRepository, graph.statsRepository, resume)
    }
    CollectPuzzleResult(viewModel.result, onFinished)

    val session = viewModel.session

    BlockFillPlayLayout(
        gameId = GameId.BLOCKFILL,
        board = session?.board,
        tray = session?.tray,
        playFresh = !resume,
        onPlacePiece = viewModel::onPlacePiece,
        timer = null,
        onBack = onBack,
        onEndPuzzle = { viewModel.endRun() },
        info = if (session == null) {
            emptyList()
        } else {
            listOf(InfoItem.Custom { BlockFillEndlessStrip(session.score, session.multiplier, session.bestAtStart) })
        },
    )
}

@Composable
private fun BlockFillEndlessStrip(score: Int, multiplier: Int, bestAtStart: Int) {
    val crowned = endlessHeaderShowsCrown(score, bestAtStart)
    val crownDescription = stringResource(Res.string.blockfill_endless_crown_description)
    BlockFillStripRow {
        BlockFillScoreText(score)
        BlockFillMultiplierText(multiplier)
        if (crowned) {
            CrownIcon(
                Modifier.size(CROWN_SIZE).semantics { contentDescription = crownDescription },
                tint = MaterialTheme.colorScheme.primary,
            )
        } else {
            BlockFillStripProgress(score.toFloat() / bestAtStart)
            Text(stringResource(Res.string.blockfill_endless_best_value, bestAtStart))
        }
    }
}
