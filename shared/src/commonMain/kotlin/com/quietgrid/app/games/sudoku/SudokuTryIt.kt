package com.quietgrid.app.games.sudoku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.sudoku.SudokuGrid
import com.quietgrid.engine.sudoku.SudokuLayout
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.sudoku_tryit_step_box
import com.quietgrid.shared.resources.sudoku_tryit_step_column
import com.quietgrid.shared.resources.sudoku_tryit_step_row
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

private const val TRY_IT_SIZE = 4
private const val TRY_IT_FEEDBACK_MS = 600L
private val TRY_IT_LAYOUT = SudokuLayout.forSize(TRY_IT_SIZE)

enum class SudokuTryItHouse { ROW, COLUMN, BOX }

data class SudokuTryItStep(
    val cell: Pair<Int, Int>,
    val house: SudokuTryItHouse,
    val lineRes: StringResource,
)

val SUDOKU_TRY_IT_SOLUTION: SudokuGrid = listOf(
    listOf(1, 2, 3, 4),
    listOf(3, 4, 1, 2),
    listOf(2, 1, 4, 3),
    listOf(4, 3, 2, 1),
)

val SUDOKU_TRY_IT_STEPS: List<SudokuTryItStep> = listOf(
    SudokuTryItStep(cell = 0 to 3, house = SudokuTryItHouse.ROW, lineRes = Res.string.sudoku_tryit_step_row),
    SudokuTryItStep(cell = 2 to 0, house = SudokuTryItHouse.COLUMN, lineRes = Res.string.sudoku_tryit_step_column),
    SudokuTryItStep(cell = 2 to 3, house = SudokuTryItHouse.BOX, lineRes = Res.string.sudoku_tryit_step_box),
)

val SUDOKU_TRY_IT_GIVENS: SudokuGrid = SUDOKU_TRY_IT_SOLUTION.mapIndexed { r, line ->
    line.mapIndexed { c, value -> if (SUDOKU_TRY_IT_STEPS.any { it.cell == r to c }) null else value }
}

fun sudokuTryItCurrentStep(board: SudokuGrid): SudokuTryItStep? =
    SUDOKU_TRY_IT_STEPS.firstOrNull { step ->
        val (row, col) = step.cell
        board[row][col] != SUDOKU_TRY_IT_SOLUTION[row][col]
    }

fun sudokuTryItHouseCells(step: SudokuTryItStep): Set<Pair<Int, Int>> {
    val (row, col) = step.cell
    val box = sudokuBoxIndex(row, col, TRY_IT_LAYOUT)
    return (0 until TRY_IT_SIZE).flatMap { r -> (0 until TRY_IT_SIZE).map { c -> r to c } }
        .filter { (r, c) ->
            when (step.house) {
                SudokuTryItHouse.ROW -> r == row
                SudokuTryItHouse.COLUMN -> c == col
                SudokuTryItHouse.BOX -> sudokuBoxIndex(r, c, TRY_IT_LAYOUT) == box
            }
        }
        .toSet()
}

private data class SudokuTryItFeedback(val rows: Set<Int> = emptySet(), val cols: Set<Int> = emptySet(), val boxes: Set<Int> = emptySet())

private fun SudokuTryItStep.feedback(): SudokuTryItFeedback {
    val (row, col) = cell
    return when (house) {
        SudokuTryItHouse.ROW -> SudokuTryItFeedback(rows = setOf(row))
        SudokuTryItHouse.COLUMN -> SudokuTryItFeedback(cols = setOf(col))
        SudokuTryItHouse.BOX -> SudokuTryItFeedback(boxes = setOf(sudokuBoxIndex(row, col, TRY_IT_LAYOUT)))
    }
}

private val TRY_IT_NO_NOTES = List(TRY_IT_SIZE) { List(TRY_IT_SIZE) { emptySet<Int>() } }

val SudokuTryIt = TryItExample(firstLineRes = SUDOKU_TRY_IT_STEPS.first().lineRes) { state -> SudokuTryItBoard(state) }

@Composable
private fun SudokuTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var board by remember { mutableStateOf(SUDOKU_TRY_IT_GIVENS) }
    var picked by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var lastPlaced by remember { mutableStateOf<SudokuTryItStep?>(null) }
    var correct by remember { mutableStateOf(SudokuTryItFeedback()) }
    var incorrect by remember { mutableStateOf(SudokuTryItFeedback()) }
    val focus = picked?.let { cell -> SUDOKU_TRY_IT_STEPS.firstOrNull { it.cell == cell } } ?: sudokuTryItCurrentStep(board)

    LaunchedEffect(board) {
        val placed = lastPlaced ?: return@LaunchedEffect
        val (row, col) = placed.cell
        delay(SUDOKU_VALIDATION_DELAY_MS)
        when {
            board[row][col] != SUDOKU_TRY_IT_SOLUTION[row][col] -> {
                incorrect = placed.feedback()
                haptics.incorrectFeedback()
            }
            sudokuTryItCurrentStep(board) == null -> {
                correct = SudokuTryItFeedback(rows = board.indices.toSet())
                haptics.correctFeedback()
                state.markSolved()
            }
            else -> {
                correct = placed.feedback()
                haptics.correctFeedback()
            }
        }
        delay(TRY_IT_FEEDBACK_MS)
        correct = SudokuTryItFeedback()
        incorrect = SudokuTryItFeedback()
    }

    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            SudokuGrid(
                board = board,
                givens = SUDOKU_TRY_IT_GIVENS,
                notes = TRY_IT_NO_NOTES,
                finishedCells = List(TRY_IT_SIZE) { List(TRY_IT_SIZE) { state.solved } },
                selectedCell = null,
                feedbackCorrectRows = correct.rows,
                feedbackCorrectCols = correct.cols,
                feedbackCorrectBoxes = correct.boxes,
                feedbackIncorrectRows = incorrect.rows,
                feedbackIncorrectCols = incorrect.cols,
                feedbackIncorrectBoxes = incorrect.boxes,
                hintTargetCells = setOfNotNull(focus?.cell),
                hintEvidenceCells = focus?.let { sudokuTryItHouseCells(it) - it.cell }.orEmpty(),
                onCellPress = { row, col ->
                    val pressed = SUDOKU_TRY_IT_STEPS.firstOrNull { it.cell == row to col }
                    if (!state.solved && pressed != null) {
                        haptics.tapFeedback()
                        picked = pressed.cell
                        state.lineRes = pressed.lineRes
                    }
                },
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (digit in 1..TRY_IT_SIZE) {
                SudokuPadButton(
                    active = focus != null && board[focus.cell.first][focus.cell.second] == digit,
                    enabled = focus != null && !state.solved,
                    onClick = {
                        if (focus != null) {
                            haptics.tapFeedback()
                            val (row, col) = focus.cell
                            val updated = board.mapIndexed { r, line ->
                                if (r != row) line else line.mapIndexed { c, v -> if (c == col) digit else v }
                            }
                            lastPlaced = focus
                            picked = null
                            board = updated
                            sudokuTryItCurrentStep(updated)?.let { state.lineRes = it.lineRes }
                        }
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    Text(digit.toString(), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}
