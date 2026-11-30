package com.quietgrid.app.games.nonogram

import androidx.compose.runtime.Composable
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.standardDifficultyLabelRes
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.app.ui.play.playModeDockHeight
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.challenger_solved_label
import com.quietgrid.shared.resources.challenger_tier_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun NonogramChallengerPlayScreen(
    onFinished: (ChallengerResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        NonogramChallengerViewModel(
            graph.bundledFiles,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.appForeground,
        )
    }

    CollectPuzzleResult(viewModel.result, onFinished)

    PlatformBackHandler { viewModel.endRun() }

    val session = viewModel.session

    val info = if (session == null) {
        emptyList()
    } else {
        listOf(
            InfoItem.Label("${stringResource(Res.string.challenger_tier_label)}: ${stringResource(standardDifficultyLabelRes(session.tier))}"),
            InfoItem.Label("${stringResource(Res.string.challenger_solved_label)}: ${session.puzzlesSolved}"),
        )
    }

    GamePlayScaffold(
        gameId = GameId.NONOGRAM,
        timer = session?.let { PlayTimer.Countdown(it.secondsRemaining.toInt()) },
        onBack = viewModel::endRun,
        onEndPuzzle = viewModel::endRun,
        info = info,
        dockHeight = ::playModeDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                NonogramModeDock(sizeClass, viewModel.inputMode) { viewModel.inputMode = it }
            }
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = true,
                zoomable = false,
            ) {
                session?.let { current ->
                    NonogramBoard(
                        puzzle = current.puzzleSession.puzzle,
                        board = current.puzzleSession.board,
                        onTap = viewModel::onCellTap,
                        onDragPaint = viewModel::onDragPaint,
                    )
                }
            }
        },
    )
}
