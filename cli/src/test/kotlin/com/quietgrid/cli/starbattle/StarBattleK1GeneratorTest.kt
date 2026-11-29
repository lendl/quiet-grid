package com.quietgrid.cli.starbattle

import com.quietgrid.engine.animaldoku.classifyAnimalDokuPuzzle
import com.quietgrid.engine.animaldoku.solveAnimalDoku
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.starbattle.countStarBattleSolutions
import com.quietgrid.engine.starbattle.isValidStarBattleRegionGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StarBattleK1GeneratorTest {
    @Test
    fun `seeded size 5 k=1 easy entry has one solution and grades as animal doku medium`() {
        val entry = requireNotNull(
            generateStarBattleK1PuzzleForTier(5, Difficulty.MEDIUM, targetStarBattleTier = "easy", idPrefix = "sb5", random = Random(1)),
        ) { "seed 1 made no k=1 entry" }
        assertEquals(1, entry.k)
        assertEquals("easy", entry.difficulty)
        assertTrue("regions are not a valid grid", isValidStarBattleRegionGrid(5, 1, entry.regions))
        assertEquals(1, countStarBattleSolutions(5, 1, entry.regions))
        assertEquals(Difficulty.MEDIUM, classifyAnimalDokuPuzzle(5, entry.regions, solveAnimalDoku(5, entry.regions)))
    }
}
