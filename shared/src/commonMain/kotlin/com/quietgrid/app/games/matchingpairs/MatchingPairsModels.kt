package com.quietgrid.app.games.matchingpairs

import com.quietgrid.engine.matchingpairs.MatchingPairsPlay
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import kotlinx.serialization.Serializable

@Serializable
data class MatchingPairsSession(
    val puzzle: MatchingPairsPuzzleEntry,
    val play: MatchingPairsPlay,
)
