package com.quietgrid.engine.wordsearch

import kotlin.random.Random

private fun normalizeWordToken(value: String): String = value.trim().uppercase().replace(Regex("[^A-Z]"), "")

fun buildHiddenWordPool(themeWords: List<String>): List<String> {
    val seen = mutableSetOf<String>()
    val pool = mutableListOf<String>()
    for (word in themeWords) {
        val normalized = normalizeWordToken(word)
        if (normalized.length >= 3 && seen.add(normalized)) pool.add(normalized)
    }
    return pool
}

fun pickHiddenWord(pool: List<String>, rows: Int, cols: Int, random: Random = Random.Default): String? {
    val maxLength = rows * cols
    val candidates = pool.filter { it.length <= maxLength }
    if (candidates.isEmpty()) return null
    return candidates.random(random)
}

data class ReservedHiddenWord(val word: String, val positions: List<WSCellRef>)

fun reserveHiddenWordCells(word: String, rows: Int, cols: Int, random: Random = Random.Default): ReservedHiddenWord {
    val allCells = mutableListOf<WSCellRef>()
    for (row in 0 until rows) for (col in 0 until cols) allCells.add(WSCellRef(row, col))
    allCells.shuffle(random)
    val positions = allCells.take(word.length).sortedWith(compareBy({ it.row }, { it.col }))
    return ReservedHiddenWord(word, positions)
}

fun fillGhostFreeHiddenWord(grid: List<MutableList<String>>, placements: List<WordPlacement>, positions: List<WSCellRef>, candidates: List<String>): String? {
    val placedWords = placements.map { it.word to it.positions }
    return candidates.firstOrNull { candidate ->
        positions.forEachIndexed { index, cell -> grid[cell.row][cell.col] = candidate[index].toString() }
        !hasDuplicateOccurrence(grid, placedWords + listOf(candidate to positions))
    }
}
