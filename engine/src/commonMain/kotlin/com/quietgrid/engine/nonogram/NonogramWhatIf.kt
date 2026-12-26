package com.quietgrid.engine.nonogram

data class NonogramWhatIfLink(val line: NonogramLine, val cells: List<NonogramDeduction>)

data class NonogramWhatIf(
    val tried: NonogramDeduction,
    val links: List<NonogramWhatIfLink>,
    val broken: NonogramLine,
)

private data class WhatIfMove(val line: NonogramLine, val cell: NonogramDeduction)

fun traceNonogramWhatIf(
    board: NonogramGrid,
    rowClues: List<List<Int>>,
    colClues: List<List<Int>>,
    tried: NonogramDeduction,
): NonogramWhatIf? {
    val clues = NonogramClues(rowClues, colClues)
    val start = NonogramWorkBoard.of(board)
    if (start[tried.row, tried.col] != UNKNOWN) return null
    val trial = start.copy()
    trial[tried.row, tried.col] = tried.value
    val moves = mutableListOf<WhatIfMove>()
    val crossing = ArrayDeque(listOf(NonogramLine(true, tried.row), NonogramLine(false, tried.col)))
    val broken = propagateNonogramLines(trial, clues, crossing) { line, cell -> moves += WhatIfMove(line, cell) } ?: return null
    val kept = withoutIdleMoves(start, clues, tried, movesFeeding(moves, broken), broken)
    return NonogramWhatIf(tried, linksOf(kept), broken)
}

private fun movesFeeding(moves: List<WhatIfMove>, broken: NonogramLine): List<WhatIfMove> {
    val needed = mutableSetOf(broken)
    val kept = ArrayDeque<WhatIfMove>()
    for (move in moves.asReversed()) {
        if (NonogramLine(true, move.cell.row) in needed || NonogramLine(false, move.cell.col) in needed) {
            kept.addFirst(move)
            needed += move.line
        }
    }
    return kept.toList()
}

private fun withoutIdleMoves(
    start: NonogramWorkBoard,
    clues: NonogramClues,
    tried: NonogramDeduction,
    moves: List<WhatIfMove>,
    broken: NonogramLine,
): List<WhatIfMove> {
    var kept = moves
    for (index in kept.indices.reversed()) {
        val without = kept.filterIndexed { i, _ -> i != index }
        if (chainBreaks(start, clues, tried, without, broken)) kept = without
    }
    return kept
}

private fun chainBreaks(
    start: NonogramWorkBoard,
    clues: NonogramClues,
    tried: NonogramDeduction,
    moves: List<WhatIfMove>,
    broken: NonogramLine,
): Boolean {
    val trial = start.copy()
    trial[tried.row, tried.col] = tried.value
    var cachedLine: NonogramLine? = null
    var cached: NonogramLineSolution? = null
    for (move in moves) {
        val solution = cached.takeIf { move.line == cachedLine }
            ?: solveNonogramLine(trial.line(move.line), clues.blocks(move.line))
            ?: return false
        cachedLine = move.line
        cached = solution
        val position = if (move.line.isRow) move.cell.col else move.cell.row
        val forced = when {
            !solution.canEmpty[position] -> FILLED
            !solution.canFill[position] -> EMPTY
            else -> return false
        }
        if (forced != move.cell.value) return false
        trial[move.cell.row, move.cell.col] = move.cell.value
    }
    return solveNonogramLine(trial.line(broken), clues.blocks(broken)) == null
}

private fun linksOf(moves: List<WhatIfMove>): List<NonogramWhatIfLink> {
    val links = mutableListOf<NonogramWhatIfLink>()
    for (move in moves) {
        val last = links.lastOrNull()
        if (last != null && last.line == move.line) {
            links[links.lastIndex] = last.copy(cells = last.cells + move.cell)
        } else {
            links += NonogramWhatIfLink(move.line, listOf(move.cell))
        }
    }
    return links
}
