package com.quietgrid.app.games.matchingpairs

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
import com.quietgrid.engine.journey.gridTransformById
import com.quietgrid.engine.matchingpairs.MatchingPairsFlipOutcome
import com.quietgrid.engine.matchingpairs.transformed
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }
const val MATCHINGPAIRS_MISMATCH_SHOW_MS = 1000L

data class MatchingPairsResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val accuracyPct: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
    val journeySignals: JourneySignals = JourneySignals(0, 0),
)

data class MatchingPairsFlipEvent(val id: Int, val outcome: MatchingPairsFlipOutcome)

class MatchingPairsPuzzleAdapter(
    private val files: BundledFiles,
    private val historyStore: PlayHistoryStore,
    private val puzzles: MatchingPairsPuzzles,
) : PuzzleAdapter<MatchingPairsSession, MatchingPairsResult> {
    override val gameId: GameId = GameId.MATCHINGPAIRS

    override suspend fun freshSession(difficulty: Difficulty): MatchingPairsSession? {
        val recentIds = historyStore.recentlyPlayedPuzzleIds(gameId, difficulty)
        val puzzle = puzzles.randomPuzzle(files, difficulty, recentIds) ?: return null
        return createMatchingPairsSession(puzzle)
    }

    override suspend fun journeySession(difficulty: Difficulty, puzzleId: String, transform: Int): MatchingPairsSession? =
        puzzles.puzzleById(files, difficulty, puzzleId)?.transformed(gridTransformById(transform))?.let(::createMatchingPairsSession)

    override fun journeySignals(session: MatchingPairsSession): JourneySignals = JourneySignals(0, session.play.mistakes)

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): MatchingPairsSession? =
        runCatching { json.decodeFromString<MatchingPairsSession>(payload) }
            .getOrNull()
            ?.takeIf(::isRestorableMatchingPairsSession)
            ?.let(::matchingPairsSessionForSave)

    override fun difficultyOf(session: MatchingPairsSession): Difficulty = Difficulty.fromKey(session.puzzle.difficulty)

    override fun hasMeaningfulProgress(session: MatchingPairsSession): Boolean = session.play.turns > 0

    override fun encode(session: MatchingPairsSession): String = json.encodeToString(matchingPairsSessionForSave(session))

    override fun puzzleIdOf(session: MatchingPairsSession): String? = session.puzzle.id

    override fun scoreOnWin(session: MatchingPairsSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        matchingPairsSessionScore(session, elapsedSeconds)

    override fun buildResult(session: MatchingPairsSession?, outcome: PuzzleOutcome): MatchingPairsResult = MatchingPairsResult(
        difficulty = outcome.difficulty,
        solved = outcome.solved,
        score = outcome.score,
        accuracyPct = session?.let(::matchingPairsSessionAccuracy) ?: 0,
        elapsedSeconds = outcome.elapsedSeconds,
        lossReason = outcome.lossReason,
        isFirstSolve = outcome.isFirstSolve,
        isNewHighScore = outcome.isNewHighScore,
        journeySignals = outcome.journeySignals,
    )
}

class MatchingPairsPlayViewModel(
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
    puzzles: MatchingPairsPuzzles = MatchingPairsPuzzleBank,
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = MatchingPairsPuzzleAdapter(files, historyRepository, puzzles),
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

    var lastFlip by mutableStateOf<MatchingPairsFlipEvent?>(null)
        private set

    private var flipSeq = 0
    private var closeJob: Job? = null

    init {
        controller.start(requestedDifficulty, resume, journey = journey)
    }

    fun onCardTap(position: Int) {
        if (controller.isFinalized) return
        val current = session ?: return
        val tap = applyMatchingPairsTap(current, position)
        val outcome = tap.flip.outcome
        if (outcome == MatchingPairsFlipOutcome.IGNORED) return
        closeJob?.cancel()
        lastFlip = MatchingPairsFlipEvent(++flipSeq, outcome)
        when (outcome) {
            MatchingPairsFlipOutcome.FIRST -> controller.updateSession(tap.session, persist = false)
            MatchingPairsFlipOutcome.MATCH -> controller.updateSession(tap.session)
            MatchingPairsFlipOutcome.MISMATCH, MatchingPairsFlipOutcome.MISTAKE -> {
                controller.updateSession(tap.session)
                closeJob = viewModelScope.launch {
                    delay(MATCHINGPAIRS_MISMATCH_SHOW_MS)
                    val showing = session ?: return@launch
                    if (!controller.isFinalized) controller.updateSession(closeMatchingPairsMismatch(showing), persist = false)
                }
            }
            MatchingPairsFlipOutcome.SOLVED -> {
                controller.updateSession(tap.session, persist = false)
                controller.finishAsWin()
            }
            MatchingPairsFlipOutcome.IGNORED -> Unit
        }
    }

    fun endPuzzle() {
        closeJob?.cancel()
        controller.endPuzzle()
    }

    fun restartPuzzle() {
        closeJob?.cancel()
        lastFlip = null
        controller.restartPuzzle()
    }
}
