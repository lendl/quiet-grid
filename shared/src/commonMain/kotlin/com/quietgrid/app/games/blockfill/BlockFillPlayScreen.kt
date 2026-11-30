package com.quietgrid.app.games.blockfill

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_target_value
import org.jetbrains.compose.resources.stringResource

@Composable
fun BlockFillPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (BlockFillResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        BlockFillPlayViewModel(
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.badgeRepository,
            graph.appForeground,
            graph.motionSettings,
            difficulty,
            resume,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session

    BlockFillPlayLayout(
        gameId = GameId.BLOCKFILL,
        board = session?.board,
        tray = session?.tray,
        playFresh = !resume,
        onPlacePiece = viewModel::onPlacePiece,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        finishing = finishing,
        info = if (session == null) {
            emptyList()
        } else {
            val target = session.puzzle.scoreTarget
            listOf(
                InfoItem.Custom {
                    BlockFillStripRow {
                        BlockFillScoreText(session.score)
                        Text(stringResource(Res.string.blockfill_target_value, target))
                        BlockFillStripProgress(if (target > 0) session.score.toFloat() / target else 0f)
                        if (session.multiplier > 1) BlockFillMultiplierText(session.multiplier)
                    }
                },
            )
        },
    )
}
