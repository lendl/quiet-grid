package com.quietgrid.app.games.wordswap

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.wordswap.WORDSWAP_HOLE
import com.quietgrid.engine.wordswap.WordSwapDirection
import com.quietgrid.engine.wordswap.WordSwapMove
import com.quietgrid.engine.wordswap.WordSwapPuzzleEntry
import com.quietgrid.engine.wordswap.WordSwapSlot
import com.quietgrid.engine.wordswap.applyWordSwapMove
import com.quietgrid.engine.wordswap.wordSwapSolvedSlots
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordswap_tryit_step_first
import com.quietgrid.shared.resources.wordswap_tryit_step_last
import com.quietgrid.shared.resources.wordswap_tryit_word_1
import com.quietgrid.shared.resources.wordswap_tryit_word_2
import org.jetbrains.compose.resources.stringResource

fun wordSwapTryItPuzzle(first: String, second: String): WordSwapPuzzleEntry {
    val cols = maxOf(first.length, second.length)
    val solution = first.padEnd(cols, WORDSWAP_HOLE) + second.padEnd(cols, WORDSWAP_HOLE)
    val scramble = listOf(WordSwapMove(1, cols + 1), WordSwapMove(cols, cols + second.length - 1))
    val start = scramble.fold(solution) { board, move -> applyWordSwapMove(board, move) ?: board }
    return WordSwapPuzzleEntry(
        id = "tryit",
        difficulty = Difficulty.EASY.key,
        rows = 2,
        cols = cols,
        solution = solution,
        start = start,
        slots = listOf(
            WordSwapSlot(row = 0, col = 0, length = first.length, direction = WordSwapDirection.ACROSS),
            WordSwapSlot(row = 1, col = 0, length = second.length, direction = WordSwapDirection.ACROSS),
        ),
        minSwaps = scramble.size,
    )
}

val WordSwapTryIt = TryItExample(firstLineRes = Res.string.wordswap_tryit_step_first) { state -> WordSwapTryItBoard(state) }

@Composable
private fun WordSwapTryItBoard(state: TryItState) {
    val first = stringResource(Res.string.wordswap_tryit_word_1).uppercase()
    val second = stringResource(Res.string.wordswap_tryit_word_2).uppercase()
    val puzzle = remember(first, second) { wordSwapTryItPuzzle(first, second) }
    val haptics = rememberHapticController()
    var session by remember(puzzle) { mutableStateOf(createWordSwapSession(puzzle)) }
    var selected by remember(puzzle) { mutableStateOf<Int?>(null) }
    var lastSwap by remember(puzzle) { mutableStateOf<WordSwapMove?>(null) }
    var swapSerial by remember(puzzle) { mutableIntStateOf(0) }

    fun tap(cell: Int) {
        val current = session
        if (current.board.getOrNull(cell) == null || current.board[cell] == WORDSWAP_HOLE) return
        val picked = selected
        when {
            picked == null -> selected = cell
            picked == cell -> selected = null
            else -> {
                selected = null
                val move = WordSwapMove(picked, cell)
                val next = applyWordSwapTiles(current, move) ?: return
                session = next
                lastSwap = move
                swapSerial++
                if (next.status == WordSwapStatus.WON) {
                    haptics.correctFeedback()
                    state.markSolved()
                    return
                }
                haptics.tapFeedback()
                if (wordSwapSolvedSlots(next.puzzle, next.board).isNotEmpty()) {
                    state.lineRes = Res.string.wordswap_tryit_step_last
                }
            }
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(puzzle.cols / puzzle.rows.toFloat())) {
        WordSwapGrid(
            puzzle = puzzle,
            board = session.board,
            selectedCell = selected,
            doneCells = wordSwapDoneCells(session),
            hintCells = wordSwapHintCells(puzzle, findWordSwapSessionHint(session)),
            lastSwap = lastSwap,
            swapSerial = swapSerial,
            onTileTap = { tap(it) },
        )
    }
}
