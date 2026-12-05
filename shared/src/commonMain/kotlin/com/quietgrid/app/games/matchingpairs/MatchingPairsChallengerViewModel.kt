package com.quietgrid.app.games.matchingpairs

import androidx.compose.runtime.getValue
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
import com.quietgrid.app.session.tick
import com.quietgrid.engine.matchingpairs.MatchingPairsFlipOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MatchingPairsChallengerViewModel(
    private val files: BundledFiles,
    statsStore: StatsStore,
    historyStore: PlayHistoryStore,
    appForeground: AppForeground,
    private val puzzles: MatchingPairsPuzzles = MatchingPairsPuzzleBank,
) : ViewModel() {

    private val controller = ChallengerRunController<MatchingPairsChallengerSession>(
        scope = viewModelScope,
        gameId = GameId.MATCHINGPAIRS,
        statsStore = statsStore,
        historyStore = historyStore,
        appForeground = appForeground,
        tick = { it.tick() },
    )

    val session get() = controller.session
    val result = controller.result

    var lastFlip by mutableStateOf<MatchingPairsFlipEvent?>(null)
        private set

    private var flipSeq = 0
    private var closeJob: Job? = null

    init {
        viewModelScope.launch {
            val firstPuzzle = puzzles.randomPuzzle(files, Difficulty.EASY, pairs = matchingPairsChallengerPairs(Difficulty.EASY))
            if (firstPuzzle != null) {
                controller.start(createInitialMatchingPairsChallengerSession(firstPuzzle))
            }
        }
    }

    fun onCardTap(position: Int) {
        if (controller.isFinalized) return
        val current = session ?: return
        val (updated, tap) = applyMatchingPairsChallengerTap(current, position)
        val outcome = tap.flip.outcome
        if (outcome == MatchingPairsFlipOutcome.IGNORED) return
        closeJob?.cancel()
        lastFlip = MatchingPairsFlipEvent(++flipSeq, outcome)
        controller.session = updated
        when (outcome) {
            MatchingPairsFlipOutcome.MISMATCH, MatchingPairsFlipOutcome.MISTAKE -> closeJob = viewModelScope.launch {
                delay(MATCHINGPAIRS_MISMATCH_SHOW_MS)
                val showing = session ?: return@launch
                if (!controller.isFinalized) controller.session = closeMatchingPairsChallengerMismatch(showing)
            }
            MatchingPairsFlipOutcome.SOLVED -> onSolved(updated)
            MatchingPairsFlipOutcome.FIRST, MatchingPairsFlipOutcome.MATCH, MatchingPairsFlipOutcome.IGNORED -> Unit
        }
    }

    private fun onSolved(solved: MatchingPairsChallengerSession) {
        val (nextTier, nextSolvesInTier) = challengerTierAfterSolve(MATCHINGPAIRS_CHALLENGER_CONFIG, solved.tier, solved.solvesInTier)
        viewModelScope.launch {
            val nextPuzzle = puzzles.randomPuzzle(files, nextTier, solved.servedPuzzleIds, matchingPairsChallengerPairs(nextTier))
            if (nextPuzzle == null || nextPuzzle.id in solved.servedPuzzleIds) {
                controller.finalizeRun(creditMatchingPairsChallengerSolve(solved), "bank_exhausted")
            } else {
                controller.session = advanceMatchingPairsChallengerAfterSolve(solved, nextTier, nextSolvesInTier, nextPuzzle)
            }
        }
    }

    fun endRun() {
        closeJob?.cancel()
        controller.endRun()
    }
}
