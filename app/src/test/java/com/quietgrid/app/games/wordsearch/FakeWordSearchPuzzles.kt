package com.quietgrid.app.games.wordsearch

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.engine.wordsearch.WordSearchPuzzleEntry

class FakeWordSearchPuzzles(var entries: List<WordSearchPuzzleEntry>) : WordSearchPuzzles {
    override suspend fun dailyPool(files: BundledFiles, locale: String, difficulty: Difficulty) = entries

    override suspend fun randomPuzzle(
        files: BundledFiles,
        locale: String,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String>,
        excludedThemes: Set<String>,
    ) = entries.firstOrNull { it.themeId !in excludedThemes }

    override suspend fun halloweenPuzzle(files: BundledFiles, locale: String, difficulty: Difficulty, playedIds: Set<String>): WordSearchPuzzleEntry? =
        null
}
