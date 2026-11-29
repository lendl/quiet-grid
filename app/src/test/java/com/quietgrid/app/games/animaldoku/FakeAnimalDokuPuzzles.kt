package com.quietgrid.app.games.animaldoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry

class FakeAnimalDokuPuzzles(
    random: List<AnimalDokuPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, AnimalDokuPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<AnimalDokuPuzzleEntry>(random, byId), AnimalDokuPuzzles {
    override suspend fun dailyPool(files: BundledFiles, difficulty: Difficulty) = pool()

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
