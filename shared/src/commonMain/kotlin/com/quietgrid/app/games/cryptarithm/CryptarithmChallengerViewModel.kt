package com.quietgrid.app.games.cryptarithm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.PlayHistoryStore
import com.quietgrid.app.data.StatsStore
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.ChallengerRunController
import com.quietgrid.app.session.challengerTierAfterSolve
import com.quietgrid.app.session.creditSolve
import com.quietgrid.app.session.tick
import com.quietgrid.engine.cryptarithm.CryptarithmLineStatus
import kotlinx.coroutines.launch

class CryptarithmChallengerViewModel(
    private val files: BundledFiles,
    statsStore: StatsStore,
    historyStore: PlayHistoryStore,
    appForeground: AppForeground,
    private val puzzles: CryptarithmPuzzles = CryptarithmPuzzleBank,
) : ViewModel() {

    private val controller = ChallengerRunController<CryptarithmChallengerSession>(
        scope = viewModelScope,
        gameId = GameId.CRYPTARITHM,
        statsStore = statsStore,
        historyStore = historyStore,
        appForeground = appForeground,
        tick = { it.tick() },
    )

    val session get() = controller.session
    val result = controller.result

    var lineEvents by mutableStateOf<List<CryptarithmLineEvent>>(emptyList())
        private set
    var flash by mutableStateOf<CryptarithmFlash?>(null)
        private set
    var wrongLineTrigger by mutableIntStateOf(0)
        private set

    private var eventSeq = 0

    init {
        viewModelScope.launch {
            val firstPuzzle = puzzles.randomPuzzle(files, Difficulty.EASY, challengerOnly = true)
            if (firstPuzzle != null) controller.start(createInitialCryptarithmChallengerSession(firstPuzzle))
        }
    }

    private fun playing(): CryptarithmChallengerSession? = session?.takeIf { !controller.isFinalized }

    private fun updatePuzzle(current: CryptarithmChallengerSession, next: CryptarithmSession) {
        if (next != current.puzzleSession) controller.session = current.copy(puzzleSession = next)
    }

    fun onLetter(letter: Char) {
        val current = playing() ?: return
        updatePuzzle(current, selectCryptarithmLetter(current.puzzleSession, letter))
    }

    fun onToggleNotes() {
        val current = playing() ?: return
        updatePuzzle(current, toggleCryptarithmNoteMode(current.puzzleSession))
    }

    fun onClear() {
        val current = playing() ?: return
        updatePuzzle(current, clearCryptarithmLetter(current.puzzleSession))
    }

    fun onUndo() {
        val current = playing() ?: return
        updatePuzzle(current, undoCryptarithm(current.puzzleSession))
    }

    fun onDigit(digit: Int) {
        val current = playing() ?: return
        if (current.puzzleSession.noteMode) {
            updatePuzzle(current, toggleCryptarithmNote(current.puzzleSession, digit))
            return
        }
        val applied = applyCryptarithmChallengerDigit(current, digit)
        if (applied.move.session == current.puzzleSession) return
        recordFeedback(applied.move)
        val next = applied.session
        controller.session = next
        when {
            next.livesRemaining <= 0 -> controller.finalizeRun(next, "hearts_exhausted")
            next.puzzleSession.status == CryptarithmStatus.SOLVED -> advance(next)
        }
    }

    private fun recordFeedback(move: CryptarithmMove) {
        if (move.checkedLines.isNotEmpty()) {
            val fresh = move.checkedLines.map { (index, status) ->
                CryptarithmLineEvent(++eventSeq, index, correct = status == CryptarithmLineStatus.TRUE)
            }
            val replaced = fresh.map { it.equationIndex }.toSet()
            lineEvents = lineEvents.filter { it.equationIndex !in replaced } + fresh
            if (fresh.any { !it.correct }) wrongLineTrigger++
        }
        move.emptied?.let { flash = CryptarithmFlash(++eventSeq, it) }
    }

    private fun advance(solved: CryptarithmChallengerSession) {
        val (nextTier, nextSolvesInTier) = challengerTierAfterSolve(CRYPTARITHM_CHALLENGER_CONFIG, solved.tier, solved.solvesInTier)
        viewModelScope.launch {
            val nextPuzzle = puzzles.randomPuzzle(files, nextTier, solved.servedPuzzleIds, challengerOnly = true)
            if (nextPuzzle == null || nextPuzzle.id in solved.servedPuzzleIds) {
                controller.finalizeRun(solved.creditSolve(cryptarithmChallengerPuzzleScore(solved)), "bank_exhausted")
            } else {
                lineEvents = emptyList()
                flash = null
                controller.session = advanceCryptarithmChallengerAfterSolve(solved, nextTier, nextSolvesInTier, nextPuzzle)
            }
        }
    }

    fun endRun() = controller.endRun()
}
