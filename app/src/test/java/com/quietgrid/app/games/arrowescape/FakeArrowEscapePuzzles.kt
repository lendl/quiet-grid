package com.quietgrid.app.games.arrowescape

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry

class FakeArrowEscapePuzzles(
    random: List<ArrowEscapePuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, ArrowEscapePuzzleEntry> = emptyMap(),
) : FakePuzzleSource<ArrowEscapePuzzleEntry>(random, byId), ArrowEscapePuzzles {
    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun halloweenPuzzle(files: BundledFiles, difficulty: Difficulty, playedIds: Set<String>): ArrowEscapePuzzleEntry? = null
}
