package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.minesweeper.MinesweeperDealRules
import com.quietgrid.engine.minesweeper.MinesweeperGridShape
import com.quietgrid.engine.minesweeper.dealMinesweeperMines
import com.quietgrid.engine.minesweeper.minesweeperNeighbors
import kotlin.random.Random

private const val COLS = 11
private const val RETRY_LIMIT = 3000

private data class HexTier(val rows: Int, val rules: MinesweeperDealRules)

private val TIERS = mapOf(
    Difficulty.EASY to HexTier(12, MinesweeperDealRules(mineCount = 16, openingMinRatio = 0.18, openingMaxRatio = null, retryLimit = RETRY_LIMIT)),
    Difficulty.MEDIUM to HexTier(14, MinesweeperDealRules(mineCount = 25, openingMinRatio = 0.10, openingMaxRatio = 0.18, retryLimit = RETRY_LIMIT)),
    Difficulty.HARD to HexTier(16, MinesweeperDealRules(mineCount = 35, openingMinRatio = 0.04, openingMaxRatio = 0.10, retryLimit = RETRY_LIMIT)),
    Difficulty.EXPERT to HexTier(18, MinesweeperDealRules(mineCount = 44, openingMinRatio = 0.03, openingMaxRatio = 0.10, retryLimit = RETRY_LIMIT)),
)

fun hexMinesweeperDealRules(difficulty: Difficulty): MinesweeperDealRules = TIERS.getValue(difficulty).rules

fun createHexMinesweeperPuzzle(difficulty: Difficulty): HexMinesweeperPuzzle {
    val tier = TIERS.getValue(difficulty)
    return HexMinesweeperPuzzle(difficulty = difficulty.key, rows = tier.rows, cols = COLS, mines = tier.rules.mineCount)
}

fun createHexMinesweeperBoard(puzzle: HexMinesweeperPuzzle): HexMinesweeperBoard = HexMinesweeperBoard(
    rows = puzzle.rows,
    cols = puzzle.cols,
    mines = puzzle.mines,
    generated = false,
    status = HexMinesweeperStatus.PLAYING,
    cells = List(puzzle.rows) { List(puzzle.cols) { HexMinesweeperCell(isMine = false) } },
)

fun hexMinesweeperNeighbors(board: HexMinesweeperBoard, row: Int, col: Int): List<Pair<Int, Int>> =
    minesweeperNeighbors(board.rows, board.cols, row * board.cols + col, MinesweeperGridShape.HEX)
        .map { it / board.cols to it % board.cols }

fun hexMinesweeperBoardFromMines(
    rows: Int,
    cols: Int,
    mines: BooleanArray,
    states: (row: Int, col: Int) -> HexMinesweeperCellState = { _, _ -> HexMinesweeperCellState.HIDDEN },
): HexMinesweeperBoard {
    val neighbors = Array(rows * cols) { minesweeperNeighbors(rows, cols, it, MinesweeperGridShape.HEX) }
    return HexMinesweeperBoard(
        rows = rows,
        cols = cols,
        mines = mines.count { it },
        generated = true,
        status = HexMinesweeperStatus.PLAYING,
        cells = List(rows) { r ->
            List(cols) { c ->
                val index = r * cols + c
                HexMinesweeperCell(
                    isMine = mines[index],
                    adjacentMines = if (mines[index]) 0 else neighbors[index].count { mines[it] },
                    state = states(r, c),
                )
            }
        },
    )
}

private fun HexMinesweeperBoard.isInBounds(row: Int, col: Int) = row in 0 until rows && col in 0 until cols

private fun dealBoard(board: HexMinesweeperBoard, puzzle: HexMinesweeperPuzzle, row: Int, col: Int, random: Random): HexMinesweeperBoard {
    val rules = hexMinesweeperDealRules(Difficulty.fromKey(puzzle.difficulty)).copy(mineCount = puzzle.mines)
    val mines = dealMinesweeperMines(board.rows, board.cols, row * board.cols + col, rules, MinesweeperGridShape.HEX, random)
    return hexMinesweeperBoardFromMines(board.rows, board.cols, mines) { r, c ->
        if (board.cells[r][c].state == HexMinesweeperCellState.FLAGGED) HexMinesweeperCellState.FLAGGED else HexMinesweeperCellState.HIDDEN
    }
}

