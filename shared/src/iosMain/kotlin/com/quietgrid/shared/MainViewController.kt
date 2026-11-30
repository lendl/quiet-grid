package com.quietgrid.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import com.quietgrid.app.IosAppGraph
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.QuietGridApp
import com.quietgrid.app.ui.components.LocalMotionSettings
import platform.UIKit.UIViewController

private val iosAppGraph: IosAppGraph by lazy { IosAppGraph() }

fun MainViewController(): UIViewController = ComposeUIViewController { IosApp() }

@Composable
private fun IosApp() {
    val graph = iosAppGraph
    CompositionLocalProvider(LocalAppGraph provides graph, LocalMotionSettings provides graph.motionSettings) {
        QuietGridApp(launchRequest = null, onLaunchRequestHandled = {}, onThemeApplied = { _, _ -> })
    }
}
