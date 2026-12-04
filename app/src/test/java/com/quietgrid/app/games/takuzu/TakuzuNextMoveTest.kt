package com.quietgrid.app.games.takuzu

import com.quietgrid.engine.takuzu.TakuzuGrid
import kotlin.random.Random
import kotlin.test.assertIs
import org.junit.Assert.assertEquals
import org.junit.Test

private val DUMMY_SOLUTION: TakuzuGrid = listOf(
    listOf(0, 1, 0, 1),
    listOf(1, 0, 1, 0),
    listOf(0, 1, 1, 0),
    listOf(1, 0, 0, 1),
)

class TakuzuNextMoveTest {

    @Test
    fun `three consecutive equal cells in a row is a triple-mismatch repair hint`() {
        val board = listOf(
            listOf(0, 0, 0, null),
            listOf(1, 0, 1, 0),
            listOf(0, 1, 0, 1),
            listOf(1, 0, 1, 0),
        )

        val repair = assertIs<TakuzuNextMoveHint.AvoidTriosRepair>(getTakuzuNextMoveHint(board, DUMMY_SOLUTION))

        assertEquals(TakuzuLineKind.ROW, repair.lineKind)
        assertEquals(0, repair.lineIndex)
        assertEquals(0, repair.repeatedValue)
    }

    @Test
    fun `more than half a row filled with the same value is a balance-mismatch repair hint`() {
        val board = listOf(
            listOf(0, 1, 0, 0),
            listOf(1, 0, 1, 0),
            listOf(0, 1, 0, 1),
            listOf(1, 0, 1, 0),
        )

        val repair = assertIs<TakuzuNextMoveHint.CompleteLinesRepair>(getTakuzuNextMoveHint(board, DUMMY_SOLUTION))

        assertEquals(TakuzuLineKind.ROW, repair.lineKind)
        assertEquals(0, repair.lineIndex)
        assertEquals(0, repair.filledValue)
        assertEquals(3, repair.filledCount)
    }

    @Test
    fun `two identical completed rows is a duplicate-mismatch repair hint`() {
        val board = listOf(
            listOf(0, 1, 0, 1),
            listOf(null, null, null, null),
            listOf(0, 1, 0, 1),
            listOf(null, null, null, null),
        )

        val repair = assertIs<TakuzuNextMoveHint.EliminateFilledLinesRepair>(getTakuzuNextMoveHint(board, DUMMY_SOLUTION))

        assertEquals(TakuzuLineKind.ROW, repair.lineKind)
        assertEquals(0, repair.firstLineIndex)
        assertEquals(2, repair.secondLineIndex)
    }

    @Test
    fun `a pair of equal cells forcing the next one is a find-pairs progress hint`() {
        val board = listOf(
            listOf(0, 0, null, null),
            listOf(1, 0, 1, 0),
            listOf(1, 1, 0, 0),
            listOf(0, 1, 0, 1),
        )

        val hint = assertIs<TakuzuNextMoveHint.FindPairs>(getTakuzuNextMoveHint(board, DUMMY_SOLUTION))

        assertEquals(TakuzuLineKind.ROW, hint.lineKind)
        assertEquals(0, hint.lineIndex)
    }

    @Test
    fun `a fully solved valid board is paused with no hint`() {
        assertEquals(TakuzuNextMoveHint.Paused, getTakuzuNextMoveHint(DUMMY_SOLUTION, DUMMY_SOLUTION))
    }

    @Test
    fun `a board where every cheap technique stalls reveals an empty cell from the solution`() {
        val empty: TakuzuGrid = List(4) { List(4) { null } }

        val reveal = assertIs<TakuzuNextMoveHint.RevealFromSolution>(getTakuzuNextMoveHint(empty, DUMMY_SOLUTION, Random(1)))

        assertEquals(DUMMY_SOLUTION[reveal.row][reveal.col], reveal.value)
    }
}
