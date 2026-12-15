// app/src/main/java/com/quietgrid/app/games/arrowescape/ArrowEscapeStrings.kt
package com.quietgrid.app.games.arrowescape

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.arrowescape_difficulty_desc_easy
import com.quietgrid.shared.resources.arrowescape_difficulty_desc_expert
import com.quietgrid.shared.resources.arrowescape_difficulty_desc_hard
import com.quietgrid.shared.resources.arrowescape_difficulty_desc_medium
import com.quietgrid.shared.resources.arrowescape_quickstart_bullet_1
import com.quietgrid.shared.resources.arrowescape_quickstart_bullet_2
import com.quietgrid.shared.resources.arrowescape_quickstart_bullet_3
import com.quietgrid.shared.resources.arrowescape_quickstart_goal
import com.quietgrid.shared.resources.arrowescape_quickstart_hook
import com.quietgrid.shared.resources.arrowescape_quickstep_1_body
import com.quietgrid.shared.resources.arrowescape_quickstep_2_body
import com.quietgrid.shared.resources.arrowescape_rule_1_title
import com.quietgrid.shared.resources.arrowescape_rule_2_title
import com.quietgrid.shared.resources.arrowescape_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun arrowEscapeDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.arrowescape_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.arrowescape_difficulty_desc_medium
    Difficulty.HARD -> Res.string.arrowescape_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.arrowescape_difficulty_desc_expert
}

val ArrowEscapeQuickStart = QuickStartContent(
    goalRes = Res.string.arrowescape_quickstart_goal,
    bulletRes = listOf(
        Res.string.arrowescape_quickstart_bullet_1,
        Res.string.arrowescape_quickstart_bullet_2,
        Res.string.arrowescape_quickstart_bullet_3,
    ),
    hookRes = Res.string.arrowescape_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.arrowescape_rule_1_title) { ArrowEscapeOneDirectionPicture() },
        QuickRule(Res.string.arrowescape_rule_2_title) { ArrowEscapeClearWayPicture() },
        QuickRule(Res.string.arrowescape_rule_3_title) { ArrowEscapeLivesPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.arrowescape_rule_1_title, Res.string.arrowescape_quickstep_1_body) { ArrowEscapeOneDirectionPicture() },
        QuickStep(Res.string.arrowescape_rule_2_title, Res.string.arrowescape_quickstep_2_body) { ArrowEscapeClearWayPicture() },
    ),
)
