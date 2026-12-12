package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.engine.minesweeper.MINESWEEPER_HIDDEN
import com.quietgrid.engine.minesweeper.MinesweeperGridShape
import com.quietgrid.engine.minesweeper.MinesweeperTechnique
import com.quietgrid.engine.minesweeper.findMinesweeperSafeDeduction

sealed interface HexMinesweeperHint {
    val evidenceCells: Set<Pair<Int, Int>>
    val targetCells: Set<Pair<Int, Int>>
}

data class HexMinesweeperDeductionHint(
    val technique: MinesweeperTechnique,
    val clueCell: Pair<Int, Int>?,
    val secondClueCell: Pair<Int, Int>?,
    override val evidenceCells: Set<Pair<Int, Int>>,
    override val targetCells: Set<Pair<Int, Int>>,
) : HexMinesweeperHint

data object HexMinesweeperGuessHint : HexMinesweeperHint {
    override val evidenceCells = emptySet<Pair<Int, Int>>()
    override val targetCells = emptySet<Pair<Int, Int>>()
}

fun getHexMinesweeperHint(board: HexMinesweeperBoard): HexMinesweeperHint {
    if (board.status != HexMinesweeperStatus.PLAYING || !board.generated) return HexMinesweeperGuessHint
    val view = IntArray(board.rows * board.cols) { index ->
        val cell = board.cells[index / board.cols][index % board.cols]
        if (cell.state == HexMinesweeperCellState.REVEALED) cell.adjacentMines else MINESWEEPER_HIDDEN
    }
    val deduction = findMinesweeperSafeDeduction(board.rows, board.cols, board.mines, view, MinesweeperGridShape.HEX)
        ?: return HexMinesweeperGuessHint
    fun cellAt(index: Int) = index / board.cols to index % board.cols
    val clues = deduction.clues.map(::cellAt)
    val hiddenAroundClues = clues.flatMap { (row, col) ->
        hexMinesweeperNeighbors(board, row, col).filter { (r, c) -> board.cells[r][c].state != HexMinesweeperCellState.REVEALED }
    }
    return HexMinesweeperDeductionHint(
        technique = deduction.technique,
        clueCell = clues.getOrNull(0),
        secondClueCell = clues.getOrNull(1),
        evidenceCells = (clues + hiddenAroundClues).toSet(),
        targetCells = deduction.safe.map(::cellAt).toSet(),
    )
}
