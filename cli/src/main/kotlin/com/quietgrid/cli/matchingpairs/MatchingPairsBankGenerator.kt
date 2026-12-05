package com.quietgrid.cli.matchingpairs

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.matchingpairs.MATCHINGPAIRS_PAIR_COUNTS
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import com.quietgrid.engine.matchingpairs.generateMatchingPairsPuzzle
import com.quietgrid.engine.matchingpairs.matchingPairsPuzzleKey
import java.security.MessageDigest
import kotlin.random.Random

fun matchingPairsPuzzleId(entry: MatchingPairsPuzzleEntry): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(matchingPairsPuzzleKey(entry).toByteArray())
    return "mp${entry.faces.size}-" + digest.take(6).joinToString("") { "%02x".format(it) }
}

fun generateMatchingPairsBatch(difficulty: Difficulty, count: Int, pairs: Int?, random: Random): List<MatchingPairsPuzzleEntry> {
    val sizes = MATCHINGPAIRS_PAIR_COUNTS.getValue(difficulty)
    pairs?.let { require(it in sizes) { "Matching Pairs $difficulty boards have ${sizes.joinToString(" or ")} pairs, not $it" } }
    return List(count) { index ->
        val entry = generateMatchingPairsPuzzle(difficulty, pairs ?: sizes[index % sizes.size], random)
        entry.copy(id = matchingPairsPuzzleId(entry))
    }
}
