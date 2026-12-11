package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_tryit_step_column
import com.quietgrid.shared.resources.nonogram_tryit_step_full
import com.quietgrid.shared.resources.nonogram_tryit_step_gap
import org.jetbrains.compose.resources.StringResource

private val TRY_IT_PADDING = 4.dp

data class NonogramTryItStep(val line: NonogramLine, val lineRes: StringResource)

private val TRY_IT_ENTRY = NonogramPuzzleEntry(
    id = "try-it",
    difficulty = Difficulty.EASY.key,
    rows = 3,
    cols = 3,
    solution = listOf(
        listOf(true, true, true),
        listOf(false, true, false),
        listOf(true, false, true),
    ),
)

val NONOGRAM_TRY_IT_STEPS: List<NonogramTryItStep> = listOf(
    NonogramTryItStep(NonogramLine(isRow = true, index = 0), Res.string.nonogram_tryit_step_full),
    NonogramTryItStep(NonogramLine(isRow = false, index = 1), Res.string.nonogram_tryit_step_column),
    NonogramTryItStep(NonogramLine(isRow = true, index = 2), Res.string.nonogram_tryit_step_gap),
)

fun nonogramTryItStart(): NonogramSession = createNonogramSession(TRY_IT_ENTRY)

private fun NonogramLine.cells(session: NonogramSession): List<Pair<Int, Int>> =
    if (isRow) (0 until session.puzzle.cols).map { index to it } else (0 until session.puzzle.rows).map { it to index }

fun nonogramTryItCurrentStep(session: NonogramSession): NonogramTryItStep? =
    NONOGRAM_TRY_IT_STEPS.firstOrNull { step ->
        step.line.cells(session).any { (r, c) -> (session.board[r][c] == 1) != session.solution[r][c] }
    }

val NonogramTryIt = TryItExample(firstLineRes = NONOGRAM_TRY_IT_STEPS.first().lineRes) { state -> NonogramTryItBoard(state) }

@Composable
private fun NonogramTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(nonogramTryItStart()) }
    val clueProgress = remember(session.board) { updateNonogramClueProgress(null, session.puzzle, session.board) }
    val step = nonogramTryItCurrentStep(session)

    fun commit(updated: NonogramSession?) {
        if (updated == null || state.solved) return
        session = updated
        val next = nonogramTryItCurrentStep(updated)
        if (isNonogramSolved(updated.board, updated.solution)) {
            haptics.correctFeedback()
            state.markSolved()
        } else {
            haptics.tapFeedback()
            if (next != null) state.lineRes = next.lineRes
        }
    }

    val aspect = rememberNonogramBoardAspectRatio(session.puzzle, TRY_IT_PADDING)
    Box(Modifier.fillMaxWidth().aspectRatio(aspect)) {
        NonogramBoard(
            puzzle = session.puzzle,
            board = session.board,
            inputMode = NonogramInputMode.FILL,
            onTap = { row, col -> commit(applyNonogramTap(session, row, col, NonogramInputMode.FILL)) },
            onDragPaint = { cells -> if (cells.isNotEmpty()) commit(applyNonogramPaint(session, cells, 1)) },
            modifier = Modifier.padding(TRY_IT_PADDING),
            clueProgress = clueProgress,
            showMistakes = true,
            hintEvidenceCells = if (state.solved) emptySet() else step?.line?.cells(session)?.toSet().orEmpty(),
        )
    }
}
