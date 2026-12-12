package com.quietgrid.app.games.minesweeper

import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.badges.BadgeFacts
import com.quietgrid.app.data.BadgeStore
import com.quietgrid.app.data.PlayHistoryStore
import com.quietgrid.app.data.SessionStore
import com.quietgrid.app.data.StatsStore
import com.quietgrid.app.session.LossReason
import com.quietgrid.app.session.PuzzleAdapter
import com.quietgrid.app.session.PuzzleOutcome
import com.quietgrid.app.session.PuzzleSessionController
import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import com.quietgrid.app.ui.minesweeper.minesweeperPressFlags
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

data class MinesweeperResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
)

private class MinesweeperPuzzleAdapter(
    private val betaGamesEnabled: suspend () -> Boolean,
    private val startInputMode: suspend () -> MinesweeperInputMode,
) : PuzzleAdapter<MinesweeperSession, MinesweeperResult> {
    override val gameId: GameId = GameId.MINESWEEPER

    override suspend fun freshSession(difficulty: Difficulty): MinesweeperSession =
        createMinesweeperSession(difficulty, betaGamesEnabled(), startInputMode())

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): MinesweeperSession? {
        val persisted = runCatching { json.decodeFromString<MinesweeperPersistedSession>(payload) }.getOrNull()
            ?: return null
        if (persisted.board.status != MinesweeperStatus.PLAYING) return null
        return MinesweeperSession(puzzle = persisted.puzzle, board = persisted.board, hintsUsed = persisted.hintsUsed, inputMode = persisted.inputMode)
    }

    override fun difficultyOf(session: MinesweeperSession): Difficulty = Difficulty.fromKey(session.puzzle.difficulty)

    override fun hasMeaningfulProgress(session: MinesweeperSession): Boolean =
        minesweeperHasMeaningfulProgress(session)

    override fun encode(session: MinesweeperSession): String =
        json.encodeToString(
            MinesweeperPersistedSession(puzzle = session.puzzle, board = session.board, hintsUsed = session.hintsUsed, inputMode = session.inputMode),
        )

    override fun badgeFacts(session: MinesweeperSession): BadgeFacts =
        BadgeFacts(hintsUsed = session.hintsUsed, allMinesFlagged = minesweeperAllMinesFlagged(session.board))

    override fun scoreOnWin(session: MinesweeperSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        minesweeperScore(difficulty, elapsedSeconds)

    override fun buildResult(session: MinesweeperSession?, outcome: PuzzleOutcome): MinesweeperResult =
        MinesweeperResult(
            difficulty = outcome.difficulty,
            solved = outcome.solved,
            score = outcome.score,
            elapsedSeconds = outcome.elapsedSeconds,
            lossReason = outcome.lossReason,
            isFirstSolve = outcome.isFirstSolve,
            isNewHighScore = outcome.isNewHighScore,
        )
}

class MinesweeperPlayViewModel(
    sessionRepository: SessionStore,
    statsRepository: StatsStore,
    historyRepository: PlayHistoryStore,
    badgeStore: BadgeStore,
    appForeground: AppForeground,
    motion: MotionSettings,
    requestedDifficulty: Difficulty,
    resume: Boolean,
    betaGamesEnabled: suspend () -> Boolean = { false },
    startInputMode: suspend () -> MinesweeperInputMode = { MinesweeperInputMode.REVEAL },
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = MinesweeperPuzzleAdapter(betaGamesEnabled, startInputMode),
        isAppForeground = appForeground::isForeground,
        animationsEnabled = motion::animationsEnabled,
        badgeStore = badgeStore,
    )

    val session get() = controller.session
    val elapsedSeconds get() = controller.elapsedSeconds
    val result = controller.result
    val finishing = controller.finishing

    var nextMoveHint by mutableStateOf<MinesweeperNextMoveHint?>(null)
        private set
    var isComputingHint by mutableStateOf(false)
        private set
    val inputMode: MinesweeperInputMode get() = session?.inputMode ?: MinesweeperInputMode.REVEAL

    var hintDispatcher: CoroutineDispatcher = Dispatchers.Default
    private var hintJob: Job? = null
    var generationDispatcher: CoroutineDispatcher = Dispatchers.Default
    private var generationJob: Job? = null

    init {
        controller.start(requestedDifficulty, resume)
    }

    private fun clearHint() {
        hintJob?.cancel()
        hintJob = null
        isComputingHint = false
        nextMoveHint = null
    }

    fun selectInputMode(mode: MinesweeperInputMode) {
        val current = session ?: return
        if (current.inputMode == mode) return
        controller.updateSession(current.copy(inputMode = mode))
    }

    fun onCellPress(row: Int, col: Int, longPress: Boolean) {
        val current = session ?: return
        val revealed = current.board.cells.getOrNull(row)?.getOrNull(col)?.state == MinesweeperCellState.REVEALED
        if (minesweeperPressFlags(inputMode, longPress, revealed)) onToggleFlag(row, col) else onReveal(row, col)
    }

    fun onReveal(row: Int, col: Int) {
        val current = session ?: return
        if (generationJob?.isActive == true) return
        if (current.board.generated) {
            commitBoard(current, revealMinesweeperCell(current.board, current.puzzle, row, col))
            return
        }
        generationJob = viewModelScope.launch {
            val nextBoard = withContext(generationDispatcher) { revealMinesweeperCell(current.board, current.puzzle, row, col) }
            val latest = session
            if (!controller.isFinalized && latest?.board == current.board) commitBoard(latest, nextBoard)
        }
    }

    fun onToggleFlag(row: Int, col: Int) {
        val current = session ?: return
        if (generationJob?.isActive == true) return
        commitBoard(current, toggleMinesweeperFlag(current.board, row, col))
    }

    private fun commitBoard(current: MinesweeperSession, nextBoard: MinesweeperBoard) {
        if (nextBoard == current.board) return
        clearHint()
        applyBoard(current, nextBoard)
    }

    fun toggleNextMoveHint() {
        if (controller.isFinalized || isComputingHint) return
        if (nextMoveHint != null) {
            clearHint()
            return
        }
        val current = session ?: return
        isComputingHint = true
        hintJob = viewModelScope.launch {
            val hint = withContext(hintDispatcher) { getMinesweeperNextMoveHint(current.board) }
            isComputingHint = false
            val latest = session
            if (!controller.isFinalized && latest?.board == current.board) {
                nextMoveHint = hint
                if (hint != null) controller.updateSession(minesweeperRecordHint(latest))
            }
        }
    }

    private fun applyBoard(current: MinesweeperSession, nextBoard: MinesweeperBoard) {
        val updated = current.copy(board = nextBoard)
        when (nextBoard.status) {
            MinesweeperStatus.WON -> {
                controller.updateSession(updated, persist = false)
                controller.finishAsWin()
            }
            MinesweeperStatus.LOST -> {
                controller.updateSession(updated, persist = false)
                controller.finishAsLoss(LossReason.RULE_FAILURE)
            }
            MinesweeperStatus.PLAYING -> controller.updateSession(updated)
        }
    }

    fun endPuzzle() = controller.endPuzzle()
}
