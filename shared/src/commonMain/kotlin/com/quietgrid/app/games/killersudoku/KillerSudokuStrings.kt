package com.quietgrid.app.games.killersudoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.killersudoku_difficulty_desc_easy
import com.quietgrid.shared.resources.killersudoku_difficulty_desc_expert
import com.quietgrid.shared.resources.killersudoku_difficulty_desc_hard
import com.quietgrid.shared.resources.killersudoku_difficulty_desc_medium
import com.quietgrid.shared.resources.killersudoku_quickstart_bullet_1
import com.quietgrid.shared.resources.killersudoku_quickstart_bullet_2
import com.quietgrid.shared.resources.killersudoku_quickstart_goal
import com.quietgrid.shared.resources.killersudoku_quickstart_hook
import com.quietgrid.shared.resources.killersudoku_quickstep_1_body
import com.quietgrid.shared.resources.killersudoku_quickstep_1_title
import com.quietgrid.shared.resources.killersudoku_quickstep_2_body
import com.quietgrid.shared.resources.killersudoku_quickstep_2_title
import com.quietgrid.shared.resources.killersudoku_rule_1_title
import com.quietgrid.shared.resources.killersudoku_rule_2_title
import com.quietgrid.shared.resources.killersudoku_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun killerSudokuDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.killersudoku_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.killersudoku_difficulty_desc_medium
    Difficulty.HARD -> Res.string.killersudoku_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.killersudoku_difficulty_desc_expert
}

val KillerSudokuQuickStart = QuickStartContent(
    goalRes = Res.string.killersudoku_quickstart_goal,
    bulletRes = listOf(Res.string.killersudoku_quickstart_bullet_1, Res.string.killersudoku_quickstart_bullet_2),
    hookRes = Res.string.killersudoku_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.killersudoku_rule_1_title) { KillerClassicRulesPicture() },
        QuickRule(Res.string.killersudoku_rule_2_title) { KillerCageSumPicture() },
        QuickRule(Res.string.killersudoku_rule_3_title) { KillerCageRepeatPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.killersudoku_quickstep_1_title, Res.string.killersudoku_quickstep_1_body) { KillerClassicRulesPicture() },
        QuickStep(Res.string.killersudoku_quickstep_2_title, Res.string.killersudoku_quickstep_2_body) { KillerCageSumPicture() },
    ),
)
