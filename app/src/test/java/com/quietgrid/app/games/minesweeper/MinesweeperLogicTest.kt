package com.quietgrid.app.games.minesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import com.quietgrid.app.ui.minesweeper.minesweeperPressFlags
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class MinesweeperLogicTest {

    @Test
    fun `createMinesweeperSession seeds an ungenerated board sized for the difficulty`() {
        val session = createMinesweeperSession(Difficulty.EASY)

        assertEquals(12, session.puzzle.rows)
        assertEquals(11, session.puzzle.cols)
        assertEquals(16, session.puzzle.mines)
        assertFalse(session.board.generated)
        assertEquals(MinesweeperStatus.PLAYING, session.board.status)
        assertTrue(session.board.cells.all { row -> row.all { it.state == MinesweeperCellState.HIDDEN } })
    }

    @Test
    fun `minesweeperScore is at its ceiling at zero seconds and floors out for very slow times`() {
        val instant = minesweeperScore(Difficulty.EASY, timeSeconds = 0)
        val verySlow = minesweeperScore(Difficulty.EASY, timeSeconds = 10_000)

        assertEquals(10_000, instant)
        assertEquals(1_000, verySlow)
    }

    @Test
    fun `minesweeperScore decreases as time increases`() {
        val early = minesweeperScore(Difficulty.MEDIUM, timeSeconds = 10)
        val later = minesweeperScore(Difficulty.MEDIUM, timeSeconds = 200)

        assertTrue(early > later)
    }

    @Test
    fun `the board shape is the grid's columns over its rows`() {
        val expert = createMinesweeperPuzzle(Difficulty.EXPERT)

        assertEquals(11f / 18f, minesweeperBoardAspectRatio(expert), 0.0001f)
    }

    @Test
    fun `hasMeaningfulProgress is false for a fresh ungenerated board`() {
        val session = createMinesweeperSession(Difficulty.EASY)

        assertFalse(minesweeperHasMeaningfulProgress(session))
    }

    @Test
    fun `hasMeaningfulProgress is true once the board has been generated`() {
        val session = createMinesweeperSession(Difficulty.EASY)
        val generated = session.copy(board = session.board.copy(generated = true))

        assertTrue(minesweeperHasMeaningfulProgress(generated))
    }

    @Test
    fun `hasMeaningfulProgress is true once any cell leaves the hidden state`() {
        val session = createMinesweeperSession(Difficulty.EASY)
        val flaggedCells = session.board.cells.mapIndexed { r, row ->
            row.mapIndexed { c, cell -> if (r == 0 && c == 0) cell.copy(state = MinesweeperCellState.FLAGGED) else cell }
        }
        val flagged = session.copy(board = session.board.copy(cells = flaggedCells))

        assertTrue(minesweeperHasMeaningfulProgress(flagged))
    }

    @Test
    fun `in reveal mode a tap on a hidden cell reveals it`() {
        assertFalse(minesweeperPressFlags(MinesweeperInputMode.REVEAL, longPress = false, revealed = false), "tap should reveal")
    }

    @Test
    fun `in reveal mode a long press on a hidden cell flags it`() {
        assertTrue(minesweeperPressFlags(MinesweeperInputMode.REVEAL, longPress = true, revealed = false), "long press should flag")
    }

    @Test
    fun `in flag mode a tap on a hidden cell flags it`() {
        assertTrue(minesweeperPressFlags(MinesweeperInputMode.FLAG, longPress = false, revealed = false), "tap should flag")
    }

    @Test
    fun `in flag mode a long press on a hidden cell reveals it`() {
        assertFalse(minesweeperPressFlags(MinesweeperInputMode.FLAG, longPress = true, revealed = false), "long press should reveal")
    }

    @Test
    fun `in flag mode a tap on a revealed number goes to the reveal path so it can chord`() {
        assertFalse(minesweeperPressFlags(MinesweeperInputMode.FLAG, longPress = false, revealed = true), "tap on a revealed number should chord")
    }
}
