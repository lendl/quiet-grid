package com.quietgrid.engine.nonogram

enum class NonogramTechnique { FREEBIE, OVERLAP, EDGE_PUSH, FULL_LINE, CONTRADICTION }

data class NonogramLine(val isRow: Boolean, val index: Int)

data class NonogramDeduction(val row: Int, val col: Int, val value: Int)

data class NonogramStep(
    val technique: NonogramTechnique,
    val line: NonogramLine,
    val deductions: List<NonogramDeduction>,
)

fun findNonogramStep(board: NonogramGrid, rowClues: List<List<Int>>, colClues: List<List<Int>>): NonogramStep? {
    val clues = NonogramClues(rowClues, colClues)
    val work = NonogramWorkBoard.of(board)
    if (findInvalidLine(work, clues) != null) return null
    return nextNonogramStep(work, clues)
}

fun findInvalidNonogramLine(board: NonogramGrid, rowClues: List<List<Int>>, colClues: List<List<Int>>): NonogramLine? =
    findInvalidLine(NonogramWorkBoard.of(board), NonogramClues(rowClues, colClues))

private fun findInvalidLine(board: NonogramWorkBoard, clues: NonogramClues): NonogramLine? =
    clues.lines.firstOrNull { solveNonogramLine(board.line(it), clues.blocks(it)) == null }

private val LINE_TECHNIQUES = NonogramTechnique.entries - NonogramTechnique.CONTRADICTION

internal fun nonogramLineValues(technique: NonogramTechnique, line: IntArray, blocks: IntArray): IntArray? = when (technique) {
    NonogramTechnique.FREEBIE, NonogramTechnique.OVERLAP -> blankLineValues(line.size, blocks, technique)
    NonogramTechnique.EDGE_PUSH -> solveNonogramLine(line, blocks)?.let { edgePushValues(blocks, it) }
    NonogramTechnique.FULL_LINE -> solveNonogramLine(line, blocks)?.let(::fullLineValues)
    NonogramTechnique.CONTRADICTION -> throw IllegalArgumentException("Contradiction is not a line technique")
}

internal fun nextNonogramStep(board: NonogramWorkBoard, clues: NonogramClues): NonogramStep? {
    val open = clues.lines.filter { line -> board.line(line).any { it == UNKNOWN } }
    for (technique in LINE_TECHNIQUES) {
        for (line in open) {
            val values = nonogramLineValues(technique, board.line(line), clues.blocks(line)) ?: return null
            lineStep(board, line, technique, values)?.let { return it }
        }
    }
    return contradictionStep(board, clues)
}

private fun lineStep(board: NonogramWorkBoard, line: NonogramLine, technique: NonogramTechnique, values: IntArray): NonogramStep? {
    val cells = board.line(line)
    val deductions = cells.indices
        .filter { cells[it] == UNKNOWN && values[it] != UNKNOWN }
        .map { position ->
            val (row, col) = board.cellOf(line, position)
            NonogramDeduction(row, col, values[position])
        }
    return if (deductions.isEmpty()) null else NonogramStep(technique, line, deductions)
}

private fun blankLineValues(length: Int, blocks: IntArray, technique: NonogramTechnique): IntArray {
    val values = IntArray(length) { UNKNOWN }
    val slack = length - (blocks.sum() + (blocks.size - 1).coerceAtLeast(0))
    val isFreebie = slack == 0 || blocks.isEmpty()
    if (technique == NonogramTechnique.FREEBIE && !isFreebie) return values
    if (technique == NonogramTechnique.FREEBIE) values.fill(EMPTY)
    var start = 0
    for (blockLength in blocks) {
        for (x in start + slack until start + blockLength) values[x] = FILLED
        start += blockLength + 1
    }
    return values
}

private fun edgePushValues(blocks: IntArray, solution: NonogramLineSolution): IntArray {
    val length = solution.canFill.size
    return IntArray(length) { x ->
        val leftBlock = blockAt(solution.leftmost, blocks, x)
        val rightBlock = blockAt(solution.rightmost, blocks, x)
        when {
            leftBlock >= 0 && leftBlock == rightBlock -> FILLED
            leftBlock < 0 && rightBlock < 0 && blocksBefore(solution.leftmost, blocks, x) == blocksBefore(solution.rightmost, blocks, x) -> EMPTY
            else -> UNKNOWN
        }
    }
}

private fun blockAt(starts: IntArray, blocks: IntArray, x: Int): Int =
    starts.indices.firstOrNull { j -> x >= starts[j] && x < starts[j] + blocks[j] } ?: -1

private fun blocksBefore(starts: IntArray, blocks: IntArray, x: Int): Int =
    starts.indices.count { j -> starts[j] + blocks[j] <= x }

private fun fullLineValues(solution: NonogramLineSolution): IntArray =
    IntArray(solution.canFill.size) { x ->
        when {
            !solution.canEmpty[x] -> FILLED
            !solution.canFill[x] -> EMPTY
            else -> UNKNOWN
        }
    }

private fun contradictionStep(board: NonogramWorkBoard, clues: NonogramClues): NonogramStep? {
    for (row in 0 until board.rows) {
        for (col in 0 until board.cols) {
            if (board[row, col] != UNKNOWN) continue
            for (assumed in intArrayOf(FILLED, EMPTY)) {
                val trial = board.copy()
                trial[row, col] = assumed
                val broken = propagateNonogramLines(trial, clues, ArrayDeque(listOf(NonogramLine(true, row), NonogramLine(false, col))))
                if (broken != null) {
                    return NonogramStep(NonogramTechnique.CONTRADICTION, broken, listOf(NonogramDeduction(row, col, 1 - assumed)))
                }
            }
        }
    }
    return null
}
