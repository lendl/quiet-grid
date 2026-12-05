package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.session.tick
import kotlin.test.Test
import kotlin.test.assertEquals

class MatchingPairsChallengerLogicTest {
    @Test
    fun `challenger boards use the smaller size of each tier`() {
        assertEquals(listOf(8, 10, 12, 15), Difficulty.entries.map(::matchingPairsChallengerPairs))
    }

    @Test
    fun `a solve adds score, bonus time and the next board`() {
        val start = createInitialMatchingPairsChallengerSession(twoPairBoard("a"))
        val ticked = (1..10).fold(start) { session, _ -> session.tick() }
        val solvedBoard = listOf(0, 3, 1, 2).fold(ticked.puzzleSession) { session, position -> applyMatchingPairsTap(session, position).session }

        val next = advanceMatchingPairsChallengerAfterSolve(ticked.copy(puzzleSession = solvedBoard), Difficulty.EASY, 1, twoPairBoard("b"))

        assertEquals(1, next.puzzlesSolved)
        assertEquals(10_000 - 10 * 10, next.score)
        assertEquals(MATCHINGPAIRS_CHALLENGER_STARTING_SECONDS - 10 + MATCHINGPAIRS_CHALLENGER_BONUS_SECONDS, next.secondsRemaining)
        assertEquals(setOf("a", "b"), next.servedPuzzleIds)
        assertEquals("b", next.puzzleSession.puzzle.id)
    }
}
