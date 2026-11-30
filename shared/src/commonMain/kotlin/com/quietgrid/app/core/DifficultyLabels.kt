package com.quietgrid.app.core

import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.difficulty_easy
import com.quietgrid.shared.resources.difficulty_expert
import com.quietgrid.shared.resources.difficulty_hard
import com.quietgrid.shared.resources.difficulty_medium
import org.jetbrains.compose.resources.StringResource

fun standardDifficultyLabelRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.difficulty_easy
    Difficulty.MEDIUM -> Res.string.difficulty_medium
    Difficulty.HARD -> Res.string.difficulty_hard
    Difficulty.EXPERT -> Res.string.difficulty_expert
}
