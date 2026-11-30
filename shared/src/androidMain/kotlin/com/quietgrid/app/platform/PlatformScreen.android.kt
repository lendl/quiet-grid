package com.quietgrid.app.platform

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.SystemClock
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

private const val DEFAULT_SCREEN_OFF_TIMEOUT_MS = 30_000

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
actual fun smallestScreenWidthDp(): Int = LocalConfiguration.current.smallestScreenWidthDp

@Composable
actual fun currentDeviceOrientation(): DeviceOrientation = when (LocalConfiguration.current.orientation) {
    Configuration.ORIENTATION_PORTRAIT -> DeviceOrientation.PORTRAIT
    Configuration.ORIENTATION_LANDSCAPE -> DeviceOrientation.LANDSCAPE
    else -> DeviceOrientation.UNDEFINED
}

@Composable
actual fun RequestScreenOrientation(orientation: RequestedOrientation?) {
    val activity = LocalActivity.current ?: return
    val requested = when (orientation) {
        RequestedOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        RequestedOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
        null -> null
    }
    DisposableEffect(activity, requested) {
        if (requested == null) return@DisposableEffect onDispose {}
        val previous = activity.requestedOrientation
        activity.requestedOrientation = requested
        onDispose { activity.requestedOrientation = previous }
    }
}

@Composable
actual fun is24HourClock(): Boolean = DateFormat.is24HourFormat(LocalContext.current)

@Composable
actual fun rememberAppRestart(): () -> Unit {
    val context = LocalContext.current
    return remember(context) { { context.findActivity()?.recreate() } }
}

actual fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()

@Composable
actual fun ScreenOffEffect(vararg keys: Any?, onScreenOff: (screenOffTimeoutMillis: Int) -> Unit) {
    val context = LocalContext.current.applicationContext
    DisposableEffect(context, *keys) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                onScreenOff(
                    Settings.System.getInt(receiverContext.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, DEFAULT_SCREEN_OFF_TIMEOUT_MS),
                )
            }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
}
