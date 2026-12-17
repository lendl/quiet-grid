package com.quietgrid.cli.cryptarithm

import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.cli.writePuzzleEntries
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.countCryptarithmSolutions
import com.quietgrid.engine.cryptarithm.cryptarithmRawScore
import com.quietgrid.engine.cryptarithm.toPuzzle
import java.io.File

private const val TWO_BY_TWO_ROWS = 5
private const val THREE_BY_THREE_ROWS = 7

fun cryptarithmChallengerFit(entry: CryptarithmPuzzleEntry): Boolean {
    if (entry.layout != CRYPTARITHM_LAYOUT_GRID) return true
    return when (entry.difficulty) {
        Difficulty.MEDIUM.key -> entry.grid.size == TWO_BY_TWO_ROWS
        Difficulty.HARD.key -> entry.grid.size == THREE_BY_THREE_ROWS
        else -> false
    }
}

fun cryptarithmWithFlags(entries: List<CryptarithmPuzzleEntry>): List<CryptarithmPuzzleEntry> {
    val scores = entries.associate { it.id to cryptarithmRawScore(it) }
    val medians = entries.groupBy { it.difficulty }.mapValues { (_, tier) ->
        tier.map { scores.getValue(it.id) }.sorted().let { it[(it.size - 1) / 2] }
    }
    return entries.map { entry ->
        entry.copy(
            manyAnswers = countCryptarithmSolutions(entry.toPuzzle(), cap = 2) > 1,
            challenger = cryptarithmChallengerFit(entry) && scores.getValue(entry.id) <= medians.getValue(entry.difficulty),
        )
    }
}

fun refreshCryptarithmFlags(path: String) {
    if (!File(path).exists()) return
    val serializer = CryptarithmPuzzleEntry.serializer()
    val bank = readPuzzleEntries(path, serializer)
    val flagged = cryptarithmWithFlags(bank)
    if (flagged != bank) writePuzzleEntries(path, flagged, serializer)
}
