package com.quietgrid.app.games.nonogram

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.ui.analyzer.AnalyzerState
import com.quietgrid.engine.nonogram.NonogramGrid
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test

private typealias NonogramReady = AnalyzerState.Ready<NonogramPuzzle, NonogramGrid, NonogramNextMoveHint>

private val WHAT_IF_SOLUTION = listOf(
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

private val WHAT_IF_ENTRY = NonogramPuzzleEntry(id = "what-if", difficulty = "expert", rows = 10, cols = 5, solution = WHAT_IF_SOLUTION)

private fun NonogramGrid.with(row: Int, col: Int, value: Int?): NonogramGrid =
    mapIndexed { r, line -> line.mapIndexed { c, v -> if (r == row && c == col) value else v } }

private fun changedCells(before: NonogramGrid, after: NonogramGrid): Map<Pair<Int, Int>, Int?> =
    before.indices.flatMap { r -> before[r].indices.filter { c -> before[r][c] != after[r][c] }.map { c -> (r to c) to after[r][c] } }.toMap()

class NonogramAnalyzerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val json = Json { ignoreUnknownKeys = true }
    private val blank: NonogramGrid = List(10) { List<Int?>(5) { null } }

    private fun snapshotOf(board: NonogramGrid, entry: NonogramPuzzleEntry = WHAT_IF_ENTRY) =
        json.encodeToString(NonogramPersistedSession(entry = entry, board = board.flatten()))

    private fun loadedViewModel(snapshot: String?): NonogramAnalyzerViewModel {
        val viewModel = NonogramAnalyzerViewModel(snapshot)
        viewModel.replayDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)
        viewModel.load()
        mainDispatcherRule.dispatcher.scheduler.runCurrent()
        return viewModel
    }

    @Test
    fun `an ended board replays to Ready and ends on the solution`() {
        val started = blank.with(0, 2, 1)

        val ready = assertIs<NonogramReady>(loadedViewModel(snapshotOf(started)).state)

        assertEquals(started, ready.replay.steps.first().boardBefore)
        assertTrue(isNonogramSolved(ready.replay.finalBoard, WHAT_IF_SOLUTION))
    }

    @Test
    fun `wrong fills and wrong X marks are cleared before the replay starts`() {
        val board = blank.with(0, 0, 1).with(0, 2, 0).with(0, 3, 1)

        val ready = assertIs<NonogramReady>(loadedViewModel(snapshotOf(board)).state)

        assertEquals(blank.with(0, 3, 1), ready.replay.steps.first().boardBefore)
    }

    @Test
    fun `each step changes exactly the cells its hint names`() {
        val ready = assertIs<NonogramReady>(loadedViewModel(snapshotOf(blank)).state)
        val boards = ready.replay.steps.map { it.boardBefore } + listOf(ready.replay.finalBoard)

        ready.replay.steps.forEachIndexed { index, step ->
            val expected = step.hint.targetCells.associate { (row, col, value) -> (row to col) to value }
            assertEquals<Map<Pair<Int, Int>, Int?>>(expected, changedCells(boards[index], boards[index + 1]), "step $index")
        }
    }

    @Test
    fun `what-if steps in the replay come with the chain that rules out the guess`() {
        val ready = assertIs<NonogramReady>(loadedViewModel(snapshotOf(blank)).state)

        val whatIfSteps = ready.replay.steps.mapNotNull { it.hint as? NonogramContradictionHint }

        assertTrue(whatIfSteps.isNotEmpty())
        whatIfSteps.forEach { hint ->
            val whatIf = assertNotNull(hint.whatIf)
            val target = hint.targetCells.single()
            assertEquals(1 - target.value, whatIf.tried.value)
            assertEquals(target.row to target.col, whatIf.tried.row to whatIf.tried.col)
        }
    }

    @Test
    fun `a board with every filled cell in place is AlreadySolved`() {
        val solved = WHAT_IF_SOLUTION.map { row -> row.map { if (it) 1 else null } }

        assertEquals(AnalyzerState.AlreadySolved, loadedViewModel(snapshotOf(solved)).state)
    }

    @Test
    fun `a missing or undecodable snapshot is LoadFailed`() {
        assertEquals(AnalyzerState.LoadFailed, loadedViewModel(null).state)
        assertEquals(AnalyzerState.LoadFailed, loadedViewModel("not valid json").state)
    }

    @Test
    fun `a snapshot whose board does not fit the puzzle is LoadFailed`() {
        val snapshot = json.encodeToString(NonogramPersistedSession(entry = WHAT_IF_ENTRY, board = listOf(null, 1)))

        assertEquals(AnalyzerState.LoadFailed, loadedViewModel(snapshot).state)
    }
}
