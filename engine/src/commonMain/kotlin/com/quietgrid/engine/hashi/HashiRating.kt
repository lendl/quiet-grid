package com.quietgrid.engine.hashi

import com.quietgrid.engine.journey.packRawScore
import com.quietgrid.engine.journey.tieredRawScore

private const val HASHI_UNSOLVED_SCORE = 99

fun hashiRawScore(entry: HashiPuzzleEntry): Long {
    val result = solveHashi(entry.toBoard())
    val fine = if (!result.solved) {
        packRawScore(HASHI_UNSOLVED_SCORE to 2)
    } else {
        val profile = analyzeHashiSolveResult(result)
        packRawScore(
            profile.contradictionSteps to 2,
            profile.maxChainDepth to 2,
            profile.isolationSteps to 2,
            entry.islands.size to 3,
        )
    }
    return tieredRawScore(entry.difficulty, fine)
}
