package com.quietgrid.engine.nonogram

enum class NonogramLineConflict { TOO_MANY_FILLED, BLOCK_TOO_LONG, NO_FIT }

private fun lineCells(line: List<NonogramCellValue>): IntArray = IntArray(line.size) { line[it] ?: UNKNOWN }

fun nonogramClueProgress(line: List<NonogramCellValue>, clues: List<Int>): List<Boolean>? {
    val cells = lineCells(line)
    val blocks = clueBlocks(clues)
    val solution = solveNonogramLine(cells, blocks) ?: return null
    if (blocks.isEmpty()) return List(clues.size) { cells.none { it == UNKNOWN } }
    return blocks.indices.map { k ->
        val start = solution.fixedStarts[k]
        start >= 0 && (start until start + blocks[k]).all { cells[it] == FILLED }
    }
}

fun nonogramLineConflict(line: List<NonogramCellValue>, clues: List<Int>): NonogramLineConflict? {
    val cells = lineCells(line)
    val blocks = clueBlocks(clues)
    if (solveNonogramLine(cells, blocks) != null) return null
    var longestRun = 0
    var run = 0
    for (cell in cells) {
        run = if (cell == FILLED) run + 1 else 0
        longestRun = maxOf(longestRun, run)
    }
    return when {
        cells.count { it == FILLED } > blocks.sum() -> NonogramLineConflict.TOO_MANY_FILLED
        longestRun > (blocks.maxOrNull() ?: 0) -> NonogramLineConflict.BLOCK_TOO_LONG
        else -> NonogramLineConflict.NO_FIT
    }
}
