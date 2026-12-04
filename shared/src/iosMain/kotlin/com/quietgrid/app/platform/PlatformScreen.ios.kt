package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.quietgrid.shared.iosAppGraph
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSProcessInfo
import platform.Foundation.currentLocale
import platform.UIKit.UIInterfaceOrientationMaskLandscape
import platform.UIKit.UIInterfaceOrientationMaskPortrait

private const val MILLIS_PER_SECOND = 1000.0

@Composable
actual fun smallestScreenWidthDp(): Int {
    val size = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) { minOf(size.width, size.height).toDp().value.toInt() }
}

@Composable
actual fun currentDeviceOrientation(): DeviceOrientation {
    val size = LocalWindowInfo.current.containerSize
    return when {
        size.width > size.height -> DeviceOrientation.LANDSCAPE
        size.height > size.width -> DeviceOrientation.PORTRAIT
        else -> DeviceOrientation.UNDEFINED
    }
}

@Composable
actual fun RequestScreenOrientation(orientation: RequestedOrientation?) {
    DisposableEffect(orientation) {
        if (orientation == null) {
            return@DisposableEffect onDispose { }
        }
        val token = IosOrientationLock.request(
            when (orientation) {
                RequestedOrientation.PORTRAIT -> UIInterfaceOrientationMaskPortrait
                RequestedOrientation.LANDSCAPE -> UIInterfaceOrientationMaskLandscape
            },
        )
        onDispose { IosOrientationLock.release(token) }
    }
}

@Composable
actual fun is24HourClock(): Boolean {
    val format = NSDateFormatter.dateFormatFromTemplate("j", 0u, NSLocale.currentLocale) ?: return true
    return 'a' !in format
}

@Composable
actual fun rememberAppRestart(): () -> Unit = remember { { iosAppGraph.rebuildUi() } }

actual fun elapsedRealtimeMillis(): Long = (NSProcessInfo.processInfo.systemUptime * MILLIS_PER_SECOND).toLong()

@Composable
actual fun ScreenOffEffect(vararg keys: Any?, onScreenOff: (screenOffTimeoutMillis: Int) -> Unit) = Unit
