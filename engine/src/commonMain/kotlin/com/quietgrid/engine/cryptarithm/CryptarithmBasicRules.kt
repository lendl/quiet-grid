package com.quietgrid.engine.cryptarithm

internal class CryptarithmConstraint(
    val index: Int,
    val letters: List<Char>,
    val equation: CryptarithmEquation?,
    val test: (IntArray) -> Boolean?,
)

internal fun cryptarithmEquationTest(equation: CryptarithmEquation): (IntArray) -> Boolean? = { values ->
    when (cryptarithmEquationStatus(equation, values)) {
        CryptarithmLineStatus.TRUE -> true
        CryptarithmLineStatus.FALSE -> false
        CryptarithmLineStatus.OPEN -> null
    }
}

internal fun CryptarithmSolverState.constraints(): List<CryptarithmConstraint> {
    val base = puzzle.equations.mapIndexed { index, equation ->
        CryptarithmConstraint(index, equation.letters.sorted(), equation, cryptarithmEquationTest(equation))
    }
    val extra = derived.mapIndexed { index, derived ->
        CryptarithmConstraint(puzzle.equations.size + index, derived.letters.sorted(), null, derived.test)
    }
    return base + extra
}

internal fun CryptarithmSolverState.openIn(letters: Collection<Char>): List<Char> = letters.filter { fixedDigit(it) == null }.distinct().sorted()

internal fun CryptarithmSolverState.fittingAssignments(open: List<Char>, test: (IntArray) -> Boolean?, limit: Int): List<IntArray>? {
    val values = digitArray()
    val used = BooleanArray(10)
    for (value in values) if (value >= 0) used[value] = true
    val masks = IntArray(open.size) { candidateMask(open[it]) }
    val result = mutableListOf<IntArray>()
    fun search(position: Int): Boolean {
        if (position == open.size) {
            if (test(values) == true) {
                result += IntArray(open.size) { values[open[it] - 'A'] }
                if (result.size > limit) return false
            }
            return true
        }
        val letter = open[position] - 'A'
        for (digit in 0..9) {
            if (masks[position] and (1 shl digit) == 0 || used[digit]) continue
            values[letter] = digit
            used[digit] = true
            val keepGoing = search(position + 1)
            values[letter] = -1
            used[digit] = false
            if (!keepGoing) return false
        }
        return true
    }
    return if (search(0)) result else null
}

internal fun CryptarithmSolverState.removalsFrom(open: List<Char>, fits: List<IntArray>): Map<Char, Set<Int>> =
    open.withIndex().mapNotNull { (index, letter) ->
        val removed = candidates(letter) - fits.map { it[index] }.toSet()
        if (removed.isEmpty()) null else letter to removed
    }.toMap()

private fun CryptarithmEquation.openWordOccurrences(open: Collection<Char>): Int = words.count { word -> word.any { it in open } }

internal fun findOnlyDigitLeft(state: CryptarithmSolverState): CryptarithmStep? {
    for (letter in state.openLetters) {
        val candidates = state.candidates(letter)
        if (candidates.size == 1) return CryptarithmStep(CryptarithmTechnique.ONLY_DIGIT_LEFT, fixed = mapOf(letter to candidates.single()))
    }
    return null
}

internal fun findOnlyLetterLeft(state: CryptarithmSolverState): CryptarithmStep? {
    if (state.puzzle.letters.size != 10) return null
    val taken = state.fixedMap().values.toSet()
    for (digit in 0..9) {
        if (digit in taken) continue
        val holders = state.openLetters.filter { digit in state.candidates(it) }
        if (holders.size == 1) return CryptarithmStep(CryptarithmTechnique.ONLY_LETTER_LEFT, fixed = mapOf(holders.single() to digit))
    }
    return null
}

internal fun workItOut(state: CryptarithmSolverState, constraint: CryptarithmConstraint): CryptarithmStep? {
    val open = state.openIn(constraint.letters)
    if (open.isEmpty()) return null
    val equation = constraint.equation
    val qualifies = open.size == 1 || (equation != null && equation.openWordOccurrences(open) == 1)
    if (!qualifies) return null
    val fits = state.fittingAssignments(open, constraint.test, 1) ?: return null
    if (fits.size != 1) return null
    return CryptarithmStep(
        CryptarithmTechnique.WORK_IT_OUT,
        equationIndex = constraint.index,
        fixed = open.withIndex().associate { (index, letter) -> letter to fits.single()[index] },
    )
}

internal fun findWorkItOut(state: CryptarithmSolverState): CryptarithmStep? =
    state.constraints().firstNotNullOfOrNull { workItOut(state, it) }

internal fun columnWorkOut(state: CryptarithmSolverState, equationIndex: Int, columns: List<CryptarithmColumn>): CryptarithmStep? {
    val values = state.digitArray()
    var carry = 0
    for ((position, column) in columns.withIndex()) {
        val top = position == columns.lastIndex
        val open = state.openIn(column.letters)
        when (open.size) {
            0 -> {
                val total = (column.balance(values) ?: return null) + carry
                if (!column.fits(total, top)) return null
                carry = floorDivTen(total)
            }
            1 -> {
                val letter = open.single()
                val fits = state.candidates(letter).filter { digit ->
                    values[letter - 'A'] = digit
                    val total = column.balance(values)
                    values[letter - 'A'] = -1
                    total != null && column.fits(total + carry, top)
                }
                return if (fits.size == 1) {
                    CryptarithmStep(CryptarithmTechnique.COLUMN_WORK_OUT, equationIndex = equationIndex, fixed = mapOf(letter to fits.single()))
                } else {
                    null
                }
            }
            else -> return null
        }
    }
    return null
}

internal fun findColumnWorkOut(state: CryptarithmSolverState): CryptarithmStep? =
    state.puzzle.equations.withIndex().firstNotNullOfOrNull { (index, equation) ->
        stackedColumns(equation)?.let { columnWorkOut(state, index, it) }
    }

internal fun findLeadingOne(state: CryptarithmSolverState): CryptarithmStep? {
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        val (sum, result) = stackedSides(equation) ?: continue
        if (sum !is CryptarithmExpression.Binary || sum.operator != CryptarithmOperator.PLUS) continue
        val left = sum.left as? CryptarithmExpression.Word ?: continue
        val right = sum.right as? CryptarithmExpression.Word ?: continue
        if (result.letters.length != maxOf(left.letters.length, right.letters.length) + 1) continue
        val leading = result.letters.first()
        if (state.fixedDigit(leading) != null || 1 !in state.candidates(leading)) continue
        return CryptarithmStep(CryptarithmTechnique.LEADING_ONE, equationIndex = index, fixed = mapOf(leading to 1))
    }
    return null
}
