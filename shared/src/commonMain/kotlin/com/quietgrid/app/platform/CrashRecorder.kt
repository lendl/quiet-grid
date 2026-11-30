package com.quietgrid.app.platform

data class CrashReport(val text: String, val inPuzzle: Boolean, val startupCrashesInARow: Int)

interface CrashRecorder {
    fun pendingCrash(): CrashReport?
    fun clearPendingCrash()
    fun setCurrentScreen(name: String, inPuzzle: Boolean)
    fun markStartupFinished()
}

fun crashScreenName(route: String?): String =
    route?.substringBefore('/')?.substringBefore('?')?.substringAfterLast('.')?.ifBlank { null } ?: "unknown"

fun crashReportText(
    appVersion: String,
    system: String,
    device: String,
    screen: String,
    time: String,
    atStartup: Boolean,
    error: Throwable,
): String = buildString {
    appendLine("Quiet Grid crash report")
    appendLine("App version: $appVersion")
    appendLine("System: $system")
    appendLine("Device: $device")
    appendLine("Screen: $screen")
    appendLine("Time: $time")
    appendLine("During startup: ${if (atStartup) "yes" else "no"}")
    appendLine()
    append(error.stackTraceToString())
}
