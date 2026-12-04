package com.quietgrid.app.games.whodidit

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.whodidit.WhoDidItCellChange
import com.quietgrid.engine.whodidit.WhoDidItMark
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.whodidit.WhoDidItRef
import com.quietgrid.engine.whodidit.WhoDidItSource
import com.quietgrid.engine.whodidit.WhoDidItStep
import com.quietgrid.engine.whodidit.WhoDidItTechnique
import com.quietgrid.engine.whodidit.paired
import com.quietgrid.engine.whodidit.solveWhoDidIt
import com.quietgrid.engine.whodidit.toSpec
import com.quietgrid.engine.whodidit.whoDidItCategoryPairs
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

private fun isPairedCell(puzzle: WhoDidItPuzzleEntry, block: Int, row: Int, col: Int): Boolean {
    val (rowCategory, colCategory) = whoDidItCategoryPairs(puzzle.categories.size)[block]
    return puzzle.paired(WhoDidItRef(rowCategory, row), WhoDidItRef(colCategory, col))
}

private val LIAR_TECHNIQUES = setOf(WhoDidItTechnique.STATEMENT_CHECK, WhoDidItTechnique.LIAR_HYPOTHESIS)

private fun sessionAfter(puzzle: WhoDidItPuzzleEntry, steps: List<WhoDidItStep>): WhoDidItSession {
    val marks = steps.flatMap { it.changes }.associate { change ->
        whoDidItCellFor(puzzle.categories.size, change.a, change.b) to
            if (change.mark == WhoDidItMark.YES) WhoDidItCellMark.O else WhoDidItCellMark.X
    }
    val fresh = createWhoDidItSession(puzzle)
    return fresh.copy(
        blocks = fresh.blocks.mapIndexed { b, block ->
            block.mapIndexed { r, row -> row.mapIndexed { c, mark -> marks[Triple(b, r, c)] ?: mark } }
        },
    )
}

private fun solvedSession(puzzle: WhoDidItPuzzleEntry): WhoDidItSession {
    val fresh = createWhoDidItSession(puzzle)
    val blocks = fresh.blocks.mapIndexed { b, block ->
        block.mapIndexed { r, row ->
            row.mapIndexed { c, _ -> if (isPairedCell(puzzle, b, r, c)) WhoDidItCellMark.O else WhoDidItCellMark.EMPTY }
        }
    }
    return fresh.copy(blocks = blocks)
}

private fun WhoDidItSession.withMark(b: Int, r: Int, c: Int, mark: WhoDidItCellMark): WhoDidItSession =
    copy(
        blocks = blocks.mapIndexed { bi, block ->
            if (bi != b) block else block.mapIndexed { ri, row ->
                if (ri != r) row else row.mapIndexed { ci, existing -> if (ci == c) mark else existing }
            }
        },
    )

class WhoDidItHintTest {
    @Test
    fun `hint on a fresh board returns a step with changes`() {
        val hint = computeWhoDidItHint(createWhoDidItSession(whoDidItSample("easy")))

        assertTrue(assertNotNull(hint.step).changes.isNotEmpty())
        assertFalse(hint.hasWrongMarks)
    }

    @Test
    fun `a wrong mark is reported while the hint still offers a step`() {
        val puzzle = whoDidItSample("easy")
        val wrongCol = (0 until puzzle.size).first { !isPairedCell(puzzle, 0, 0, it) }

        val hint = computeWhoDidItHint(createWhoDidItSession(puzzle).withMark(0, 0, wrongCol, WhoDidItCellMark.O))

        assertTrue(hint.hasWrongMarks)
        assertTrue(assertNotNull(hint.step).changes.isNotEmpty())
    }

    @Test
    fun `hint on a solved board returns a null step`() {
        val session = solvedSession(whoDidItSample("easy"))

        val hint = computeWhoDidItHint(session)

        assertNull(hint.step)
        assertFalse(hint.hasWrongMarks)
    }

    @Test
    fun `the first hint on every tier agrees with the solution`() {
        for (difficulty in Difficulty.entries) {
            val puzzle = whoDidItSample(difficulty.key)
            val step = assertNotNull(computeWhoDidItHint(createWhoDidItSession(puzzle)).step, puzzle.id)
            step.changes.forEach { change ->
                val (block, row, col) = whoDidItCellFor(puzzle.categories.size, change.a, change.b)
                assertEquals(puzzle.id, isPairedCell(puzzle, block, row, col), change.mark == WhoDidItMark.YES)
            }
        }
    }

    @Test
    fun `expert hint at a liar deduction leads with the statement technique before the cell step`() {
        val puzzle = whoDidItSample("expert")
        val steps = solveWhoDidIt(puzzle.toSpec()).steps
        val liarIndex = steps.indexOfFirst { it.technique in LIAR_TECHNIQUES }
        val session = sessionAfter(puzzle, steps.take(liarIndex))

        val hint = computeWhoDidItHint(session)

        val lead = assertNotNull(hint.lead)
        assertTrue(lead.technique in LIAR_TECHNIQUES)
        assertTrue(lead.sources.all { it is WhoDidItSource.Statement })
        assertTrue(lead.changes.isEmpty())
        assertTrue(assertNotNull(hint.step).changes.isNotEmpty())
    }

    @Test
    fun `a fresh easy hint has no lead`() {
        assertNull(computeWhoDidItHint(createWhoDidItSession(whoDidItSample("easy"))).lead)
    }

    @Test
    fun `hint cells map yes changes to O and no changes to X in grid coordinates`() {
        val step = WhoDidItStep(
            WhoDidItTechnique.CLUE_DIRECT,
            changes = listOf(
                WhoDidItCellChange(WhoDidItRef(0, 1), WhoDidItRef(2, 0), WhoDidItMark.YES),
                WhoDidItCellChange(WhoDidItRef(1, 2), WhoDidItRef(2, 1), WhoDidItMark.NO),
            ),
        )

        assertEquals(
            mapOf(
                whoDidItCellFor(3, WhoDidItRef(0, 1), WhoDidItRef(2, 0)) to WhoDidItCellMark.O,
                whoDidItCellFor(3, WhoDidItRef(1, 2), WhoDidItRef(2, 1)) to WhoDidItCellMark.X,
            ),
            whoDidItHintCells(3, step),
        )
    }

    @Test
    fun `no step means no hint cells`() {
        assertEquals(emptyMap<Triple<Int, Int, Int>, WhoDidItCellMark>(), whoDidItHintCells(3, null))
    }

    @Test
    fun `hint mark is the shared mark of every change or null when mixed`() {
        val yes = WhoDidItCellChange(WhoDidItRef(0, 0), WhoDidItRef(1, 0), WhoDidItMark.YES)
        val no = WhoDidItCellChange(WhoDidItRef(0, 1), WhoDidItRef(1, 0), WhoDidItMark.NO)

        assertEquals(WhoDidItMark.YES, whoDidItHintMark(WhoDidItStep(WhoDidItTechnique.SINGLE, changes = listOf(yes))))
        assertEquals(WhoDidItMark.NO, whoDidItHintMark(WhoDidItStep(WhoDidItTechnique.SINGLE, changes = listOf(no, no.copy(a = WhoDidItRef(0, 2))))))
        assertNull(whoDidItHintMark(WhoDidItStep(WhoDidItTechnique.SINGLE, changes = listOf(yes, no))))
        assertNull(whoDidItHintMark(WhoDidItStep(WhoDidItTechnique.SINGLE)))
    }
}
