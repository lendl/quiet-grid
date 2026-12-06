package com.quietgrid.app.games.hashi

import com.quietgrid.engine.hashi.HashiBridge
import com.quietgrid.engine.hashi.HashiIsland
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class HashiLogicTest {
    private val square = HashiPuzzleEntry(
        id = "square",
        rows = 3,
        cols = 3,
        difficulty = "easy",
        islands = listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 1), HashiIsland(2, 0, 2), HashiIsland(2, 2, 2)),
        solution = listOf(HashiBridge(0, 2, 1), HashiBridge(1, 3, 1), HashiBridge(2, 3, 1)),
    )

    private val plus = HashiPuzzleEntry(
        id = "plus",
        rows = 5,
        cols = 5,
        difficulty = "easy",
        islands = listOf(HashiIsland(0, 2, 1), HashiIsland(2, 0, 1), HashiIsland(2, 4, 1), HashiIsland(4, 2, 1)),
        solution = emptyList(),
    )

    private fun tap(session: HashiSession, a: Int, b: Int): HashiSession {
        val outcome = applyHashiTap(session, session.board.edgeIndex(a, b))
        return (outcome as HashiTapOutcome.Changed).session
    }

    @Test
    fun `tapping a gap cycles through one, two and no bridges`() {
        var session = createHashiSession(square)
        val edge = session.board.edgeIndex(2, 3)
        session = tap(session, 2, 3)
        assertEquals(1, session.bridges[edge])
        session = tap(session, 2, 3)
        assertEquals(2, session.bridges[edge])
        session = tap(session, 2, 3)
        assertEquals(0, session.bridges[edge])
    }

    @Test
    fun `a bridge that would cross another is refused`() {
        var session = createHashiSession(plus)
        session = tap(session, 0, 3)
        assertEquals(HashiTapOutcome.Blocked, applyHashiTap(session, session.board.edgeIndex(1, 2)))
    }

    @Test
    fun `matching every island and joining them all wins`() {
        var session = createHashiSession(square)
        session = tap(session, 0, 2)
        session = tap(session, 1, 3)
        assertEquals(HashiStatus.PLAYING, session.status)
        session = tap(session, 2, 3)
        assertEquals(HashiStatus.WON, session.status)
        assertNull(applyHashiTap(session, 0))
    }

    @Test
    fun `islands report open, complete and overfull`() {
        var session = createHashiSession(square)
        session = tap(session, 0, 1)
        session = tap(session, 0, 2)
        val states = hashiIslandStates(session)
        assertEquals(HashiIslandState.OVERFULL, states[0])
        assertEquals(HashiIslandState.COMPLETE, states[1])
        assertEquals(HashiIslandState.OPEN, states[2])
    }

    @Test
    fun `a hint points at a wrong bridge before anything else`() {
        var session = createHashiSession(square)
        session = tap(session, 0, 1)
        val hinted = applyHashiHint(session)!!
        assertTrue(hinted.highlight!!.isMistake)
        assertEquals(session.board.edgeIndex(0, 1), hinted.highlight!!.edge)
        assertEquals(1, hinted.hintsUsed)
    }

    @Test
    fun `taps between islands resolve to that gap and taps on islands do not`() {
        val board = createHashiSession(square).board
        assertEquals(board.edgeIndex(0, 1), resolveHashiTap(board, tapRow = 0.5f, tapCol = 1.5f, toleranceCells = 0.5f))
        assertEquals(board.edgeIndex(0, 2), resolveHashiTap(board, tapRow = 1.5f, tapCol = 0.6f, toleranceCells = 0.5f))
        assertNull(resolveHashiTap(board, tapRow = 0.5f, tapCol = 0.5f, toleranceCells = 0.5f))
        assertNull(resolveHashiTap(board, tapRow = 1.5f, tapCol = 1.5f, toleranceCells = 0.5f))
    }

    @Test
    fun `a touch inside an island's target resolves to that island`() {
        val board = createHashiSession(square).board
        assertEquals(1, resolveHashiIsland(board, tapRow = 0.8f, tapCol = 2.2f, radiusCells = 0.5f))
    }

    @Test
    fun `a touch outside every island's target resolves to no island`() {
        val board = createHashiSession(square).board
        assertNull(resolveHashiIsland(board, tapRow = 1.5f, tapCol = 1.5f, radiusCells = 0.5f))
    }

    @Test
    fun `the nearest island wins when two targets overlap`() {
        val board = createHashiSession(square).board
        assertEquals(0, resolveHashiIsland(board, tapRow = 0.5f, tapCol = 1.4f, radiusCells = 1.2f))
    }

    @Test
    fun `tapping an island with nothing selected selects it`() {
        val board = createHashiSession(square).board
        assertEquals(HashiTapAction.Select(0), hashiIslandTapAction(board, selected = null, tapped = 0))
    }

    @Test
    fun `tapping the selected island again clears the selection`() {
        val board = createHashiSession(square).board
        assertEquals(HashiTapAction.Clear, hashiIslandTapAction(board, selected = 0, tapped = 0))
    }

    @Test
    fun `tapping a neighbour of the selected island bridges them`() {
        val board = createHashiSession(square).board
        assertEquals(HashiTapAction.Bridge(board.edgeIndex(0, 1)), hashiIslandTapAction(board, selected = 0, tapped = 1))
    }

    @Test
    fun `tapping an island that is not a neighbour clears the selection`() {
        val board = createHashiSession(square).board
        assertEquals(HashiTapAction.Clear, hashiIslandTapAction(board, selected = 0, tapped = 3))
    }

    @Test
    fun `tapping a gap with nothing selected bridges it`() {
        assertEquals(HashiTapAction.Bridge(2), hashiGapTapAction(selected = null, edge = 2))
    }

    @Test
    fun `tapping a gap while an island is selected only clears the selection`() {
        assertEquals(HashiTapAction.Clear, hashiGapTapAction(selected = 0, edge = 2))
    }

    @Test
    fun `a swipe that reaches a neighbour bridges to it even when the main direction points elsewhere`() {
        val board = createHashiSession(square).board
        assertEquals(board.edgeIndex(0, 1), hashiSwipeEdge(board, from = 0, over = 1, dx = 10f, dy = 30f))
    }

    @Test
    fun `a swipe over an island that is not a neighbour follows the main direction`() {
        val board = createHashiSession(square).board
        assertEquals(board.edgeIndex(0, 2), hashiSwipeEdge(board, from = 0, over = 3, dx = 12f, dy = 30f))
    }

    @Test
    fun `a drag from an island follows its main direction to the neighbour`() {
        val board = createHashiSession(square).board
        assertEquals(board.edgeIndex(0, 2), hashiDragEdge(board, from = 0, dx = 12f, dy = 30f))
    }

    @Test
    fun `a drag toward a side without a neighbour picks no bridge`() {
        val board = createHashiSession(square).board
        assertNull(hashiDragEdge(board, from = 0, dx = -30f, dy = 4f))
    }

    @Test
    fun `pressing a neighbour of the selected island makes it the target`() {
        val board = createHashiSession(square).board
        val press = HashiPress(island = 1, moved = false, edge = null)
        assertEquals(HashiFocus(active = 0, target = 1), hashiFocus(board, selected = 0, press = press))
    }

    @Test
    fun `pressing an island that is not a neighbour keeps the selection active`() {
        val board = createHashiSession(square).board
        val press = HashiPress(island = 3, moved = false, edge = null)
        assertEquals(HashiFocus(active = 0, target = null), hashiFocus(board, selected = 0, press = press))
    }

    @Test
    fun `dragging from an island makes it active and targets the neighbour it points at`() {
        val board = createHashiSession(square).board
        val press = HashiPress(island = 3, moved = true, edge = board.edgeIndex(3, 2))
        assertEquals(HashiFocus(active = 3, target = 2), hashiFocus(board, selected = 0, press = press))
    }
}
