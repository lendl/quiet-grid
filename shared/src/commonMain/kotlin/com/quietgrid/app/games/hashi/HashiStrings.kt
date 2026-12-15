package com.quietgrid.app.games.hashi

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.hashi_difficulty_desc_easy
import com.quietgrid.shared.resources.hashi_difficulty_desc_expert
import com.quietgrid.shared.resources.hashi_difficulty_desc_hard
import com.quietgrid.shared.resources.hashi_difficulty_desc_medium
import com.quietgrid.shared.resources.hashi_quickstart_bullet_1
import com.quietgrid.shared.resources.hashi_quickstart_bullet_2
import com.quietgrid.shared.resources.hashi_quickstart_bullet_3
import com.quietgrid.shared.resources.hashi_quickstart_goal
import com.quietgrid.shared.resources.hashi_quickstart_hook
import com.quietgrid.shared.resources.hashi_quickstep_1_body
import com.quietgrid.shared.resources.hashi_quickstep_2_body
import com.quietgrid.shared.resources.hashi_quickstep_2_title
import com.quietgrid.shared.resources.hashi_rule_1_title
import com.quietgrid.shared.resources.hashi_rule_2_title
import com.quietgrid.shared.resources.hashi_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun hashiDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.hashi_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.hashi_difficulty_desc_medium
    Difficulty.HARD -> Res.string.hashi_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.hashi_difficulty_desc_expert
}

val HashiQuickStart = QuickStartContent(
    goalRes = Res.string.hashi_quickstart_goal,
    bulletRes = listOf(
        Res.string.hashi_quickstart_bullet_1,
        Res.string.hashi_quickstart_bullet_2,
        Res.string.hashi_quickstart_bullet_3,
    ),
    hookRes = Res.string.hashi_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.hashi_rule_1_title) { HashiMatchNumbersPicture() },
        QuickRule(Res.string.hashi_rule_2_title) { HashiStraightLinesPicture() },
        QuickRule(Res.string.hashi_rule_3_title) { HashiNoCrossingsPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.hashi_rule_1_title, Res.string.hashi_quickstep_1_body) { HashiMatchNumbersPicture() },
        QuickStep(Res.string.hashi_quickstep_2_title, Res.string.hashi_quickstep_2_body) { HashiNoCrossingsPicture() },
    ),
)
