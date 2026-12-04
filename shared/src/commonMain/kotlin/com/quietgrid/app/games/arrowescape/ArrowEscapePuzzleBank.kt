package com.quietgrid.app.games.arrowescape

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.DecodeSequenceMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.okio.decodeBufferedSourceToSequence
import okio.Source
import okio.buffer
import okio.use
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val json = Json { ignoreUnknownKeys = true }

private const val HALLOWEEN_BANK_ASSET = "arrowescape_halloween_puzzles.json"

private fun tierBankAsset(difficulty: Difficulty): String = "arrowescape_puzzles_${difficulty.key}.json"

@Serializable
data class ArrowEscapeIndexEntry(val id: String, val difficulty: String, val rating: Int? = null)

@OptIn(ExperimentalSerializationApi::class)
fun decodeArrowEscapeIndex(source: Source, difficulty: Difficulty): List<ArrowEscapeIndexEntry> =
    source.buffer().use {
        json.decodeBufferedSourceToSequence(it, ArrowEscapeIndexEntry.serializer(), DecodeSequenceMode.ARRAY_WRAPPED)
            .filter { entry -> entry.difficulty == difficulty.key }
            .toList()
    }

@OptIn(ExperimentalSerializationApi::class)
fun decodeArrowEscapeEntry(source: Source, difficulty: Difficulty, id: String): ArrowEscapePuzzleEntry? =
    source.buffer().use {
        json.decodeBufferedSourceToSequence(it, ArrowEscapePuzzleEntry.serializer(), DecodeSequenceMode.ARRAY_WRAPPED)
            .firstOrNull { entry -> entry.id == id && entry.difficulty == difficulty.key }
    }

private const val RECENT_PUZZLE_LIMIT = 4

interface ArrowEscapePuzzles {
    suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String> = emptySet()): ArrowEscapePuzzleEntry?
    suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): ArrowEscapePuzzleEntry?
    suspend fun halloweenPuzzle(files: BundledFiles, difficulty: Difficulty, playedIds: Set<String>): ArrowEscapePuzzleEntry?
}

open class ArrowEscapeBankReader : ArrowEscapePuzzles {
    private val indexes = HashMap<String, List<ArrowEscapeIndexEntry>>()
    private val recent = ArrayDeque<Pair<String, ArrowEscapePuzzleEntry>>()
    private val cacheLock = Mutex()

    private suspend fun index(files: BundledFiles, asset: String, difficulty: Difficulty): List<ArrowEscapeIndexEntry> {
        val key = "$asset:${difficulty.key}"
        cacheLock.withLock { indexes[key] }?.let { return it }
        return withContext(Dispatchers.IO) {
            decodeArrowEscapeIndex(files.open(asset), difficulty).also { cacheLock.withLock { indexes[key] = it } }
        }
    }

    private suspend fun entry(files: BundledFiles, asset: String, difficulty: Difficulty, id: String): ArrowEscapePuzzleEntry? {
        val key = "$asset:${difficulty.key}:$id"
        cacheLock.withLock { recent.firstOrNull { it.first == key }?.second }?.let { return it }
        if (index(files, asset, difficulty).none { it.id == id }) return null
        val found = withContext(Dispatchers.IO) { decodeArrowEscapeEntry(files.open(asset), difficulty, id) } ?: return null
        cacheLock.withLock {
            recent.removeAll { it.first == key }
            recent.addFirst(key to found)
            while (recent.size > RECENT_PUZZLE_LIMIT) recent.removeLast()
        }
        return found
    }

    override suspend fun randomPuzzle(files: BundledFiles, difficulty: Difficulty, recentlyPlayedIds: Set<String>): ArrowEscapePuzzleEntry? {
        val asset = tierBankAsset(difficulty)
        val pool = index(files, asset, difficulty)
        if (pool.isEmpty()) return null
        val candidates = pool.filter { it.id !in recentlyPlayedIds }
        return entry(files, asset, difficulty, candidates.ifEmpty { pool }.random().id)
    }

    override suspend fun puzzleById(files: BundledFiles, difficulty: Difficulty, id: String): ArrowEscapePuzzleEntry? =
        entry(files, tierBankAsset(difficulty), difficulty, id)
            ?: entry(files, HALLOWEEN_BANK_ASSET, difficulty, id)

    suspend fun ratedPool(files: BundledFiles, difficulty: Difficulty): List<Pair<String, Int>> =
        index(files, tierBankAsset(difficulty), difficulty).mapNotNull { entry -> entry.rating?.let { entry.id to it } }

    override suspend fun halloweenPuzzle(files: BundledFiles, difficulty: Difficulty, playedIds: Set<String>): ArrowEscapePuzzleEntry? =
        index(files, HALLOWEEN_BANK_ASSET, difficulty).firstOrNull { it.id !in playedIds }
            ?.let { entry(files, HALLOWEEN_BANK_ASSET, difficulty, it.id) }
}

object ArrowEscapePuzzleBank : ArrowEscapeBankReader()
