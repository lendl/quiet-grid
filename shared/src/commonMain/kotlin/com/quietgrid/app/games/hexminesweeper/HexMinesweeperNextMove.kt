package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.engine.minesweeper.MINESWEEPER_HIDDEN
import com.quietgrid.engine.minesweeper.MinesweeperGridShape
import com.quietgrid.engine.minesweeper.MinesweeperTechnique
import com.quietgrid.engine.minesweeper.findMinesweeperHintStep

sealed interface HexMinesweeperHint {
    val evidenceCells: Set<Pair<Int, Int>>
    val targetCells: Set<Pair<Int, Int>>
}

data class HexMinesweeperDeductionHint(
    val technique: MinesweeperTechnique,
    val flagsMines: Boolean,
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
    fun cellOf(index: Int) = board.cells[index / board.cols][index % board.cols]
    fun cellAt(index: Int) = index / board.cols to index % board.cols
    val view = IntArray(board.rows * board.cols) { index ->
        val cell = cellOf(index)
        if (cell.state == HexMinesweeperCellState.REVEALED) cell.adjacentMines else MINESWEEPER_HIDDEN
    }
    val flagged = view.indices.filter { cellOf(it).state == HexMinesweeperCellState.FLAGGED }.toSet()
    val step = findMinesweeperHintStep(board.rows, board.cols, board.mines, view, flagged, MinesweeperGridShape.HEX)
        ?: return HexMinesweeperGuessHint
    val deduction = step.deduction
    val clues = deduction.clues.map(::cellAt)
    val targets = if (step.flagsMines) deduction.mines.filter { it !in flagged } else deduction.safe
    val pairRegion = if (deduction.technique == MinesweeperTechnique.CLUE_PAIR) {
        clues.flatMap { (row, col) ->
            hexMinesweeperNeighbors(board, row, col).filter { (r, c) -> board.cells[r][c].state != HexMinesweeperCellState.REVEALED }
        }
    } else {
        emptyList()
    }
    val knownMines = if (deduction.technique == MinesweeperTechnique.MINE_COUNT) emptyList() else step.knownMines.map(::cellAt)
    return HexMinesweeperDeductionHint(
        technique = deduction.technique,
        flagsMines = step.flagsMines,
        clueCell = clues.getOrNull(0),
        secondClueCell = clues.getOrNull(1),
        evidenceCells = (clues + knownMines + pairRegion).toSet(),
        targetCells = targets.map(::cellAt).toSet(),
    )
}
