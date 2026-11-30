package com.quietgrid.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.data.ThemeMode
import com.quietgrid.app.platform.AppLocale
import com.quietgrid.app.ui.components.LocalMotionSettings
import com.quietgrid.app.ui.theme.ResolvedTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    private val launchRequest = mutableStateOf<LaunchRequest?>(null)
    private var firstFrameReady = false

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.toLaunchRequest()?.let { launchRequest.value = it }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppLocale.reapplyDefault(this)
    }

    private fun launchThemeFor(mode: ThemeMode): Int = when (mode) {
        ThemeMode.SYSTEM -> Resources.ID_NULL
        ThemeMode.LIGHT -> R.style.Theme_QuietGrid_Launch_Light
        ThemeMode.DARK -> R.style.Theme_QuietGrid_Launch_Dark
        ThemeMode.PENCIL -> R.style.Theme_QuietGrid_Launch_Pencil
        ThemeMode.SILK -> R.style.Theme_QuietGrid_Launch_Silk
        ThemeMode.NORD -> R.style.Theme_QuietGrid_Launch_Nord
        ThemeMode.COFFEE -> R.style.Theme_QuietGrid_Launch_Coffee
        ThemeMode.DRACULA -> R.style.Theme_QuietGrid_Launch_Dracula
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) launchRequest.value = intent.toLaunchRequest()
        appGraph.quickPlayWidgetUpdater.refresh()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        holdFirstDrawUntilReady()

        setContent {
            CompositionLocalProvider(LocalAppGraph provides appGraph, LocalMotionSettings provides appGraph.motionSettings) {
                SplashThemeEffect()
                Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    QuietGridApp(
                        launchRequest = launchRequest.value,
                        onLaunchRequestHandled = { launchRequest.value = null },
                        onThemeApplied = ::applyWindowTheme,
                    )
                }
            }
        }
    }

    @Composable
    private fun SplashThemeEffect() {
        val themeModes = remember { appGraph.settingsRepository.settings.map { it.themeMode }.distinctUntilChanged() }
        val themeMode by themeModes.collectAsStateWithLifecycle(initialValue = null)
        val mode = themeMode ?: return
        LaunchedEffect(mode) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                splashScreen.setSplashScreenTheme(launchThemeFor(mode))
            }
        }
    }

    private fun applyWindowTheme(resolvedTheme: ResolvedTheme, background: ComposeColor) {
        val useDarkIcons = resolvedTheme != ResolvedTheme.DARK &&
            resolvedTheme != ResolvedTheme.COFFEE &&
            resolvedTheme != ResolvedTheme.DRACULA
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = useDarkIcons
            isAppearanceLightNavigationBars = useDarkIcons
        }
        window.setBackgroundDrawable(ColorDrawable(background.toArgb()))
        firstFrameReady = true
    }

    private fun holdFirstDrawUntilReady() {
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    if (!firstFrameReady) return false
                    content.viewTreeObserver.removeOnPreDrawListener(this)
                    return true
                }
            },
        )
    }
}
