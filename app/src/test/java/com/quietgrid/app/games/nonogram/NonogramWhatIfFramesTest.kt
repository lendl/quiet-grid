package com.quietgrid.app.games.nonogram

import com.quietgrid.engine.nonogram.NonogramDeduction
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.engine.nonogram.NonogramWhatIf
import com.quietgrid.engine.nonogram.NonogramWhatIfLink
import kotlin.test.Test
import kotlin.test.assertEquals

private val PUZZLE = NonogramPuzzle(
    id = "frames",
    difficulty = "expert",
    rows = 3,
    cols = 3,
    rowClues = List(3) { listOf(1) },
    colClues = List(3) { listOf(1) },
)

private val ROW_0 = NonogramLine(isRow = true, index = 0)
private val COL_1 = NonogramLine(isRow = false, index = 1)
private val ROW_2 = NonogramLine(isRow = true, index = 2)

private val WHAT_IF = NonogramWhatIf(
    tried = NonogramDeduction(0, 0, 1),
    links = listOf(
        NonogramWhatIfLink(ROW_0, listOf(NonogramDeduction(0, 1, 0), NonogramDeduction(0, 2, 0))),
        NonogramWhatIfLink(COL_1, listOf(NonogramDeduction(2, 1, 1))),
    ),
    broken = ROW_2,
)

private val HINT = NonogramContradictionHint(
    value = 0,
    evidenceCells = nonogramLineCells(PUZZLE, ROW_2),
    targetCells = listOf(NonogramNextMoveTarget(0, 0, 0)),
    lineOrientation = "row",
    lineIndex = 2,
    whatIf = WHAT_IF,
)

class NonogramWhatIfFramesTest {

    @Test
    fun `a what-if hint runs suppose, one frame per forced line, stuck, then the conclusion`() {
        val frames = (0 until nonogramWhatIfFrameCount(HINT)).map { nonogramWhatIfFrame(HINT, it) }

        assertEquals(
            listOf(
                NonogramWhatIfFrame.Suppose(WHAT_IF.tried),
                NonogramWhatIfFrame.Forced(WHAT_IF.links[0], isFirst = true),
                NonogramWhatIfFrame.Forced(WHAT_IF.links[1], isFirst = false),
                NonogramWhatIfFrame.Stuck(ROW_2),
                NonogramWhatIfFrame.Conclusion(NonogramDeduction(0, 0, 0)),
            ),
            frames,
        )
    }

    @Test
    fun `a hint without a chain has no frames`() {
        assertEquals(0, nonogramWhatIfFrameCount(HINT.copy(whatIf = null)))
    }

    @Test
    fun `the suppose frame outlines the guess and tints its row and column`() {
        val highlight = nonogramWhatIfFrameHighlight(PUZZLE, HINT, 0)

        assertEquals(mapOf((0 to 0) to 1), highlight.targetCells)
        assertEquals(mapOf((0 to 0) to 1), highlight.ghostCells)
        assertEquals(setOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 2 to 0), highlight.evidenceCells)
    }

    @Test
    fun `a forced frame fades every guessed cell so far and outlines only its own line's cells`() {
        val highlight = nonogramWhatIfFrameHighlight(PUZZLE, HINT, 2)

        assertEquals(mapOf((2 to 1) to 1), highlight.targetCells)
        assertEquals(mapOf((0 to 0) to 1, (0 to 1) to 0, (0 to 2) to 0, (2 to 1) to 1), highlight.ghostCells)
        assertEquals(nonogramLineCells(PUZZLE, COL_1).toSet(), highlight.evidenceCells)
    }

    @Test
    fun `the stuck frame tints the broken line and outlines nothing`() {
        val highlight = nonogramWhatIfFrameHighlight(PUZZLE, HINT, 3)

        assertEquals(emptyMap(), highlight.targetCells)
        assertEquals(nonogramLineCells(PUZZLE, ROW_2).toSet(), highlight.evidenceCells)
        assertEquals(4, highlight.ghostCells.size)
    }

    @Test
    fun `the conclusion frame drops the guesses and outlines the cell with its real value`() {
        val highlight = nonogramWhatIfFrameHighlight(PUZZLE, HINT, 4)

        assertEquals(mapOf((0 to 0) to 0), highlight.targetCells)
        assertEquals(emptyMap(), highlight.ghostCells)
    }
}
