package com.quietgrid.app.games.sudoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.sudoku.SudokuPuzzleEntry

class FakeSudokuPuzzles(
    random: List<SudokuPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, SudokuPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<SudokuPuzzleEntry>(random, byId), SudokuPuzzles {
    override suspend fun dailyPool(files: BundledFiles, difficulty: Difficulty) = pool()

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()
}
