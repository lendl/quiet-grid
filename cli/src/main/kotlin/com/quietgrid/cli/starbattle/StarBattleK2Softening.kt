package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.StarBattleSolveResult
import com.quietgrid.engine.starbattle.analyzeStarBattleSolveResult
import com.quietgrid.engine.starbattle.classifyStarBattleGrade
import com.quietgrid.engine.starbattle.starBattleGradeRank
import com.quietgrid.engine.starbattle.solveStarBattle
import kotlin.random.Random

data class StarBattleHardnessKey(
    val tierRank: Int,
    val maxChainDepth: Int,
    val expertRepeats: Int,
    val hardRepeats: Int,
    val touchRepeats: Int,
) : Comparable<StarBattleHardnessKey> {
    override fun compareTo(other: StarBattleHardnessKey): Int = compareValuesBy(
        this, other, { it.tierRank }, { it.maxChainDepth }, { it.expertRepeats }, { it.hardRepeats }, { it.touchRepeats },
    )
}

fun starBattleHardnessKeyOf(result: StarBattleSolveResult): StarBattleHardnessKey {
    val profile = analyzeStarBattleSolveResult(result)
    return StarBattleHardnessKey(profile.tierRank, profile.maxChainDepth, profile.expertRepeats, profile.hardRepeats, profile.touchRepeats)
}

fun isAcceptableSofteningCandidate(
    candidateResult: StarBattleSolveResult,
    candidateKey: StarBattleHardnessKey,
    bestKey: StarBattleHardnessKey,
    targetGrade: String,
): Boolean {
    val candidateGrade = classifyStarBattleGrade(candidateResult)
    if (starBattleGradeRank(candidateGrade) < starBattleGradeRank(targetGrade)) return false
    return candidateKey <= bestKey
}

fun softenStarBattleTowardGrade(
    size: Int,
    k: Int,
    solution: List<List<Int>>,
    initialRegions: List<List<Int>>,
    initialSolveResult: StarBattleSolveResult,
    targetGrade: String,
    maxStallMutations: Int = 2000,
    random: Random = Random.Default,
): StarBattleRepairedPuzzle {
    if (starBattleGradeRank(classifyStarBattleGrade(initialSolveResult)) < starBattleGradeRank(targetGrade)) {
        return StarBattleRepairedPuzzle(initialRegions, initialSolveResult)
    }

    var bestRegions = initialRegions
    var bestResult = initialSolveResult
    var bestKey = starBattleHardnessKeyOf(initialSolveResult)
    var stall = 0

    while (stall < maxStallMutations && classifyStarBattleGrade(bestResult) != targetGrade) {
        val mutated = mutateOneStarBattleBoundaryCell(size, solution, bestRegions, random = random)
        if (mutated == null) {
            stall++
            continue
        }
        val candidateResult = solveStarBattle(size, k, mutated)
        if (!candidateResult.solved) {
            stall++
            continue
        }
        val candidateKey = starBattleHardnessKeyOf(candidateResult)
        if (!isAcceptableSofteningCandidate(candidateResult, candidateKey, bestKey, targetGrade)) {
            stall++
            continue
        }
        val improved = candidateKey < bestKey
        bestRegions = mutated
        bestResult = candidateResult
        bestKey = candidateKey
        stall = if (improved) 0 else stall + 1
    }

    return StarBattleRepairedPuzzle(bestRegions, bestResult)
}
