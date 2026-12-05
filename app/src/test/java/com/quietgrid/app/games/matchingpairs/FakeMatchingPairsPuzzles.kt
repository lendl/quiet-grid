package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.matchingpairs.MatchingPairsFace
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry

class FakeMatchingPairsPuzzles(
    random: List<MatchingPairsPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, MatchingPairsPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<MatchingPairsPuzzleEntry>(random, byId), MatchingPairsPuzzles {
    val requests = mutableListOf<Pair<Difficulty, Int?>>()

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>, pairs: Int?): MatchingPairsPuzzleEntry? {
        requests += difficulty to pairs
        return nextRandom()
    }
}

fun twoPairBoard(id: String, difficulty: String = "easy") = MatchingPairsPuzzleEntry(
    id = id,
    difficulty = difficulty,
    rows = 2,
    cols = 2,
    faces = listOf(MatchingPairsFace(icon = "🐶"), MatchingPairsFace(icon = "🐠")),
    layout = listOf(0, 1, 1, 0),
)
