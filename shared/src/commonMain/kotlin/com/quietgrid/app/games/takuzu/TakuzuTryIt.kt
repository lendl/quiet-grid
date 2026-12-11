package com.quietgrid.app.games.takuzu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.takuzu.TakuzuGrid
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.takuzu_tryit_step_balance
import com.quietgrid.shared.resources.takuzu_tryit_step_pairs
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

private const val TRY_IT_SIZE = 4
private const val TRY_IT_FEEDBACK_MS = 600L

data class TakuzuTryItStep(
    val cell: Pair<Int, Int>,
    val evidence: Set<Pair<Int, Int>>,
    val lineRes: StringResource,
)

val TAKUZU_TRY_IT_SOLUTION: TakuzuGrid = listOf(
    listOf(0, 0, 1, 1),
    listOf(1, 1, 0, 0),
    listOf(0, 1, 1, 0),
    listOf(1, 0, 0, 1),
)

val TAKUZU_TRY_IT_STEPS: List<TakuzuTryItStep> = listOf(
    TakuzuTryItStep(cell = 0 to 2, evidence = setOf(0 to 0, 0 to 1), lineRes = Res.string.takuzu_tryit_step_pairs),
    TakuzuTryItStep(cell = 3 to 1, evidence = setOf(3 to 0, 3 to 2, 3 to 3), lineRes = Res.string.takuzu_tryit_step_balance),
)

fun takuzuTryItStart(): TakuzuGrid = TAKUZU_TRY_IT_SOLUTION.mapIndexed { r, line ->
    line.mapIndexed { c, value -> if (TAKUZU_TRY_IT_STEPS.any { it.cell == r to c }) null else value }
}

fun takuzuTryItCurrentStep(board: TakuzuGrid): TakuzuTryItStep? =
    TAKUZU_TRY_IT_STEPS.firstOrNull { step ->
        val (row, col) = step.cell
        board[row][col] != TAKUZU_TRY_IT_SOLUTION[row][col]
    }

private val TRY_IT_GIVEN = List(TRY_IT_SIZE) { r -> List(TRY_IT_SIZE) { c -> TAKUZU_TRY_IT_STEPS.none { it.cell == r to c } } }

val TakuzuTryIt = TryItExample(firstLineRes = TAKUZU_TRY_IT_STEPS.first().lineRes) { state -> TakuzuTryItBoard(state) }

@Composable
private fun TakuzuTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var board by remember { mutableStateOf(takuzuTryItStart()) }
    var lastCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var correctRows by remember { mutableStateOf(emptySet<Int>()) }
    var incorrectRows by remember { mutableStateOf(emptySet<Int>()) }
    val step = takuzuTryItCurrentStep(board)

    LaunchedEffect(board) {
        val (row, col) = lastCell ?: return@LaunchedEffect
        val value = board[row][col] ?: return@LaunchedEffect
        delay(TAKUZU_VALIDATION_DELAY_MS)
        when {
            value != TAKUZU_TRY_IT_SOLUTION[row][col] -> {
                incorrectRows = setOf(row)
                haptics.incorrectFeedback()
            }
            takuzuTryItCurrentStep(board) == null -> {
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

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        TakuzuBoard(
            board = board,
            isGiven = TRY_IT_GIVEN,
            finishedCells = List(TRY_IT_SIZE) { List(TRY_IT_SIZE) { state.solved } },
            feedbackCorrectRows = correctRows,
            feedbackCorrectCols = emptySet(),
            feedbackIncorrectRows = incorrectRows,
            feedbackIncorrectCols = emptySet(),
            size = TRY_IT_SIZE,
            hintEvidenceCells = step?.let { it.evidence + it.cell }.orEmpty(),
            onCellPress = { row, col ->
                if (!state.solved) {
                    haptics.tapFeedback()
                    val updated = takuzuBoardAfterPress(board, row, col)
                    lastCell = row to col
                    board = updated
                    takuzuTryItCurrentStep(updated)?.let { state.lineRes = it.lineRes }
                }
            },
        )
    }
}
