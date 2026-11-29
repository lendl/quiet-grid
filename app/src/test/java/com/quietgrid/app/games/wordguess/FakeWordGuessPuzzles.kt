package com.quietgrid.app.games.wordguess

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.wordguess.WordGuessPuzzleEntry

class FakeWordGuessPuzzles(
    random: List<WordGuessPuzzleEntry?>,
    private val dictionary: Set<String>,
) : FakePuzzleSource<WordGuessPuzzleEntry>(random), WordGuessPuzzles {
    override suspend fun loadDictionary(files: BundledFiles, locale: String) = dictionary

    override suspend fun dailyPool(files: BundledFiles, locale: String, difficulty: Difficulty) = pool()

    override suspend fun randomPuzzle(files: BundledFiles, locale: String, difficulty: Difficulty, recentlyPlayedIds: Set<String>) =
        nextRandom()
}
