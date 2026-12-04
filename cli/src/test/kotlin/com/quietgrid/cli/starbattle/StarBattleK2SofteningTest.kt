package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.classifyStarBattleK2Grade
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

private const val SOFTENING_SEED = 0

private class ExpertK2Puzzle(val solution: List<List<Int>>, val repaired: StarBattleRepairedPuzzle, val random: Random)

private fun expertK2Puzzle(): ExpertK2Puzzle {
    val random = Random(SOFTENING_SEED)
    val solution = assertNotNull(generateStarBattleSolution(8, 2, random = random))
    val regions = assertNotNull(growStarBattleRegions(8, solution, random))
    val repaired = assertNotNull(repairStarBattleRegionsTowardUniqueSolution(8, 2, solution, regions, random = random))
    return ExpertK2Puzzle(solution, repaired, random)
}

private fun soften(targetGrade: String, maxStallMutations: Int): StarBattleRepairedPuzzle {
    val puzzle = expertK2Puzzle()
    return softenStarBattleTowardGrade(
        size = 8,
        k = 2,
        solution = puzzle.solution,
        initialRegions = puzzle.repaired.regions,
        initialSolveResult = puzzle.repaired.solveResult,
        targetGrade = targetGrade,
        maxStallMutations = maxStallMutations,
        random = puzzle.random,
    )
}

class StarBattleK2SofteningTest {
    @Test
    fun `a naturally repaired k=2 puzzle at size 8 classifies as expert`() {
        assertEquals("expert", classifyStarBattleK2Grade(expertK2Puzzle().repaired.solveResult))
    }

    @Test
    fun `softening can redirect an expert puzzle to medium`() {
        assertEquals("medium", classifyStarBattleK2Grade(soften("medium", maxStallMutations = 3000).solveResult))
    }

    @Test
    fun `softening can redirect an expert puzzle to hard`() {
        assertEquals("hard", classifyStarBattleK2Grade(soften("hard", maxStallMutations = 6000).solveResult))
    }

    @Test
    fun `softening never returns an unsolved puzzle`() {
        assertTrue(soften("medium", maxStallMutations = 2000).solveResult.solved)
    }
}
