package com.quietgrid.engine.nonogram

import com.quietgrid.engine.journey.JourneyRatingScale
import com.quietgrid.engine.journey.packRawScore
import com.quietgrid.engine.journey.tieredRawScore

fun analyzeNonogramEntry(entry: NonogramPuzzleEntry): NonogramDifficultyMetrics? {
    val rowClues = entry.solution.map(::buildNonogramClues)
    val colClues = (0 until entry.cols).map { col -> buildNonogramClues(entry.solution.map { it[col] }) }
    return analyzeNonogramDifficulty(rowClues, colClues, entry.solution)
}

fun nonogramRawScore(entry: NonogramPuzzleEntry): Long {
    val metrics = analyzeNonogramEntry(entry)
    val fine = if (metrics == null) {
        packRawScore(9 to 1, 999 to 3, 999 to 3, 999 to 3, 999 to 3)
    } else {
        packRawScore(
            metrics.hardestTechnique.ordinal to 1,
            metrics.hardestTechniqueSteps to 3,
            metrics.stepsWith(NonogramTechnique.FULL_LINE) to 3,
            metrics.stepsWith(NonogramTechnique.EDGE_PUSH) to 3,
            metrics.steps to 3,
        )
    }
    return tieredRawScore(entry.difficulty, fine)
}

fun rateNonogram(entry: NonogramPuzzleEntry, scale: JourneyRatingScale): Int = scale.rate(nonogramRawScore(entry))
