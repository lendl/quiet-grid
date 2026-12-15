package com.quietgrid.app.games.links

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.links_difficulty_desc_easy
import com.quietgrid.shared.resources.links_difficulty_desc_expert
import com.quietgrid.shared.resources.links_difficulty_desc_hard
import com.quietgrid.shared.resources.links_difficulty_desc_medium
import com.quietgrid.shared.resources.links_quickstart_bullet_1
import com.quietgrid.shared.resources.links_quickstart_bullet_2
import com.quietgrid.shared.resources.links_quickstart_bullet_3
import com.quietgrid.shared.resources.links_quickstart_goal
import com.quietgrid.shared.resources.links_quickstart_hook
import com.quietgrid.shared.resources.links_quickstep_1_body
import com.quietgrid.shared.resources.links_quickstep_2_body
import com.quietgrid.shared.resources.links_rule_1_title
import com.quietgrid.shared.resources.links_rule_2_title
import com.quietgrid.shared.resources.links_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun linksDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.links_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.links_difficulty_desc_medium
    Difficulty.HARD -> Res.string.links_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.links_difficulty_desc_expert
}

val LinksQuickStart = QuickStartContent(
    goalRes = Res.string.links_quickstart_goal,
    bulletRes = listOf(
        Res.string.links_quickstart_bullet_1,
        Res.string.links_quickstart_bullet_2,
        Res.string.links_quickstart_bullet_3,
    ),
    hookRes = Res.string.links_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.links_rule_1_title) { LinksConnectPairsPicture() },
        QuickRule(Res.string.links_rule_2_title) { LinksNoCrossingPicture() },
        QuickRule(Res.string.links_rule_3_title) { LinksFillEveryCellPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.links_rule_1_title, Res.string.links_quickstep_1_body) { LinksConnectPairsPicture() },
        QuickStep(Res.string.links_rule_3_title, Res.string.links_quickstep_2_body) { LinksFillEveryCellPicture() },
    ),
)
