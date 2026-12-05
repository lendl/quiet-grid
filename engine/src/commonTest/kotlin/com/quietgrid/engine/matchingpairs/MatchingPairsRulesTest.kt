package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import kotlin.test.Test
import kotlin.test.assertEquals

class MatchingPairsRulesTest {
    private val layout = listOf(0, 1, 0, 1)

    private fun MatchingPairsPlay.flip(vararg positions: Int): MatchingPairsFlip =
        positions.fold(MatchingPairsFlip(this, MatchingPairsFlipOutcome.IGNORED)) { last, position -> flipMatchingPairsCard(last.play, position) }

    @Test
    fun `the first card of a turn stays open`() {
        val flip = newMatchingPairsPlay(layout).flip(0)
        assertEquals(MatchingPairsFlipOutcome.FIRST, flip.outcome)
        assertEquals(listOf(0), flip.play.open)
        assertEquals(0, flip.play.turns)
    }

    @Test
    fun `two cards with the same face match`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 2)
        assertEquals(MatchingPairsFlipOutcome.MATCH, flip.outcome)
        assertEquals(listOf(true, false, true, false), flip.play.matched)
        assertEquals(emptyList(), flip.play.open)
        assertEquals(1, flip.play.turns)
    }

    @Test
    fun `a blind mismatch is not a mistake`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 1)
        assertEquals(MatchingPairsFlipOutcome.MISMATCH, flip.outcome)
        assertEquals(listOf(0, 1), flip.play.open)
        assertEquals(0, flip.play.mistakes)
    }

    @Test
    fun `a mismatch when the partner was already seen is a mistake`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 1, 2, 3)
        assertEquals(MatchingPairsFlipOutcome.MISTAKE, flip.outcome)
        assertEquals(1, flip.play.mistakes)
        assertEquals(2, flip.play.turns)
    }

    @Test
    fun `tapping while a mismatch shows closes it and opens the new card`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 1, 3)
        assertEquals(MatchingPairsFlipOutcome.FIRST, flip.outcome)
        assertEquals(listOf(3), flip.play.open)
    }

    @Test
    fun `tapping the open card again is ignored`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 0)
        assertEquals(MatchingPairsFlipOutcome.IGNORED, flip.outcome)
        assertEquals(listOf(0), flip.play.open)
    }

    @Test
    fun `a matched card cannot be flipped`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 2, 0)
        assertEquals(MatchingPairsFlipOutcome.IGNORED, flip.outcome)
    }

    @Test
    fun `matching the last pair solves the board`() {
        val flip = newMatchingPairsPlay(layout).flip(0, 2, 1, 3)
        assertEquals(MatchingPairsFlipOutcome.SOLVED, flip.outcome)
        assertEquals(2, flip.play.pairsFound)
    }

    private fun puzzleAt(difficulty: Difficulty) =
        MatchingPairsPuzzleEntry("x", difficulty.key, rows = 2, cols = 2, faces = emptyList(), layout = layout)

    @Test
    fun `score drops with time and mistakes`() {
        assertEquals(10_000 - 60 * 6 - 2 * MATCHINGPAIRS_MISTAKE_PENALTY, matchingPairsScore(puzzleAt(Difficulty.HARD), elapsedSeconds = 60, mistakes = 2))
    }

    @Test
    fun `score never goes below zero`() {
        assertEquals(0, matchingPairsScore(puzzleAt(Difficulty.EASY), elapsedSeconds = 5_000, mistakes = 0))
    }

    @Test
    fun `accuracy counts turns without a mistake`() {
        assertEquals(75, matchingPairsAccuracy(turns = 8, mistakes = 2))
    }
}
