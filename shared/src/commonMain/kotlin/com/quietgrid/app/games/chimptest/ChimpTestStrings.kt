package com.quietgrid.app.games.chimptest

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.chimp_difficulty_desc_easy
import com.quietgrid.shared.resources.chimp_difficulty_desc_expert
import com.quietgrid.shared.resources.chimp_difficulty_desc_hard
import com.quietgrid.shared.resources.chimp_difficulty_desc_medium
import com.quietgrid.shared.resources.chimp_quickstart_bullet_1
import com.quietgrid.shared.resources.chimp_quickstart_bullet_2
import com.quietgrid.shared.resources.chimp_quickstart_goal
import com.quietgrid.shared.resources.chimp_quickstart_hook
import com.quietgrid.shared.resources.chimp_quickstep_1_body
import com.quietgrid.shared.resources.chimp_quickstep_2_body
import com.quietgrid.shared.resources.chimp_quickstep_2_title
import com.quietgrid.shared.resources.chimp_quickstep_3_body
import com.quietgrid.shared.resources.chimp_rule_1_title
import com.quietgrid.shared.resources.chimp_rule_2_title
import com.quietgrid.shared.resources.chimp_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun chimpDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.chimp_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.chimp_difficulty_desc_medium
    Difficulty.HARD -> Res.string.chimp_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.chimp_difficulty_desc_expert
}

val ChimpTestQuickStart = QuickStartContent(
    goalRes = Res.string.chimp_quickstart_goal,
    bulletRes = listOf(Res.string.chimp_quickstart_bullet_1, Res.string.chimp_quickstart_bullet_2),
    hookRes = Res.string.chimp_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.chimp_rule_1_title) { ChimpStudyPicture() },
        QuickRule(Res.string.chimp_rule_2_title) { ChimpTapOrderPicture() },
        QuickRule(Res.string.chimp_rule_3_title) { ChimpVanishPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.chimp_rule_1_title, Res.string.chimp_quickstep_1_body) { ChimpStudyPicture() },
        QuickStep(Res.string.chimp_quickstep_2_title, Res.string.chimp_quickstep_2_body) { ChimpVanishPicture() },
        QuickStep(Res.string.chimp_rule_2_title, Res.string.chimp_quickstep_3_body) { ChimpTapOrderPicture() },
    ),
)
