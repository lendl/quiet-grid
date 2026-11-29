package com.quietgrid.app.games.links

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.links.LinksPuzzleEntry

class FakeLinksPuzzles(
    random: List<LinksPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, LinksPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<LinksPuzzleEntry>(random, byId), LinksPuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
