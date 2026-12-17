package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_difficulty_desc_easy
import com.quietgrid.shared.resources.cryptarithm_difficulty_desc_expert
import com.quietgrid.shared.resources.cryptarithm_difficulty_desc_hard
import com.quietgrid.shared.resources.cryptarithm_difficulty_desc_medium
import org.jetbrains.compose.resources.StringResource

fun cryptarithmDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.cryptarithm_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.cryptarithm_difficulty_desc_medium
    Difficulty.HARD -> Res.string.cryptarithm_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.cryptarithm_difficulty_desc_expert
}
