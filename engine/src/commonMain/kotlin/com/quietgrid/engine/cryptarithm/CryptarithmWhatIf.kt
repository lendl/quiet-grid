package com.quietgrid.engine.cryptarithm

const val CRYPTARITHM_HARD_MAX_DEPTH = 3
const val CRYPTARITHM_EXPERT_MAX_DEPTH = 5

data class CryptarithmWhatIfResult(val depth: Int, val forced: List<Pair<Char, Int>>, val brokenEquationIndex: Int?)

internal class CryptarithmBreak(val equationIndex: Int?)

private fun columnBreak(state: CryptarithmSolverState, columns: List<CryptarithmColumn>): Boolean {
    val values = state.digitArray()
    var carry = 0
    for ((position, column) in columns.withIndex()) {
        val top = position == columns.lastIndex
        val open = state.openIn(column.letters)
        when (open.size) {
            0 -> {
                val total = (column.balance(values) ?: return false) + carry
                if (!column.fits(total, top)) return true
                carry = floorDivTen(total)
            }
            1 -> {
                val letter = open.single()
                return state.candidates(letter).none { digit ->
                    values[letter - 'A'] = digit
                    val total = column.balance(values)
                    values[letter - 'A'] = -1
                    total != null && column.fits(total + carry, top)
                }
            }
            else -> return false
        }
    }
    return false
}

internal fun visibleBreak(state: CryptarithmSolverState): CryptarithmBreak? {
    if (state.hasContradiction) return CryptarithmBreak(null)
    val values = state.digitArray()
    for (constraint in state.constraints()) {
        val open = state.openIn(constraint.letters)
        if (open.isEmpty()) {
            if (constraint.test(values) == false) return CryptarithmBreak(constraint.index)
            continue
        }
        val equation = constraint.equation
        val workable = open.size == 1 || (equation != null && equation.words.count { word -> word.any { it in open } } == 1)
        if (workable && state.fittingAssignments(open, constraint.test, 0)?.isEmpty() == true) return CryptarithmBreak(constraint.index)
    }
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        val columns = stackedColumns(equation) ?: continue
        if (columnBreak(state, columns)) return CryptarithmBreak(index)
    }
    return null
}

private fun forcedMove(state: CryptarithmSolverState): CryptarithmStep? =
    findOnlyDigitLeft(state) ?: findWorkItOut(state) ?: findColumnWorkOut(state)

fun cryptarithmWhatIf(state: CryptarithmSolverState, letter: Char, digit: Int, maxDepth: Int): CryptarithmWhatIfResult? {
    val trial = state.copy()
    trial.fix(letter, digit)
    val forced = mutableListOf<Pair<Char, Int>>()
    var depth = 0
    while (true) {
        visibleBreak(trial)?.let { return CryptarithmWhatIfResult(depth, forced, it.equationIndex) }
        if (depth == maxDepth || trial.isSolved) return null
        val move = forcedMove(trial) ?: return null
        trial.apply(move)
        forced += move.fixed.toList()
        depth++
    }
}

internal fun findWhatIf(state: CryptarithmSolverState, maxDepth: Int): CryptarithmStep? {
    val letters = state.openLetters.sortedWith(compareBy<Char>({ state.candidates(it).size }, { it }))
    var best: CryptarithmStep? = null
    var limit = maxDepth
    for (letter in letters) {
        val width = state.candidates(letter).size
        for (digit in state.candidates(letter).sorted()) {
            val result = cryptarithmWhatIf(state, letter, digit, limit) ?: continue
            if (best != null && result.depth >= best.whatIfDepth) continue
            best = CryptarithmStep(
                CryptarithmTechnique.WHAT_IF,
                removed = mapOf(letter to setOf(digit)),
                whatIfDepth = result.depth,
                searchWidth = width,
                testedLetter = letter,
                testedDigit = digit,
                forced = result.forced,
                brokenEquationIndex = result.brokenEquationIndex,
            )
            if (result.depth == 0) return best
            limit = result.depth - 1
        }
    }
    return best
}

fun cryptarithmStepTier(step: CryptarithmStep): Int = when {
    step.technique != CryptarithmTechnique.WHAT_IF -> step.technique.tier
    step.whatIfDepth <= CRYPTARITHM_HARD_MAX_DEPTH -> 2
    else -> 3
}
