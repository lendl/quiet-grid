package com.quietgrid.engine.nonogram

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val SOLUTION = listOf(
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
private val ROW_CLUES = SOLUTION.map(::buildNonogramClues)
private val COL_CLUES = (0 until 5).map { c -> buildNonogramClues(SOLUTION.map { it[c] }) }

private fun boardBeforeFirstContradiction(): Pair<NonogramGrid, NonogramStep> {
    var board: NonogramGrid = List(10) { List<Int?>(5) { null } }
    while (true) {
        val step = assertNotNull(findNonogramStep(board, ROW_CLUES, COL_CLUES))
        if (step.technique == NonogramTechnique.CONTRADICTION) return board to step
        board = board.mapIndexed { r, row -> row.mapIndexed { c, v -> step.deductions.firstOrNull { it.row == r && it.col == c }?.value ?: v } }
    }
}

private fun guessOf(step: NonogramStep): NonogramDeduction {
    val deduction = step.deductions.single()
    return NonogramDeduction(deduction.row, deduction.col, 1 - deduction.value)
}

private fun chainHolds(board: NonogramGrid, tried: NonogramDeduction, links: List<NonogramWhatIfLink>, broken: NonogramLine): Boolean {
    val clues = NonogramClues(ROW_CLUES, COL_CLUES)
    val trial = NonogramWorkBoard.of(board)
    trial[tried.row, tried.col] = tried.value
    for (link in links) {
        val solution = solveNonogramLine(trial.line(link.line), clues.blocks(link.line)) ?: return false
        for (cell in link.cells) {
            val position = if (link.line.isRow) cell.col else cell.row
            val forced = when {
                !solution.canEmpty[position] -> FILLED
                !solution.canFill[position] -> EMPTY
                else -> return false
            }
            if (forced != cell.value) return false
        }
        link.cells.forEach { trial[it.row, it.col] = it.value }
    }
    return solveNonogramLine(trial.line(broken), clues.blocks(broken)) == null
}

class NonogramWhatIfTest {

    @Test
    fun `each link is forced by the cells before it and the chain ends on a line that cannot fit`() {
        val (board, step) = boardBeforeFirstContradiction()

        val whatIf = assertNotNull(traceNonogramWhatIf(board, ROW_CLUES, COL_CLUES, guessOf(step)))

        assertTrue(chainHolds(board, whatIf.tried, whatIf.links, whatIf.broken))    }

    @Test
    fun `the chain breaks the same line the contradiction step names`() {
        val (board, step) = boardBeforeFirstContradiction()

        val whatIf = assertNotNull(traceNonogramWhatIf(board, ROW_CLUES, COL_CLUES, guessOf(step)))

        assertEquals(step.line, whatIf.broken)
    }

    @Test
    fun `every cell in the chain is needed to reach the broken line`() {
        val (board, step) = boardBeforeFirstContradiction()
        val whatIf = assertNotNull(traceNonogramWhatIf(board, ROW_CLUES, COL_CLUES, guessOf(step)))
        val cells = whatIf.links.flatMap { link -> link.cells.map { link.line to it } }

        cells.indices.forEach { dropped ->
            val links = cells.filterIndexed { i, _ -> i != dropped }.map { (line, cell) -> NonogramWhatIfLink(line, listOf(cell)) }
            assertFalse(chainHolds(board, whatIf.tried, links, whatIf.broken), "chain still holds without cell $dropped")
        }
    }

    @Test
    fun `a guess that matches the solution has no what-if chain`() {
        val (board, step) = boardBeforeFirstContradiction()

        assertNull(traceNonogramWhatIf(board, ROW_CLUES, COL_CLUES, step.deductions.single()))
    }
}
