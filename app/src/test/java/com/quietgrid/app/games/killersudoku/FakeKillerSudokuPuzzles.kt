package com.quietgrid.app.games.killersudoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.killersudoku.KillerSudokuPuzzleEntry

class FakeKillerSudokuPuzzles(
    random: List<KillerSudokuPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, KillerSudokuPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<KillerSudokuPuzzleEntry>(random, byId), KillerSudokuPuzzles {
    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
