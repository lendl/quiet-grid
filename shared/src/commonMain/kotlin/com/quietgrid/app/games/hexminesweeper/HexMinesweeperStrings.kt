package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.hexminesweeper_difficulty_desc_easy
import com.quietgrid.shared.resources.hexminesweeper_difficulty_desc_expert
import com.quietgrid.shared.resources.hexminesweeper_difficulty_desc_hard
import com.quietgrid.shared.resources.hexminesweeper_difficulty_desc_medium
import com.quietgrid.shared.resources.hexminesweeper_quickstart_bullet_2
import com.quietgrid.shared.resources.hexminesweeper_quickstep_1_body
import com.quietgrid.shared.resources.minesweeper_quickstart_bullet_1
import com.quietgrid.shared.resources.minesweeper_quickstart_bullet_3
import com.quietgrid.shared.resources.minesweeper_quickstart_goal
import com.quietgrid.shared.resources.minesweeper_quickstart_hook
import com.quietgrid.shared.resources.minesweeper_quickstep_2_body
import com.quietgrid.shared.resources.minesweeper_quickstep_2_title
import com.quietgrid.shared.resources.minesweeper_rule_1_title
import com.quietgrid.shared.resources.minesweeper_rule_2_title
import com.quietgrid.shared.resources.minesweeper_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun hexMinesweeperDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.hexminesweeper_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.hexminesweeper_difficulty_desc_medium
    Difficulty.HARD -> Res.string.hexminesweeper_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.hexminesweeper_difficulty_desc_expert
}

val HexMinesweeperQuickStart = QuickStartContent(
    goalRes = Res.string.minesweeper_quickstart_goal,
    bulletRes = listOf(
        Res.string.minesweeper_quickstart_bullet_1,
        Res.string.hexminesweeper_quickstart_bullet_2,
        Res.string.minesweeper_quickstart_bullet_3,
    ),
    hookRes = Res.string.minesweeper_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.minesweeper_rule_1_title) { HexMinesweeperRevealPicture() },
        QuickRule(Res.string.minesweeper_rule_2_title) { HexMinesweeperNumbersPicture() },
        QuickRule(Res.string.minesweeper_rule_3_title) { HexMinesweeperFlagPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.minesweeper_rule_2_title, Res.string.hexminesweeper_quickstep_1_body) { HexMinesweeperNumbersPicture() },
        QuickStep(Res.string.minesweeper_quickstep_2_title, Res.string.minesweeper_quickstep_2_body) { HexMinesweeperFlagPicture() },
    ),
)
