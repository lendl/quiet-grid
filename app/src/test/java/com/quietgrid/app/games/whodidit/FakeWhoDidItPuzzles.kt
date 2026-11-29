package com.quietgrid.app.games.whodidit

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry

class FakeWhoDidItPuzzles(
    random: List<WhoDidItPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, WhoDidItPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<WhoDidItPuzzleEntry>(random, byId), WhoDidItPuzzles {
    override suspend fun dailyPool(files: BundledFiles, difficulty: Difficulty) = pool()

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
