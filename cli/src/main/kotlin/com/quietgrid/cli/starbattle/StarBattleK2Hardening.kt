package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.classifyStarBattleGrade
import com.quietgrid.engine.starbattle.meetsStarBattleRegionShape
import com.quietgrid.engine.starbattle.solveStarBattle
import com.quietgrid.engine.starbattle.starBattleGradeRank
import kotlin.random.Random

fun hardenStarBattleTowardGrade(
    size: Int,
    k: Int,
    solution: List<List<Int>>,
    initial: StarBattleRepairedPuzzle,
    targetGrade: String,
    maxStallMutations: Int = 400,
    random: Random = Random.Default,
): StarBattleRepairedPuzzle {
    var best = initial
    var bestKey = starBattleHardnessKeyOf(initial.solveResult)
    var stall = 0
    val keepGoing = targetGrade == "expert"
    while (stall < maxStallMutations && (keepGoing || starBattleGradeRank(classifyStarBattleGrade(best.solveResult)) < starBattleGradeRank(targetGrade))) {
        stall++
        val mutated = mutateOneStarBattleBoundaryCell(size, solution, best.regions, random = random) ?: continue
        if (!meetsStarBattleRegionShape(targetGrade, size, mutated, k)) continue
        val candidateResult = solveStarBattle(size, k, mutated)
        if (!candidateResult.solved) continue
        val candidateKey = starBattleHardnessKeyOf(candidateResult)
        if (candidateKey < bestKey) continue
        if (candidateKey > bestKey) stall = 0
        best = StarBattleRepairedPuzzle(mutated, candidateResult)
        bestKey = candidateKey
    }
    return best
}
