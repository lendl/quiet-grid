package com.quietgrid.engine.starbattle

data class StarBattleSolveStep(val technique: StarBattleTechnique, val chainDepth: Int, val searchWidth: Int = 0)

data class StarBattleSolveResult(val solved: Boolean, val steps: List<StarBattleSolveStep>, val remainingCandidates: Int = 0)

const val STARBATTLE_HARD_MAX_WHAT_IF_DEPTH = 3
const val STARBATTLE_EXPERT_MAX_WHAT_IF_DEPTH = 5
const val STARBATTLE_EXPERT_MAX_PAIRING = 6

fun nextStarBattleStep(state: StarBattleSolverState): StarBattleStep? =
    findForcedPlacement(state)
        ?: findConfinement(state)
        ?: findCoverElimination(state)
        ?: findTouchElimination(state)
        ?: findPairing(state, 2)
        ?: findPairing(state, 3, StarBattleTechnique.TRIPLE_PAIRING)
        ?: findBlocks(state)
        ?: findChainContradiction(state, STARBATTLE_HARD_MAX_WHAT_IF_DEPTH)
        ?: (4..STARBATTLE_EXPERT_MAX_PAIRING)
            .firstNotNullOfOrNull { findPairing(state, it, StarBattleTechnique.LARGE_PAIRING) }
        ?: findMixedCounting(state)
        ?: findChainContradiction(state, STARBATTLE_EXPERT_MAX_WHAT_IF_DEPTH)

fun solveStarBattle(size: Int, k: Int, regionOf: List<List<Int>>): StarBattleSolveResult {
    val state = StarBattleSolverState(size, k, regionOf)
    val steps = mutableListOf<StarBattleSolveStep>()

    while (!state.isSolved()) {
        val step = nextStarBattleStep(state)
            ?: return StarBattleSolveResult(solved = false, steps = steps, remainingCandidates = state.candidateCount())
        val width = if (step.technique == StarBattleTechnique.CHAIN) starBattleSearchWidth(state) else 0
        when (step) {
            is StarBattleStep.Placement -> step.cells.forEach { (r, c) -> state.place(r, c) }
            is StarBattleStep.Elimination -> step.cells.forEach { (r, c) -> state.eliminated[r][c] = true }
        }
        steps.add(StarBattleSolveStep(step.technique, (step as? StarBattleStep.Elimination)?.chainDepth ?: 0, width))
    }

    return StarBattleSolveResult(solved = true, steps = steps)
}