private fun openArea(cells: MutableList<MutableList<HexMinesweeperCell>>, board: HexMinesweeperBoard, startRow: Int, startCol: Int) {
    val stack = ArrayDeque<Pair<Int, Int>>()
    stack.add(startRow to startCol)
    while (stack.isNotEmpty()) {
        val (row, col) = stack.removeLast()
        val cell = cells[row][col]
        if (cell.state != HexMinesweeperCellState.HIDDEN || cell.isMine) continue
        cells[row][col] = cell.copy(state = HexMinesweeperCellState.REVEALED)
        if (cell.adjacentMines == 0) stack.addAll(hexMinesweeperNeighbors(board, row, col))
    }
}

private fun lostBoard(board: HexMinesweeperBoard, cells: MutableList<MutableList<HexMinesweeperCell>>): HexMinesweeperBoard =
    board.copy(
        cells = cells.map { line -> line.map { if (it.isMine) it.copy(state = HexMinesweeperCellState.REVEALED) else it } },
        status = HexMinesweeperStatus.LOST,
    )

private fun settledBoard(board: HexMinesweeperBoard, cells: List<List<HexMinesweeperCell>>): HexMinesweeperBoard {
    val won = cells.all { line -> line.all { it.isMine || it.state == HexMinesweeperCellState.REVEALED } }
    return board.copy(cells = cells, status = if (won) HexMinesweeperStatus.WON else HexMinesweeperStatus.PLAYING)
}

private fun HexMinesweeperBoard.mutableCells() = cells.map { it.toMutableList() }.toMutableList()

fun revealHexMinesweeperCell(
    board: HexMinesweeperBoard,
    puzzle: HexMinesweeperPuzzle,
    row: Int,
    col: Int,
    random: Random = Random.Default,
): HexMinesweeperBoard {
    if (!board.isInBounds(row, col) || board.status != HexMinesweeperStatus.PLAYING) return board
    val target = board.cells[row][col]
    if (target.state == HexMinesweeperCellState.FLAGGED) return board
    if (target.state == HexMinesweeperCellState.REVEALED) return chordHexMinesweeperCell(board, row, col)

    val dealt = if (board.generated) board else dealBoard(board, puzzle, row, col, random)
    val cells = dealt.mutableCells()
    if (cells[row][col].isMine) return lostBoard(dealt, cells)
    openArea(cells, dealt, row, col)
    return settledBoard(dealt, cells)
}

fun chordHexMinesweeperCell(board: HexMinesweeperBoard, row: Int, col: Int): HexMinesweeperBoard {
    if (!board.isInBounds(row, col) || board.status != HexMinesweeperStatus.PLAYING || !board.generated) return board
    val target = board.cells[row][col]
    if (target.state != HexMinesweeperCellState.REVEALED || target.adjacentMines == 0) return board
    val around = hexMinesweeperNeighbors(board, row, col)
    val flagged = around.count { (r, c) -> board.cells[r][c].state == HexMinesweeperCellState.FLAGGED }
    val hidden = around.filter { (r, c) -> board.cells[r][c].state == HexMinesweeperCellState.HIDDEN }
    if (flagged != target.adjacentMines || hidden.isEmpty()) return board

    val cells = board.mutableCells()
    if (hidden.any { (r, c) -> cells[r][c].isMine }) return lostBoard(board, cells)
    for ((r, c) in hidden) openArea(cells, board, r, c)
    return settledBoard(board, cells)
}

fun toggleHexMinesweeperFlag(board: HexMinesweeperBoard, row: Int, col: Int): HexMinesweeperBoard {
    if (!board.isInBounds(row, col) || board.status != HexMinesweeperStatus.PLAYING) return board
    val cell = board.cells[row][col]
    val next = when (cell.state) {
        HexMinesweeperCellState.REVEALED -> return board
        HexMinesweeperCellState.FLAGGED -> HexMinesweeperCellState.HIDDEN
        HexMinesweeperCellState.HIDDEN -> HexMinesweeperCellState.FLAGGED
    }
    return board.copy(cells = board.cells.mapIndexed { r, line -> if (r == row) line.mapIndexed { c, it -> if (c == col) it.copy(state = next) else it } else line })
}

fun countFlaggedHexMinesweeperCells(board: HexMinesweeperBoard): Int =
    board.cells.sumOf { line -> line.count { it.state == HexMinesweeperCellState.FLAGGED } }
