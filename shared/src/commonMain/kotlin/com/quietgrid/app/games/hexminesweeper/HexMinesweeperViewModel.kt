package com.quietgrid.app.games.hexminesweeper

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
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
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
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

data class HexMinesweeperResult(
    val difficulty: Difficulty,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val lossReason: LossReason?,
    val isFirstSolve: Boolean = false,
    val isNewHighScore: Boolean = false,
)

private class HexMinesweeperPuzzleAdapter(
    private val startInputMode: suspend () -> MinesweeperInputMode,
) : PuzzleAdapter<HexMinesweeperSession, HexMinesweeperResult> {
    override val gameId: GameId = GameId.HEXMINESWEEPER

    override suspend fun freshSession(difficulty: Difficulty): HexMinesweeperSession =
        createHexMinesweeperSession(difficulty, startInputMode())

    override suspend fun restoreSession(payload: String, elapsedSeconds: Double): HexMinesweeperSession? {
        val persisted = runCatching { json.decodeFromString(HexMinesweeperPersistedSession.serializer(), payload) }.getOrNull()
            ?: return null
        if (persisted.board.status != HexMinesweeperStatus.PLAYING) return null
        return HexMinesweeperSession(persisted.puzzle, persisted.board, persisted.hintsUsed, persisted.inputMode)
    }

    override fun difficultyOf(session: HexMinesweeperSession): Difficulty = Difficulty.fromKey(session.puzzle.difficulty)

    override fun hasMeaningfulProgress(session: HexMinesweeperSession): Boolean = hexMinesweeperHasMeaningfulProgress(session)

    override fun encode(session: HexMinesweeperSession): String =
        json.encodeToString(
            HexMinesweeperPersistedSession.serializer(),
            HexMinesweeperPersistedSession(session.puzzle, session.board, session.hintsUsed, session.inputMode),
        )

    override fun badgeFacts(session: HexMinesweeperSession): BadgeFacts =
        BadgeFacts(hintsUsed = session.hintsUsed, allMinesFlagged = hexMinesweeperAllMinesFlagged(session.board))

    override fun scoreOnWin(session: HexMinesweeperSession, difficulty: Difficulty, elapsedSeconds: Int): Int =
        hexMinesweeperScore(difficulty, elapsedSeconds)

    override fun buildResult(session: HexMinesweeperSession?, outcome: PuzzleOutcome): HexMinesweeperResult =
        HexMinesweeperResult(
            difficulty = outcome.difficulty,
            solved = outcome.solved,
            score = outcome.score,
            elapsedSeconds = outcome.elapsedSeconds,
            lossReason = outcome.lossReason,
            isFirstSolve = outcome.isFirstSolve,
            isNewHighScore = outcome.isNewHighScore,
        )
}

class HexMinesweeperPlayViewModel(
    sessionRepository: SessionStore,
    statsRepository: StatsStore,
    historyRepository: PlayHistoryStore,
    badgeStore: BadgeStore,
    appForeground: AppForeground,
    motion: MotionSettings,
    requestedDifficulty: Difficulty,
    resume: Boolean,
    startInputMode: suspend () -> MinesweeperInputMode = { MinesweeperInputMode.REVEAL },
) : ViewModel() {

    private val controller = PuzzleSessionController(
        scope = viewModelScope,
        sessionStore = sessionRepository,
        statsStore = statsRepository,
        historyStore = historyRepository,
        adapter = HexMinesweeperPuzzleAdapter(startInputMode),
        isAppForeground = appForeground::isForeground,
        animationsEnabled = motion::animationsEnabled,
        badgeStore = badgeStore,
    )

    val session get() = controller.session
    val elapsedSeconds get() = controller.elapsedSeconds
    val result = controller.result
    val finishing = controller.finishing

    var hint by mutableStateOf<HexMinesweeperHint?>(null)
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
        hint = null
    }

    fun selectInputMode(mode: MinesweeperInputMode) {
        val current = session ?: return
        if (current.inputMode == mode) return
        controller.updateSession(current.copy(inputMode = mode))
    }

    fun onCellPress(row: Int, col: Int, longPress: Boolean) {
        val current = session ?: return
        val revealed = current.board.cells.getOrNull(row)?.getOrNull(col)?.state == HexMinesweeperCellState.REVEALED
        if (minesweeperPressFlags(inputMode, longPress, revealed)) onToggleFlag(row, col) else onReveal(row, col)
    }

    fun onReveal(row: Int, col: Int) {
        val current = session ?: return
        if (generationJob?.isActive == true) return
        if (current.board.generated) {
            commitBoard(current, revealHexMinesweeperCell(current.board, current.puzzle, row, col))
            return
        }
        generationJob = viewModelScope.launch {
            val nextBoard = withContext(generationDispatcher) { revealHexMinesweeperCell(current.board, current.puzzle, row, col) }
            val latest = session
            if (!controller.isFinalized && latest?.board == current.board) commitBoard(latest, nextBoard)
        }
    }

    fun onToggleFlag(row: Int, col: Int) {
        val current = session ?: return
        if (generationJob?.isActive == true) return
        commitBoard(current, toggleHexMinesweeperFlag(current.board, row, col))
    }

    private fun commitBoard(current: HexMinesweeperSession, nextBoard: HexMinesweeperBoard) {
        if (nextBoard == current.board) return
        clearHint()
        val updated = current.copy(board = nextBoard)
        when (nextBoard.status) {
            HexMinesweeperStatus.WON -> {
                controller.updateSession(updated, persist = false)
                controller.finishAsWin()
            }
            HexMinesweeperStatus.LOST -> {
                controller.updateSession(updated, persist = false)
                controller.finishAsLoss(LossReason.RULE_FAILURE)
            }
            HexMinesweeperStatus.PLAYING -> controller.updateSession(updated)
        }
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
            val next = withContext(hintDispatcher) { getHexMinesweeperHint(current.board) }
            isComputingHint = false
            val latest = session
            if (!controller.isFinalized && latest?.board == current.board) {
                hint = next
                controller.updateSession(hexMinesweeperRecordHint(latest))
            }
        }
    }

    fun endPuzzle() = controller.endPuzzle()
}
