package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private object SilentHaptics : Haptics {
    override fun tapFeedback() = Unit
    override fun correctFeedback() = Unit
    override fun incorrectFeedback() = Unit
}

@Composable
actual fun rememberPlatformHaptics(enabled: Boolean): Haptics = remember(enabled) { if (enabled) IosHaptics() else SilentHaptics }
