package com.quietgrid.app.games.sudoku

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.standardDifficultyLabelRes
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.app.ui.play.heartsInfo
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.challenger_solved_label
import com.quietgrid.shared.resources.challenger_tier_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun SudokuChallengerPlayScreen(
    onFinished: (ChallengerResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        SudokuChallengerViewModel(
            graph.bundledFiles,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.appForeground,
        )
    }

    CollectPuzzleResult(viewModel.result, onFinished)

    PlatformBackHandler { viewModel.endRun() }

    val session = viewModel.session
    val haptics = rememberHapticController()
    var boardFlashTrigger by remember { mutableStateOf(0) }
    LaunchedEffect(viewModel.wrongMoveTrigger) {
        if (viewModel.wrongMoveTrigger > 0) {
            haptics.incorrectFeedback()
            boardFlashTrigger++
        }
    }

    val info = if (session == null) {
        emptyList()
    } else {
        listOf(
            heartsInfo(session.livesRemaining, SUDOKU_CHALLENGER_STARTING_LIVES),
            InfoItem.Label("${stringResource(Res.string.challenger_tier_label)}: ${stringResource(standardDifficultyLabelRes(session.tier))}"),
            InfoItem.Label("${stringResource(Res.string.challenger_solved_label)}: ${session.puzzlesSolved}"),
        )
    }

    GamePlayScaffold(
        gameId = GameId.SUDOKU,
        timer = session?.let { PlayTimer.Countdown(it.secondsRemaining.toInt()) },
        onBack = viewModel::endRun,
        onEndPuzzle = viewModel::endRun,
        info = info,
        dockHeight = ::sudokuDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                SudokuDock(
                    sizeClass,
                    sudokuDockModel(
                        session = session.puzzleSession,
                        selectedCell = viewModel.selectedCell,
                        canUndo = viewModel.canUndo,
                        onDigit = viewModel::onPressDigit,
                        onClear = viewModel::onClearCell,
                        onToggleNoteMode = viewModel::onToggleNoteMode,
                        onToggleAutoCandidateMode = viewModel::onToggleAutoCandidateMode,
                        onUndo = viewModel::onUndo,
                    ),
                )
            }
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = true,
                flashTrigger = boardFlashTrigger,
                resetTrigger = session?.puzzlesSolved ?: 0,
            ) {
                session?.let { current ->
                    SudokuGrid(
                        board = current.puzzleSession.board,
                        givens = current.puzzleSession.puzzle.givens,
                        notes = current.puzzleSession.notes,
                        finishedCells = current.puzzleSession.finishedCells,
                        selectedCell = viewModel.selectedCell,
                        feedbackCorrectRows = emptySet(),
                        feedbackCorrectCols = emptySet(),
                        feedbackCorrectBoxes = emptySet(),
                        feedbackIncorrectRows = emptySet(),
                        feedbackIncorrectCols = emptySet(),
                        feedbackIncorrectBoxes = emptySet(),
                        onCellPress = viewModel::onCellPress,
                    )
                }
            }
        },
    )
}
