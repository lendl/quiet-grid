package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import kotlin.math.max
import kotlin.math.roundToInt

private const val MAX_SCORE = 10_000
private const val MIN_SCORE = 1_000

private val TIME_TO_ZERO_SECONDS = mapOf(
    Difficulty.EASY to 300,
    Difficulty.MEDIUM to 450,
    Difficulty.HARD to 600,
    Difficulty.EXPERT to 900,
)

fun createHexMinesweeperSession(
    difficulty: Difficulty,
    inputMode: MinesweeperInputMode = MinesweeperInputMode.REVEAL,
): HexMinesweeperSession {
    val puzzle = createHexMinesweeperPuzzle(difficulty)
    return HexMinesweeperSession(puzzle = puzzle, board = createHexMinesweeperBoard(puzzle), inputMode = inputMode)
}

fun hexMinesweeperScore(difficulty: Difficulty, timeSeconds: Int): Int {
    val timePenalty = (max(0, timeSeconds).toDouble() * MAX_SCORE) / TIME_TO_ZERO_SECONDS.getValue(difficulty)
    return max(MIN_SCORE, (MAX_SCORE - timePenalty).roundToInt())
}

fun hexMinesweeperHasMeaningfulProgress(session: HexMinesweeperSession): Boolean =
    session.board.generated || session.board.cells.any { line -> line.any { it.state != HexMinesweeperCellState.HIDDEN } }

fun hexMinesweeperRecordHint(session: HexMinesweeperSession): HexMinesweeperSession = session.copy(hintsUsed = session.hintsUsed + 1)

fun hexMinesweeperAllMinesFlagged(board: HexMinesweeperBoard): Boolean {
    val mines = board.cells.flatten().filter { it.isMine }
    return board.status == HexMinesweeperStatus.WON && mines.isNotEmpty() && mines.all { it.state == HexMinesweeperCellState.FLAGGED }
}
