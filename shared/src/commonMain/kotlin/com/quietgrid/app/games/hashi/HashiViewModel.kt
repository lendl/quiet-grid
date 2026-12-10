package com.quietgrid.app.games.hashi

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.data.BadgeStore
import com.quietgrid.app.data.JourneyProgressStore
import com.quietgrid.app.data.PlayHistoryStore
import com.quietgrid.app.data.SessionStore
import com.quietgrid.app.data.StatsStore
import com.quietgrid.app.data.recentlyPlayedPuzzleIds
import com.quietgrid.app.session.LossReason
import com.quietgrid.app.session.PuzzleAdapter
import com.quietgrid.app.session.PuzzleOutcome
import com.quietgrid.app.session.PuzzleSessionController
import com.quietgrid.engine.hashi.toBoard
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

data class HashiResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
    val journeySignals: JourneySignals = JourneySignals(0, 0),
)

data class HashiTapEvent(val id: Int, val edge: Int, val blocked: Boolean)

class HashiPuzzleAdapter(
    private val files: BundledFiles,
    private val historyStore: PlayHistoryStore,
    private val puzzles: HashiPuzzles = HashiPuzzleBank,
) : PuzzleAdapter<HashiSession, HashiResult> {
    override val gameId: GameId = GameId.HASHI

    override suspend fun freshSession(difficulty: Difficulty): HashiSession? {
        val recentIds = historyStore.recentlyPlayedPuzzleIds(gameId, difficulty)
        val puzzle = puzzles.randomPuzzle(files, difficulty, recentIds) ?: return null
        return createHashiSession(puzzle)
    }

    override suspend fun journeySession(difficulty: Difficulty, puzzleId: String, transform: Int): HashiSession? =
        puzzles.puzzleById(files, difficulty, puzzleId)?.let(::createHashiSession)

    override fun journeySignals(session: HashiSession): JourneySignals = JourneySignals(session.hintsUsed, 0)

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): HashiSession? = runCatching {
        val persisted = json.decodeFromString<HashiPersistedSession>(payload)
        if (persisted.status != HashiStatus.PLAYING.name) return@runCatching null
        val board = persisted.puzzle.toBoard()
        if (persisted.bridges.size != board.edges.size) return@runCatching null
        HashiSession(
            puzzle = persisted.puzzle,
            board = board,
            bridges = persisted.bridges,
            hintsUsed = persisted.hintsUsed,
            highlight = null,
            status = HashiStatus.PLAYING,
        )
    }.getOrNull()

    override fun difficultyOf(session: HashiSession): Difficulty = Difficulty.fromKey(session.puzzle.difficulty)

    override fun hasMeaningfulProgress(session: HashiSession): Boolean = session.bridges.any { it > 0 }

    override fun encode(session: HashiSession): String = json.encodeToString(
        HashiPersistedSession(
            puzzle = session.puzzle,
            bridges = session.bridges,
            hintsUsed = session.hintsUsed,
            status = session.status.name,
        ),
    )

    override fun puzzleIdOf(session: HashiSession): String? = session.puzzle.id

    override fun scoreOnWin(session: HashiSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        hashiScore(difficulty, session.hintsUsed, elapsedSeconds)

    override fun buildResult(session: HashiSession?, outcome: PuzzleOutcome): HashiResult = HashiResult(
        difficulty = outcome.difficulty,
        solved = outcome.solved,
        score = outcome.score,
        elapsedSeconds = outcome.elapsedSeconds,
        lossReason = outcome.lossReason,
        isFirstSolve = outcome.isFirstSolve,
        isNewHighScore = outcome.isNewHighScore,
        journeySignals = outcome.journeySignals,
    )
}

class HashiPlayViewModel(
    files: BundledFiles,
    sessionRepository: SessionStore,
    statsRepository: StatsStore,
    historyRepository: PlayHistoryStore,
    journeyStore: JourneyProgressStore,
    badgeStore: BadgeStore,
    appForeground: AppForeground,
    motion: MotionSettings,
    requestedDifficulty: Difficulty,
    resume: Boolean,
    journey: JourneyRequest?,
    puzzles: HashiPuzzles = HashiPuzzleBank,
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = HashiPuzzleAdapter(files, historyRepository, puzzles),
        isAppForeground = appForeground::isForeground,
        animationsEnabled = motion::animationsEnabled,
        journeyStore = journeyStore,
        badgeStore = badgeStore,
    )

    val session get() = controller.session
    val elapsedSeconds get() = controller.elapsedSeconds
    val restarting get() = controller.restarting
    val result = controller.result
    val finishing = controller.finishing
    val restarts = controller.restarts

    var lastTapEvent by mutableStateOf<HashiTapEvent?>(null)
        private set
    var isComputingHint by mutableStateOf(false)
        private set
    var selectedIsland by mutableStateOf<Int?>(null)
        private set

    var hintDispatcher: CoroutineDispatcher = Dispatchers.Default
    private var hintJob: Job? = null
    private var tapEventSeq = 0

    init {
        controller.start(requestedDifficulty, resume, journey = journey)
    }

    fun onSwipe(edge: Int) {
        selectedIsland = null
        applyBridge(edge)
    }

    fun onGapTap(edge: Int) {
        perform(hashiGapTapAction(selectedIsland, edge))
    }

    fun onIslandTap(island: Int) {
        if (controller.isFinalized) return
        val current = session ?: return
        perform(hashiIslandTapAction(current.board, selectedIsland, island))
    }

    private fun perform(action: HashiTapAction) {
        when (action) {
            HashiTapAction.Clear -> selectedIsland = null
            is HashiTapAction.Select -> selectedIsland = action.island
            is HashiTapAction.Bridge -> applyBridge(action.edge)
        }
    }

    fun onEmptyTap() {
        selectedIsland = null
    }

    private fun applyBridge(edge: Int) {
        if (controller.isFinalized) return
        val current = session ?: return
        when (val outcome = applyHashiTap(current, edge) ?: return) {
            HashiTapOutcome.Blocked -> lastTapEvent = HashiTapEvent(++tapEventSeq, edge, blocked = true)
            is HashiTapOutcome.Changed -> {
                hintJob?.cancel()
                hintJob = null
                isComputingHint = false
                lastTapEvent = HashiTapEvent(++tapEventSeq, edge, blocked = false)
                val won = outcome.session.status == HashiStatus.WON
                controller.updateSession(outcome.session, persist = !won)
                if (won) controller.finishAsWin()
            }
        }
    }

    fun onHint() {
        if (controller.isFinalized || isComputingHint) return
        val current = session ?: return
        isComputingHint = true
        hintJob = viewModelScope.launch {
            val next = withContext(hintDispatcher) { applyHashiHint(current) }
            isComputingHint = false
            if (next != null && !controller.isFinalized && session == current) controller.updateSession(next)
        }
    }

    fun endPuzzle() = controller.endPuzzle()

    fun restartPuzzle() {
        selectedIsland = null
        controller.restartPuzzle()
    }
}
