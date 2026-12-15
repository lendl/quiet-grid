package com.quietgrid.app.games.nback

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nback_difficulty_desc_easy
import com.quietgrid.shared.resources.nback_difficulty_desc_expert
import com.quietgrid.shared.resources.nback_difficulty_desc_hard
import com.quietgrid.shared.resources.nback_difficulty_desc_medium
import com.quietgrid.shared.resources.nback_quickstart_bullet_1
import com.quietgrid.shared.resources.nback_quickstart_bullet_2
import com.quietgrid.shared.resources.nback_quickstart_bullet_3
import com.quietgrid.shared.resources.nback_quickstart_goal
import com.quietgrid.shared.resources.nback_quickstart_hook
import com.quietgrid.shared.resources.nback_quickstep_1_body
import com.quietgrid.shared.resources.nback_quickstep_1_title
import com.quietgrid.shared.resources.nback_quickstep_2_body
import com.quietgrid.shared.resources.nback_quickstep_3_body
import com.quietgrid.shared.resources.nback_rule_1_title
import com.quietgrid.shared.resources.nback_rule_2_title
import com.quietgrid.shared.resources.nback_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun nbackDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.nback_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.nback_difficulty_desc_medium
    Difficulty.HARD -> Res.string.nback_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.nback_difficulty_desc_expert
}

val NBackQuickStart = QuickStartContent(
    goalRes = Res.string.nback_quickstart_goal,
    bulletRes = listOf(
        Res.string.nback_quickstart_bullet_1,
        Res.string.nback_quickstart_bullet_2,
        Res.string.nback_quickstart_bullet_3,
    ),
    hookRes = Res.string.nback_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.nback_rule_1_title) { NBackOneSquarePicture() },
        QuickRule(Res.string.nback_rule_2_title) { NBackStepsBackPicture() },
        QuickRule(Res.string.nback_rule_3_title) { NBackMatchPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.nback_quickstep_1_title, Res.string.nback_quickstep_1_body) { NBackOneSquarePicture() },
        QuickStep(Res.string.nback_rule_2_title, Res.string.nback_quickstep_2_body) { NBackStepsBackPicture() },
        QuickStep(Res.string.nback_rule_3_title, Res.string.nback_quickstep_3_body) { NBackMatchPicture() },
    ),
)
