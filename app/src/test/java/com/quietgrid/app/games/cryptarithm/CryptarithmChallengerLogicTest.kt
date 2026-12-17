package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.session.challengerTierAfterSolve
import kotlin.test.Test
import kotlin.test.assertEquals

class CryptarithmChallengerLogicTest {

    private fun CryptarithmChallengerSession.enter(letter: Char, digit: Int): CryptarithmChallengerSession =
        applyCryptarithmChallengerDigit(copy(puzzleSession = selectCryptarithmLetter(puzzleSession, letter)), digit).session

    @Test
    fun `three solves move up a tier and add thirty seconds`() {
        val session = createInitialCryptarithmChallengerSession(CRYPTARITHM_MEDIUM_ENTRY).copy(solvesInTier = 2)
        val (nextTier, nextSolves) = challengerTierAfterSolve(CRYPTARITHM_CHALLENGER_CONFIG, session.tier, session.solvesInTier)

        val advanced = advanceCryptarithmChallengerAfterSolve(session, nextTier, nextSolves, CRYPTARITHM_EASY_ENTRY)

        assertEquals(Difficulty.MEDIUM, advanced.tier)
        assertEquals(session.secondsRemaining + 30.0, advanced.secondsRemaining)
    }

    @Test
    fun `a false line costs a heart`() {
        val session = createInitialCryptarithmChallengerSession(CRYPTARITHM_MEDIUM_ENTRY).enter('D', 5)

        val after = session.enter('F', 7)

        assertEquals(CRYPTARITHM_CHALLENGER_CONFIG.startingLives - 1, after.livesRemaining)
    }
}
