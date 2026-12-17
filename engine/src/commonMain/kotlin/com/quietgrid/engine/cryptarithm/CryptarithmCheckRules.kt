package com.quietgrid.engine.cryptarithm

const val CRYPTARITHM_CASE_CHECK_CAP = 6

fun cryptarithmPairs(equation: CryptarithmEquation, state: CryptarithmSolverState): List<Pair<Int, Int>>? {
    val open = state.openIn(equation.letters)
    if (open.size != 2) return null
    val fits = state.fittingAssignments(open, cryptarithmEquationTest(equation), Int.MAX_VALUE - 1) ?: return null
    return fits.map { it[0] to it[1] }
}

internal fun caseCheck(
    state: CryptarithmSolverState,
    letters: Collection<Char>,
    test: (IntArray) -> Boolean?,
): Map<Char, Set<Int>>? {
    val open = state.openIn(letters)
    if (open.size !in 1..2) return null
    val fits = state.fittingAssignments(open, test, CRYPTARITHM_CASE_CHECK_CAP) ?: return null
    if (fits.isEmpty()) return null
    return state.removalsFrom(open, fits).takeIf { it.isNotEmpty() }
}

internal fun findCaseCheck(state: CryptarithmSolverState): CryptarithmStep? =
    state.constraints().firstNotNullOfOrNull { constraint ->
        caseCheck(state, constraint.letters, constraint.test)?.let {
            CryptarithmStep(CryptarithmTechnique.CASE_CHECK, equationIndex = constraint.index, removed = it)
        }
    }

internal fun findLetterPair(state: CryptarithmSolverState): CryptarithmStep? {
    val open = state.openLetters
    for (i in open.indices) for (j in i + 1 until open.size) {
        val pair = state.candidates(open[i])
        if (pair.size != 2 || state.candidates(open[j]) != pair) continue
        val removed = open.filter { it != open[i] && it != open[j] }
            .mapNotNull { other -> (state.candidates(other) intersect pair).takeIf { it.isNotEmpty() }?.let { other to it } }
            .toMap()
        if (removed.isNotEmpty()) return CryptarithmStep(CryptarithmTechnique.LETTER_PAIR, removed = removed)
    }
    return null
}

internal fun findCarryCases(state: CryptarithmSolverState): CryptarithmStep? {
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        val columns = stackedColumns(equation) ?: continue
        val carries = state.carryInto(columns)
        val values = state.digitArray()
        for ((place, column) in columns.withIndex()) {
            val open = state.openIn(column.letters)
            if (open.size != 1) continue
            val letter = open.single()
            val top = place == columns.lastIndex
            val fits = state.candidates(letter).filter { digit ->
                values[letter - 'A'] = digit
                val balance = column.balance(values)
                values[letter - 'A'] = -1
                balance != null && carries[place].any { carry -> column.fits(balance + carry, top) }
            }
            val removed = state.candidates(letter) - fits.toSet()
            if (fits.isNotEmpty() && removed.isNotEmpty()) {
                return CryptarithmStep(CryptarithmTechnique.CARRY_CASES, equationIndex = index, removed = mapOf(letter to removed))
            }
        }
    }
    return null
}

private class Bounds(val low: Long, val high: Long) {
    val empty: Boolean get() = low > high
}

private val EMPTY_BOUNDS = Bounds(1, 0)

private fun boundsOf(expression: CryptarithmExpression, low: IntArray, high: IntArray): Bounds = when (expression) {
    is CryptarithmExpression.Word -> {
        var min = 0L
        var max = 0L
        for (letter in expression.letters) {
            min = min * 10 + low[letter - 'A']
            max = max * 10 + high[letter - 'A']
        }
        Bounds(min, max)
    }
    is CryptarithmExpression.Root -> {
        val inner = boundsOf(expression.inner, low, high)
        if (inner.empty) {
            EMPTY_BOUNDS
        } else {
            val rootLow = integerSquareRoot(inner.low).let { if (it * it < inner.low) it + 1 else it }
            Bounds(rootLow, integerSquareRoot(inner.high))
        }
    }
    is CryptarithmExpression.Binary -> {
        val a = boundsOf(expression.left, low, high)
        val b = boundsOf(expression.right, low, high)
        if (a.empty || b.empty) EMPTY_BOUNDS else combineBounds(expression.operator, a, b)
    }
}

