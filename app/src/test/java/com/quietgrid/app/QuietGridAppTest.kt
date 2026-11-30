package com.quietgrid.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.quietgrid.app.ui.setContentWithGraph
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class QuietGridAppTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `app shows the home tabs`() {
        composeRule.setContentWithGraph { QuietGridApp(null, {}, { _, _ -> }) }
        val games = composeRule.activity.getString(R.string.tab_games)
        val daily = composeRule.activity.getString(R.string.tab_daily)

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(games).fetchSemanticsNodes().isNotEmpty()
        }

        assertTrue("Games tab label missing", composeRule.onAllNodesWithText(games).fetchSemanticsNodes().isNotEmpty())
        assertTrue("Daily tab label missing", composeRule.onAllNodesWithText(daily).fetchSemanticsNodes().isNotEmpty())
    }
}
