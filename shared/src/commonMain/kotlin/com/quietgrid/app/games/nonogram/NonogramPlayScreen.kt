package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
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
import com.quietgrid.app.ui.play.PlayHintAction
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.app.ui.play.playModeDockHeight
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_hint_complete_line_body_one
import com.quietgrid.shared.resources.nonogram_hint_complete_line_body_other
import com.quietgrid.shared.resources.nonogram_hint_complete_line_title
import com.quietgrid.shared.resources.nonogram_hint_contradiction_empty_body
import com.quietgrid.shared.resources.nonogram_hint_contradiction_fill_body
import com.quietgrid.shared.resources.nonogram_hint_contradiction_title
import com.quietgrid.shared.resources.nonogram_hint_forced_empty_body_one
import com.quietgrid.shared.resources.nonogram_hint_forced_empty_body_other
import com.quietgrid.shared.resources.nonogram_hint_forced_empty_title
import com.quietgrid.shared.resources.nonogram_hint_hide
import com.quietgrid.shared.resources.nonogram_hint_invalid_body
import com.quietgrid.shared.resources.nonogram_hint_invalid_title
import com.quietgrid.shared.resources.nonogram_hint_line_col
import com.quietgrid.shared.resources.nonogram_hint_line_row
import com.quietgrid.shared.resources.nonogram_hint_overlap_fill_body_one
import com.quietgrid.shared.resources.nonogram_hint_overlap_fill_body_other
import com.quietgrid.shared.resources.nonogram_hint_overlap_fill_title
import com.quietgrid.shared.resources.nonogram_hint_reveal_empty_body
import com.quietgrid.shared.resources.nonogram_hint_reveal_fill_body
import com.quietgrid.shared.resources.nonogram_hint_reveal_title
import com.quietgrid.shared.resources.nonogram_hint_show
import org.jetbrains.compose.resources.stringResource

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

    val hint = viewModel.nextMoveHint
    val hintActive = viewModel.nextMoveHintActive && !viewModel.isComputingHint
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
        hint = PlayHintAction(
            active = hintActive,
            busy = viewModel.isComputingHint,
            contentDescription = stringResource(if (hintActive) Res.string.nonogram_hint_hide else Res.string.nonogram_hint_show),
            onClick = { viewModel.toggleNextMoveHint() },
        ),
        hintMessage = if (hintActive && hint != null) {
            val (title, body) = resolveNonogramHintText(hint)
            PlayHintMessage(title, body)
        } else {
            null
        },
        dockHeight = ::playModeDockHeight,
        dock = { sizeClass ->
            NonogramModeDock(sizeClass, viewModel.inputMode) { viewModel.inputMode = it }
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = !resume, zoomable = false) {
                if (session != null) {
                    Box(Modifier.padding(12.dp)) {
                        NonogramBoard(
                            puzzle = session.puzzle,
                            board = session.board,
                            onTap = { row, col -> haptics.tapFeedback(); viewModel.onCellTap(row, col) },
                            onDragPaint = { cells -> haptics.tapFeedback(); viewModel.onDragPaint(cells) },
                            hintEvidenceCells = hint?.evidenceCells?.toSet() ?: emptySet(),
                            hintTargetCells = hint?.targetCells?.associate { (r, c, v) -> (r to c) to v } ?: emptyMap(),
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun nonogramLineLabel(orientation: String, index: Int): String = stringResource(
    if (orientation == "row") Res.string.nonogram_hint_line_row else Res.string.nonogram_hint_line_col,
    index + 1,
)

@Composable
private fun resolveNonogramHintText(hint: NonogramNextMoveHint): Pair<String, String> {
    val label = nonogramLineLabel(hint.lineOrientation, hint.lineIndex)
    return when (hint) {
        is NonogramInvalidBoardHint -> stringResource(Res.string.nonogram_hint_invalid_title) to
            stringResource(Res.string.nonogram_hint_invalid_body, label)

        is NonogramProgressHint -> when (hint.kind) {
            NonogramHintKind.OVERLAP_FILL -> stringResource(Res.string.nonogram_hint_overlap_fill_title) to
                if (hint.targetCount == 1) {
                    stringResource(Res.string.nonogram_hint_overlap_fill_body_one, label)
                } else {
                    stringResource(Res.string.nonogram_hint_overlap_fill_body_other, label, hint.targetCount)
                }
            NonogramHintKind.FORCED_EMPTY -> stringResource(Res.string.nonogram_hint_forced_empty_title) to
                if (hint.targetCount == 1) {
                    stringResource(Res.string.nonogram_hint_forced_empty_body_one, label)
                } else {
                    stringResource(Res.string.nonogram_hint_forced_empty_body_other, label, hint.targetCount)
                }
            NonogramHintKind.COMPLETE_LINE -> stringResource(Res.string.nonogram_hint_complete_line_title) to
                if (hint.targetCount == 1) {
                    stringResource(Res.string.nonogram_hint_complete_line_body_one, label)
                } else {
                    stringResource(Res.string.nonogram_hint_complete_line_body_other, label, hint.targetCount)
                }
        }

        is NonogramContradictionHint -> stringResource(Res.string.nonogram_hint_contradiction_title) to
            stringResource(
                if (hint.value == 1) Res.string.nonogram_hint_contradiction_fill_body else Res.string.nonogram_hint_contradiction_empty_body,
                label,
            )

        is NonogramRevealFromSolution -> stringResource(Res.string.nonogram_hint_reveal_title) to
            stringResource(if (hint.value == 1) Res.string.nonogram_hint_reveal_fill_body else Res.string.nonogram_hint_reveal_empty_body)
    }
}
