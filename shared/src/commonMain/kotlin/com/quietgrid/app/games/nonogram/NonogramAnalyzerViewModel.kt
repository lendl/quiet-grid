package com.quietgrid.app.games.nonogram

import com.quietgrid.app.ui.analyzer.AnalyzerState
import com.quietgrid.app.ui.analyzer.AnalyzerViewModel
import com.quietgrid.app.ui.analyzer.buildAnalyzerState
import com.quietgrid.engine.nonogram.NonogramGrid
import kotlin.random.Random
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }
private const val REPLAY_SEED = 1

class NonogramAnalyzerViewModel(
    private val snapshot: String?,
) : AnalyzerViewModel<NonogramPuzzle, NonogramGrid, NonogramNextMoveHint>() {

    override fun detailFrameCount(hint: NonogramNextMoveHint): Int = nonogramWhatIfFrameCount(hint)

    override fun computeInitialState(): AnalyzerState<NonogramPuzzle, NonogramGrid, NonogramNextMoveHint> {
        val persisted = snapshot?.let { runCatching { json.decodeFromString<NonogramPersistedSession>(it) }.getOrNull() }
            ?: return AnalyzerState.LoadFailed
        val session = runCatching { nonogramSessionOf(persisted) }.getOrNull() ?: return AnalyzerState.LoadFailed
        val random = Random(REPLAY_SEED)

        return buildAnalyzerState(
            puzzle = session.puzzle,
            initialBoard = withoutWrongNonogramCells(session.board, session.solution),
            isSolved = { board -> isNonogramSolved(board, session.solution) },
            nextHint = { board ->
                getNonogramNextMoveHint(session.puzzle, board, session.solution, random, explainWhatIf = true)
                    .takeUnless { it is NonogramInvalidBoardHint }
            },
            applyHint = ::applyNonogramHint,
        )
    }
}
