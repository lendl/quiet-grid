package com.quietgrid.app.games.starbattle

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.ui.analyzer.AnalyzerState
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private typealias StarBattleReady = AnalyzerState.Ready<StarBattlePuzzleEntry, List<List<StarBattleCellState>>, StarBattleHint>

private fun List<List<StarBattleCellState>>.starCells(): Set<Pair<Int, Int>> =
    flatMapIndexed { row, line -> line.indices.filter { line[it] == StarBattleCellState.LOCKED_CORRECT }.map { row to it } }.toSet()

private val NON_STARS = (0 until 8).flatMap { row -> (0 until 8).map { row to it } }.filter { it !in HINT_TEST_STARS }

class StarBattleAnalyzerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val json = Json { ignoreUnknownKeys = true }

    private fun snapshotOf(session: StarBattleSession) = json.encodeToString(
        StarBattlePersistedSession(
            puzzle = session.puzzle,
            cells = session.cells.flatten().map { it.ordinal },
            lives = session.lives,
            status = session.status.name,
        ),
    )

    private fun loadedViewModel(snapshot: String?): StarBattleAnalyzerViewModel {
        val viewModel = StarBattleAnalyzerViewModel(snapshot)
        viewModel.replayDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)
        viewModel.load()
        mainDispatcherRule.dispatcher.scheduler.runCurrent()
        return viewModel
    }

    @Test
    fun `a lost board replays to Ready and ends with every star placed`() {
        val star = HINT_TEST_STARS.first()
        val lost = createStarBattleSession(HINT_TEST_PUZZLE)
            .withCell(star.first, star.second, StarBattleCellState.LOCKED_CORRECT)
            .withCell(NON_STARS[0].first, NON_STARS[0].second, StarBattleCellState.LOCKED_WRONG)
            .withCell(NON_STARS[1].first, NON_STARS[1].second, StarBattleCellState.LOCKED_WRONG)
            .copy(lives = 0, status = StarBattleStatus.LOST)

        val ready = assertIs<StarBattleReady>(loadedViewModel(snapshotOf(lost)).state)

        assertTrue(ready.replay.steps.isNotEmpty())
        assertEquals(lost.cells, ready.replay.steps.first().boardBefore)
        assertEquals(HINT_TEST_STARS, ready.replay.finalBoard.starCells())
        assertTrue(ready.replay.steps.all { it.hint is StarBattleHint.Deduction })
    }

    @Test
    fun `an X on a star's cell is dropped before the replay starts`() {
        val star = HINT_TEST_STARS.first()
        val other = NON_STARS.first()
        val session = createStarBattleSession(HINT_TEST_PUZZLE)
            .withCell(star.first, star.second, StarBattleCellState.MARKED)
            .withCell(other.first, other.second, StarBattleCellState.MARKED)

        val ready = assertIs<StarBattleReady>(loadedViewModel(snapshotOf(session)).state)
        val firstBoard = ready.replay.steps.first().boardBefore

        assertEquals(StarBattleCellState.EMPTY, firstBoard[star.first][star.second])
        assertEquals(StarBattleCellState.MARKED, firstBoard[other.first][other.second])
    }

    @Test
    fun `elimination steps add X marks and placement steps add stars`() {
        val ready = assertIs<StarBattleReady>(loadedViewModel(snapshotOf(createStarBattleSession(HINT_TEST_PUZZLE))).state)
        val boards = ready.replay.steps.map { it.boardBefore } + listOf(ready.replay.finalBoard)

        ready.replay.steps.forEachIndexed { index, _ ->
            val before = boards[index]
            val after = boards[index + 1]
            val changed = before.indices.flatMap { row -> before[row].indices.filter { before[row][it] != after[row][it] }.map { row to it } }
            assertTrue(changed.isNotEmpty())
            changed.forEach { (row, col) ->
                assertEquals(StarBattleCellState.EMPTY, before[row][col])
                val expected = if ((row to col) in HINT_TEST_STARS) StarBattleCellState.LOCKED_CORRECT else StarBattleCellState.MARKED
                assertEquals(expected, after[row][col])
            }
        }
    }

    @Test
    fun `a fully placed board is AlreadySolved`() {
        var session = createStarBattleSession(HINT_TEST_PUZZLE)
        HINT_TEST_STARS.forEach { (row, col) -> session = session.withCell(row, col, StarBattleCellState.LOCKED_CORRECT) }

        assertEquals(AnalyzerState.AlreadySolved, loadedViewModel(snapshotOf(session)).state)
    }

    @Test
    fun `a missing or undecodable snapshot is LoadFailed`() {
        assertEquals(AnalyzerState.LoadFailed, loadedViewModel(null).state)
        assertEquals(AnalyzerState.LoadFailed, loadedViewModel("not valid json").state)
    }
}
