package com.quietgrid.app.games.game2048

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ActiveSessionEnvelope
import com.quietgrid.app.data.SESSION_MODE_ENDLESS
import com.quietgrid.app.data.SessionStore
import com.quietgrid.app.data.StatsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.random.Random

private val endlessJson = Json { ignoreUnknownKeys = true }
private const val ENDLESS_FINISH_DELAY_MS = 450L
const val GAME2048_ENDLESS_REASON_NO_MOVES = "no_moves"
const val GAME2048_ENDLESS_REASON_ABANDONED = "abandoned"

data class Game2048EndlessResult(
    val score: Int,
    val bestTile: Int,
    val moves: Int,
    val isNewBest: Boolean,
    val previousBest: Int,
    val reason: String,
)

class Game2048EndlessViewModel(
    private val sessionStore: SessionStore,
    private val statsStore: StatsStore,
    resume: Boolean,
    private val random: Random = Random.Default,
) : ViewModel() {

    var session by mutableStateOf<Game2048EndlessSession?>(null)
        private set

    var lastMove by mutableStateOf<Game2048MoveResult?>(null)
        private set

    private val _result = MutableSharedFlow<Game2048EndlessResult>(extraBufferCapacity = 1)
    val result: SharedFlow<Game2048EndlessResult> = _result

    private var finalized = false

    init {
        viewModelScope.launch {
            val restored = if (resume) restoreRun() else null
            if (restored != null) {
                session = restored
            } else {
                val best = statsStore.endlessStatsFor(GameId.GAME_2048).first().bestScore
                val fresh = createGame2048EndlessSession(bestAtStart = best, random = random)
                session = fresh
                save(fresh)
            }
        }
    }

    fun onSwipe(direction: Game2048Direction) {
        if (finalized) return
        val current = session ?: return
        val moveResult = applyGame2048EndlessMove(current, direction, random)
        if (moveResult.board == current.board) return
        lastMove = moveResult
        val next = current.copy(board = moveResult.board)
        session = next
        if (next.board.status == Game2048Status.LOST) {
            finalizeRun(next, GAME2048_ENDLESS_REASON_NO_MOVES)
        } else {
            viewModelScope.launch { save(next) }
        }
    }

    fun endRun() {
        val current = session ?: return
        finalizeRun(current, GAME2048_ENDLESS_REASON_ABANDONED)
    }

    private suspend fun restoreRun(): Game2048EndlessSession? {
        val envelope = sessionStore.activeSession.first() ?: return null
        if (envelope.gameId != GameId.GAME_2048.key || envelope.mode != SESSION_MODE_ENDLESS) return null
        val restored = runCatching { endlessJson.decodeFromString(Game2048EndlessSession.serializer(), envelope.payload) }.getOrNull()
        return restored?.takeIf { it.board.status == Game2048Status.PLAYING }
    }

    private suspend fun save(run: Game2048EndlessSession) {
        sessionStore.save(
            ActiveSessionEnvelope(
                gameId = GameId.GAME_2048.key,
                elapsedSeconds = 0.0,
                payload = endlessJson.encodeToString(Game2048EndlessSession.serializer(), run),
                mode = SESSION_MODE_ENDLESS,
            ),
        )
    }

    private fun finalizeRun(run: Game2048EndlessSession, reason: String) {
        if (finalized) return
        finalized = true
        val bestTile = game2048BestTile(run.board)
        viewModelScope.launch {
            statsStore.recordEndlessResult(GameId.GAME_2048, run.board.score, bestTile)
            sessionStore.clear()
            delay(ENDLESS_FINISH_DELAY_MS)
            _result.emit(
                Game2048EndlessResult(
                    score = run.board.score,
                    bestTile = bestTile,
                    moves = run.board.moveCount,
                    isNewBest = run.board.score > run.bestAtStart,
                    previousBest = run.bestAtStart,
                    reason = reason,
                ),
            )
        }
    }
}
