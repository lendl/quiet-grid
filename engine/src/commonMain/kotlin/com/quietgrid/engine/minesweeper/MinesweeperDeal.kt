package com.quietgrid.engine.minesweeper

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random

data class MinesweeperDealRules(
    val mineCount: Int,
    val openingMinRatio: Double?,
    val openingMaxRatio: Double?,
    val retryLimit: Int,
)

fun dealMinesweeperMines(
    rows: Int,
    cols: Int,
    start: Int,
    rules: MinesweeperDealRules,
    shape: MinesweeperGridShape,
    random: Random,
): BooleanArray {
    val size = rows * cols
    val neighbors = Array(size) { minesweeperNeighbors(rows, cols, it, shape) }
    val protectedCells = neighbors[start].toSet() + start
    val candidates = (0 until size).filter { it !in protectedCells }.toIntArray()
    val openingMin = rules.openingMinRatio?.let { floor(size * it).toInt() }
    val openingMax = rules.openingMaxRatio?.let { ceil(size * it).toInt() }

    repeat(rules.retryLimit) {
        candidates.shuffle(random)
        val mines = BooleanArray(size)
        for (i in 0 until rules.mineCount) mines[candidates[i]] = true
        val opening = minesweeperOpeningSize(neighbors, mines, start)
        if (openingMin != null && opening < openingMin) return@repeat
        if (openingMax != null && opening > openingMax) return@repeat
        if (!isMinesweeperSolvableWithoutGuessing(rows, cols, mines, start, shape)) return@repeat
        return mines
    }
    error("No $shape Minesweeper board within ${rules.retryLimit} tries")
}

private fun minesweeperOpeningSize(neighbors: Array<IntArray>, mines: BooleanArray, start: Int): Int {
    val opened = BooleanArray(mines.size)
    val stack = ArrayDeque<Int>()
    stack.add(start)
    var count = 0
    while (stack.isNotEmpty()) {
        val cell = stack.removeLast()
        if (opened[cell] || mines[cell]) continue
        opened[cell] = true
        count++
        if (neighbors[cell].none { mines[it] }) neighbors[cell].forEach(stack::add)
    }
    return count
}
