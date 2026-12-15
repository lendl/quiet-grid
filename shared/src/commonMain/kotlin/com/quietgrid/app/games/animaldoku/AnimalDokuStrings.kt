// app/src/main/java/com/quietgrid/app/games/animaldoku/AnimalDokuStrings.kt
package com.quietgrid.app.games.animaldoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.animaldoku_difficulty_desc_easy
import com.quietgrid.shared.resources.animaldoku_difficulty_desc_expert
import com.quietgrid.shared.resources.animaldoku_difficulty_desc_hard
import com.quietgrid.shared.resources.animaldoku_difficulty_desc_medium
import com.quietgrid.shared.resources.animaldoku_quickstart_bullet_1
import com.quietgrid.shared.resources.animaldoku_quickstart_bullet_2
import com.quietgrid.shared.resources.animaldoku_quickstart_bullet_3
import com.quietgrid.shared.resources.animaldoku_quickstart_goal
import com.quietgrid.shared.resources.animaldoku_quickstart_hook
import com.quietgrid.shared.resources.animaldoku_quickstep_1_body
import com.quietgrid.shared.resources.animaldoku_quickstep_1_title
import com.quietgrid.shared.resources.animaldoku_quickstep_2_body
import com.quietgrid.shared.resources.animaldoku_rule_1_title
import com.quietgrid.shared.resources.animaldoku_rule_2_title
import com.quietgrid.shared.resources.animaldoku_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun animalDokuDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.animaldoku_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.animaldoku_difficulty_desc_medium
    Difficulty.HARD -> Res.string.animaldoku_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.animaldoku_difficulty_desc_expert
}

val AnimalDokuQuickStart = QuickStartContent(
    goalRes = Res.string.animaldoku_quickstart_goal,
    bulletRes = listOf(
        Res.string.animaldoku_quickstart_bullet_1,
        Res.string.animaldoku_quickstart_bullet_2,
        Res.string.animaldoku_quickstart_bullet_3,
    ),
    hookRes = Res.string.animaldoku_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.animaldoku_rule_1_title) { PlacementLinePicture(AnimalDokuQuickRuleMarker) },
        QuickRule(Res.string.animaldoku_rule_2_title) { PlacementRegionPicture(AnimalDokuQuickRuleMarker) },
        QuickRule(Res.string.animaldoku_rule_3_title) { PlacementNoTouchPicture(AnimalDokuQuickRuleMarker) },
    ),
    steps = listOf(
        QuickStep(Res.string.animaldoku_quickstep_1_title, Res.string.animaldoku_quickstep_1_body) {
            PlacementRegionPicture(AnimalDokuQuickRuleMarker)
        },
        QuickStep(Res.string.animaldoku_rule_3_title, Res.string.animaldoku_quickstep_2_body) {
            PlacementNoTouchPicture(AnimalDokuQuickRuleMarker)
        },
    ),
)
