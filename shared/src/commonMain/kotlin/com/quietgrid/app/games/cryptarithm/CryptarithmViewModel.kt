package com.quietgrid.app.games.cryptarithm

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
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.LossReason
import com.quietgrid.app.session.PuzzleAdapter
import com.quietgrid.app.session.PuzzleOutcome
import com.quietgrid.app.session.PuzzleSessionController
import com.quietgrid.engine.cryptarithm.CryptarithmHint
import com.quietgrid.engine.cryptarithm.CryptarithmLineStatus
import com.quietgrid.engine.cryptarithm.cryptarithmAllowsFreeChoice
import com.quietgrid.engine.cryptarithm.cryptarithmForm
import com.quietgrid.engine.cryptarithm.findCryptarithmHint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

data class CryptarithmResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
    val journeySignals: JourneySignals = JourneySignals(0, 0),
)

data class CryptarithmLineEvent(val id: Int, val equationIndex: Int, val correct: Boolean)

data class CryptarithmFlash(val id: Int, val letter: Char)

class CryptarithmPuzzleAdapter(
    private val files: BundledFiles,
    private val historyStore: PlayHistoryStore,
    private val puzzles: CryptarithmPuzzles = CryptarithmPuzzleBank,
) : PuzzleAdapter<CryptarithmSession, CryptarithmResult> {
    override val gameId: GameId = GameId.CRYPTARITHM

    override suspend fun freshSession(difficulty: Difficulty): CryptarithmSession? {
        val recentIds = historyStore.recentlyPlayedPuzzleIds(gameId, difficulty)
        return puzzles.randomPuzzle(files, difficulty, recentIds)?.let(::createCryptarithmSession)
    }

    override suspend fun journeySession(difficulty: Difficulty, puzzleId: String, transform: Int): CryptarithmSession? =
        puzzles.puzzleById(files, difficulty, puzzleId)?.let { createCryptarithmSession(cryptarithmForm(it, transform)) }

    override fun journeySignals(session: CryptarithmSession): JourneySignals = JourneySignals(session.hintsUsed, session.mistakes)

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): CryptarithmSession? = runCatching {
        val persisted = json.decodeFromString(CryptarithmPersistedSession.serializer(), payload)
        if (persisted.status != CryptarithmStatus.PLAYING.name) return@runCatching null
        persisted.toSession()
    }.getOrNull()

    override fun difficultyOf(session: CryptarithmSession): Difficulty = Difficulty.fromKey(session.entry.difficulty)

    override fun hasMeaningfulProgress(session: CryptarithmSession): Boolean =
        session.digits.keys.any { it !in session.puzzle.givens }

    override fun encode(session: CryptarithmSession): String =
        json.encodeToString(CryptarithmPersistedSession.serializer(), session.toPersisted())

    override fun puzzleIdOf(session: CryptarithmSession): String? = session.entry.id

    override fun scoreOnWin(session: CryptarithmSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        cryptarithmScore(difficulty, session.hintsUsed, session.mistakes, elapsedSeconds)

    override fun buildResult(session: CryptarithmSession?, outcome: PuzzleOutcome): CryptarithmResult = CryptarithmResult(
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

class CryptarithmPlayViewModel(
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
    puzzles: CryptarithmPuzzles = CryptarithmPuzzleBank,
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = CryptarithmPuzzleAdapter(files, historyRepository, puzzles),
        isAppForeground = appForeground::isForeground,
        animationsEnabled = motion::animationsEnabled,
        journeyStore = journeyStore,
        badgeStore = badgeStore,
    )

    val session get() = controller.session
    val elapsedSeconds get() = controller.elapsedSeconds
    val restarting get() = controller.restarting
    val inJourney get() = controller.journey != null
    val result = controller.result
    val finishing = controller.finishing
    val restarts = controller.restarts

    var showMistakes = true

    var lineEvents by mutableStateOf<List<CryptarithmLineEvent>>(emptyList())
        private set
    var flash by mutableStateOf<CryptarithmFlash?>(null)
        private set
    var hint by mutableStateOf<CryptarithmHint?>(null)
        private set
    var notice by mutableStateOf(false)
        private set
    var isComputingHint by mutableStateOf(false)
        private set

    var hintDispatcher: CoroutineDispatcher = Dispatchers.Default
    private var hintJob: Job? = null
    private var eventSeq = 0

    init {
        controller.start(requestedDifficulty, resume, journey = journey)
    }

    private fun playing(): CryptarithmSession? = session?.takeIf { !controller.isFinalized }

    private fun cancelHint() {
        hintJob?.cancel()
        hintJob = null
        isComputingHint = false
        hint = null
    }

    fun onLetter(letter: Char) {
        val current = playing() ?: return
        controller.updateSession(selectCryptarithmLetter(current, letter), persist = false)
    }

    fun onToggleNotes() {
        val current = playing() ?: return
        controller.updateSession(toggleCryptarithmNoteMode(current), persist = false)
    }

    fun onDigit(digit: Int) {
        val current = playing() ?: return
        if (current.noteMode) {
            val noted = toggleCryptarithmNote(current, digit)
            if (noted != current) controller.updateSession(noted)
            return
        }
        val move = placeCryptarithmDigit(current, digit, checkLines = showMistakes)
        if (move.session == current) return
        cancelHint()
        if (move.checkedLines.isNotEmpty()) {
            val fresh = move.checkedLines.map { (index, status) ->
                CryptarithmLineEvent(++eventSeq, index, correct = status == CryptarithmLineStatus.TRUE)
            }
            val replaced = fresh.map { it.equationIndex }.toSet()
            lineEvents = lineEvents.filter { it.equationIndex !in replaced } + fresh
        }
        move.emptied?.let { flash = CryptarithmFlash(++eventSeq, it) }
        val solved = move.session.status == CryptarithmStatus.SOLVED
        notice = !solved && !showMistakes && isCryptarithmBoardFull(move.session)
        controller.updateSession(move.session, persist = !solved)
        if (solved) controller.finishAsWin()
    }

    fun onClear() {
        val current = playing() ?: return
        val next = clearCryptarithmLetter(current)
        if (next == current) return
        cancelHint()
        notice = false
        controller.updateSession(next)
    }

    fun onUndo() {
        val current = playing() ?: return
        val next = undoCryptarithm(current)
        if (next == current) return
        cancelHint()
        notice = false
        controller.updateSession(next)
    }

    fun onHint() {
        val current = playing() ?: return
        if (isComputingHint) return
        isComputingHint = true
        val allowFreeChoice = cryptarithmAllowsFreeChoice(current.entry.difficulty)
        hintJob = viewModelScope.launch {
            val found = withContext(hintDispatcher) {
                findCryptarithmHint(current.puzzle, current.digits, current.placedOrder, current.hintMemory, allowFreeChoice)
            }
            isComputingHint = false
            if (found == null || controller.isFinalized || session != current) return@launch
            hint = found
            controller.updateSession(useCryptarithmHint(current, found))
        }
    }

    fun onDismissHint() {
        hint = null
    }

    fun endPuzzle() = controller.endPuzzle()

    fun restartPuzzle() {
        cancelHint()
        controller.restartPuzzle()
    }
}
