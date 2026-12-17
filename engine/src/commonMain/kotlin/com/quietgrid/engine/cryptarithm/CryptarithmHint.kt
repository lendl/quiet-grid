package com.quietgrid.engine.cryptarithm

sealed interface CryptarithmHint {
    data class BrokenEquation(val equationIndex: Int) : CryptarithmHint

    data class DeadEnd(val letter: Char) : CryptarithmHint

    data class Step(val step: CryptarithmStep) : CryptarithmHint

    data class FreeChoice(val letter: Char, val digit: Int) : CryptarithmHint
}

fun findCryptarithmHint(
    puzzle: CryptarithmPuzzle,
    playerDigits: Map<Char, Int>,
    recentFirst: List<Char>,
    known: Map<Char, Set<Int>> = emptyMap(),
    allowFreeChoice: Boolean,
): CryptarithmHint? {
    for ((index, equation) in puzzle.equations.withIndex()) {
        val alone = CryptarithmPuzzle(listOf(equation), emptyMap())
        if (countCryptarithmSolutions(alone, fixed = playerDigits, cap = 1) == 0) return CryptarithmHint.BrokenEquation(index)
    }
    if (findCryptarithmSolution(puzzle, fixed = playerDigits) == null) {
        val letter = recentFirst.firstOrNull { findCryptarithmSolution(puzzle, fixed = playerDigits - it) != null }
            ?: recentFirst.firstOrNull()
            ?: return null
        return CryptarithmHint.DeadEnd(letter)
    }
    val playerPuzzle = CryptarithmPuzzle(puzzle.equations, playerDigits.filterKeys { it in puzzle.letters })
    val state = CryptarithmSolverState(playerPuzzle)
    for ((letter, digits) in known) state.remove(letter, digits)
    nextCryptarithmStep(state)?.let { return CryptarithmHint.Step(it) }
    if (allowFreeChoice && !state.isSolved && cryptarithmFreeChoiceHolds(playerPuzzle, state)) {
        val choice = freeChoiceStep(state).fixed.entries.single()
        return CryptarithmHint.FreeChoice(choice.key, choice.value)
    }
    return null
}
