package com.quietgrid.app.games.killersudoku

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
import com.quietgrid.app.games.sudoku.SudokuPadButton
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.killersudoku.KillerCageLayout
import com.quietgrid.engine.killersudoku.KillerSudokuCage
import com.quietgrid.engine.sudoku.SudokuGrid
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.killersudoku_tryit_step_again
import com.quietgrid.shared.resources.killersudoku_tryit_step_cage
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

private const val TRY_IT_SIZE = 9
private const val TRY_IT_FEEDBACK_MS = 600L
private const val TRY_IT_VALIDATION_MS = 800L
private val TRY_IT_BOARD_WIDTH = 320.dp

data class KillerSudokuTryItStep(val cell: Pair<Int, Int>, val lineRes: StringResource)

val KILLER_SUDOKU_TRY_IT_SOLUTION: List<List<Int>> = List(TRY_IT_SIZE) { r ->
    List(TRY_IT_SIZE) { c -> (r * 3 + r / 3 + c) % TRY_IT_SIZE + 1 }
}

val KILLER_SUDOKU_TRY_IT_LAYOUT: KillerCageLayout = KillerCageLayout(
    (0 until TRY_IT_SIZE).flatMap { r ->
        listOf(0, 2, 4, 6, 8).map { c ->
            val cols = if (c == TRY_IT_SIZE - 1) listOf(c) else listOf(c, c + 1)
            KillerSudokuCage(sum = cols.sumOf { KILLER_SUDOKU_TRY_IT_SOLUTION[r][it] }, cells = cols.map { r * TRY_IT_SIZE + it })
        }
    },
)

val KILLER_SUDOKU_TRY_IT_STEPS: List<KillerSudokuTryItStep> = listOf(
    KillerSudokuTryItStep(cell = 4 to 4, lineRes = Res.string.killersudoku_tryit_step_cage),
    KillerSudokuTryItStep(cell = 1 to 1, lineRes = Res.string.killersudoku_tryit_step_again),
)

val KILLER_SUDOKU_TRY_IT_START: SudokuGrid = KILLER_SUDOKU_TRY_IT_SOLUTION.mapIndexed { r, line ->
    line.mapIndexed { c, value -> if (KILLER_SUDOKU_TRY_IT_STEPS.any { it.cell == r to c }) null else value }
}

fun killerSudokuTryItCurrentStep(board: SudokuGrid): KillerSudokuTryItStep? =
    KILLER_SUDOKU_TRY_IT_STEPS.firstOrNull { (cell) -> board[cell.first][cell.second] != KILLER_SUDOKU_TRY_IT_SOLUTION[cell.first][cell.second] }

private val TRY_IT_LOCKED = List(TRY_IT_SIZE) { r -> List(TRY_IT_SIZE) { c -> KILLER_SUDOKU_TRY_IT_STEPS.none { it.cell == r to c } } }
private val TRY_IT_NO_NOTES = List(TRY_IT_SIZE) { List(TRY_IT_SIZE) { emptySet<Int>() } }

val KillerSudokuTryIt = TryItExample(
    firstLineRes = KILLER_SUDOKU_TRY_IT_STEPS.first().lineRes,
    boardMaxWidth = TRY_IT_BOARD_WIDTH,
) { state -> KillerSudokuTryItBoard(state) }

@Composable
private fun KillerSudokuTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var board by remember { mutableStateOf(KILLER_SUDOKU_TRY_IT_START) }
    var picked by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var lastPlaced by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var correctRows by remember { mutableStateOf(emptySet<Int>()) }
    var incorrectRows by remember { mutableStateOf(emptySet<Int>()) }
    val focus = picked?.let { cell -> KILLER_SUDOKU_TRY_IT_STEPS.firstOrNull { it.cell == cell } } ?: killerSudokuTryItCurrentStep(board)
    val focusCage = focus?.let { KILLER_SUDOKU_TRY_IT_LAYOUT.cageOfCell[it.cell.first * TRY_IT_SIZE + it.cell.second] }

    LaunchedEffect(board) {
        val (row, col) = lastPlaced ?: return@LaunchedEffect
        delay(TRY_IT_VALIDATION_MS)
        when {
            board[row][col] != KILLER_SUDOKU_TRY_IT_SOLUTION[row][col] -> {
                incorrectRows = setOf(row)
                haptics.incorrectFeedback()
            }
            killerSudokuTryItCurrentStep(board) == null -> {
                correctRows = board.indices.toSet()
                haptics.correctFeedback()
                state.markSolved()
            }
            else -> {
                correctRows = setOf(row)
                haptics.correctFeedback()
            }
        }
        delay(TRY_IT_FEEDBACK_MS)
        correctRows = emptySet()
        incorrectRows = emptySet()
    }

    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            KillerSudokuGrid(
                layout = KILLER_SUDOKU_TRY_IT_LAYOUT,
                board = board,
                notes = TRY_IT_NO_NOTES,
                finishedCells = if (state.solved) List(TRY_IT_SIZE) { List(TRY_IT_SIZE) { true } } else TRY_IT_LOCKED,
                selectedCell = focus?.cell,
                feedbackCorrectRows = correctRows,
                feedbackCorrectCols = emptySet(),
                feedbackCorrectBoxes = emptySet(),
                feedbackIncorrectRows = incorrectRows,
                feedbackIncorrectCols = emptySet(),
                feedbackIncorrectBoxes = emptySet(),
                onCellPress = { row, col ->
                    val pressed = KILLER_SUDOKU_TRY_IT_STEPS.firstOrNull { it.cell == row to col }
                    if (!state.solved && pressed != null) {
                        haptics.tapFeedback()
                        picked = pressed.cell
                        state.lineRes = pressed.lineRes
                    }
                },
                hint = focusCage?.let { KillerSudokuCageConflictHint(cage = it, sum = KILLER_SUDOKU_TRY_IT_LAYOUT.cages[it].sum) },
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).height(44.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                            lastPlaced = focus.cell
                            picked = null
                            board = updated
                            killerSudokuTryItCurrentStep(updated)?.let { state.lineRes = it.lineRes }
                        }
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    Text(digit.toString(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}
