package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry

class FakeCryptarithmPuzzles(
    random: List<CryptarithmPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, CryptarithmPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<CryptarithmPuzzleEntry>(random, byId), CryptarithmPuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(
        files: BundledFiles,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String>,
        challengerOnly: Boolean,
    ) = nextRandom()
}
