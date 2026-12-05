package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.session.advanceAfterSolve
import com.quietgrid.app.session.creditSolve
import com.quietgrid.app.session.startChallengerSession
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry

fun createInitialMatchingPairsChallengerSession(firstPuzzle: MatchingPairsPuzzleEntry): MatchingPairsChallengerSession =
    startChallengerSession(MATCHINGPAIRS_CHALLENGER_CONFIG, createMatchingPairsSession(firstPuzzle), firstPuzzle.id)

fun matchingPairsChallengerPuzzleScore(session: MatchingPairsChallengerSession): Int =
    matchingPairsSessionScore(session.puzzleSession, session.secondsOnCurrentPuzzle.toInt())

fun creditMatchingPairsChallengerSolve(session: MatchingPairsChallengerSession): MatchingPairsChallengerSession =
    session.creditSolve(matchingPairsChallengerPuzzleScore(session))

fun advanceMatchingPairsChallengerAfterSolve(
    session: MatchingPairsChallengerSession,
    nextTier: Difficulty,
    nextSolvesInTier: Int,
    nextPuzzle: MatchingPairsPuzzleEntry,
): MatchingPairsChallengerSession = session.advanceAfterSolve(
    config = MATCHINGPAIRS_CHALLENGER_CONFIG,
    gainedScore = matchingPairsChallengerPuzzleScore(session),
    nextTier = nextTier,
    nextSolvesInTier = nextSolvesInTier,
    nextPuzzleSession = createMatchingPairsSession(nextPuzzle),
    nextPuzzleId = nextPuzzle.id,
)

fun applyMatchingPairsChallengerTap(session: MatchingPairsChallengerSession, position: Int): Pair<MatchingPairsChallengerSession, MatchingPairsTap> {
    val tap = applyMatchingPairsTap(session.puzzleSession, position)
    return session.copy(puzzleSession = tap.session) to tap
}

fun closeMatchingPairsChallengerMismatch(session: MatchingPairsChallengerSession): MatchingPairsChallengerSession =
    session.copy(puzzleSession = closeMatchingPairsMismatch(session.puzzleSession))
