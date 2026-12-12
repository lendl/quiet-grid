package com.quietgrid.engine.animaldoku

import com.quietgrid.engine.journey.JourneyRatingScale
import com.quietgrid.engine.journey.packRawScore
import com.quietgrid.engine.journey.tieredRawScore

fun animalDokuRawScore(entry: AnimalDokuPuzzleEntry): Long {
    val result = solveAnimalDoku(entry.size, entry.regions)
    val profile = analyzeSolveResult(result)
    val fine = packRawScore(
        profile.maxWhatIfDepth to 1,
        profile.expertRepeats to 2,
        profile.hardRepeats to 2,
        profile.mediumRepeats to 2,
        entry.size to 2,
        profile.coverRepeats to 2,
        profile.stepsBeforeFirstPlacement to 2,
        result.steps.size to 2,
    )
    return tieredRawScore(entry.difficulty, fine)
}

fun rateAnimalDoku(entry: AnimalDokuPuzzleEntry, scale: JourneyRatingScale): Int = scale.rate(animalDokuRawScore(entry))
