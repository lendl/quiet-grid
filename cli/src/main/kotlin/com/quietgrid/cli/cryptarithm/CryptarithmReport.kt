package com.quietgrid.cli.cryptarithm

import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.CryptarithmTechnique
import com.quietgrid.engine.cryptarithm.cryptarithmProfileScore
import com.quietgrid.engine.cryptarithm.equations
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.hasRoot
import com.quietgrid.engine.cryptarithm.operators

private const val VARIETY_MIN_TIER = 50
private const val LAYOUT_LOW = 40.0
private const val LAYOUT_HIGH = 60.0
private const val TRICK_HIGH = 30.0
private const val TRICK_FREE_HIGH = 20.0
private const val LETTER_LOW = 10.0
private const val ROOT_SYMBOL = 'r'

data class CryptarithmTierReport(
    val total: Int,
    val layouts: Map<String, Int>,
    val operators: Map<Char, Int>,
    val trickPuzzles: Map<CryptarithmTechnique, Int>,
    val trickFree: Int,
    val letterCounts: Map<Int, Int>,
    val realSteps: IntRange,
    val rawScores: LongRange,
)

private fun operatorSymbols(entry: CryptarithmPuzzleEntry): Set<Char> = entry.equations().flatMapTo(HashSet()) { equation ->
    val operators = (equation.left.operators + equation.right.operators).map { it.ascii }
    if (equation.left.hasRoot || equation.right.hasRoot) operators + ROOT_SYMBOL else operators
}

fun cryptarithmTierReport(entries: List<CryptarithmPuzzleEntry>): CryptarithmTierReport {
    val gradings = entries.map(::gradeCryptarithm)
    val profiles = gradings.map { it.profile }
    val scores = entries.zip(profiles) { entry, profile -> cryptarithmProfileScore(entry.difficulty, profile) }
    return CryptarithmTierReport(
        total = entries.size,
        layouts = entries.groupingBy { it.layout }.eachCount(),
        operators = entries.flatMap(::operatorSymbols).groupingBy { it }.eachCount(),
        trickPuzzles = profiles.flatMap { it.trickTypes }.groupingBy { it }.eachCount(),
        trickFree = profiles.count { it.trickTypes.isEmpty() },
        letterCounts = entries.groupingBy { it.solution.size }.eachCount(),
        realSteps = if (profiles.isEmpty()) IntRange.EMPTY else profiles.minOf { it.realSteps }..profiles.maxOf { it.realSteps },
        rawScores = if (scores.isEmpty()) LongRange.EMPTY else scores.min()..scores.max(),
    )
}

private fun percent(count: Int, total: Int): Double = count * 100.0 / total

private fun formatPercent(value: Double): String = "%.0f%%".format(value)

fun cryptarithmVarietyProblems(difficulty: String, report: CryptarithmTierReport, letterRange: IntRange): List<String> {
    if (report.total < VARIETY_MIN_TIER) return emptyList()
    val problems = mutableListOf<String>()
    val fromMedium = difficulty != Difficulty.EASY.key
    if (fromMedium) {
        for (layout in listOf(CRYPTARITHM_LAYOUT_LINES, CRYPTARITHM_LAYOUT_GRID)) {
            val share = percent(report.layouts[layout] ?: 0, report.total)
            if (share < LAYOUT_LOW || share > LAYOUT_HIGH) problems += "layout $layout at ${formatPercent(share)}, want 40-60%"
        }
    }
    report.trickPuzzles.forEach { (technique, count) ->
        val share = percent(count, report.total)
        if (share > TRICK_HIGH) problems += "trick $technique at ${formatPercent(share)}, want at most 30%"
    }
    val trickFree = percent(report.trickFree, report.total)
    if (fromMedium && trickFree > TRICK_FREE_HIGH) problems += "trick-free at ${formatPercent(trickFree)}, want at most 20%"
    for (count in letterRange) {
        val share = percent(report.letterCounts[count] ?: 0, report.total)
        if (share < LETTER_LOW) problems += "letters $count at ${formatPercent(share)}, want at least 10%"
    }
    return problems
}

fun cryptarithmLetterRange(difficulty: String): IntRange =
    cryptarithmTierShape(Difficulty.entries.first { it.key == difficulty }, CRYPTARITHM_LAYOUT_LINES).letters

fun runCryptarithmReport(path: String) {
    val bank = readPuzzleEntries(path, CryptarithmPuzzleEntry.serializer())
    for (difficulty in Difficulty.entries) {
        val report = cryptarithmTierReport(bank.filter { it.difficulty == difficulty.key })
        println("${difficulty.key}: ${report.total} puzzles")
        println("  layouts ${report.layouts}")
        println("  operators ${report.operators}")
        println("  tricks ${report.trickPuzzles}, trick-free ${report.trickFree}")
        println("  letters ${report.letterCounts.toSortedMap()}")
        println("  real steps ${report.realSteps}, raw scores ${report.rawScores}")
        val problems = cryptarithmVarietyProblems(difficulty.key, report, cryptarithmLetterRange(difficulty.key))
        if (problems.isEmpty()) println("  variety ok") else problems.forEach { println("  PROBLEM $it") }
    }
}
