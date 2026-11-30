package com.quietgrid.app.platform

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val PREFS_NAME = "crash_reports"
private const val KEY_TEXT = "text"
private const val KEY_IN_PUZZLE = "in_puzzle"
private const val KEY_STARTUP_STREAK = "startup_streak"

class AndroidCrashRecorder(private val context: Context, private val appInfo: AppInfo) : CrashRecorder {
    private val prefs: SharedPreferences by lazy { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    @Volatile private var screen = "unknown"

    @Volatile private var inPuzzle = false

    @Volatile private var startupFinished = false

    fun install() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { recordCrash(error) }
            previous?.uncaughtException(thread, error)
        }
    }

    fun recordCrash(error: Throwable) {
        val atStartup = !startupFinished
        val streak = if (atStartup) prefs.getInt(KEY_STARTUP_STREAK, 0) + 1 else 0
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date())
        val text = crashReportText(
            appVersion = appInfo.versionName,
            system = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            device = "${Build.MANUFACTURER} ${Build.MODEL}",
            screen = screen,
            time = time,
            atStartup = atStartup,
            error = error,
        )
        prefs.edit()
            .putString(KEY_TEXT, text)
            .putBoolean(KEY_IN_PUZZLE, inPuzzle)
            .putInt(KEY_STARTUP_STREAK, streak)
            .commit()
    }

    override fun pendingCrash(): CrashReport? {
        val text = prefs.getString(KEY_TEXT, null) ?: return null
        return CrashReport(text, prefs.getBoolean(KEY_IN_PUZZLE, false), prefs.getInt(KEY_STARTUP_STREAK, 0))
    }

    override fun clearPendingCrash() {
        prefs.edit().remove(KEY_TEXT).remove(KEY_IN_PUZZLE).apply()
    }

    override fun setCurrentScreen(name: String, inPuzzle: Boolean) {
        screen = name
        this.inPuzzle = inPuzzle
    }

    override fun markStartupFinished() {
        startupFinished = true
        if (prefs.getInt(KEY_STARTUP_STREAK, 0) != 0) prefs.edit().putInt(KEY_STARTUP_STREAK, 0).apply()
    }
}
