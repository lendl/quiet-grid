package com.quietgrid.app.ui.minesweeper

import com.quietgrid.app.games.InputModeOption
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_input_mode_flag
import com.quietgrid.shared.resources.minesweeper_input_mode_reveal

enum class MinesweeperInputMode { REVEAL, FLAG }

val MINESWEEPER_START_INPUT_MODES = listOf(
    InputModeOption(MinesweeperInputMode.REVEAL.name, Res.string.minesweeper_input_mode_reveal),
    InputModeOption(MinesweeperInputMode.FLAG.name, Res.string.minesweeper_input_mode_flag),
)

fun minesweeperInputModeOf(key: String?): MinesweeperInputMode =
    MinesweeperInputMode.entries.firstOrNull { it.name == key } ?: MinesweeperInputMode.REVEAL

fun minesweeperPressFlags(mode: MinesweeperInputMode, longPress: Boolean, revealed: Boolean): Boolean =
    if (revealed) longPress else longPress != (mode == MinesweeperInputMode.FLAG)
