package com.quietgrid.engine.starbattle

import com.quietgrid.engine.journey.JourneyRatingScale
import com.quietgrid.engine.journey.packRawScore
import com.quietgrid.engine.journey.tieredRawScore

fun starBattleRawScore(entry: StarBattlePuzzleEntry): Long {
    val result = solveStarBattle(entry.size, entry.k, entry.regions)
    val profile = analyzeStarBattleSolveResult(result)
    val fine = packRawScore(
        profile.maxChainDepth to 1,
        profile.expertRepeats to 2,
        profile.hardRepeats to 2,
        profile.maxSearchWidth to 2,
        profile.touchRepeats to 2,
        profile.stepsBeforeFirstPlacement to 2,
        result.steps.size to 3,
    )
    return tieredRawScore(entry.difficulty, fine)
}

fun rateStarBattle(entry: StarBattlePuzzleEntry, scale: JourneyRatingScale): Int = scale.rate(starBattleRawScore(entry))
