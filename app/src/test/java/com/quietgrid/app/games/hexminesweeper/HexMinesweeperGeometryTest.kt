package com.quietgrid.app.games.hexminesweeper

import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

class HexMinesweeperGeometryTest {

    private val layout = HexMinesweeperLayout(rows = 4, cols = 4, radius = 10f)

    @Test
    fun `odd rows sit half a cell to the right of even rows`() {
        assertEquals(layout.centerX(0, 0) + layout.cellWidth / 2f, layout.centerX(1, 0), 0.001f)
        assertEquals(layout.centerX(0, 0), layout.centerX(2, 0), 0.001f)
    }

    @Test
    fun `rows are one and a half radii apart`() {
        assertEquals(10f, layout.centerY(0), 0.001f)
        assertEquals(25f, layout.centerY(1), 0.001f)
    }

    @Test
    fun `a tap on a cell centre finds that cell`() {
        for (row in 0 until 4) for (col in 0 until 4) {
            assertEquals(row to col, layout.cellAt(layout.centerX(row, col), layout.centerY(row)), "cell $row,$col")
        }
    }

    @Test
    fun `a tap near the top corner of a cell still finds that cell`() {
        assertEquals(1 to 1, layout.cellAt(layout.centerX(1, 1), layout.centerY(1) - 8.5f))
    }

    @Test
    fun `a tap in the notch left of an odd row finds no cell`() {
        assertNull(layout.cellAt(1f, layout.centerY(1)))
    }

    @Test
    fun `a tap right of the board finds no cell`() {
        assertNull(layout.cellAt(layout.width + 5f, layout.centerY(0)))
    }

    @Test
    fun `the layout fits the narrower side of the space`() {
        val fitted = hexMinesweeperLayout(rows = 4, cols = 4, maxWidth = 1000f, maxHeight = 130f)

        assertEquals(130f, fitted.height, 0.01f)
    }

    @Test
    fun `the aspect ratio matches the laid out board`() {
        assertEquals(layout.width / layout.height, hexMinesweeperAspectRatio(4, 4), 0.0001f)
    }
}
