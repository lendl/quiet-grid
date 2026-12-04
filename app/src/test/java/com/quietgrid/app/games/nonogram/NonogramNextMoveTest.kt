package com.quietgrid.app.games.nonogram

import com.quietgrid.engine.nonogram.NonogramGrid
import com.quietgrid.engine.nonogram.NonogramTechnique
import com.quietgrid.engine.nonogram.buildNonogramClues
import com.quietgrid.engine.nonogram.findNonogramStep
import kotlin.random.Random
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Assert.assertEquals
import org.junit.Test

class NonogramNextMoveTest {

    @Test
    fun `a single blank cell whose clue can only be filled yields an overlap-fill hint`() {
        val puzzle = NonogramPuzzle(id = "p", difficulty = "easy", rows = 1, cols = 1, rowClues = listOf(listOf(1)), colClues = listOf(listOf(1)))
        val board = listOf(listOf(null))

        val progress = assertIs<NonogramProgressHint>(getNonogramNextMoveHint(puzzle, board, listOf(listOf(true))))

        assertEquals(NonogramHintKind.OVERLAP_FILL, progress.kind)
        assertEquals(listOf(NonogramNextMoveTarget(0, 0, 1)), progress.targetCells)
    }

    @Test
    fun `a row with more filled cells than its clue allows is flagged invalid`() {
        val puzzle = NonogramPuzzle(id = "p", difficulty = "easy", rows = 1, cols = 2, rowClues = listOf(listOf(1)), colClues = listOf(listOf(1), listOf(1)))
        val board = listOf(listOf(1, 1))

        val hint = assertIs<NonogramInvalidBoardHint>(getNonogramNextMoveHint(puzzle, board, listOf(listOf(true, false))))

        assertEquals("row", hint.lineOrientation)
        assertEquals(0, hint.lineIndex)
    }

    @Test
    fun `a fully solved puzzle has no remaining hint`() {
        val puzzle = NonogramPuzzle(id = "p", difficulty = "easy", rows = 1, cols = 1, rowClues = listOf(listOf(1)), colClues = listOf(listOf(1)))
        val board = listOf(listOf(1))

        assertNull(getNonogramNextMoveHint(puzzle, board, listOf(listOf(true))))
    }

    @Test
    fun `a board where only a what-if settles a cell gets a contradiction hint that matches the solution`() {
        val solution = listOf(
            listOf(false, false, true, true, false),
            listOf(false, false, true, true, false),
            listOf(true, true, false, false, false),
            listOf(true, true, false, false, true),
            listOf(true, false, true, false, false),
            listOf(true, true, false, false, false),
            listOf(false, true, false, true, true),
            listOf(false, true, false, false, true),
            listOf(false, false, false, true, true),
            listOf(true, false, true, false, false),
        )
        val puzzle = NonogramPuzzle(
            id = "p",
            difficulty = "expert",
            rows = 10,
            cols = 5,
            rowClues = solution.map(::buildNonogramClues),
            colClues = (0 until 5).map { c -> buildNonogramClues(solution.map { it[c] }) },
        )
        var board: NonogramGrid = List(10) { List<Int?>(5) { null } }
        while (true) {
            val step = assertNotNull(findNonogramStep(board, puzzle.rowClues, puzzle.colClues))
            if (step.technique == NonogramTechnique.CONTRADICTION) break
            board = board.mapIndexed { r, row -> row.mapIndexed { c, v -> step.deductions.firstOrNull { it.row == r && it.col == c }?.value ?: v } }
        }

        val hint = assertIs<NonogramContradictionHint>(getNonogramNextMoveHint(puzzle, board, solution))

        val target = hint.targetCells.single()
        assertEquals(if (solution[target.row][target.col]) 1 else 0, target.value)
    }

    @Test
    fun `a board where line logic stalls reveals an open cell from the solution`() {
        val solution = listOf(listOf(true, false), listOf(false, true))
        val ones = listOf(listOf(1), listOf(1))
        val puzzle = NonogramPuzzle(id = "p", difficulty = "easy", rows = 2, cols = 2, rowClues = ones, colClues = ones)
        val empty: NonogramGrid = List(2) { List<Int?>(2) { null } }

        val reveal = assertIs<NonogramRevealFromSolution>(getNonogramNextMoveHint(puzzle, empty, solution, Random(1)))

        val target = reveal.targetCells.single()
        assertEquals(if (solution[target.row][target.col]) 1 else 0, target.value)
    }
}
