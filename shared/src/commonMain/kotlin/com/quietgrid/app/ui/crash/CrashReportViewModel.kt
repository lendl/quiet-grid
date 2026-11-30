package com.quietgrid.app.ui.crash

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.data.SessionStore
import com.quietgrid.app.platform.CrashRecorder
import com.quietgrid.app.platform.ShareSheet
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val STARTUP_GRACE_MS = 5_000L
private const val STARTUP_LOOP_CRASHES = 2

enum class CrashProgress { KEPT, LOST, NONE }

data class CrashPrompt(val report: String, val progress: CrashProgress, val startupLoop: Boolean)

class CrashReportViewModel(
    private val crashRecorder: CrashRecorder,
    private val sessionStore: SessionStore,
    private val shareSheet: ShareSheet,
    private val readDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    var checked by mutableStateOf(false)
        private set
    var prompt by mutableStateOf<CrashPrompt?>(null)
        private set

    private var startupWatchStarted = false

    init {
        viewModelScope.launch {
            val crash = withContext(readDispatcher) { crashRecorder.pendingCrash() }
            if (crash != null) {
                val sessionKept = sessionStore.activeSession.first() != null
                prompt = CrashPrompt(
                    report = crash.text,
                    progress = when {
                        sessionKept -> CrashProgress.KEPT
                        crash.inPuzzle -> CrashProgress.LOST
                        else -> CrashProgress.NONE
                    },
                    startupLoop = crash.startupCrashesInARow >= STARTUP_LOOP_CRASHES,
                )
            }
            checked = true
        }
    }

    fun onAppShown() {
        if (startupWatchStarted) return
        startupWatchStarted = true
        viewModelScope.launch {
            delay(STARTUP_GRACE_MS)
            withContext(readDispatcher) { crashRecorder.markStartupFinished() }
        }
    }

    fun sendReport(chooserTitle: String) {
        val current = prompt ?: return
        shareSheet.shareText(current.report, chooserTitle)
        dismiss()
    }

    fun startFresh() {
        viewModelScope.launch {
            sessionStore.clear()
            dismiss()
        }
    }

    fun dismiss() {
        crashRecorder.clearPendingCrash()
        prompt = null
    }
}
