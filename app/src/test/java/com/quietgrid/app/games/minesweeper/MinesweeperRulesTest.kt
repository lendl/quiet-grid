package com.quietgrid.app.games.minesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.minesweeper.countMinesweeperPairSteps
import com.quietgrid.engine.minesweeper.isMinesweeperSolvableWithoutGuessing
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

private fun cell(isMine: Boolean = false, adjacentMines: Int = 0, state: MinesweeperCellState = MinesweeperCellState.HIDDEN) =
    MinesweeperCell(isMine, adjacentMines, state)

private fun threeByThreeSingleMineBoard(): MinesweeperBoard {
    val cells = List(3) { r -> List(3) { c -> if (r == 0 && c == 0) cell(isMine = true) else cell() } }
        .mapIndexed { r, row -> row.mapIndexed { c, cellValue -> cellValue.copy(adjacentMines = if (r <= 1 && c <= 1 && !(r == 0 && c == 0)) 1 else 0) } }
    return MinesweeperBoard(rows = 3, cols = 3, mines = 1, generated = true, cells = cells, status = MinesweeperStatus.PLAYING)
}

private fun MinesweeperBoard.withStates(vararg states: Pair<Pair<Int, Int>, MinesweeperCellState>): MinesweeperBoard {
    val byCell = states.toMap()
    return copy(cells = cells.mapIndexed { r, row -> row.mapIndexed { c, cellValue -> byCell[r to c]?.let { cellValue.copy(state = it) } ?: cellValue } })
}

private val puzzle = MinesweeperPuzzle(difficulty = Difficulty.EASY.key, profileId = "test", rows = 3, cols = 3, mines = 1)

class MinesweeperRulesTest {

    @Test
    fun `createMinesweeperBoard is ungenerated with every cell hidden and non-mine`() {
        val board = createMinesweeperBoard(puzzle)

        assertEquals(false, board.generated)
        assertTrue(board.cells.all { row -> row.all { it.state == MinesweeperCellState.HIDDEN && !it.isMine } })
    }

    @Test
    fun `revealing an out-of-bounds cell leaves the board unchanged`() {
        val board = threeByThreeSingleMineBoard()

        val result = revealMinesweeperCell(board, puzzle, row = -1, col = 0)

        assertEquals(board, result)
    }

    @Test
    fun `revealing on a board that is not PLAYING is a no-op`() {
        val board = threeByThreeSingleMineBoard().copy(status = MinesweeperStatus.LOST)

        val result = revealMinesweeperCell(board, puzzle, row = 1, col = 1)

        assertEquals(board, result)
    }

    @Test
    fun `revealing a flagged cell does not reveal it`() {
        val flaggedCells = threeByThreeSingleMineBoard().cells.mapIndexed { r, row ->
            row.mapIndexed { c, cellValue -> if (r == 1 && c == 1) cellValue.copy(state = MinesweeperCellState.FLAGGED) else cellValue }
        }
        val board = threeByThreeSingleMineBoard().copy(cells = flaggedCells)

        val result = revealMinesweeperCell(board, puzzle, row = 1, col = 1)

        assertEquals(MinesweeperCellState.FLAGGED, result.cells[1][1].state)
    }

    @Test
    fun `revealing the mine detonates it and reveals every mine as a loss`() {
        val board = threeByThreeSingleMineBoard()

        val result = revealMinesweeperCell(board, puzzle, row = 0, col = 0)

        assertEquals(MinesweeperStatus.LOST, result.status)
        assertEquals(MinesweeperCellState.REVEALED, result.cells[0][0].state)
    }

    @Test
    fun `revealing a zero-adjacent safe cell cascades and wins when only the mine remains hidden`() {
        val board = threeByThreeSingleMineBoard()

        val result = revealMinesweeperCell(board, puzzle, row = 2, col = 2)

        assertEquals(MinesweeperStatus.WON, result.status)
        assertEquals(MinesweeperCellState.HIDDEN, result.cells[0][0].state)
        for (r in 0 until 3) for (c in 0 until 3) {
            if (r == 0 && c == 0) continue
            assertEquals("cell ($r,$c)", MinesweeperCellState.REVEALED, result.cells[r][c].state)
        }
    }

