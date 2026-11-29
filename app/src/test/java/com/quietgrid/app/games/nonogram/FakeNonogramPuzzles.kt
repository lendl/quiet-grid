package com.quietgrid.app.games.nonogram

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry

class FakeNonogramPuzzles(
    random: List<NonogramPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, NonogramPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<NonogramPuzzleEntry>(random, byId), NonogramPuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
