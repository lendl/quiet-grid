package com.quietgrid.app.games.minesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_difficulty_desc_easy
import com.quietgrid.shared.resources.minesweeper_difficulty_desc_expert
import com.quietgrid.shared.resources.minesweeper_difficulty_desc_hard
import com.quietgrid.shared.resources.minesweeper_difficulty_desc_medium
import com.quietgrid.shared.resources.minesweeper_endless_rules_bullet_1
import com.quietgrid.shared.resources.minesweeper_endless_rules_bullet_2
import com.quietgrid.shared.resources.minesweeper_endless_rules_bullet_3
import com.quietgrid.shared.resources.minesweeper_endless_rules_goal
import com.quietgrid.shared.resources.minesweeper_endless_rules_hook
import com.quietgrid.shared.resources.minesweeper_how_to_play_chord
import com.quietgrid.shared.resources.minesweeper_quickstart_bullet_1
import com.quietgrid.shared.resources.minesweeper_quickstart_bullet_2
import com.quietgrid.shared.resources.minesweeper_quickstart_bullet_3
import com.quietgrid.shared.resources.minesweeper_quickstart_goal
import com.quietgrid.shared.resources.minesweeper_quickstart_hook
import com.quietgrid.shared.resources.minesweeper_quickstep_1_body
import com.quietgrid.shared.resources.minesweeper_quickstep_2_body
import com.quietgrid.shared.resources.minesweeper_quickstep_2_title
import com.quietgrid.shared.resources.minesweeper_rule_1_title
import com.quietgrid.shared.resources.minesweeper_rule_2_title
import com.quietgrid.shared.resources.minesweeper_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun minesweeperDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.minesweeper_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.minesweeper_difficulty_desc_medium
    Difficulty.HARD -> Res.string.minesweeper_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.minesweeper_difficulty_desc_expert
}

val MinesweeperQuickStart = QuickStartContent(
    goalRes = Res.string.minesweeper_quickstart_goal,
    bulletRes = listOf(
        Res.string.minesweeper_quickstart_bullet_1,
        Res.string.minesweeper_quickstart_bullet_2,
        Res.string.minesweeper_quickstart_bullet_3,
    ),
    hookRes = Res.string.minesweeper_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.minesweeper_rule_1_title) { MinesweeperRevealPicture() },
        QuickRule(Res.string.minesweeper_rule_2_title) { MinesweeperNumbersPicture() },
        QuickRule(Res.string.minesweeper_rule_3_title) { MinesweeperFlagPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.minesweeper_rule_2_title, Res.string.minesweeper_quickstep_1_body) { MinesweeperNumbersPicture() },
        QuickStep(Res.string.minesweeper_quickstep_2_title, Res.string.minesweeper_quickstep_2_body) { MinesweeperFlagPicture() },
    ),
)

val MinesweeperEndlessQuickStart = QuickStartContent(
    goalRes = Res.string.minesweeper_endless_rules_goal,
    bulletRes = listOf(
        Res.string.minesweeper_endless_rules_bullet_1,
        Res.string.minesweeper_endless_rules_bullet_2,
        Res.string.minesweeper_endless_rules_bullet_3,
        Res.string.minesweeper_how_to_play_chord,
    ),
    hookRes = Res.string.minesweeper_endless_rules_hook,
    steps = emptyList(),
)