private fun combineBounds(operator: CryptarithmOperator, a: Bounds, b: Bounds): Bounds = when (operator) {
    CryptarithmOperator.PLUS -> Bounds(a.low + b.low, a.high + b.high)
    CryptarithmOperator.MINUS -> Bounds(maxOf(0, a.low - b.high), a.high - b.low)
    CryptarithmOperator.TIMES -> Bounds(a.low * b.low, a.high * b.high)
    CryptarithmOperator.DIVIDE -> {
        val divisorLow = maxOf(1, b.low)
        if (b.high < 1) EMPTY_BOUNDS else Bounds((a.low + b.high - 1) / b.high, a.high / divisorLow)
    }
    CryptarithmOperator.POWER -> {
        val exponentLow = maxOf(0, b.low)
        val exponentHigh = minOf(CRYPTARITHM_MAX_EXPONENT.toLong(), b.high)
        if (exponentLow > exponentHigh) {
            EMPTY_BOUNDS
        } else {
            val powerLow = if (a.low == 0L) 0L else cryptarithmPower(a.low, exponentLow).let { if (it < 0) CRYPTARITHM_MAX_POWER + 1 else it }
            val powerHigh = if (a.high <= 1) maxOf(a.high, 1) else minOf(CRYPTARITHM_MAX_POWER, boundedPower(a.high, exponentHigh))
            Bounds(powerLow, powerHigh)
        }
    }
}

private fun boundedPower(base: Long, exponent: Long): Long {
    var result = 1L
    repeat(exponent.toInt()) {
        result *= base
        if (result > CRYPTARITHM_MAX_POWER) return CRYPTARITHM_MAX_POWER
    }
    return result
}

private fun overlaps(equation: CryptarithmEquation, low: IntArray, high: IntArray): Boolean {
    val left = boundsOf(equation.left, low, high)
    val right = boundsOf(equation.right, low, high)
    return !left.empty && !right.empty && maxOf(left.low, right.low) <= minOf(left.high, right.high)
}

internal fun sizeCheck(state: CryptarithmSolverState, equation: CryptarithmEquation): Map<Char, Set<Int>> {
    val letters = equation.letters.sorted()
    val allowed = letters.associateWith { state.candidates(it).toMutableSet() }
    val low = IntArray(26)
    val high = IntArray(26)
    fun refresh(letter: Char) {
        val digits = allowed.getValue(letter)
        low[letter - 'A'] = digits.minOrNull() ?: 0
        high[letter - 'A'] = digits.maxOrNull() ?: 0
    }
    letters.forEach(::refresh)
    var changed = true
    while (changed) {
        changed = false
        for (letter in letters) {
            val digits = allowed.getValue(letter)
            if (digits.size <= 1) continue
            val keep = digits.filter { digit ->
                low[letter - 'A'] = digit
                high[letter - 'A'] = digit
                overlaps(equation, low, high)
            }
            refresh(letter)
            if (keep.isNotEmpty() && keep.size < digits.size) {
                digits.retainAll(keep.toSet())
                refresh(letter)
                changed = true
            }
        }
    }
    return letters.mapNotNull { letter ->
        (state.candidates(letter) - allowed.getValue(letter)).takeIf { it.isNotEmpty() }?.let { letter to it }
    }.toMap()
}

internal fun findSizeCheck(state: CryptarithmSolverState): CryptarithmStep? {
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        if (state.openIn(equation.letters).isEmpty()) continue
        val removed = sizeCheck(state, equation)
        if (removed.isNotEmpty()) return CryptarithmStep(CryptarithmTechnique.SIZE_CHECK, equationIndex = index, removed = removed)
    }
    return null
}
