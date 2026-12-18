package com.quietgrid.engine.cryptarithm

private const val COLUMN_CHECK_OPEN_LIMIT = 2

private fun CryptarithmSolverState.columnFits(
    column: CryptarithmColumn,
    carryIn: Collection<Int>,
    carryOut: Collection<Int>?,
    top: Boolean,
): (IntArray) -> Boolean? = test@{ values ->
    val balance = column.balance(values) ?: return@test null
    carryIn.any { carry ->
        val total = balance + carry
        column.fits(total, top) && (top || carryOut == null || floorDivTen(total) in carryOut)
    }
}

private fun CryptarithmSolverState.possibleCarries(columns: List<CryptarithmColumn>): List<Set<Int>> {
    val ranges = carryInto(columns)
    val possible = ranges.map { it.toMutableSet() }.toMutableList()
    possible += mutableSetOf(0)
    for (place in columns.lastIndex downTo 0) {
        val column = columns[place]
        val open = openIn(column.letters)
        if (open.size > COLUMN_CHECK_OPEN_LIMIT) continue
        val top = place == columns.lastIndex
        val kept = possible[place].filter { carry ->
            val fits = fittingAssignments(open, columnFits(column, listOf(carry), possible[place + 1], top), 0)
            fits == null || fits.isNotEmpty()
        }
        if (kept.isNotEmpty()) possible[place] = kept.toMutableSet()
    }
    return possible
}

internal fun findColumnCheck(state: CryptarithmSolverState): CryptarithmStep? {
    if (!state.puzzle.isWordSum) return null
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        val columns = stackedColumns(equation) ?: continue
        val carries = state.possibleCarries(columns)
        for ((place, column) in columns.withIndex()) {
            val open = state.openIn(column.letters)
            if (open.isEmpty() || open.size > COLUMN_CHECK_OPEN_LIMIT) continue
            val top = place == columns.lastIndex
            val fits = state.fittingAssignments(open, state.columnFits(column, carries[place], carries[place + 1], top), Int.MAX_VALUE - 1)
                ?.takeIf { it.isNotEmpty() } ?: continue
            val removed = state.removalsFrom(open, fits)
            if (removed.isNotEmpty()) return CryptarithmStep(CryptarithmTechnique.COLUMN_CHECK, equationIndex = index, removed = removed)
        }
    }
    return null
}
