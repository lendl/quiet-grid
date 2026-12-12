package com.quietgrid.engine.minesweeper

import kotlin.math.abs
import kotlin.math.max

fun minesweeperNeighbors(rows: Int, cols: Int, cell: Int, shape: MinesweeperGridShape): IntArray =
    minesweeperCellsWithin(rows, cols, cell, 1, shape)

internal fun minesweeperCellsWithin(rows: Int, cols: Int, cell: Int, radius: Int, shape: MinesweeperGridShape): IntArray {
    val row = cell / cols
    val col = cell % cols
    val result = ArrayList<Int>()
    for (r in row - radius..row + radius) for (c in col - radius..col + radius) {
        if (r !in 0 until rows || c !in 0 until cols || (r == row && c == col)) continue
        if (shape == MinesweeperGridShape.HEX && hexDistance(row, col, r, c) > radius) continue
        result.add(r * cols + c)
    }
    return result.toIntArray()
}

private fun hexDistance(rowA: Int, colA: Int, rowB: Int, colB: Int): Int {
    val qA = colA - (rowA - (rowA and 1)) / 2
    val qB = colB - (rowB - (rowB and 1)) / 2
    val dq = qA - qB
    val dr = rowA - rowB
    return max(abs(dq), max(abs(dr), abs(dq + dr)))
}
