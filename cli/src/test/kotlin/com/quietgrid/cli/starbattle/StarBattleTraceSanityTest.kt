package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.classifyStarBattlePuzzle
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.Test

class StarBattleTraceSanityTest {
    @Test
    fun `a seeded 9x9 two-star board softens to easy`() {
        val random = Random(4)
        val solution = assertNotNull(generateStarBattleSolution(9, 2, random = random))
        val regions = assertNotNull(growStarBattleRegions(9, solution, random))
        val repaired = assertNotNull(repairStarBattleRegionsTowardUniqueSolution(9, 2, solution, regions, maxRepairAttempts = 400, random = random))
        val softened = softenStarBattleTowardGrade(9, 2, solution, repaired.regions, repaired.solveResult, "easy", random = random)
        assertEquals("easy", classifyStarBattlePuzzle(9, 2, softened.regions, softened.solveResult))
    }
}
