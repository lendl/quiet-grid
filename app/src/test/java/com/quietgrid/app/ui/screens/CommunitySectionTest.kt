package com.quietgrid.app.ui.screens

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.quietgrid.app.core.CommunityAsk
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_title
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class CommunitySectionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `tapping the current question opens its discussion`() {
        val opened = mutableListOf<String>()
        val ask = CommunityAsk(questionRes = Res.string.minesweeper_title, url = "https://example.test/discussions/1")
        composeRule.setContent { CommunitySection(ask = ask, onOpenUrl = { opened += it }) }

        composeRule.onNodeWithText("Minesweeper").performClick()

        assertEquals(listOf("https://example.test/discussions/1"), opened)
    }

    @Test
    fun `question row is hidden when nothing is being asked`() {
        composeRule.setContent { CommunitySection(ask = null, onOpenUrl = {}) }

        composeRule.onNodeWithText("We're asking · Answer on GitHub").assertDoesNotExist()
        composeRule.onNodeWithText("Browse all discussions").assertExists()
    }
}
