package com.quietgrid.app.games.takuzu

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.takuzu.TakuzuPuzzleEntry

class FakeTakuzuPuzzles(
    random: List<TakuzuPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, TakuzuPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<TakuzuPuzzleEntry>(random, byId), TakuzuPuzzles {
    override suspend fun dailyPool(files: BundledFiles, difficulty: Difficulty) = pool()

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
