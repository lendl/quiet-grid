package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.standardDifficultyLabelRes
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.LocalGamePlayPreferences
import com.quietgrid.app.ui.play.PlayTimer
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
    val showMistakes = LocalGamePlayPreferences.current.showMistakes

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
        boardAspectRatio = rememberNonogramBoardAspectRatio(session?.puzzleSession?.puzzle, NONOGRAM_BOARD_PADDING),
        dockHeight = ::nonogramDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                NonogramModeDock(
                    sizeClass = sizeClass,
                    mode = viewModel.inputMode,
                    onModeChange = { viewModel.inputMode = it },
                    canUndo = viewModel.canUndo,
                    onUndo = viewModel::onUndo,
                )
            }
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = true,
                zoomable = false,
                showFrame = false,
            ) {
                session?.let { current ->
                    val puzzle = current.puzzleSession.puzzle
                    NonogramBoard(
                        puzzle = puzzle,
                        board = current.puzzleSession.board,
                        inputMode = viewModel.inputMode,
                        onTap = viewModel::onCellTap,
                        onDragPaint = viewModel::onDragPaint,
                        modifier = Modifier.padding(NONOGRAM_BOARD_PADDING),
                        clueProgress = viewModel.clueProgress,
                        activeCell = viewModel.activeCell,
                        showMistakes = showMistakes,
                        zoomable = puzzle.cols > NONOGRAM_ZOOM_MIN_COLS,
                    )
                }
            }
        },
    )
}
