package com.quietgrid.app.games.minesweeper

import androidx.compose.runtime.Composable
import com.quietgrid.app.ui.components.GroupedButtonOption
import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import com.quietgrid.app.ui.play.PlayModeDock
import com.quietgrid.app.ui.play.PlaySizeClass
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_input_mode_flag
import com.quietgrid.shared.resources.minesweeper_input_mode_reveal
import org.jetbrains.compose.resources.stringResource

@Composable
fun MinesweeperModeDock(
    sizeClass: PlaySizeClass,
    mode: MinesweeperInputMode,
    flagModeAvailable: Boolean,
    onModeChange: (MinesweeperInputMode) -> Unit,
) {
    PlayModeDock(
        sizeClass = sizeClass,
        options = listOf(
            GroupedButtonOption(stringResource(Res.string.minesweeper_input_mode_reveal), icon = { MinesweeperRevealIcon() }),
            GroupedButtonOption(stringResource(Res.string.minesweeper_input_mode_flag), icon = { MinesweeperFlagIcon() }, enabled = flagModeAvailable),
        ),
        selectedIndex = if (mode == MinesweeperInputMode.FLAG) 1 else 0,
        onSelect = { index -> onModeChange(if (index == 1) MinesweeperInputMode.FLAG else MinesweeperInputMode.REVEAL) },
    )
}
