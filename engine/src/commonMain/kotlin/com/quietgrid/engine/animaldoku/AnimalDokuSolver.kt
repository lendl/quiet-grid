package com.quietgrid.engine.animaldoku

data class AnimalDokuSolveStep(val technique: AnimalDokuTechnique, val chainDepth: Int)

data class AnimalDokuSolveResult(val solved: Boolean, val steps: List<AnimalDokuSolveStep>, val remainingCandidates: Int = 0)

const val ANIMALDOKU_HARD_MAX_WHAT_IF_DEPTH = 3
const val ANIMALDOKU_EXPERT_MAX_WHAT_IF_DEPTH = 5
const val ANIMALDOKU_HARD_MAX_PAIRING = 3
const val ANIMALDOKU_EXPERT_MAX_PAIRING = 6

fun nextAnimalDokuStep(state: AnimalDokuSolverState): AnimalDokuStep? =
    findSingleton(state)
        ?: findConfinement(state)
        ?: findShortestChainContradiction(state, maxForced = 0)
        ?: (2..ANIMALDOKU_HARD_MAX_PAIRING).firstNotNullOfOrNull { findPairing(state, it) }
        ?: findShortestChainContradiction(state, ANIMALDOKU_HARD_MAX_WHAT_IF_DEPTH)
        ?: (ANIMALDOKU_HARD_MAX_PAIRING + 1..ANIMALDOKU_EXPERT_MAX_PAIRING).firstNotNullOfOrNull { findPairing(state, it) }
        ?: findShortestChainContradiction(state, ANIMALDOKU_EXPERT_MAX_WHAT_IF_DEPTH)

fun AnimalDokuSolverState.apply(step: AnimalDokuStep) {
    when (step) {
        is AnimalDokuStep.Placement -> place(step.row, step.col)
        is AnimalDokuStep.Elimination -> step.cells.forEach { (r, c) -> eliminated[r][c] = true }
    }
}

fun solveAnimalDoku(size: Int, regionOf: List<List<Int>>): AnimalDokuSolveResult {
    val state = AnimalDokuSolverState(size, regionOf)
    val steps = mutableListOf<AnimalDokuSolveStep>()

    while (!state.isSolved()) {
        val step = nextAnimalDokuStep(state)
            ?: return AnimalDokuSolveResult(solved = false, steps = steps, remainingCandidates = state.candidateCount())
        state.apply(step)
        steps.add(AnimalDokuSolveStep(step.technique, (step as? AnimalDokuStep.Elimination)?.chainDepth ?: 0))
    }

    return AnimalDokuSolveResult(solved = true, steps = steps)
}
