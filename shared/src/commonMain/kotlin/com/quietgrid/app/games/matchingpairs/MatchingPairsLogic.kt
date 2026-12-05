package com.quietgrid.app.games.matchingpairs

import com.quietgrid.engine.matchingpairs.MatchingPairsFlip
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import com.quietgrid.engine.matchingpairs.closeMatchingPairsCards
import com.quietgrid.engine.matchingpairs.flipMatchingPairsCard
import com.quietgrid.engine.matchingpairs.matchingPairsAccuracy
import com.quietgrid.engine.matchingpairs.matchingPairsScore
import com.quietgrid.engine.matchingpairs.newMatchingPairsPlay

data class MatchingPairsTap(val session: MatchingPairsSession, val flip: MatchingPairsFlip)

fun createMatchingPairsSession(puzzle: MatchingPairsPuzzleEntry): MatchingPairsSession =
    MatchingPairsSession(puzzle, newMatchingPairsPlay(puzzle.layout))

fun applyMatchingPairsTap(session: MatchingPairsSession, position: Int): MatchingPairsTap {
    val flip = flipMatchingPairsCard(session.play, position)
    return MatchingPairsTap(session.copy(play = flip.play), flip)
}

fun closeMatchingPairsMismatch(session: MatchingPairsSession): MatchingPairsSession =
    session.copy(play = closeMatchingPairsCards(session.play))

fun matchingPairsSessionForSave(session: MatchingPairsSession): MatchingPairsSession =
    session.copy(play = session.play.copy(open = emptyList()))

fun isRestorableMatchingPairsSession(session: MatchingPairsSession): Boolean {
    val play = session.play
    val size = session.puzzle.layout.size
    return play.layout == session.puzzle.layout && play.matched.size == size && play.seen.size == size && !play.solved
}

fun matchingPairsSessionScore(session: MatchingPairsSession, elapsedSeconds: Int): Int =
    matchingPairsScore(session.puzzle, elapsedSeconds, session.play.mistakes)

fun matchingPairsSessionAccuracy(session: MatchingPairsSession): Int =
    matchingPairsAccuracy(session.play.turns, session.play.mistakes)
