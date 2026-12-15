package com.quietgrid.app.games.starbattle

import com.quietgrid.app.ui.analyzer.AnalyzerState
import com.quietgrid.app.ui.analyzer.AnalyzerViewModel
import com.quietgrid.app.ui.analyzer.buildAnalyzerState
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class StarBattleAnalyzerViewModel(
    private val snapshot: String?,
) : AnalyzerViewModel<StarBattlePuzzleEntry, List<List<StarBattleCellState>>, StarBattleHint>() {

    override fun detailFrameCount(hint: StarBattleHint): Int = starBattleDetailFrameCount(hint)

    override fun computeInitialState(): AnalyzerState<StarBattlePuzzleEntry, List<List<StarBattleCellState>>, StarBattleHint> {
        val persisted = snapshot?.let { runCatching { json.decodeFromString<StarBattlePersistedSession>(it) }.getOrNull() }
            ?: return AnalyzerState.LoadFailed
        val puzzle = persisted.puzzle
        val cells = runCatching { decodeStarBattleCells(persisted.cells, puzzle.size) }.getOrNull()
            ?: return AnalyzerState.LoadFailed

        return buildAnalyzerState(
            puzzle = puzzle,
            initialBoard = withoutWrongStarBattleMarks(puzzle, cells),
            isSolved = { board -> isStarBattleSolved(puzzle, board) },
            nextHint = { current -> findStarBattleCellsHint(puzzle, current) },
            applyHint = ::applyStarBattleHintToCells,
        )
    }
}
