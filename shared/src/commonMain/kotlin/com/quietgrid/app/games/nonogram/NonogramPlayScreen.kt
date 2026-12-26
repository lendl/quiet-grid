package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.LocalGamePlayPreferences
import com.quietgrid.app.ui.play.PlayHintAction
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.engine.nonogram.NonogramLineConflict
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_mistake_block_too_long
import com.quietgrid.shared.resources.nonogram_mistake_no_fit
import com.quietgrid.shared.resources.nonogram_mistake_title
import com.quietgrid.shared.resources.nonogram_mistake_too_many_filled
import com.quietgrid.shared.resources.nonogram_hint_hide
import com.quietgrid.shared.resources.nonogram_hint_show
import org.jetbrains.compose.resources.stringResource

val NONOGRAM_BOARD_PADDING = 2.dp
const val NONOGRAM_ZOOM_MIN_COLS = 10

@Composable
fun NonogramPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (NonogramResult) -> Unit,
    journey: JourneyRequest? = null,
    onRestarted: () -> Unit = {},
) {
    val viewModel = appViewModel { graph ->
        NonogramPlayViewModel(
            graph.bundledFiles,
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.journeyProgressRepository,
            graph.badgeRepository,
            graph.appForeground,
            graph.motionSettings,
            difficulty,
            resume,
            journey,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    CollectPuzzleResult(viewModel.restarts) { onRestarted() }
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session
    val haptics = rememberHapticController()
    val showMistakes = LocalGamePlayPreferences.current.showMistakes
    SideEffect { viewModel.showMistakes = showMistakes }

    val hint = viewModel.nextMoveHint
    val hintActive = viewModel.nextMoveHintActive && !viewModel.isComputingHint
    val mistake = viewModel.mistakeNotice?.takeIf { showMistakes }
    GamePlayScaffold(
        gameId = GameId.NONOGRAM,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        onRestartPuzzle = if (journey != null) viewModel::restartPuzzle else null,
        restarting = viewModel.restarting,
        finishing = finishing,
        foldRows = session?.puzzle?.rows,
        foldCols = session?.puzzle?.cols,
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        boardAspectRatio = rememberNonogramBoardAspectRatio(session?.puzzle, NONOGRAM_BOARD_PADDING),
        hint = PlayHintAction(
            active = hintActive,
            busy = viewModel.isComputingHint,
            contentDescription = stringResource(if (hintActive) Res.string.nonogram_hint_hide else Res.string.nonogram_hint_show),
            onClick = { viewModel.toggleNextMoveHint() },
        ),
        hintMessage = if (hintActive && hint != null) nonogramHintMessage(hint) else null,
        notice = mistake?.let { resolveNonogramMistakeText(it) },
        noticesEnabled = showMistakes,
        dockHeight = ::nonogramDockHeight,
        dock = { sizeClass ->
            NonogramModeDock(
                sizeClass = sizeClass,
                mode = viewModel.inputMode,
                onModeChange = viewModel::selectInputMode,
                canUndo = viewModel.canUndo,
                onUndo = { haptics.tapFeedback(); viewModel.onUndo() },
            )
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = !resume, zoomable = false, showFrame = false) {
                if (session != null) {
                    NonogramBoard(
                        puzzle = session.puzzle,
                        board = session.board,
                        inputMode = viewModel.inputMode,
                        onTap = { row, col -> haptics.tapFeedback(); viewModel.onCellTap(row, col) },
                        onDragPaint = { cells -> haptics.tapFeedback(); viewModel.onDragPaint(cells) },
                        modifier = Modifier.padding(NONOGRAM_BOARD_PADDING),
                        clueProgress = viewModel.clueProgress,
                        activeCell = viewModel.activeCell,
                        showMistakes = showMistakes,
                        zoomable = session.puzzle.cols > NONOGRAM_ZOOM_MIN_COLS,
                        hintEvidenceCells = hint?.evidenceCells?.toSet() ?: emptySet(),
                        hintTargetCells = hint?.targetCells?.associate { (r, c, v) -> (r to c) to v } ?: emptyMap(),
                    )
                }
            }
        },
    )
}

@Composable
private fun resolveNonogramMistakeText(notice: NonogramMistakeNotice): PlayHintMessage {
    val reason = when (notice.conflict) {
        NonogramLineConflict.TOO_MANY_FILLED -> Res.string.nonogram_mistake_too_many_filled
        NonogramLineConflict.BLOCK_TOO_LONG -> Res.string.nonogram_mistake_block_too_long
        NonogramLineConflict.NO_FIT -> Res.string.nonogram_mistake_no_fit
    }
    return PlayHintMessage(stringResource(Res.string.nonogram_mistake_title, nonogramLineLabel(notice.line)), stringResource(reason))
}
