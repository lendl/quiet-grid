package com.quietgrid.cli.nonogram

import com.quietgrid.engine.nonogram.NonogramDifficultyMetrics
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.NonogramTechnique
import com.quietgrid.engine.nonogram.analyzeNonogramEntry
import com.quietgrid.engine.nonogram.classifyNonogramDifficulty
import com.quietgrid.engine.nonogram.isDegenerateNonogramPuzzle
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

private fun percentiles(values: List<Int>): String {
    if (values.isEmpty()) return "-"
    val sorted = values.sorted()
    fun at(p: Int) = sorted[(sorted.size - 1) * p / 100]
    return "p10=${at(10)} p50=${at(50)} p90=${at(90)} max=${sorted.last()}"
}

internal fun describeNonogramMetrics(label: String, rows: Int, cols: Int, metrics: List<NonogramDifficultyMetrics>, unsolved: Int): String {
    val lines = mutableListOf("$label n=${metrics.size + unsolved} unsolved=$unsolved")
    lines += "  hardest: ${metrics.groupingBy { it.hardestTechnique }.eachCount().toSortedMap()}"
    lines += "  grades now: ${metrics.groupingBy { classifyNonogramDifficulty(it)?.key ?: "none" }.eachCount()}" +
        " degenerate=${metrics.count { isDegenerateNonogramPuzzle(rows, cols, it) }}"
    for (technique in NonogramTechnique.entries.drop(2)) {
        val peaked = metrics.filter { it.hardestTechnique == technique }
        if (peaked.isEmpty()) continue
        lines += "  peak $technique: steps ${percentiles(peaked.map { it.stepsWith(technique) })}" +
            " warmup% ${percentiles(peaked.map { (it.warmupRatio * 100).toInt() })}"
    }
    return lines.joinToString("\n")
}

fun inspectNonogramBank(path: String) {
    val file = File(path)
    require(file.exists()) { "No such file: $path" }
    val json = Json { ignoreUnknownKeys = true }
    val entries = json.decodeFromString(ListSerializer(NonogramPuzzleEntry.serializer()), file.readText())
    for ((key, bucket) in entries.groupBy { "${it.difficulty} ${it.rows}x${it.cols}" }.toSortedMap()) {
        val metrics = bucket.mapNotNull(::analyzeNonogramEntry)
        println(describeNonogramMetrics(key, bucket[0].rows, bucket[0].cols, metrics, bucket.size - metrics.size))
    }
}
