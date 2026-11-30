package com.quietgrid.app.ui.play

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ScreenRotation
import com.quietgrid.app.platform.DeviceOrientation
import com.quietgrid.app.platform.ScreenOffEffect
import com.quietgrid.app.platform.currentDeviceOrientation
import com.quietgrid.app.platform.elapsedRealtimeMillis
import com.quietgrid.app.platform.smallestScreenWidthDp

interface QuietTipSignals {
    fun rotationBounce(gameId: GameId, target: ScreenRotation)
    fun screenTimeout(gameId: GameId)
}

val LocalQuietTipSignals = staticCompositionLocalOf<QuietTipSignals?> { null }

private const val BOUNCE_WINDOW_MS = 8_000L
private const val TIMEOUT_SLACK_MS = 2_000L
private const val PAUSE_GRACE_MS = 3_000L

class PlayTouches {
    var lastTouchMillis: Long = elapsedRealtimeMillis()
    var boardTouchedSinceTurn: Boolean = false
}

private class RotationWatch(var lastOrientation: DeviceOrientation) {
    var turnStart: DeviceOrientation? = null
    var turnedAtMillis: Long = 0L
}

private class PauseWatch {
    var pausedAtMillis: Long = 0L
}

fun Modifier.observeScreenTouches(touches: PlayTouches): Modifier = pointerInput(touches) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent(PointerEventPass.Initial)
            touches.lastTouchMillis = elapsedRealtimeMillis()
        }
    }
}

fun Modifier.observeBoardTouches(touches: PlayTouches): Modifier = pointerInput(touches) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent(PointerEventPass.Initial)
            touches.boardTouchedSinceTurn = true
        }
    }
}

@Composable
fun trackQuietTipSignals(
    gameId: GameId,
    rotation: ScreenRotation,
    keepsScreenOn: Boolean,
    phonePortraitOnly: Boolean,
): PlayTouches {
    val touches = remember { PlayTouches() }
    val signals = LocalQuietTipSignals.current
    if (signals != null) {
        val rotationLocked = phonePortraitOnly && isPhoneDevice(smallestScreenWidthDp())
        TrackRotationBounces(gameId, touches, signals, active = rotation == ScreenRotation.AUTO && !rotationLocked)
        if (!keepsScreenOn) TrackScreenTimeouts(gameId, touches, signals)
    }
    return touches
}

@Composable
private fun TrackRotationBounces(gameId: GameId, touches: PlayTouches, signals: QuietTipSignals, active: Boolean) {
    val orientation = currentDeviceOrientation()
    val watch = remember { RotationWatch(orientation) }
    LaunchedEffect(orientation, active) {
        val previous = watch.lastOrientation
        watch.lastOrientation = orientation
        if (!active || previous == DeviceOrientation.UNDEFINED || orientation == DeviceOrientation.UNDEFINED) {
            watch.turnStart = null
            return@LaunchedEffect
        }
        if (orientation == previous) return@LaunchedEffect
        val now = elapsedRealtimeMillis()
        val start = watch.turnStart
        if (start == orientation && (now - watch.turnedAtMillis < BOUNCE_WINDOW_MS || !touches.boardTouchedSinceTurn)) {
            val target = if (start == DeviceOrientation.PORTRAIT) ScreenRotation.PORTRAIT else ScreenRotation.LANDSCAPE
            signals.rotationBounce(gameId, target)
            watch.turnStart = null
            return@LaunchedEffect
        }
        watch.turnStart = previous
        watch.turnedAtMillis = now
        touches.boardTouchedSinceTurn = false
    }
}

@Composable
private fun TrackScreenTimeouts(gameId: GameId, touches: PlayTouches, signals: QuietTipSignals) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val pause = remember(lifecycle, gameId, signals, touches) { PauseWatch() }
    DisposableEffect(lifecycle, gameId, signals, touches) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) pause.pausedAtMillis = elapsedRealtimeMillis()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    ScreenOffEffect(lifecycle, gameId, signals, touches) { timeout ->
        val now = elapsedRealtimeMillis()
        val showing = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) || now - pause.pausedAtMillis < PAUSE_GRACE_MS
        if (!showing) return@ScreenOffEffect
        if (now - touches.lastTouchMillis >= timeout - TIMEOUT_SLACK_MS) signals.screenTimeout(gameId)
    }
}
