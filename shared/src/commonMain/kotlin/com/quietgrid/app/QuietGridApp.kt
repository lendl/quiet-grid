package com.quietgrid.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.nav.AppNavHost
import com.quietgrid.app.ui.components.LocalHapticsEnabled
import com.quietgrid.app.ui.theme.QuietGridTheme
import com.quietgrid.app.ui.theme.ResolvedTheme
import com.quietgrid.app.ui.theme.fixedResolvedTheme

@Composable
fun QuietGridApp(
    launchRequest: LaunchRequest?,
    onLaunchRequestHandled: () -> Unit,
    onThemeApplied: (ResolvedTheme, Color) -> Unit,
) {
    val graph = LocalAppGraph.current
    val loadedSettings by graph.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val settings = loadedSettings ?: return
    val systemDark = isSystemInDarkTheme()
    val resolvedTheme = settings.themeMode.fixedResolvedTheme()
        ?: if (systemDark) ResolvedTheme.DARK else ResolvedTheme.LIGHT

    QuietGridTheme(resolvedTheme = resolvedTheme) {
        val background = MaterialTheme.colorScheme.background
        SideEffect { onThemeApplied(resolvedTheme, background) }
        CompositionLocalProvider(LocalHapticsEnabled provides settings.hapticsEnabled) {
            Box(Modifier.fillMaxSize()) {
                AppNavHost(launchRequest = launchRequest, onLaunchRequestHandled = onLaunchRequestHandled)
            }
        }
    }
}
