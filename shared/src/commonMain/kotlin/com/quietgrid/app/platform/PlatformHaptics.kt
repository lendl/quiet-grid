package com.quietgrid.app.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberPlatformHaptics(enabled: Boolean): Haptics
