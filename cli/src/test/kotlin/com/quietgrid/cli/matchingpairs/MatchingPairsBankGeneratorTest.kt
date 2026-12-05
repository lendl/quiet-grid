package com.quietgrid.cli.matchingpairs

import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MatchingPairsBankGeneratorTest {
    @Test
    fun `seeded batch gives the requested count at the requested size with unique ids`() {
        val batch = generateMatchingPairsBatch(Difficulty.HARD, count = 5, pairs = 15, random = Random(31))

        assertEquals(5, batch.size)
        assertTrue(batch.all { it.pairCount == 15 })
        assertEquals(5, batch.map { it.id }.toSet().size)
        batch.forEach { entry -> assertEquals(matchingPairsPuzzleId(entry.copy(id = "")), entry.id) }
    }

    @Test
    fun `a size outside the tier is refused`() {
        assertFailsWith<IllegalArgumentException> { generateMatchingPairsBatch(Difficulty.EASY, count = 1, pairs = 18, random = Random(32)) }
    }
}
