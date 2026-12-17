package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.readText
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

interface CryptarithmPuzzles {
    suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): CryptarithmPuzzleEntry?

    suspend fun randomPuzzle(
        files: BundledFiles,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String> = emptySet(),
        challengerOnly: Boolean = false,
    ): CryptarithmPuzzleEntry?
}

object CryptarithmPuzzleBank : CryptarithmPuzzles {
    private var cache: Map<String, List<CryptarithmPuzzleEntry>>? = null

    private suspend fun load(files: BundledFiles): Map<String, List<CryptarithmPuzzleEntry>> {
        cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val text = files.readText("cryptarithm_puzzles.json")
            val grouped = json.decodeFromString<List<CryptarithmPuzzleEntry>>(text).groupBy { it.difficulty }
            cache = grouped
            grouped
        }
    }

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): CryptarithmPuzzleEntry? =
        load(files)[difficulty.key].orEmpty().firstOrNull { it.id == id }

    suspend fun ratedPool(files: BundledFiles, difficulty: Difficulty): List<Pair<String, Int>> =
        load(files)[difficulty.key].orEmpty().mapNotNull { entry -> entry.rating?.let { entry.id to it } }

    override suspend fun randomPuzzle(
        files: BundledFiles,
        difficulty: Difficulty,
        recentlyPlayedIds: Set<String>,
        challengerOnly: Boolean,
    ): CryptarithmPuzzleEntry? {
        val pool = load(files)[difficulty.key].orEmpty().filter { !challengerOnly || it.challenger }
        if (pool.isEmpty()) return null
        val candidates = pool.filter { it.id !in recentlyPlayedIds }
        return candidates.ifEmpty { pool }.random()
    }
}
