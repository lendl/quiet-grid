package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.countStarBattleSolutions
import com.quietgrid.engine.starbattle.isValidStarBattleRegionGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StarBattleK2GeneratorTest {
    @Test
    fun `grows a valid region grid from a seeded k=2 solution`() {
        val random = Random(1)
        val solution = requireNotNull(generateStarBattleSolution(8, 2, random = random))
        val regions = requireNotNull(growStarBattleRegions(8, solution, random))
        assertTrue("regions are not a valid grid", isValidStarBattleRegionGrid(8, 2, regions))
    }

    @Test
    fun `repair turns a seeded 8x8 k=2 layout into a uniquely solvable one`() {
        val random = Random(1)
        val solution = requireNotNull(generateStarBattleSolution(8, 2, random = random))
        val initialRegions = requireNotNull(growStarBattleRegions(8, solution, random))
        val repaired = requireNotNull(repairStarBattleRegionsTowardUniqueSolution(8, 2, solution, initialRegions, random = random)) {
            "seed 1 did not repair"
        }
        assertTrue("technique solver cannot finish the repaired layout", repaired.solveResult.solved)
        assertEquals(1, countStarBattleSolutions(8, 2, repaired.regions))
    }
}
