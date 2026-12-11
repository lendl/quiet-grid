package com.quietgrid.app.games.nonogram

import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class NonogramTryItTest {

    private fun fill(session: NonogramSession, cells: List<Pair<Int, Int>>): NonogramSession =
        assertNotNull(applyNonogramPaint(session, cells, 1))

    @Test
    fun `filling the top row moves to the middle column`() {
        val session = fill(nonogramTryItStart(), listOf(0 to 0, 0 to 1, 0 to 2))

        assertEquals(NONOGRAM_TRY_IT_STEPS[1], nonogramTryItCurrentStep(session))
    }

    @Test
    fun `filling the solution cells solves the picture`() {
        val start = nonogramTryItStart()
        val cells = start.solution.indices.flatMap { r -> start.solution[r].indices.filter { start.solution[r][it] }.map { r to it } }
        val session = fill(start, cells)

        assertTrue(isNonogramSolved(session.board, session.solution))
        assertNull(nonogramTryItCurrentStep(session))
    }
}
