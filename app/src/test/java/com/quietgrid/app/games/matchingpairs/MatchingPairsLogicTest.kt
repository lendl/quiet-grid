package com.quietgrid.app.games.matchingpairs

import com.quietgrid.engine.matchingpairs.MatchingPairsFace
import com.quietgrid.engine.matchingpairs.MatchingPairsFlipOutcome
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MatchingPairsLogicTest {
    private val puzzle = MatchingPairsPuzzleEntry(
        id = "mp2-test",
        difficulty = "easy",
        rows = 2,
        cols = 2,
        faces = listOf(MatchingPairsFace(icon = "🐶"), MatchingPairsFace(icon = "🐠")),
        layout = listOf(0, 1, 1, 0),
    )

    private fun tapAll(vararg positions: Int): MatchingPairsSession =
        positions.fold(createMatchingPairsSession(puzzle)) { session, position -> applyMatchingPairsTap(session, position).session }

    @Test
    fun `a saved session keeps progress but turns open cards face down`() {
        val saved = matchingPairsSessionForSave(tapAll(0, 1))
        assertEquals(emptyList(), saved.play.open)
        assertEquals(listOf(true, true, false, false), saved.play.seen)
        assertEquals(1, saved.play.turns)
    }

    @Test
    fun `a session in progress can be restored`() {
        assertTrue(isRestorableMatchingPairsSession(tapAll(0, 3)))
    }

    @Test
    fun `a solved session is not restored`() {
        assertFalse(isRestorableMatchingPairsSession(tapAll(0, 3, 1, 2)))
    }

    @Test
    fun `closing a mismatch turns both cards face down`() {
        val tap = applyMatchingPairsTap(tapAll(0), 1)
        assertEquals(MatchingPairsFlipOutcome.MISMATCH, tap.flip.outcome)
        assertEquals(emptyList(), closeMatchingPairsMismatch(tap.session).play.open)
    }
}
