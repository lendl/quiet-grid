package com.quietgrid.app.platform

import androidx.test.core.app.ApplicationProvider
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AndroidCrashRecorderTest {

    private val appInfo = object : AppInfo {
        override val versionName = "9.9.9"
        override val system = "Android 15 (API 35)"
        override val device = "Google Pixel 8"
    }

    private fun recorder() = AndroidCrashRecorder(ApplicationProvider.getApplicationContext(), appInfo)

    @Test
    fun `two crashes before startup finishes count as two startup crashes in a row`() {
        recorder().recordCrash(IllegalStateException("first"))
        recorder().recordCrash(IllegalStateException("second"))

        assertEquals(2, recorder().pendingCrash()?.startupCrashesInARow)
    }

    @Test
    fun `finishing startup resets the startup crash count`() {
        recorder().recordCrash(IllegalStateException("boom"))
        val next = recorder()

        next.markStartupFinished()
        next.recordCrash(IllegalStateException("later"))

        assertEquals(0, next.pendingCrash()?.startupCrashesInARow)
    }

    @Test
    fun `the report names the screen and app version`() {
        val recorder = recorder()
        recorder.setCurrentScreen("PlayRoute", inPuzzle = true)

        recorder.recordCrash(IllegalStateException("boom"))

        val report = recorder.pendingCrash()
        assertTrue(report?.text?.contains("Screen: PlayRoute") == true && report.text.contains("App version: 9.9.9"), "report was ${report?.text}")
        assertEquals(true, report?.inPuzzle)
    }

    @Test
    fun `clearing the crash leaves nothing pending`() {
        val recorder = recorder()
        recorder.recordCrash(IllegalStateException("boom"))

        recorder.clearPendingCrash()

        assertNull(recorder.pendingCrash())
    }
}
