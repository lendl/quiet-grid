package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.session.ChallengerConfig
import com.quietgrid.app.session.ChallengerSession
import com.quietgrid.engine.matchingpairs.MATCHINGPAIRS_PAIR_COUNTS

const val MATCHINGPAIRS_CHALLENGER_STARTING_SECONDS = 120.0
const val MATCHINGPAIRS_CHALLENGER_BONUS_SECONDS = 45.0
const val MATCHINGPAIRS_CHALLENGER_SOLVES_PER_TIER = 3

val MATCHINGPAIRS_CHALLENGER_CONFIG = ChallengerConfig(
    startingSeconds = MATCHINGPAIRS_CHALLENGER_STARTING_SECONDS,
    bonusSeconds = MATCHINGPAIRS_CHALLENGER_BONUS_SECONDS,
    solvesPerTier = MATCHINGPAIRS_CHALLENGER_SOLVES_PER_TIER,
)

typealias MatchingPairsChallengerSession = ChallengerSession<MatchingPairsSession>

fun matchingPairsChallengerPairs(tier: Difficulty): Int =
    MATCHINGPAIRS_PAIR_COUNTS.entries.first { (difficulty, _) -> difficulty.key == tier.key }.value.min()
