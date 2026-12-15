package com.quietgrid.app.games.starbattle

import com.quietgrid.app.ui.components.HintSpotlightTone
import com.quietgrid.app.ui.components.hintSpotlightTone
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.StarBattleUnit
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

const val STARBATTLE_STARTING_LIVES = 3

enum class StarBattleCellState { EMPTY, MARKED, LOCKED_CORRECT, LOCKED_WRONG }

enum class StarBattleStatus { PLAYING, WON, LOST }

data class StarBattleSession(
    val puzzle: StarBattlePuzzleEntry,
    val cells: List<List<StarBattleCellState>>,
    val lives: Int,
    val status: StarBattleStatus,
    val hintsUsed: Int = 0,
)

@Serializable
data class StarBattlePersistedSession(
    val puzzle: StarBattlePuzzleEntry,
    val cells: List<Int>,
    val lives: Int,
    val status: String,
    val hintsUsed: Int = 0,
)

fun createStarBattleSession(puzzle: StarBattlePuzzleEntry): StarBattleSession = StarBattleSession(
    puzzle = puzzle,
    cells = List(puzzle.size) { List(puzzle.size) { StarBattleCellState.EMPTY } },
    lives = STARBATTLE_STARTING_LIVES,
    status = StarBattleStatus.PLAYING,
)

data class StarBattleHintCopy(
    val titleRes: StringResource,
    val bodyRes: StringResource,
    val unitArgs: List<List<StarBattleUnit>> = emptyList(),
)

data class StarBattleHintHighlight(
    val focusCells: Set<Pair<Int, Int>>,
    val unitCells: Set<Pair<Int, Int>> = emptySet(),
    val crossCells: Set<Pair<Int, Int>> = emptySet(),
    val starCells: List<Pair<Int, Int>> = emptyList(),
    val numberedStars: Boolean = false,
) {
    fun toneOf(cell: Pair<Int, Int>): HintSpotlightTone = hintSpotlightTone(cell, focusCells, unitCells)
}
