package com.quietgrid.app.games.minesweeper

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
import kotlin.math.abs

private const val TRY_IT_SIZE = 3
private const val TRY_IT_RESET_MS = 1400L

private val TRY_IT_MINE = 0 to 1
private val TRY_IT_SAFE = 0 to 0

private val TRY_IT_PUZZLE = MinesweeperPuzzle(
    difficulty = Difficulty.EASY.key,
    profileId = "try-it",
    rows = TRY_IT_SIZE,
    cols = TRY_IT_SIZE,
    mines = 1,
)

data class MinesweeperTryItStep(
    val cell: Pair<Int, Int>,
    val goal: MinesweeperCellState,
    val evidence: Set<Pair<Int, Int>>,
    val lineRes: StringResource,
)

val MINESWEEPER_TRY_IT_STEPS: List<MinesweeperTryItStep> = listOf(
    MinesweeperTryItStep(
        cell = TRY_IT_MINE,
        goal = MinesweeperCellState.FLAGGED,
        evidence = setOf(0 to 2),
        lineRes = Res.string.minesweeper_tryit_step_flag,
    ),
    MinesweeperTryItStep(
        cell = TRY_IT_SAFE,
        goal = MinesweeperCellState.REVEALED,
        evidence = setOf(1 to 0, TRY_IT_MINE),
        lineRes = Res.string.minesweeper_tryit_step_open,
    ),
)

fun minesweeperTryItStart(): MinesweeperBoard = MinesweeperBoard(
    rows = TRY_IT_SIZE,
    cols = TRY_IT_SIZE,
    mines = 1,
    generated = true,
    status = MinesweeperStatus.PLAYING,
    cells = List(TRY_IT_SIZE) { r ->
        List(TRY_IT_SIZE) { c ->
            val cell = r to c
            val touchesMine = cell != TRY_IT_MINE && abs(r - TRY_IT_MINE.first) <= 1 && abs(c - TRY_IT_MINE.second) <= 1
            MinesweeperCell(
                isMine = cell == TRY_IT_MINE,
                adjacentMines = if (touchesMine) 1 else 0,
                state = if (cell == TRY_IT_MINE || cell == TRY_IT_SAFE) MinesweeperCellState.HIDDEN else MinesweeperCellState.REVEALED,
            )
        }
    },
)

fun minesweeperTryItCurrentStep(board: MinesweeperBoard): MinesweeperTryItStep? =
    if (board.status != MinesweeperStatus.PLAYING) {
        null
    } else {
        MINESWEEPER_TRY_IT_STEPS.firstOrNull { step -> board.cells[step.cell.first][step.cell.second].state != step.goal }
    }

fun minesweeperTryItTap(board: MinesweeperBoard, row: Int, col: Int): MinesweeperBoard {
    val opened = revealMinesweeperCell(board, TRY_IT_PUZZLE, row, col)
    if (opened.status != MinesweeperStatus.WON) return opened
    return opened.copy(cells = opened.cells.map { line -> line.map { if (it.isMine) it.copy(state = MinesweeperCellState.FLAGGED) else it } })
}

val MinesweeperTryIt = TryItExample(firstLineRes = MINESWEEPER_TRY_IT_STEPS.first().lineRes) { state -> MinesweeperTryItBoard(state) }

@Composable
private fun MinesweeperTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var board by remember { mutableStateOf(minesweeperTryItStart()) }
    val step = minesweeperTryItCurrentStep(board)

    LaunchedEffect(board.status) {
        if (board.status == MinesweeperStatus.LOST) {
            delay(TRY_IT_RESET_MS)
            board = minesweeperTryItStart()
            state.lineRes = MINESWEEPER_TRY_IT_STEPS.first().lineRes
        }
    }

    fun update(next: MinesweeperBoard) {
        board = next
        when (next.status) {
            MinesweeperStatus.LOST -> {
                haptics.incorrectFeedback()
                state.lineRes = Res.string.minesweeper_tryit_mine
            }
            MinesweeperStatus.WON -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            MinesweeperStatus.PLAYING -> minesweeperTryItCurrentStep(next)?.let { state.lineRes = it.lineRes }
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        MinesweeperGrid(
            board = board,
            hintTargetCells = setOfNotNull(step?.cell),
            hintEvidenceCells = step?.evidence.orEmpty(),
            onTap = { row, col ->
                val next = minesweeperTryItTap(board, row, col)
                if (next != board) {
                    if (next.status == MinesweeperStatus.PLAYING) haptics.tapFeedback()
                    update(next)
                }
            },
            onLongPress = { row, col ->
                val next = toggleMinesweeperFlag(board, row, col)
                if (next != board) {
                    haptics.tapFeedback()
                    update(next)
                }
            },
        )
    }
}
