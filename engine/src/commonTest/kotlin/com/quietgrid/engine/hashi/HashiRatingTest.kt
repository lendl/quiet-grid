package com.quietgrid.engine.hashi

import com.quietgrid.engine.journey.JOURNEY_TIER_SPAN
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HashiRatingTest {
    private fun entry(difficulty: String, rows: Int, cols: Int, islands: List<HashiIsland>) =
        HashiPuzzleEntry(id = "x", rows = rows, cols = cols, difficulty = difficulty, islands = islands, solution = emptyList())

    private val chain = listOf(HashiIsland(0, 0, 2), HashiIsland(0, 2, 1), HashiIsland(2, 0, 1))

    private val square = listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 1), HashiIsland(2, 0, 2), HashiIsland(2, 2, 2))

    private val hard = listOf(
        HashiIsland(0, 1, 3), HashiIsland(0, 3, 4), HashiIsland(0, 7, 2), HashiIsland(0, 9, 2),
        HashiIsland(1, 8, 1), HashiIsland(2, 1, 2), HashiIsland(2, 3, 3), HashiIsland(2, 6, 2),
        HashiIsland(2, 9, 3), HashiIsland(3, 7, 1), HashiIsland(4, 4, 1), HashiIsland(4, 6, 4),
        HashiIsland(4, 8, 4), HashiIsland(5, 3, 2), HashiIsland(5, 5, 1), HashiIsland(6, 1, 4),
        HashiIsland(6, 4, 2), HashiIsland(6, 8, 2), HashiIsland(7, 2, 1), HashiIsland(7, 6, 5),
        HashiIsland(7, 9, 3), HashiIsland(9, 1, 2), HashiIsland(9, 6, 3), HashiIsland(9, 8, 1),
    )

    @Test
    fun `the raw score sits in the slot of the entry's own tier`() {
        assertEquals(2L, hashiRawScore(entry("hard", 10, 10, hard)) / JOURNEY_TIER_SPAN)
    }

    @Test
    fun `a contradiction chain ranks above isolation steps in the same tier`() {
        assertTrue(hashiRawScore(entry("medium", 10, 10, hard)) > hashiRawScore(entry("medium", 3, 3, square)))
    }

    @Test
    fun `an isolation step ranks above counting alone in the same tier`() {
        assertTrue(hashiRawScore(entry("easy", 3, 3, square)) > hashiRawScore(entry("easy", 3, 3, chain)))
    }
}
