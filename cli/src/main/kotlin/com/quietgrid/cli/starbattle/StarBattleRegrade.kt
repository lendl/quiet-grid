package com.quietgrid.cli.starbattle

import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.cli.writePuzzleEntries
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.starbattle.STARBATTLE_STAR_COUNTS
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.classifyStarBattlePuzzle
import com.quietgrid.engine.starbattle.solveStarBattle

data class StarBattleTierMove(val id: String, val from: String, val to: String)

data class StarBattleRegradeReport(val kept: List<StarBattlePuzzleEntry>, val moved: List<StarBattleTierMove>, val untiered: List<String>)

fun regradeStarBattleBank(bank: List<StarBattlePuzzleEntry>): StarBattleRegradeReport {
    val kept = mutableListOf<StarBattlePuzzleEntry>()
    val moved = mutableListOf<StarBattleTierMove>()
    val untiered = mutableListOf<String>()
    bank.forEach { puzzle ->
        if (puzzle.k !in STARBATTLE_STAR_COUNTS) {
            untiered += puzzle.id
            return@forEach
        }
        val tier = classifyStarBattlePuzzle(puzzle.size, puzzle.k, puzzle.regions, solveStarBattle(puzzle.size, puzzle.k, puzzle.regions))
        if (tier == null) {
            untiered += puzzle.id
            return@forEach
        }
        if (tier != puzzle.difficulty) moved += StarBattleTierMove(puzzle.id, puzzle.difficulty, tier)
        kept += puzzle.copy(difficulty = tier, rating = null)
    }
    return StarBattleRegradeReport(kept, moved, untiered)
}

fun runStarBattleRegrade(path: String, write: Boolean) {
    val bank = readPuzzleEntries(path, StarBattlePuzzleEntry.serializer())
    val report = regradeStarBattleBank(bank)
    Difficulty.entries.forEach { difficulty ->
        val before = bank.count { it.difficulty == difficulty.key }
        val after = report.kept.count { it.difficulty == difficulty.key }
        println("${difficulty.key}: $before -> $after")
    }
    report.moved.groupingBy { "${it.from} -> ${it.to}" }.eachCount().forEach { (move, count) -> println("moved $move: $count") }
    println("dropped: ${report.untiered.size}")
    if (!write) return
    writePuzzleEntries(path, report.kept, StarBattlePuzzleEntry.serializer())
    println("Wrote ${report.kept.size} puzzles to $path")
}
