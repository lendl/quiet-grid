package com.quietgrid.cli.cryptarithm

import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.cli.writePuzzleEntries
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.gradeCryptarithm

fun cryptarithmRegradeReason(entry: CryptarithmPuzzleEntry): String? {
    val difficulty = Difficulty.entries.firstOrNull { it.key == entry.difficulty } ?: return "unknown tier"
    val grading = gradeCryptarithm(entry)
    if (grading.grade == entry.difficulty && grading.shapeOk) return null
    return gradingReason(grading, difficulty)
}

fun runCryptarithmRegrade(path: String, write: Boolean) {
    val serializer = CryptarithmPuzzleEntry.serializer()
    val bank = readPuzzleEntries(path, serializer)
    val rejected = bank.mapNotNull { entry -> cryptarithmRegradeReason(entry)?.let { entry to it } }
    Difficulty.entries.forEach { difficulty ->
        val before = bank.count { it.difficulty == difficulty.key }
        val after = before - rejected.count { it.first.difficulty == difficulty.key }
        println("${difficulty.key}: $before -> $after")
    }
    rejected.forEach { (entry, reason) -> println("  ${entry.id}: ${entry.difficulty} -> $reason") }
    if (!write) return
    val removed = rejected.mapTo(HashSet()) { it.first.id }
    writePuzzleEntries(path, bank.filter { it.id !in removed }, serializer)
    refreshCryptarithmFlags(path)
    println("Wrote ${bank.size - removed.size} puzzles to $path")
}
