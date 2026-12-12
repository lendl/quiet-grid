package com.quietgrid.engine.minesweeper

internal class MinesweeperSolverState(
    val rows: Int,
    val cols: Int,
    val totalMines: Int,
    shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
) {
    val size = rows * cols
    val neighbors: Array<IntArray> = Array(size) { minesweeperCellsWithin(rows, cols, it, 1, shape) }
    val nearby: Array<IntArray> = Array(size) { minesweeperCellsWithin(rows, cols, it, 2, shape) }
    private val status = IntArray(size) { UNKNOWN }
    private val numbers = IntArray(size)

    var openCount = 0
        private set
    var mineCount = 0
        private set
    var lockedCount = 0
        private set
    val unknownCount get() = size - openCount - mineCount - lockedCount

    fun isUnknown(cell: Int) = status[cell] == UNKNOWN
    fun isOpen(cell: Int) = status[cell] == OPEN
    fun isMine(cell: Int) = status[cell] == MINE
    fun isSafeLocked(cell: Int) = status[cell] == SAFE_LOCKED

    fun markSafeLocked(cell: Int) {
        if (status[cell] != UNKNOWN) return
        status[cell] = SAFE_LOCKED
        lockedCount++
    }

    fun open(cell: Int, number: Int) {
        if (status[cell] != UNKNOWN) return
        status[cell] = OPEN
        numbers[cell] = number
        openCount++
    }

    fun markMine(cell: Int) {
        if (status[cell] != UNKNOWN) return
        status[cell] = MINE
        mineCount++
    }

    fun unknownNeighbors(cell: Int): List<Int> = neighbors[cell].filter { status[it] == UNKNOWN }

    fun remainingMines(clue: Int): Int = numbers[clue] - neighbors[clue].count { status[it] == MINE }

    private companion object {
        const val UNKNOWN = 0
        const val OPEN = 1
        const val MINE = 2
        const val SAFE_LOCKED = 3
    }
}
