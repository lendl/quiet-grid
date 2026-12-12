// cli/src/main/kotlin/com/quietgrid/cli/animaldoku/AnimalDokuHardening.kt
package com.quietgrid.cli.animaldoku

import com.quietgrid.engine.animaldoku.AnimalDokuSolveResult
import com.quietgrid.engine.animaldoku.analyzeSolveResult
import com.quietgrid.engine.animaldoku.classifyAnimalDokuDifficulty
import com.quietgrid.engine.animaldoku.classifyAnimalDokuPuzzle
import com.quietgrid.engine.animaldoku.minAnimalDokuRegionSize
import com.quietgrid.engine.animaldoku.solveAnimalDoku
import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random

data class HardnessKey(
    val tierRank: Int,
    val maxWhatIfDepth: Int,
    val tierRepeats: Int,
) : Comparable<HardnessKey> {
    override fun compareTo(other: HardnessKey): Int =
        compareValuesBy(this, other, { it.tierRank }, { it.maxWhatIfDepth }, { it.tierRepeats })
}

fun hardnessKeyOf(result: AnimalDokuSolveResult): HardnessKey {
    val profile = analyzeSolveResult(result)
    val repeats = when (profile.tierRank) {
        3 -> profile.expertRepeats
        2 -> profile.hardRepeats
        1 -> profile.mediumRepeats
        else -> profile.coverRepeats
    }
    return HardnessKey(profile.tierRank, profile.maxWhatIfDepth, repeats)
}

fun isAcceptableHardeningCandidate(
    size: Int,
    candidateResult: AnimalDokuSolveResult,
    candidateKey: HardnessKey,
    bestKey: HardnessKey,
    targetDifficulty: Difficulty,
): Boolean {
    val candidateDifficulty = classifyAnimalDokuDifficulty(candidateResult)
    if (candidateDifficulty != null && candidateDifficulty.ordinal > targetDifficulty.ordinal) return false
    return candidateKey >= bestKey
}

fun hardenTowardDifficulty(
    size: Int,
    solution: IntArray,
    initialRegions: List<List<Int>>,
    initialSolveResult: AnimalDokuSolveResult,
    targetDifficulty: Difficulty,
    maxStallMutations: Int = 2000,
    random: Random = Random.Default,
): AnimalDokuRepairedPuzzle {
    var bestRegions = initialRegions
    var bestResult = initialSolveResult
    var bestKey = hardnessKeyOf(initialSolveResult)
    var stall = 0

    val minRegionSize = minAnimalDokuRegionSize(targetDifficulty)
    while (stall < maxStallMutations && classifyAnimalDokuPuzzle(size, bestRegions, bestResult) != targetDifficulty) {
        val mutated = mutateOneBoundaryCell(size, solution, bestRegions, minRegionSize = minRegionSize, random = random)
        if (mutated == null) {
            stall++
            continue
        }
        val candidateResult = solveAnimalDoku(size, mutated)
        if (!candidateResult.solved) {
            stall++
            continue
        }
        val candidateKey = hardnessKeyOf(candidateResult)
        if (!isAcceptableHardeningCandidate(size, candidateResult, candidateKey, bestKey, targetDifficulty)) {
            stall++
            continue
        }
        val improved = candidateKey > bestKey
        bestRegions = mutated
        bestResult = candidateResult
        bestKey = candidateKey
        stall = if (improved) 0 else stall + 1
    }

    return AnimalDokuRepairedPuzzle(bestRegions, bestResult)
}
