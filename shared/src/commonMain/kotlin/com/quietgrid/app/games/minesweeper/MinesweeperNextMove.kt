package com.quietgrid.app.games.minesweeper

import com.quietgrid.engine.minesweeper.MINESWEEPER_HIDDEN
import com.quietgrid.engine.minesweeper.MinesweeperDeduction
import com.quietgrid.engine.minesweeper.MinesweeperGridShape
import com.quietgrid.engine.minesweeper.MinesweeperHintPattern
import com.quietgrid.engine.minesweeper.MinesweeperPatternStep
import com.quietgrid.engine.minesweeper.MinesweeperTechnique
import com.quietgrid.engine.minesweeper.findMinesweeperPatternStep
import com.quietgrid.engine.minesweeper.findMinesweeperSafeDeduction
import com.quietgrid.engine.minesweeper.minesweeperNeighbors

sealed interface MinesweeperNextMoveHint {
    val evidenceCells: List<Pair<Int, Int>>
    val targetCells: List<Pair<Int, Int>>
}

data class MinesweeperPatternHint(
    val pattern: MinesweeperHintPattern,
    val clueCell: Pair<Int, Int>?,
    val secondaryClueCell: Pair<Int, Int>?,
    override val evidenceCells: List<Pair<Int, Int>>,
    override val targetCells: List<Pair<Int, Int>>,
) : MinesweeperNextMoveHint

data object MinesweeperGuessHint : MinesweeperNextMoveHint {
    override val evidenceCells = emptyList<Pair<Int, Int>>()
    override val targetCells = emptyList<Pair<Int, Int>>()
}

private fun MinesweeperBoard.cellAt(index: Int): Pair<Int, Int> = index / cols to index % cols

private fun MinesweeperBoard.view(): IntArray = IntArray(rows * cols) { index ->
    val cell = cells[index / cols][index % cols]
    if (cell.state == MinesweeperCellState.REVEALED) cell.adjacentMines else MINESWEEPER_HIDDEN
}

private fun MinesweeperBoard.hintFromStep(step: MinesweeperPatternStep): MinesweeperPatternHint = MinesweeperPatternHint(
    pattern = step.pattern,
    clueCell = step.primaryClue?.let(::cellAt),
    secondaryClueCell = step.secondaryClue?.let(::cellAt),
    evidenceCells = step.evidence.map(::cellAt),
    targetCells = step.targets.map(::cellAt),
)

fun minesweeperHintFromDeduction(board: MinesweeperBoard, deduction: MinesweeperDeduction): MinesweeperPatternHint {
    val view = board.view()
    val primaryClue = deduction.clues.getOrNull(0)
    val evidence = deduction.clues + deduction.clues.flatMap { clue ->
        minesweeperNeighbors(board.rows, board.cols, clue, MinesweeperGridShape.SQUARE).filter { view[it] == MINESWEEPER_HIDDEN }
    }
    return MinesweeperPatternHint(
        pattern = when (deduction.technique) {
            MinesweeperTechnique.CLUE_COUNT -> MinesweeperHintPattern.FULL_CLUE_RESOLUTION
            MinesweeperTechnique.CLUE_PAIR -> MinesweeperHintPattern.CLUE_PAIR
            MinesweeperTechnique.MINE_COUNT -> MinesweeperHintPattern.MINES_LEFT
        },
        clueCell = primaryClue?.let(board::cellAt),
        secondaryClueCell = deduction.clues.getOrNull(1)?.let(board::cellAt),
        evidenceCells = evidence.distinct().sorted().map(board::cellAt),
        targetCells = deduction.safe.distinct().sorted().map(board::cellAt),
    )
}

fun getMinesweeperNextMoveHint(board: MinesweeperBoard): MinesweeperNextMoveHint {
    if (board.status != MinesweeperStatus.PLAYING) return MinesweeperGuessHint
    val view = board.view()
    if (view.none { it > 0 }) return MinesweeperGuessHint
    findMinesweeperPatternStep(board.rows, board.cols, view)?.let { return board.hintFromStep(it) }
    return findMinesweeperSafeDeduction(board.rows, board.cols, board.mines, view)?.let { minesweeperHintFromDeduction(board, it) }
        ?: MinesweeperGuessHint
}
