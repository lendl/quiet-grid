package com.quietgrid.app.platform

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterFullStyle
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeZoneWithName

private const val MILLIS_PER_SECOND = 1000.0

private fun utcFormatter(languageTag: String?): NSDateFormatter = NSDateFormatter().apply {
    timeZone = NSTimeZone.timeZoneWithName("UTC")!!
    if (languageTag != null) locale = NSLocale(languageTag)
}

private fun utcDate(date: LocalDate): NSDate =
    NSDate.dateWithTimeIntervalSince1970(date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds() / MILLIS_PER_SECOND)

actual fun formatDate(date: LocalDate, style: DateStyle, languageTag: String): String {
    val formatter = utcFormatter(languageTag)
    formatter.dateStyle = when (style) {
        DateStyle.MEDIUM -> NSDateFormatterMediumStyle
        DateStyle.FULL -> NSDateFormatterFullStyle
    }
    return formatter.stringFromDate(utcDate(date))
}

actual fun formatDatePattern(date: LocalDate, pattern: String, languageTag: String): String {
    val formatter = utcFormatter(languageTag)
    formatter.dateFormat = pattern
    return formatter.stringFromDate(utcDate(date))
}

actual fun formatMillisPattern(timestampMillis: Long, pattern: String): String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = pattern
    return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(timestampMillis / MILLIS_PER_SECOND))
}

actual fun formatShortTime(time: LocalTime): String {
    val formatter = utcFormatter(null)
    formatter.timeStyle = NSDateFormatterShortStyle
    return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(time.toSecondOfDay().toDouble()))
}
