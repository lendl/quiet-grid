package com.quietgrid.app.platform

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

enum class DateStyle { MEDIUM, FULL }

expect fun formatDate(date: LocalDate, style: DateStyle, languageTag: String): String

expect fun formatDatePattern(date: LocalDate, pattern: String, languageTag: String): String

expect fun formatMillisPattern(timestampMillis: Long, pattern: String): String

expect fun formatShortTime(time: LocalTime): String
