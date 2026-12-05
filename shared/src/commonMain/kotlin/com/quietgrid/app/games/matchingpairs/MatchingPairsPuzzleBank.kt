package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.readText
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

interface MatchingPairsPuzzles {
    suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): MatchingPairsPuzzleEntry?
    suspend fun randomPuzzle(
        files: BundledFiles,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String> = emptySet(),
        pairs: Int? = null,
    ): MatchingPairsPuzzleEntry?
}

object MatchingPairsPuzzleBank : MatchingPairsPuzzles {
    private var cache: Map<String, List<MatchingPairsPuzzleEntry>>? = null

    private suspend fun load(files: BundledFiles): Map<String, List<MatchingPairsPuzzleEntry>> {
        cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val text = files.readText("matchingpairs_puzzles.json")
            val grouped = json.decodeFromString<List<MatchingPairsPuzzleEntry>>(text).groupBy { it.difficulty }
            cache = grouped
            grouped
        }
    }

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): MatchingPairsPuzzleEntry? =
        load(files)[difficulty.key].orEmpty().firstOrNull { it.id == id }

    suspend fun ratedPool(files: BundledFiles, difficulty: Difficulty): List<Pair<String, Int>> =
        load(files)[difficulty.key].orEmpty().mapNotNull { entry -> entry.rating?.let { entry.id to it } }

    override suspend fun randomPuzzle(
        files: BundledFiles,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String>,
        pairs: Int?,
    ): MatchingPairsPuzzleEntry? {
        val pool = load(files)[difficulty.key].orEmpty().filter { pairs == null || it.pairCount == pairs }
        if (pool.isEmpty()) return null
        val candidates = pool.filter { it.id !in recentlyPlayedIds }
        return candidates.ifEmpty { pool }.random()
    }
}
