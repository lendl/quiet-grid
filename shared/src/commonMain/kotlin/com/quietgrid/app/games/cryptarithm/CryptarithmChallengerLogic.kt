package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.session.advanceAfterSolve
import com.quietgrid.app.session.startChallengerSession
import com.quietgrid.engine.cryptarithm.CryptarithmLineStatus
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry

data class CryptarithmChallengerMove(val session: CryptarithmChallengerSession, val move: CryptarithmMove)

fun createInitialCryptarithmChallengerSession(firstPuzzle: CryptarithmPuzzleEntry): CryptarithmChallengerSession =
    startChallengerSession(CRYPTARITHM_CHALLENGER_CONFIG, createCryptarithmSession(firstPuzzle), firstPuzzle.id)

fun cryptarithmChallengerPuzzleScore(session: CryptarithmChallengerSession): Int =
    cryptarithmScore(session.tier, 0, session.puzzleSession.mistakes, session.secondsOnCurrentPuzzle.toInt())

fun advanceCryptarithmChallengerAfterSolve(
    session: CryptarithmChallengerSession,
    nextTier: Difficulty,
    nextSolvesInTier: Int,
    nextPuzzle: CryptarithmPuzzleEntry,
): CryptarithmChallengerSession = session.advanceAfterSolve(
    config = CRYPTARITHM_CHALLENGER_CONFIG,
    gainedScore = cryptarithmChallengerPuzzleScore(session),
    nextTier = nextTier,
    nextSolvesInTier = nextSolvesInTier,
    nextPuzzleSession = createCryptarithmSession(nextPuzzle),
    nextPuzzleId = nextPuzzle.id,
)

fun loseCryptarithmChallengerHeart(session: CryptarithmChallengerSession): CryptarithmChallengerSession =
    session.copy(livesRemaining = (session.livesRemaining - 1).coerceAtLeast(0))

fun applyCryptarithmChallengerDigit(session: CryptarithmChallengerSession, digit: Int): CryptarithmChallengerMove {
    val move = placeCryptarithmDigit(session.puzzleSession, digit, checkLines = true)
    val placed = session.copy(puzzleSession = move.session)
    val falseLines = move.checkedLines.count { it.second == CryptarithmLineStatus.FALSE }
    val charged = (1..falseLines).fold(placed) { current, _ -> loseCryptarithmChallengerHeart(current) }
    return CryptarithmChallengerMove(charged, move)
}
