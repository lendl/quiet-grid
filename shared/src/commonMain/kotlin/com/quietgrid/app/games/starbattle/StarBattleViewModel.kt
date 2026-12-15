package com.quietgrid.app.games.starbattle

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
import com.quietgrid.engine.journey.gridTransformById
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.transformed
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }
private const val STARBATTLE_BASE_SCORE = 1000
private const val STARBATTLE_LIFE_PENALTY = 200
private const val STARBATTLE_TIME_PENALTY_PER_SECOND = 2

data class StarBattleResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
    val analyzerSnapshot: String? = null,
    val journeySignals: JourneySignals = JourneySignals(0, 0),
)

data class StarBattleOpenEvent(val row: Int, val col: Int, val wasCorrect: Boolean)

fun starBattleScore(livesLeft: Int, elapsedSeconds: Int): Int = maxOf(
    0,
    STARBATTLE_BASE_SCORE - (STARBATTLE_STARTING_LIVES - livesLeft) * STARBATTLE_LIFE_PENALTY - elapsedSeconds * STARBATTLE_TIME_PENALTY_PER_SECOND,
)

private fun encodeCells(cells: List<List<StarBattleCellState>>): List<Int> = cells.flatten().map { it.ordinal }

fun decodeStarBattleCells(flat: List<Int>, size: Int): List<List<StarBattleCellState>> {
    val states = StarBattleCellState.entries
    return List(size) { row -> List(size) { col -> states[flat[row * size + col]] } }
}

class StarBattlePuzzleAdapter(
    private val files: BundledFiles,
    private val historyStore: PlayHistoryStore,
    private val puzzles: StarBattlePuzzles = StarBattlePuzzleBank,
) : PuzzleAdapter<StarBattleSession, StarBattleResult> {
    override val gameId: GameId = GameId.STARBATTLE

    override suspend fun freshSession(difficulty: Difficulty): StarBattleSession? {
        val recentIds = historyStore.recentlyPlayedPuzzleIds(gameId, difficulty)
        val puzzle = puzzles.randomPuzzle(files, difficulty, recentIds) ?: return null
        return createStarBattleSession(puzzle)
    }

    override suspend fun journeySession(difficulty: Difficulty, puzzleId: String, transform: Int): StarBattleSession? =
        puzzles.puzzleById(files, difficulty, puzzleId)?.transformed(gridTransformById(transform))?.let(::createStarBattleSession)

    override fun journeySignals(session: StarBattleSession): JourneySignals =
        JourneySignals(session.hintsUsed, STARBATTLE_STARTING_LIVES - session.lives)

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): StarBattleSession? = runCatching {
        val persisted = json.decodeFromString<StarBattlePersistedSession>(payload)
        if (persisted.status != StarBattleStatus.PLAYING.name) return@runCatching null
        StarBattleSession(
            puzzle = persisted.puzzle,
            cells = decodeStarBattleCells(persisted.cells, persisted.puzzle.size),
            lives = persisted.lives,
            status = StarBattleStatus.valueOf(persisted.status),
            hintsUsed = persisted.hintsUsed,
        )
    }.getOrNull()

    override fun difficultyOf(session: StarBattleSession): Difficulty = Difficulty.fromKey(session.puzzle.difficulty)

    override fun hasMeaningfulProgress(session: StarBattleSession): Boolean =
        session.cells.any { row -> row.any { it != StarBattleCellState.EMPTY } }

    override fun encode(session: StarBattleSession): String = json.encodeToString(
        StarBattlePersistedSession(
            puzzle = session.puzzle,
            cells = encodeCells(session.cells),
            lives = session.lives,
            status = session.status.name,
            hintsUsed = session.hintsUsed,
        ),
    )

    override fun puzzleIdOf(session: StarBattleSession): String? = session.puzzle.id

    override fun scoreOnWin(session: StarBattleSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        starBattleScore(session.lives, elapsedSeconds)

    override fun buildResult(session: StarBattleSession?, outcome: PuzzleOutcome): StarBattleResult = StarBattleResult(
        difficulty = outcome.difficulty,
        solved = outcome.solved,
        score = outcome.score,
        elapsedSeconds = outcome.elapsedSeconds,
        lossReason = outcome.lossReason,
        isFirstSolve = outcome.isFirstSolve,
        isNewHighScore = outcome.isNewHighScore,
        analyzerSnapshot = session?.let { encode(it) },
        journeySignals = outcome.journeySignals,
    )
}

class StarBattlePlayViewModel(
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
    puzzles: StarBattlePuzzles = StarBattlePuzzleBank,
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = StarBattlePuzzleAdapter(files, historyRepository, puzzles),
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

    var lastOpenEvent by mutableStateOf<StarBattleOpenEvent?>(null)
        private set

    var hint by mutableStateOf<StarBattleHint?>(null)
        private set

    var isComputingHint by mutableStateOf(false)
        private set

    var hintDispatcher: CoroutineDispatcher = Dispatchers.Default

    private var hintJob: Job? = null

    private fun clearHint() {
        hintJob?.cancel()
        hintJob = null
        isComputingHint = false
        hint = null
    }

    fun toggleHint() {
        if (controller.isFinalized || isComputingHint) return
        if (hint != null) {
            clearHint()
            return
        }
        val current = session ?: return
        isComputingHint = true
        hintJob = viewModelScope.launch {
            val next = withContext(hintDispatcher) { findStarBattleSessionHint(current) }
            isComputingHint = false
            if (controller.isFinalized || session != current) return@launch
            hint = next
            if (next != null) controller.updateSession(current.copy(hintsUsed = current.hintsUsed + 1))
        }
    }

    init {
        controller.start(requestedDifficulty, resume, journey = journey)
    }

    fun onCellTap(row: Int, col: Int) {
        if (controller.isFinalized) return
        val current = session ?: return
        val next = applyStarBattleTap(current, row, col) ?: return
        clearHint()
        controller.updateSession(next)
    }

    fun onCellDrag(markAll: Boolean, visited: List<Pair<Int, Int>>) {
        if (controller.isFinalized) return
        val current = session ?: return
        val next = applyStarBattleDrag(current, markAll, visited) ?: return
        clearHint()
        controller.updateSession(next)
    }

    fun onCellDoubleTap(row: Int, col: Int) {
        if (controller.isFinalized) return
        val current = session ?: return
        val opened = applyStarBattleOpen(current, row, col) ?: return
        clearHint()
        lastOpenEvent = StarBattleOpenEvent(row, col, opened.wasCorrect)
        val stillPlaying = opened.session.status == StarBattleStatus.PLAYING
        controller.updateSession(opened.session, persist = stillPlaying)
        when (opened.session.status) {
            StarBattleStatus.WON -> controller.finishAsWin()
            StarBattleStatus.LOST -> controller.finishAsLoss(LossReason.HEARTS_EXHAUSTED)
            StarBattleStatus.PLAYING -> Unit
        }
    }

    fun endPuzzle() {
        clearHint()
        controller.endPuzzle()
    }

    fun restartPuzzle() {
        clearHint()
        controller.restartPuzzle()
    }
}
