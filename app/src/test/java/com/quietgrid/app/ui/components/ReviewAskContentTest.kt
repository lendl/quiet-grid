package com.quietgrid.app.ui.components

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.quietgrid.app.core.playStoreReview
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ReviewAskContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a store install asks for a review`() {
        composeRule.setContent { ReviewAskContent(storeReview = playStoreReview, onClose = {}) }

        composeRule.onNodeWithText("Rate Quiet Grid").assertExists()
        composeRule.onNodeWithText("Star on GitHub").assertDoesNotExist()
    }

    @Test
    fun `an install without a store asks for a GitHub star`() {
        composeRule.setContent { ReviewAskContent(storeReview = null, onClose = {}) }

        composeRule.onNodeWithText("Star on GitHub").assertExists()
        composeRule.onNodeWithText("Rate Quiet Grid").assertDoesNotExist()
    }
}
