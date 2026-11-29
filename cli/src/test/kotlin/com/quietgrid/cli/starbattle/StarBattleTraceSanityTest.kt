package com.quietgrid.cli.starbattle

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.starbattle.StarBattleTechnique
import com.quietgrid.engine.starbattle.analyzeStarBattleSolveResult
import com.quietgrid.engine.starbattle.classifyStarBattleK2Grade
import com.quietgrid.engine.starbattle.solveStarBattle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StarBattleTraceSanityTest {
    @Test
    fun `seeded easy tier entry from animal doku medium solves without chain steps`() {
        val entry = requireNotNull(generateStarBattleK1PuzzleForTier(5, Difficulty.MEDIUM, "easy", "sbtrace", Random(1)))
        val result = solveStarBattle(entry.size, 1, entry.regions)
        assertTrue("technique solver cannot finish the entry", result.solved)
        val chains = result.steps.count { it.technique == StarBattleTechnique.CHAIN }
        assertEquals("chain steps in an easy solve", 0, chains)
    }

    @Test
    fun `seeded expert k=2 solve trace has a deep or repeated chain`() {
        val random = Random(2)
        val solution = requireNotNull(generateStarBattleSolution(8, 2, random = random))
        val initialRegions = requireNotNull(growStarBattleRegions(8, solution, random))
        val repaired = requireNotNull(repairStarBattleRegionsTowardUniqueSolution(8, 2, solution, initialRegions, random = random))
        assertEquals("expert", classifyStarBattleK2Grade(repaired.solveResult))
        val profile = analyzeStarBattleSolveResult(repaired.solveResult)
        assertTrue(
            "max chain depth ${profile.maxChainDepth} and ${profile.chainRepeats} chains are too shallow for expert",
            profile.maxChainDepth >= 5 || profile.chainRepeats >= 5,
        )
    }
}
