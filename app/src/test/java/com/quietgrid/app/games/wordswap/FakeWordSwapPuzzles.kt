package com.quietgrid.app.games.wordswap

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.engine.wordswap.WordSwapPuzzleEntry

class FakeWordSwapPuzzles(
    private val randomByLocale: Map<Pair<String, Difficulty>, WordSwapPuzzleEntry> = emptyMap(),
    private val byId: Map<Pair<Difficulty, String>, WordSwapPuzzleEntry> = emptyMap(),
) : WordSwapPuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = byId[difficulty to id]

    override suspend fun randomPuzzle(files: BundledFiles, locale: String, difficulty: Difficulty, recentlyPlayedIds: Set<String>) =
        randomByLocale[locale to difficulty]
}