    @Test
    fun `tapping a revealed number whose flags match it opens the other neighbours and can win`() {
        val board = threeByThreeSingleMineBoard().withStates(
            (1 to 1) to MinesweeperCellState.REVEALED,
            (0 to 0) to MinesweeperCellState.FLAGGED,
        )

        val result = revealMinesweeperCell(board, puzzle, row = 1, col = 1)

        assertEquals(MinesweeperStatus.WON, result.status)
        assertEquals(MinesweeperCellState.FLAGGED, result.cells[0][0].state)
        for (r in 0 until 3) for (c in 0 until 3) {
            if (r == 0 && c == 0) continue
            assertEquals("cell ($r,$c)", MinesweeperCellState.REVEALED, result.cells[r][c].state)
        }
    }

    @Test
    fun `chording with a wrong flag opens the mine and loses`() {
        val board = threeByThreeSingleMineBoard().withStates(
            (1 to 1) to MinesweeperCellState.REVEALED,
            (0 to 1) to MinesweeperCellState.FLAGGED,
        )

        val result = chordMinesweeperCell(board, row = 1, col = 1)

        assertEquals(MinesweeperStatus.LOST, result.status)
        assertEquals(MinesweeperCellState.REVEALED, result.cells[0][0].state)
    }

    @Test
    fun `chording a number without enough flags around it does nothing`() {
        val board = threeByThreeSingleMineBoard().withStates((1 to 1) to MinesweeperCellState.REVEALED)

        assertEquals(board, chordMinesweeperCell(board, row = 1, col = 1))
    }

    @Test
    fun `chording a number with too many flags around it does nothing`() {
        val board = threeByThreeSingleMineBoard().withStates(
            (1 to 1) to MinesweeperCellState.REVEALED,
            (0 to 0) to MinesweeperCellState.FLAGGED,
            (0 to 1) to MinesweeperCellState.FLAGGED,
        )

        assertEquals(board, chordMinesweeperCell(board, row = 1, col = 1))
    }

    @Test
    fun `chording a revealed blank cell or a hidden cell does nothing`() {
        val board = threeByThreeSingleMineBoard().withStates(
            (2 to 2) to MinesweeperCellState.REVEALED,
            (0 to 0) to MinesweeperCellState.FLAGGED,
        )

        assertEquals(board, chordMinesweeperCell(board, row = 2, col = 2))
        assertEquals(board, chordMinesweeperCell(board, row = 1, col = 1))
    }

    @Test
    fun `chording on a board that is not PLAYING is a no-op`() {
        val board = threeByThreeSingleMineBoard().withStates(
            (1 to 1) to MinesweeperCellState.REVEALED,
            (0 to 0) to MinesweeperCellState.FLAGGED,
        ).copy(status = MinesweeperStatus.LOST)

        assertEquals(board, chordMinesweeperCell(board, row = 1, col = 1))
    }

    @Test
    fun `toggling a flag on a hidden cell flags it, and again unflags it`() {
        val board = threeByThreeSingleMineBoard()

        val flagged = toggleMinesweeperFlag(board, row = 1, col = 1)
        assertEquals(MinesweeperCellState.FLAGGED, flagged.cells[1][1].state)

        val unflagged = toggleMinesweeperFlag(flagged, row = 1, col = 1)
        assertEquals(MinesweeperCellState.HIDDEN, unflagged.cells[1][1].state)
    }

    @Test
    fun `toggling a flag on a revealed cell is a no-op`() {
        val board = revealMinesweeperCell(threeByThreeSingleMineBoard(), puzzle, row = 2, col = 2)

        val result = toggleMinesweeperFlag(board, row = 2, col = 2)

        assertEquals(board, result)
    }

    @Test
    fun `toggling a flag before the board is generated still flags the cell`() {
        val board = threeByThreeSingleMineBoard().copy(generated = false)

        val result = toggleMinesweeperFlag(board, row = 1, col = 1)

        assertEquals(MinesweeperCellState.FLAGGED, result.cells[1][1].state)
    }

