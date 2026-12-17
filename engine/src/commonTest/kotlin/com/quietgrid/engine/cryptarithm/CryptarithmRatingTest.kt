package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CryptarithmRatingTest {
    private fun profile(tierRank: Int, realSteps: Int) = CryptarithmSolveProfile(
        tierRank = tierRank,
        realSteps = realSteps,
        trickSteps = 0,
        chainedTricks = 0,
        maxWhatIfDepth = 0,
        whatIfs = 0,
        maxSearchWidth = 0,
        freeChoices = 0,
        trickTypes = emptySet(),
    )

    @Test
    fun `a renamed reordered form keeps the raw score`() {
        assertEquals(cryptarithmRawScore(mediumExample), cryptarithmRawScore(cryptarithmForm(mediumExample, 5)))
    }

    @Test
    fun `a harder tier always scores higher`() {
        assertTrue(cryptarithmProfileScore("easy", profile(0, 40)) < cryptarithmProfileScore("medium", profile(1, 1)))
    }
}
