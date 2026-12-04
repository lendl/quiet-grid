package com.quietgrid.cli.nonogram

import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.analyzeNonogramEntry
import com.quietgrid.engine.nonogram.classifyNonogramDifficulty
import com.quietgrid.engine.nonogram.isDegenerateNonogramPuzzle
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

private const val MIN_FILL_RATIO = 0.35
private const val MAX_FILL_RATIO = 0.75

internal sealed interface NonogramVerdict {
    data object Ok : NonogramVerdict
    data object Unsolvable : NonogramVerdict
    data class DegenerateFill(val fillRatio: Double) : NonogramVerdict
    data class Mislabeled(val recomputed: String) : NonogramVerdict
    data object NoLogicRequired : NonogramVerdict
}

internal fun nonogramVerdict(entry: NonogramPuzzleEntry): NonogramVerdict {
    val fillRatio = entry.solution.sumOf { row -> row.count { it } }.toDouble() / (entry.rows * entry.cols)
    if (fillRatio < MIN_FILL_RATIO || fillRatio > MAX_FILL_RATIO) return NonogramVerdict.DegenerateFill(fillRatio)
    val metrics = analyzeNonogramEntry(entry) ?: return NonogramVerdict.Unsolvable
    if (isDegenerateNonogramPuzzle(entry.rows, entry.cols, metrics)) return NonogramVerdict.NoLogicRequired
    val recomputed = classifyNonogramDifficulty(metrics)?.key ?: "none"
    if (recomputed != entry.difficulty) return NonogramVerdict.Mislabeled(recomputed)
    return NonogramVerdict.Ok
}

private fun readEntries(file: File): List<NonogramPuzzleEntry> =
    Json { ignoreUnknownKeys = true }.decodeFromString(ListSerializer(NonogramPuzzleEntry.serializer()), file.readText())

fun purgeDegenerateNonogramEntries(path: String): Map<String, Int> {
    val file = File(path)
    require(file.exists()) { "No such file: $path" }
    val entries = readEntries(file)
    val (bad, good) = entries.partition { nonogramVerdict(it) != NonogramVerdict.Ok }
    file.writeText(Json.encodeToString(ListSerializer(NonogramPuzzleEntry.serializer()), good))
    return bad.groupingBy { it.difficulty }.eachCount()
}

fun validateNonogramBank(path: String) {
    val file = File(path)
    require(file.exists()) { "No such file: $path" }
    val entries = readEntries(file)
    val verdicts = entries.associateWith(::nonogramVerdict)
    val issues = verdicts.filterValues { it != NonogramVerdict.Ok }

    println("Validated ${entries.size} nonogram puzzles from $path")
    println("  unsolvable: ${issues.values.count { it is NonogramVerdict.Unsolvable }}")
    println("  mislabeled (stored != recomputed): ${issues.values.count { it is NonogramVerdict.Mislabeled }}")
    println("  degenerate fillRatio (outside [$MIN_FILL_RATIO,$MAX_FILL_RATIO]): ${issues.values.count { it is NonogramVerdict.DegenerateFill }}")
    println("  no logic required (empty line, freebie peak, blob shape): ${issues.values.count { it is NonogramVerdict.NoLogicRequired }}")
    issues.entries.take(40).forEach { (entry, verdict) -> println("  ${entry.id} (${entry.difficulty}): $verdict") }
}
