package com.quietgrid.app.games.links

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.readText
import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.links.LinksPuzzleEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

interface LinksPuzzles {
    suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): LinksPuzzleEntry?
    suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String> = emptySet()): LinksPuzzleEntry?
}

object LinksPuzzleBank : LinksPuzzles {
    private var cache: Map<String, List<LinksPuzzleEntry>>? = null

    private suspend fun load(files: BundledFiles): Map<String, List<LinksPuzzleEntry>> {
        cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val text = files.readText("links_puzzles.json")
            val grouped = json.decodeFromString<List<LinksPuzzleEntry>>(text).groupBy { it.difficulty }
            cache = grouped
            grouped
        }
    }

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): LinksPuzzleEntry? =
        load(files)[difficulty.key].orEmpty().firstOrNull { it.id == id }

    suspend fun ratedPool(files: BundledFiles, difficulty: Difficulty): List<Pair<String, Int>> =
        load(files)[difficulty.key].orEmpty().mapNotNull { entry -> entry.rating?.let { entry.id to it } }

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>): LinksPuzzleEntry? {
        val pool = load(files)[difficulty.key] ?: return null
        if (pool.isEmpty()) return null
        val candidates = pool.filter { it.id !in recentlyPlayedIds }
        return candidates.ifEmpty { pool }.random()
    }
}
