package com.quietgrid.app.ui.screens

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.quietgrid.app.core.appStoreReview
import com.quietgrid.app.core.playStoreReview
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
        composeRule.setContent { ShowYourSupportSection(storeReview = null) }

        composeRule.onNodeWithText("Rate on Play Store").assertDoesNotExist()
        composeRule.onNodeWithText("Rate on App Store").assertDoesNotExist()
        composeRule.onNodeWithText("Star on GitHub").assertExists()
    }

    @Test
    fun `play store review shows the play store rate button`() {
        composeRule.setContent { ShowYourSupportSection(storeReview = playStoreReview) }

        composeRule.onNodeWithText("Rate on Play Store").assertExists()
        composeRule.onNodeWithText("Rate on App Store").assertDoesNotExist()
    }

    @Test
    fun `app store review shows the app store rate button`() {
        composeRule.setContent { ShowYourSupportSection(storeReview = appStoreReview) }

        composeRule.onNodeWithText("Rate on App Store").assertExists()
        composeRule.onNodeWithText("Rate on Play Store").assertDoesNotExist()
    }
}
