package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.matchingpairs_difficulty_desc_easy
import com.quietgrid.shared.resources.matchingpairs_difficulty_desc_expert
import com.quietgrid.shared.resources.matchingpairs_difficulty_desc_hard
import com.quietgrid.shared.resources.matchingpairs_difficulty_desc_medium
import com.quietgrid.shared.resources.matchingpairs_quickstart_bullet_1
import com.quietgrid.shared.resources.matchingpairs_quickstart_bullet_2
import com.quietgrid.shared.resources.matchingpairs_quickstart_bullet_3
import com.quietgrid.shared.resources.matchingpairs_quickstart_goal
import com.quietgrid.shared.resources.matchingpairs_quickstart_hook
import com.quietgrid.shared.resources.matchingpairs_quickstep_1_body
import com.quietgrid.shared.resources.matchingpairs_quickstep_2_body
import com.quietgrid.shared.resources.matchingpairs_rule_1_title
import com.quietgrid.shared.resources.matchingpairs_rule_2_title
import com.quietgrid.shared.resources.matchingpairs_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun matchingPairsDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.matchingpairs_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.matchingpairs_difficulty_desc_medium
    Difficulty.HARD -> Res.string.matchingpairs_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.matchingpairs_difficulty_desc_expert
}

val MatchingPairsQuickStart = QuickStartContent(
    goalRes = Res.string.matchingpairs_quickstart_goal,
    bulletRes = listOf(
        Res.string.matchingpairs_quickstart_bullet_1,
        Res.string.matchingpairs_quickstart_bullet_2,
        Res.string.matchingpairs_quickstart_bullet_3,
    ),
    hookRes = Res.string.matchingpairs_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.matchingpairs_rule_1_title) { MatchingPairsFlipPicture() },
        QuickRule(Res.string.matchingpairs_rule_2_title) { MatchingPairsMatchPicture() },
        QuickRule(Res.string.matchingpairs_rule_3_title) { MatchingPairsRememberPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.matchingpairs_rule_1_title, Res.string.matchingpairs_quickstep_1_body) { MatchingPairsFlipPicture() },
        QuickStep(Res.string.matchingpairs_rule_3_title, Res.string.matchingpairs_quickstep_2_body) { MatchingPairsRememberPicture() },
    ),
)
