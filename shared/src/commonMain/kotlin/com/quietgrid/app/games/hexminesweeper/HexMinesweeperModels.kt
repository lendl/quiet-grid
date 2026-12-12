package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import kotlinx.serialization.Serializable

enum class HexMinesweeperCellState { HIDDEN, REVEALED, FLAGGED }
enum class HexMinesweeperStatus { PLAYING, WON, LOST }

@Serializable
data class HexMinesweeperCell(
    val isMine: Boolean,
    val adjacentMines: Int = 0,
    val state: HexMinesweeperCellState = HexMinesweeperCellState.HIDDEN,
)

@Serializable
data class HexMinesweeperBoard(
    val rows: Int,
    val cols: Int,
    val mines: Int,
    val generated: Boolean,
    val cells: List<List<HexMinesweeperCell>>,
    val status: HexMinesweeperStatus,
)

@Serializable
data class HexMinesweeperPuzzle(
    val difficulty: String,
    val rows: Int,
    val cols: Int,
    val mines: Int,
)

data class HexMinesweeperSession(
    val puzzle: HexMinesweeperPuzzle,
    val board: HexMinesweeperBoard,
    val hintsUsed: Int = 0,
    val inputMode: MinesweeperInputMode = MinesweeperInputMode.REVEAL,
)

@Serializable
data class HexMinesweeperPersistedSession(
    val puzzle: HexMinesweeperPuzzle,
    val board: HexMinesweeperBoard,
    val hintsUsed: Int = 0,
    val inputMode: MinesweeperInputMode = MinesweeperInputMode.REVEAL,
)
