package com.quietgrid.app.platform

import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Date
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlatformDatesTest {
    private val tags = listOf("en", "de", "es", "fr", "it", "nl", "pl", "pt")
    private val date = LocalDate(2026, 11, 28)
    private val originalDefault = Locale.getDefault()

    @After
    fun restoreDefault() {
        Locale.setDefault(originalDefault)
    }

    @Test
    fun `formatDate matches localized java time output`() {
        for (tag in tags) {
            val locale = Locale.forLanguageTag(tag)
            assertEquals(
                date.toJavaLocalDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)),
                formatDate(date, DateStyle.MEDIUM, tag),
            )
            assertEquals(
                date.toJavaLocalDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)),
                formatDate(date, DateStyle.FULL, tag),
            )
        }
    }

    @Test
    fun `formatDatePattern matches java time pattern output`() {
        for (tag in tags) {
            val locale = Locale.forLanguageTag(tag)
            assertEquals(
                date.toJavaLocalDate().format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale)),
                formatDatePattern(date, "EEE d MMM yyyy", tag),
            )
        }
    }

    @Test
    fun `formatMillisPattern matches simple date format in the default locale`() {
        val millis = 1_764_331_200_000L
        for (tag in tags) {
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            for (pattern in listOf("MMM d, HH:mm", "HH:mm")) {
                assertEquals(SimpleDateFormat(pattern, locale).format(Date(millis)), formatMillisPattern(millis, pattern))
            }
        }
    }

    @Test
    fun `formatShortTime matches localized java time output`() {
        for (tag in tags) {
            Locale.setDefault(Locale.forLanguageTag(tag))
            assertEquals(
                LocalTime(7, 5).toJavaLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)),
                formatShortTime(LocalTime(7, 5)),
            )
        }
    }
}
