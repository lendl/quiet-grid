package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.countStarBattleSolutions
import com.quietgrid.engine.starbattle.isValidStarBattleRegionGrid
import com.quietgrid.engine.starbattle.STARBATTLE_MAX_REGIONS_IN_ONE_LINE
import com.quietgrid.engine.starbattle.starBattleRegionsInOneLine
import kotlin.random.Random
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class StarBattleK2GeneratorTest {
    @Test
    fun `grows a valid region grid from a seeded k=2 solution`() {
        val random = Random(1)
        val solution = requireNotNull(generateStarBattleSolution(8, 2, random = random))
        val regions = requireNotNull(growStarBattleRegions(8, solution, random))
        assertTrue(isValidStarBattleRegionGrid(8, 2, regions), "regions are not a valid grid")
    }

    @Test
    fun `repair turns a seeded 8x8 k=2 layout into a uniquely solvable one`() {
        val random = Random(1)
        val solution = requireNotNull(generateStarBattleSolution(8, 2, random = random))
        val initialRegions = requireNotNull(growStarBattleRegions(8, solution, random))
        val repaired = requireNotNull(repairStarBattleRegionsTowardUniqueSolution(8, 2, solution, initialRegions, random = random)) {
            "seed 1 did not repair"
        }
        assertTrue(repaired.solveResult.solved, "technique solver cannot finish the repaired layout")
        assertEquals(1, countStarBattleSolutions(8, 2, repaired.regions))
    }

    @Test
    fun `seeded regions do not keep each region's stars in one row`() {
        val random = Random(1)
        val solution = requireNotNull(generateStarBattleSolution(9, 2, random = random))
        val regions = requireNotNull(growStarBattleRegions(9, solution, random))
        assertTrue(starBattleRegionsInOneLine(regions, solution) <= STARBATTLE_MAX_REGIONS_IN_ONE_LINE)
    }
}
