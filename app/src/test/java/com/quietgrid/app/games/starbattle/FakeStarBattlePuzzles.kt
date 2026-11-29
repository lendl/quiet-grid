package com.quietgrid.app.games.starbattle

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry

class FakeStarBattlePuzzles(
    random: List<StarBattlePuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, StarBattlePuzzleEntry> = emptyMap(),
) : FakePuzzleSource<StarBattlePuzzleEntry>(random, byId), StarBattlePuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
