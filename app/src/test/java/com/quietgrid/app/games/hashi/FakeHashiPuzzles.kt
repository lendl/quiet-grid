package com.quietgrid.app.games.hashi

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.hashi.HashiPuzzleEntry

class FakeHashiPuzzles(
    random: List<HashiPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, HashiPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<HashiPuzzleEntry>(random, byId), HashiPuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
