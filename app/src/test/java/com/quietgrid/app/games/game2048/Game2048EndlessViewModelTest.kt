package com.quietgrid.app.games.game2048

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ActiveSessionEnvelope
import com.quietgrid.app.data.SESSION_MODE_ENDLESS
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import kotlin.random.Random
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class Game2048EndlessViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun savedRun(run: Game2048EndlessSession) = ActiveSessionEnvelope(
        gameId = GameId.GAME_2048.key,
        elapsedSeconds = 0.0,
        payload = Json.encodeToString(Game2048EndlessSession.serializer(), run),
        mode = SESSION_MODE_ENDLESS,
    )

    private fun oneMoveFromStuck() = Game2048EndlessSession(
        board = Game2048Board(
            size = 4,
            tiles = listOf(
                listOf(2, 4, 8, 16),
                listOf(32, 64, 128, 256),
                listOf(512, 1024, 2, 4),
                listOf(8, 16, 32, null),
            ),
            score = 3000,
            moveCount = 200,
            status = Game2048Status.PLAYING,
        ),
        bestAtStart = 5000,
    )

    private fun openRun(): Game2048EndlessSession {
        val emptyRow = listOf<Int?>(null, null, null, null)
        return Game2048EndlessSession(
            board = Game2048Board(
                size = 4,
                tiles = listOf(listOf(2, 2, null, null), emptyRow, emptyRow, emptyRow),
                score = 0,
                moveCount = 0,
                status = Game2048Status.PLAYING,
            ),
            bestAtStart = 0,
        )
    }

    private fun collectResults(viewModel: Game2048EndlessViewModel, into: MutableList<Game2048EndlessResult>) =
        CoroutineScope(mainDispatcherRule.dispatcher).launch { viewModel.result.collect { into.add(it) } }

    private fun settle() {
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(1_000)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()
    }

    @Test
    fun `fresh run uses the stored best`() {
        val stats = FakeStatsStore().apply { seedEndless(GameId.GAME_2048, bestScore = 9000, bestLevel = 1024) }

        val viewModel = Game2048EndlessViewModel(FakeSessionStore(), stats, resume = false, random = Random(1))

        assertEquals(9000, viewModel.session?.bestAtStart)
        assertEquals(Game2048Status.PLAYING, viewModel.session?.board?.status)
    }

    @Test
    fun `a swipe saves an endless envelope`() {
        val sessionStore = FakeSessionStore().apply { preload(savedRun(openRun())) }
        val viewModel = Game2048EndlessViewModel(sessionStore, FakeStatsStore(), resume = true, random = Random(1))

        viewModel.onSwipe(Game2048Direction.LEFT)
        settle()

        val envelope = assertNotNull(runBlocking { sessionStore.activeSession.first() })
        assertEquals(SESSION_MODE_ENDLESS, envelope.mode)
        assertEquals(viewModel.session, Json.decodeFromString(Game2048EndlessSession.serializer(), envelope.payload))
    }

    @Test
    fun `resume restores the saved run`() {
        val saved = oneMoveFromStuck()
        val sessionStore = FakeSessionStore().apply { preload(savedRun(saved)) }

        val viewModel = Game2048EndlessViewModel(sessionStore, FakeStatsStore(), resume = true, random = Random(1))

        assertEquals(saved, viewModel.session)
    }

    @Test
    fun `a run with no moves left reports its score and best tile and clears`() {
        val sessionStore = FakeSessionStore().apply { preload(savedRun(oneMoveFromStuck())) }
        val stats = FakeStatsStore()
        val viewModel = Game2048EndlessViewModel(sessionStore, stats, resume = true, random = Random(1))
        val results = mutableListOf<Game2048EndlessResult>()
        val job = collectResults(viewModel, results)

        viewModel.onSwipe(Game2048Direction.RIGHT)
        settle()

        assertEquals(
            Game2048EndlessResult(score = 3000, bestTile = 1024, moves = 201, isNewBest = false, previousBest = 5000, reason = GAME2048_ENDLESS_REASON_NO_MOVES),
            results.single(),
        )
        assertTrue(sessionStore.cleared)
        assertNull(runBlocking { sessionStore.activeSession.first() })
        val endless = runBlocking { stats.endlessStatsFor(GameId.GAME_2048).first() }
        assertEquals(3000, endless.bestScore)
        assertEquals(1024, endless.bestLevel)
        job.cancel()
    }

    @Test
    fun `ending early reports abandoned`() {
        val sessionStore = FakeSessionStore()
        val viewModel = Game2048EndlessViewModel(sessionStore, FakeStatsStore(), resume = false, random = Random(1))
        val results = mutableListOf<Game2048EndlessResult>()
        val job = collectResults(viewModel, results)

        viewModel.endRun()
        settle()

        assertEquals(GAME2048_ENDLESS_REASON_ABANDONED, results.single().reason)
        assertTrue(sessionStore.cleared)
        job.cancel()
    }
}
