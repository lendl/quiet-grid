package com.quietgrid.engine.nonogram

fun isNonogramLineComplete(line: List<NonogramCellValue>, clues: List<Int>): Boolean {
    val segments = mutableListOf<Int>()
    var run = 0
    for (cell in line) {
        if (cell == 1) {
            run += 1
        } else if (run > 0) {
            segments.add(run)
            run = 0
        }
    }
    if (run > 0) segments.add(run)
    return segments.size == clues.size && segments.indices.all { segments[it] == clues[it] }
}

internal const val UNKNOWN = -1
internal const val EMPTY = 0
internal const val FILLED = 1

internal fun clueBlocks(clue: List<Int>): IntArray = clue.filter { it > 0 }.toIntArray()

internal class NonogramLineSolution(
    val canFill: BooleanArray,
    val canEmpty: BooleanArray,
    val leftmost: IntArray,
    val rightmost: IntArray,
    val fixedStarts: IntArray,
)

internal fun solveNonogramLine(line: IntArray, blocks: IntArray): NonogramLineSolution? {
    val n = line.size
    val k = blocks.size
    val emptyPrefix = IntArray(n + 1)
    val filledPrefix = IntArray(n + 1)
    for (i in 0 until n) {
        emptyPrefix[i + 1] = emptyPrefix[i] + if (line[i] == EMPTY) 1 else 0
        filledPrefix[i + 1] = filledPrefix[i] + if (line[i] == FILLED) 1 else 0
    }
    fun mayBeEmpty(i: Int) = line[i] != FILLED
    fun blockFits(start: Int, length: Int) =
        start >= 0 && start + length <= n && emptyPrefix[start + length] - emptyPrefix[start] == 0
    fun noFilledIn(from: Int, until: Int) = filledPrefix[until] - filledPrefix[from] == 0

    val prefix = Array(k + 1) { BooleanArray(n + 1) }
    prefix[0][0] = true
    for (i in 1..n) prefix[0][i] = prefix[0][i - 1] && mayBeEmpty(i - 1)
    for (j in 1..k) {
        val length = blocks[j - 1]
        for (i in 0..n) {
            val endsEmpty = i > 0 && prefix[j][i - 1] && mayBeEmpty(i - 1)
            val start = i - length
            val endsWithBlock = start >= 0 && blockFits(start, length) &&
                if (start == 0) prefix[j - 1][0] else mayBeEmpty(start - 1) && prefix[j - 1][start - 1]
            prefix[j][i] = endsEmpty || endsWithBlock
        }
    }

    val suffix = Array(k + 1) { BooleanArray(n + 1) }
    suffix[k][n] = true
    for (i in n - 1 downTo 0) suffix[k][i] = suffix[k][i + 1] && mayBeEmpty(i)
    for (j in k - 1 downTo 0) {
        val length = blocks[j]
        for (i in n downTo 0) {
            val startsEmpty = i < n && suffix[j][i + 1] && mayBeEmpty(i)
            val end = i + length
            val startsWithBlock = blockFits(i, length) &&
                if (end == n) suffix[j + 1][n] else mayBeEmpty(end) && suffix[j + 1][end + 1]
            suffix[j][i] = startsEmpty || startsWithBlock
        }
    }
    if (!suffix[0][0]) return null

    fun fitsBefore(j: Int, start: Int) =
        if (start == 0) prefix[j][0] else mayBeEmpty(start - 1) && prefix[j][start - 1]
    fun fitsAfter(j: Int, end: Int) =
        if (end == n) suffix[j + 1][n] else mayBeEmpty(end) && suffix[j + 1][end + 1]

    val canEmpty = BooleanArray(n) { x -> mayBeEmpty(x) && (0..k).any { j -> prefix[j][x] && suffix[j][x + 1] } }
    val cover = IntArray(n + 1)
    val fixedStarts = IntArray(k) { -1 }
    for (j in 0 until k) {
        val length = blocks[j]
        var feasibleStarts = 0
        for (start in 0..n - length) {
            if (blockFits(start, length) && fitsBefore(j, start) && fitsAfter(j, start + length)) {
                cover[start] += 1
                cover[start + length] -= 1
                feasibleStarts += 1
                fixedStarts[j] = start
            }
        }
        if (feasibleStarts != 1) fixedStarts[j] = -1
    }
    val canFill = BooleanArray(n)
    var running = 0
    for (x in 0 until n) {
        running += cover[x]
        canFill[x] = running > 0
    }

    val leftmost = IntArray(k)
    var position = 0
    for (j in 0 until k) {
        val length = blocks[j]
        var start = position
        while (!(blockFits(start, length) && noFilledIn(position, start) && fitsAfter(j, start + length))) {
            start += 1
            check(start + length <= n)
        }
        leftmost[j] = start
        position = start + length + 1
    }

    val rightmost = IntArray(k)
    var limit = n
    for (j in k - 1 downTo 0) {
        val length = blocks[j]
        var end = limit
        while (!(blockFits(end - length, length) && noFilledIn(end, limit) && fitsBefore(j, end - length))) {
            end -= 1
            check(end - length >= 0)
        }
        rightmost[j] = end - length
        limit = end - length - 1
    }

    return NonogramLineSolution(canFill, canEmpty, leftmost, rightmost, fixedStarts)
}