    @Test
    fun `flags placed before the first reveal stay after the board is dealt`() {
        val dealt = createMinesweeperPuzzle(Difficulty.EASY)
        val flagged = toggleMinesweeperFlag(createMinesweeperBoard(dealt), row = 0, col = 0)

        val board = revealMinesweeperCell(flagged, dealt, row = dealt.rows / 2, col = dealt.cols / 2, random = Random(1))

        assertTrue(board.generated, "board should be dealt")
        assertEquals(MinesweeperCellState.FLAGGED, board.cells[0][0].state)
    }

    @Test
    fun `revealing a flagged cell before the board is dealt leaves it undealt`() {
        val dealt = createMinesweeperPuzzle(Difficulty.EASY)
        val flagged = toggleMinesweeperFlag(createMinesweeperBoard(dealt), row = 2, col = 3)

        val board = revealMinesweeperCell(flagged, dealt, row = 2, col = 3)

        assertEquals(flagged, board)
    }

    @Test
    fun `the first reveal in a corner deals a board that can be finished without guessing`() {
        for (difficulty in Difficulty.entries) {
            val dealt = createMinesweeperPuzzle(difficulty)
            val board = revealMinesweeperCell(createMinesweeperBoard(dealt), dealt, row = 0, col = 0, random = Random(difficulty.ordinal + 1))
            val mines = BooleanArray(board.rows * board.cols) { board.cells[it / board.cols][it % board.cols].isMine }

            assertTrue(isMinesweeperSolvableWithoutGuessing(board.rows, board.cols, mines, start = 0), "$difficulty")
        }
    }

    @Test
    fun `with beta games the first Expert reveal opens at most a tenth of the board`() {
        val dealt = createMinesweeperPuzzle(Difficulty.EXPERT, betaGamesEnabled = true)

        val board = revealMinesweeperCell(createMinesweeperBoard(dealt), dealt, row = dealt.rows / 2, col = dealt.cols / 2, random = Random(7))

        val revealed = board.cells.sumOf { row -> row.count { it.state == MinesweeperCellState.REVEALED } }
        val tenthOfBoard = ceil(dealt.rows * dealt.cols / 10.0).toInt()
        assertTrue(revealed <= tenthOfBoard)
    }

    @Test
    fun `with beta games the first Expert reveal in a corner deals a board that can be finished without guessing`() {
        val dealt = createMinesweeperPuzzle(Difficulty.EXPERT, betaGamesEnabled = true)

        val board = revealMinesweeperCell(createMinesweeperBoard(dealt), dealt, row = 0, col = 0, random = Random(7))

        val mines = BooleanArray(board.rows * board.cols) { board.cells[it / board.cols][it % board.cols].isMine }
        assertTrue(isMinesweeperSolvableWithoutGuessing(board.rows, board.cols, mines, start = 0))
    }

    @Test
    fun `with beta games the first Expert reveal deals a board that gets stuck on single clues at least ten times`() {
        val dealt = createMinesweeperPuzzle(Difficulty.EXPERT, betaGamesEnabled = true)
        val start = (dealt.rows / 2) to (dealt.cols / 2)

        val board = revealMinesweeperCell(createMinesweeperBoard(dealt), dealt, row = start.first, col = start.second, random = Random(7))

        val mines = BooleanArray(board.rows * board.cols) { board.cells[it / board.cols][it % board.cols].isMine }
        val pairSteps = assertNotNull(countMinesweeperPairSteps(board.rows, board.cols, mines, start.first * board.cols + start.second))
        assertTrue(pairSteps >= 10)
    }

    @Test
    fun `beta games leave Easy, Medium and Hard puzzles unchanged`() {
        for (difficulty in listOf(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD)) {
            assertEquals("$difficulty", createMinesweeperPuzzle(difficulty), createMinesweeperPuzzle(difficulty, betaGamesEnabled = true))
        }
    }

    @Test
    fun `countFlaggedMinesweeperCells counts only flagged cells`() {
        val board = toggleMinesweeperFlag(toggleMinesweeperFlag(threeByThreeSingleMineBoard(), 0, 1), 1, 0)

        assertEquals(2, countFlaggedMinesweeperCells(board))
    }
}
