package com.quietgrid.engine.circuit

import com.quietgrid.engine.core.Difficulty

const val CIRCUIT_LONG_WHAT_IF_CHAIN = 2

data class CircuitSolveProfile(
    val loopSteps: Int,
    val deadEndSteps: Int,
    val contradictionSteps: Int,
    val longWhatIfSteps: Int,
    val maxChainLength: Int,
)

fun analyzeCircuitSolveResult(result: CircuitSolveResult): CircuitSolveProfile {
    val contradictions = result.steps.filter { it.technique == CircuitTechnique.CONTRADICTION }
    return CircuitSolveProfile(
        loopSteps = result.steps.count { it.technique == CircuitTechnique.NO_LOOP },
        deadEndSteps = result.steps.count { it.technique == CircuitTechnique.DEAD_END },
        contradictionSteps = contradictions.size,
        longWhatIfSteps = contradictions.count { it.chainLength >= CIRCUIT_LONG_WHAT_IF_CHAIN },
        maxChainLength = contradictions.maxOfOrNull { it.chainLength } ?: 0,
    )
}

fun circuitTeeCount(masks: IntArray): Int = masks.count { circuitArmCount(it) == 3 }

data class CircuitTier(
    val sizes: IntRange,
    val wrap: Boolean,
    val longWhatIfs: IntRange,
    val maxTees: Int = Int.MAX_VALUE,
) {
    fun fits(board: CircuitBoard): Boolean = board.rows == board.cols && board.rows in sizes && board.wrap == wrap
}

val CIRCUIT_TIERS: Map<Difficulty, CircuitTier> = mapOf(
    Difficulty.EASY to CircuitTier(5..6, wrap = false, longWhatIfs = 0..0, maxTees = 2),
    Difficulty.MEDIUM to CircuitTier(7..8, wrap = false, longWhatIfs = 1..2),
    Difficulty.HARD to CircuitTier(7..9, wrap = true, longWhatIfs = 3..9),
    Difficulty.EXPERT to CircuitTier(8..11, wrap = true, longWhatIfs = 12..40),
)

fun circuitTierDistance(tier: CircuitTier, profile: CircuitSolveProfile): Int {
    val count = profile.longWhatIfSteps
    val below = maxOf(0, tier.longWhatIfs.first - count)
    val above = maxOf(0, count - tier.longWhatIfs.last)
    return below + above
}

fun classifyCircuitDifficulty(board: CircuitBoard, result: CircuitSolveResult): Difficulty? {
    val masks = result.masks
    if (!result.solved || masks == null) return null
    val profile = analyzeCircuitSolveResult(result)
    val tees = circuitTeeCount(masks)
    return CIRCUIT_TIERS.entries.firstOrNull { (_, tier) ->
        tier.fits(board) && tees <= tier.maxTees && circuitTierDistance(tier, profile) == 0
    }?.key
}
