package com.quietgrid.cli.animaldoku

import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.cli.writePuzzleEntries
import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.animaldoku.classifyAnimalDokuPuzzle
import com.quietgrid.engine.animaldoku.solveAnimalDoku
import com.quietgrid.engine.core.Difficulty

data class AnimalDokuTierMove(val id: String, val from: String, val to: String)

data class AnimalDokuRegradeReport(val kept: List<AnimalDokuPuzzleEntry>, val moved: List<AnimalDokuTierMove>, val untiered: List<String>)

fun regradeAnimalDokuBank(bank: List<AnimalDokuPuzzleEntry>): AnimalDokuRegradeReport {
    val kept = mutableListOf<AnimalDokuPuzzleEntry>()
    val moved = mutableListOf<AnimalDokuTierMove>()
    val untiered = mutableListOf<String>()
    bank.forEach { puzzle ->
        val tier = classifyAnimalDokuPuzzle(puzzle.size, puzzle.regions, solveAnimalDoku(puzzle.size, puzzle.regions))?.key
        if (tier == null) {
            untiered += puzzle.id
            return@forEach
        }
        if (tier != puzzle.difficulty) moved += AnimalDokuTierMove(puzzle.id, puzzle.difficulty, tier)
        kept += puzzle.copy(difficulty = tier, rating = null)
    }
    return AnimalDokuRegradeReport(kept, moved, untiered)
}

fun runAnimalDokuRegrade(path: String, write: Boolean) {
    val bank = readPuzzleEntries(path, AnimalDokuPuzzleEntry.serializer())
    val report = regradeAnimalDokuBank(bank)
    Difficulty.entries.forEach { difficulty ->
        val before = bank.count { it.difficulty == difficulty.key }
        val after = report.kept.count { it.difficulty == difficulty.key }
        println("${difficulty.key}: $before -> $after")
    }
    report.moved.groupingBy { "${it.from} -> ${it.to}" }.eachCount().forEach { (move, count) -> println("moved $move: $count") }
    println("dropped: ${report.untiered.size}")
    if (!write) return
    writePuzzleEntries(path, report.kept, AnimalDokuPuzzleEntry.serializer())
    println("Wrote ${report.kept.size} puzzles to $path")
}
