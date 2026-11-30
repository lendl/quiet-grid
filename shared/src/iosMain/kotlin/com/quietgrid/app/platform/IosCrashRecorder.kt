package com.quietgrid.app.platform

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.setUnhandledExceptionHook
import platform.Foundation.NSDate
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIDevice

private const val KEY_TEXT = "crash_report_text"
private const val KEY_IN_PUZZLE = "crash_report_in_puzzle"
private const val KEY_STARTUP_STREAK = "crash_report_startup_streak"

class IosCrashRecorder(private val appInfo: AppInfo) : CrashRecorder {
    private val defaults = NSUserDefaults.standardUserDefaults
    private var screen = "unknown"
    private var inPuzzle = false
    private var startupFinished = false

    @OptIn(ExperimentalNativeApi::class)
    fun install() {
        val previous = setUnhandledExceptionHook(null)
        setUnhandledExceptionHook { error ->
            runCatching { recordCrash(error) }
            previous?.invoke(error)
        }
    }

    private fun recordCrash(error: Throwable) {
        val atStartup = !startupFinished
        val streak = if (atStartup) defaults.integerForKey(KEY_STARTUP_STREAK) + 1 else 0L
        val device = UIDevice.currentDevice
        val text = crashReportText(
            appVersion = appInfo.versionName,
            system = "${device.systemName} ${device.systemVersion}",
            device = device.model,
            screen = screen,
            time = NSDate().description ?: "unknown",
            atStartup = atStartup,
            error = error,
        )
        defaults.setObject(text, KEY_TEXT)
        defaults.setBool(inPuzzle, KEY_IN_PUZZLE)
        defaults.setInteger(streak, KEY_STARTUP_STREAK)
        defaults.synchronize()
    }

    override fun pendingCrash(): CrashReport? {
        val text = defaults.stringForKey(KEY_TEXT) ?: return null
        return CrashReport(text, defaults.boolForKey(KEY_IN_PUZZLE), defaults.integerForKey(KEY_STARTUP_STREAK).toInt())
    }

    override fun clearPendingCrash() {
        defaults.removeObjectForKey(KEY_TEXT)
        defaults.removeObjectForKey(KEY_IN_PUZZLE)
    }

    override fun setCurrentScreen(name: String, inPuzzle: Boolean) {
        screen = name
        this.inPuzzle = inPuzzle
    }

    override fun markStartupFinished() {
        startupFinished = true
        if (defaults.integerForKey(KEY_STARTUP_STREAK) != 0L) defaults.setInteger(0L, KEY_STARTUP_STREAK)
    }
}
