package com.quietgrid.app.core.daily

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.whodidit.WhoDidItPuzzleBank
import com.quietgrid.app.games.wordguess.currentWordGuessLocale
import com.quietgrid.app.games.wordsearch.WordSearchPuzzleBank
import com.quietgrid.app.games.wordsearch.currentWordSearchLocale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.DecodeSequenceMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.okio.decodeBufferedSourceToSequence
import okio.Source
import okio.buffer
import okio.use

private val tagJson = Json { ignoreUnknownKeys = true }

@Serializable
private data class PoolTag(val difficulty: String, val locale: String? = null)

private fun poolKey(locale: String?, difficulty: String): String = "${locale.orEmpty()}:$difficulty"

@OptIn(ExperimentalSerializationApi::class)
fun countPoolTags(source: Source): Map<String, Int> =
    source.buffer().use {
        tagJson.decodeBufferedSourceToSequence(it, PoolTag.serializer(), DecodeSequenceMode.ARRAY_WRAPPED)
            .groupingBy { tag -> poolKey(tag.locale, tag.difficulty) }
            .eachCount()
    }

fun poolTagCount(counts: Map<String, Int>, difficulty: Difficulty, locale: String? = null): Int =
    counts[poolKey(locale, difficulty.key)] ?: 0

object DailyPools {
    private val counts = HashMap<String, Map<String, Int>>()
    private val countsLock = Mutex()

    private suspend fun bankCount(files: BundledFiles, asset: String, difficulty: Difficulty, locale: String? = null): Int {
        val perTier = countsLock.withLock { counts[asset] } ?: withContext(Dispatchers.IO) {
            countPoolTags(files.open(asset)).also { countsLock.withLock { counts[asset] = it } }
        }
        return poolTagCount(perTier, difficulty, locale)
    }

    private suspend fun poolSize(files: BundledFiles, gameId: GameId, difficulty: Difficulty, puzzleLanguage: String): Int = when (gameId) {
        GameId.SUDOKU -> bankCount(files, "sudoku_puzzles.json", difficulty)
        GameId.MINISUDOKU -> bankCount(files, "minisudoku_puzzles.json", difficulty)
        GameId.TAKUZU -> bankCount(files, "takuzu_puzzles.json", difficulty)
        GameId.ANIMALDOKU -> bankCount(files, "animaldoku_puzzles.json", difficulty)
        GameId.WHODIDIT -> WhoDidItPuzzleBank.dailyPool(files, difficulty).size
        GameId.WORDGUESS -> bankCount(files, "wordguess_puzzles.json", difficulty, currentWordGuessLocale(puzzleLanguage))
        GameId.WORDSEARCH -> WordSearchPuzzleBank.dailyPoolSize(files, currentWordSearchLocale(puzzleLanguage), difficulty)
        else -> 0
    }

    suspend fun poolSizes(files: BundledFiles, gameId: GameId, puzzleLanguage: String): Map<Difficulty, Int> =
        Difficulty.entries.associateWith { poolSize(files, gameId, it, puzzleLanguage) }
}
