package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CryptarithmOperator
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.toStringDigits

data class CryptarithmTierShape(
    val lines: IntRange,
    val letters: IntRange,
    val maxWordLength: Int,
    val operators: Set<CryptarithmOperator>,
    val roots: Boolean,
    val brackets: Boolean,
    val gridSize: Int?,
    val givens: Int,
)

private val PLUS_MINUS = setOf(CryptarithmOperator.PLUS, CryptarithmOperator.MINUS)
private val RING = PLUS_MINUS + CryptarithmOperator.TIMES
private val ARITHMETIC = RING + CryptarithmOperator.DIVIDE

fun cryptarithmTierShape(difficulty: Difficulty, layout: String): CryptarithmTierShape {
    val grid = layout == CRYPTARITHM_LAYOUT_GRID
    return when (difficulty) {
        Difficulty.EASY -> CryptarithmTierShape(2..3, 5..6, 2, PLUS_MINUS, roots = false, brackets = false, gridSize = null, givens = 2)
        Difficulty.MEDIUM -> CryptarithmTierShape(
            3..4, 4..7, 2, if (grid) PLUS_MINUS else RING, roots = false, brackets = false, gridSize = if (grid) 2 else null, givens = 1,
        )
        Difficulty.HARD -> CryptarithmTierShape(4..5, 5..9, 3, ARITHMETIC, roots = false, brackets = !grid, gridSize = if (grid) 3 else null, givens = 0)
        Difficulty.EXPERT -> CryptarithmTierShape(
            4..6, 6..10, 3, ARITHMETIC + CryptarithmOperator.POWER, roots = !grid, brackets = !grid, gridSize = if (grid) 3 else null, givens = 0,
        )
    }
}

data class CryptarithmDraft(
    val layout: String,
    val lines: List<String>,
    val grid: List<List<String>>,
    val answer: Map<Char, Int>,
    val givens: Map<Char, Int>,
) {
    val usedLetters: Set<Char>
        get() = (lines + grid.flatten()).flatMapTo(HashSet()) { text -> text.filter { it.isUpperCase() }.toList() }

    fun toEntry(id: String, difficulty: Difficulty): CryptarithmPuzzleEntry = CryptarithmPuzzleEntry(
        id = id,
        difficulty = difficulty.key,
        layout = layout,
        lines = lines,
        grid = grid,
        givens = givens.toStringDigits(),
        solution = answer.toStringDigits(),
    )
}
