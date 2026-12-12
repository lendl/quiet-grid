package com.quietgrid.app.games.hexminesweeper

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private const val SQRT3 = 1.7320508f

fun hexMinesweeperAspectRatio(rows: Int, cols: Int): Float = (cols + 0.5f) * SQRT3 / (1.5f * rows + 0.5f)

fun hexMinesweeperLayout(rows: Int, cols: Int, maxWidth: Float, maxHeight: Float): HexMinesweeperLayout =
    HexMinesweeperLayout(rows, cols, min(maxWidth / ((cols + 0.5f) * SQRT3), maxHeight / (1.5f * rows + 0.5f)))

data class HexMinesweeperLayout(val rows: Int, val cols: Int, val radius: Float) {
    val cellWidth: Float get() = SQRT3 * radius
    val width: Float get() = (cols + 0.5f) * cellWidth
    val height: Float get() = (1.5f * rows + 0.5f) * radius

    fun centerX(row: Int, col: Int): Float = cellWidth * (col + 0.5f + (row % 2) * 0.5f)

    fun centerY(row: Int): Float = radius * (1f + 1.5f * row)

    fun cellAt(x: Float, y: Float): Pair<Int, Int>? {
        val px = x - cellWidth / 2f
        val py = y - radius
        val fq = (SQRT3 / 3f * px - py / 3f) / radius
        val fr = (2f / 3f * py) / radius
        val fs = -fq - fr
        var q = fq.roundToInt()
        var r = fr.roundToInt()
        val s = fs.roundToInt()
        val dq = abs(q - fq)
        val dr = abs(r - fr)
        val ds = abs(s - fs)
        if (dq > dr && dq > ds) q = -r - s else if (dr > ds) r = -q - s
        val row = r
        val col = q + (r - (r and 1)) / 2
        return if (row in 0 until rows && col in 0 until cols) row to col else null
    }
}
