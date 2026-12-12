package com.quietgrid.app.games.hexminesweeper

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
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_tryit_mine
import com.quietgrid.shared.resources.minesweeper_tryit_step_flag
import com.quietgrid.shared.resources.minesweeper_tryit_step_open
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

private const val TRY_IT_SIZE = 3
private const val TRY_IT_RESET_MS = 1400L

private val TRY_IT_MINE = 0 to 1
private val TRY_IT_SAFE = 0 to 0

private val TRY_IT_PUZZLE = HexMinesweeperPuzzle(difficulty = Difficulty.EASY.key, rows = TRY_IT_SIZE, cols = TRY_IT_SIZE, mines = 1)

data class HexMinesweeperTryItStep(
    val cell: Pair<Int, Int>,
    val goal: HexMinesweeperCellState,
    val evidence: Set<Pair<Int, Int>>,
    val lineRes: StringResource,
)

val HEX_MINESWEEPER_TRY_IT_STEPS: List<HexMinesweeperTryItStep> = listOf(
    HexMinesweeperTryItStep(
        cell = TRY_IT_MINE,
        goal = HexMinesweeperCellState.FLAGGED,
        evidence = setOf(0 to 2),
        lineRes = Res.string.minesweeper_tryit_step_flag,
    ),
    HexMinesweeperTryItStep(
        cell = TRY_IT_SAFE,
        goal = HexMinesweeperCellState.REVEALED,
        evidence = setOf(1 to 0, TRY_IT_MINE),
        lineRes = Res.string.minesweeper_tryit_step_open,
    ),
)

fun hexMinesweeperTryItStart(): HexMinesweeperBoard {
    val mines = BooleanArray(TRY_IT_SIZE * TRY_IT_SIZE) { it == TRY_IT_MINE.first * TRY_IT_SIZE + TRY_IT_MINE.second }
    return hexMinesweeperBoardFromMines(TRY_IT_SIZE, TRY_IT_SIZE, mines) { r, c ->
        if (r to c == TRY_IT_MINE || r to c == TRY_IT_SAFE) HexMinesweeperCellState.HIDDEN else HexMinesweeperCellState.REVEALED
    }
}

fun hexMinesweeperTryItCurrentStep(board: HexMinesweeperBoard): HexMinesweeperTryItStep? =
    if (board.status != HexMinesweeperStatus.PLAYING) {
        null
    } else {
        HEX_MINESWEEPER_TRY_IT_STEPS.firstOrNull { step -> board.cells[step.cell.first][step.cell.second].state != step.goal }
    }

fun hexMinesweeperTryItTap(board: HexMinesweeperBoard, row: Int, col: Int): HexMinesweeperBoard {
    val opened = revealHexMinesweeperCell(board, TRY_IT_PUZZLE, row, col)
    if (opened.status != HexMinesweeperStatus.WON) return opened
    return opened.copy(cells = opened.cells.map { line -> line.map { if (it.isMine) it.copy(state = HexMinesweeperCellState.FLAGGED) else it } })
}

val HexMinesweeperTryIt = TryItExample(firstLineRes = HEX_MINESWEEPER_TRY_IT_STEPS.first().lineRes) { state -> HexMinesweeperTryItBoard(state) }

@Composable
private fun HexMinesweeperTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var board by remember { mutableStateOf(hexMinesweeperTryItStart()) }
    val step = hexMinesweeperTryItCurrentStep(board)

    LaunchedEffect(board.status) {
        if (board.status == HexMinesweeperStatus.LOST) {
            delay(TRY_IT_RESET_MS)
            board = hexMinesweeperTryItStart()
            state.lineRes = HEX_MINESWEEPER_TRY_IT_STEPS.first().lineRes
        }
    }

    fun update(next: HexMinesweeperBoard) {
        board = next
        when (next.status) {
            HexMinesweeperStatus.LOST -> {
                haptics.incorrectFeedback()
                state.lineRes = Res.string.minesweeper_tryit_mine
            }
            HexMinesweeperStatus.WON -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            HexMinesweeperStatus.PLAYING -> hexMinesweeperTryItCurrentStep(next)?.let { state.lineRes = it.lineRes }
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(hexMinesweeperAspectRatio(TRY_IT_SIZE, TRY_IT_SIZE))) {
        HexMinesweeperGrid(
            board = board,
            hintTargetCells = setOfNotNull(step?.cell),
            hintEvidenceCells = step?.evidence.orEmpty(),
            onTap = { row, col ->
                val next = hexMinesweeperTryItTap(board, row, col)
                if (next != board) {
                    if (next.status == HexMinesweeperStatus.PLAYING) haptics.tapFeedback()
                    update(next)
                }
            },
            onLongPress = { row, col ->
                val next = toggleHexMinesweeperFlag(board, row, col)
                if (next != board) {
                    haptics.tapFeedback()
                    update(next)
                }
            },
        )
    }
}
