package com.quietgrid.app.games.themeclear

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.engine.themeclear.ThemeClearDictionary
import com.quietgrid.engine.themeclear.ThemeClearPuzzleEntry

class FakeThemeClearPuzzles(
    var entries: List<ThemeClearPuzzleEntry>,
    var dictionary: suspend () -> ThemeClearDictionary?,
) : ThemeClearPuzzles {
    override suspend fun randomPuzzle(
        files: BundledFiles,
        locale: String,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String>,
        excludedThemes: Set<String>,
    ) = entries.firstOrNull { it.themeId !in excludedThemes }

    override suspend fun dictionary(files: BundledFiles, locale: String, themeId: String) = dictionary()
}
