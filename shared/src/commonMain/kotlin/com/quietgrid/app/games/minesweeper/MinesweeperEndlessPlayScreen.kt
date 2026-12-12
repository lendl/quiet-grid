package com.quietgrid.app.games.minesweeper

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.LogoGridLoader
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.app.ui.play.heartsInfo
import com.quietgrid.app.ui.play.playModeDockHeight
import com.quietgrid.app.ui.seasonal.rememberHalloweenActive
import com.quietgrid.engine.minesweeper.endless.WorldCell
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_endless_best_value
import com.quietgrid.shared.resources.minesweeper_endless_cleared_count
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val BUILD_LOADER_DELAY_MS = 300L

@Composable
fun MinesweeperEndlessPlayScreen(
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (MinesweeperEndlessResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        MinesweeperEndlessViewModel(graph.sessionRepository, graph.statsRepository, graph.appForeground, resume)
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    val haptics = rememberHapticController()

    MinesweeperEndlessPlayContent(
        session = viewModel.session,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds),
        playFresh = !resume,
        building = viewModel.building,
        revealMines = viewModel.revealMines,
        inputMode = viewModel.inputMode,
        flagModeAvailable = viewModel.flagModeAvailable,
        onInputModeChange = viewModel::selectInputMode,
        onBack = onBack,
        onEndRun = { viewModel.endRun() },
        onTap = { cell -> haptics.tapFeedback(); viewModel.onCellPress(cell, longPress = false) },
        onLongPress = { cell -> haptics.tapFeedback(); viewModel.onCellPress(cell, longPress = true) },
        onCameraChanged = { viewModel.onCameraChanged(it) },
        halloween = rememberHalloweenActive(),
    )
}

@Composable
fun MinesweeperEndlessPlayContent(
    session: MinesweeperEndlessSession?,
    timer: PlayTimer?,
    playFresh: Boolean,
    building: Boolean,
    revealMines: Boolean,
    inputMode: MinesweeperInputMode,
    flagModeAvailable: Boolean,
    onInputModeChange: (MinesweeperInputMode) -> Unit,
    onBack: () -> Unit,
    onEndRun: () -> Unit,
    onTap: (WorldCell) -> Unit,
    onLongPress: (WorldCell) -> Unit,
    onCameraChanged: (MinesweeperEndlessCamera) -> Unit,
    halloween: Boolean = false,
) {
    GamePlayScaffold(
        gameId = GameId.MINESWEEPER,
        timer = timer,
        onBack = onBack,
        onEndPuzzle = onEndRun,
        boardFillsSlot = true,
        rulesContent = MinesweeperEndlessQuickStart,
        info = if (session == null) {
            emptyList()
        } else {
            buildList {
                add(heartsInfo(session.hearts, MINESWEEPER_ENDLESS_HEARTS, session.heartShake))
                add(InfoItem.Label(stringResource(Res.string.minesweeper_endless_cleared_count, session.score), emphasized = true))
                if (session.bestAtStart > 0) {
                    add(InfoItem.Label(stringResource(Res.string.minesweeper_endless_best_value, session.bestAtStart)))
                }
            }
        },
        dockHeight = ::playModeDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                MinesweeperModeDock(sizeClass, inputMode, flagModeAvailable, onInputModeChange)
            }
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = playFresh, zoomable = false, showFrame = false) {
                if (session != null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        MinesweeperEndlessGrid(
                            world = session.world,
                            camera = session.camera,
                            revealMines = revealMines,
                            onCameraChanged = onCameraChanged,
                            onTap = onTap,
                            onLongPress = onLongPress,
                            modifier = Modifier.fillMaxSize(),
                            halloween = halloween,
                        )
                        if (building) DelayedBuildLoader()
                    }
                }
            }
        },
    )
}

@Composable
private fun DelayedBuildLoader() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(BUILD_LOADER_DELAY_MS)
        visible = true
    }
    if (visible) LogoGridLoader()
}
