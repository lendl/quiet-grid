package com.quietgrid.engine.minesweeper

import kotlin.random.Random

private val HEX_EVEN_ROW = listOf(-1 to -1, -1 to 0, 0 to -1, 0 to 1, 1 to -1, 1 to 0)
private val HEX_ODD_ROW = listOf(-1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to 0, 1 to 1)

internal class TestLayout(
    val rows: Int,
    val cols: Int,
    val mines: BooleanArray,
    val shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
) {
    val size get() = rows * cols
    val mineCount get() = mines.count { it }

    fun index(row: Int, col: Int) = row * cols + col

    fun neighbors(cell: Int): List<Int> {
        val r = cell / cols
        val c = cell % cols
        val offsets = when (shape) {
            MinesweeperGridShape.SQUARE -> (-1..1).flatMap { dr -> (-1..1).map { dc -> dr to dc } }.filter { it != 0 to 0 }
            MinesweeperGridShape.HEX -> if (r % 2 == 0) HEX_EVEN_ROW else HEX_ODD_ROW
        }
        return offsets.mapNotNull { (dr, dc) ->
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until rows && nc in 0 until cols) nr * cols + nc else null
        }
    }

    fun number(cell: Int) = neighbors(cell).count { mines[it] }

    fun hiddenView() = IntArray(size) { MINESWEEPER_HIDDEN }

    fun reveal(view: IntArray, start: Int) {
        val stack = ArrayDeque<Int>()
        stack.add(start)
        while (stack.isNotEmpty()) {
            val cell = stack.removeLast()
            if (view[cell] != MINESWEEPER_HIDDEN || mines[cell]) continue
            view[cell] = number(cell)
            if (view[cell] == 0) stack.addAll(neighbors(cell))
        }
    }

    fun isCleared(view: IntArray) = (0 until size).all { mines[it] || view[it] != MINESWEEPER_HIDDEN }
}

internal fun layout(vararg lines: String): TestLayout = shapedLayout(MinesweeperGridShape.SQUARE, *lines)

internal fun hexLayout(vararg lines: String): TestLayout = shapedLayout(MinesweeperGridShape.HEX, *lines)

private fun shapedLayout(shape: MinesweeperGridShape, vararg lines: String): TestLayout {
    val cols = lines[0].length
    return TestLayout(lines.size, cols, BooleanArray(lines.size * cols) { lines[it / cols][it % cols] == '*' }, shape)
}

internal fun randomLayout(
    rows: Int,
    cols: Int,
    mineCount: Int,
    start: Int,
    random: Random,
    shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
): TestLayout {
    val shell = TestLayout(rows, cols, BooleanArray(rows * cols), shape)
    val protectedCells = shell.neighbors(start).toSet() + start
    val candidates = (0 until rows * cols).filter { it !in protectedCells }.shuffled(random).take(mineCount).toSet()
    return TestLayout(rows, cols, BooleanArray(rows * cols) { it in candidates }, shape)
}
