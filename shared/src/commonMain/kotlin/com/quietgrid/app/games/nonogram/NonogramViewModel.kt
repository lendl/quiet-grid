package com.quietgrid.app.games.nonogram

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
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.transformed
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

data class NonogramResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
    val solution: List<List<Boolean>> = emptyList(),
    val journeySignals: JourneySignals = JourneySignals(0, 0),
)

class NonogramPuzzleAdapter(
    private val files: BundledFiles,
    private val historyStore: PlayHistoryStore,
    private val puzzles: NonogramPuzzles = NonogramPuzzleBank,
) : PuzzleAdapter<NonogramSession, NonogramResult> {
    override val gameId: GameId = GameId.NONOGRAM

    override suspend fun freshSession(difficulty: Difficulty): NonogramSession? {
        val recentIds = historyStore.recentlyPlayedPuzzleIds(gameId, difficulty)
        val entry = puzzles.randomPuzzle(files, difficulty, recentIds) ?: return null
        return createNonogramSession(entry)
    }

    override suspend fun journeySession(difficulty: Difficulty, puzzleId: String, transform: Int): NonogramSession? =
        puzzles.puzzleById(files, difficulty, puzzleId)?.transformed(gridTransformById(transform))?.let(::createNonogramSession)

    override fun journeySignals(session: NonogramSession): JourneySignals = JourneySignals(session.hintsUsed, 0)

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): NonogramSession? {
        val persisted = runCatching { json.decodeFromString<NonogramPersistedSession>(payload) }.getOrNull() ?: return null
        val puzzle = buildNonogramPuzzle(persisted.entry)
        val cols = persisted.entry.cols
        return NonogramSession(
            puzzle = puzzle,
            board = List(persisted.entry.rows) { r -> List(cols) { c -> persisted.board[r * cols + c] } },
            solution = persisted.entry.solution,
            hintsUsed = persisted.hintsUsed,
            inputMode = persisted.inputMode,
        )
    }

    override fun difficultyOf(session: NonogramSession): Difficulty = Difficulty.fromKey(session.puzzle.difficulty)

    override fun hasMeaningfulProgress(session: NonogramSession): Boolean = nonogramHasMeaningfulProgress(session)

    override fun encode(session: NonogramSession): String {
        val entry = NonogramPuzzleEntry(
            id = session.puzzle.id,
            difficulty = session.puzzle.difficulty,
            rows = session.puzzle.rows,
            cols = session.puzzle.cols,
            solution = session.solution,
        )
        return json.encodeToString(
            NonogramPersistedSession(entry = entry, board = session.board.flatten(), hintsUsed = session.hintsUsed, inputMode = session.inputMode),
        )
    }

    override fun puzzleIdOf(session: NonogramSession): String? = session.puzzle.id

    override fun scoreOnWin(session: NonogramSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        nonogramScore(elapsedSeconds)

    override fun buildResult(session: NonogramSession?, outcome: PuzzleOutcome): NonogramResult = NonogramResult(
        difficulty = outcome.difficulty,
        solved = outcome.solved,
        score = outcome.score,
        elapsedSeconds = outcome.elapsedSeconds,
        lossReason = outcome.lossReason,
        isFirstSolve = outcome.isFirstSolve,
        isNewHighScore = outcome.isNewHighScore,
        solution = session?.solution ?: emptyList(),
        journeySignals = outcome.journeySignals,
    )
}

class NonogramPlayViewModel(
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
    puzzles: NonogramPuzzles = NonogramPuzzleBank,
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = NonogramPuzzleAdapter(files, historyRepository, puzzles),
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

    val inputMode: NonogramInputMode get() = session?.inputMode ?: NonogramInputMode.FILL
    var nextMoveHint by mutableStateOf<NonogramNextMoveHint?>(null)
        private set
    var nextMoveHintActive by mutableStateOf(false)
        private set
    var isComputingHint by mutableStateOf(false)
        private set
    var activeCell by mutableStateOf<Pair<Int, Int>?>(null)
        private set
    var canUndo by mutableStateOf(false)
        private set
    var mistakeNotice by mutableStateOf<NonogramMistakeNotice?>(null)
        private set

    var hintDispatcher: CoroutineDispatcher = Dispatchers.Default
    var showMistakes = true
    private var hintJob: Job? = null
    private val undoHistory = NonogramUndoHistory()
    private val progressCache = NonogramClueProgressCache()

    val clueProgress: NonogramClueProgress?
        get() = session?.let(progressCache::progressFor)

    init {
        controller.start(requestedDifficulty, resume, journey = journey)
    }

    private fun clearHint() {
        hintJob?.cancel()
        hintJob = null
        isComputingHint = false
        nextMoveHintActive = false
        nextMoveHint = null
    }

    fun selectInputMode(mode: NonogramInputMode) {
        val current = session ?: return
        if (controller.isFinalized || current.inputMode == mode) return
        controller.updateSession(current.copy(inputMode = mode))
    }

    fun onCellTap(row: Int, col: Int) {
        val current = session ?: return
        val updated = applyNonogramTap(current, row, col, inputMode) ?: return
        commitMove(current, updated, row to col)
    }

    fun onDragPaint(cells: List<Pair<Int, Int>>) {
        val current = session ?: return
        if (cells.isEmpty()) return
        val value = if (inputMode == NonogramInputMode.FILL) 1 else 0
        val updated = applyNonogramPaint(current, cells, value) ?: return
        commitMove(current, updated, cells.last())
    }

    fun onUndo() {
        if (controller.isFinalized) return
        val current = session ?: return
        val previous = undoHistory.pop() ?: return
        canUndo = undoHistory.isNotEmpty
        clearHint()
        mistakeNotice = null
        controller.updateSession(previous.copy(hintsUsed = current.hintsUsed, inputMode = current.inputMode))
    }

    private fun commitMove(current: NonogramSession, updated: NonogramSession, lastCell: Pair<Int, Int>) {
        if (controller.isFinalized) return
        undoHistory.push(current)
        canUndo = true
        clearHint()
        activeCell = lastCell
        val before = progressCache.progressFor(current)
        val after = progressCache.progressFor(updated)
        mistakeNotice = if (showMistakes) nonogramMistakeNotice(before, after) else null
        controller.updateSession(updated)
        checkSolved(updated)
    }

    fun toggleNextMoveHint() {
        if (controller.isFinalized || isComputingHint) return
        if (nextMoveHintActive) {
            clearHint()
            return
        }
        val current = session ?: return
        nextMoveHintActive = true
        isComputingHint = true
        activeCell = null
        mistakeNotice = null
        hintJob = viewModelScope.launch {
            val hint = withContext(hintDispatcher) { getNonogramNextMoveHint(current.puzzle, current.board, current.solution) }
            isComputingHint = false
            val latest = session
            if (!controller.isFinalized && latest?.board == current.board && nextMoveHintActive) {
                nextMoveHint = hint
                if (hint != null) controller.updateSession(latest.copy(hintsUsed = latest.hintsUsed + 1))
            }
        }
    }

    private fun checkSolved(current: NonogramSession) {
        if (isNonogramSolved(current.board, current.solution)) {
            controller.finishAsWin()
        }
    }

    fun endPuzzle() = controller.endPuzzle()

    fun restartPuzzle() {
        clearHint()
        undoHistory.clear()
        canUndo = false
        activeCell = null
        mistakeNotice = null
        controller.restartPuzzle()
    }
}
