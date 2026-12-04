package com.quietgrid.app.games.wordguess

import kotlin.test.assertTrue
import org.junit.Test

class WordGuessLocaleTest {
    @Test
    fun `WORDGUESS_SUPPORTED_LOCALES matches the app's seven shipped locales`() {
        assertTrue(WORDGUESS_SUPPORTED_LOCALES == setOf("en", "de", "es", "fr", "it", "nl", "pl", "pt"))
    }
}
