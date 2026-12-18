package com.quietgrid.engine.cryptarithm

import kotlin.random.Random

private fun CryptarithmPuzzleEntry.lettersInOrder(): List<Char> {
    val text = if (isGrid) grid.flatten().joinToString("") else lines.joinToString("")
    return text.filter { it in 'A'..'Z' }.toList().distinct()
}

private fun String.renamedBy(renaming: Map<Char, Char>): String = map { renaming[it] ?: it }.joinToString("")

private fun Map<String, Int>.renamedBy(renaming: Map<Char, Char>): Map<String, Int> =
    entries.associate { it.key.renamedBy(renaming) to it.value }

private fun swappedAddends(entry: CryptarithmPuzzleEntry): CryptarithmPuzzleEntry {
    val (sum, result) = entry.lines.single().split("=").map { it.trim() }
    val addends = sum.split("+").map { it.trim() }
    return entry.copy(lines = listOf(addends.reversed().joinToString(" + ") + " = " + result))
}

fun cryptarithmForm(entry: CryptarithmPuzzleEntry, formId: Int): CryptarithmPuzzleEntry {
    if (formId == 0) return entry
    if (entry.isWordSum) return if (formId % 2 == 1) swappedAddends(entry) else entry
    val shuffled = CRYPTARITHM_LETTERS.toList().shuffled(Random(formId))
    val renaming = entry.lettersInOrder().withIndex().associate { (index, letter) -> letter to shuffled[index] }
    val renamedEntry = entry.copy(
        givens = entry.givens.renamedBy(renaming),
        solution = entry.solution.renamedBy(renaming),
    )
    return if (entry.isGrid) {
        val renamedGrid = entry.grid.map { row -> row.map { it.renamedBy(renaming) } }
        renamedEntry.copy(grid = if (formId % 2 == 1) transposeCryptarithmGrid(renamedGrid) else renamedGrid)
    } else {
        val renamedLines = entry.lines.map { it.renamedBy(renaming) }
        val shift = formId % renamedLines.size.coerceAtLeast(1)
        renamedEntry.copy(lines = renamedLines.drop(shift) + renamedLines.take(shift))
    }
}
