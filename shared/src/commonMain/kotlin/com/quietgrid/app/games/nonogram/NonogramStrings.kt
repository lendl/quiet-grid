package com.quietgrid.app.games.nonogram

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_difficulty_desc_easy
import com.quietgrid.shared.resources.nonogram_difficulty_desc_expert
import com.quietgrid.shared.resources.nonogram_difficulty_desc_hard
import com.quietgrid.shared.resources.nonogram_difficulty_desc_medium
import com.quietgrid.shared.resources.nonogram_quickstart_bullet_1
import com.quietgrid.shared.resources.nonogram_quickstart_bullet_2
import com.quietgrid.shared.resources.nonogram_quickstart_bullet_3
import com.quietgrid.shared.resources.nonogram_quickstart_goal
import com.quietgrid.shared.resources.nonogram_quickstart_hook
import com.quietgrid.shared.resources.nonogram_rule_1_title
import com.quietgrid.shared.resources.nonogram_rule_2_title
import com.quietgrid.shared.resources.nonogram_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun nonogramDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.nonogram_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.nonogram_difficulty_desc_medium
    Difficulty.HARD -> Res.string.nonogram_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.nonogram_difficulty_desc_expert
}

val NonogramQuickStart = QuickStartContent(
    goalRes = Res.string.nonogram_quickstart_goal,
    bulletRes = listOf(
        Res.string.nonogram_quickstart_bullet_1,
        Res.string.nonogram_quickstart_bullet_2,
        Res.string.nonogram_quickstart_bullet_3,
    ),
    hookRes = Res.string.nonogram_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.nonogram_rule_1_title) { NonogramCluePicture(clue = "3 1", cells = "###.#") },
        QuickRule(Res.string.nonogram_rule_2_title) { NonogramCluePicture(clue = "4", cells = ".###.") },
        QuickRule(Res.string.nonogram_rule_3_title) { NonogramCluePicture(clue = "2", cells = "##xxx") },
    ),
    tryIt = NonogramTryIt,
)
