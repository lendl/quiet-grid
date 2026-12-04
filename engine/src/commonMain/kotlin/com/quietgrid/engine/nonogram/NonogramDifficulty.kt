package com.quietgrid.engine.nonogram

import com.quietgrid.engine.core.Difficulty
import kotlin.math.max

fun buildNonogramClues(line: List<Boolean>): List<Int> {
    val clues = mutableListOf<Int>()
    var run = 0
    for (cell in line) {
        if (cell) {
            run += 1
        } else if (run > 0) {
            clues.add(run)
            run = 0
        }
    }
    if (run > 0) clues.add(run)
    return if (clues.isNotEmpty()) clues else listOf(0)
}

data class NonogramDifficultyMetrics(
    val steps: Int,
    val techniqueSteps: Map<NonogramTechnique, Int>,
    val hardestTechnique: NonogramTechnique,
    val openingTechnique: NonogramTechnique,
    val warmupRatio: Double,
    val freebieFillRatio: Double,
    val multiSegmentLineCount: Int,
    val emptyLineCount: Int,
) {
    fun stepsWith(technique: NonogramTechnique): Int = techniqueSteps[technique] ?: 0

    val hardestTechniqueSteps: Int get() = stepsWith(hardestTechnique)
}

fun analyzeNonogramDifficulty(rowClues: List<List<Int>>, colClues: List<List<Int>>, solution: List<List<Boolean>>): NonogramDifficultyMetrics? {
    val clues = NonogramClues(rowClues, colClues)
    val board = NonogramWorkBoard.blank(rowClues.size, colClues.size)
    val total = rowClues.size * colClues.size
    val techniqueSteps = mutableMapOf<NonogramTechnique, Int>()
    val knownBeforeFirstUse = mutableMapOf<NonogramTechnique, Int>()
    var opening: NonogramTechnique? = null
    var known = 0
    var steps = 0
    var freebieFilled = 0

    while (known < total) {
        val step = nextNonogramStep(board, clues) ?: return null
        if (opening == null) opening = step.technique
        knownBeforeFirstUse.getOrPut(step.technique) { known }
        for (deduction in step.deductions) {
            if ((deduction.value == FILLED) != solution[deduction.row][deduction.col]) return null
            board[deduction.row, deduction.col] = deduction.value
            if (step.technique == NonogramTechnique.FREEBIE && deduction.value == FILLED) freebieFilled += 1
        }
        known += step.deductions.size
        techniqueSteps[step.technique] = (techniqueSteps[step.technique] ?: 0) + 1
        steps += 1
    }

    val hardest = techniqueSteps.keys.maxByOrNull { it.ordinal } ?: return null
    val filledCells = solution.sumOf { row -> row.count { it } }
    val allClues = rowClues + colClues
    return NonogramDifficultyMetrics(
        steps = steps,
        techniqueSteps = techniqueSteps,
        hardestTechnique = hardest,
        openingTechnique = opening ?: return null,
        warmupRatio = (knownBeforeFirstUse[hardest] ?: 0).toDouble() / total,
        freebieFillRatio = if (filledCells > 0) freebieFilled.toDouble() / filledCells else 0.0,
        multiSegmentLineCount = allClues.count { it.size >= 2 },
        emptyLineCount = allClues.count { it == listOf(0) },
    )
}

const val NONOGRAM_EASY_MIN_WARMUP = 0.4
const val NONOGRAM_MEDIUM_MAX_WARMUP = 0.3
const val NONOGRAM_HARD_MIN_FULL_LINE_STEPS = 4
val NONOGRAM_EXPERT_CONTRADICTION_STEPS = 4..12
private const val HARD_AND_EXPERT_MAX_WARMUP = 0.5

fun classifyNonogramDifficulty(metrics: NonogramDifficultyMetrics): Difficulty? {
    val repeats = metrics.hardestTechniqueSteps
    val warmup = metrics.warmupRatio
    return when (metrics.hardestTechnique) {
        NonogramTechnique.FREEBIE, NonogramTechnique.OVERLAP -> Difficulty.EASY
        NonogramTechnique.EDGE_PUSH -> when {
            warmup >= NONOGRAM_EASY_MIN_WARMUP -> Difficulty.EASY
            warmup <= NONOGRAM_MEDIUM_MAX_WARMUP -> Difficulty.MEDIUM
            else -> null
        }
        NonogramTechnique.FULL_LINE ->
            Difficulty.HARD.takeIf { repeats >= NONOGRAM_HARD_MIN_FULL_LINE_STEPS && warmup <= HARD_AND_EXPERT_MAX_WARMUP }
        NonogramTechnique.CONTRADICTION ->
            Difficulty.EXPERT.takeIf { repeats in NONOGRAM_EXPERT_CONTRADICTION_STEPS && warmup <= HARD_AND_EXPERT_MAX_WARMUP }
    }
}

private const val FREEBIE_FILL_RATIO_CEILING = 0.5

private fun minMultiSegmentLines(rows: Int, cols: Int): Int = max(3, (rows + cols) / 5)

fun isDegenerateNonogramPuzzle(rows: Int, cols: Int, metrics: NonogramDifficultyMetrics): Boolean =
    metrics.emptyLineCount > 0 ||
        metrics.hardestTechnique == NonogramTechnique.FREEBIE ||
        metrics.multiSegmentLineCount < minMultiSegmentLines(rows, cols) ||
        metrics.freebieFillRatio > FREEBIE_FILL_RATIO_CEILING
