package com.quietgrid.app.ui.screens

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.quietgrid.app.core.PLAY_STORE_APP_URL
import com.quietgrid.app.core.PLAY_STORE_WEB_URL
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ShowYourSupportSectionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `rate button is hidden when the platform has no store review link`() {
        composeRule.setContent { ShowYourSupportSection(storeReviewUrls = emptyList()) }

        composeRule.onNodeWithText("Rate on Play Store").assertDoesNotExist()
        composeRule.onNodeWithText("Star on GitHub").assertExists()
    }

    @Test
    fun `rate button is shown when the platform has a store review link`() {
        composeRule.setContent { ShowYourSupportSection(storeReviewUrls = listOf(PLAY_STORE_APP_URL, PLAY_STORE_WEB_URL)) }

        composeRule.onNodeWithText("Rate on Play Store").assertExists()
    }
}
