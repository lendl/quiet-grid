package com.quietgrid.cli.journey

import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.animaldoku.animalDokuRawScore
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.journey.JOURNEY_TIER_SPAN
import org.junit.Assert.assertEquals
import org.junit.Test

class JourneyRawScoreTest {
    private fun unsolvedAnimalDoku(difficulty: Difficulty) = AnimalDokuPuzzleEntry(
        id = "broken-${difficulty.key}",
        size = 5,
        difficulty = difficulty.key,
        regions = List(5) { List(5) { 0 } },
        solution = listOf(0, 2, 4, 1, 3),
    )

    @Test
    fun `an unsolved animal doku rates inside the slot of its stored tier`() {
        Difficulty.entries.forEach { tier ->
            assertEquals(tier.name, tier.ordinal.toLong(), animalDokuRawScore(unsolvedAnimalDoku(tier)) / JOURNEY_TIER_SPAN)
        }
    }
}
