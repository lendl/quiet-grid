package com.quietgrid.app.platform

import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalTime

actual fun formatDate(date: LocalDate, style: DateStyle, languageTag: String): String {
    val formatStyle = when (style) {
        DateStyle.MEDIUM -> FormatStyle.MEDIUM
        DateStyle.FULL -> FormatStyle.FULL
    }
    return date.toJavaLocalDate().format(
        DateTimeFormatter.ofLocalizedDate(formatStyle).withLocale(Locale.forLanguageTag(languageTag)),
    )
}

actual fun formatDatePattern(date: LocalDate, pattern: String, languageTag: String): String =
    date.toJavaLocalDate().format(DateTimeFormatter.ofPattern(pattern, Locale.forLanguageTag(languageTag)))

actual fun formatMillisPattern(timestampMillis: Long, pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(timestampMillis)

actual fun formatShortTime(time: LocalTime): String =
    time.toJavaLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
