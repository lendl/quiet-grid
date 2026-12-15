package com.quietgrid.app.games.takuzu

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.takuzu_difficulty_desc_easy
import com.quietgrid.shared.resources.takuzu_difficulty_desc_expert
import com.quietgrid.shared.resources.takuzu_difficulty_desc_hard
import com.quietgrid.shared.resources.takuzu_difficulty_desc_medium
import com.quietgrid.shared.resources.takuzu_quickstart_bullet_1
import com.quietgrid.shared.resources.takuzu_quickstart_bullet_2
import com.quietgrid.shared.resources.takuzu_quickstart_bullet_3
import com.quietgrid.shared.resources.takuzu_quickstart_goal
import com.quietgrid.shared.resources.takuzu_quickstart_hook
import com.quietgrid.shared.resources.takuzu_quickstep_1_body
import com.quietgrid.shared.resources.takuzu_quickstep_2_body
import com.quietgrid.shared.resources.takuzu_quickstep_3_body
import com.quietgrid.shared.resources.takuzu_rule_1_title
import com.quietgrid.shared.resources.takuzu_rule_2_title
import com.quietgrid.shared.resources.takuzu_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun takuzuDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.takuzu_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.takuzu_difficulty_desc_medium
    Difficulty.HARD -> Res.string.takuzu_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.takuzu_difficulty_desc_expert
}

val TakuzuQuickStart = QuickStartContent(
    goalRes = Res.string.takuzu_quickstart_goal,
    bulletRes = listOf(
        Res.string.takuzu_quickstart_bullet_1,
        Res.string.takuzu_quickstart_bullet_2,
        Res.string.takuzu_quickstart_bullet_3,
    ),
    hookRes = Res.string.takuzu_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.takuzu_rule_1_title) { TakuzuNoThreeInARowPicture() },
        QuickRule(Res.string.takuzu_rule_2_title) { TakuzuEqualHalvesPicture() },
        QuickRule(Res.string.takuzu_rule_3_title) { TakuzuUniqueLinesPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.takuzu_rule_1_title, Res.string.takuzu_quickstep_1_body) { TakuzuNoThreeInARowPicture() },
        QuickStep(Res.string.takuzu_rule_2_title, Res.string.takuzu_quickstep_2_body) { TakuzuEqualHalvesPicture() },
        QuickStep(Res.string.takuzu_rule_3_title, Res.string.takuzu_quickstep_3_body) { TakuzuUniqueLinesPicture() },
    ),
)
