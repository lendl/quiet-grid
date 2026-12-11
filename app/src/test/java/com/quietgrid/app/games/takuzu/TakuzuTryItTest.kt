package com.quietgrid.app.games.takuzu

import com.quietgrid.engine.takuzu.countSolutions
import com.quietgrid.engine.takuzu.hasUniqueLines
import com.quietgrid.engine.takuzu.isLegalCell
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class TakuzuTryItTest {

    @Test
    fun `the try-it solution keeps every rule`() {
        val size = TAKUZU_TRY_IT_SOLUTION.size
        val cells = (0 until size).flatMap { r -> (0 until size).map { c -> r to c } }

        assertTrue(cells.all { (r, c) -> isLegalCell(TAKUZU_TRY_IT_SOLUTION, r, c, size) })
        assertTrue(hasUniqueLines(TAKUZU_TRY_IT_SOLUTION.map { line -> line.map { requireNotNull(it) } }))
    }

    @Test
    fun `the try-it board has exactly one solution`() {
        assertEquals(1, countSolutions(takuzuTryItStart()))
    }

    @Test
    fun `the current step stays on its cell until the cell holds the solution value`() {
        val (first, second) = TAKUZU_TRY_IT_STEPS
        val start = takuzuTryItStart()
        val oneTap = takuzuBoardAfterPress(start, first.cell.first, first.cell.second)
        val twoTaps = takuzuBoardAfterPress(oneTap, first.cell.first, first.cell.second)
        val filled = TAKUZU_TRY_IT_SOLUTION

        assertEquals(first, takuzuTryItCurrentStep(start))
        assertEquals(first, takuzuTryItCurrentStep(oneTap))
        assertEquals(second, takuzuTryItCurrentStep(twoTaps))
        assertNull(takuzuTryItCurrentStep(filled))
    }
}