internal class NonogramWorkBoard(val rows: Int, val cols: Int, private val cells: Array<IntArray>) {
    operator fun get(row: Int, col: Int): Int = cells[row][col]

    operator fun set(row: Int, col: Int, value: Int) {
        cells[row][col] = value
    }

    fun line(line: NonogramLine): IntArray =
        if (line.isRow) cells[line.index].copyOf() else IntArray(rows) { cells[it][line.index] }

    fun cellOf(line: NonogramLine, position: Int): Pair<Int, Int> =
        if (line.isRow) line.index to position else position to line.index

    fun copy(): NonogramWorkBoard = NonogramWorkBoard(rows, cols, Array(rows) { cells[it].copyOf() })

    fun unknownCount(): Int = cells.sumOf { row -> row.count { it == UNKNOWN } }

    companion object {
        fun blank(rows: Int, cols: Int) = NonogramWorkBoard(rows, cols, Array(rows) { IntArray(cols) { UNKNOWN } })

        fun of(grid: NonogramGrid): NonogramWorkBoard {
            val cols = grid.firstOrNull()?.size ?: 0
            return NonogramWorkBoard(grid.size, cols, Array(grid.size) { r -> IntArray(cols) { c -> grid[r][c] ?: UNKNOWN } })
        }
    }
}

internal class NonogramClues(rowClues: List<List<Int>>, colClues: List<List<Int>>) {
    val rows: List<IntArray> = rowClues.map(::clueBlocks)
    val cols: List<IntArray> = colClues.map(::clueBlocks)
    val lines: List<NonogramLine> = rows.indices.map { NonogramLine(true, it) } + cols.indices.map { NonogramLine(false, it) }

    fun blocks(line: NonogramLine): IntArray = if (line.isRow) rows[line.index] else cols[line.index]

    fun lineLength(line: NonogramLine): Int = if (line.isRow) cols.size else rows.size
}

internal fun propagateNonogramLines(
    board: NonogramWorkBoard,
    clues: NonogramClues,
    dirty: ArrayDeque<NonogramLine>,
    onForced: ((NonogramLine, NonogramDeduction) -> Unit)? = null,
): NonogramLine? {
    val queued = dirty.toMutableSet()
    while (dirty.isNotEmpty()) {
        val line = dirty.removeFirst()
        queued.remove(line)
        val cells = board.line(line)
        val solution = solveNonogramLine(cells, clues.blocks(line)) ?: return line
        for (position in cells.indices) {
            if (cells[position] != UNKNOWN) continue
            val value = when {
                !solution.canEmpty[position] -> FILLED
                !solution.canFill[position] -> EMPTY
                else -> continue
            }
            val (row, col) = board.cellOf(line, position)
            board[row, col] = value
            onForced?.invoke(line, NonogramDeduction(row, col, value))
            val crossing = if (line.isRow) NonogramLine(false, col) else NonogramLine(true, row)
            if (queued.add(crossing)) dirty.addLast(crossing)
        }
    }
    return null
}

fun countNonogramSolutions(rowClues: List<List<Int>>, colClues: List<List<Int>>, limit: Int = 2): Int {
    val clues = NonogramClues(rowClues, colClues)
    return countSolutions(NonogramWorkBoard.blank(rowClues.size, colClues.size), clues, ArrayDeque(clues.lines), limit)
}

private fun countSolutions(board: NonogramWorkBoard, clues: NonogramClues, dirty: ArrayDeque<NonogramLine>, limit: Int): Int {
    if (propagateNonogramLines(board, clues, dirty) != null) return 0
    var branchRow = -1
    var branchCol = -1
    search@ for (r in 0 until board.rows) {
        for (c in 0 until board.cols) {
            if (board[r, c] == UNKNOWN) {
                branchRow = r
                branchCol = c
                break@search
            }
        }
    }
    if (branchRow < 0) return 1
    var found = 0
    for (value in intArrayOf(FILLED, EMPTY)) {
        val trial = board.copy()
        trial[branchRow, branchCol] = value
        found += countSolutions(trial, clues, ArrayDeque(listOf(NonogramLine(true, branchRow), NonogramLine(false, branchCol))), limit - found)
        if (found >= limit) return found
    }
    return found
}
