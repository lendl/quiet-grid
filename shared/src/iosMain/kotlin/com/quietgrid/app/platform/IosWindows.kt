package com.quietgrid.app.platform

import androidx.compose.ui.graphics.Color
import com.quietgrid.app.ui.theme.ResolvedTheme
import platform.UIKit.UIApplication
import platform.UIKit.UIColor
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

internal fun keyWindow(): UIWindow? =
    UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }

internal fun topViewController(): UIViewController? {
    val root = keyWindow()?.rootViewController ?: return null
    return generateSequence(root) { it.presentedViewController }.last()
}

internal fun applyIosWindowTheme(window: UIWindow?, theme: ResolvedTheme, background: Color, followSystem: Boolean) {
    val target = window ?: keyWindow() ?: return
    val darkTheme = theme == ResolvedTheme.DARK || theme == ResolvedTheme.COFFEE || theme == ResolvedTheme.DRACULA
    target.overrideUserInterfaceStyle = when {
        followSystem -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        darkTheme -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
        else -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
    }
    target.backgroundColor = UIColor(
        red = background.red.toDouble(),
        green = background.green.toDouble(),
        blue = background.blue.toDouble(),
        alpha = background.alpha.toDouble(),
    )
}
