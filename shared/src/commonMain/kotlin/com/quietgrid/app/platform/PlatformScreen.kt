package com.quietgrid.app.platform

import androidx.compose.runtime.Composable

enum class RequestedOrientation { PORTRAIT, LANDSCAPE }

enum class DeviceOrientation { PORTRAIT, LANDSCAPE, UNDEFINED }

@Composable
expect fun smallestScreenWidthDp(): Int

@Composable
expect fun currentDeviceOrientation(): DeviceOrientation

@Composable
expect fun RequestScreenOrientation(orientation: RequestedOrientation?)

@Composable
expect fun is24HourClock(): Boolean

@Composable
expect fun rememberAppRestart(): () -> Unit

expect fun elapsedRealtimeMillis(): Long

@Composable
expect fun ScreenOffEffect(vararg keys: Any?, onScreenOff: (screenOffTimeoutMillis: Int) -> Unit)
