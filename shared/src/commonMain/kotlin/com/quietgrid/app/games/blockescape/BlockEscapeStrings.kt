package com.quietgrid.app.games.blockescape

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockescape_difficulty_desc_easy
import com.quietgrid.shared.resources.blockescape_difficulty_desc_expert
import com.quietgrid.shared.resources.blockescape_difficulty_desc_hard
import com.quietgrid.shared.resources.blockescape_difficulty_desc_medium
import com.quietgrid.shared.resources.blockescape_quickstart_bullet_1
import com.quietgrid.shared.resources.blockescape_quickstart_bullet_2
import com.quietgrid.shared.resources.blockescape_quickstart_bullet_3
import com.quietgrid.shared.resources.blockescape_quickstart_goal
import com.quietgrid.shared.resources.blockescape_quickstart_hook
import com.quietgrid.shared.resources.blockescape_quickstep_1_body
import com.quietgrid.shared.resources.blockescape_quickstep_1_title
import com.quietgrid.shared.resources.blockescape_quickstep_2_body
import com.quietgrid.shared.resources.blockescape_rule_1_title
import com.quietgrid.shared.resources.blockescape_rule_2_title
import com.quietgrid.shared.resources.blockescape_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun blockEscapeDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.blockescape_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.blockescape_difficulty_desc_medium
    Difficulty.HARD -> Res.string.blockescape_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.blockescape_difficulty_desc_expert
}

val BlockEscapeQuickStart = QuickStartContent(
    goalRes = Res.string.blockescape_quickstart_goal,
    bulletRes = listOf(
        Res.string.blockescape_quickstart_bullet_1,
        Res.string.blockescape_quickstart_bullet_2,
        Res.string.blockescape_quickstart_bullet_3,
    ),
    hookRes = Res.string.blockescape_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.blockescape_rule_1_title) { BlockEscapeSlideAlongPicture() },
        QuickRule(Res.string.blockescape_rule_2_title) { BlockEscapeNoPassingPicture() },
        QuickRule(Res.string.blockescape_rule_3_title) { BlockEscapeExitPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.blockescape_quickstep_1_title, Res.string.blockescape_quickstep_1_body) { BlockEscapeExitPicture() },
        QuickStep(Res.string.blockescape_rule_2_title, Res.string.blockescape_quickstep_2_body) { BlockEscapeNoPassingPicture() },
    ),
)
