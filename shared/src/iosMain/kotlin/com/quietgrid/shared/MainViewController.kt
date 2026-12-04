package com.quietgrid.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.quietgrid.app.data.ThemeMode
import com.quietgrid.app.IosAppGraph
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.QuietGridApp
import com.quietgrid.app.notifications.IosNotificationDelegate
import com.quietgrid.app.platform.IosOrientationLock
import com.quietgrid.app.platform.applyIosWindowTheme
import com.quietgrid.app.ui.components.LocalMotionSettings
import platform.UIKit.UIViewController
import platform.UserNotifications.UNUserNotificationCenter

internal val iosAppGraph: IosAppGraph by lazy { IosAppGraph() }

private val notificationDelegate = IosNotificationDelegate()

fun MainViewController(): UIViewController = ComposeUIViewController { IosApp() }

fun startQuietGrid() {
    val graph = iosAppGraph
    UNUserNotificationCenter.currentNotificationCenter().delegate = notificationDelegate
    graph.dailyReminderScheduler.start()
}

fun supportedOrientationMask(): ULong = IosOrientationLock.mask

@Composable
private fun IosApp() {
    val graph = iosAppGraph
    val launchRequest by graph.launchRequests.collectAsState()
    val settings by graph.settingsRepository.settings.collectAsState(initial = null)
    val followSystem = settings?.themeMode == ThemeMode.SYSTEM
    val uiGeneration by graph.uiGeneration.collectAsState()
    val viewController = LocalUIViewController.current
    key(uiGeneration) {
        val viewModels = remember { UiViewModels() }
        DisposableEffect(viewModels) { onDispose { viewModels.viewModelStore.clear() } }
        CompositionLocalProvider(
            LocalAppGraph provides graph,
            LocalMotionSettings provides graph.motionSettings,
            LocalViewModelStoreOwner provides viewModels,
        ) {
            QuietGridApp(
                launchRequest = launchRequest,
                onLaunchRequestHandled = { graph.launchRequests.value = null },
                onThemeApplied = { theme, background ->
                    applyIosWindowTheme(viewController.view.window, theme, background, followSystem)
                },
            )
        }
    }
}

private class UiViewModels : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
}
