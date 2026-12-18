package com.quietgrid.engine.cryptarithm

import com.quietgrid.engine.journey.GridTransform
import com.quietgrid.engine.journey.JourneyRatingScale
import com.quietgrid.engine.journey.packRawScore
import com.quietgrid.engine.journey.tieredRawScore

fun cryptarithmProfileScore(difficulty: String, profile: CryptarithmSolveProfile): Long = tieredRawScore(
    difficulty,
    packRawScore(
        profile.chainedTricks to 1,
        profile.trickSteps to 1,
        profile.maxWhatIfDepth to 1,
        profile.whatIfs to 2,
        profile.maxSearchWidth to 1,
        profile.realSteps to 2,
    ),
)

fun cryptarithmRawScore(entry: CryptarithmPuzzleEntry): Long = cryptarithmProfileScore(entry.difficulty, gradeCryptarithm(entry).profile)

fun rateCryptarithm(entry: CryptarithmPuzzleEntry, scale: JourneyRatingScale): Int = scale.rate(cryptarithmRawScore(entry))

fun cryptarithmReplayCandidates(entry: CryptarithmPuzzleEntry): List<GridTransform> =
    if (entry.isWordSum) listOf(GridTransform.MIRROR_H) else GridTransform.entries.filter { it != GridTransform.IDENTITY }

fun CryptarithmPuzzleEntry.transformed(transform: GridTransform): CryptarithmPuzzleEntry = cryptarithmForm(this, transform.id)
