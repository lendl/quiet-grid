package com.quietgrid.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.theme.LocalIsDarkTheme
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.puzzle_play_loading
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private val BOARD_FRAME_SHAPE = RoundedCornerShape(20.dp)
private val BOARD_FRAME_PADDING = 8.dp
private val BOARD_FRAME_ELEVATION = 4.dp
private const val LOADING_REVEAL_DELAY_MS = 250L

val LocalBoardRestingInsets = compositionLocalOf { PaddingValues(0.dp) }

val LocalBoardCoveredArea = compositionLocalOf<Rect?> { null }

@Composable
fun PuzzleLoadingIndicator(modifier: Modifier = Modifier, revealDelayMillis: Long = LOADING_REVEAL_DELAY_MS) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(revealDelayMillis)
        revealed = true
    }
    AnimatedVisibility(visible = revealed, enter = fadeIn(tween(200)), modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LogoGridLoader()
            Text(
                stringResource(Res.string.puzzle_play_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PuzzleBoardContainerBox(
    visible: Boolean,
    playFresh: Boolean,
    zoomable: Boolean,
    onZoomChange: (Boolean) -> Unit,
    resetTrigger: Int,
    panTarget: Offset?,
    onVisibleBoundsChange: (Rect) -> Unit,
    flashTrigger: Int,
    showFrame: Boolean,
    singleFingerPan: Boolean,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val isDarkTheme = LocalIsDarkTheme.current
    var flashActive by remember { mutableStateOf(false) }
    LaunchedEffect(flashTrigger) {
        if (flashTrigger > 0) {
            flashActive = true
            delay(400)
            flashActive = false
        }
    }
    val errorColor = MaterialTheme.colorScheme.error
    val restColor = MaterialTheme.colorScheme.outline
    val borderColor = if (flashActive) errorColor else restColor
    val frameModifier = if (isDarkTheme) {
        Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), BOARD_FRAME_SHAPE)
            .border(
                if (flashActive) 2.dp else 1.dp,
                borderColor.copy(alpha = if (flashActive) 0.9f else 0.5f),
                BOARD_FRAME_SHAPE,
            )
    } else {
        Modifier
            .shadow(BOARD_FRAME_ELEVATION, BOARD_FRAME_SHAPE, clip = false)
            .background(MaterialTheme.colorScheme.surface, BOARD_FRAME_SHAPE)
            .border(if (flashActive) 3.dp else 2.dp, borderColor, BOARD_FRAME_SHAPE)
    }
    val restingInsets = LocalBoardRestingInsets.current
    val zooming = zoomable && LocalPinchZoomEnabled.current
    Box(if (zooming) modifier else modifier.padding(restingInsets), contentAlignment = Alignment.Center) {
        if (visible) {
            if (zooming) {
                BoardEntrance(playFresh = playFresh, modifier = Modifier.fillMaxSize()) {
                    ZoomableBoardSurface(
                        Modifier.fillMaxSize(),
                        onZoomChange = onZoomChange,
                        resetTrigger = resetTrigger,
                        panTarget = panTarget,
                        onVisibleBoundsChange = onVisibleBoundsChange,
                        singleFingerPan = singleFingerPan,
                        contentPadding = restingInsets,
                    ) {
                        Box(if (showFrame) frameModifier.padding(BOARD_FRAME_PADDING) else Modifier) {
                            content()
                        }
                    }
                }
            } else {
                BoardEntrance(playFresh = playFresh, modifier = Modifier.wrapContentSize()) {
                    Box(if (showFrame) frameModifier.padding(BOARD_FRAME_PADDING) else Modifier) {
                        content()
                    }
                }
            }
        } else {
            PuzzleLoadingIndicator()
        }
    }
}

@Composable
fun ColumnScope.PuzzleBoardContainer(
    visible: Boolean,
    playFresh: Boolean,
    flashTrigger: Int = 0,
    zoomable: Boolean = true,
    showFrame: Boolean = true,
    onZoomChange: (Boolean) -> Unit = {},
    resetTrigger: Int = 0,
    panTarget: Offset? = null,
    onVisibleBoundsChange: (Rect) -> Unit = {},
    singleFingerPan: Boolean = true,
    content: @Composable () -> Unit,
) {
    PuzzleBoardContainerBox(
        visible = visible,
        playFresh = playFresh,
        zoomable = zoomable,
        onZoomChange = onZoomChange,
        resetTrigger = resetTrigger,
        panTarget = panTarget,
        onVisibleBoundsChange = onVisibleBoundsChange,
        flashTrigger = flashTrigger,
        showFrame = showFrame,
        singleFingerPan = singleFingerPan,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        content = content,
    )
}

@Composable
fun BoxScope.PuzzleBoardContainer(
    visible: Boolean,
    playFresh: Boolean,
    flashTrigger: Int = 0,
    zoomable: Boolean = true,
    showFrame: Boolean = true,
    onZoomChange: (Boolean) -> Unit = {},
    resetTrigger: Int = 0,
    panTarget: Offset? = null,
    onVisibleBoundsChange: (Rect) -> Unit = {},
    singleFingerPan: Boolean = true,
    content: @Composable () -> Unit,
) {
    PuzzleBoardContainerBox(
        visible = visible,
        playFresh = playFresh,
        zoomable = zoomable,
        onZoomChange = onZoomChange,
        resetTrigger = resetTrigger,
        panTarget = panTarget,
        onVisibleBoundsChange = onVisibleBoundsChange,
        flashTrigger = flashTrigger,
        showFrame = showFrame,
        singleFingerPan = singleFingerPan,
        modifier = Modifier.fillMaxSize(),
        content = content,
    )
}

@Composable
fun RowScope.PuzzleBoardContainer(
    visible: Boolean,
    playFresh: Boolean,
    flashTrigger: Int = 0,
    zoomable: Boolean = true,
    showFrame: Boolean = true,
    onZoomChange: (Boolean) -> Unit = {},
    resetTrigger: Int = 0,
    panTarget: Offset? = null,
    onVisibleBoundsChange: (Rect) -> Unit = {},
    singleFingerPan: Boolean = true,
    content: @Composable () -> Unit,
) {
    PuzzleBoardContainerBox(
        visible = visible,
        playFresh = playFresh,
        zoomable = zoomable,
        onZoomChange = onZoomChange,
        resetTrigger = resetTrigger,
        panTarget = panTarget,
        onVisibleBoundsChange = onVisibleBoundsChange,
        flashTrigger = flashTrigger,
        showFrame = showFrame,
        singleFingerPan = singleFingerPan,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        content = content,
    )
}
