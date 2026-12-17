package com.quietgrid.engine.cryptarithm

import kotlin.test.assertNotNull

internal fun puzzleOf(lines: List<String>, givens: Map<Char, Int> = emptyMap()) =
    CryptarithmPuzzle(lines.map(::parseCryptarithmEquation), givens)

internal fun stateOf(
    lines: List<String>,
    givens: Map<Char, Int> = emptyMap(),
    candidates: Map<Char, Set<Int>> = emptyMap(),
): CryptarithmSolverState {
    val state = CryptarithmSolverState(puzzleOf(lines, givens))
    for ((letter, allowed) in candidates) state.remove(letter, (0..9).toSet() - allowed)
    return state
}

internal fun appliedStep(technique: CryptarithmTechnique, state: CryptarithmSolverState): CryptarithmStep {
    val step = assertNotNull(findCryptarithmStep(technique, state))
    state.apply(step)
    return step
}
