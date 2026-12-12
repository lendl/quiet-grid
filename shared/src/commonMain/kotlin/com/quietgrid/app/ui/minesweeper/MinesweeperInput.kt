package com.quietgrid.app.ui.minesweeper

enum class MinesweeperInputMode { REVEAL, FLAG }

fun minesweeperPressFlags(mode: MinesweeperInputMode, longPress: Boolean, revealed: Boolean): Boolean =
    if (revealed) longPress else longPress != (mode == MinesweeperInputMode.FLAG)
