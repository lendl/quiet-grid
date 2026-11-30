package com.quietgrid.app.ui.play

import androidx.compose.runtime.Composable
import com.quietgrid.app.data.ScreenRotation
import com.quietgrid.app.platform.RequestScreenOrientation
import com.quietgrid.app.platform.RequestedOrientation
import com.quietgrid.app.platform.smallestScreenWidthDp

@Composable
fun ApplyPlayOrientation(rotation: ScreenRotation, phonePortraitOnly: Boolean) {
    val isPhone = isPhoneDevice(smallestScreenWidthDp())
    val requested = when {
        phonePortraitOnly && isPhone -> RequestedOrientation.PORTRAIT
        rotation == ScreenRotation.PORTRAIT -> RequestedOrientation.PORTRAIT
        rotation == ScreenRotation.LANDSCAPE -> RequestedOrientation.LANDSCAPE
        else -> null
    }
    RequestScreenOrientation(requested)
}
