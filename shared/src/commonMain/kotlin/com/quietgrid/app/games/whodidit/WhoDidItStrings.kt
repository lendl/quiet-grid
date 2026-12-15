package com.quietgrid.app.games.whodidit

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.whodidit_difficulty_desc_easy
import com.quietgrid.shared.resources.whodidit_difficulty_desc_expert
import com.quietgrid.shared.resources.whodidit_difficulty_desc_hard
import com.quietgrid.shared.resources.whodidit_difficulty_desc_medium
import com.quietgrid.shared.resources.whodidit_difficulty_easy
import com.quietgrid.shared.resources.whodidit_difficulty_expert
import com.quietgrid.shared.resources.whodidit_difficulty_hard
import com.quietgrid.shared.resources.whodidit_difficulty_medium
import com.quietgrid.shared.resources.whodidit_quickstart_bullet_1
import com.quietgrid.shared.resources.whodidit_quickstart_bullet_2
import com.quietgrid.shared.resources.whodidit_quickstart_bullet_3
import com.quietgrid.shared.resources.whodidit_quickstart_goal
import com.quietgrid.shared.resources.whodidit_quickstart_hook
import com.quietgrid.shared.resources.whodidit_quickstep_1_body
import com.quietgrid.shared.resources.whodidit_quickstep_2_body
import com.quietgrid.shared.resources.whodidit_rule_1_title
import com.quietgrid.shared.resources.whodidit_rule_2_title
import com.quietgrid.shared.resources.whodidit_rule_4_title
import org.jetbrains.compose.resources.StringResource

fun whoDidItDifficultyLabelRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.whodidit_difficulty_easy
    Difficulty.MEDIUM -> Res.string.whodidit_difficulty_medium
    Difficulty.HARD -> Res.string.whodidit_difficulty_hard
    Difficulty.EXPERT -> Res.string.whodidit_difficulty_expert
}

fun whoDidItDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.whodidit_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.whodidit_difficulty_desc_medium
    Difficulty.HARD -> Res.string.whodidit_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.whodidit_difficulty_desc_expert
}

val WhoDidItQuickStart = QuickStartContent(
    goalRes = Res.string.whodidit_quickstart_goal,
    bulletRes = listOf(
        Res.string.whodidit_quickstart_bullet_1,
        Res.string.whodidit_quickstart_bullet_2,
        Res.string.whodidit_quickstart_bullet_3,
    ),
    hookRes = Res.string.whodidit_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.whodidit_rule_1_title) { WhoDidItOneMatchPicture() },
        QuickRule(Res.string.whodidit_rule_2_title) { WhoDidItCluesPicture() },
        QuickRule(Res.string.whodidit_rule_4_title) { WhoDidItCulpritPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.whodidit_rule_2_title, Res.string.whodidit_quickstep_1_body) { WhoDidItCluesPicture() },
        QuickStep(Res.string.whodidit_rule_1_title, Res.string.whodidit_quickstep_2_body) { WhoDidItOneMatchPicture() },
    ),
)
