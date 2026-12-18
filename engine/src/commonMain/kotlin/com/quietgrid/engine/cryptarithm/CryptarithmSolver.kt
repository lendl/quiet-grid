package com.quietgrid.engine.cryptarithm

private const val CRYPTARITHM_STEP_LIMIT = 400

data class CryptarithmSolveResult(
    val solved: Boolean,
    val steps: List<CryptarithmStep>,
    val freeChoices: Int,
    val freeChoiceHolds: Boolean,
)

fun findCryptarithmStep(technique: CryptarithmTechnique, state: CryptarithmSolverState): CryptarithmStep? = when (technique) {
    CryptarithmTechnique.ONLY_DIGIT_LEFT -> findOnlyDigitLeft(state)
    CryptarithmTechnique.ONLY_LETTER_LEFT -> findOnlyLetterLeft(state)
    CryptarithmTechnique.WORK_IT_OUT -> findWorkItOut(state)
    CryptarithmTechnique.COLUMN_WORK_OUT -> findColumnWorkOut(state)
    CryptarithmTechnique.COLUMN_CHECK -> findColumnCheck(state)
    CryptarithmTechnique.LEADING_ONE -> findLeadingOne(state)
    CryptarithmTechnique.REVERSAL -> findReversal(state)
    CryptarithmTechnique.ZERO_AND_ONE -> findZeroAndOne(state)
    CryptarithmTechnique.SQUARES -> findSquares(state)
    CryptarithmTechnique.UNITS_DIGIT -> findUnitsDigit(state)
    CryptarithmTechnique.ODD_AND_EVEN -> findOddAndEven(state)
    CryptarithmTechnique.LETTER_PAIR -> findLetterPair(state)
    CryptarithmTechnique.CARRY_CASES -> findCarryCases(state)
    CryptarithmTechnique.SIZE_CHECK -> findSizeCheck(state)
    CryptarithmTechnique.CASE_CHECK -> findCaseCheck(state)
    CryptarithmTechnique.SAME_DIGIT_NUMBERS -> findSameDigitNumbers(state)
    CryptarithmTechnique.DIVISIBILITY -> findDivisibility(state)
    CryptarithmTechnique.CASTING_OUT_NINES -> findCastingOutNines(state)
    CryptarithmTechnique.CARRY_CHAIN -> findCarryChain(state)
    CryptarithmTechnique.POWER_DIGITS -> findPowerDigits(state)
    else -> null
}

private val STEP_ORDER = CryptarithmTechnique.entries.filter {
    it != CryptarithmTechnique.WHAT_IF && it != CryptarithmTechnique.FREE_CHOICE
}

fun nextCryptarithmStep(state: CryptarithmSolverState, maxTier: Int = 3): CryptarithmStep? {
    if (state.isSolved || state.hasContradiction) return null
    for (tier in 0..minOf(maxTier, 3)) {
        for (technique in STEP_ORDER) {
            if (technique.tier == tier) findCryptarithmStep(technique, state)?.let { return it }
        }
        when (tier) {
            2 -> findWhatIf(state, CRYPTARITHM_HARD_MAX_DEPTH)?.let { return it }
            3 -> findWhatIf(state, CRYPTARITHM_EXPERT_MAX_DEPTH)?.let { return it }
        }
    }
    return null
}

fun solveCryptarithm(
    puzzle: CryptarithmPuzzle,
    maxTier: Int = 3,
    allowFreeChoice: Boolean = false,
    initialRemovals: Map<Char, Set<Int>> = emptyMap(),
): CryptarithmSolveResult {
    val state = CryptarithmSolverState(puzzle)
    for ((letter, digits) in initialRemovals) state.remove(letter, digits)
    var freeChoices = 0
    var freeChoiceHolds = true
    while (state.history.size < CRYPTARITHM_STEP_LIMIT) {
        val step = nextCryptarithmStep(state, maxTier)
        if (step != null) {
            state.apply(step)
            continue
        }
        if (!allowFreeChoice || state.isSolved || state.hasContradiction) break
        if (!cryptarithmFreeChoiceHolds(puzzle, state)) {
            freeChoiceHolds = false
            break
        }
        state.apply(freeChoiceStep(state))
        freeChoices++
    }
    val solved = state.isSolved && !state.hasContradiction && isCryptarithmSolved(puzzle, state.fixedMap())
    return CryptarithmSolveResult(solved, state.history.toList(), freeChoices, freeChoiceHolds)
}

internal fun freeChoiceStep(state: CryptarithmSolverState): CryptarithmStep {
    val letter = state.openLetters.minWith(compareBy<Char>({ state.candidates(it).size }, { state.puzzle.letters.indexOf(it) }))
    return CryptarithmStep(CryptarithmTechnique.FREE_CHOICE, fixed = mapOf(letter to state.candidates(letter).min()))
}
