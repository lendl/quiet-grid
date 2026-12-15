package com.quietgrid.app.games.sudoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.sudoku_difficulty_desc_easy
import com.quietgrid.shared.resources.sudoku_difficulty_desc_expert
import com.quietgrid.shared.resources.sudoku_difficulty_desc_hard
import com.quietgrid.shared.resources.sudoku_difficulty_desc_medium
import com.quietgrid.shared.resources.sudoku_quickrule_box
import com.quietgrid.shared.resources.sudoku_quickrule_column
import com.quietgrid.shared.resources.sudoku_quickrule_row
import com.quietgrid.shared.resources.sudoku_quickstart_bullet_1
import com.quietgrid.shared.resources.sudoku_quickstart_bullet_2
import com.quietgrid.shared.resources.sudoku_quickstart_goal
import com.quietgrid.shared.resources.sudoku_quickstart_hook
import com.quietgrid.shared.resources.sudoku_quickstep_1_body
import com.quietgrid.shared.resources.sudoku_quickstep_1_title
import org.jetbrains.compose.resources.StringResource

fun sudokuDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.sudoku_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.sudoku_difficulty_desc_medium
    Difficulty.HARD -> Res.string.sudoku_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.sudoku_difficulty_desc_expert
}

val SudokuQuickStart = QuickStartContent(
    goalRes = Res.string.sudoku_quickstart_goal,
    bulletRes = listOf(Res.string.sudoku_quickstart_bullet_1, Res.string.sudoku_quickstart_bullet_2),
    hookRes = Res.string.sudoku_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.sudoku_quickrule_row) { SudokuRowRulePicture(first = 3, middle = 8) },
        QuickRule(Res.string.sudoku_quickrule_column) { SudokuColumnRulePicture(first = 6, middle = 1) },
        QuickRule(Res.string.sudoku_quickrule_box) { SudokuBoxRulePicture(boxRows = 3, boxCols = 3, digit = 5) },
    ),
    steps = listOf(
        QuickStep(Res.string.sudoku_quickstep_1_title, Res.string.sudoku_quickstep_1_body) {
            SudokuUnitsPicture(gridSize = 9, boxRows = 3, boxCols = 3)
        },
    ),
)
