package com.quietgrid.app.platform

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlatformBackHandlerTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `back press reaches the handler`() {
        var calls = 0
        composeRule.setContent { PlatformBackHandler { calls++ } }

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        assertEquals(1, calls)
    }

    @Test
    fun `disabled handler lets back through`() {
        var calls = 0
        var passedThrough = 0
        composeRule.setContent {
            PlatformBackHandler { passedThrough++ }
            PlatformBackHandler(enabled = false) { calls++ }
        }

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        assertEquals(0, calls)
        assertEquals(1, passedThrough)
    }
}
