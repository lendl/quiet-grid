package com.quietgrid.app.games.blockfill

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_difficulty_desc_easy
import com.quietgrid.shared.resources.blockfill_difficulty_desc_expert
import com.quietgrid.shared.resources.blockfill_difficulty_desc_hard
import com.quietgrid.shared.resources.blockfill_difficulty_desc_medium
import com.quietgrid.shared.resources.blockfill_quickstart_bullet_1
import com.quietgrid.shared.resources.blockfill_quickstart_bullet_2
import com.quietgrid.shared.resources.blockfill_quickstart_bullet_3
import com.quietgrid.shared.resources.blockfill_quickstart_goal
import com.quietgrid.shared.resources.blockfill_quickstart_hook
import com.quietgrid.shared.resources.blockfill_quickstep_1_body
import com.quietgrid.shared.resources.blockfill_quickstep_2_body
import com.quietgrid.shared.resources.blockfill_rule_1_title
import com.quietgrid.shared.resources.blockfill_rule_2_title
import com.quietgrid.shared.resources.blockfill_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun blockFillDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.blockfill_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.blockfill_difficulty_desc_medium
    Difficulty.HARD -> Res.string.blockfill_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.blockfill_difficulty_desc_expert
}

val BlockFillQuickStart = QuickStartContent(
    goalRes = Res.string.blockfill_quickstart_goal,
    bulletRes = listOf(
        Res.string.blockfill_quickstart_bullet_1,
        Res.string.blockfill_quickstart_bullet_2,
        Res.string.blockfill_quickstart_bullet_3,
    ),
    hookRes = Res.string.blockfill_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.blockfill_rule_1_title) { BlockFillLinePicture(rows = 1, family = BlockFillShapeFamily.STRAIGHT5) },
        QuickRule(Res.string.blockfill_rule_2_title) { BlockFillPlanAheadPicture() },
        QuickRule(Res.string.blockfill_rule_3_title) { BlockFillLinePicture(rows = 2, family = BlockFillShapeFamily.RECTANGLE, trailing = "×2") },
    ),
    steps = listOf(
        QuickStep(Res.string.blockfill_rule_1_title, Res.string.blockfill_quickstep_1_body) {
            BlockFillLinePicture(rows = 1, family = BlockFillShapeFamily.STRAIGHT5)
        },
        QuickStep(Res.string.blockfill_rule_2_title, Res.string.blockfill_quickstep_2_body) { BlockFillPlanAheadPicture() },
    ),
)
