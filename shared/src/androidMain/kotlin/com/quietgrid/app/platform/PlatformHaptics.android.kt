package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberPlatformHaptics(enabled: Boolean): Haptics {
    val context = LocalContext.current
    return remember(context, enabled) { AndroidHaptics(context, enabled) }
}
