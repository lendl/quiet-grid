package com.quietgrid.app.games.circuit

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakePuzzleSource
import com.quietgrid.engine.circuit.CircuitPuzzleEntry

class FakeCircuitPuzzles(
    random: List<CircuitPuzzleEntry?> = emptyList(),
    byId: Map<Pair<Difficulty, String>, CircuitPuzzleEntry> = emptyMap(),
) : FakePuzzleSource<CircuitPuzzleEntry>(random, byId), CircuitPuzzles {
    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>) = nextRandom()

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String) = lookup(difficulty, id)
}
