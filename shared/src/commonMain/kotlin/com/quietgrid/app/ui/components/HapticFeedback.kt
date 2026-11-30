package com.quietgrid.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.quietgrid.app.platform.Haptics
import com.quietgrid.app.platform.rememberPlatformHaptics

val LocalHapticsEnabled = compositionLocalOf { false }

@Composable
fun rememberHapticController(): Haptics = rememberPlatformHaptics(LocalHapticsEnabled.current)
