package com.quietgrid.app.games.starbattle

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.games.animaldoku.PlacementLinePicture
import com.quietgrid.app.games.animaldoku.PlacementMarker
import com.quietgrid.app.games.animaldoku.PlacementNoTouchPicture
import com.quietgrid.app.games.animaldoku.PlacementRegionPicture
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.starbattle_difficulty_desc_easy
import com.quietgrid.shared.resources.starbattle_difficulty_desc_expert
import com.quietgrid.shared.resources.starbattle_difficulty_desc_hard
import com.quietgrid.shared.resources.starbattle_difficulty_desc_medium
import com.quietgrid.shared.resources.starbattle_quickstart_bullet_1
import com.quietgrid.shared.resources.starbattle_quickstart_bullet_2
import com.quietgrid.shared.resources.starbattle_quickstart_bullet_3
import com.quietgrid.shared.resources.starbattle_quickstart_goal
import com.quietgrid.shared.resources.starbattle_quickstart_hook
import com.quietgrid.shared.resources.starbattle_quickstep_1_body
import com.quietgrid.shared.resources.starbattle_quickstep_1_title
import com.quietgrid.shared.resources.starbattle_quickstep_2_body
import com.quietgrid.shared.resources.starbattle_rule_1_title
import com.quietgrid.shared.resources.starbattle_rule_3_title
import com.quietgrid.shared.resources.starbattle_rule_4_title
import org.jetbrains.compose.resources.StringResource

fun starBattleDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.starbattle_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.starbattle_difficulty_desc_medium
    Difficulty.HARD -> Res.string.starbattle_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.starbattle_difficulty_desc_expert
}

val StarBattleQuickStart = QuickStartContent(
    goalRes = Res.string.starbattle_quickstart_goal,
    bulletRes = listOf(
        Res.string.starbattle_quickstart_bullet_1,
        Res.string.starbattle_quickstart_bullet_2,
        Res.string.starbattle_quickstart_bullet_3,
    ),
    hookRes = Res.string.starbattle_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.starbattle_rule_1_title) { PlacementLinePicture(StarBattleQuickRuleMarker) },
        QuickRule(Res.string.starbattle_rule_3_title) { PlacementRegionPicture(StarBattleQuickRuleMarker) },
        QuickRule(Res.string.starbattle_rule_4_title) { PlacementNoTouchPicture(StarBattleQuickRuleMarker) },
    ),
    steps = listOf(
        QuickStep(Res.string.starbattle_quickstep_1_title, Res.string.starbattle_quickstep_1_body) {
            PlacementRegionPicture(StarBattleQuickRuleMarker)
        },
        QuickStep(Res.string.starbattle_rule_4_title, Res.string.starbattle_quickstep_2_body) {
            PlacementNoTouchPicture(StarBattleQuickRuleMarker)
        },
    ),
)

private val StarBattleQuickRuleMarker: PlacementMarker = { modifier -> StarBattleStarIcon(modifier) }
