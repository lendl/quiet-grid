package com.quietgrid.app.games.wordswap

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordswap_difficulty_desc_easy
import com.quietgrid.shared.resources.wordswap_difficulty_desc_expert
import com.quietgrid.shared.resources.wordswap_difficulty_desc_hard
import com.quietgrid.shared.resources.wordswap_difficulty_desc_medium
import com.quietgrid.shared.resources.wordswap_quickstart_bullet_1
import com.quietgrid.shared.resources.wordswap_quickstart_bullet_2
import com.quietgrid.shared.resources.wordswap_quickstart_bullet_3
import com.quietgrid.shared.resources.wordswap_quickstart_goal
import com.quietgrid.shared.resources.wordswap_quickstart_hook
import com.quietgrid.shared.resources.wordswap_quickstep_1_body
import com.quietgrid.shared.resources.wordswap_quickstep_2_body
import com.quietgrid.shared.resources.wordswap_rule_1_title
import com.quietgrid.shared.resources.wordswap_rule_2_title
import com.quietgrid.shared.resources.wordswap_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun wordSwapDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.wordswap_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.wordswap_difficulty_desc_medium
    Difficulty.HARD -> Res.string.wordswap_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.wordswap_difficulty_desc_expert
}

val WordSwapQuickStart = QuickStartContent(
    goalRes = Res.string.wordswap_quickstart_goal,
    bulletRes = listOf(
        Res.string.wordswap_quickstart_bullet_1,
        Res.string.wordswap_quickstart_bullet_2,
        Res.string.wordswap_quickstart_bullet_3,
    ),
    hookRes = Res.string.wordswap_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.wordswap_rule_1_title) { WordSwapSwapPicture() },
        QuickRule(Res.string.wordswap_rule_2_title) { WordSwapCrossingPicture() },
        QuickRule(Res.string.wordswap_rule_3_title) { WordSwapFewestPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.wordswap_rule_1_title, Res.string.wordswap_quickstep_1_body) { WordSwapSwapPicture() },
        QuickStep(Res.string.wordswap_rule_2_title, Res.string.wordswap_quickstep_2_body) { WordSwapCrossingPicture() },
    ),
)
