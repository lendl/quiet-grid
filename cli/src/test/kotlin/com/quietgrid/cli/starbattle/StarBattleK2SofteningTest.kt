package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.classifyStarBattleGrade
import com.quietgrid.engine.starbattle.classifyStarBattlePuzzle
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

private const val SOFTENING_SEED = 5
private const val HARDENING_SEED = 6

private class RepairedK2Puzzle(val size: Int, val solution: List<List<Int>>, val repaired: StarBattleRepairedPuzzle, val random: Random)

private fun repairedK2Puzzle(size: Int, seed: Int): RepairedK2Puzzle {
    val random = Random(seed)
    val solution = assertNotNull(generateStarBattleSolution(size, 2, random = random))
    val regions = assertNotNull(growStarBattleRegions(size, solution, random))
    val repaired = assertNotNull(repairStarBattleRegionsTowardUniqueSolution(size, 2, solution, regions, maxRepairAttempts = 400, random = random))
    return RepairedK2Puzzle(size, solution, repaired, random)
}

private fun soften(targetGrade: String): StarBattleRepairedPuzzle {
    val puzzle = repairedK2Puzzle(9, SOFTENING_SEED)
    return softenStarBattleTowardGrade(
        size = 9,
        k = 2,
        solution = puzzle.solution,
        initialRegions = puzzle.repaired.regions,
        initialSolveResult = puzzle.repaired.solveResult,
        targetGrade = targetGrade,
        maxStallMutations = 3000,
        random = puzzle.random,
    )
}

class StarBattleK2SofteningTest {
    @Test
    fun `the seeded repaired k=2 puzzle at size 9 starts out expert`() {
        assertEquals("expert", classifyStarBattleGrade(repairedK2Puzzle(9, SOFTENING_SEED).repaired.solveResult))
    }

    @Test
    fun `softening can redirect an expert puzzle to medium`() {
        val softened = soften("medium")
        assertTrue(softened.solveResult.solved)
        assertEquals("medium", classifyStarBattlePuzzle(9, 2, softened.regions, softened.solveResult))
    }

    @Test
    fun `hardening turns a seeded size 9 k=2 puzzle into an expert puzzle`() {
        val puzzle = repairedK2Puzzle(9, HARDENING_SEED)
        val hardened = hardenStarBattleTowardGrade(9, 2, puzzle.solution, puzzle.repaired, "expert", random = puzzle.random)
        assertTrue(hardened.solveResult.solved)
        assertEquals("expert", classifyStarBattlePuzzle(9, 2, hardened.regions, hardened.solveResult))
    }
}
