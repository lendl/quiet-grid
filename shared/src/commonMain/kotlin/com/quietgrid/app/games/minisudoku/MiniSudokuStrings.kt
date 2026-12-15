package com.quietgrid.app.games.minisudoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.games.sudoku.SudokuBoxRulePicture
import com.quietgrid.app.games.sudoku.SudokuColumnRulePicture
import com.quietgrid.app.games.sudoku.SudokuRowRulePicture
import com.quietgrid.app.games.sudoku.SudokuUnitsPicture
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minisudoku_difficulty_desc_easy
import com.quietgrid.shared.resources.minisudoku_difficulty_desc_expert
import com.quietgrid.shared.resources.minisudoku_difficulty_desc_hard
import com.quietgrid.shared.resources.minisudoku_difficulty_desc_medium
import com.quietgrid.shared.resources.minisudoku_quickstart_bullet_1
import com.quietgrid.shared.resources.minisudoku_quickstart_bullet_2
import com.quietgrid.shared.resources.minisudoku_quickstart_goal
import com.quietgrid.shared.resources.minisudoku_quickstart_hook
import com.quietgrid.shared.resources.minisudoku_quickstep_1_body
import com.quietgrid.shared.resources.sudoku_quickrule_box
import com.quietgrid.shared.resources.sudoku_quickrule_column
import com.quietgrid.shared.resources.sudoku_quickrule_row
import com.quietgrid.shared.resources.sudoku_quickstep_1_title
import org.jetbrains.compose.resources.StringResource

fun miniSudokuDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.minisudoku_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.minisudoku_difficulty_desc_medium
    Difficulty.HARD -> Res.string.minisudoku_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.minisudoku_difficulty_desc_expert
}

val MiniSudokuQuickStart = QuickStartContent(
    goalRes = Res.string.minisudoku_quickstart_goal,
    bulletRes = listOf(Res.string.minisudoku_quickstart_bullet_1, Res.string.minisudoku_quickstart_bullet_2),
    hookRes = Res.string.minisudoku_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.sudoku_quickrule_row) { SudokuRowRulePicture(first = 2, middle = 4) },
        QuickRule(Res.string.sudoku_quickrule_column) { SudokuColumnRulePicture(first = 3, middle = 1) },
        QuickRule(Res.string.sudoku_quickrule_box) { SudokuBoxRulePicture(boxRows = 2, boxCols = 3, digit = 5) },
    ),
    steps = listOf(
        QuickStep(Res.string.sudoku_quickstep_1_title, Res.string.minisudoku_quickstep_1_body) {
            SudokuUnitsPicture(gridSize = 6, boxRows = 2, boxCols = 3)
        },
    ),
)
