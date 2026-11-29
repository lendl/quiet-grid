package com.quietgrid.app.games.blockescape

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry

class FakeBlockEscapePuzzles(
    random: List<BlockEscapePuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, BlockEscapePuzzleEntry> = emptyMap(),
) : FakePuzzleSource<BlockEscapePuzzleEntry>(random, byId), BlockEscapePuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
