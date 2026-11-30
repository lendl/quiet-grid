package com.quietgrid.app.platform

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.quietgrid.app.ui.play.isPhoneDevice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class SmallestScreenWidthTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun measuredWidth(): Int {
        var width = -1
        composeRule.setContent { width = smallestScreenWidthDp() }
        composeRule.waitForIdle()
        return width
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `an upright phone is a phone`() {
        val width = measuredWidth()
        assertEquals(411, width)
        assertTrue("a ${width}dp smallest width should count as a phone", isPhoneDevice(width))
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `a landscape tablet is not a phone`() {
        val width = measuredWidth()
        assertEquals(800, width)
        assertFalse("a ${width}dp smallest width should not count as a phone", isPhoneDevice(width))
    }
}
