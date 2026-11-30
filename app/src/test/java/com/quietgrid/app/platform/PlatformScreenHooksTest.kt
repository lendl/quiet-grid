package com.quietgrid.app.platform

import android.content.Intent
import android.content.pm.ActivityInfo
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlatformScreenHooksTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `an orientation request holds only while composed`() {
        val activity = composeRule.activity
        val before = activity.requestedOrientation
        var requested by mutableStateOf<RequestedOrientation?>(RequestedOrientation.LANDSCAPE)
        composeRule.setContent { RequestScreenOrientation(requested) }
        composeRule.waitForIdle()
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE, activity.requestedOrientation)

        composeRule.runOnIdle { requested = null }
        composeRule.waitForIdle()
        assertEquals(before, activity.requestedOrientation)
    }

    @Test
    fun `screen off passes on the system timeout`() {
        val activity = composeRule.activity
        Settings.System.putInt(activity.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, 15_000)
        val received = mutableListOf<Int>()
        composeRule.setContent { ScreenOffEffect(Unit) { received += it } }
        composeRule.waitForIdle()

        composeRule.runOnUiThread { activity.sendBroadcast(Intent(Intent.ACTION_SCREEN_OFF).setPackage(activity.packageName)) }
        composeRule.waitForIdle()

        assertEquals(listOf(15_000), received)
    }
}
