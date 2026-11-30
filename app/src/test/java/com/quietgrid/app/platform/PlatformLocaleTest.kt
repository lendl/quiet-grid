package com.quietgrid.app.platform

import java.text.Collator
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlatformLocaleTest {
    private val originalDefault = Locale.getDefault()

    @After
    fun restoreDefault() {
        Locale.setDefault(originalDefault)
    }

    @Test
    fun `localeCollator sorts like the java collator`() {
        val words = listOf("Zebra", "Äpfel", "apfel", "Apfel")
        assertEquals(words.sortedWith(Collator.getInstance(Locale.GERMAN)), words.sortedWith(localeCollator("de")))
    }

    @Test
    fun `defaultLanguage reads the default locale`() {
        Locale.setDefault(Locale.FRENCH)
        assertEquals("fr", defaultLanguage())
    }
}
